package com.firedrop.pro;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.Rect;
import android.util.DisplayMetrics;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

public class FireDropAccessibilityService extends AccessibilityService {
    public static FireDropAccessibilityService instance;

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
        DisplayMetrics dm = instance.getResources().getDisplayMetrics();
        int w = dm.widthPixels;
        int h = dm.heightPixels;

        AccessibilityNodeInfo root = instance.getRootInActiveWindow();
        AccessibilityNodeInfo editNode = findEditText(root);
        if (editNode != null) {
            Rect r = new Rect();
            editNode.getBoundsInScreen(r);
            tapScreen(w - 55, r.centerY());
        } else {
            tapScreen(w - 55, (int)(h * 0.56));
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
