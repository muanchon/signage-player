Signage Player (Android APK)  — ซอร์สโปรเจกต์
============================================
แอปนี้คือ WebView เต็มจอที่เปิดหน้า http://IP-ของ-PC:3000/player ให้อัตโนมัติ
(ใช้ server ตัวเดิมที่ให้ไปแล้ว ไม่ต้องแก้อะไรฝั่ง server)

ฟีเจอร์: เต็มจอ/ซ่อนแถบระบบ, จอไม่ดับ, เล่นวิดีโออัตโนมัติ, เปิดเองตอนบูต,
ลองเชื่อมต่อใหม่ทุก 10 วินาทีถ้า server ยังไม่พร้อม, สร้าง WebView ใหม่ถ้าค้าง,
ปุ่ม Back ไม่ออกจากแอป, ตั้งเป็น Launcher หลักของจอได้

วิธีสร้าง APK (เลือกอย่างใดอย่างหนึ่ง)
---------------------------------------
A) Android Studio (บน PC Windows 10)
   1. ติดตั้ง Android Studio จาก https://developer.android.com/studio
   2. File > Open > เลือกโฟลเดอร์ signage-player-android  แล้วรอ Gradle Sync เสร็จ (ต้องต่ออินเทอร์เน็ต)
   3. เมนู Build > Build Bundle(s) / APK(s) > Build APK(s)
   4. ไฟล์อยู่ที่ app\build\outputs\apk\debug\app-debug.apk

B) GitHub Actions (ไม่ต้องลงโปรแกรมอะไร)
   1. สร้าง repository ใหม่บน github.com แล้วอัปโหลดไฟล์ทั้งหมดในโฟลเดอร์นี้ (รวมโฟลเดอร์ .github)
   2. แท็บ Actions > Build APK > Run workflow
   3. เมื่อเสร็จ ดาวน์โหลดไฟล์ signage-player-apk จากหน้า run

วิธีติดตั้งบนจอ
---------------
 - คัดลอก app-debug.apk ใส่ USB แล้วเปิดด้วย File Manager บนจอ (ต้องอนุญาต "Install unknown apps")
   หรือใช้ adb:  adb connect 10.4.103.73:5555  แล้ว  adb install app-debug.apk
 - เปิดแอป ครั้งแรกจะถามที่อยู่ Player ให้กรอก เช่น  http://IP-ของ-PC:3000/player
 - จะขึ้นรหัส 6 หลัก ให้เอาไปจับคู่ในหน้าแอดมินเหมือนเดิม
 - เปลี่ยนที่อยู่ภายหลัง: แตะมุมซ้ายบนของจอ 5 ครั้งติดกัน (หรือกดปุ่ม Menu บนรีโมต)
 - ให้เปิดเองตอนบูต: เปิดแอปครั้งแรกไว้ 1 ครั้ง (ระบบถึงจะอนุญาตให้รับ BOOT_COMPLETED)
   และถ้าจอมีหน้า Launcher ของผู้ผลิต ให้กด Home แล้วเลือก "Signage Player" > Always
