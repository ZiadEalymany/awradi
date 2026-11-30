package com.awradi.app;
import android.app.*;
import android.content.*;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import org.json.*;
import java.util.*;
public final class DhikrReminder {
 static final String[] WORDS={"أستغفر الله العظيم","اللهم صل وسلم على نبينا محمد","سبحان الله وبحمده","الحمد لله","لا إله إلا الله","الله أكبر","لا حول ولا قوة إلا بالله"};
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("awradi_dhikr",Context.MODE_PRIVATE);}
 static int minute(String s){if(!s.matches("[0-9]{2}:[0-9]{2}"))throw new IllegalArgumentException("Invalid time");int h=Integer.parseInt(s.substring(0,2)),m=Integer.parseInt(s.substring(3));if(h>23||m>59)throw new IllegalArgumentException("Invalid time");return h*60+m;}
 static JSONObject validate(String raw)throws Exception{
  JSONObject d=new JSONObject(raw);int n=d.getInt("minutes");JSONArray a=d.getJSONArray("selected");if(n<1||n>1440||a.length()==0||a.length()>7)throw new IllegalArgumentException("Invalid interval or selection");
  for(int i=0;i<a.length();i++){int j=a.getInt(i);if(j<0||j>=WORDS.length)throw new IllegalArgumentException("Invalid dhikr");}
  if(!Arrays.asList("random","ordered").contains(d.getString("order"))||!Arrays.asList("tone","voice","silent").contains(d.getString("sound")))throw new IllegalArgumentException("Invalid mode");
  if(d.getBoolean("quiet")&&minute(d.getString("start"))==minute(d.getString("end")))throw new IllegalArgumentException("Invalid quiet hours");
  return d;
 }
 static boolean quiet(JSONObject d,long at)throws Exception{
  if(!d.optBoolean("quiet"))return false;Calendar c=Calendar.getInstance();c.setTimeInMillis(at);int m=c.get(Calendar.HOUR_OF_DAY)*60+c.get(Calendar.MINUTE),s=minute(d.getString("start")),e=minute(d.getString("end"));return s<e?m>=s&&m<e:m>=s||m<e;
 }
 static long next(JSONObject d,long now)throws Exception{
  long at=now+d.getInt("minutes")*60000L;if(!quiet(d,at))return at;
  Calendar c=Calendar.getInstance();c.setTimeInMillis(at);int e=minute(d.getString("end"));c.set(Calendar.HOUR_OF_DAY,e/60);c.set(Calendar.MINUTE,e%60);c.set(Calendar.SECOND,0);c.set(Calendar.MILLISECOND,0);if(c.getTimeInMillis()<=at)c.add(Calendar.DAY_OF_YEAR,1);return c.getTimeInMillis();
 }
 static void configure(Context c,String raw,boolean test)throws Exception{
  JSONObject d=validate(raw);SharedPreferences p=prefs(c);
  if(test){p.edit().putString("test",d.toString()).apply();ReminderReceiver.set(c,4,System.currentTimeMillis()+10000);return;}
  ReminderReceiver.cancel(c,3);p.edit().putString("config",d.toString()).putInt("index",0).remove("next").apply();
  if(d.optBoolean("enabled"))schedule(c,d,next(d,System.currentTimeMillis()));
 }
 static void schedule(Context c,JSONObject d,long at){ReminderReceiver.set(c,3,at);prefs(c).edit().putLong("next",at).commit();}
 static void restore(Context c)throws Exception{
  SharedPreferences p=prefs(c);JSONObject d=new JSONObject(p.getString("config","{}"));if(!d.optBoolean("enabled") )return;long now=System.currentTimeMillis(),at=p.getLong("next",0);schedule(c,d,at>now&&!quiet(d,at)?at:(at>0&&at<=now&&!quiet(d,now)?now+5000:next(d,now)));
 }
 static void deliver(Context c,int id){try{
  SharedPreferences p=prefs(c);JSONObject d=new JSONObject(p.getString(id==4?"test":"config","{}"));long now=System.currentTimeMillis();
  if(id==3){if(!d.optBoolean("enabled"))return;long expected=p.getLong("next",0); if(expected>now+2000)return; p.edit().putLong("lastReceived",now).apply(); long period=d.getInt("minutes")*60000L; long base=expected>0&&expected<=now?expected:now; long anchor=base+((now-base)/period)*period; schedule(c,d,next(d,anchor));if(quiet(d,now))return;}
  JSONArray a=d.getJSONArray("selected");int index=d.optString("order").equals("ordered")?Math.floorMod(p.getInt("index",0),a.length()):new Random().nextInt(a.length());if(id==3)p.edit().putInt("index",(index+1)%a.length()).apply();
  String word=WORDS[a.getInt(index)],sound=d.getString("sound");
  NotificationManager nm=c.getSystemService(NotificationManager.class);if(!nm.areNotificationsEnabled()){p.edit().putString("lastError","Notifications disabled").apply();return;}
  if(sound.equals("voice"))notify(c,id,word,"voice");else notify(c,id,word,sound.equals("silent")?"silent":"tone"); if(id==3)p.edit().putLong("lastPosted",now).remove("lastError").apply();
 }catch(Exception e){android.util.Log.e("Awradi","Dhikr delivery failed",e);prefs(c).edit().putString("lastError","Reminder processing failed").apply();try{restore(c);}catch(Exception retry){android.util.Log.e("Awradi","Recovery failed",retry);}}}
 static boolean canSpeak(Context c,NotificationManager nm){
  AudioManager a=c.getSystemService(AudioManager.class);
  return a.getRingerMode()==AudioManager.RINGER_MODE_NORMAL&&(Build.VERSION.SDK_INT<23||nm.getCurrentInterruptionFilter()==NotificationManager.INTERRUPTION_FILTER_ALL);
 }
 static void notify(Context c,int id,String word,String mode){
  NotificationManager nm=c.getSystemService(NotificationManager.class);boolean silent=mode.equals("silent"); int idx=Arrays.asList(WORDS).indexOf(word); int res=mode.equals("voice")?c.getResources().getIdentifier("dhikr_"+idx,"raw",c.getPackageName()):0; android.net.Uri soundUri=res!=0?android.net.Uri.parse("android.resource://"+c.getPackageName()+"/raw/dhikr_"+idx):Settings.System.DEFAULT_NOTIFICATION_URI; String channel=res!=0?"awradi_recording_"+idx+"_v2":"awradi_dhikr_"+(silent?"silent":"tone")+"_v1";
  if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel(channel,silent?"أذكار - صامت":res!=0?"أذكار - "+word:"أذكار - نغمة",silent?NotificationManager.IMPORTANCE_DEFAULT:NotificationManager.IMPORTANCE_HIGH);if(silent){ch.setSound(null,null);ch.enableVibration(false);}else{ch.setSound(soundUri,new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build());ch.enableVibration(true);}nm.createNotificationChannel(ch);}
  Intent launch=c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());PendingIntent open=PendingIntent.getActivity(c,0,launch,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,channel):new Notification.Builder(c);
  b.setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle(id==4?"أورادي - اختبار الذكر":"أورادي - تذكير بالذكر").setContentText(word).setStyle(new Notification.BigTextStyle().bigText(word)).setContentIntent(open).setAutoCancel(true);if(Build.VERSION.SDK_INT<26){if(silent)b.setDefaults(0);else b.setSound(soundUri).setDefaults(Notification.DEFAULT_VIBRATE).setPriority(Notification.PRIORITY_HIGH);}nm.notify(id,b.build());
 }

}
