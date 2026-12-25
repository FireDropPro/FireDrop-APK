package com.firedrop.pro;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.inputmethodservice.InputMethodService;
import android.inputmethodservice.Keyboard;
import android.inputmethodservice.KeyboardView;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class FireDropKeyboardService extends InputMethodService implements KeyboardView.OnKeyboardActionListener {
    private KeyboardView kv;
    private Keyboard qwertyKeyboard;
    private Keyboard symbolsKeyboard;
    private boolean isSymbols = false;
    private boolean topDropMode = true;
    private boolean instantDigitMode = true;
    private boolean authorizedCache = false;
    private Handler numHandler = new Handler(Looper.getMainLooper());
    private Runnable sendNumTask = this::sendNow;

    @Override
    public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        SharedPreferences prefs = getSharedPreferences("FireDropPrefs", MODE_PRIVATE);
        String plan = prefs.getString("plan", "NONE");
        authorizedCache = plan.equals("OWNER") || plan.equals("VIP") ||
                (plan.equals("DEMO") && System.currentTimeMillis() < prefs.getLong("expiry", 0));
    }

    @Override
    public View onCreateInputView() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#111111"));

        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setPadding(6, 4, 6, 4);

        Button modeBtn = new Button(this);
        modeBtn.setText("🔥 0.00s DROP: ON");
        modeBtn.setTextSize(11);
        modeBtn.setBackgroundColor(Color.parseColor("#FF0055"));
        modeBtn.setTextColor(Color.WHITE);
        modeBtn.setLayoutParams(new LinearLayout.LayoutParams(0, 76, 1.3f));
        modeBtn.setOnClickListener(v -> {
            topDropMode = !topDropMode;
            modeBtn.setText(topDropMode ? "🔥 0.00s DROP: ON" : "⌨️ NORMAL CHAT");
            modeBtn.setBackgroundColor(topDropMode ? Color.parseColor("#FF0055") : Color.parseColor("#222222"));
        });

        Button numBtn = new Button(this);
        numBtn.setText("⚡ NUM: 0.00s");
        numBtn.setTextSize(11);
        numBtn.setBackgroundColor(Color.parseColor("#222222"));
        numBtn.setTextColor(Color.parseColor("#FFCC00"));
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, 76, 1.2f);
        nlp.setMargins(6, 0, 6, 0);
        numBtn.setLayoutParams(nlp);
        numBtn.setOnClickListener(v -> {
            instantDigitMode = !instantDigitMode;
            numBtn.setText(instantDigitMode ? "⚡ NUM: 0.00s" : "🔢 NUM: MULTI");
        });

        Button sendBtn = new Button(this);
        sendBtn.setText("🚀 SEND");
        sendBtn.setTextSize(11);
        sendBtn.setBackgroundColor(Color.parseColor("#22C55E"));
        sendBtn.setTextColor(Color.WHITE);
        sendBtn.setLayoutParams(new LinearLayout.LayoutParams(0, 76, 0.9f));
        sendBtn.setOnClickListener(v -> sendNow());

        topBar.addView(modeBtn);
        topBar.addView(numBtn);
        topBar.addView(sendBtn);
        root.addView(topBar);

        kv = new KeyboardView(this, null);
        qwertyKeyboard = new Keyboard(this, R.xml.qwerty);
        symbolsKeyboard = new Keyboard(this, R.xml.symbols);
        kv.setKeyboard(qwertyKeyboard);
        kv.setPreviewEnabled(false);
        kv.setOnKeyboardActionListener(this);
        root.addView(kv);

        return root;
    }

    private void sendNow() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) {
            ic.performEditorAction(EditorInfo.IME_ACTION_SEND);
        }
        FireDropAccessibilityService.instantFireSend();
    }

    @Override
    public void onPress(int primaryCode) {
        if (!authorizedCache) {
            Toast.makeText(this, "🔒 Locked! Enter Code in FireDrop App.", Toast.LENGTH_SHORT).show();
            return;
        }
        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;

        if (primaryCode == Keyboard.KEYCODE_DELETE) {
            numHandler.removeCallbacks(sendNumTask);
            ic.deleteSurroundingText(1, 0);
        } else if (primaryCode == Keyboard.KEYCODE_MODE_CHANGE) {
            isSymbols = !isSymbols;
            kv.setKeyboard(isSymbols ? symbolsKeyboard : qwertyKeyboard);
        } else if (primaryCode == Keyboard.KEYCODE_DONE) {
            sendNow();
        } else if (primaryCode == 32) {
            ic.commitText(" ", 1);
        } else if (primaryCode > 0) {
            char ch = Character.toUpperCase((char) primaryCode);
            ic.commitText(String.valueOf(ch), 1);

            if (!topDropMode) return;

            boolean isDigit = (ch >= '0' && ch <= '9');
            if (isDigit && !instantDigitMode) {
                numHandler.removeCallbacks(sendNumTask);
                numHandler.postDelayed(sendNumTask, 20);
            } else {
                numHandler.removeCallbacks(sendNumTask);
                sendNow();
            }
        }
    }

    @Override public void onRelease(int primaryCode) {}
    @Override public void onKey(int primaryCode, int[] keyCodes) {}
    @Override public void onText(CharSequence text) {}
    @Override public void swipeLeft() {}
    @Override public void swipeRight() {}
    @Override public void swipeDown() {}
    @Override public void swipeUp() {}
}
