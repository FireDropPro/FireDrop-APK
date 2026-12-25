package com.firedrop.pro;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class FireDropKeyboardService extends InputMethodService {
    private Handler numHandler = new Handler(Looper.getMainLooper());
    private Runnable sendNumTask = this::triggerFastSend;
    private boolean authorizedCache = false;
    private boolean topDropMode = true;
    private boolean instantDigitMode = true;
    private boolean symbolPage = false;
    private LinearLayout rootLayout;

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        SharedPreferences prefs = getSharedPreferences("FireDropPrefs", MODE_PRIVATE);
        String plan = prefs.getString("plan", "NONE");
        authorizedCache = plan.equals("OWNER") || plan.equals("VIP") ||
                (plan.equals("DEMO") && System.currentTimeMillis() < prefs.getLong("expiry", 0));
    }

    private void triggerFastSend() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.performEditorAction(EditorInfo.IME_ACTION_SEND);
        }
        FireDropAccessibilityService.instantFireSend();
    }

    private void handleKeyPress(String txt, boolean isDigit) {
        if (!authorizedCache) {
            Toast.makeText(this, "🔒 Locked! Enter Code in FireDrop App.", Toast.LENGTH_SHORT).show();
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        ic.commitText(txt, 1);

        if (!topDropMode) return;

        if (isDigit && !instantDigitMode) {
            numHandler.removeCallbacks(sendNumTask);
            numHandler.postDelayed(sendNumTask, 12);
        } else {
            numHandler.removeCallbacks(sendNumTask);
            triggerFastSend();
        }
    }

    @Override
    public View onCreateInputView() {
        rootLayout = new LinearLayout(this);
        rootLayout.setOrientation(LinearLayout.VERTICAL);
        rootLayout.setBackgroundColor(Color.parseColor("#0D0718"));
        rootLayout.setPadding(4, 6, 4, 8);
        buildKeyboardUI();
        return rootLayout;
    }

    private void buildKeyboardUI() {
        rootLayout.removeAllViews();

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setPadding(3, 0, 3, 5);

        Button modeBtn = new Button(this);
        modeBtn.setText(topDropMode ? "🔥 0ms DROP: ON" : "⌨️ CHAT MODE");
        modeBtn.setTextSize(11);
        modeBtn.setBackgroundColor(topDropMode ? Color.parseColor("#FF0055") : Color.parseColor("#1E1028"));
        modeBtn.setTextColor(topDropMode ? Color.WHITE : Color.parseColor("#00FF88"));
        modeBtn.setLayoutParams(new LinearLayout.LayoutParams(0, 84, 1.3f));
        modeBtn.setOnClickListener(v -> {
            topDropMode = !topDropMode;
            buildKeyboardUI();
        });

        Button numModeBtn = new Button(this);
        numModeBtn.setText(instantDigitMode ? "⚡ NUM: 0ms" : "🔢 NUM: MULTI");
        numModeBtn.setTextSize(11);
        numModeBtn.setBackgroundColor(Color.parseColor("#1E1028"));
        numModeBtn.setTextColor(Color.parseColor("#FFCC00"));
        LinearLayout.LayoutParams numLp = new LinearLayout.LayoutParams(0, 84, 1.2f);
        numLp.setMargins(4, 0, 4, 0);
        numModeBtn.setLayoutParams(numLp);
        numModeBtn.setOnClickListener(v -> {
            instantDigitMode = !instantDigitMode;
            buildKeyboardUI();
        });

        Button sendNowBtn = new Button(this);
        sendNowBtn.setText("🚀 SEND");
        sendNowBtn.setTextSize(11);
        sendNowBtn.setBackgroundColor(Color.parseColor("#22C55E"));
        sendNowBtn.setTextColor(Color.WHITE);
        sendNowBtn.setLayoutParams(new LinearLayout.LayoutParams(0, 84, 0.9f));
        sendNowBtn.setOnClickListener(v -> triggerFastSend());

        topBar.addView(modeBtn);
        topBar.addView(numModeBtn);
        topBar.addView(sendNowBtn);
        rootLayout.addView(topBar);

        String[] rows = symbolPage ? new String[]{
            "1234567890",
            "@#$_&-+()/",
            "*\"':;!?"
        } : new String[]{
            "QWERTYUIOP",
            "ASDFGHJKL",
            "ZXCVBNM"
        };

        for (int r = 0; r < rows.length; r++) {
            final String rowKeys = rows[r];
            final boolean isDigitRow = (symbolPage && r == 0);
            final boolean hasDel = (r == rows.length - 1);

            FastTouchRow row = new FastTouchRow(this, rowKeys, isDigitRow, hasDel);
            rootLayout.addView(row);
        }

        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(Gravity.CENTER);

        Button switchBtn = createBottomBtn(symbolPage ? "ABC" : "?123", Color.parseColor("#00FF88"), 1.3f);
        switchBtn.setOnClickListener(v -> {
            symbolPage = !symbolPage;
            buildKeyboardUI();
        });

        Button commaBtn = createBottomBtn(",", Color.WHITE, 0.8f);
        commaBtn.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.commitText(",", 1);
        });

        Button spaceBtn = createBottomBtn("SPACE", Color.parseColor("#D1C4E9"), 3.2f);
        spaceBtn.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.commitText(" ", 1);
        });

        Button dotBtn = createBottomBtn(".", Color.WHITE, 0.8f);
        dotBtn.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.commitText(".", 1);
        });

        Button enterBtn = createBottomBtn("↵", Color.parseColor("#22C55E"), 1.2f);
        enterBtn.setOnClickListener(v -> triggerFastSend());

        bottomRow.addView(switchBtn);
        bottomRow.addView(commaBtn);
        bottomRow.addView(spaceBtn);
        bottomRow.addView(dotBtn);
        bottomRow.addView(enterBtn);
        rootLayout.addView(bottomRow);
    }

    private class FastTouchRow extends LinearLayout {
        private final String keys;
        private final boolean isDigit;
        private final boolean hasDel;
        private final TextView[] keyViews;

        FastTouchRow(Context ctx, String keys, boolean isDigit, boolean hasDel) {
            super(ctx);
            this.keys = keys;
            this.isDigit = isDigit;
            this.hasDel = hasDel;
            setOrientation(HORIZONTAL);
            setGravity(Gravity.CENTER);

            int total = keys.length() + (hasDel ? 1 : 0);
            keyViews = new TextView[total];

            for (int i = 0; i < keys.length(); i++) {
                TextView tv = new TextView(ctx);
                tv.setText(String.valueOf(keys.charAt(i)));
                tv.setTextColor(isDigit ? Color.parseColor("#FFCC00") : Color.WHITE);
                tv.setTextSize(17);
                tv.setGravity(Gravity.CENTER);
                tv.setBackgroundColor(Color.parseColor("#231536"));
                LayoutParams lp = new LayoutParams(0, 114, 1f);
                lp.setMargins(2, 2, 2, 2);
                tv.setLayoutParams(lp);
                addView(tv);
                keyViews[i] = tv;
            }

            if (hasDel) {
                TextView del = new TextView(ctx);
                del.setText("⌫");
                del.setTextColor(Color.parseColor("#FF7700"));
                del.setTextSize(17);
                del.setGravity(Gravity.CENTER);
                del.setBackgroundColor(Color.parseColor("#231536"));
                LayoutParams lp = new LayoutParams(0, 114, 1.3f);
                lp.setMargins(2, 2, 2, 2);
                del.setLayoutParams(lp);
                addView(del);
                keyViews[keys.length()] = del;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
                int idx = event.getActionIndex();
                float x = event.getX(idx);
                int w = getWidth();
                if (w <= 0) return true;

                int totalSlots = keys.length() + (hasDel ? 1 : 0);
                int slot = (int) ((x / w) * totalSlots);
                if (slot < 0) slot = 0;
                if (slot >= totalSlots) slot = totalSlots - 1;

                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                keyViews[slot].setBackgroundColor(Color.parseColor("#FF0055"));

                if (hasDel && slot == keys.length()) {
                    numHandler.removeCallbacks(sendNumTask);
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) ic.deleteSurroundingText(1, 0);
                } else {
                    handleKeyPress(String.valueOf(keys.charAt(slot)), isDigit);
                }
                return true;
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                for (TextView tv : keyViews) {
                    tv.setBackgroundColor(Color.parseColor("#231536"));
                }
                return true;
            }
            return true;
        }
    }

    private Button createBottomBtn(String label, int textColor, float weight) {
        Button btn = new Button(this);
        btn.setText(label);
        btn.setTextColor(textColor);
        btn.setTextSize(14);
        btn.setPadding(0, 0, 0, 0);
        btn.setAllCaps(false);
        btn.setBackgroundColor(Color.parseColor("#231536"));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 106, weight);
        lp.setMargins(2, 2, 2, 2);
        btn.setLayoutParams(lp);
        return btn;
    }
}
