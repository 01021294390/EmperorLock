package com.emperor.phonelock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class BootReceiver extends BroadcastReceiver {
    
    private static final String TAG = "EmperorBootReceiver";
    
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        Log.d(TAG, "Boot received: " + action);
        
        if (Intent.ACTION_BOOT_COMPLETED.equals(action) ||
            Intent.ACTION_QUICKBOOT_POWERON.equals(action) ||
            Intent.ACTION_SCREEN_ON.equals(action)) {
            
            // بدء خدمة القفل بعد التشغيل
            Intent lockIntent = new Intent(context, LockService.class);
            context.startService(lockIntent);
            
            // بدء شاشة القفل
            Intent activityIntent = new Intent(context, LockScreenActivity.class);
            activityIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(activityIntent);
        }
    }
}