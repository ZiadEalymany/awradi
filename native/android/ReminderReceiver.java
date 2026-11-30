package com.awradi.app;
import android.app.*;
import android.content.*;
import android.os.Build;
import java.util.Calendar;
public class ReminderReceiver extends BroadcastReceiver {
 static android.content.SharedPreferences prefs(Context c){return c.getSharedPreferences("awradi_reminders",Context.MODE_PRIVATE);}
 static AlarmManager alarms(Context c){return c.getSystemService(AlarmManager.class);}
 static boolean exact(Context c){return Build.VERSION.SDK_INT<31||alarms(c).canScheduleExactAlarms();}
 static PendingIntent pending(Context c,int id){Intent i=new Intent(c,ReminderReceiver.class).setAction("com.awradi.app.REMINDER."+id).putExtra("id",id);return PendingIntent.getBroadcast(c,id,i,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);}
 static void cancel(Context c,int id){alarms(c).cancel(pending(c,id));}
 static void set(Context c,int id,long at){try{if(exact(c)){alarms(c).setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pending(c,id));return;}}catch(SecurityException e){android.util.Log.w("Awradi","Exact alarm unavailable",e);}alarms(c).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pending(c,id));}
 static void scheduleNext(Context c){
  if(!prefs(c).getBoolean("enabled",false))return;
  Calendar next=Calendar.getInstance();next.set(Calendar.HOUR_OF_DAY,prefs(c).getInt("hour",8));next.set(Calendar.MINUTE,prefs(c).getInt("minute",0));next.set(Calendar.SECOND,0);next.set(Calendar.MILLISECOND,0);
  if(next.getTimeInMillis()<=System.currentTimeMillis())next.add(Calendar.DAY_OF_YEAR,1);
  set(c,1,next.getTimeInMillis());prefs(c).edit().putLong("next",next.getTimeInMillis()).apply();
 }
 @Override public void onReceive(Context c,Intent i){
  String action=i.getAction();if(action==null)return;
  if(!action.startsWith("com.awradi.app.REMINDER.")){try{scheduleNext(c);}catch(Exception e){android.util.Log.e("Awradi","Alarm recovery failed",e);}try{DhikrReminder.restore(c);}catch(Exception e){android.util.Log.e("Awradi","Alarm recovery failed",e);}return;}
  int id=i.getIntExtra("id",0);if(id==3||id==4){DhikrReminder.deliver(c,id);return;}if(id!=1&&id!=2)return;
  if(id==1){if(!prefs(c).getBoolean("enabled",false))return;try{scheduleNext(c);}catch(Exception e){android.util.Log.e("Awradi","Alarm recovery failed",e);}}
  NotificationManager nm=c.getSystemService(NotificationManager.class);
  String channel="awradi_daily_v2";
  if(Build.VERSION.SDK_INT>=26){NotificationChannel ch=new NotificationChannel(channel,"تذكيرات أورادي",NotificationManager.IMPORTANCE_HIGH);ch.enableVibration(true);nm.createNotificationChannel(ch);}
  Intent launch=c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
  PendingIntent open=PendingIntent.getActivity(c,0,launch,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(c,channel):new Notification.Builder(c);
  b.setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle(id==2?"أورادي - إشعار تجريبي":"أورادي اليومية").setContentText(id==2?"تم إرسال التذكير التجريبي":"حان موعد أورادك اليومية").setContentIntent(open).setAutoCancel(true).setPriority(Notification.PRIORITY_HIGH).setDefaults(Notification.DEFAULT_ALL);
  if(nm.areNotificationsEnabled())nm.notify(id,b.build());
 }
}
