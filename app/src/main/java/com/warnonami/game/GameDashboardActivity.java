package com.warnonami.game;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.res.ColorStateList;
import android.graphics.drawable.RippleDrawable;
import android.widget.ImageView;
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
    private int population = 5000;
    private int stability = 70;
    private int industry = 20;
    private int income = 180;
    private int expenses = 120;

    private TextView turnValue, treasuryValue, populationValue, stabilityValue;
    private TextView industryValue, incomeValue, expensesValue;
    private final int navy = 0xFF0A1424;
    private final int panel = 0xFF17283E;
    private final int muted = 0xFF9FB2C9;
    private final int gold = 0xFFE0B66A;
    private final int teal = 0xFF2D8990;
    private final int green = 0xFF4F9870;
    private final int red = 0xFFB96868;
    private final int steel = 0xFF617FA8;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        boolean loadSaved = getIntent().getBooleanExtra("load_saved_game", false);
        if (loadSaved && GameSaveManager.hasSave(this)) {
            selectedEra = GameSaveManager.getEra(this);
            selectedCountry = GameSaveManager.getCountry(this);
            turn = GameSaveManager.getTurn(this);
            treasury = GameSaveManager.getTreasury(this);
            population = GameSaveManager.getPopulation(this);
            stability = GameSaveManager.getStability(this);
            industry = GameSaveManager.getIndustry(this);
            income = GameSaveManager.getIncome(this);
            expenses = GameSaveManager.getExpenses(this);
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
        root.setPadding(dp(16), dp(18), dp(16), dp(24));
        scroll.addView(root);

        LinearLayout brandRow = new LinearLayout(this);
        brandRow.setGravity(Gravity.CENTER_VERTICAL);
        brandRow.setOrientation(LinearLayout.HORIZONTAL);
        ImageView crest = new ImageView(this);
        crest.setImageResource(R.drawable.warnonami_crest);
        crest.setScaleType(ImageView.ScaleType.FIT_CENTER);
        brandRow.addView(crest, new LinearLayout.LayoutParams(dp(58), dp(58)));
        TextView brand = label("WARNONAMI\nGRAND STRATEGY", 11, gold);
        brand.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        brand.setLetterSpacing(0.08f);
        LinearLayout.LayoutParams brandTextParams = new LinearLayout.LayoutParams(-2, dp(58));
        brandTextParams.leftMargin = dp(10);
        brandRow.addView(brand, brandTextParams);
        root.addView(brandRow);

        TextView heading = label("فرماندهی کشور", 27, Color.WHITE);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        heading.setPadding(0, dp(12), 0, dp(4));
        root.addView(heading);
        root.addView(label(selectedEra, 14, muted));

        LinearLayout nationCard = card();
        nationCard.setPadding(dp(18), dp(18), dp(18), dp(18));
        nationCard.setBackground(gradient(0xFF203B53, 0xFF1C3447, 22, teal));
        nationCard.setElevation(dp(4));
        nationCard.addView(label("کشور تحت فرمان شما", 13, muted));
        TextView country = label("◈  " + selectedCountry, 22, Color.WHITE);
        country.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        country.setPadding(0, 7, 0, 0);
        nationCard.addView(country);
        LinearLayout.LayoutParams nationParams = fullWidth();
        nationParams.topMargin = 18;
        root.addView(nationCard, nationParams);

        LinearLayout firstStats = statsRow();
        LinearLayout turnCard = card();
        turnValue = label(toPersianDigits(String.valueOf(turn)), 25, Color.WHITE);
        turnCard.addView(label("نوبت جاری", 13, muted));
        turnCard.addView(turnValue);
        addStat(firstStats, turnCard, false);

        LinearLayout moneyCard = card();
        treasuryValue = label(money(treasury), 23, gold);
        moneyCard.addView(label("خزانهٔ ملی", 13, muted));
        moneyCard.addView(treasuryValue);
        addStat(firstStats, moneyCard, true);
        root.addView(firstStats);

        LinearLayout secondStats = statsRow();
        LinearLayout populationCard = statCard("جمعیت (هزار نفر)", population + "K", Color.WHITE);
        populationValue = (TextView) populationCard.getChildAt(1);
        addStat(secondStats, populationCard, false);
        LinearLayout stabilityCard = statCard("ثبات کشور", stability + "%", green);
        stabilityValue = (TextView) stabilityCard.getChildAt(1);
        addStat(secondStats, stabilityCard, true);
        root.addView(secondStats);

        LinearLayout thirdStats = statsRow();
        LinearLayout industryCard = statCard("صنعت", String.valueOf(industry), Color.WHITE);
        industryValue = (TextView) industryCard.getChildAt(1);
        addStat(thirdStats, industryCard, false);
        LinearLayout incomeCard = statCard("درآمد / نوبت", money(income), green);
        incomeValue = (TextView) incomeCard.getChildAt(1);
        addStat(thirdStats, incomeCard, true);
        root.addView(thirdStats);

        LinearLayout expenseCard = statCard("هزینهٔ جاری / نوبت", money(expenses), red);
        expensesValue = (TextView) expenseCard.getChildAt(1);
        LinearLayout.LayoutParams expenseParams = fullWidth();
        expenseParams.bottomMargin = 12;
        root.addView(expenseCard, expenseParams);

        root.addView(sectionTitle("نقشهٔ جهان"));
        LinearLayout mapFrame = card();
        mapFrame.setPadding(5, 5, 5, 5);
        mapFrame.setBackground(roundRect(0xFF142638, 20, teal));
        PoliticalWorldMapView map = new PoliticalWorldMapView(this,
                new PoliticalWorldMapView.CountryTapListener() {
                    @Override public void onCountryTap(String name, String code) {
                        showMapCountry(name, code);
                    }
                    @Override public void onRegionTap(String name, String countryName, String code) {
                        showMapRegion(name, countryName, code);
                    }
                });
        mapFrame.addView(map, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(210)));
        TextView mapNote = label("نقشهٔ آفلاین دقیق • بزرگ‌نمایی برای مرز استان‌ها • لمس کشور یا استان برای اطلاعات • کشیدن برای جابه‌جایی", 12, muted);
        mapNote.setPadding(4, 8, 4, 5);
        mapFrame.addView(mapNote);
        LinearLayout.LayoutParams mapParams = fullWidth();
        mapParams.topMargin = 8;
        mapParams.bottomMargin = 14;
        root.addView(mapFrame, mapParams);

        root.addView(sectionTitle("سیاست‌های داخلی"));
        root.addView(actionButton("⚙   سرمایه‌گذاری صنعتی  •  ۲۵۰ دلار", v -> investInIndustry(), 0xFF254B45, 0xFFD8F3E4));
        root.addView(actionButton("✚   توسعهٔ خدمات عمومی  •  ۱۵۰ دلار", v -> improveServices(), 0xFF24465B, 0xFFD9F0FA));
        root.addView(actionButton("▤   افزایش مالیات  •  درآمد بیشتر، فشار اجتماعی", v -> raiseTaxes(), 0xFF574044, 0xFFFFE3DE));

        root.addView(sectionTitle("مدیریت کارزار"));
        root.addView(actionButton("▣   گزارش کشور", v -> showCountryReport(), panel, Color.WHITE));
        root.addView(actionButton("⬇   ذخیرهٔ بازی", v -> {
            persistGame();
            Toast.makeText(this, "کارزار با موفقیت ذخیره شد.", Toast.LENGTH_SHORT).show();
        }, 0xFF2B6655, 0xFFE2FFF2));
        root.addView(actionButton("▶   پایان نوبت", v -> endTurn(), gold, navy));
        root.addView(actionButton("⌂   بازگشت به منوی اصلی", v -> finish(), panel, Color.WHITE));

        setContentView(scroll);
    }

    private LinearLayout statsRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 7, 0, 7);
        return row;
    }

    private void addStat(LinearLayout row, LinearLayout item, boolean right) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1);
        if (right) params.leftMargin = 9;
        row.addView(item, params);
    }

    private LinearLayout statCard(String title, String value, int valueColor) {
        LinearLayout box = card();
        box.addView(label(title, 12, muted));
        TextView number = label(value, 21, valueColor);
        number.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        box.addView(number);
        return box;
    }

    private TextView sectionTitle(String value) {
        TextView title = label(value, 19, Color.WHITE);
        title.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        title.setPadding(0, dp(16), 0, dp(4));
        return title;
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
        box.setBackground(roundRect(panel, 20));
        box.setElevation(dp(2));
        box.setPadding(12, 14, 12, 14);
        return box;
    }

    private GradientDrawable roundRect(int color, int radiusDp) {
        return roundRect(color, radiusDp, 0xFF30445E);
    }

    private GradientDrawable roundRect(int color, int radiusDp, int strokeColor) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radiusDp));
        shape.setStroke(dp(1), strokeColor);
        return shape;
    }

    private GradientDrawable gradient(int start, int end, int radiusDp, int strokeColor) {
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{start, end});
        shape.setCornerRadius(dp(radiusDp));
        shape.setStroke(dp(1), strokeColor);
        return shape;
    }

    private Button actionButton(String title, View.OnClickListener listener, int bg, int fg) {
        Button button = new Button(this);
        button.setText(title);
        button.setAllCaps(false);
        button.setTextSize(14);
        button.setTextColor(fg);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        GradientDrawable shape = gradient(bg, blendTowardNavy(bg), 18, fg == navy ? 0xFFFFD995 : 0xFF425B75);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(Color.WHITE);
        mask.setCornerRadius(dp(18));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x66FFFFFF), shape, mask));
        button.setPadding(dp(14), dp(2), dp(14), dp(2));
        button.setLetterSpacing(0.01f);
        button.setMinHeight(dp(54));
        button.setElevation(dp(4));
        LinearLayout.LayoutParams params = fullWidth();
        params.topMargin = 8;
        button.setLayoutParams(params);
        button.setOnClickListener(listener);
        return button;
    }

    private int blendTowardNavy(int color) {
        int r = (Color.red(color) * 3 + Color.red(navy)) / 4;
        int g = (Color.green(color) * 3 + Color.green(navy)) / 4;
        int b = (Color.blue(color) * 3 + Color.blue(navy)) / 4;
        return Color.rgb(r, g, b);
    }

    private String money(int amount) {
        return toPersianDigits(String.valueOf(amount)) + " $";
    }

    private String toPersianDigits(String value) {
        return value.replace('0','۰').replace('1','۱').replace('2','۲')
                .replace('3','۳').replace('4','۴').replace('5','۵')
                .replace('6','۶').replace('7','۷').replace('8','۸').replace('9','۹');
    }

    private void refreshStats() {
        turnValue.setText(toPersianDigits(String.valueOf(turn)));
        treasuryValue.setText(money(treasury));
        populationValue.setText(population + "K");
        stabilityValue.setText(stability + "%");
        industryValue.setText(String.valueOf(industry));
        incomeValue.setText(money(income));
        expensesValue.setText(money(expenses));
        persistGame();
    }

    private void investInIndustry() {
        if (treasury < 250) { insufficientFunds(); return; }
        treasury -= 250;
        industry += 5;
        income += 30;
        refreshStats();
        Toast.makeText(this, "ظرفیت صنعتی و درآمد کشور افزایش یافت.", Toast.LENGTH_SHORT).show();
    }

    private void improveServices() {
        if (treasury < 150) { insufficientFunds(); return; }
        if (stability >= 100) {
            Toast.makeText(this, "ثبات کشور در بالاترین سطح است.", Toast.LENGTH_SHORT).show();
            return;
        }
        treasury -= 150;
        stability = Math.min(100, stability + 8);
        expenses += 10;
        refreshStats();
        Toast.makeText(this, "خدمات عمومی توسعه یافت؛ هزینهٔ جاری کمی افزایش پیدا کرد.", Toast.LENGTH_SHORT).show();
    }

    private void raiseTaxes() {
        income += 50;
        stability = Math.max(0, stability - 4);
        refreshStats();
        Toast.makeText(this, "درآمد مالیاتی افزایش یافت؛ ثبات اجتماعی کاهش پیدا کرد.", Toast.LENGTH_SHORT).show();
    }

    private void insufficientFunds() {
        Toast.makeText(this, "خزانه برای اجرای این سیاست کافی نیست.", Toast.LENGTH_SHORT).show();
    }

    private void persistGame() {
        GameSaveManager.save(this, selectedEra, selectedCountry, turn, treasury,
                population, stability, industry, income, expenses);
    }

    @Override
    protected void onPause() {
        persistGame();
        super.onPause();
    }

    private void showCountryReport() {
        String report = "کشور: " + selectedCountry + "\nدوره: " + selectedEra
                + "\nنوبت: " + turn + "\nخزانه: " + treasury + " دلار"
                + "\nجمعیت: " + population + " هزار نفر"
                + "\nثبات: " + stability + "%\nصنعت: " + industry
                + "\nدرآمد هر نوبت: " + income + "\nهزینهٔ هر نوبت: " + expenses;
        new AlertDialog.Builder(this).setTitle("گزارش کشور")
                .setMessage(report).setPositiveButton("باشه", null).show();
    }

    private void endTurn() {
        turn++;
        int net = income - expenses;
        treasury = Math.max(0, treasury + net);
        population += Math.max(1, stability / 20);
        if (net < 0) stability = Math.max(0, stability - 2);
        refreshStats();
        new AlertDialog.Builder(this).setTitle("نوبت جدید")
                .setMessage("نوبت بعدی آغاز شد.\nتراز مالی این نوبت: "
                        + (net >= 0 ? "+" : "") + net + " دلار.")
                .setPositiveButton("ادامه", null).show();
    }

    private void showMapRegion(String name, String countryName, String code) {
        String details = "استان / منطقه: " + name
                + (countryName == null || countryName.isEmpty() ? "" : "\nکشور: " + countryName)
                + (code == null || code.isEmpty() ? "" : "\nشناسهٔ تقسیمات: " + code)
                + "\n\nاین منطقه روی نقشه انتخاب شد.";
        new AlertDialog.Builder(this).setTitle("اطلاعات منطقه")
                .setMessage(details).setPositiveButton("باشه", null).show();
    }

    private void showMapCountry(String name, String code) {
        String details = "کشور: " + name
                + (code == null || code.isEmpty() ? "" : "\nشناسهٔ نقشه: " + code)
                + "\n\nاین کشور روی نقشهٔ سیاسی انتخاب شد.";
        new AlertDialog.Builder(this).setTitle("اطلاعات کشور")
                .setMessage(details).setPositiveButton("باشه", null).show();
    }
}