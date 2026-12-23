package com.firedrop.pro;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences("FireDropPrefs", MODE_PRIVATE);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(Color.parseColor("#090514"));
        layout.setPadding(50, 80, 50, 50);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView title = new TextView(this);
        title.setText("🔥 FIREDROP PRO v10.0 🔥");
        title.setTextColor(Color.parseColor("#FF7700"));
        title.setTextSize(26);
        title.setTypeface(null, Typeface.BOLD);
        layout.addView(title);

        TextView status = new TextView(this);
        status.setTextColor(Color.parseColor("#00FF88"));
        status.setTextSize(15);
        status.setPadding(0, 20, 0, 40);
        updateStatusText(prefs, status);
        layout.addView(status);

        EditText codeInput = new EditText(this);
        codeInput.setHint("Enter License or Demo Code");
        codeInput.setHintTextColor(Color.GRAY);
        codeInput.setTextColor(Color.WHITE);
        codeInput.setBackgroundColor(Color.parseColor("#1E1028"));
        codeInput.setPadding(35, 30, 35, 30);
        layout.addView(codeInput);

        Button activateBtn = new Button(this);
        activateBtn.setText("ACTIVATE ACCESS CODE");
        activateBtn.setBackgroundColor(Color.parseColor("#FF0055"));
        activateBtn.setTextColor(Color.WHITE);
        activateBtn.setOnClickListener(v -> {
            String code = codeInput.getText().toString().trim().toUpperCase();
            if (code.equals("BOSS786")) {
                prefs.edit().putString("plan", "OWNER").apply();
                Toast.makeText(this, "👑 Owner Lifetime Access Activated!", Toast.LENGTH_LONG).show();
            } else if (code.equals("DEMO30")) {
                if (prefs.getBoolean("demoUsed", false)) {
                    Toast.makeText(this, "❌ 30-Min Demo Already Used on This Phone!", Toast.LENGTH_LONG).show();
                } else {
                    long expiry = System.currentTimeMillis() + (30 * 60 * 1000);
                    prefs.edit().putString("plan", "DEMO").putLong("expiry", expiry).putBoolean("demoUsed", true).apply();
                    Toast.makeText(this, "⚡ 30-Minute Free Demo Started!", Toast.LENGTH_LONG).show();
                }
            } else if (code.equals("VIP500") || code.equals("MAX1100")) {
                prefs.edit().putString("plan", "VIP").apply();
                Toast.makeText(this, "🔥 VIP Pro Plan Activated!", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Invalid Code! Contact Admin on WhatsApp.", Toast.LENGTH_SHORT).show();
            }
            updateStatusText(prefs, status);
        });
        layout.addView(activateBtn);

        TextView speedLabel = new TextView(this);
        int savedSpeed = prefs.getInt("speed", 10);
        speedLabel.setText("Auto-Drop Speed Delay: " + savedSpeed + " ms (0 = Max Fire)");
        speedLabel.setTextColor(Color.WHITE);
        speedLabel.setPadding(0, 50, 0, 15);
        layout.addView(speedLabel);

        SeekBar speedBar = new SeekBar(this);
        speedBar.setMax(100);
        speedBar.setProgress(savedSpeed);
        speedBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean f) {
                prefs.edit().putInt("speed", p).apply();
                speedLabel.setText("Auto-Drop Speed Delay: " + p + " ms (0 = Max Fire)");
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        layout.addView(speedBar);

        Button enableBtn = new Button(this);
        enableBtn.setText("1. ENABLE FIREDROP KEYBOARD");
        enableBtn.setBackgroundColor(Color.parseColor("#FF7700"));
        enableBtn.setTextColor(Color.WHITE);
        enableBtn.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
        layout.addView(enableBtn);

        Button selectBtn = new Button(this);
        selectBtn.setText("2. SELECT FIREDROP KEYBOARD");
        selectBtn.setBackgroundColor(Color.parseColor("#22C55E"));
        selectBtn.setTextColor(Color.WHITE);
        selectBtn.setOnClickListener(v -> {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showInputMethodPicker();
        });
        layout.addView(selectBtn);

        setContentView(layout);
    }

    private void updateStatusText(SharedPreferences prefs, TextView status) {
        String plan = prefs.getString("plan", "NONE");
        if (plan.equals("OWNER")) status.setText("Status: 👑 OWNER LIFETIME ACTIVE");
        else if (plan.equals("VIP")) status.setText("Status: 🔥 VIP PRO ACTIVE");
        else if (plan.equals("DEMO")) {
            long rem = (prefs.getLong("expiry", 0) - System.currentTimeMillis()) / 60000;
            if (rem > 0) status.setText("Status: ⚡ DEMO ACTIVE (" + rem + " mins left)");
            else status.setText("Status: ❌ DEMO EXPIRED (Buy VIP Code)");
        } else status.setText("Status: 🔒 LOCKED (Enter Code Above)");
    }
}
