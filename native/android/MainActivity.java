package com.awradi.app;
import android.os.Bundle;
import com.getcapacitor.BridgeActivity;
public class MainActivity extends BridgeActivity {
 @Override public void onCreate(Bundle savedInstanceState){registerPlugin(AwradiReminder.class);super.onCreate(savedInstanceState);try{ReminderReceiver.scheduleNext(this);}catch(Exception e){android.util.Log.e("Awradi","Alarm recovery failed",e);}try{DhikrReminder.restore(this);}catch(Exception e){android.util.Log.e("Awradi","Alarm recovery failed",e);}}
 @Override public void onResume(){super.onResume();try{DhikrReminder.restore(this);}catch(Exception e){android.util.Log.e("Awradi","Resume recovery failed",e);}}
}
