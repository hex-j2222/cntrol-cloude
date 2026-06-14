package com.myapp.app.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.Settings;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.myapp.app.R;
import com.myapp.app.service.PersistentService;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final int REQ_PERMISSIONS = 100;
    private static final int REQ_MANAGE_STORAGE = 101;
    private static final int REQ_BATTERY = 102;

    private GestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupGesture();
        setupButtons();
        startPersistentService();
        requestAllPermissions();
    }

    // ─── السحب من اليمين يفتح القائمة ───────────────────────────
    private void setupGesture() {
        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            private static final int SWIPE_MIN_DISTANCE = 80;
            private static final int SWIPE_MAX_OFF_PATH = 250;
            private static final int SWIPE_THRESHOLD_VELOCITY = 200;

            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2,
                                   float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;
                float diffY = Math.abs(e1.getY() - e2.getY());
                float diffX = e2.getX() - e1.getX();
                // سحب من اليمين إلى اليسار (RTL: من اليسار إلى اليمين يفتح القائمة)
                if (diffY < SWIPE_MAX_OFF_PATH && Math.abs(diffX) > SWIPE_MIN_DISTANCE
                        && Math.abs(velocityX) > SWIPE_THRESHOLD_VELOCITY) {
                    // سحب من اليمين (diffX موجب = من يسار لليمين في الشاشة)
                    if (diffX > 0) {
                        openMenu();
                    }
                }
                return false;
            }
        });

        // تطبيق على الـ root view
        View root = findViewById(R.id.root_view);
        root.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return false;
        });
    }

    private void setupButtons() {
        // زر القائمة (أيقونة ثلاثة خطوط)
        ImageButton btnMenu = findViewById(R.id.btn_menu);
        btnMenu.setOnClickListener(v -> openMenu());

        // زر الميكروفون في شريط الإدخال
        ImageButton btnMic = findViewById(R.id.btn_mic);
        btnMic.setOnClickListener(v -> { /* لاحقاً */ });

        // زر إضافة
        ImageButton btnAdd = findViewById(R.id.btn_add);
        btnAdd.setOnClickListener(v -> { /* لاحقاً */ });

        // الخيارات الثلاثة
        LinearLayout optImage = findViewById(R.id.opt_image);
        LinearLayout optWrite = findViewById(R.id.opt_write);
        LinearLayout optSearch = findViewById(R.id.opt_search);

        if (optImage != null) optImage.setOnClickListener(v -> { /* لاحقاً */ });
        if (optWrite != null) optWrite.setOnClickListener(v -> { /* لاحقاً */ });
        if (optSearch != null) optSearch.setOnClickListener(v -> { /* لاحقاً */ });
    }

    private void openMenu() {
        Intent intent = new Intent(this, MenuActivity.class);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_left, R.anim.stay);
    }

    private void startPersistentService() {
        Intent serviceIntent = new Intent(this, PersistentService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
    }

    // ─── طلب الصلاحيات كـ system dialogs فوق الواجهة ───────────
    private void requestAllPermissions() {
        List<String> needed = new ArrayList<>();

        // الكاميرا
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED)
            needed.add(Manifest.permission.CAMERA);

        // الموقع
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED)
            needed.add(Manifest.permission.ACCESS_FINE_LOCATION);

        // الملفات
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    != PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.READ_MEDIA_IMAGES);
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO)
                    != PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.READ_MEDIA_VIDEO);
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO)
                    != PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.READ_MEDIA_AUDIO);
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }

        // الإشعارات Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.POST_NOTIFICATIONS);
        }

        if (!needed.isEmpty()) {
            ActivityCompat.requestPermissions(this,
                    needed.toArray(new String[0]), REQ_PERMISSIONS);
        } else {
            requestManageStorage();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_PERMISSIONS) {
            // بعد منح أو رفض - اطلب الموقع الخلفي بشكل منفصل (Android 10+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (ContextCompat.checkSelfPermission(this,
                        Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.ACCESS_BACKGROUND_LOCATION},
                            REQ_PERMISSIONS + 1);
                    return;
                }
            }
            requestManageStorage();
        } else if (requestCode == REQ_PERMISSIONS + 1) {
            requestManageStorage();
        }
    }

    private void requestManageStorage() {
        // Android 11+ - طلب MANAGE_EXTERNAL_STORAGE عبر صفحة الإعدادات
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    Intent intent = new Intent(
                            Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                            Uri.parse("package:" + getPackageName()));
                    startActivityForResult(intent, REQ_MANAGE_STORAGE);
                } catch (Exception e) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                    startActivityForResult(intent, REQ_MANAGE_STORAGE);
                }
                return;
            }
        }
        requestBatteryOptimization();
    }

    private void requestBatteryOptimization() {
        // طلب إعفاء من توفير البطارية (للعمل الدائم في الخلفية)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent intent = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:" + getPackageName()));
            try {
                startActivityForResult(intent, REQ_BATTERY);
            } catch (Exception ignored) {}
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_MANAGE_STORAGE) {
            requestBatteryOptimization();
        }
        // بعد كل الطلبات التطبيق يبقى مفتوحاً ويعمل
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        gestureDetector.onTouchEvent(event);
        return super.onTouchEvent(event);
    }
}
