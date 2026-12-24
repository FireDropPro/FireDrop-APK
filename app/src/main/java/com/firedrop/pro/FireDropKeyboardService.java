package com.firedrop.pro;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class FireDropKeyboardService extends InputMethodService {
    private boolean isAutoFiring = false;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Handler numberTimerHandler = new Handler(Looper.getMainLooper());
    private int charIndex = 0;
    private String[] firePool = {"a","b","c","d","e","f","g","h","i","j","k","l","m","n","o","p","q","r","s","t","u","v","w","x","y","z"};

    private boolean isAuthorized() {
        SharedPreferences prefs = getSharedPreferences("FireDropPrefs", MODE_PRIVATE);
        String plan = prefs.getString("plan", "NONE");
        if (plan.equals("OWNER") || plan.equals("VIP")) return true;
        if (plan.equals("DEMO")) return System.currentTimeMillis() < prefs.getLong("expiry", 0);
        return false;
    }

    private Runnable sendNumberRunnable = () -> {
        int delay = getSharedPreferences("FireDropPrefs", MODE_PRIVATE).getInt("speed", 5);
        FireDropAccessibilityService.triggerInstantSend(delay);
    };

    private void onKeyPressed(String key, boolean isNumber) {
        if (!isAuthorized()) {
            Toast.makeText(this, "🔒 Locked! Open FireDrop App & Enter Code.", Toast.LENGTH_SHORT).show();
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        ic.commitText(key, 1);

        if (isNumber) {
            numberTimerHandler.removeCallbacks(sendNumberRunnable);
            numberTimerHandler.postDelayed(sendNumberRunnable, 80);
        } else {
            numberTimerHandler.removeCallbacks(sendNumberRunnable);
            int delay = getSharedPreferences("FireDropPrefs", MODE_PRIVATE).getInt("speed", 5);
            FireDropAccessibilityService.triggerInstantSend(delay);
        }
    }

    private Runnable autoFireRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isAutoFiring || !isAuthorized()) {
                isAutoFiring = false;
                return;
            }
            String ch = firePool[charIndex % firePool.length];
            charIndex++;
            onKeyPressed(ch, false);
            int delay = getSharedPreferences("FireDropPrefs", MODE_PRIVATE).getInt("speed", 10);
            handler.postDelayed(this, Math.max(15, delay + 15));
        }
    };

    @Override
    public View onCreateInputView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0D0718"));
        root.setPadding(8, 10, 8, 12);

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setPadding(4, 0, 4, 8);

        Button autoBtn = new Button(this);
        autoBtn.setText("⚡ AUTO-LOOP: OFF");
        autoBtn.setTextSize(12);
        autoBtn.setBackgroundColor(Color.parseColor("#1E1028"));
        autoBtn.setTextColor(Color.parseColor("#00FF88"));
        autoBtn.setLayoutParams(new LinearLayout.LayoutParams(0, 95, 1.5f));
        autoBtn.setOnClickListener(v -> {
            if (!isAuthorized()) {
                Toast.makeText(this, "🔒 Locked! Enter Code in FireDrop App.", Toast.LENGTH_SHORT).show();
                return;
            }
            isAutoFiring = !isAutoFiring;
            if (isAutoFiring) {
                autoBtn.setText("⏹ STOP LOOP");
                autoBtn.setBackgroundColor(Color.parseColor("#FF0055"));
                autoBtn.setTextColor(Color.WHITE);
                handler.post(autoFireRunnable);
            } else {
                autoBtn.setText("⚡ AUTO-LOOP: OFF");
                autoBtn.setBackgroundColor(Color.parseColor("#1E1028"));
                autoBtn.setTextColor(Color.parseColor("#00FF88"));
            }
        });

        Button delBtn = new Button(this);
        delBtn.setText("⌫ DEL");
        delBtn.setTextSize(12);
        delBtn.setBackgroundColor(Color.parseColor("#27272A"));
        delBtn.setTextColor(Color.WHITE);
        delBtn.setLayoutParams(new LinearLayout.LayoutParams(0, 95, 1f));
        delBtn.setOnClickListener(v -> {
            numberTimerHandler.removeCallbacks(sendNumberRunnable);
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1, 0);
        });

        topBar.addView(autoBtn);
        topBar.addView(delBtn);
        root.addView(topBar);

        String[] rows = {
            "1234567890",
            "qwertyuiop",
            "asdfghjkl",
            "zxcvbnm"
        };

        for (int r = 0; r < rows.length; r++) {
            String rowKeys = rows[r];
            boolean isNumRow = (r == 0);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);
            for (int i = 0; i < rowKeys.length(); i++) {
                String k = String.valueOf(rowKeys.charAt(i));
                Button btn = new Button(this);
                btn.setText(k.toUpperCase());
                btn.setTextColor(isNumRow ? Color.parseColor("#FFCC00") : Color.WHITE);
                btn.setTextSize(15);
                btn.setPadding(0, 0, 0, 0);
                btn.setBackgroundColor(Color.parseColor("#231536"));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 110, 1f);
                lp.setMargins(3, 3, 3, 3);
                btn.setLayoutParams(lp);
                btn.setOnClickListener(v -> onKeyPressed(k, isNumRow));
                row.addView(btn);
            }
            root.addView(row);
        }

        return root;
    }
}
