package com.raylix.battfake;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.PixelFormat;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

public class BatteryAccessibilityService extends AccessibilityService
        implements SharedPreferences.OnSharedPreferenceChangeListener {

    private static BatteryAccessibilityService instance;

    private WindowManager windowManager;
    private BatteryBadgeView badgeView;
    private WindowManager.LayoutParams params;
    private boolean attached = false;

    public static boolean isServiceConnected() {
        return instance != null;
    }

    public static void refresh() {
        if (instance != null) {
            instance.updateOverlay();
        }
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
        windowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        badgeView = new BatteryBadgeView(this);

        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.END;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }

        Prefs.of(this).registerOnSharedPreferenceChangeListener(this);
        // Auto-show when the user turns on the accessibility service
        Prefs.of(this).edit().putBoolean(Prefs.KEY_RUNNING, true).apply();
        updateOverlay();
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        updateOverlay();
    }

    private void updateOverlay() {
        if (windowManager == null || badgeView == null || params == null) return;
        boolean shouldShow = Prefs.isRunning(this);
        if (!shouldShow) {
            badgeView.setVisibility(View.GONE);
            return;
        }

        float d = getResources().getDisplayMetrics().density;
        params.x = Math.round(Prefs.getOffsetX(this) * d);
        params.y = Math.round(Prefs.getOffsetY(this) * d);

        badgeView.setVisibility(View.VISIBLE);
        badgeView.update(
                Prefs.getValue(this),
                Prefs.getStyle(this),
                Prefs.getColor(this),
                Prefs.isCharging(this),
                Prefs.isMaskBg(this),
                Prefs.getScale(this)
        );

        try {
            if (!attached) {
                windowManager.addView(badgeView, params);
                attached = true;
            } else {
                windowManager.updateViewLayout(badgeView, params);
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // Not used — privacy friendly, no screen content read.
    }

    @Override
    public void onInterrupt() {
        // Nothing to do.
    }

    @Override
    public void onDestroy() {
        Prefs.of(this).unregisterOnSharedPreferenceChangeListener(this);
        if (attached && badgeView != null && windowManager != null) {
            try {
                windowManager.removeView(badgeView);
            } catch (Exception ignored) {
            }
            attached = false;
        }
        badgeView = null;
        if (instance == this) {
            instance = null;
        }
        super.onDestroy();
    }
}
