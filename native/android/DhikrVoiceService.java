package com.awradi.app;
import android.app.*;
import android.content.*;
import android.media.AudioAttributes;
import android.os.*;
import android.speech.tts.*;
import java.util.*;
public class DhikrVoiceService extends Service{
 TextToSpeech tts;Handler handler=new Handler(Looper.getMainLooper());boolean finished=false;String word;int id;
 @Override public IBinder onBind(Intent i){return null;}
 @Override public int onStartCommand(Intent i,int flags,int startId){
  if(i==null){stopSelf();return START_NOT_STICKY;}if(tts!=null){tts.stop();tts.shutdown();tts=null;}handler.removeCallbacksAndMessages(null);finished=false;word=i.getStringExtra("word");id=i.getIntExtra("id",3);
  String channel="awradi_voice_service";NotificationManager nm=getSystemService(NotificationManager.class);
  if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel(channel,"تشغيل الذكر الصوتي",NotificationManager.IMPORTANCE_LOW);ch.setSound(null,null);nm.createNotificationChannel(ch);}
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,channel):new Notification.Builder(this);startForeground(45,b.setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle("أورادي").setContentText(word).build());
  handler.postDelayed(()->finish(true),12000);
  tts=new TextToSpeech(this,status->handler.post(()->{if(finished)return;if(status!=TextToSpeech.SUCCESS||tts==null){finish(true);return;}try{
   if(!DhikrReminder.canSpeak(this,nm)){finish(false);return;}
   Voice best=null;for(Voice v:tts.getVoices())if("ar".equals(v.getLocale().getLanguage())&&!v.isNetworkConnectionRequired()){best=v;break;}
   if(best==null||tts.setVoice(best)!=TextToSpeech.SUCCESS){finish(true);return;}
   tts.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
   tts.setOnUtteranceProgressListener(new UtteranceProgressListener(){public void onStart(String s){}public void onDone(String s){handler.post(()->finish(false));}public void onError(String s){handler.post(()->finish(true));}});
   if(tts.speak(word,TextToSpeech.QUEUE_FLUSH,null,"dhikr")!=TextToSpeech.SUCCESS)finish(true);
  }catch(Exception e){finish(true);}}));return START_NOT_STICKY;
 }
 void finish(boolean fallback){if(finished)return;finished=true;if(fallback&&DhikrReminder.canSpeak(this,getSystemService(NotificationManager.class)))DhikrReminder.notify(this,id,word,"tone");stopForeground(true);stopSelf();}
 @Override public void onDestroy(){finished=true;handler.removeCallbacksAndMessages(null);if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
