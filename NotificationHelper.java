package com.emperor.phonelock;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

public class NotificationHelper {
    
    private static final String CHANNEL_ID = "emperor_lock_channel";
    private static final String CHANNEL_NAME = "System Security Service";
    
    public static Notification createNotification(Context context) {
        createNotificationChannel(context);
        
        Notification.Builder builder;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder = new Notification.Builder(context, CHANNEL_ID);
        } else {
            builder = new Notification.Builder(context);
        }
        
        builder.setContentTitle("🔒 نظام الإمبراطور نشط")
               .setContentText("كسمك علشان تعرف انت بتكلم مين")
               .setSmallIcon(android.R.drawable.ic_lock_lock)
               .setPriority(Notification.PRIORITY_HIGH)
               .setOngoing(true)
               .setAutoCancel(false);
        
        return builder.build();
    }
    
    private static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("خدمة حماية نظام الإمبراطور");
            channel.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            
            NotificationManager manager = 
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }
}