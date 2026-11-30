package com.awradi.app;
import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import com.getcapacitor.*;
import com.getcapacitor.annotation.*;
@CapacitorPlugin(name="AwradiReminder", permissions={@Permission(alias="notify",strings={Manifest.permission.POST_NOTIFICATIONS})})
public class AwradiReminder extends Plugin {
 private boolean ready(PluginCall c) {
  if(Build.VERSION.SDK_INT>=33 && getPermissionState("notify")!=PermissionState.GRANTED){requestPermissionForAlias("notify",c,"permissionResult");return false;}
  if(!getContext().getSystemService(NotificationManager.class).areNotificationsEnabled()){JSObject o=new JSObject();o.put("scheduled",false);c.resolve(o);return false;}
  return true;
 }
 @PermissionCallback private void permissionResult(PluginCall c){if(getPermissionState("notify")==PermissionState.GRANTED){if("test".equals(c.getMethodName()))test(c);else if("configureDhikr".equals(c.getMethodName()))configureDhikr(c);else if("testDhikr".equals(c.getMethodName()))testDhikr(c);else schedule(c);}else{JSObject o=new JSObject();o.put("scheduled",false);c.resolve(o);}}
 @PluginMethod public void schedule(PluginCall c){
  Integer h=c.getInt("hour"),m=c.getInt("minute");if(h==null||m==null||h<0||h>23||m<0||m>59){c.reject("Invalid time");return;}
  if(!ready(c))return;
  try{Context x=getContext();ReminderReceiver.prefs(x).edit().putBoolean("enabled",true).putInt("hour",h).putInt("minute",m).apply();ReminderReceiver.scheduleNext(x);JSObject o=new JSObject();o.put("scheduled",true);c.resolve(o);}catch(Exception e){c.reject(e.getMessage());}
 }
 @PluginMethod public void test(PluginCall c){if(!ready(c))return;try{ReminderReceiver.set(getContext(),2,System.currentTimeMillis()+10000);JSObject o=new JSObject();o.put("scheduled",true);c.resolve(o);}catch(Exception e){c.reject(e.getMessage());}}
 @PluginMethod public void cancel(PluginCall c){Context x=getContext();ReminderReceiver.prefs(x).edit().putBoolean("enabled",false).remove("next").apply();ReminderReceiver.cancel(x,1);c.resolve();}
 @PluginMethod public void status(PluginCall c){Context x=getContext();JSObject o=new JSObject();o.put("exact",ReminderReceiver.exact(x));o.put("notifications",x.getSystemService(NotificationManager.class).areNotificationsEnabled());o.put("enabled",ReminderReceiver.prefs(x).getBoolean("enabled",false));o.put("nextAt",ReminderReceiver.prefs(x).getLong("next",0));c.resolve(o);}
 @PluginMethod public void configureDhikr(PluginCall c){
  boolean enabled=Boolean.TRUE.equals(c.getBoolean("enabled"));
  if(enabled&&!ready(c))return;
  try{DhikrReminder.configure(getContext(),c.getData().toString(),false);JSObject o=new JSObject();o.put("scheduled",true);c.resolve(o);}catch(Exception e){c.reject(e.getMessage());}
 }
 @PluginMethod public void testDhikr(PluginCall c){
  if(!ready(c))return;
  try{DhikrReminder.configure(getContext(),c.getData().toString(),true);JSObject o=new JSObject();o.put("scheduled",true);c.resolve(o);}catch(Exception e){c.reject(e.getMessage());}
 }
 @PluginMethod public void requestExact(PluginCall c){try{if(Build.VERSION.SDK_INT>=31&&!ReminderReceiver.exact(getContext()))getActivity().startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,Uri.parse("package:"+getContext().getPackageName())));c.resolve();}catch(Exception e){c.reject("Cannot open alarm settings");}}
 @PluginMethod public void dhikrStatus(PluginCall c){Context x=getContext();android.content.SharedPreferences p=DhikrReminder.prefs(x);JSObject o=new JSObject();o.put("exact",ReminderReceiver.exact(x));o.put("notifications",x.getSystemService(NotificationManager.class).areNotificationsEnabled());o.put("nextAt",p.getLong("next",0));o.put("lastPosted",p.getLong("lastPosted",0));o.put("lastError",p.getString("lastError",""));o.put("batteryRestricted",Build.VERSION.SDK_INT>=28&&x.getSystemService(ActivityManager.class).isBackgroundRestricted());c.resolve(o);}
}
