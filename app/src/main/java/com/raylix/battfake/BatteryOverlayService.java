package com.raylix.battfake;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;

public class BatteryOverlayService extends Service {
    public static final String ACTION_UPDATE = "com.raylix.battfake.UPDATE";
    public static final String ACTION_STOP = "com.raylix.battfake.STOP";
    private static final String CHANNEL_ID = "battfake_overlay";
    private static final int NOTIF_ID = 1001;

    private WindowManager windowManager;
    private BatteryBadgeView badgeView;
    private WindowManager.LayoutParams params;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        windowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        badgeView = new BatteryBadgeView(this);

        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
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
        applyPrefs();

        try {
            windowManager.addView(badgeView, params);
        } catch (Exception ignored) {
            badgeView = null;
        }
        Prefs.of(this).edit().putBoolean(Prefs.KEY_RUNNING, badgeView != null).apply();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }

        startForeground(NOTIF_ID, buildNotification());
        applyPrefs();

        if (badgeView != null) {
            try {
                windowManager.updateViewLayout(badgeView, params);
            } catch (Exception ignored) {
            }
        }
        return START_STICKY;
    }

    private void applyPrefs() {
        if (badgeView == null || params == null) return;
        float d = getResources().getDisplayMetrics().density;
        params.x = Math.round(Prefs.getOffsetX(this) * d);
        params.y = Math.round(Prefs.getOffsetY(this) * d);
        badgeView.update(
                Prefs.getValue(this),
                Prefs.getStyle(this),
                Prefs.getColor(this),
                Prefs.isCharging(this),
                Prefs.isMaskBg(this),
                Prefs.getScale(this)
        );
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Overlay BattFake",
                NotificationManager.IMPORTANCE_LOW
        );
        channel.setDescription("Garde l'affichage graphique de la fausse batterie actif");
        channel.setShowBadge(false);
        NotificationManager nm = getSystemService(NotificationManager.class);
        if (nm != null) {
            nm.createNotificationChannel(channel);
        }
    }

    private Notification buildNotification() {
        Intent openIntent = new Intent(this, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(
                this, 0, openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Intent stopIntent = new Intent(this, BatteryOverlayService.class).setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(
                this, 1, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        return new Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("BattFake actif")
                .setContentText("Batterie affichée : " + Prefs.getValue(this) + "%")
                .setContentIntent(openPi)
                .addAction(new Notification.Action.Builder(null, "Arrêter", stopPi).build())
                .setOngoing(true)
                .build();
    }

    @Override
    public void onDestroy() {
        Prefs.of(this).edit().putBoolean(Prefs.KEY_RUNNING, false).apply();
        if (badgeView != null && windowManager != null) {
            try {
                windowManager.removeView(badgeView);
            } catch (Exception ignored) {
            }
            badgeView = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
