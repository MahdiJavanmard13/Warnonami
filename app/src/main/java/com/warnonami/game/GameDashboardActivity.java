package com.warnonami.game;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class GameDashboardActivity extends Activity {
    private String selectedEra;
    private String selectedCountry;
    private int turn = 1;
    private int treasury = 1000;
    private TextView turnValue;
    private TextView treasuryValue;
    private final int navy = 0xFF0A1424;
    private final int panel = 0xFF17283E;
    private final int muted = 0xFF9FB2C9;
    private final int gold = 0xFFE0B66A;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean loadSaved = getIntent().getBooleanExtra("load_saved_game", false);
        if (loadSaved && GameSaveManager.hasSave(this)) {
            selectedEra = GameSaveManager.getEra(this);
            selectedCountry = GameSaveManager.getCountry(this);
            turn = GameSaveManager.getTurn(this);
            treasury = GameSaveManager.getTreasury(this);
        } else {
            selectedEra = getIntent().getStringExtra("selected_era");
            selectedCountry = getIntent().getStringExtra("selected_country");
            if (selectedEra == null) selectedEra = "دوران معاصر";
            if (selectedCountry == null) selectedCountry = "کشور انتخاب‌نشده";
        }
        buildDashboard();
        persistGame();
    }

    private void buildDashboard() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(navy);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 20, 18, 22);
        scroll.addView(root);

        TextView brand = label("WARNONAMI  /  GRAND STRATEGY", 12, gold);
        brand.setLetterSpacing(0.08f);
        root.addView(brand);

        TextView heading = label("فرماندهی کشور", 27, Color.WHITE);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        heading.setPadding(0, 8, 0, 2);
        root.addView(heading);
        root.addView(label(selectedEra, 14, muted));

        LinearLayout nationCard = card();
        nationCard.setPadding(18, 16, 18, 16);
        nationCard.addView(label("کشور تحت فرمان شما", 13, muted));
        TextView country = label("◈  " + selectedCountry, 22, Color.WHITE);
        country.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        country.setPadding(0, 7, 0, 0);
        nationCard.addView(country);
        LinearLayout.LayoutParams nationParams = fullWidth();
        nationParams.topMargin = 18;
        root.addView(nationCard, nationParams);

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.setPadding(0, 12, 0, 12);
        LinearLayout turnCard = card();
        turnValue = label(toPersianDigits(String.valueOf(turn)), 25, Color.WHITE);
        turnCard.addView(label("نوبت جاری", 13, muted));
        turnCard.addView(turnValue);
        stats.addView(turnCard, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        LinearLayout moneyCard = card();
        treasuryValue = label(toPersianDigits(String.valueOf(treasury)) + " $", 23, gold);
        moneyCard.addView(label("خزانهٔ ملی", 13, muted));
        moneyCard.addView(treasuryValue);
        LinearLayout.LayoutParams moneyParams = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        moneyParams.leftMargin = 10;
        stats.addView(moneyCard, moneyParams);
        root.addView(stats);

        TextView mapHeading = label("نقشهٔ جهان", 20, Color.WHITE);
        mapHeading.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        root.addView(mapHeading);

        LinearLayout mapFrame = card();
        mapFrame.setPadding(5, 5, 5, 5);
        PoliticalWorldMapView map = new PoliticalWorldMapView(this, (name, code) -> showMapCountry(name, code));
        mapFrame.addView(map, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(210)));
        TextView mapNote = label("نقشهٔ سیاسی آفلاین • لمس کشور برای اطلاعات • کشیدن برای جابه‌جایی • دو انگشت برای بزرگ‌نمایی", 12, muted);
        mapNote.setPadding(4, 8, 4, 5);
        mapFrame.addView(mapNote);
        LinearLayout.LayoutParams mapParams = fullWidth();
        mapParams.topMargin = 8;
        mapParams.bottomMargin = 14;
        root.addView(mapFrame, mapParams);

        root.addView(actionButton("گزارش کشور", v -> showCountryReport(), panel, Color.WHITE));
        root.addView(actionButton("ذخیرهٔ بازی", v -> {
            persistGame();
            Toast.makeText(this, "کارزار با موفقیت ذخیره شد.", Toast.LENGTH_SHORT).show();
        }, 0xFF244C45, Color.WHITE));
        root.addView(actionButton("پایان نوبت", v -> endTurn(), gold, navy));
        root.addView(actionButton("بازگشت به منوی اصلی", v -> finish(), panel, Color.WHITE));

        setContentView(scroll);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private LinearLayout.LayoutParams fullWidth() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private TextView label(String value, int size, int color) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextColor(color);
        text.setTextSize(size);
        text.setGravity(Gravity.CENTER);
        return text;
    }

    private LinearLayout card() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackground(roundRect(panel, 22));
        box.setPadding(12, 14, 12, 14);
        return box;
    }

    private GradientDrawable roundRect(int color, int radiusDp) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radiusDp));
        shape.setStroke(dp(1), 0xFF30445E);
        return shape;
    }

    private Button actionButton(String title, View.OnClickListener listener, int bg, int fg) {
        Button button = new Button(this);
        button.setText(title);
        button.setAllCaps(false);
        button.setTextSize(15);
        button.setTextColor(fg);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setBackground(roundRect(bg, 18));
        LinearLayout.LayoutParams params = fullWidth();
        params.topMargin = 8;
        button.setLayoutParams(params);
        button.setOnClickListener(listener);
        return button;
    }

    private void persistGame() {
        GameSaveManager.save(this, selectedEra, selectedCountry, turn, treasury);
    }

    @Override
    protected void onPause() {
        persistGame();
        super.onPause();
    }

    private void showCountryReport() {
        new AlertDialog.Builder(this).setTitle("گزارش کشور")
                .setMessage("کشور: " + selectedCountry + "\nدوره: " + selectedEra
                        + "\nنوبت: " + turn + "\nخزانه: " + treasury + " دلار")
                .setPositiveButton("باشه", null).show();
    }

    private void endTurn() {
        turn++;
        treasury += 100;
        turnValue.setText(toPersianDigits(String.valueOf(turn)));
        treasuryValue.setText(toPersianDigits(String.valueOf(treasury)) + " $");
        persistGame();
        new AlertDialog.Builder(this).setTitle("نوبت جدید")
                .setMessage("نوبت بعدی آغاز شد و درآمد پایه به خزانه افزوده شد.")
                .setPositiveButton("ادامه", null).show();
    }

    private String toPersianDigits(String value) {
        return value.replace('0','۰').replace('1','۱').replace('2','۲')
                .replace('3','۳').replace('4','۴').replace('5','۵')
                .replace('6','۶').replace('7','۷').replace('8','۸').replace('9','۹');
    }

    private void showMapCountry(String name, String code) {
        String details = "کشور: " + name + (code == null || code.isEmpty() ? "" : "\nشناسهٔ نقشه: " + code)
                + "\n\nاین کشور روی نقشهٔ سیاسی انتخاب شد.";
        new AlertDialog.Builder(this).setTitle("اطلاعات کشور")
                .setMessage(details).setPositiveButton("باشه", null).show();
    }
}
