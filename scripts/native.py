from pathlib import Path
import shutil,re
p=Path('android/app/src/main')
for f in Path('native/android').glob('*.java'):
    shutil.copyfile(f,p/'java/com/awradi/app'/f.name)
m=p/'AndroidManifest.xml'
s=m.read_text()
for perm in ['SCHEDULE_EXACT_ALARM','POST_NOTIFICATIONS','RECEIVE_BOOT_COMPLETED','FOREGROUND_SERVICE','FOREGROUND_SERVICE_MEDIA_PLAYBACK']:
    if 'android.permission.'+perm not in s:
        s=s.replace('</manifest>','<uses-permission android:name="android.permission.'+perm+'" />\n</manifest>')
s=s.replace('</application>','''<receiver android:name=".ReminderReceiver" android:exported="false">
<intent-filter><action android:name="android.intent.action.BOOT_COMPLETED"/><action android:name="android.intent.action.MY_PACKAGE_REPLACED"/><action android:name="android.intent.action.TIME_SET"/><action android:name="android.intent.action.TIMEZONE_CHANGED"/><action android:name="android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"/></intent-filter>
</receiver><service android:name=".DhikrVoiceService" android:exported="false" android:foregroundServiceType="mediaPlayback" /></application>''')
s=s.replace('</manifest>', '<queries><intent><action android:name="android.intent.action.TTS_SERVICE" /></intent></queries></manifest>') if 'android.intent.action.TTS_SERVICE' not in s else s
m.write_text(s)
g=Path('android/app/build.gradle')
s=g.read_text()
s=re.sub(r'versionCode\s+\d+', 'versionCode 104',s)
s=re.sub(r'versionName\s+"[^"]+"','versionName "1.1.2"',s)
g.write_text(s)
