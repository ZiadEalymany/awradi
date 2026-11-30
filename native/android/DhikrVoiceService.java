package com.awradi.app;
import android.app.*;
import android.content.*;
import android.media.*;
import android.os.*;
public class DhikrVoiceService extends Service {
 MediaPlayer player; Handler handler=new Handler(Looper.getMainLooper()); boolean finished; String word; int id;
 @Override public IBinder onBind(Intent i){return null;}
 @Override public int onStartCommand(Intent i,int flags,int startId){
  if(i==null){stopSelf();return START_NOT_STICKY;}
  release();handler.removeCallbacksAndMessages(null);finished=false;word=i.getStringExtra("word");id=i.getIntExtra("id",3);
  NotificationManager nm=getSystemService(NotificationManager.class);String channel="awradi_voice_service";
  if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel(channel,"تشغيل الذكر الصوتي",NotificationManager.IMPORTANCE_LOW);ch.setSound(null,null);nm.createNotificationChannel(ch);}
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,channel):new Notification.Builder(this);
  startForeground(45,b.setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle("أورادي").setContentText(word).build());
  try {
   if(!DhikrReminder.canSpeak(this,nm)){finish(false);return START_NOT_STICKY;}
   int idx=java.util.Arrays.asList(DhikrReminder.WORDS).indexOf(word);
   int res=getResources().getIdentifier("dhikr_"+idx,"raw",getPackageName());
   if(res==0){finish(true);return START_NOT_STICKY;}
   player=MediaPlayer.create(this,res,new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build(),0);
   if(player==null){finish(true);return START_NOT_STICKY;}
   player.setOnCompletionListener(p->finish(false));player.setOnErrorListener((p,w,e)->{finish(true);return true;});
   handler.postDelayed(()->finish(false),30000);player.start();
  }catch(Exception e){finish(true);}
  return START_NOT_STICKY;
 }
 void release(){if(player!=null){player.release();player=null;}}
 void finish(boolean fallback){if(finished)return;finished=true;handler.removeCallbacksAndMessages(null);release();if(fallback&&DhikrReminder.canSpeak(this,getSystemService(NotificationManager.class)))DhikrReminder.notify(this,id,word,"tone");stopForeground(true);stopSelf();}
 @Override public void onDestroy(){finished=true;handler.removeCallbacksAndMessages(null);release();super.onDestroy();}
}
