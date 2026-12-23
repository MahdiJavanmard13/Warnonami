package com.warnonami.game;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.res.ColorStateList;
import android.graphics.drawable.RippleDrawable;
import android.widget.ImageView;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private final int navy = 0xFF07111F;
    private final int panel = 0xFF14263B;
    private final int gold = 0xFFE7BD70;
    private final int muted = 0xFF9DB0C6;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(0xFF07111F);
        getWindow().setNavigationBarColor(0xFF07111F);
        buildScreen();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), dp(28), dp(24), dp(22));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF050B14, 0xFF10243A, 0xFF203449}));

        TextView eyebrow = label("A WORLD IN YOUR HANDS  •  GRAND STRATEGY", 10, gold);
        eyebrow.setLetterSpacing(0.13f);
        root.addView(eyebrow);

        ImageView crest = new ImageView(this);
        crest.setImageResource(R.drawable.warnonami_crest);
        crest.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams crestP = new LinearLayout.LayoutParams(dp(154), dp(154));
        crestP.topMargin = dp(12);
        root.addView(crest, crestP);

        TextView title = label("WARNONAMI", 36, Color.WHITE);
        title.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        title.setLetterSpacing(0.12f);
        title.setPadding(0, dp(8), 0, dp(2));
        root.addView(title);

        TextView subtitle = label("تاریخ را از نو رقم بزنید", 17, 0xFFD8E1EC);
        root.addView(subtitle);

        TextView divider = label("━━━━━━━━━━━━━━━━━━━━", 13, 0xFF80663E);
        LinearLayout.LayoutParams divP = wrap();
        divP.topMargin = dp(22);
        divP.bottomMargin = dp(18);
        root.addView(divider, divP);

        TextView tagline = label("فرمانروایی فقط آغاز ماجراست.", 16, gold);
        tagline.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(tagline);

        TextView description = label("ملت خود را هدایت کنید، اقتصاد بسازید،\nبا جهان تعامل کنید و آینده را شکل دهید.", 14, 0xFFB8C7D8);
        description.setPadding(dp(8), dp(12), dp(8), dp(24));
        root.addView(description);

        LinearLayout features = new LinearLayout(this);
        features.setGravity(Gravity.CENTER);
        features.setOrientation(LinearLayout.HORIZONTAL);
        features.addView(chip("نقشهٔ سیاسی", 0xFF244B5A, 0xFF6CB4BD));
        features.addView(chip("اقتصاد", 0xFF244B42, 0xFF78B99A));
        features.addView(chip("دیپلماسی", 0xFF3B3D5A, 0xFF9BA7D6));
        LinearLayout.LayoutParams featureP = wrap();
        featureP.bottomMargin = dp(26);
        root.addView(features, featureP);

        Button newGame = actionButton("▶   شروع کارزار جدید", gold, navy);
        root.addView(newGame);
        newGame.setOnClickListener(v -> showGameModeDialog());

        Button savedGames = actionButton("↻   ادامهٔ کارزار", panel, Color.WHITE);
        root.addView(savedGames);
        savedGames.setOnClickListener(v -> showMyGamesDialog());

        TextView footer = label("WARNONAMI  /  ANDROID EDITION", 10, 0xFF71869E);
        LinearLayout.LayoutParams footerP = wrap();
        footerP.topMargin = dp(22);
        root.addView(footer, footerP);
        setContentView(root);
    }

    private TextView chip(String value, int background, int border) {
        TextView t = label(value, 10, 0xFFD5DFEA);
        t.setPadding(dp(9), dp(7), dp(9), dp(7));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(background);
        bg.setCornerRadius(dp(30));
        bg.setStroke(dp(1), border);
        t.setBackground(bg);
        LinearLayout.LayoutParams p = wrap();
        p.setMargins(dp(3), 0, dp(3), 0);
        t.setLayoutParams(p);
        return t;
    }

    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
    private LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }
    private TextView label(String value, int size, int color) {
        TextView text = new TextView(this);
        text.setText(value); text.setTextSize(size); text.setTextColor(color); text.setGravity(Gravity.CENTER);
        return text;
    }
    private Button actionButton(String title, int background, int foreground) {
        Button button = new Button(this);
        button.setText(title); button.setAllCaps(false); button.setTextSize(15);
        button.setTextColor(foreground); button.setTypeface(Typeface.DEFAULT_BOLD);
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{background, background == gold ? 0xFFC99B4D : 0xFF203650});
        shape.setCornerRadius(dp(18));
        shape.setStroke(dp(1), background == gold ? 0xFFFFD995 : 0xFF3A526B);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(18));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x66FFFFFF), shape, mask));
        button.setPadding(dp(16), 0, dp(16), 0);
        button.setLetterSpacing(0.02f);
        button.setElevation(dp(5));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(54));
        p.topMargin = dp(10); button.setLayoutParams(p);
        return button;
    }

    private void showGameModeDialog() {
        String[] modes = {"تک‌نفره", "چندنفره (به‌زودی)"};
        new AlertDialog.Builder(this).setTitle("نوع بازی را انتخاب کنید")
                .setItems(modes, (dialog, which) -> {
                    if (which == 0) startActivity(new Intent(this, EraSelectionActivity.class));
                    else Toast.makeText(this, "بخش چندنفره هنوز در دست توسعه است.", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("بازگشت", null).show();
    }

    private void showMyGamesDialog() {
        if (!GameSaveManager.hasSave(this)) {
            new AlertDialog.Builder(this).setTitle("کارزارهای ذخیره‌شده")
                    .setMessage("هنوز کارزاری ذخیره نشده است. با شروع بازی، ذخیرهٔ خودکار فعال می‌شود.")
                    .setPositiveButton("شروع بازی", (d, w) -> startActivity(new Intent(this, EraSelectionActivity.class)))
                    .setNegativeButton("بستن", null).show();
            return;
        }
        String details = "کشور: " + GameSaveManager.getCountry(this)
                + "\nدوره: " + GameSaveManager.getEra(this)
                + "\nنوبت: " + GameSaveManager.getTurn(this)
                + "\nخزانه: " + GameSaveManager.getTreasury(this) + " دلار";
        new AlertDialog.Builder(this).setTitle("ادامهٔ کارزار")
                .setMessage(details)
                .setPositiveButton("ادامهٔ بازی", (d, w) -> {
                    Intent intent = new Intent(this, GameDashboardActivity.class);
                    intent.putExtra("load_saved_game", true); startActivity(intent);
                })
                .setNeutralButton("حذف ذخیره", (d, w) -> confirmDeleteSave())
                .setNegativeButton("بستن", null).show();
    }

    private void confirmDeleteSave() {
        new AlertDialog.Builder(this).setTitle("حذف بازی ذخیره‌شده؟")
                .setMessage("این کار قابل بازگشت نیست.")
                .setPositiveButton("حذف", (d, w) -> {
                    GameSaveManager.clear(this);
                    Toast.makeText(this, "ذخیره حذف شد.", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("انصراف", null).show();
    }
}