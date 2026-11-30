package com.awradi.app;
import android.os.Bundle;
import com.getcapacitor.BridgeActivity;
public class MainActivity extends BridgeActivity {
 @Override public void onCreate(Bundle savedInstanceState){registerPlugin(AwradiReminder.class);super.onCreate(savedInstanceState);try{ReminderReceiver.scheduleNext(this);}catch(Exception ignored){}try{DhikrReminder.restore(this);}catch(Exception ignored){}}
}
