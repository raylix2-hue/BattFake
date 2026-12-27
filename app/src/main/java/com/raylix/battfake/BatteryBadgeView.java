package com.raylix.battfake;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

public class BatteryBadgeView extends View {
    private String valueText = "50";
    private int style = 0;        // 0 = filled pill, 1 = icon + text, 2 = text only
    private int colorMode = 0;    // 0 = auto (red/orange/green), 1 = white, 2 = dark
    private boolean charging = false;
    private boolean maskBg = false;
    private float scaleFactor = 1.0f;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint boltPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path clipPath = new Path();
    private final Path boltPath = new Path();

    public BatteryBadgeView(Context context) {
        super(context);
        strokePaint.setStyle(Paint.Style.STROKE);
        pillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setStyle(Paint.Style.FILL);
        bgPaint.setStyle(Paint.Style.FILL);
        boltPaint.setStyle(Paint.Style.FILL);
        textPaint.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        textPaint.setTextAlign(Paint.Align.CENTER);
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
        if (colorMode == 2) return Color.parseColor("#1C1C1E");
        double v = parseValue();
        if (charging) return Color.parseColor("#34C759");
        if (v <= 15) return Color.parseColor("#FF3B30");
        if (v < 30) return Color.parseColor("#FF9500");
        return Color.parseColor("#34C759");
    }

    private int getTrackColor() {
        if (colorMode == 2) return Color.parseColor("#24000000");
        return Color.parseColor("#388E8E93");
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        float padH = dp(3f);
        float padV = dp(2f);

        if (style == 0) {
            textPaint.setTextSize(dp(9.8f));
            float tw = textPaint.measureText(valueText);
            float boltW = charging ? dp(7f) : 0f;
            float pillW = Math.max(dp(29f), tw + boltW + dp(11f));
            float pillH = dp(14.5f);
            float nubW = dp(2f);
            int w = (int) Math.ceil(pillW + nubW + dp(1f) + padH * 2f);
            int h = (int) Math.ceil(pillH + padV * 2f);
            setMeasuredDimension(w, h);
        } else if (style == 1) {
            textPaint.setTextSize(dp(11.5f));
            float tw = textPaint.measureText(valueText + "%");
            float iconW = dp(20f);
            float gap = dp(4f);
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

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float cy = h / 2f;

        if (maskBg) {
            bgPaint.setColor(colorMode == 2 ? Color.parseColor("#FAF8F4") : Color.parseColor("#E6000000"));
            rect.set(0f, 0f, w, h);
            canvas.drawRoundRect(rect, dp(7f), dp(7f), bgPaint);
        }

        float padH = dp(3f);
        int accent = getAccentColor();
        float ratio = computeFillRatio();

        if (style == 0) {
            // Soft filled HyperOS/iOS style pill with proportional dynamic fill
            float pillH = dp(14.5f);
            float nubW = dp(2f);
            float nubH = dp(5.4f);
            float pillW = w - padH * 2f - nubW - dp(1f);
            float left = padH;
            float top = cy - pillH / 2f;
            float radius = dp(4.6f);

            // Soft track background (no harsh black contour!)
            pillPaint.setColor(getTrackColor());
            rect.set(left, top, left + pillW, top + pillH);
            canvas.drawRoundRect(rect, radius, radius, pillPaint);

            // Clipped proportional fill bar
            if (ratio > 0f) {
                canvas.save();
                clipPath.reset();
                clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
                canvas.clipPath(clipPath);
                fillPaint.setColor(accent);
                rect.set(left, top, left + pillW * ratio, top + pillH);
                canvas.drawRect(rect, fillPaint);
                canvas.restore();
            }

            // Subtle translucent border matching accent tint when low
            double val = parseValue();
            if (colorMode == 0 && val <= 15) {
                strokePaint.setColor(Color.parseColor("#AAFF3B30"));
                strokePaint.setStrokeWidth(dp(0.9f));
                rect.set(left, top, left + pillW, top + pillH);
                canvas.drawRoundRect(rect, radius, radius, strokePaint);
            }

            // Terminal nub
            pillPaint.setColor(ratio >= 0.96f ? accent : Color.parseColor("#888E8E93"));
            float nubLeft = left + pillW + dp(0.9f);
            rect.set(nubLeft, cy - nubH / 2f, nubLeft + nubW, cy + nubH / 2f);
            canvas.drawRoundRect(rect, dp(1f), dp(1f), pillPaint);

            // Text centered inside pill with crisp contrast
            textPaint.setTextSize(dp(9.8f));
            if (colorMode == 1) {
                textPaint.setColor(ratio > 0.35f ? Color.parseColor("#111214") : Color.WHITE);
            } else if (colorMode == 2) {
                textPaint.setColor(ratio > 0.35f ? Color.WHITE : Color.parseColor("#1C1C1E"));
            } else {
                textPaint.setColor(val <= 15 ? Color.parseColor("#FFECEB") : Color.WHITE);
            }
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) / 2f;
            float textX = left + pillW / 2f - (charging ? dp(3f) : 0f);
            canvas.drawText(valueText, textX, textY, textPaint);

            if (charging) {
                int boltColor = colorMode == 1 ? Color.parseColor("#111214") : Color.WHITE;
                drawBolt(canvas, left + pillW - dp(4.8f), cy, dp(7.4f), boltColor);
            }
        } else if (style == 1) {
            // Minimalist rounded icon (proportional fill) + colored text
            float iconW = dp(17.5f);
            float iconH = dp(10.5f);
            float nubW = dp(1.7f);
            float nubH = dp(4.2f);
            float left = padH;
            float top = cy - iconH / 2f;
            float radius = dp(3f);

            // Track
            pillPaint.setColor(getTrackColor());
            rect.set(left, top, left + iconW, top + iconH);
            canvas.drawRoundRect(rect, radius, radius, pillPaint);

            // Fill
            if (ratio > 0f) {
                canvas.save();
                clipPath.reset();
                clipPath.addRoundRect(rect, radius, radius, Path.Direction.CW);
                canvas.clipPath(clipPath);
                fillPaint.setColor(accent);
                rect.set(left, top, left + iconW * ratio, top + iconH);
                canvas.drawRect(rect, fillPaint);
                canvas.restore();
            }

            // Nub
            pillPaint.setColor(ratio >= 0.96f ? accent : Color.parseColor("#888E8E93"));
            rect.set(left + iconW + dp(0.7f), cy - nubH / 2f,
                    left + iconW + dp(0.7f) + nubW, cy + nubH / 2f);
            canvas.drawRoundRect(rect, dp(0.8f), dp(0.8f), pillPaint);

            // Text
            String label = valueText + "%";
            textPaint.setTextSize(dp(11.5f));
            textPaint.setColor(accent);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) / 2f;
            float textStart = left + iconW + nubW + dp(4.2f);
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
