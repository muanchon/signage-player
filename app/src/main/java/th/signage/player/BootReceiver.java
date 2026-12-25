package th.signage.player;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** เปิด Player อัตโนมัติเมื่อจอบูตเสร็จ */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Intent launch = new Intent(context, MainActivity.class);
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(launch);
    }
}
