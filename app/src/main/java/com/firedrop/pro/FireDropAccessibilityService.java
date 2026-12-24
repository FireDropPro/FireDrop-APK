package com.firedrop.pro;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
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
            if (!clickSendNode(root)) {
                clickFallbackRightOfInput(root);
            }
        }, Math.max(1, delayMs));
    }

    private static boolean clickSendNode(AccessibilityNodeInfo node) {
        if (node == null) return false;
        CharSequence desc = node.getContentDescription();
        CharSequence text = node.getText();
        String viewId = node.getViewIdResourceName();

        String combined = ((desc != null ? desc.toString() : "") + " " +
                (text != null ? text.toString() : "") + " " +
                (viewId != null ? viewId : "")).toLowerCase();

        if (combined.contains("send") || combined.contains("iv_send") || combined.contains("btn_send")) {
            if (node.isClickable()) {
                node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                return true;
            }
            Rect r = new Rect();
            node.getBoundsInScreen(r);
            if (r.width() > 0 && r.height() > 0) {
                tapScreen(r.centerX(), r.centerY());
                return true;
            }
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            if (clickSendNode(node.getChild(i))) return true;
        }
        return false;
    }

    private static void clickFallbackRightOfInput(AccessibilityNodeInfo node) {
        AccessibilityNodeInfo editNode = findEditText(node);
        if (editNode != null) {
            Rect r = new Rect();
            editNode.getBoundsInScreen(r);
            int tapX = r.right + 110;
            int tapY = r.centerY();
            tapScreen(tapX, tapY);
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
