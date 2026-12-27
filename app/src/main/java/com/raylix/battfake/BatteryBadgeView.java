package com.raylix.battfake;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

public class BatteryBadgeView extends View {
    private String valueText = "50";
    private int style = 0;        // 0 = pastille remplie, 1 = icône + texte, 2 = texte seul
    private int colorMode = 0;    // 0 = auto (mat), 1 = blanc (mat), 2 = noir (mat), 3 = transparent
    private boolean charging = false;
    private boolean maskBg = false;
    private float scaleFactor = 1.0f;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint boltPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final PorterDuffXfermode srcIn = new PorterDuffXfermode(PorterDuff.Mode.SRC_IN);
    private final RectF rect = new RectF();
    private final RectF layerRect = new RectF();
    private final Path boltPath = new Path();

    public BatteryBadgeView(Context context) {
        super(context);
        trackPaint.setStyle(Paint.Style.FILL);
        fillPaint.setStyle(Paint.Style.FILL);
        bgPaint.setStyle(Paint.Style.FILL);
        boltPaint.setStyle(Paint.Style.FILL);
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setSubpixelText(true);
        setLayerType(LAYER_TYPE_SOFTWARE, null); // guarantees razor-sharp anti-aliased SRC_IN masking
    }

    public void update(String value, int style, int colorMode, boolean charging, boolean maskBg, int scalePercent) {
        String trimmed = value == null ? "0" : value.trim();
        this.valueText = trimmed.isEmpty() ? "0" : trimmed;
        this.style = style;
        this.colorMode = colorMode;
        this.charging = charging;
        this.maskBg = maskBg;
        this.scaleFactor = Math.max(0.5f, Math.min(2.5f, scalePercent / 100f));
        requestLayout();
        invalidate();
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density * scaleFactor;
    }

    private double parseValue() {
        try {
            return Double.parseDouble(valueText);
        } catch (NumberFormatException e) {
            return 50.0;
        }
    }

    private float computeFillRatio() {
        double v = parseValue();
        if (v <= 0) return 0f;
        if (v >= 100) return 1f;
        return (float) (v / 100.0);
    }

    private int getAccentColor() {
        if (colorMode == 1) return Color.WHITE;
        if (colorMode == 2) return Color.parseColor("#18181B");
        double v = parseValue();
        if (charging) return Color.parseColor("#34C759");
        if (v <= 15) return Color.parseColor("#FF3B30");
        if (v < 30) return Color.parseColor("#FF9500");
        return Color.parseColor("#34C759");
    }

    private int getMatteTrackColor() {
        if (colorMode == 3) return Color.parseColor("#4D8E8E93"); // only transparent when explicitly selected
        if (colorMode == 2) return Color.parseColor("#E6E2DA");   // matte warm cream-gray
        return Color.parseColor("#2B2B2E");                       // solid matte dark charcoal
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float padH = dp(3f);
        float padV = dp(2f);

        if (style == 0) {
            textPaint.setTextSize(dp(9.6f));
            float tw = textPaint.measureText(valueText);
            float boltW = charging ? dp(7f) : 0f;
            float pillW = Math.max(dp(30f), tw + boltW + dp(12f));
            float pillH = dp(15f);
            float nubW = dp(2.2f);
            int w = (int) Math.ceil(pillW + nubW + dp(1.2f) + padH * 2f);
            int h = (int) Math.ceil(pillH + padV * 2f);
            setMeasuredDimension(w, h);
        } else if (style == 1) {
            textPaint.setTextSize(dp(11.5f));
            float tw = textPaint.measureText(valueText + "%");
            float iconW = dp(21f);
            float gap = dp(4.5f);
            float boltW = charging ? dp(7f) : 0f;
            int w = (int) Math.ceil(iconW + gap + tw + boltW + padH * 2.2f);
            int h = (int) Math.ceil(dp(16f) + padV * 2f);
            setMeasuredDimension(w, h);
        } else {
            textPaint.setTextSize(dp(12.2f));
            float tw = textPaint.measureText(valueText + "%");
            float boltW = charging ? dp(9f) : 0f;
            int w = (int) Math.ceil(tw + boltW + padH * 2.4f);
            int h = (int) Math.ceil(dp(16f) + padV * 2f);
            setMeasuredDimension(w, h);
        }
    }

