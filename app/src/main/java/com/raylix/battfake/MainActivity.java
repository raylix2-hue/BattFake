package com.raylix.battfake;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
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
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int REQ_OVERLAY = 10;
    private static final int REQ_NOTIF = 11;

    private BatteryBadgeView previewBadge;
    private EditText valueInput;
    private Button toggleBtn;
    private TextView xLabel, yLabel, sizeLabel;
    private SeekBar xSeek, ySeek, sizeSeek;
    private Switch chargingSwitch, maskSwitch;
    private LinearLayout styleRow, colorRow;

    private final String[] PRESETS = {"-2", "0", "1", "69", "100", "999", "10000"};
    private final String[] STYLES = {"Pastille", "Texte", "Icône + Texte"};
    private final String[] COLORS = {"Sombre", "Clair", "Vert", "Rouge", "Transp."};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#0A0B0D"));
        scroll.setFillViewport(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(36));
        scroll.addView(root);

        // Header with minimalist logo
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.mipmap.ic_launcher);
        LinearLayout.LayoutParams lpLogo = new LinearLayout.LayoutParams(dp(44), dp(44));
        lpLogo.rightMargin = dp(12);
        header.addView(logo, lpLogo);

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        TextView title = makeText("BattFake", 22, Color.WHITE, true);
        TextView subtitle = makeText("100 % graphique • sans root", 13, Color.parseColor("#8E929B"), false);
        titleBox.addView(title);
        titleBox.addView(subtitle);
        header.addView(titleBox);
        root.addView(header);

        // Live preview card (looks like a real phone status bar)
        LinearLayout previewCard = makeCard(dp(18), dp(18));
        previewCard.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout fakeBar = new LinearLayout(this);
        fakeBar.setOrientation(LinearLayout.HORIZONTAL);
        fakeBar.setGravity(Gravity.CENTER_VERTICAL);
        fakeBar.setPadding(dp(16), dp(12), dp(16), dp(12));
        fakeBar.setBackground(rounded(Color.parseColor("#000000"), dp(14), Color.parseColor("#24262B"), dp(1)));
        TextView fakeClock = makeText("21:30", 13, Color.WHITE, true);
        fakeBar.addView(fakeClock);
        View spacer = new View(this);
        fakeBar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));
        TextView fakeWifi = makeText("5G  ", 11, Color.parseColor("#D0D3D9"), true);
        fakeBar.addView(fakeWifi);
        previewBadge = new BatteryBadgeView(this);
        fakeBar.addView(previewBadge);
        previewCard.addView(makeLabel("APERÇU BARRE D'ÉTAT"));
        LinearLayout.LayoutParams lpBar = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpBar.topMargin = dp(10);
        previewCard.addView(fakeBar, lpBar);
        root.addView(previewCard, marginTop(18));

        // Input card
        LinearLayout inputCard = makeCard(dp(18), dp(18));
        inputCard.addView(makeLabel("POURCENTAGE AFFICHÉ"));
        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        valueInput = new EditText(this);
        valueInput.setText(Prefs.getValue(this));
        valueInput.setHint("-2, 10000...");
        valueInput.setHintTextColor(Color.parseColor("#555963"));
        valueInput.setTextColor(Color.WHITE);
        valueInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
        valueInput.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        valueInput.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        valueInput.setBackground(null);
        valueInput.setSingleLine(true);
        inputRow.addView(valueInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        inputRow.addView(makeText("%", 24, Color.parseColor("#4ADE80"), true));
        LinearLayout.LayoutParams lpIn = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpIn.topMargin = dp(4);
        inputCard.addView(inputRow, lpIn);

        // Quick preset chips
        HorizontalScrollView presetScroll = new HorizontalScrollView(this);
        presetScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout presetRow = new LinearLayout(this);
        presetRow.setOrientation(LinearLayout.HORIZONTAL);
        for (String preset : PRESETS) {
            TextView chip = makeChip(preset + "%", false);
            chip.setOnClickListener(v -> {
                valueInput.setText(preset);
                valueInput.setSelection(preset.length());
            });
            presetRow.addView(chip, marginRight(8));
        }
        presetScroll.addView(presetRow);
        LinearLayout.LayoutParams lpPre = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpPre.topMargin = dp(12);
        inputCard.addView(presetScroll, lpPre);
        root.addView(inputCard, marginTop(14));

        // Primary action button
        toggleBtn = new Button(this);
        toggleBtn.setAllCaps(false);
        toggleBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        toggleBtn.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        toggleBtn.setPadding(dp(16), dp(14), dp(16), dp(14));
        toggleBtn.setOnClickListener(v -> onToggleClicked());
        root.addView(toggleBtn, marginTop(14));

        // Customization card
        LinearLayout customCard = makeCard(dp(18), dp(18));
        customCard.addView(makeLabel("STYLE"));
        styleRow = new LinearLayout(this);
        styleRow.setOrientation(LinearLayout.HORIZONTAL);
        customCard.addView(styleRow, marginTop(8));

        TextView cLbl = makeLabel("COULEUR");
        customCard.addView(cLbl, marginTop(16));
        HorizontalScrollView colorScroll = new HorizontalScrollView(this);
        colorScroll.setHorizontalScrollBarEnabled(false);
        colorRow = new LinearLayout(this);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        colorScroll.addView(colorRow);
        customCard.addView(colorScroll, marginTop(8));

        // Switches
        chargingSwitch = makeSwitch("Icône de charge (éclair)", Prefs.isCharging(this));
        chargingSwitch.setOnCheckedChangeListener((b, checked) -> {
            Prefs.of(this).edit().putBoolean(Prefs.KEY_CHARGING, checked).apply();
            refreshPreviewAndOverlay();
        });
        customCard.addView(chargingSwitch, marginTop(16));

        maskSwitch = makeSwitch("Masquer la vraie batterie derrière", Prefs.isMaskBg(this));
        maskSwitch.setOnCheckedChangeListener((b, checked) -> {
            Prefs.of(this).edit().putBoolean(Prefs.KEY_MASK_BG, checked).apply();
            refreshPreviewAndOverlay();
        });
        customCard.addView(maskSwitch, marginTop(10));

        // Sliders
        xLabel = makeText("", 13, Color.parseColor("#C6CAD2"), false);
        customCard.addView(xLabel, marginTop(16));
        xSeek = makeSeek(250, Prefs.getOffsetX(this));
        customCard.addView(xSeek, marginTop(4));

        yLabel = makeText("", 13, Color.parseColor("#C6CAD2"), false);
        customCard.addView(yLabel, marginTop(12));
        ySeek = makeSeek(120, Prefs.getOffsetY(this));
        customCard.addView(ySeek, marginTop(4));

        sizeLabel = makeText("", 13, Color.parseColor("#C6CAD2"), false);
        customCard.addView(sizeLabel, marginTop(12));
        sizeSeek = makeSeek(140, Prefs.getScale(this) - 60); // 60..200%
        customCard.addView(sizeSeek, marginTop(4));

        TextView resetBtn = makeText("Réinitialiser la position", 13, Color.parseColor("#4ADE80"), true);
        resetBtn.setPadding(0, dp(14), 0, dp(2));
        resetBtn.setGravity(Gravity.CENTER);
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
        root.addView(customCard, marginTop(14));

        // Note
        TextView note = makeText(
                "Note : c'est un overlay 100 % graphique qui ne modifie pas la vraie batterie. "
                        + "Sur HyperOS, si rien n'apparaît au-dessus, autorise « Superposer à d'autres applis » "
                        + "et « Fenêtres pop-up en arrière-plan » dans les infos de l'application.",
                12, Color.parseColor("#6E737E"), false);
        note.setLineSpacing(dp(2), 1f);
        root.addView(note, marginTop(16));

        // Wire listeners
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
        refreshToggleButton();

        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshToggleButton();
    }

    private void onToggleClicked() {
        if (Prefs.isRunning(this)) {
            stopService(new Intent(this, BatteryOverlayService.class));
            Prefs.of(this).edit().putBoolean(Prefs.KEY_RUNNING, false).apply();
            refreshToggleButton();
            return;
        }
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Autorise « Superposer à d'autres applis »", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, REQ_OVERLAY);
            return;
        }
        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIF);
        }
        startOverlayService();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_OVERLAY && Settings.canDrawOverlays(this)) {
            startOverlayService();
        }
    }

    private void startOverlayService() {
        Intent svc = new Intent(this, BatteryOverlayService.class);
        startForegroundService(svc);
        Prefs.of(this).edit().putBoolean(Prefs.KEY_RUNNING, true).apply();
        refreshToggleButton();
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
        if (Prefs.isRunning(this) && Settings.canDrawOverlays(this)) {
            Intent svc = new Intent(this, BatteryOverlayService.class)
                    .setAction(BatteryOverlayService.ACTION_UPDATE);
            startForegroundService(svc);
        }
    }

    private void refreshToggleButton() {
        boolean running = Prefs.isRunning(this);
        if (running) {
            toggleBtn.setText("Arrêter l'overlay");
            toggleBtn.setTextColor(Color.WHITE);
            toggleBtn.setBackground(rounded(Color.parseColor("#EF4444"), dp(14), Color.TRANSPARENT, 0));
        } else {
            toggleBtn.setText("Activer sur la barre d'état");
            toggleBtn.setTextColor(Color.parseColor("#0A0B0D"));
            toggleBtn.setBackground(rounded(Color.parseColor("#4ADE80"), dp(14), Color.TRANSPARENT, 0));
        }
    }

    private void refreshLabels() {
        xLabel.setText("Position horizontale (depuis la droite) : " + Prefs.getOffsetX(this) + " dp");
        yLabel.setText("Position verticale (depuis le haut) : " + Prefs.getOffsetY(this) + " dp");
        sizeLabel.setText("Taille : " + Prefs.getScale(this) + "%");
    }

    private void rebuildStyleChips() {
        styleRow.removeAllViews();
        int current = Prefs.getStyle(this);
        for (int i = 0; i < STYLES.length; i++) {
            final int idx = i;
            TextView chip = makeChip(STYLES[i], i == current);
            chip.setOnClickListener(v -> {
                Prefs.of(this).edit().putInt(Prefs.KEY_STYLE, idx).apply();
                rebuildStyleChips();
                refreshPreviewAndOverlay();
            });
            styleRow.addView(chip, marginRight(8));
        }
    }

    private void rebuildColorChips() {
        colorRow.removeAllViews();
        int current = Prefs.getColor(this);
        for (int i = 0; i < COLORS.length; i++) {
            final int idx = i;
            TextView chip = makeChip(COLORS[i], i == current);
            chip.setOnClickListener(v -> {
                Prefs.of(this).edit().putInt(Prefs.KEY_COLOR, idx).apply();
                rebuildColorChips();
                refreshPreviewAndOverlay();
            });
            colorRow.addView(chip, marginRight(8));
        }
    }

    private LinearLayout makeCard(int padH, int padV) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(padH, padV, padH, padV);
        card.setBackground(rounded(Color.parseColor("#14161A"), dp(18), Color.parseColor("#23262D"), dp(1)));
        return card;
    }

    private TextView makeLabel(String s) {
        TextView tv = makeText(s, 11, Color.parseColor("#7D828C"), true);
        tv.setLetterSpacing(0.08f);
        return tv;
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
        TextView tv = makeText(s, 13, selected ? Color.parseColor("#0A0B0D") : Color.parseColor("#D8DCE3"), selected);
        tv.setPadding(dp(14), dp(8), dp(14), dp(8));
        tv.setBackground(rounded(
                selected ? Color.parseColor("#4ADE80") : Color.parseColor("#1E2026"),
                dp(20),
                selected ? Color.TRANSPARENT : Color.parseColor("#2B2E36"),
                dp(1)));
        return tv;
    }

    private Switch makeSwitch(String label, boolean checked) {
        Switch sw = new Switch(this);
        sw.setText(label);
        sw.setTextColor(Color.parseColor("#E5E7EB"));
        sw.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        sw.setChecked(checked);
        return sw;
    }

    private SeekBar makeSeek(int max, int progress) {
        SeekBar sb = new SeekBar(this);
        sb.setMax(max);
        sb.setProgress(Math.max(0, Math.min(max, progress)));
        return sb;
    }

    private GradientDrawable rounded(int bg, int radius, int stroke, int strokeW) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bg);
        gd.setCornerRadius(radius);
        if (strokeW > 0) {
            gd.setStroke(strokeW, stroke);
        }
        return gd;
    }

    private LinearLayout.LayoutParams marginTop(int dpVal) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(dpVal);
        return lp;
    }

    private LinearLayout.LayoutParams marginRight(int dpVal) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = dp(dpVal);
        return lp;
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
