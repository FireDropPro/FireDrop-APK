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
    private static int screenW = 0;
    private static int screenH = 0;

    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        DisplayMetrics dm = getResources().getDisplayMetrics();
        screenW = dm.widthPixels;
        screenH = dm.heightPixels;
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
    public void onInterrupt() {}

    public static void instantFireSend() {
        if (instance == null) return;
        if (screenW == 0) {
            DisplayMetrics dm = instance.getResources().getDisplayMetrics();
            screenW = dm.widthPixels;
            screenH = dm.heightPixels;
        }

        AccessibilityNodeInfo root = instance.getRootInActiveWindow();
        if (root != null) {
            AccessibilityNodeInfo edit = findEditBox(root);
            if (edit != null) {
                Rect r = new Rect();
                edit.getBoundsInScreen(r);
                if (r.centerY() > 0) {
                    fireTap(screenW - 55, r.centerY());
                    return;
                }
            }
        }
        fireTap(screenW - 55, screenH * 0.56f);
    }

    private static AccessibilityNodeInfo findEditBox(AccessibilityNodeInfo node) {
        if (node == null) return null;
        if (node.isEditable() || node.isFocused()) {
            return node;
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo res = findEditBox(node.getChild(i));
            if (res != null) return res;
        }
        return null;
    }

    private static void fireTap(float x, float y) {
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription gesture = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0, 1))
                .build();
        instance.dispatchGesture(gesture, null, null);
    }
}
