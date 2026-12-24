package com.firedrop.pro;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.util.DisplayMetrics;
import android.view.accessibility.AccessibilityEvent;

public class FireDropAccessibilityService extends AccessibilityService {
    public static FireDropAccessibilityService instance;
    private static GestureDescription cachedTap;

    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        DisplayMetrics dm = getResources().getDisplayMetrics();
        Path path = new Path();
        path.moveTo(dm.widthPixels - 55, dm.heightPixels * 0.56f);
        cachedTap = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0, 1))
                .build();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
    public void onInterrupt() {}

    public static void instantFireSend() {
        if (instance != null && cachedTap != null) {
            instance.dispatchGesture(cachedTap, null, null);
        }
    }
}
