package com.raylix.battfake;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int BG_CREAM = Color.parseColor("#FAF8F4");
    private static final int CARD_WHITE = Color.parseColor("#FFFFFF");
    private static final int INK = Color.parseColor("#18181B");
    private static final int MUTED = Color.parseColor("#8A8780");
    private static final int CHIP_IDLE = Color.parseColor("#F1EEE8");
    private static final int GREEN = Color.parseColor("#34C759");
    private static final int ORANGE = Color.parseColor("#FF9500");
    private static final int RED = Color.parseColor("#FF3B30");

    private BatteryBadgeView previewBadge;
    private EditText valueInput;
    private Button toggleBtn;
    private View statusDot;
    private TextView xLabel, yLabel, sizeLabel;
    private SeekBar xSeek, ySeek, sizeSeek;
    private Switch chargingSwitch, maskSwitch;
    private LinearLayout styleRow, colorRow, presetRow;

    private final String[] PRESETS = {"-2", "10", "50", "100", "10000"};
    private final String[] STYLES = {"Pastille", "Icône", "Texte"};
    private final String[] COLORS = {"Auto", "Blanc", "Noir", "Transp."};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG_CREAM);
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(36));
        scroll.addView(root);

        // Minimal header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher);
        LinearLayout.LayoutParams lpLogo = new LinearLayout.LayoutParams(dp(40), dp(40));
        lpLogo.rightMargin = dp(12);
        header.addView(logo, lpLogo);

        TextView title = makeText("BattFake", 24, INK, true);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        statusDot = new View(this);
        header.addView(statusDot, new LinearLayout.LayoutParams(dp(10), dp(10)));
        root.addView(header);

        // Clean borderless preview pill card
        LinearLayout previewCard = makeCard(dp(22), dp(22));
        previewCard.setGravity(Gravity.CENTER);
        LinearLayout previewBar = new LinearLayout(this);
        previewBar.setOrientation(LinearLayout.HORIZONTAL);
        previewBar.setGravity(Gravity.CENTER_VERTICAL);
        previewBar.setPadding(dp(18), dp(14), dp(18), dp(14));
        previewBar.setBackground(rounded(Color.parseColor("#141416"), dp(22)));
        previewBar.addView(makeText("21:30", 13, Color.WHITE, true));
        previewBar.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
        previewBadge = new BatteryBadgeView(this);
        previewBar.addView(previewBadge);
        previewCard.addView(previewBar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(previewCard, marginTop(22));

        // Big clean number card
        LinearLayout inputCard = makeCard(dp(22), dp(18));
        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER);

        valueInput = new EditText(this);
        valueInput.setText(Prefs.getValue(this));
        valueInput.setHint("50");
        valueInput.setHintTextColor(Color.parseColor("#C7C3BB"));
        valueInput.setTextColor(INK);
        valueInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 44);
        valueInput.setGravity(Gravity.CENTER);
        valueInput.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        valueInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        valueInput.setBackground(null);
        valueInput.setSingleLine(true);
        valueInput.setPadding(0, 0, dp(4), 0);
        inputRow.addView(valueInput);
        inputRow.addView(makeText("%", 28, GREEN, true));
        inputCard.addView(inputRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        presetRow = new LinearLayout(this);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        presetRow.setGravity(Gravity.CENTER);
        for (String preset : PRESETS) {
            TextView chip = makeChip(preset, false);
            chip.setOnClickListener(v -> {
                valueInput.setText(preset);
                valueInput.setSelection(preset.length());
            });
            LinearLayout.LayoutParams lpChip = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lpChip.leftMargin = dp(4);
            lpChip.rightMargin = dp(4);
            chip.setGravity(Gravity.CENTER);
            presetRow.addView(chip, lpChip);
        }
        inputCard.addView(presetRow, marginTop(14));
        root.addView(inputCard, marginTop(16));

        // Primary smooth pill button
        toggleBtn = new Button(this);
        toggleBtn.setAllCaps(false);
        toggleBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        toggleBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        toggleBtn.setPadding(dp(18), dp(16), dp(18), dp(16));
        toggleBtn.setStateListAnimator(null);
        toggleBtn.setOnClickListener(v -> onToggleClicked());
        root.addView(toggleBtn, marginTop(16));

        // Clean compact controls card
        LinearLayout customCard = makeCard(dp(20), dp(18));

        styleRow = new LinearLayout(this);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        customCard.addView(styleRow);

        colorRow = new LinearLayout(this);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        customCard.addView(colorRow, marginTop(12));

        LinearLayout switchRow = new LinearLayout(this);
        switchRow.setOrientation(LinearLayout.HORIZONTAL);
        chargingSwitch = makeSwitch("Éclair", Prefs.isCharging(this));
        chargingSwitch.setOnCheckedChangeListener((b, checked) -> {
            Prefs.of(this).edit().putBoolean(Prefs.KEY_CHARGING, checked).apply();
            refreshPreviewAndOverlay();
        });
        maskSwitch = makeSwitch("Fond", Prefs.isMaskBg(this));
        maskSwitch.setOnCheckedChangeListener((b, checked) -> {
            Prefs.of(this).edit().putBoolean(Prefs.KEY_MASK_BG, checked).apply();
            refreshPreviewAndOverlay();
        });
        switchRow.addView(chargingSwitch, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        switchRow.addView(maskSwitch, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        customCard.addView(switchRow, marginTop(16));

        xLabel = makeText("", 12, MUTED, true);
        customCard.addView(xLabel, marginTop(16));
        xSeek = makeSeek(250, Prefs.getOffsetX(this));
        customCard.addView(xSeek, marginTop(2));

        yLabel = makeText("", 12, MUTED, true);
        customCard.addView(yLabel, marginTop(10));
        ySeek = makeSeek(120, Prefs.getOffsetY(this));
        customCard.addView(ySeek, marginTop(2));

        sizeLabel = makeText("", 12, MUTED, true);
        customCard.addView(sizeLabel, marginTop(10));
        sizeSeek = makeSeek(140, Prefs.getScale(this) - 60);
        customCard.addView(sizeSeek, marginTop(2));

        TextView resetBtn = makeText("Réinitialiser", 13, MUTED, true);
        resetBtn.setGravity(Gravity.CENTER);
        resetBtn.setPadding(0, dp(14), 0, dp(2));
        resetBtn.setOnClickListener(v -> {
            xSeek.setProgress(12);
            ySeek.setProgress(10);
            sizeSeek.setProgress(40);
            Prefs.of(this).edit()
                    .putInt(Prefs.KEY_OFFSET_X, 12)
                    .putInt(Prefs.KEY_OFFSET_Y, 10)
                    .putInt(Prefs.KEY_SCALE, 100)
                    .apply();
            refreshLabels();
            refreshPreviewAndOverlay();
        });
        customCard.addView(resetBtn);
        root.addView(customCard, marginTop(16));

        // Listeners
        valueInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                Prefs.of(MainActivity.this).edit().putString(Prefs.KEY_VALUE, s.toString()).apply();
                refreshPreviewAndOverlay();
            }
        });

        SeekBar.OnSeekBarChangeListener seekListener = new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (!fromUser) return;
                Prefs.of(MainActivity.this).edit()
                        .putInt(Prefs.KEY_OFFSET_X, xSeek.getProgress())
                        .putInt(Prefs.KEY_OFFSET_Y, ySeek.getProgress())
                        .putInt(Prefs.KEY_SCALE, sizeSeek.getProgress() + 60)
                        .apply();
                refreshLabels();
                refreshPreviewAndOverlay();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        };
        xSeek.setOnSeekBarChangeListener(seekListener);
        ySeek.setOnSeekBarChangeListener(seekListener);
        sizeSeek.setOnSeekBarChangeListener(seekListener);

        rebuildStyleChips();
        rebuildColorChips();
        refreshLabels();
        refreshPreviewAndOverlay();
        refreshStateUI();

        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStateUI();
        refreshPreviewAndOverlay();
    }

    private void onToggleClicked() {
        if (!BatteryAccessibilityService.isServiceConnected()) {
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            return;
        }
        boolean next = !Prefs.isRunning(this);
        Prefs.of(this).edit().putBoolean(Prefs.KEY_RUNNING, next).apply();
        BatteryAccessibilityService.refresh();
        refreshStateUI();
    }

    private void refreshPreviewAndOverlay() {
        previewBadge.update(
                Prefs.getValue(this),
                Prefs.getStyle(this),
                Prefs.getColor(this),
                Prefs.isCharging(this),
                Prefs.isMaskBg(this),
                Prefs.getScale(this)
        );
        BatteryAccessibilityService.refresh();
    }

    private void refreshStateUI() {
        boolean connected = BatteryAccessibilityService.isServiceConnected();
        boolean running = connected && Prefs.isRunning(this);

        if (!connected) {
            statusDot.setBackground(rounded(RED, dp(5)));
            toggleBtn.setText("Activer");
            toggleBtn.setTextColor(Color.WHITE);
            toggleBtn.setBackground(rounded(INK, dp(24)));
        } else if (running) {
            statusDot.setBackground(rounded(GREEN, dp(5)));
            toggleBtn.setText("Masquer");
            toggleBtn.setTextColor(INK);
            toggleBtn.setBackground(rounded(Color.parseColor("#EAE6DE"), dp(24)));
        } else {
            statusDot.setBackground(rounded(ORANGE, dp(5)));
            toggleBtn.setText("Afficher");
            toggleBtn.setTextColor(Color.WHITE);
            toggleBtn.setBackground(rounded(GREEN, dp(24)));
        }
    }

    private void refreshLabels() {
        xLabel.setText("X  " + Prefs.getOffsetX(this));
        yLabel.setText("Y  " + Prefs.getOffsetY(this));
        sizeLabel.setText("Taille  " + Prefs.getScale(this) + "%");
    }

    private void rebuildStyleChips() {
        styleRow.removeAllViews();
        int current = Prefs.getStyle(this);
        for (int i = 0; i < STYLES.length; i++) {
            final int idx = i;
            TextView chip = makeChip(STYLES[i], i == current);
            chip.setGravity(Gravity.CENTER);
            chip.setOnClickListener(v -> {
                Prefs.of(this).edit().putInt(Prefs.KEY_STYLE, idx).apply();
                rebuildStyleChips();
                refreshPreviewAndOverlay();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.leftMargin = i == 0 ? 0 : dp(4);
            lp.rightMargin = i == STYLES.length - 1 ? 0 : dp(4);
            styleRow.addView(chip, lp);
        }
    }

    private void rebuildColorChips() {
        colorRow.removeAllViews();
        int current = Prefs.getColor(this);
        for (int i = 0; i < COLORS.length; i++) {
            final int idx = i;
            TextView chip = makeChip(COLORS[i], i == current);
            chip.setGravity(Gravity.CENTER);
            chip.setOnClickListener(v -> {
                Prefs.of(this).edit().putInt(Prefs.KEY_COLOR, idx).apply();
                rebuildColorChips();
                refreshPreviewAndOverlay();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.leftMargin = i == 0 ? 0 : dp(4);
            lp.rightMargin = i == COLORS.length - 1 ? 0 : dp(4);
            colorRow.addView(chip, lp);
        }
    }

    private LinearLayout makeCard(int padH, int padV) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(padH, padV, padH, padV);
        card.setBackground(rounded(CARD_WHITE, dp(24)));
        card.setElevation(dp(2));
        return card;
    }

    private TextView makeText(String s, float sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextColor(color);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        tv.setTypeface(Typeface.create("sans-serif-medium", bold ? Typeface.BOLD : Typeface.NORMAL));
        return tv;
    }

    private TextView makeChip(String s, boolean selected) {
        TextView tv = makeText(s, 13, selected ? Color.WHITE : INK, selected);
        tv.setPadding(dp(10), dp(9), dp(10), dp(9));
        tv.setBackground(rounded(selected ? INK : CHIP_IDLE, dp(16)));
        return tv;
    }

    private Switch makeSwitch(String label, boolean checked) {
        Switch sw = new Switch(this);
        sw.setText(label);
        sw.setTextColor(INK);
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        sw.setChecked(checked);
        sw.setThumbTintList(ColorStateList.valueOf(Color.WHITE));
        sw.setTrackTintList(new ColorStateList(
                new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
                new int[]{GREEN, Color.parseColor("#DFDBD2")}
        ));
        return sw;
    }

    private SeekBar makeSeek(int max, int progress) {
        SeekBar sb = new SeekBar(this);
        sb.setMax(max);
        sb.setProgress(Math.max(0, Math.min(max, progress)));
        sb.setProgressTintList(ColorStateList.valueOf(INK));
        sb.setThumbTintList(ColorStateList.valueOf(INK));
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E6E2DA")));
        return sb;
    }

    private GradientDrawable rounded(int bg, int radius) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bg);
        gd.setCornerRadius(radius);
        return gd;
    }

    private LinearLayout.LayoutParams marginTop(int dpVal) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(dpVal);
        return lp;
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