    /**
     * Draws a solid matte rounded pill with a silky anti-aliased proportional fill bar
     * using PorterDuff SRC_IN (zero jagged clipPath edges).
     */
    private void drawMattePill(Canvas canvas, float left, float top, float right, float bottom,
                               float radius, int trackColor, int fillColor, float ratio) {
        layerRect.set(left - 1f, top - 1f, right + 1f, bottom + 1f);
        int sc = canvas.saveLayer(layerRect, null);

        // Base rounded shape (solid matte track)
        trackPaint.setXfermode(null);
        trackPaint.setColor(trackColor);
        rect.set(left, top, right, bottom);
        canvas.drawRoundRect(rect, radius, radius, trackPaint);

        // Proportional fill masked cleanly with anti-aliased SRC_IN
        if (ratio > 0f) {
            fillPaint.setXfermode(srcIn);
            fillPaint.setColor(fillColor);
            float fillRight = left + (right - left) * ratio;
            canvas.drawRect(left, top, fillRight, bottom, fillPaint);
            fillPaint.setXfermode(null);
        }

        canvas.restoreToCount(sc);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float cy = h / 2f;

        if (maskBg) {
            bgPaint.setColor(colorMode == 2 ? Color.parseColor("#FAF8F4") : Color.parseColor("#000000"));
            rect.set(0f, 0f, w, h);
            canvas.drawRoundRect(rect, dp(6f), dp(6f), bgPaint);
        }

        float padH = dp(3f);
        int accent = getAccentColor();
        int track = getMatteTrackColor();
        float ratio = computeFillRatio();
        double val = parseValue();

        if (style == 0) {
            float pillH = dp(15f);
            float nubW = dp(2.2f);
            float nubH = dp(5.6f);
            float pillW = w - padH * 2f - nubW - dp(1.2f);
            float left = padH;
            float top = cy - pillH / 2f;
            float right = left + pillW;
            float bottom = top + pillH;
            float radius = dp(4.8f);

            // Clean matte pill + anti-aliased proportional fill
            drawMattePill(canvas, left, top, right, bottom, radius, track, accent, ratio);

            // Crisp terminal nub
            trackPaint.setXfermode(null);
            trackPaint.setColor(ratio >= 0.96f ? accent : (colorMode == 2 ? Color.parseColor("#B9B4AA") : Color.parseColor("#6E6E73")));
            float nubLeft = right + dp(1.0f);
            rect.set(nubLeft, cy - nubH / 2f, nubLeft + nubW, cy + nubH / 2f);
            canvas.drawRoundRect(rect, dp(1.1f), dp(1.1f), trackPaint);

            // Text centered inside pill
            textPaint.setTextSize(dp(9.6f));
            if (colorMode == 1) {
                textPaint.setColor(ratio >= 0.4f ? Color.parseColor("#111214") : Color.WHITE);
            } else if (colorMode == 2) {
                textPaint.setColor(ratio >= 0.4f ? Color.WHITE : Color.parseColor("#18181B"));
            } else {
                textPaint.setColor((val <= 15 && ratio < 0.4f) ? Color.parseColor("#FF5A52") : Color.WHITE);
            }
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) / 2f;
            float textX = left + pillW / 2f - (charging ? dp(3f) : 0f);
            canvas.drawText(valueText, textX, textY, textPaint);

            if (charging) {
                int boltColor = colorMode == 1 ? Color.parseColor("#111214") : Color.WHITE;
                drawBolt(canvas, right - dp(5f), cy, dp(7.4f), boltColor);
            }
        } else if (style == 1) {
            // Minimalist matte icon (crisp anti-aliased proportional fill) + text
            float iconW = dp(18.5f);
            float iconH = dp(11f);
            float nubW = dp(1.8f);
            float nubH = dp(4.2f);
            float left = padH;
            float top = cy - iconH / 2f;
            float right = left + iconW;
            float bottom = top + iconH;
            float radius = dp(3.2f);

            drawMattePill(canvas, left, top, right, bottom, radius, track, accent, ratio);

            // Crisp terminal nub
            trackPaint.setXfermode(null);
            trackPaint.setColor(ratio >= 0.96f ? accent : (colorMode == 2 ? Color.parseColor("#B9B4AA") : Color.parseColor("#6E6E73")));
            rect.set(right + dp(0.9f), cy - nubH / 2f, right + dp(0.9f) + nubW, cy + nubH / 2f);
            canvas.drawRoundRect(rect, dp(0.9f), dp(0.9f), trackPaint);

            // Text
            String label = valueText + "%";
            textPaint.setTextSize(dp(11.5f));
            textPaint.setColor(accent);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) / 2f;
            float textStart = right + dp(0.9f) + nubW + dp(4.2f);
            float tw = textPaint.measureText(label);
            canvas.drawText(label, textStart + tw / 2f, textY, textPaint);

            if (charging) {
                drawBolt(canvas, textStart + tw + dp(4.5f), cy, dp(8f), accent);
            }
        } else {
            // Pure text only
            String label = valueText + "%";
            textPaint.setTextSize(dp(12.2f));
            textPaint.setColor(accent);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) / 2f;
            float textX = w / 2f - (charging ? dp(4f) : 0f);
            canvas.drawText(label, textX, textY, textPaint);

            if (charging) {
                drawBolt(canvas, w - padH - dp(4f), cy, dp(8.5f), accent);
            }
        }
    }

    private void drawBolt(Canvas canvas, float cx, float cy, float size, int color) {
        boltPaint.setColor(color);
        boltPath.reset();
        float h = size;
        float w = size * 0.56f;
        boltPath.moveTo(cx + w * 0.15f, cy - h * 0.5f);
        boltPath.lineTo(cx - w * 0.45f, cy + h * 0.05f);
        boltPath.lineTo(cx + w * 0.05f, cy + h * 0.05f);
        boltPath.lineTo(cx - w * 0.15f, cy + h * 0.5f);
        boltPath.lineTo(cx + w * 0.45f, cy - h * 0.05f);
        boltPath.lineTo(cx - w * 0.05f, cy - h * 0.05f);
        boltPath.close();
        canvas.drawPath(boltPath, boltPaint);
    }
}
