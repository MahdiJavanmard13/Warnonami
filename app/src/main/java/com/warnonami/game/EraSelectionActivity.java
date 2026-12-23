package com.warnonami.game;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.content.res.ColorStateList;
import android.graphics.drawable.RippleDrawable;
import android.widget.ImageView;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class EraSelectionActivity extends Activity {
    private final String[] eras = {"جنگ جهانی اول", "جنگ جهانی دوم", "جهانی سوم (دوران معاصر)"};
    private final String[] years = {"۱۹۱۴  •  عصر امپراتوری‌ها", "۱۹۳۹  •  جهان در آستانهٔ جنگ", "۲۰۲۶  •  دوران معاصر"};
    private final int navy = 0xFF07111F, gold = 0xFFE7BD70, muted = 0xFF9DB0C6;
    private final int[] scenarioAccents = {0xFFB96868, 0xFF617FA8, 0xFF4F9870};

    private final String[][] flagCodes = {
            {"GB", "FR", "RU", "DE"},
            {"GB", "FR", "SU", "US"},
            {"US", "CN", "RU", "IN"}
    };
    private final String[][] flagNames = {
            {"بریتانیا", "فرانسه", "روسیه", "آلمان"},
            {"بریتانیا", "فرانسه", "شوروی", "آمریکا"},
            {"آمریکا", "چین", "روسیه", "هند"}
    };

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(24));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF050B14, 0xFF10243A, 0xFF203449}));

        TextView eyebrow = label("CHOOSE YOUR TIMELINE", 10, gold);
        eyebrow.setLetterSpacing(0.16f);
        root.addView(eyebrow);

        ImageView crest = new ImageView(this);
        crest.setImageResource(R.drawable.warnonami_crest);
        crest.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams crestParams = new LinearLayout.LayoutParams(dp(82), dp(82));
        crestParams.gravity = Gravity.CENTER_HORIZONTAL;
        crestParams.topMargin = dp(10);
        root.addView(crest, crestParams);

        TextView title = label("دوران تاریخی", 29, Color.WHITE);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(0, dp(18), 0, dp(4));
        root.addView(title);

        TextView subtitle = label("سرنوشت جهان از کدام نقطه آغاز شود؟", 14, muted);
        root.addView(subtitle);

        TextView note = label("هر دوره، فضای تاریخی و چالش‌های متفاوتی دارد.", 12, 0xFFB7C7D8);
        note.setPadding(0, dp(12), 0, dp(24));
        root.addView(note);

        String[] symbols = {"Ⅰ", "Ⅱ", "Ⅲ"};
        for (int i = 0; i < eras.length; i++) {
            final String selectedEra = eras[i];
            LinearLayout card = new LinearLayout(this);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(18), dp(16), dp(18), dp(16));
            GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{0xFF1A3048, 0xFF102238});
            bg.setCornerRadius(dp(18));
            bg.setStroke(dp(1), scenarioAccents[i]);
            GradientDrawable mask = new GradientDrawable();
            mask.setColor(Color.WHITE);
            mask.setCornerRadius(dp(18));
            card.setBackground(new RippleDrawable(ColorStateList.valueOf(0x55E7BD70), bg, mask));
            card.setElevation(dp(4));
            card.setClickable(true);
            card.setFocusable(true);

            TextView index = label("SCENARIO  " + symbols[i], 10, scenarioAccents[i]);
            index.setGravity(Gravity.START);
            card.addView(index);

            TextView name = label(eras[i], 19, Color.WHITE);
            name.setGravity(Gravity.START);
            name.setTypeface(Typeface.DEFAULT_BOLD);
            name.setPadding(0, dp(5), 0, dp(3));
            card.addView(name);

            TextView date = label(years[i], 12, muted);
            date.setGravity(Gravity.START);
            card.addView(date);

            LinearLayout flags = new LinearLayout(this);
            flags.setOrientation(LinearLayout.HORIZONTAL);
            flags.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            flags.setPadding(0, dp(12), 0, 0);
            for (int j = 0; j < flagCodes[i].length; j++) {
                LinearLayout item = new LinearLayout(this);
                item.setGravity(Gravity.CENTER);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setPadding(dp(3), 0, dp(9), 0);

                FlagView flag = new FlagView(flagCodes[i][j]);
                item.addView(flag, new LinearLayout.LayoutParams(dp(34), dp(22)));

                TextView country = label(flagNames[i][j], 9, 0xFFC5D2DF);
                country.setPadding(0, dp(4), 0, 0);
                item.addView(country);
                flags.addView(item);
            }
            card.addView(flags);

            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
            cp.bottomMargin = dp(12);
            root.addView(card, cp);
            card.setOnClickListener(v -> openCountrySelection(selectedEra));
        }

        TextView hint = label("برای انتخاب سناریو، کارت موردنظر را لمس کنید.", 11, 0xFF8296AC);
        hint.setPadding(0, dp(12), 0, dp(8));
        root.addView(hint);
        Button back = new Button(this);
        back.setText("بازگشت");
        back.setAllCaps(false);
        back.setTextColor(Color.WHITE);
        GradientDrawable backBg = new GradientDrawable();
        backBg.setColor(0xFF203650); backBg.setCornerRadius(dp(16));
        GradientDrawable backMask = new GradientDrawable();
        backMask.setColor(Color.WHITE);
        backMask.setCornerRadius(dp(16));
        back.setBackground(new RippleDrawable(ColorStateList.valueOf(0x55FFFFFF), backBg, backMask));
        back.setElevation(dp(3));
        root.addView(back, new LinearLayout.LayoutParams(-1, dp(50)));
        back.setOnClickListener(v -> finish());

        setContentView(root);
    }

    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
    private float dp(float value) { return value * getResources().getDisplayMetrics().density; }
    private TextView label(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color); t.setGravity(Gravity.CENTER);
        return t;
    }

    private void openCountrySelection(String era) {
        Intent intent = new Intent(this, CountrySelectionActivity.class);
        intent.putExtra("selected_era", era);
        startActivity(intent);
    }

}
