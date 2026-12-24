package com.firedrop.pro;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

public class FireDropAccessibilityService extends AccessibilityService {
    public static FireDropAccessibilityService instance;
    private static Handler handler = new Handler(Looper.getMainLooper());

    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
    public void onInterrupt() {}

    public static void triggerInstantSend(int delayMs) {
        if (instance == null) return;
        handler.postDelayed(() -> {
            AccessibilityNodeInfo root = instance.getRootInActiveWindow();
            if (root == null) return;
            clickGreenSendButton(root);
        }, Math.max(1, delayMs));
    }

    private static void clickGreenSendButton(AccessibilityNodeInfo root) {
        AccessibilityNodeInfo editNode = findEditText(root);
        if (editNode != null) {
            Rect r = new Rect();
            editNode.getBoundsInScreen(r);
            DisplayMetrics dm = instance.getResources().getDisplayMetrics();
            int screenWidth = dm.widthPixels;
            int tapX = Math.min(screenWidth - 45, r.right + (int)(screenWidth * 0.22));
            int tapY = r.centerY();
            tapScreen(tapX, tapY);
            handler.postDelayed(() -> tapScreen(r.centerX(), r.centerY()), 25);
        }
    }

    private static AccessibilityNodeInfo findEditText(AccessibilityNodeInfo node) {
        if (node == null) return null;
        if (node.isEditable() || (node.getClassName() != null && node.getClassName().toString().contains("EditText"))) {
            return node;
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo res = findEditText(node.getChild(i));
            if (res != null) return res;
        }
        return null;
    }

    private static void tapScreen(float x, float y) {
        if (instance == null) return;
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription.Builder builder = new GestureDescription.Builder();
        builder.addStroke(new GestureDescription.StrokeDescription(path, 0, 1));
        instance.dispatchGesture(builder.build(), null, null);
    }
}
