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
    private String valueText = "10000";
    private int style = 0;        // 0 = pill HyperOS, 1 = text only, 2 = icon + text
    private int colorMode = 0;    // 0 = dark, 1 = light, 2 = green, 3 = red, 4 = transparent
    private boolean charging = false;
    private boolean maskBg = true;
    private float scaleFactor = 1.0f;

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pillFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint boltPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path boltPath = new Path();

    public BatteryBadgeView(Context context) {
        super(context);
        strokePaint.setStyle(Paint.Style.STROKE);
        pillFillPaint.setStyle(Paint.Style.FILL);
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

    private String displayText() {
        return style == 1 ? (valueText + "%") : valueText;
    }

    private int getMaskColor() {
        if (!maskBg || colorMode == 4) {
            return Color.TRANSPARENT;
        }
        return colorMode == 1 ? Color.WHITE : Color.BLACK;
    }

    private int getForegroundColor() {
        switch (colorMode) {
            case 1: return Color.parseColor("#111214");
            case 2: return Color.parseColor("#4ADE80");
            case 3: return Color.parseColor("#FF453A");
            default: return Color.WHITE;
        }
    }

    private int getPillBackgroundColor() {
        switch (colorMode) {
            case 1: return Color.parseColor("#111214");
            case 2: return Color.parseColor("#14532D");
            case 3: return Color.parseColor("#7F1D1D");
            case 4: return Color.parseColor("#66000000");
            default: return Color.parseColor("#2A2C30");
        }
    }

    private int getPillTextColor() {
        if (colorMode == 1) return Color.WHITE;
        if (colorMode == 2) return Color.parseColor("#86EFAC");
        if (colorMode == 3) return Color.parseColor("#FCA5A5");
        return Color.WHITE;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        String txt = displayText();
        float padH = dp(4f);
        float padV = dp(2f);

        if (style == 0) {
            // Pill HyperOS style
            textPaint.setTextSize(dp(9.8f));
            float tw = textPaint.measureText(txt);
            float boltW = charging ? dp(7f) : 0f;
            float pillW = Math.max(dp(26f), tw + boltW + dp(10f));
            float pillH = dp(13.5f);
            float nubW = dp(2.2f);
            int w = (int) Math.ceil(pillW + nubW + padH * 2f);
            int h = (int) Math.ceil(pillH + padV * 2f);
            setMeasuredDimension(w, h);
        } else if (style == 1) {
            // Text only
            textPaint.setTextSize(dp(12f));
            float tw = textPaint.measureText(txt);
            float boltW = charging ? dp(9f) : 0f;
            int w = (int) Math.ceil(tw + boltW + padH * 2.5f);
            int h = (int) Math.ceil(dp(16f) + padV * 2f);
            setMeasuredDimension(w, h);
        } else {
            // Minimalist outline icon + text
            textPaint.setTextSize(dp(11.5f));
            float tw = textPaint.measureText(valueText + "%");
            float iconW = dp(18f);
            float gap = dp(3.5f);
            float boltW = charging ? dp(7f) : 0f;
            int w = (int) Math.ceil(iconW + gap + tw + boltW + padH * 2.2f);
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

        int maskColor = getMaskColor();
        if (maskColor != Color.TRANSPARENT) {
            bgPaint.setColor(maskColor);
            rect.set(0f, 0f, w, h);
            canvas.drawRoundRect(rect, dp(4f), dp(4f), bgPaint);
        }

        float padH = dp(4f);
        String txt = displayText();

        if (style == 0) {
            float pillH = dp(13.5f);
            float nubW = dp(2.2f);
            float nubH = dp(5.2f);
            float pillW = w - padH * 2f - nubW - dp(0.8f);
            float left = padH;
            float top = cy - pillH / 2f;
            float radius = dp(4f);

            // Outer battery pill
            pillFillPaint.setColor(getPillBackgroundColor());
            rect.set(left, top, left + pillW, top + pillH);
            canvas.drawRoundRect(rect, radius, radius, pillFillPaint);

            strokePaint.setColor(colorMode == 2 ? Color.parseColor("#4ADE80")
                    : colorMode == 3 ? Color.parseColor("#FF453A")
                    : colorMode == 1 ? Color.parseColor("#111214")
                    : Color.parseColor("#CCFFFFFF"));
            strokePaint.setStrokeWidth(dp(1.1f));
            canvas.drawRoundRect(rect, radius, radius, strokePaint);

            // Terminal nub
            pillFillPaint.setColor(strokePaint.getColor());
            float nubLeft = left + pillW + dp(0.8f);
            rect.set(nubLeft, cy - nubH / 2f, nubLeft + nubW, cy + nubH / 2f);
            canvas.drawRoundRect(rect, dp(1f), dp(1f), pillFillPaint);

            // Text centered inside pill
            textPaint.setTextSize(dp(9.8f));
            textPaint.setColor(getPillTextColor());
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) / 2f;
            float textX = left + pillW / 2f - (charging ? dp(3f) : 0f);
            canvas.drawText(txt, textX, textY, textPaint);

            if (charging) {
                drawBolt(canvas, left + pillW - dp(4.5f), cy, dp(7.5f), Color.parseColor("#4ADE80"));
            }
        } else if (style == 1) {
            textPaint.setTextSize(dp(12f));
            textPaint.setColor(getForegroundColor());
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) / 2f;
            float textX = w / 2f - (charging ? dp(4f) : 0f);
            canvas.drawText(txt, textX, textY, textPaint);

            if (charging) {
                drawBolt(canvas, w - padH - dp(4f), cy, dp(8.5f), Color.parseColor("#4ADE80"));
            }
        } else {
            // Outline icon + text
            float iconW = dp(15.5f);
            float iconH = dp(9.5f);
            float nubW = dp(1.8f);
            float nubH = dp(4f);
            float left = padH;
            float top = cy - iconH / 2f;
            int fg = getForegroundColor();

            strokePaint.setColor(fg);
            strokePaint.setStrokeWidth(dp(1.2f));
            rect.set(left, top, left + iconW, top + iconH);
            canvas.drawRoundRect(rect, dp(2.2f), dp(2.2f), strokePaint);

            // Inside fill bar (visual accent)
            pillFillPaint.setColor(charging ? Color.parseColor("#4ADE80")
                    : (colorMode == 3 ? Color.parseColor("#FF453A") : fg));
            float inset = dp(2f);
            float fillRatio = computeFillRatio();
            if (fillRatio > 0f) {
                rect.set(left + inset, top + inset,
                        left + inset + (iconW - inset * 2f) * fillRatio,
                        top + iconH - inset);
                canvas.drawRoundRect(rect, dp(1f), dp(1f), pillFillPaint);
            }

            // Nub
            pillFillPaint.setColor(fg);
            rect.set(left + iconW + dp(0.7f), cy - nubH / 2f,
                    left + iconW + dp(0.7f) + nubW, cy + nubH / 2f);
            canvas.drawRoundRect(rect, dp(0.8f), dp(0.8f), pillFillPaint);

            // Text
            String label = valueText + "%";
            textPaint.setTextSize(dp(11.5f));
            textPaint.setColor(fg);
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float textY = cy - (fm.ascent + fm.descent) / 2f;
            float textStart = left + iconW + nubW + dp(4f);
            float tw = textPaint.measureText(label);
            canvas.drawText(label, textStart + tw / 2f, textY, textPaint);

            if (charging) {
                drawBolt(canvas, textStart + tw + dp(4.5f), cy, dp(8f), Color.parseColor("#4ADE80"));
            }
        }
    }

    private float computeFillRatio() {
        try {
            double v = Double.parseDouble(valueText);
            if (v <= 0) return 0f;
            if (v >= 100) return 1f;
            return (float) (v / 100.0);
        } catch (NumberFormatException e) {
            return 0.7f;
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
