package com.raylix.battfake;

import android.content.Context;
import android.content.SharedPreferences;

public final class Prefs {
    public static final String FILE = "battfake_prefs";
    public static final String KEY_VALUE = "value";
    public static final String KEY_STYLE = "style";         // 0 = pill, 1 = text, 2 = icon+text
    public static final String KEY_COLOR = "color";         // 0 = dark(white on black), 1 = light(black on white), 2 = green, 3 = red, 4 = transparent
    public static final String KEY_CHARGING = "charging";
    public static final String KEY_MASK_BG = "mask_bg";     // draw solid backdrop behind badge to hide real icon
    public static final String KEY_OFFSET_X = "offset_x";   // dp from right edge
    public static final String KEY_OFFSET_Y = "offset_y";   // dp from top edge
    public static final String KEY_SCALE = "scale";         // percent 60..200
    public static final String KEY_RUNNING = "running";

    private Prefs() {
    }

    public static SharedPreferences of(Context ctx) {
        return ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static String getValue(Context ctx) {
        return of(ctx).getString(KEY_VALUE, "10000");
    }

    public static int getStyle(Context ctx) {
        return of(ctx).getInt(KEY_STYLE, 0);
    }

    public static int getColor(Context ctx) {
        return of(ctx).getInt(KEY_COLOR, 0);
    }

    public static boolean isCharging(Context ctx) {
        return of(ctx).getBoolean(KEY_CHARGING, false);
    }

    public static boolean isMaskBg(Context ctx) {
        return of(ctx).getBoolean(KEY_MASK_BG, true);
    }

    public static int getOffsetX(Context ctx) {
        return of(ctx).getInt(KEY_OFFSET_X, 12);
    }

    public static int getOffsetY(Context ctx) {
        return of(ctx).getInt(KEY_OFFSET_Y, 10);
    }

    public static int getScale(Context ctx) {
        return of(ctx).getInt(KEY_SCALE, 100);
    }

    public static boolean isRunning(Context ctx) {
        return of(ctx).getBoolean(KEY_RUNNING, false);
    }
}
