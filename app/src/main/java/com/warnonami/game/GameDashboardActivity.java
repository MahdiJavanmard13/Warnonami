package com.warnonami.game;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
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
        WorldMapView map = new WorldMapView(this);
        mapFrame.addView(map, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(210)));
        TextView mapNote = label("نقشهٔ سیاسی با مرز کشورها در مرحلهٔ توسعه است", 12, muted);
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

    private static class WorldMapView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        WorldMapView(Activity activity) {
            super(activity);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float sx = getWidth() / 1000f;
            float sy = getHeight() / 520f;
            canvas.save();
            canvas.scale(sx, sy);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFF0D2137);
            canvas.drawRect(0, 0, 1000, 520, paint);

            paint.setColor(0xFF173650);
            for (int x = 0; x < 1000; x += 80) canvas.drawLine(x, 0, x, 520, paint);
            for (int y = 0; y < 520; y += 65) canvas.drawLine(0, y, 1000, y, paint);

            paint.setColor(0xFF527D72);
            drawLand(canvas, new float[]{65,95,115,55,175,35,225,65,250,125,220,165,190,205,165,260,130,245,105,190,75,165,50,120});
            drawLand(canvas, new float[]{205,270,255,280,285,325,300,385,275,455,245,420,230,355,210,320});
            drawLand(canvas, new float[]{420,80,465,55,515,65,545,95,585,105,610,145,580,175,545,165,525,205,490,190,465,155,430,145,405,110});
            drawLand(canvas, new float[]{485,205,530,195,560,230,555,285,530,350,500,405,475,360,460,300,465,245});
            drawLand(canvas, new float[]{575,75,650,45,735,55,815,90,900,105,955,150,925,190,865,180,830,220,775,205,735,175,690,190,650,155,610,145});
            drawLand(canvas, new float[]{790,300,835,285,885,305,905,350,875,395,830,410,795,380,775,340});

            paint.setColor(0xFF9CBBA9);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3);
            drawCoast(canvas, new float[]{65,95,115,55,175,35,225,65,250,125,220,165,190,205,165,260,130,245,105,190,75,165,50,120});
            drawCoast(canvas, new float[]{205,270,255,280,285,325,300,385,275,455,245,420,230,355,210,320});
            drawCoast(canvas, new float[]{420,80,465,55,515,65,545,95,585,105,610,145,580,175,545,165,525,205,490,190,465,155,430,145,405,110});
            drawCoast(canvas, new float[]{485,205,530,195,560,230,555,285,530,350,500,405,475,360,460,300,465,245});
            drawCoast(canvas, new float[]{575,75,650,45,735,55,815,90,900,105,955,150,925,190,865,180,830,220,775,205,735,175,690,190,650,155,610,145});
            drawCoast(canvas, new float[]{790,300,835,285,885,305,905,350,875,395,830,410,795,380,775,340});

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFFD6C18F);
            paint.setTextSize(23);
            canvas.drawText("WORLD MAP  •  POLITICAL LAYERS NEXT", 245, 485, paint);
            canvas.restore();
        }

        private void drawLand(Canvas canvas, float[] points) {
            canvas.drawPath(makePath(points), paint);
        }

        private void drawCoast(Canvas canvas, float[] points) {
            canvas.drawPath(makePath(points), paint);
        }

        private Path makePath(float[] points) {
            Path path = new Path();
            if (points.length < 4) return path;
            path.moveTo(points[0], points[1]);
            for (int i = 2; i < points.length; i += 2) path.lineTo(points[i], points[i + 1]);
            path.close();
            return path;
        }
    }
}
