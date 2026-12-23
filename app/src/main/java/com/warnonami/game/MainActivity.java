package com.warnonami.game;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private final int navy = Color.rgb(10, 18, 33);
    private final int panel = Color.rgb(22, 36, 57);
    private final int gold = Color.rgb(218, 176, 92);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildScreen();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(26, 48, 26, 28);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{Color.rgb(8, 15, 29), Color.rgb(19, 39, 61)}));

        TextView eyebrow = label("GLOBAL GRAND STRATEGY", 12, gold);
        eyebrow.setLetterSpacing(0.18f);
        root.addView(eyebrow);

        TextView title = label("WARNONAMI", 34, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setPadding(0, 10, 0, 4);
        root.addView(title);

        TextView subtitle = label("تاریخ را از نو رقم بزنید", 17, 0xFFB7C7DA);
        root.addView(subtitle);

        TextView emblem = label("◈", 82, gold);
        emblem.setPadding(0, 30, 0, 22);
        root.addView(emblem);

        TextView description = label("یک کشور انتخاب کنید، اقتصاد بسازید،\nدیپلماسی کنید و سرنوشت جهان را تغییر دهید.", 15, 0xFFD4DCE7);
        description.setPadding(8, 0, 8, 34);
        root.addView(description);

        Button newGame = actionButton("شروع کارزار جدید", gold, navy);
        root.addView(newGame);
        newGame.setOnClickListener(v -> showGameModeDialog());

        Button savedGames = actionButton("بازی‌های ذخیره‌شده", panel, Color.WHITE);
        root.addView(savedGames);
        savedGames.setOnClickListener(v -> showMyGamesDialog());

        TextView footer = label("نسخهٔ آزمایشی اندروید", 12, 0xFF8192A8);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        footerParams.topMargin = 30;
        root.addView(footer, footerParams);

        setContentView(root);
    }

    private TextView label(String value, int size, int color) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setGravity(Gravity.CENTER);
        return text;
    }

    private Button actionButton(String title, int background, int foreground) {
        Button button = new Button(this);
        button.setText(title);
        button.setAllCaps(false);
        button.setTextSize(16);
        button.setTextColor(foreground);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(background);
        shape.setCornerRadius(22);
        button.setBackground(shape);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = 12;
        button.setLayoutParams(params);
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
            new AlertDialog.Builder(this).setTitle("بازی‌های ذخیره‌شده")
                    .setMessage("هنوز کارزاری ذخیره نشده است. با شروع بازی، ذخیرهٔ خودکار فعال می‌شود.")
                    .setPositiveButton("شروع بازی", (d, w) -> startActivity(
                            new Intent(this, EraSelectionActivity.class)))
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
                    intent.putExtra("load_saved_game", true);
                    startActivity(intent);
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
                })
                .setNegativeButton("انصراف", null).show();
    }
}