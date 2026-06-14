package com.myapp.app.ui;

import android.os.Bundle;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.myapp.app.R;

public class MenuActivity extends AppCompatActivity {

    private GestureDetector gestureDetector;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        setupGesture();
        setupClicks();
    }

    private void setupGesture() {
        gestureDetector = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2,
                                   float velocityX, float velocityY) {
                if (e1 == null || e2 == null) return false;
                float diffX = e2.getX() - e1.getX();
                float diffY = Math.abs(e1.getY() - e2.getY());
                // سحب من اليسار إلى اليمين = إغلاق القائمة
                if (diffX < -80 && diffY < 250 && Math.abs(velocityX) > 200) {
                    closeMenu();
                }
                return false;
            }
        });

        View root = findViewById(R.id.menu_root);
        root.setOnTouchListener((v, event) -> {
            gestureDetector.onTouchEvent(event);
            return false;
        });
    }

    private void setupClicks() {
        // عناصر القائمة - لاحقاً
        int[] ids = {R.id.menu_library, R.id.menu_projects, R.id.menu_apps, R.id.menu_more};
        for (int id : ids) {
            View v = findViewById(id);
            if (v != null) v.setOnClickListener(view -> { /* لاحقاً */ });
        }

        // زر الدردشة الجديدة
        View btnChat = findViewById(R.id.btn_new_chat);
        if (btnChat != null) btnChat.setOnClickListener(v -> closeMenu());
    }

    private void closeMenu() {
        finish();
        overridePendingTransition(R.anim.stay, R.anim.slide_out_left);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        gestureDetector.onTouchEvent(event);
        return super.onTouchEvent(event);
    }

    @Override
    public void onBackPressed() {
        closeMenu();
    }
}
