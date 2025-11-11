package com.emperor.phonelock;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

public class LockService extends Service {
    
    private static final String TAG = "EmperorLockService";
    private static final int SERVICE_ID = 999;
    
    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Lock Service Created");
        
        // بدء شاشة القفل
        startLockScreen();
    }
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Lock Service Started");
        
        // جعل الخدمة تعمل في الخلفية
        startForeground(SERVICE_ID, NotificationHelper.createNotification(this));
        
        // بدء شاشة القفل
        startLockScreen();
        
        return START_STICKY;
    }
    
    private void startLockScreen() {
        Intent lockIntent = new Intent(this, LockScreenActivity.class);
        lockIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(lockIntent);
    }
    
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "Lock Service Destroyed");
        
        // إعادة تشغيل الخدمة إذا تم إيقافها
        Intent restartIntent = new Intent(this, LockService.class);
        startService(restartIntent);
    }
}