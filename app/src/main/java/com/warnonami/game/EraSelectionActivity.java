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

    /** Small, offline-drawn historical and modern flags for the scenario menu. */
    private class FlagView extends View {
        private final String code;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF bounds = new RectF();

        FlagView(String code) {
            super(EraSelectionActivity.this);
            this.code = code;
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        private void rect(Canvas c, float l, float t, float r, float b, int color) {
            p.setColor(color); p.setStyle(Paint.Style.FILL);
            c.drawRect(l, t, r, b, p);
        }

        private void line(Canvas c, float x1, float y1, float x2, float y2, int color, float width) {
            p.setColor(color); p.setStrokeWidth(width); p.setStrokeCap(Paint.Cap.SQUARE);
            c.drawLine(x1, y1, x2, y2, p);
        }

        private void star(Canvas c, float cx, float cy, float radius, int color) {
            Path path = new Path();
            for (int k = 0; k < 10; k++) {
                double a = -Math.PI / 2 + k * Math.PI / 5;
                float rr = (k % 2 == 0) ? radius : radius * 0.42f;
                float x = cx + (float)Math.cos(a) * rr;
                float y = cy + (float)Math.sin(a) * rr;
                if (k == 0) path.moveTo(x, y); else path.lineTo(x, y);
            }
            path.close(); p.setColor(color); c.drawPath(path, p);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            bounds.set(0, 0, w, h);
            int white = Color.WHITE, blue = 0xFF16468C, red = 0xFFD52B1E;
            canvas.save();
            Path clip = new Path(); clip.addRoundRect(bounds, dp(3), dp(3), Path.Direction.CW);
            canvas.clipPath(clip);

            switch (code) {
                case "FR":
                    rect(canvas,0,0,w/3,h,0xFF0055A4); rect(canvas,w/3,0,2*w/3,h,white); rect(canvas,2*w/3,0,w,h,0xFFEF4135); break;
                case "RU":
                    rect(canvas,0,0,w,h/3,white); rect(canvas,0,h/3,w,2*h/3,0xFF0039A6); rect(canvas,0,2*h/3,w,h,0xFFD52B1E); break;
                case "DE":
                    rect(canvas,0,0,w,h/3,Color.BLACK); rect(canvas,0,h/3,w,2*h/3,white); rect(canvas,0,2*h/3,w,h,0xFFCE1126); break;
                case "SU":
                    rect(canvas,0,0,w,h,0xFFCC0000); star(canvas,w*0.5f,h*0.5f,h*0.28f,0xFFFFD700); break;
                case "CN":
                    rect(canvas,0,0,w,h,0xFFDE2910); star(canvas,w*0.27f,h*0.35f,h*0.25f,0xFFFFDE00); break;
                case "IN":
                    rect(canvas,0,0,w,h/3,0xFFFF9933); rect(canvas,0,h/3,w,2*h/3,white); rect(canvas,0,2*h/3,w,h,0xFF138808);
                    p.setColor(0xFF000080); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1)); canvas.drawCircle(w/2,h/2,h*0.16f,p); p.setStyle(Paint.Style.FILL); break;
                case "US":
                    for (int k=0;k<13;k++) rect(canvas,0,k*h/13,w,(k+1)*h/13,k%2==0?0xFFB22234:white);
                    rect(canvas,0,0,w*0.43f,h*0.54f,0xFF3C3B6E);
                    for (int row=0;row<3;row++) for (int col=0;col<4;col++) {
                        p.setColor(white); canvas.drawCircle(w*(0.06f+col*0.095f),h*(0.09f+row*0.16f),dp(0.65f),p);
                    } break;
                case "GB":
                    rect(canvas,0,0,w,h,0xFF012169);
                    line(canvas,0,0,w,h,white,dp(6)); line(canvas,w,0,0,h,white,dp(6));
                    line(canvas,0,0,w,h,0xFFC8102E,dp(2.5f)); line(canvas,w,0,0,h,0xFFC8102E,dp(2.5f));
                    rect(canvas,w*0.42f,0,w*0.58f,h,white); rect(canvas,0,h*0.36f,w,h*0.64f,white);
                    rect(canvas,w*0.46f,0,w*0.54f,h,0xFFC8102E); rect(canvas,0,h*0.43f,w,h*0.57f,0xFFC8102E); break;
                default: rect(canvas,0,0,w,h,blue);
            }
            canvas.restore();
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1)); p.setColor(0x667F91A5);
            canvas.drawRoundRect(bounds, dp(3), dp(3), p); p.setStyle(Paint.Style.FILL);
        }
    }
}
