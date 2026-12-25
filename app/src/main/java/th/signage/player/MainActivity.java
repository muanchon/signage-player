package th.signage.player;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.FrameLayout;

/**
 * Kiosk WebView: เปิดหน้า Player เต็มจอตลอดเวลา
 * - ครั้งแรกจะถามที่อยู่ Player (เช่น http://10.4.103.10:3000/player) แล้วจำไว้
 * - เปลี่ยนที่อยู่ภายหลัง: แตะมุมซ้ายบน 5 ครั้งติดกัน (หรือกดปุ่ม Menu บนรีโมต)
 */
public class MainActivity extends Activity {
    private static final String WAIT_HTML =
            "<html><body style='background:#000;color:#888;font-family:sans-serif;display:flex;"
                    + "align-items:center;justify-content:center;height:100vh;margin:0;font-size:4vmin'>"
                    + "รอเชื่อมต่อเซิร์ฟเวอร์…</body></html>";

    private WebView web;
    private SharedPreferences prefs;
    private AlertDialog dialog;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final Runnable retry = new Runnable() {
        @Override
        public void run() {
            load();
        }
    };
    private int taps = 0;
    private long lastTap = 0;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        prefs = getSharedPreferences("cfg", MODE_PRIVATE);

        web = new WebView(this);
        web.setBackgroundColor(Color.BLACK);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);                    // เก็บรหัสจอ (localStorage) ไว้ข้ามการเปิดใหม่
        s.setMediaPlaybackRequiresUserGesture(false);    // เล่นวิดีโออัตโนมัติ
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) {          // เปิดหน้า Player ไม่ได้ -> ลองใหม่ทุก 10 วินาที
                    v.loadDataWithBaseURL(null, WAIT_HTML, "text/html", "UTF-8", null);
                    ui.removeCallbacks(retry);
                    ui.postDelayed(retry, 10000);
                }
            }

            @Override
            public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) {
                ui.post(new Runnable() {
                    @Override
                    public void run() {
                        recreate();                // WebView ค้าง/ถูกระบบฆ่า -> สร้างใหม่
                    }
                });
                return true;
            }
        });

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        root.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        View hot = new View(this);   // มุมซ้ายบน: แตะ 5 ครั้งเพื่อตั้งค่า
        int px = (int) (120 * getResources().getDisplayMetrics().density);
        root.addView(hot, new FrameLayout.LayoutParams(px, px, Gravity.TOP | Gravity.START));
        hot.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                long now = SystemClock.uptimeMillis();
                taps = (now - lastTap < 1500) ? taps + 1 : 1;
                lastTap = now;
                if (taps >= 5) {
                    taps = 0;
                    askUrl();
                }
            }
        });
        setContentView(root);

        if (prefs.getString("url", "").isEmpty()) askUrl(); else load();
    }

    private void load() {
        ui.removeCallbacks(retry);
        String url = prefs.getString("url", "");
        if (!url.isEmpty()) web.loadUrl(url);
    }

    private void askUrl() {
        if (dialog != null && dialog.isShowing()) return;
        final String saved = prefs.getString("url", "");
        final EditText in = new EditText(this);
        in.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        in.setSingleLine(true);
        in.setText(saved.isEmpty() ? "http://" : saved);
        in.setSelection(in.getText().length());
        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("ที่อยู่ Player  (เช่น http://10.4.103.10:3000/player)")
                .setView(in)
                .setCancelable(!saved.isEmpty())
                .setPositiveButton("บันทึก", (d, w) -> {
                    String u = in.getText().toString().trim();
                    if (!u.startsWith("http")) u = "http://" + u;
                    prefs.edit().putString("url", u).apply();
                    load();
                });
        if (!saved.isEmpty()) b.setNegativeButton("ยกเลิก", null);
        dialog = b.show();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            askUrl();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onBackPressed() {
        // kiosk: ไม่ให้ออกจากแอปด้วยปุ่ม Back
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    @Override
    protected void onDestroy() {
        ui.removeCallbacks(retry);
        if (web != null) web.destroy();
        super.onDestroy();
    }
}
