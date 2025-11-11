package com.emperor.phonelock;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.PowerManager;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class LockScreenActivity extends Activity {
    
    private static final String PASSWORD = "01064996771";
    private EditText passwordInput;
    private Button unlockButton;
    private PowerManager.WakeLock wakeLock;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // إعدادات النافذة
        setupWindow();
        
        // منع إغلاق الشاشة
        acquireWakeLock();
        
        // عرض واجهة القفل
        setupLockScreen();
        
        // بدء الخدمة
        startService(new Intent(this, LockService.class));
    }
    
    private void setupWindow() {
        // جعل النافذة فوق كل شيء
        getWindow().addFlags(
            WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD |
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED |
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON |
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        );
        
        // إعداد واجهة المستخدم
        setContentView(R.layout.activity_lock);
    }
    
    private void acquireWakeLock() {
        PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
        wakeLock = powerManager.newWakeLock(
            PowerManager.FULL_WAKE_LOCK |
            PowerManager.ACQUIRE_CAUSES_WAKEUP |
            PowerManager.ON_AFTER_RELEASE,
            "EmperorLock:WakeLock"
        );
        wakeLock.acquire();
    }
    
    private void setupLockScreen() {
        passwordInput = findViewById(R.id.password_input);
        unlockButton = findViewById(R.id.unlock_button);
        TextView messageText = findViewById(R.id.message_text);
        
        // تعيين الرسالة الجديدة
        messageText.setText("كسمك علشان تعرف انت بتكلم مين");
        
        // زر فتح القفل
        unlockButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkPassword();
            }
        });
        
        // فتح القفل عند الضغط على Enter
        passwordInput.setOnKeyListener(new View.OnKeyListener() {
            @Override
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_UP) {
                    checkPassword();
                    return true;
                }
                return false;
            }
        });
    }
    
    private void checkPassword() {
        String input = passwordInput.getText().toString().trim();
        
        if (input.equals(PASSWORD)) {
            // كلمة السر صحيحة - فتح القفل
            unlockDevice();
        } else {
            // كلمة السر خاطئة
            Toast.makeText(this, "❌ كلمة السر خاطئة!", Toast.LENGTH_SHORT).show();
            passwordInput.setText("");
            passwordInput.requestFocus();
        }
    }
    
    private void unlockDevice() {
        // إطلاق قفل الشاشة
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
        }
        
        // إيقاف الخدمة
        stopService(new Intent(this, LockService.class));
        
        // إنهاء النشاط
        finish();
        
        // إعادة تشغيل الشاشة الرئيسية
        Intent homeIntent = new Intent(Intent.ACTION_MAIN);
        homeIntent.addCategory(Intent.CATEGORY_HOME);
        homeIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(homeIntent);
    }
    
    @Override
    public void onBackPressed() {
        // منع الرجوع للخلف
        Toast.makeText(this, "🔒 لا يمكنك الخروج!", Toast.LENGTH_SHORT).show();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
        }
    }
}