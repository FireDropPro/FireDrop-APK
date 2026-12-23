package com.firedrop.pro;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class FireDropKeyboardService extends InputMethodService {
    private boolean isFiring = false;
    private Handler handler = new Handler(Looper.getMainLooper());
    private int charIndex = 0;
    private String[] firePool = {"A","B","C","D","E","F","G","H","I","J","K","L","M","N","O","P","Q","R","S","T","U","V","W","X","Y","Z","1","2","3","4","5","6","7","8","9","0"};

    private boolean isAuthorized() {
        SharedPreferences prefs = getSharedPreferences("FireDropPrefs", MODE_PRIVATE);
        String plan = prefs.getString("plan", "NONE");
        if (plan.equals("OWNER") || plan.equals("VIP")) return true;
        if (plan.equals("DEMO")) return System.currentTimeMillis() < prefs.getLong("expiry", 0);
        return false;
    }

    private Runnable fireRunnable = new Runnable() {
        @Override
        public void run() {
            if (!isFiring || !isAuthorized()) {
                isFiring = false;
                return;
            }
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) {
                String ch = firePool[charIndex % firePool.length];
                charIndex++;
                ic.commitText(ch, 1);
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
            }
            int delay = getSharedPreferences("FireDropPrefs", MODE_PRIVATE).getInt("speed", 10);
            if (delay < 1) delay = 1;
            handler.postDelayed(this, delay);
        }
    };

    @Override
    public View onCreateInputView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0D0718"));
        root.setPadding(16, 20, 16, 20);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);

        Button fireBtn = new Button(this);
        fireBtn.setText("🔥 START AUTO-DROP 🔥");
        fireBtn.setBackgroundColor(Color.parseColor("#FF0055"));
        fireBtn.setTextColor(Color.WHITE);
        fireBtn.setLayoutParams(new LinearLayout.LayoutParams(0, 140, 2f));
        fireBtn.setOnClickListener(v -> {
            if (!isAuthorized()) {
                Toast.makeText(this, "🔒 Locked! Open FireDrop App & Enter Code.", Toast.LENGTH_SHORT).show();
                return;
            }
            isFiring = !isFiring;
            if (isFiring) {
                fireBtn.setText("⏹ STOP FIRE");
                fireBtn.setBackgroundColor(Color.parseColor("#22C55E"));
                handler.post(fireRunnable);
            } else {
                fireBtn.setText("🔥 START AUTO-DROP 🔥");
                fireBtn.setBackgroundColor(Color.parseColor("#FF0055"));
            }
        });

        Button delBtn = new Button(this);
        delBtn.setText("⌫ DEL");
        delBtn.setBackgroundColor(Color.parseColor("#27272A"));
        delBtn.setTextColor(Color.WHITE);
        delBtn.setLayoutParams(new LinearLayout.LayoutParams(0, 140, 1f));
        delBtn.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1, 0);
        });

        topRow.addView(fireBtn);
        topRow.addView(delBtn);
        root.addView(topRow);
        return root;
    }
}
