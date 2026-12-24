package com.warnonami.game;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;
import java.io.InputStream;
import java.util.HashMap;
import android.view.View;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Arrays;

public class CountrySelectionActivity extends Activity {

    private String selectedEra;
    private String[] countries;
    private ArrayAdapter<String> adapter;

    // Current list: 193 UN members plus the two UN observer states.
    private static final String CURRENT_COUNTRIES =
            "🇦🇫|افغانستان\n🇦🇱|آلبانی\n🇩🇿|الجزایر\n🇦🇩|آندورا\n🇦🇴|آنگولا\n" +
            "🇦🇬|آنتیگوا و باربودا\n🇦🇷|آرژانتین\n🇦🇲|ارمنستان\n🇦🇺|استرالیا\n🇦🇹|اتریش\n" +
            "🇦🇿|آذربایجان\n🇧🇸|باهاما\n🇧🇭|بحرین\n🇧🇩|بنگلادش\n🇧🇧|باربادوس\n" +
            "🇧🇾|بلاروس\n🇧🇪|بلژیک\n🇧🇿|بلیز\n🇧🇯|بنین\n🇧🇹|بوتان\n" +
            "🇧🇴|بولیوی\n🇧🇦|بوسنی و هرزگوین\n🇧🇼|بوتسوانا\n🇧🇷|برزیل\n🇧🇳|برونئی\n" +
            "🇧🇬|بلغارستان\n🇧🇫|بورکینافاسو\n🇧🇮|بوروندی\n🇨🇻|کیپ‌ورد\n🇰🇭|کامبوج\n" +
            "🇨🇲|کامرون\n🇨🇦|کانادا\n🇨🇫|جمهوری آفریقای مرکزی\n🇹🇩|چاد\n🇨🇱|شیلی\n" +
            "🇨🇳|چین\n🇨🇴|کلمبیا\n🇰🇲|کومور\n🇨🇬|جمهوری کنگو\n🇨🇩|جمهوری دموکراتیک کنگو\n" +
            "🇨🇷|کاستاریکا\n🇨🇮|ساحل عاج\n🇭🇷|کرواسی\n🇨🇺|کوبا\n🇨🇾|قبرس\n" +
            "🇨🇿|چک\n🇩🇰|دانمارک\n🇩🇯|جیبوتی\n🇩🇲|دومینیکا\n🇩🇴|جمهوری دومینیکن\n" +
            "🇪🇨|اکوادور\n🇪🇬|مصر\n🇸🇻|السالوادور\n🇬🇶|گینه استوایی\n🇪🇷|اریتره\n" +
            "🇪🇪|استونی\n🇸🇿|اسواتینی\n🇪🇹|اتیوپی\n🇫🇯|فیجی\n🇫🇮|فنلاند\n" +
            "🇫🇷|فرانسه\n🇬🇦|گابن\n🇬🇲|گامبیا\n🇬🇪|گرجستان\n🇩🇪|آلمان\n" +
            "🇬🇭|غنا\n🇬🇷|یونان\n🇬🇩|گرنادا\n🇬🇹|گواتمالا\n🇬🇳|گینه\n" +
            "🇬🇼|گینه بیسائو\n🇬🇾|گویان\n🇭🇹|هائیتی\n🇭🇳|هندوراس\n🇭🇺|مجارستان\n" +
            "🇮🇸|ایسلند\n🇮🇳|هند\n🇮🇩|اندونزی\n🇮🇷|ایران\n🇮🇶|عراق\n" +
            "🇮🇪|ایرلند\n🇮🇱|اسرائیل\n🇮🇹|ایتالیا\n🇯🇲|جامائیکا\n🇯🇵|ژاپن\n" +
            "🇯🇴|اردن\n🇰🇿|قزاقستان\n🇰🇪|کنیا\n🇰🇮|کیریباتی\n🇰🇼|کویت\n" +
            "🇰🇬|قرقیزستان\n🇱🇦|لائوس\n🇱🇻|لتونی\n🇱🇧|لبنان\n🇱🇸|لسوتو\n" +
            "🇱🇷|لیبریا\n🇱🇾|لیبی\n🇱🇮|لیختن‌اشتاین\n🇱🇹|لیتوانی\n🇱🇺|لوکزامبورگ\n" +
            "🇲🇬|ماداگاسکار\n🇲🇼|مالاوی\n🇲🇾|مالزی\n🇲🇻|مالدیو\n🇲🇱|مالی\n" +
            "🇲🇹|مالت\n🇲🇭|جزایر مارشال\n🇲🇷|موریتانی\n🇲🇺|موریس\n🇲🇽|مکزیک\n" +
            "🇫🇲|میکرونزی\n🇲🇩|مولداوی\n🇲🇨|موناکو\n🇲🇳|مغولستان\n🇲🇪|مونته‌نگرو\n" +
            "🇲🇦|مراکش\n🇲🇿|موزامبیک\n🇲🇲|میانمار\n🇳🇦|نامیبیا\n🇳🇷|نائورو\n" +
            "🇳🇵|نپال\n🇳🇱|هلند\n🇳🇿|نیوزیلند\n🇳🇮|نیکاراگوئه\n🇳🇪|نیجر\n" +
            "🇳🇬|نیجریه\n🇰🇵|کره شمالی\n🇲🇰|مقدونیه شمالی\n🇳🇴|نروژ\n🇴🇲|عمان\n" +
            "🇵🇰|پاکستان\n🇵🇼|پالائو\n🇵🇸|فلسطین\n🇵🇦|پاناما\n🇵🇬|پاپوآ گینه نو\n" +
            "🇵🇾|پاراگوئه\n🇵🇪|پرو\n🇵🇭|فیلیپین\n🇵🇱|لهستان\n🇵🇹|پرتغال\n" +
            "🇶🇦|قطر\n🇷🇴|رومانی\n🇷🇺|روسیه\n🇷🇼|رواندا\n🇰🇳|سنت کیتس و نویس\n" +
            "🇱🇨|سنت لوسیا\n🇻🇨|سنت وینسنت و گرنادین‌ها\n🇼🇸|ساموآ\n🇸🇲|سان مارینو\n🇸🇹|سائوتومه و پرنسیپ\n" +
            "🇸🇦|عربستان سعودی\n🇸🇳|سنگال\n🇷🇸|صربستان\n🇸🇨|سیشل\n🇸🇱|سیرالئون\n" +
            "🇸🇬|سنگاپور\n🇸🇰|اسلواکی\n🇸🇮|اسلوونی\n🇸🇧|جزایر سلیمان\n🇸🇴|سومالی\n" +
            "🇿🇦|آفریقای جنوبی\n🇰🇷|کره جنوبی\n🇸🇸|سودان جنوبی\n🇪🇸|اسپانیا\n🇱🇰|سری‌لانکا\n" +
            "🇸🇩|سودان\n🇸🇷|سورینام\n🇸🇪|سوئد\n🇨🇭|سوئیس\n🇸🇾|سوریه\n" +
            "🇹🇯|تاجیکستان\n🇹🇿|تانزانیا\n🇹🇭|تایلند\n🇹🇱|تیمور شرقی\n🇹🇬|توگو\n" +
            "🇹🇴|تونگا\n🇹🇹|ترینیداد و توباگو\n🇹🇳|تونس\n🇹🇷|ترکیه\n🇹🇲|ترکمنستان\n" +
            "🇹🇻|تووالو\n🇺🇬|اوگاندا\n🇺🇦|اوکراین\n🇦🇪|امارات متحده عربی\n🇬🇧|بریتانیا\n" +
            "🇺🇸|ایالات متحده آمریکا\n🇺🇾|اروگوئه\n🇺🇿|ازبکستان\n🇻🇺|وانواتو\n🇻🇦|واتیکان\n" +
            "🇻🇪|ونزوئلا\n🇻🇳|ویتنام\n🇾🇪|یمن\n🇿🇲|زامبیا\n🇿🇼|زیمبابوه";

    private static final String WWI_COUNTRIES =
            "🇩🇪|امپراتوری آلمان\n🇦🇹|اتریش-مجارستان\n🇹🇷|امپراتوری عثمانی\n🇧🇬|پادشاهی بلغارستان\n" +
            "🇷🇸|پادشاهی صربستان\n🇲🇪|پادشاهی مونته‌نگرو\n🇷🇺|امپراتوری روسیه\n🇫🇷|فرانسه\n" +
            "🇬🇧|بریتانیا\n🇧🇪|بلژیک\n🇮🇹|ایتالیا\n🇯🇵|ژاپن\n🇷🇴|رومانی\n" +
            "🇬🇷|یونان\n🇵🇹|پرتغال\n🇺🇸|ایالات متحده آمریکا\n🇧🇷|برزیل\n🇹🇭|سیام\n" +
            "🇨🇳|جمهوری چین\n🇱🇷|لیبریا\n🇦🇱|آلبانی\n🇳🇱|هلند (بی‌طرف)\n🇱🇺|لوکزامبورگ\n" +
            "🇪🇸|اسپانیا (بی‌طرف)\n🇸🇪|سوئد (بی‌طرف)\n🇳🇴|نروژ (بی‌طرف)\n🇩🇰|دانمارک (بی‌طرف)\n" +
            "🇨🇭|سوئیس (بی‌طرف)\n🇮🇷|ایران (اعلام بی‌طرفی)\n🇦🇫|افغانستان\n🇪🇹|اتیوپی\n" +
            "🇲🇽|مکزیک\n🇦🇷|آرژانتین (بی‌طرف)\n🇨🇱|شیلی (بی‌طرف)\n🇨🇦|کانادا\n" +
            "🇦🇺|استرالیا\n🇳🇿|نیوزیلند\n🇿🇦|اتحادیه آفریقای جنوبی\n🇮🇳|هند بریتانیا";

    private static final String WWII_COUNTRIES =
            "🇩🇪|آلمان\n🇮🇹|پادشاهی ایتالیا\n🇯🇵|امپراتوری ژاپن\n🇬🇧|بریتانیا\n" +
            "🇫🇷|فرانسه\n🇵🇱|لهستان\n🇷🇺|اتحاد شوروی\n🇺🇸|ایالات متحده آمریکا\n" +
            "🇨🇳|جمهوری چین\n🇨🇦|کانادا\n🇦🇺|استرالیا\n🇳🇿|نیوزیلند\n🇮🇳|هند بریتانیا\n" +
            "🇳🇱|هلند\n🇧🇪|بلژیک\n🇳🇴|نروژ\n🇩🇰|دانمارک\n🇬🇷|یونان\n" +
            "🇾🇺|یوگسلاوی\n🇷🇴|رومانی\n🇭🇺|مجارستان\n🇧🇬|بلغارستان\n🇫🇮|فنلاند\n" +
            "🇸🇰|جمهوری اسلواکی (دوران جنگ)\n🇭🇷|دولت مستقل کرواسی\n🇹🇷|ترکیه\n🇲🇽|مکزیک\n" +
            "🇧🇷|برزیل\n🇿🇦|اتحادیه آفریقای جنوبی\n🇪🇹|اتیوپی\n🇱🇺|لوکزامبورگ\n" +
            "🇨🇿|سرزمین‌های چک / بوهم و موراویا\n🇪🇸|اسپانیا\n🇵🇹|پرتغال\n🇸🇪|سوئد\n" +
            "🇨🇭|سوئیس\n🇮🇪|ایرلند\n🇦🇫|افغانستان\n🇮🇷|ایران\n🇸🇦|عربستان سعودی\n" +
            "🇪🇬|مصر\n🇹🇭|تایلند\n🇵🇭|فیلیپین\n🇲🇳|مغولستان\n🇹🇼|تایوان (تحت حاکمیت ژاپن)\n" +
            "🇮🇸|ایسلند\n🇨🇺|کوبا\n🇨🇱|شیلی\n🇦🇷|آرژانتین\n🇹🇷|ترکیه\n" +
            "🇳🇵|نپال\n🇧🇴|بولیوی\n🇨🇴|کلمبیا\n🇻🇪|ونزوئلا\n🇵🇪|پرو\n" +
            "🇵🇾|پاراگوئه\n🇺🇾|اروگوئه\n🇪🇨|اکوادور\n🇨🇷|کاستاریکا\n🇵🇦|پاناما\n" +
            "🇬🇹|گواتمالا\n🇭🇳|هندوراس\n🇳🇮|نیکاراگوئه\n🇸🇻|السالوادور\n🇩🇴|جمهوری دومینیکن\n" +
            "🇭🇹|هائیتی\n🇱🇷|لیبریا\n🇮🇷|ایران";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        selectedEra = getIntent().getStringExtra("selected_era");
        if (selectedEra == null) selectedEra = "جهانی سوم (دوران معاصر)";
        countries = getCountriesForEra(selectedEra);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(28), dp(18), dp(20));
        root.setBackgroundColor(0xFF0F192D);

        TextView title = new TextView(this);
        title.setText("کشور خود را انتخاب کنید");
        title.setTextColor(0xFFFFFFFF);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView eraLabel = new TextView(this);
        eraLabel.setText("دوره: " + selectedEra);
        eraLabel.setTextColor(0xFF9DB8E8);
        eraLabel.setTextSize(15);
        eraLabel.setGravity(Gravity.CENTER);
        eraLabel.setPadding(0, 10, 0, 18);
        root.addView(eraLabel);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("جست‌وجوی کشور...");
        search.setTextColor(0xFFFFFFFF);
        search.setHintTextColor(0xFF9AA8BD);
        root.addView(search);

        ListView listView = new ListView(this);
        adapter = new FlagAdapter(countries);
        listView.setAdapter(adapter);
        listView.setDivider(new android.graphics.drawable.ColorDrawable(0xFF29384B));
        listView.setDividerHeight(dp(1));
        root.addView(listView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        TextView count = new TextView(this);
        count.setText("تعداد کشورها و حکومت‌های این دوره: " + countries.length);
        count.setTextColor(0xFF9DB8E8);
        count.setGravity(Gravity.CENTER);
        count.setPadding(0, 10, 0, 4);
        root.addView(count);

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.getFilter().filter(s);
            }
            @Override public void afterTextChanged(Editable s) { }
        });

        listView.setOnItemClickListener((parent, view, position, id) -> {
            String country = adapter.getItem(position);
            if (country != null) confirmCountry(country);
        });

        setContentView(root);
    }

    private String[] getCountriesForEra(String era) {
        String source;
        if (era.contains("اول")) source = WWI_COUNTRIES;
        else if (era.contains("دوم")) source = WWII_COUNTRIES;
        else source = CURRENT_COUNTRIES;

        return source.split("\\n");
    }

    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    /** Text rows use locally drawn flag artwork; no emoji glyphs are rendered. */
    private class FlagAdapter extends ArrayAdapter<String> {
        FlagAdapter(String[] items) { super(CountrySelectionActivity.this, android.R.layout.simple_list_item_1, new ArrayList<>(Arrays.asList(items))); }
        @Override public android.view.View getView(int position, android.view.View convertView, android.view.ViewGroup parent) {
            String entry = getItem(position);
            String[] parts = entry.split("\\|", 2);
            String emoji = parts.length > 0 ? parts[0] : "";
            String name = parts.length > 1 ? parts[1] : entry;
            LinearLayout row = new LinearLayout(CountrySelectionActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16), dp(13), dp(12), dp(13));
            String code = flagCode(emoji, name);
            FlagView flag = new FlagView(code);
            row.addView(flag, new LinearLayout.LayoutParams(dp(42), dp(28)));
            TextView label = new TextView(CountrySelectionActivity.this);
            label.setText(name);
            label.setTextColor(Color.WHITE);
            label.setTextSize(20);
            label.setGravity(Gravity.CENTER_VERTICAL);
            label.setPadding(dp(10), 0, 0, 0);
            row.addView(label, new LinearLayout.LayoutParams(0, -2, 1));
            return row;
        }
    }

    private final HashMap<String, Bitmap> flagBitmapCache = new HashMap<>();

    private Bitmap loadWikimediaFlag(String code) {
        if (flagBitmapCache.containsKey(code)) return flagBitmapCache.get(code);
        Bitmap bitmap = null;
        // Prefer the ten locally supplied WWI reference flags; keep PNG support
        // for any assets generated by the existing country-flag pipeline.
        try (InputStream input = getAssets().open("flags/" + code + ".jpg")) {
            bitmap = BitmapFactory.decodeStream(input);
        } catch (Exception ignored) {
            try (InputStream input = getAssets().open("flags/" + code + ".png")) {
                bitmap = BitmapFactory.decodeStream(input);
            } catch (Exception ignoredPng) {
                // Missing artwork stays blank rather than showing an inaccurate flag.
            }
        }
        flagBitmapCache.put(code, bitmap);
        return bitmap;
    }

    private String flagCode(String emoji, String name) {
        if (name.contains("ایران")) {
            if (selectedEra.contains("اول")) return "IR_1914";
            if (selectedEra.contains("دوم")) return "IR_WW2";
            return "IR";
        }
        if (name.contains("شوروی")) return "SU";
        if (name.contains("امپراتوری آلمان")) return "DE_IMPERIAL";
        if (name.contains("اتریش-مجارستان")) return "AH_MERCHANT";
        if (name.contains("عثمانی")) return "OT";
        if (name.contains("پادشاهی بلغارستان")) return "BG";
        if (name.contains("پادشاهی صربستان")) return "RS";
        if (name.contains("مونته‌نگرو")) return "ME_1914";
        if (name.contains("امپراتوری روسیه")) return "RU_IMPERIAL";
        if (name.contains("اتحادیه آفریقای جنوبی")) return "ZA";
        if (selectedEra.contains("دوم")) {
            if (name.equals("آلمان")) return "DE_WW2";
            if (name.contains("ایتالیا")) return "IT_KINGDOM";
            if (name.contains("ژاپن")) return "JP_WW2";
            if (name.contains("لهستان")) return "PL";
            if (name.contains("فنلاند")) return "FI";
            if (name.contains("مجارستان")) return "HU";
            if (name.contains("یوگسلاوی")) return "YU";
            if (name.contains("چین")) return "CN";
        }
        int first = emoji.codePointAt(0);
        int secondIndex = Character.charCount(first);
        int second = secondIndex < emoji.length() ? emoji.codePointAt(secondIndex) : -1;
        if (first >= 0x1F1E6 && first <= 0x1F1FF && second >= 0x1F1E6 && second <= 0x1F1FF) {
            return "" + (char)('A' + first - 0x1F1E6) + (char)('A' + second - 0x1F1E6);
        }
        return "UN";
    }

    private class FlagView extends View {
        private final String code;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        FlagView(String code) { super(CountrySelectionActivity.this); this.code = code; setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        private void rect(Canvas c,float l,float t,float rr,float b,int color) { p.setStyle(Paint.Style.FILL); p.setColor(color); c.drawRect(l,t,rr,b,p); }
        private void h(Canvas c,int a,int b,int d) { float w=getWidth(),hh=getHeight(); rect(c,0,0,w,hh/3,a); rect(c,0,hh/3,w,2*hh/3,b); rect(c,0,2*hh/3,w,hh,d); }
        private void v(Canvas c,int a,int b,int d) { float w=getWidth(),hh=getHeight(); rect(c,0,0,w/3,hh,a); rect(c,w/3,0,2*w/3,hh,b); rect(c,2*w/3,0,w,hh,d); }
        private void disc(Canvas c,float x,float y,float radius,int color) { p.setStyle(Paint.Style.FILL);p.setColor(color);c.drawCircle(x,y,radius,p); }
        private void star(Canvas c,float x,float y,float radius,int color) {
            Path path=new Path(); for(int i=0;i<10;i++){double a=-Math.PI/2+i*Math.PI/5;float rr=i%2==0?radius:radius*.42f;float xx=x+(float)Math.cos(a)*rr,yy=y+(float)Math.sin(a)*rr;if(i==0)path.moveTo(xx,yy);else path.lineTo(xx,yy);} path.close();p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawPath(path,p);
        }
        private void crescent(Canvas c,float x,float y,float radius,int color,int bg) { disc(c,x,y,radius,color);disc(c,x+radius*.38f,y-radius*.12f,radius*.82f,bg);star(c,x+radius*.95f,y-radius*.18f,radius*.25f,color); }
        private void nordic(Canvas c,int field,int crossColor,boolean verticalOffset) {
            float w=getWidth(),hh=getHeight(); rect(c,0,0,w,hh,field);
            float x=verticalOffset?w*.38f:w*.34f;
            rect(c,x-w*.055f,0,x+w*.055f,hh,crossColor);
            rect(c,0,hh*.40f,w,hh*.60f,crossColor);
        }
        private void diamond(Canvas c,int color) {
            float w=getWidth(),hh=getHeight(); Path q=new Path();
            q.moveTo(w*.5f,hh*.08f);q.lineTo(w*.94f,hh*.5f);q.lineTo(w*.5f,hh*.92f);q.lineTo(w*.06f,hh*.5f);q.close();
            p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawPath(q,p);
        }
        private void outlinedStar(Canvas c,float x,float y,float radius,int color,int edge) {
            star(c,x,y,radius,edge);star(c,x,y,radius*.78f,color);
        }
        private void line(Canvas c,float x1,float y1,float x2,float y2,int color,float width) {
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.SQUARE);p.setColor(color);
            c.drawLine(x1,y1,x2,y2,p);p.setStyle(Paint.Style.FILL);
        }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas); float w=getWidth(),hh=getHeight(); int W=Color.WHITE, R=0xFFD52B1E, B=0xFF003399, G=0xFF009246, Y=0xFFFFD700;
            canvas.save(); Path clip=new Path(); r.set(0,0,w,hh);clip.addRoundRect(r,dp(3),dp(3),Path.Direction.CW);canvas.clipPath(clip);
            switch(code) {
                case "DE_IMPERIAL": h(canvas,Color.BLACK,W,0xFFCC0000); break;
                case "AH": h(canvas,0xFFCE2028,W,0xFFCE2028); rect(canvas,w*.42f,hh*.28f,w*.58f,hh*.72f,0xFFE7C65A); break;
                case "OT": rect(canvas,0,0,w,hh,0xFFE30A17); crescent(canvas,w*.43f,hh*.5f,hh*.27f,W,0xFFE30A17); break;
                case "RU_IMPERIAL": h(canvas,W,0xFF0039A6,R); break;
                case "SU":
                    rect(canvas,0,0,w,hh,0xFFCC0000);
                    // Historically accurate canton placement; hammer and sickle are stylised as gold silhouettes.
                    outlinedStar(canvas,w*.27f,hh*.24f,hh*.18f,0xFFCC0000,Y);
                    p.setColor(Y);p.setStrokeWidth(dp(2.2f));p.setStrokeCap(Paint.Cap.ROUND);
                    canvas.drawLine(w*.22f,hh*.57f,w*.38f,hh*.78f,p);
                    canvas.drawLine(w*.38f,hh*.78f,w*.39f,hh*.53f,p);
                    canvas.drawLine(w*.25f,hh*.62f,w*.36f,hh*.62f,p);
                    Path sickle=new Path();sickle.moveTo(w*.19f,hh*.55f);sickle.cubicTo(w*.17f,hh*.37f,w*.34f,hh*.37f,w*.37f,hh*.49f);sickle.cubicTo(w*.30f,hh*.42f,w*.25f,hh*.46f,w*.25f,hh*.55f);sickle.close();p.setStyle(Paint.Style.FILL);p.setColor(Y);canvas.drawPath(sickle,p);break;
                case "GB": rect(canvas,0,0,w,hh,0xFF012169); p.setStrokeWidth(dp(5));p.setColor(W);canvas.drawLine(0,0,w,hh,p);canvas.drawLine(w,0,0,hh,p);p.setStrokeWidth(dp(2));p.setColor(R);canvas.drawLine(0,0,w,hh,p);canvas.drawLine(w,0,0,hh,p);rect(canvas,w*.42f,0,w*.58f,hh,W);rect(canvas,0,hh*.36f,w,hh*.64f,W);rect(canvas,w*.46f,0,w*.54f,hh,R);rect(canvas,0,hh*.43f,w,hh*.57f,R);break;
                case "FR": v(canvas,0xFF0055A4,W,0xFFEF4135);break;
                case "DE": h(canvas,Color.BLACK,0xFFDD0000,0xFFFFCE00);break;
                case "RU": h(canvas,W,0xFF0039A6,R);break;
                case "BG": h(canvas,W,0xFF00966E,R);break;
                case "RS": h(canvas,R,0xFF0C4076,W);break;
                case "ME": rect(canvas,0,0,w,hh,0xFFC8102E);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(Y);canvas.drawRect(dp(2),dp(2),w-dp(2),hh-dp(2),p);break;
                case "BE": v(canvas,Color.BLACK,0xFFFFD90C,R);break;
                case "IT": v(canvas,G,W,R);break;
                case "JP": rect(canvas,0,0,w,hh,W);disc(canvas,w/2,hh/2,hh*.28f,0xFFBC002D);break;
                case "RO": v(canvas,0xFF002B7F,0xFFFCD116,0xFFCE1126);break;
                case "GR": h(canvas,W,0xFF0D5EAF,W);for(int i=0;i<4;i++)rect(canvas,0,hh*(.18f+i*.16f),w,hh*(.23f+i*.16f),W);rect(canvas,0,0,w*.38f,hh*.58f,0xFF0D5EAF);rect(canvas,w*.14f,0,w*.24f,hh*.58f,W);rect(canvas,0,hh*.23f,w*.38f,hh*.35f,W);break;
                case "US": for(int i=0;i<13;i++)rect(canvas,0,hh*i/13,w,hh*(i+1)/13,i%2==0?0xFFB22234:W);rect(canvas,0,0,w*.43f,hh*.54f,0xFF3C3B6E);for(int y=0;y<3;y++)for(int x=0;x<4;x++)disc(canvas,w*(.06f+x*.095f),hh*(.09f+y*.16f),dp(.65f),W);break;
                case "CN": rect(canvas,0,0,w,hh,0xFFDE2910);star(canvas,w*.27f,hh*.35f,hh*.23f,0xFFFFDE00);break;
                case "IN": h(canvas,0xFFFF9933,W,0xFF138808);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));p.setColor(0xFF000080);canvas.drawCircle(w/2,hh/2,hh*.16f,p);break;
                case "TR": rect(canvas,0,0,w,hh,0xFFE30A17);crescent(canvas,w*.43f,hh*.5f,hh*.27f,W,0xFFE30A17);break;
                case "ZA": h(canvas,0xFFDE3831,W,0xFF007A4D);rect(canvas,0,hh*.32f,w*.55f,hh*.68f,0xFF002395);break;
                case "AH_MERCHANT":
                    rect(canvas,0,0,w,hh/3,0xFFED2939);rect(canvas,0,hh/3,w,2*hh/3,W);
                    rect(canvas,0,2*hh/3,w*.5f,hh,0xFFED2939);rect(canvas,w*.5f,2*hh/3,w,hh,0xFF477050);
                    rect(canvas,w*.19f,hh*.37f,w*.31f,hh*.64f,0xFFD5A33B);rect(canvas,w*.69f,hh*.37f,w*.81f,hh*.64f,0xFFD5A33B);break;
                case "ME_1914":
                    h(canvas,0xFFC8102E,0xFF174A8B,W);
                    p.setColor(0xFFD5A33B);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.3f));canvas.drawCircle(w*.5f,hh*.5f,hh*.18f,p);
                    p.setStyle(Paint.Style.FILL);star(canvas,w*.5f,hh*.5f,hh*.10f,0xFFD5A33B);break;
                case "DE_WW2": h(canvas,Color.BLACK,W,0xFFCC0000);break;
                case "IT_KINGDOM":
                    v(canvas,0xFF009246,W,0xFFCE2B37);rect(canvas,w*.43f,hh*.34f,w*.57f,hh*.66f,W);
                    p.setColor(0xFFB7A36A);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));canvas.drawRect(w*.43f,hh*.34f,w*.57f,hh*.66f,p);p.setStyle(Paint.Style.FILL);break;
                case "JP_WW2":
                    rect(canvas,0,0,w,hh,W);disc(canvas,w*.43f,hh*.5f,hh*.27f,0xFFBC002D);
                    for(int i=0;i<16;i++){double a=i*Math.PI/8;rect(canvas,w*.43f+(float)Math.cos(a)*hh*.27f-hh*.025f,hh*.5f+(float)Math.sin(a)*hh*.27f-hh*.025f,w*.43f+(float)Math.cos(a)*hh*.48f+hh*.025f,hh*.5f+(float)Math.sin(a)*hh*.48f+hh*.025f,0xFFBC002D);}break;
                case "YU": h(canvas,0xFF0C4076,W,0xFFD52B1E);break;
                case "AT": h(canvas,0xFFED2939,W,0xFFED2939);break;
                case "AR": h(canvas,0xFF74ACDF,W,W);disc(canvas,w*.5f,hh*.5f,hh*.11f,0xFFFFD700);break;
                case "AU": rect(canvas,0,0,w,hh,0xFF00008B);rect(canvas,0,0,w*.48f,hh*.52f,0xFF012169);rect(canvas,w*.20f,0,w*.28f,hh*.52f,W);rect(canvas,0,hh*.20f,w*.48f,hh*.31f,W);rect(canvas,w*.225f,0,w*.255f,hh*.52f,0xFFCC142B);rect(canvas,0,hh*.235f,w*.48f,hh*.285f,0xFFCC142B);star(canvas,w*.72f,hh*.68f,hh*.13f,W);star(canvas,w*.88f,hh*.42f,hh*.07f,W);star(canvas,w*.57f,hh*.84f,hh*.06f,W);break;
                case "NZ": rect(canvas,0,0,w,hh,0xFF00247D);rect(canvas,0,0,w*.48f,hh*.52f,0xFF012169);rect(canvas,w*.20f,0,w*.28f,hh*.52f,W);rect(canvas,0,hh*.20f,w*.48f,hh*.31f,W);rect(canvas,w*.225f,0,w*.255f,hh*.52f,0xFFCC142B);rect(canvas,0,hh*.235f,w*.48f,hh*.285f,0xFFCC142B);star(canvas,w*.72f,hh*.30f,hh*.10f,0xFFCC142B);star(canvas,w*.84f,hh*.53f,hh*.10f,0xFFCC142B);star(canvas,w*.62f,hh*.75f,hh*.10f,0xFFCC142B);break;
                case "CA": rect(canvas,0,0,w,hh,W);rect(canvas,0,0,w*.25f,hh,0xFFD80621);rect(canvas,w*.75f,0,w,hh,0xFFD80621);star(canvas,w*.5f,hh*.5f,hh*.25f,0xFFD80621);break;
                case "BR": rect(canvas,0,0,w,hh,0xFF009739);diamond(canvas,0xFFFFDF00);disc(canvas,w*.5f,hh*.5f,hh*.22f,0xFF002776);break;
                case "MX": v(canvas,0xFF006847,W,0xFFCE1126);disc(canvas,w*.5f,hh*.5f,hh*.08f,0xFF8C6A35);break;
                case "IR_1914":
                    h(canvas,0xFF239F40,W,0xFFDA0000);
                    // Qajar-era Lion and Sun emblem, drawn locally for the WWI scenario.
                    float sunX=w*.50f, sunY=hh*.50f, sunR=hh*.17f;
                    for(int ray=0;ray<12;ray++){
                        double a=ray*Math.PI/6;
                        line(canvas,sunX+(float)Math.cos(a)*sunR*.78f,sunY+(float)Math.sin(a)*sunR*.78f,
                                sunX+(float)Math.cos(a)*sunR*1.18f,sunY+(float)Math.sin(a)*sunR*1.18f,0xFFD5A33B,dp(1.2f));
                    }
                    disc(canvas,sunX,sunY,sunR,0xFFD5A33B);
                    Path lion=new Path();
                    lion.moveTo(w*.43f,hh*.57f); lion.lineTo(w*.57f,hh*.57f);
                    lion.lineTo(w*.55f,hh*.64f); lion.lineTo(w*.48f,hh*.64f);
                    lion.lineTo(w*.46f,hh*.60f); lion.lineTo(w*.43f,hh*.62f);
                    lion.lineTo(w*.41f,hh*.59f); lion.close();
                    p.setColor(0xFF8B4513); p.setStyle(Paint.Style.FILL); canvas.drawPath(lion,p);
                    star(canvas,w*.56f,hh*.43f,hh*.045f,0xFF8B4513);
                    break;
                case "IR": h(canvas,0xFF239F40,W,0xFFDA0000);rect(canvas,w*.45f,hh*.42f,w*.55f,hh*.58f,0xFFDA0000);break;
                case "IE": v(canvas,0xFF169B62,W,0xFFFF883E);break;
                case "NL": h(canvas,0xFFAE1C28,W,0xFF21468B);break;
                case "LU": h(canvas,0xFFED2939,W,0xFF00A1DE);break;
                case "PL": h(canvas,W,0xFFDC143C,W);break;
                case "UA": h(canvas,0xFF0057B7,0xFFFFD700,0xFFFFD700);break;
                case "ID": h(canvas,0xFFFF0000,W,0xFFFF0000);break;
                case "BD": rect(canvas,0,0,w,hh,0xFF006A4E);disc(canvas,w*.43f,hh*.5f,hh*.27f,0xFFF42A41);break;
                case "PK": rect(canvas,0,0,w,hh,0xFF01411C);rect(canvas,0,0,w*.22f,hh,W);crescent(canvas,w*.62f,hh*.5f,hh*.25f,W,0xFF01411C);break;
                case "SA": rect(canvas,0,0,w,hh,0xFF006C35);rect(canvas,w*.25f,hh*.67f,w*.75f,hh*.72f,W);break;
                case "IL": rect(canvas,0,0,w,hh,W);rect(canvas,0,hh*.22f,w,hh*.34f,0xFF0038B8);rect(canvas,0,hh*.66f,w,hh*.78f,0xFF0038B8);star(canvas,w*.5f,hh*.5f,hh*.18f,0xFF0038B8);break;
                case "LB": h(canvas,0xFFED1C24,W,0xFFED1C24);rect(canvas,w*.45f,hh*.35f,w*.55f,hh*.65f,0xFF007A3D);break;
                case "SY": h(canvas,0xFFCE1126,W,Color.BLACK);star(canvas,w*.36f,hh*.5f,hh*.10f,0xFF007A3D);star(canvas,w*.64f,hh*.5f,hh*.10f,0xFF007A3D);break;
                case "IQ": h(canvas,0xFFCE1126,W,Color.BLACK);break;
                case "JO": h(canvas,Color.BLACK,W,0xFF007A3D);Path j=new Path();j.moveTo(0,0);j.lineTo(w*.42f,hh*.5f);j.lineTo(0,hh);j.close();p.setColor(0xFFCE1126);canvas.drawPath(j,p);star(canvas,w*.12f,hh*.5f,hh*.08f,W);break;
                case "KW": h(canvas,0xFF007A3D,W,0xFFCE1126);rect(canvas,0,0,w*.25f,hh,Color.BLACK);break;
                case "QA": h(canvas,0xFF8D1B3D,0xFF8D1B3D,0xFF8D1B3D);rect(canvas,0,0,w*.34f,hh,W);for(int i=0;i<9;i++)rect(canvas,w*.30f,hh*i/9,w*.38f,hh*(i+.5f)/9,W);break;
                case "BH": rect(canvas,0,0,w,hh,0xFFCE1126);rect(canvas,0,0,w*.36f,hh,W);for(int i=0;i<5;i++){Path b=new Path();b.moveTo(w*.36f,hh*i/5);b.lineTo(w*.48f,hh*(i+.5f)/5);b.lineTo(w*.36f,hh*(i+1)/5);b.close();p.setColor(W);canvas.drawPath(b,p);}break;
                case "OM": h(canvas,W,0xFFDA0000,0xFF008000);rect(canvas,0,0,w*.25f,hh,0xFFDA0000);break;
                case "AE": h(canvas,0xFF00732F,W,Color.BLACK);rect(canvas,0,0,w*.25f,hh,0xFFFF0000);break;
                case "AF": h(canvas,Color.BLACK,0xFFD32011,0xFF007A36);break;
                case "ES": h(canvas,0xFFAA151B,0xFFF1BF00,0xFFAA151B);break;
                case "PT": rect(canvas,0,0,w*.4f,hh,0xFF006600);rect(canvas,w*.4f,0,w,hh,0xFFFF0000);disc(canvas,w*.4f,hh*.5f,hh*.18f,0xFFFFD700);break;
                case "CH": rect(canvas,0,0,w,hh,0xFFDA291C);rect(canvas,w*.42f,hh*.20f,w*.58f,hh*.80f,W);rect(canvas,w*.22f,hh*.42f,w*.78f,hh*.58f,W);break;
                case "SE": nordic(canvas,0xFF006AA7,0xFFFECC00,false);break;
                case "NO": nordic(canvas,0xFFBA0C2F,W,false);rect(canvas,w*.30f,0,w*.42f,hh,0xFF00205B);rect(canvas,0,hh*.40f,w,hh*.60f,0xFF00205B);break;
                case "DK": nordic(canvas,0xFFC8102E,W,false);break;
                case "FI": nordic(canvas,W,0xFF003580,false);break;
                case "IS": nordic(canvas,0xFF003897,W, false);rect(canvas,w*.30f,0,w*.42f,hh,0xFFD72828);rect(canvas,0,hh*.40f,w,hh*.60f,0xFFD72828);break;
                case "EE": h(canvas,0xFF4891D9,Color.BLACK,W);break;
                case "LV": h(canvas,0xFF9E3039,W,0xFF9E3039);break;
                case "LT": h(canvas,0xFFFDB913,0xFF006A44,0xFFC1272D);break;
                case "MD": v(canvas,0xFF003DA5,0xFFFFD200,0xFFCC092F);disc(canvas,w*.5f,hh*.5f,hh*.08f,0xFFB8860B);break;
                case "HU": h(canvas,0xFFCE2939,W,0xFF477050);break;
                case "SK": h(canvas,W,0xFF0B4EA2,0xFFEE1C25);break;
                case "SI": h(canvas,W,0xFF005DA4,0xFFED1C24);break;
                case "HR": h(canvas,0xFFED1C24,W,0xFF171796);break;
                case "BA": rect(canvas,0,0,w,hh,0xFF002395);Path ba=new Path();ba.moveTo(w*.3f,0);ba.lineTo(w,hh);ba.lineTo(w,0);ba.close();p.setColor(0xFFFECB00);canvas.drawPath(ba,p);for(int i=0;i<5;i++)star(canvas,w*(.42f+i*.12f),hh*(.12f+i*.17f),hh*.08f,W);break;
                case "AL": rect(canvas,0,0,w,hh,0xFFE41E20);disc(canvas,w*.5f,hh*.5f,hh*.2f,Color.BLACK);break;
                case "MK": rect(canvas,0,0,w,hh,0xFFFFD700);disc(canvas,w*.5f,hh*.5f,hh*.12f,0xFFCE2028);for(int i=0;i<8;i++){double a=i*Math.PI/4;Path ray=new Path();ray.moveTo(w*.5f,hh*.5f);ray.lineTo(w*.5f+(float)Math.cos(a)*w*.55f,hh*.5f+(float)Math.sin(a)*hh*.75f);ray.lineTo(w*.5f+(float)Math.cos(a+.12)*w*.55f,hh*.5f+(float)Math.sin(a+.12)*hh*.75f);ray.close();p.setColor(0xFFCE2028);canvas.drawPath(ray,p);}break;
                case "CZ": h(canvas,W,0xFFD7141A,W);Path cz=new Path();cz.moveTo(0,0);cz.lineTo(w*.5f,hh*.5f);cz.lineTo(0,hh);cz.close();p.setColor(0xFF11457E);canvas.drawPath(cz,p);break;
                case "TH": h(canvas,0xFFDA251D,W,0xFF241D4F);rect(canvas,0,hh*.33f,w,hh*.67f,0xFF241D4F);break;
                case "VN": rect(canvas,0,0,w,hh,0xFFDA251D);star(canvas,w*.5f,hh*.5f,hh*.30f,0xFFFFD700);break;
                case "KH": h(canvas,0xFF032EA1,0xFFE00025,0xFF032EA1);rect(canvas,w*.38f,hh*.35f,w*.62f,hh*.68f,W);break;
                case "LA": h(canvas,0xFFCE1126,0xFF002868,0xFFCE1126);disc(canvas,w*.5f,hh*.5f,hh*.20f,W);break;
                case "MM": h(canvas,0xFFFFD500,0xFF34B233,0xFFEA2839);star(canvas,w*.5f,hh*.5f,hh*.25f,W);break;
                case "PH": h(canvas,0xFF0038A8,0xFFCE1126,0xFFCE1126);Path ph=new Path();ph.moveTo(0,0);ph.lineTo(w*.48f,hh*.5f);ph.lineTo(0,hh);ph.close();p.setColor(W);canvas.drawPath(ph,p);disc(canvas,w*.12f,hh*.5f,hh*.07f,0xFFFCD116);break;
                case "KR": rect(canvas,0,0,w,hh,W);disc(canvas,w*.5f,hh*.5f,hh*.22f,0xFFCD2E3A);disc(canvas,w*.5f,hh*.58f,hh*.12f,0xFF0047A0);break;
                case "KP": h(canvas,0xFF024FA2,W,0xFFED1C27);rect(canvas,0,hh*.12f,w,hh*.20f,W);rect(canvas,0,hh*.80f,w,hh*.88f,W);disc(canvas,w*.28f,hh*.5f,hh*.14f,W);star(canvas,w*.28f,hh*.5f,hh*.12f,0xFFED1C27);break;
                case "ET": h(canvas,0xFF078930,0xFFFCDD09,0xFFDA121A);break;
                case "NG": v(canvas,0xFF008751,W,0xFF008751);break;
                case "GH": h(canvas,0xFFCE1126,0xFFFCD116,0xFF006B3F);star(canvas,w*.5f,hh*.5f,hh*.15f,Color.BLACK);break;
                case "KE": h(canvas,0xFF000000,0xFFBB0000,0xFF006600);rect(canvas,0,hh*.30f,w,hh*.37f,W);rect(canvas,0,hh*.63f,w,hh*.70f,W);break;
                case "TZ": rect(canvas,0,0,w,hh,0xFF1EB53A);Path tz=new Path();tz.moveTo(0,hh*.82f);tz.lineTo(w*.82f,0);tz.lineTo(w,0);tz.lineTo(w,hh*.18f);tz.lineTo(w*.18f,hh);tz.lineTo(0,hh);tz.close();p.setColor(Color.BLACK);canvas.drawPath(tz,p);break;
                case "UG": h(canvas,Color.BLACK,0xFFFCDC04,0xFFD90000);rect(canvas,0,hh*.33f,w,hh*.67f,0xFFFCDC04);disc(canvas,w*.5f,hh*.5f,hh*.10f,W);break;
                case "RW": h(canvas,0xFF00A1DE,0xFFFAD201,0xFF20603D);break;
                case "ZM": h(canvas,0xFF198A00,0xFFDE2010,0xFF000000);rect(canvas,w*.72f,hh*.60f,w*.80f,hh*.9f,0xFFEF7D00);break;
                case "ZW": h(canvas,W,0xFFFFD200,0xFF006400);Path zw=new Path();zw.moveTo(0,0);zw.lineTo(w*.28f,hh*.5f);zw.lineTo(0,hh);zw.close();p.setColor(W);canvas.drawPath(zw,p);star(canvas,w*.10f,hh*.5f,hh*.15f,0xFFFF0000);break;
                case "MA": h(canvas,0xFFC1272D,0xFFC1272D,0xFFC1272D);star(canvas,w*.5f,hh*.5f,hh*.23f,0xFF006233);break;
                case "DZ": v(canvas,W,0xFF006633,W);crescent(canvas,w*.62f,hh*.5f,hh*.18f,0xFFD21034,W);break;
                case "TN": rect(canvas,0,0,w,hh,0xFFE70013);disc(canvas,w*.5f,hh*.5f,hh*.27f,W);crescent(canvas,w*.5f,hh*.5f,hh*.17f,0xFFE70013,W);break;
                case "EG": h(canvas,0xFFCE1126,W,Color.BLACK);disc(canvas,w*.5f,hh*.5f,hh*.08f,0xFFC09300);break;
                case "CI": v(canvas,0xFFFF8200,W,0xFF009A44);break;
                case "SN": h(canvas,0xFF00853F,0xFFFDEF42,0xFFE31B23);star(canvas,w*.5f,hh*.5f,hh*.12f,0xFF00853F);break;
                case "CM": h(canvas,0xFF007A5E,0xFFCE1126,0xFFFCD116);star(canvas,w*.5f,hh*.5f,hh*.13f,0xFFFCD116);break;
                case "GA": h(canvas,0xFF009E60,0xFFFCD116,0xFF3A75C4);break;
                case "ML": h(canvas,0xFF14B53A,0xFFFCD116,0xFFCE1126);break;
                case "BF": h(canvas,0xFFEF2B2D,0xFF009E49,0xFF009E49);star(canvas,w*.5f,hh*.33f,hh*.12f,0xFFFCD116);break;
                case "NE": h(canvas,0xFFE05206,W,0xFF0DB02B);disc(canvas,w*.5f,hh*.5f,hh*.09f,0xFFE05206);break;
                case "TD": h(canvas,0xFF002664,0xFFFFD100,0xFFC60C30);break;
                case "CF": h(canvas,0xFF003082,W,0xFF289728);rect(canvas,0,hh*.40f,w,hh*.60f,0xFFD21034);star(canvas,w*.18f,hh*.18f,hh*.10f,0xFFFFD700);break;
                case "CD": h(canvas,0xFF007FFF,0xFF007FFF,0xFF007FFF);Path cd=new Path();cd.moveTo(0,hh*.15f);cd.lineTo(w,0);cd.lineTo(w,hh*.25f);cd.lineTo(0,hh*.40f);cd.close();p.setColor(0xFFF7D618);canvas.drawPath(cd,p);Path cd2=new Path();cd2.moveTo(0,hh*.60f);cd2.lineTo(w,hh*.45f);cd2.lineTo(w,hh*.70f);cd2.lineTo(0,hh*.85f);cd2.close();p.setColor(0xFFF7D618);canvas.drawPath(cd2,p);star(canvas,w*.22f,hh*.5f,hh*.13f,0xFFF7D618);break;
                case "CG": h(canvas,0xFF009543,W,0xFFDC241F);break;
                case "AO": h(canvas,0xFFCC092F,Color.BLACK,0xFFCC092F);disc(canvas,w*.5f,hh*.5f,hh*.15f,0xFFFFD700);break;
                case "MZ": h(canvas,0xFF009739,Color.BLACK,0xFFFFD100);rect(canvas,0,hh*.30f,w,hh*.38f,W);rect(canvas,0,hh*.62f,w,hh*.70f,0xFFFFD100);rect(canvas,0,0,w*.22f,hh,0xFFD21034);star(canvas,w*.11f,hh*.5f,hh*.10f,0xFFFFD100);break;
                case "NA": h(canvas,0xFF003580,0xFFFFCE00,0xFF009543);Path na=new Path();na.moveTo(0,0);na.lineTo(w*.45f,0);na.lineTo(0,hh*.45f);na.close();p.setColor(0xFF003580);canvas.drawPath(na,p);break;
                case "BW": h(canvas,0xFF75AADB,W,0xFF75AADB);rect(canvas,0,hh*.42f,w,hh*.58f,Color.BLACK);rect(canvas,0,hh*.39f,w,hh*.42f,W);rect(canvas,0,hh*.58f,w,hh*.61f,W);break;
                case "MG": v(canvas,W,0xFFFC3D32,W);rect(canvas,0,hh*.5f,w,hh,0xFF007E3A);break;
                case "MU": h(canvas,0xFFEA2839,0xFF1A206D,0xFFFFD500);rect(canvas,0,hh*.75f,w,hh,0xFF00A551);break;
                case "SC": h(canvas,0xFF003F87,W,0xFFD62828);Path sc=new Path();sc.moveTo(0,0);sc.lineTo(w*.45f,0);sc.lineTo(0,hh*.55f);sc.close();p.setColor(0xFFFCD856);canvas.drawPath(sc,p);break;
                case "SL": h(canvas,0xFF1EB53A,W,0xFF0072C6);break;
                case "LR": for(int i=0;i<11;i++)rect(canvas,0,hh*i/11,w,hh*(i+1)/11,i%2==0?0xFFBF0A30:W);rect(canvas,0,0,w*.42f,hh*.55f,0xFF002868);star(canvas,w*.21f,hh*.27f,hh*.15f,W);break;
                case "HT": h(canvas,0xFF00209F,0xFFD21034,0xFFD21034);rect(canvas,w*.38f,hh*.35f,w*.62f,hh*.65f,W);break;
                case "DO": h(canvas,W,0xFF002D62,W);rect(canvas,0,hh*.42f,w,hh*.58f,W);rect(canvas,w*.44f,0,w*.56f,hh,0xFFCE1126);break;
                case "CU": h(canvas,0xFF002A8F,W,0xFFCF142B);for(int i=0;i<3;i++)rect(canvas,0,hh*(i*2)/5,w,hh*(i*2+1)/5,W);Path cu=new Path();cu.moveTo(0,0);cu.lineTo(w*.42f,hh*.5f);cu.lineTo(0,hh);cu.close();p.setColor(0xFFCF142B);canvas.drawPath(cu,p);star(canvas,w*.12f,hh*.5f,hh*.12f,W);break;
                case "CL": h(canvas,W,0xFFD52B1E,W);rect(canvas,0,0,w*.36f,hh*.5f,0xFF0039A6);star(canvas,w*.18f,hh*.25f,hh*.13f,W);break;
                case "CO": h(canvas,0xFFFCD116,0xFF003893,0xFFCE1126);break;
                case "EC": h(canvas,0xFFFFD100,0xFF034EA2,0xFFED1C24);break;
                case "VE": h(canvas,0xFFFFCC00,0xFF00247D,0xFFCF142B);for(int i=0;i<7;i++)star(canvas,w*(.22f+i*.08f),hh*.49f,hh*.055f,W);break;
                case "UY": for(int i=0;i<9;i++)rect(canvas,0,hh*i/9,w,hh*(i+1)/9,i%2==0?W:0xFF0038A8);rect(canvas,0,0,w*.36f,hh*.55f,W);disc(canvas,w*.18f,hh*.27f,hh*.13f,0xFFFCD116);break;
                case "PY": h(canvas,0xFFD52B1E,W,0xFF0038A8);disc(canvas,w*.5f,hh*.5f,hh*.10f,0xFF0038A8);break;
                case "CR": h(canvas,0xFF002B7F,W,0xFFCE1126);rect(canvas,0,hh*.25f,w,hh*.75f,0xFFCE1126);break;
                case "PA": h(canvas,W,0xFFD21034,W);rect(canvas,0,0,w*.5f,hh*.5f,W);rect(canvas,w*.5f,hh*.5f,w,hh,W);star(canvas,w*.25f,hh*.25f,hh*.12f,0xFF005293);star(canvas,w*.75f,hh*.75f,hh*.12f,0xFFD21034);break;
                case "GT": h(canvas,0xFF4997D0,W,0xFF4997D0);disc(canvas,w*.5f,hh*.5f,hh*.07f,0xFF5B7F3B);break;
                case "HN": h(canvas,0xFF0073CF,W,0xFF0073CF);for(int i=0;i<5;i++)disc(canvas,w*(.38f+(i%3)*.12f),hh*(.32f+(i/3)*.35f),hh*.035f,0xFF0073CF);break;
                case "SV": h(canvas,0xFF0047AB,W,0xFF0047AB);break;
                case "NI": h(canvas,0xFF0067C6,W,0xFF0067C6);break;
                case "JM": rect(canvas,0,0,w,hh,0xFF009B3A);Path jm1=new Path();jm1.moveTo(0,0);jm1.lineTo(w*.5f,hh*.5f);jm1.lineTo(0,hh);jm1.close();p.setColor(0xFFFFD100);canvas.drawPath(jm1,p);Path jm2=new Path();jm2.moveTo(w,0);jm2.lineTo(w*.5f,hh*.5f);jm2.lineTo(w,hh);jm2.close();p.setColor(0xFFFFD100);canvas.drawPath(jm2,p);Path jm3=new Path();jm3.moveTo(0,0);jm3.lineTo(w*.5f,hh*.5f);jm3.lineTo(w,0);jm3.lineTo(w,hh);jm3.lineTo(w*.5f,hh*.5f);jm3.lineTo(0,hh);jm3.close();p.setColor(Color.BLACK);canvas.drawPath(jm3,p);break;
                case "TT": rect(canvas,0,0,w,hh,W);Path tt=new Path();tt.moveTo(w*.25f,0);tt.lineTo(w*.43f,0);tt.lineTo(w*.75f,hh);tt.lineTo(w*.57f,hh);tt.close();p.setColor(0xFFCE1126);canvas.drawPath(tt,p);break;
                case "FJ": rect(canvas,0,0,w,hh,0xFF68BFE5);rect(canvas,0,0,w*.42f,hh*.52f,0xFF012169);break;
                case "PG": h(canvas,0xFF000000,0xFFCE1126,0xFFCE1126);Path pg=new Path();pg.moveTo(0,0);pg.lineTo(w*.5f,hh*.5f);pg.lineTo(0,hh);pg.close();p.setColor(Color.BLACK);canvas.drawPath(pg,p);star(canvas,w*.16f,hh*.5f,hh*.15f,0xFFFFD700);break;
                case "WS": h(canvas,0xFFCE1126,0xFFCE1126,0xFFCE1126);rect(canvas,w*.52f,0,w,hh,0xFF002B7F);for(int i=0;i<4;i++)star(canvas,w*(.63f+(i%2)*.16f),hh*(.25f+(i/2)*.4f),hh*.06f,W);break;
                case "TO": rect(canvas,0,0,w,hh,0xFFC10000);rect(canvas,0,0,w*.5f,hh*.5f,W);rect(canvas,w*.20f,hh*.18f,w*.30f,hh*.32f,0xFFC10000);rect(canvas,w*.15f,hh*.23f,w*.35f,hh*.27f,0xFFC10000);break;
                case "VU": h(canvas,0xFFD21034,0xFF009543,0xFF009543);rect(canvas,0,hh*.38f,w,hh*.62f,Color.BLACK);break;
                case "SB": rect(canvas,0,0,w,hh,0xFF0051BA);rect(canvas,0,0,w*.5f,hh*.52f,0xFF012169);star(canvas,w*.72f,hh*.38f,hh*.09f,W);break;
                case "KI": rect(canvas,0,0,w,hh,0xFFCE1126);rect(canvas,0,hh*.5f,w,hh,0xFF003F87);star(canvas,w*.5f,hh*.5f,hh*.17f,W);break;
                case "NR": h(canvas,0xFF002B7F,0xFFFFD100,0xFF002B7F);break;
                case "MH": rect(canvas,0,0,w,hh,0xFF003893);Path mh=new Path();mh.moveTo(w*.5f,hh*.12f);mh.lineTo(w*.88f,hh*.5f);mh.lineTo(w*.5f,hh*.88f);mh.lineTo(w*.12f,hh*.5f);mh.close();p.setColor(W);canvas.drawPath(mh,p);break;
                case "FM": rect(canvas,0,0,w,hh,0xFF75B2DD);star(canvas,w*.5f,hh*.5f,hh*.23f,W);break;
                case "PW": rect(canvas,0,0,w,hh,0xFF4AADD6);disc(canvas,w*.62f,hh*.5f,hh*.27f,0xFFFFDE00);break;
                case "NRU": rect(canvas,0,0,w,hh,0xFF002B7F);disc(canvas,w*.5f,hh*.5f,hh*.25f,0xFFFFD100);break;
                case "MV": rect(canvas,0,0,w,hh,0xFFC8102E);rect(canvas,w*.22f,hh*.2f,w*.78f,hh*.8f,0xFF007E3A);crescent(canvas,w*.5f,hh*.5f,hh*.20f,W,0xFF007E3A);break;
                case "NP": rect(canvas,0,0,w,hh,0xFFDC143C);Path np=new Path();np.moveTo(0,0);np.lineTo(w*.76f,hh*.18f);np.lineTo(0,hh*.48f);np.close();p.setColor(0xFF003893);canvas.drawPath(np,p);Path np2=new Path();np2.moveTo(0,hh*.46f);np2.lineTo(w*.76f,hh*.68f);np2.lineTo(0,hh);np2.close();p.setColor(0xFF003893);canvas.drawPath(np2,p);disc(canvas,w*.23f,hh*.25f,hh*.08f,W);crescent(canvas,w*.24f,hh*.70f,hh*.09f,W,0xFFDC143C);break;
                case "BT": h(canvas,0xFFFFA500,0xFFFFA500,0xFFFFA500);Path bt=new Path();bt.moveTo(0,0);bt.lineTo(w,hh);bt.lineTo(w,0);bt.close();p.setColor(0xFFFFA500);canvas.drawPath(bt,p);Path bt2=new Path();bt2.moveTo(0,0);bt2.lineTo(w,0);bt2.lineTo(0,hh);bt2.close();p.setColor(0xFFFFD520);canvas.drawPath(bt2,p);disc(canvas,w*.5f,hh*.5f,hh*.12f,W);break;
                case "MN": h(canvas,0xFFC4272F,0xFF015197,0xFFC4272F);disc(canvas,w*.5f,hh*.5f,hh*.09f,0xFFFFD700);break;
                case "KZ": rect(canvas,0,0,w,hh,0xFF00AFCA);disc(canvas,w*.5f,hh*.37f,hh*.12f,0xFFFFD700);break;
                case "UZ": h(canvas,0xFF0099B5,W,0xFF1EB53A);rect(canvas,0,hh*.30f,w,hh*.34f,0xFFCE1126);rect(canvas,0,hh*.66f,w,hh*.70f,0xFFCE1126);crescent(canvas,w*.18f,hh*.17f,hh*.09f,W,0xFF0099B5);break;
                case "KG": rect(canvas,0,0,w,hh,0xFFE8112D);disc(canvas,w*.5f,hh*.5f,hh*.23f,0xFFFFD700);break;
                case "TJ": h(canvas,0xFFCC0000,W,0xFF006600);rect(canvas,w*.36f,hh*.39f,w*.64f,hh*.61f,0xFFF8C300);break;
                case "TM": h(canvas,0xFF00843D,0xFF00843D,0xFF00843D);rect(canvas,w*.16f,0,w*.28f,hh,0xFFB22222);break;
                case "AM": h(canvas,0xFFD90012,0xFF0033A0,0xFFF2A800);break;
                case "GE": rect(canvas,0,0,w,hh,W);rect(canvas,w*.45f,0,w*.55f,hh,0xFFFF0000);rect(canvas,0,hh*.42f,w,hh*.58f,0xFFFF0000);for(int x=0;x<2;x++)for(int y=0;y<2;y++){float cx=x==0?w*.25f:w*.75f,cy=y==0?hh*.25f:hh*.75f;rect(canvas,cx-dp(1),cy-dp(4),cx+dp(1),cy+dp(4),0xFFFF0000);rect(canvas,cx-dp(4),cy-dp(1),cx+dp(4),cy+dp(1),0xFFFF0000);}break;
                case "AZ": h(canvas,0xFF00B5E2,0xFFEF3340,0xFF509E2F);disc(canvas,w*.5f,hh*.5f,hh*.10f,W);break;
                case "AD": v(canvas,0xFF10069F,0xFFFEDD00,0xFFD50032);break;
                case "MC": h(canvas,0xFFCE1126,W,0xFFCE1126);break;
                case "SM": h(canvas,W,0xFF5EB6E4,W);break;
                case "VA": h(canvas,W,0xFFFFD700,W);disc(canvas,w*.75f,hh*.5f,hh*.10f,0xFFB08D57);break;
                case "AG": h(canvas,0xFFCE1126,0xFF000000,W);Path ag=new Path();ag.moveTo(0,hh);ag.lineTo(w*.5f,0);ag.lineTo(w,hh);ag.close();p.setColor(0xFF0072C6);canvas.drawPath(ag,p);break;
                case "BS": h(canvas,0xFF00ABC9,0xFF00ABC9,0xFF00ABC9);Path bs=new Path();bs.moveTo(0,0);bs.lineTo(w*.38f,hh*.5f);bs.lineTo(0,hh);bs.close();p.setColor(Color.BLACK);canvas.drawPath(bs,p);break;
                case "BB": h(canvas,0xFF00267F,0xFFFFC726,0xFF00267F);disc(canvas,w*.5f,hh*.5f,hh*.14f,Color.BLACK);break;
                case "BZ": h(canvas,0xFFCE1126,0xFF003F87,0xFFCE1126);rect(canvas,0,hh*.12f,w,hh*.88f,0xFF003F87);break;
                case "GD": h(canvas,0xFFCE1126,0xFFCE1126,0xFFCE1126);rect(canvas,w*.32f,0,w*.68f,hh,0xFF009739);rect(canvas,0,hh*.32f,w,hh*.68f,0xFF009739);star(canvas,w*.5f,hh*.5f,hh*.16f,0xFFFFD700);break;
                case "KN": h(canvas,0xFF009739,0xFFCE1126,0xFF009739);Path kn=new Path();kn.moveTo(0,0);kn.lineTo(w,hh);line(canvas,0,0,w,hh,Color.BLACK,dp(5));break;
                case "LC": rect(canvas,0,0,w,hh,0xFF66CCFF);Path lc=new Path();lc.moveTo(w*.5f,hh*.12f);lc.lineTo(w*.78f,hh*.85f);lc.lineTo(w*.22f,hh*.85f);lc.close();p.setColor(W);canvas.drawPath(lc,p);break;
                case "VC": h(canvas,0xFF002674,0xFFFCD116,0xFF007A3D);break;
                case "ST": h(canvas,0xFF12AD2B,0xFFFFD100,0xFF12AD2B);rect(canvas,0,hh*.34f,w,hh*.66f,0xFFCE1126);star(canvas,w*.28f,hh*.5f,hh*.10f,W);star(canvas,w*.44f,hh*.5f,hh*.10f,W);break;
                case "GQ": h(canvas,0xFF3E9A00,W,0xFFE32118);Path gq=new Path();gq.moveTo(0,0);gq.lineTo(w*.28f,hh*.5f);gq.lineTo(0,hh);gq.close();p.setColor(0xFF0073CE);canvas.drawPath(gq,p);break;
                case "ER": h(canvas,0xFF12AD2B,0xFFFFD100,0xFFEA0437);Path er=new Path();er.moveTo(0,0);er.lineTo(w*.58f,hh*.5f);er.lineTo(0,hh);er.close();p.setColor(0xFFEA0437);canvas.drawPath(er,p);break;
                case "DJ": h(canvas,0xFF6AB2E7,W,0xFF12AD2B);Path dj=new Path();dj.moveTo(0,0);dj.lineTo(w*.45f,hh*.5f);dj.lineTo(0,hh);dj.close();p.setColor(W);canvas.drawPath(dj,p);star(canvas,w*.12f,hh*.5f,hh*.10f,0xFFD7141A);break;
                case "KM": h(canvas,0xFFFFD100,0xFF3A75C4,0xFFCE1126);v(canvas,0xFF009739,W,0xFF009739);crescent(canvas,w*.18f,hh*.5f,hh*.14f,W,0xFF009739);break;
                case "CV": v(canvas,0xFF003893,0xFF003893,0xFF003893);for(int i=0;i<5;i++)rect(canvas,0,hh*(.60f+i*.07f),w,hh*(.63f+i*.07f),0xFFCE1126);for(int i=0;i<10;i++){double a=i*Math.PI/5;star(canvas,w*.45f+(float)Math.cos(a)*hh*.20f,hh*.48f+(float)Math.sin(a)*hh*.20f,hh*.045f,0xFFFFD100);}break;
                case "BI": h(canvas,W,0xFFCE1126,W);disc(canvas,w*.5f,hh*.5f,hh*.16f,W);for(int i=0;i<3;i++)star(canvas,w*(.42f+i*.08f),hh*.5f,hh*.05f,0xFFCE1126);break;
                case "SZ": h(canvas,0xFF3E5EB9,0xFFFFD900,0xFF3E5EB9);rect(canvas,0,hh*.35f,w,hh*.65f,0xFFB10C0C);break;
                case "LS": h(canvas,0xFF00209F,W,0xFF009543);break;
                case "MW": h(canvas,0xFFCE1126,0xFF000000,0xFF339E35);disc(canvas,w*.5f,hh*.33f,hh*.12f,0xFFCE1126);break;
                case "MR": rect(canvas,0,0,w,hh,0xFF006233);rect(canvas,0,hh*.22f,w,hh*.78f,0xFF006233);h(canvas,0xFF006233,0xFF006233,0xFF006233);rect(canvas,0,hh*.20f,w,hh*.27f,0xFFFFD700);rect(canvas,0,hh*.73f,w,hh*.80f,0xFFFFD700);crescent(canvas,w*.5f,hh*.5f,hh*.13f,0xFFFFD700,0xFF006233);break;
                case "TL": h(canvas,0xFFDC241F,W,0xFFDC241F);Path tl=new Path();tl.moveTo(0,0);tl.lineTo(w*.55f,hh*.5f);tl.lineTo(0,hh);tl.close();p.setColor(0xFFFFC726);canvas.drawPath(tl,p);break;
                case "TG": h(canvas,0xFF006A4E,W,0xFF006A4E);rect(canvas,0,0,w*.4f,hh*.5f,0xFFFFD100);break;
                case "TV": rect(canvas,0,0,w,hh,0xFF5B97B1);rect(canvas,0,0,w*.45f,hh*.45f,W);star(canvas,w*.65f,hh*.5f,hh*.10f,W);break;
                case "YE": h(canvas,0xFFCE1126,W,Color.BLACK);break;
                case "SD": h(canvas,0xFFD21034,W,Color.BLACK);Path sd=new Path();sd.moveTo(0,0);sd.lineTo(w*.38f,hh*.5f);sd.lineTo(0,hh);sd.close();p.setColor(0xFF007229);canvas.drawPath(sd,p);break;
                case "SS": h(canvas,Color.BLACK,0xFFCE1126,0xFF007A3D);rect(canvas,0,hh*.30f,w,hh*.70f,W);Path ss=new Path();ss.moveTo(0,0);ss.lineTo(w*.35f,hh*.5f);ss.lineTo(0,hh);ss.close();p.setColor(0xFF007A3D);canvas.drawPath(ss,p);star(canvas,w*.12f,hh*.5f,hh*.10f,0xFFFFD100);break;
                case "SO": h(canvas,0xFF4189DD,0xFF4189DD,0xFF4189DD);star(canvas,w*.5f,hh*.5f,hh*.20f,W);break;
                case "LK": h(canvas,0xFFFFBE29,0xFFFFBE29,0xFFFFBE29);rect(canvas,0,0,w*.25f,hh,0xFF00534E);rect(canvas,w*.25f,0,w*.5f,hh,0xFFFFA426);rect(canvas,w*.5f,0,w,hh,0xFF8D153A);break;
                case "BY": h(canvas,W,0xFFCE1720,0xFFCE1720);rect(canvas,0,0,w*.22f,hh,0xFFCE1720);for(int i=0;i<8;i++)rect(canvas,w*.05f,hh*(i*.12f),w*.18f,hh*(i*.12f+.035f),W);break;
                case "BJ": v(canvas,0xFF008751,0xFFFCD116,0xFFE8112D);break;
                case "BO": h(canvas,0xFFD52B1E,0xFFF9E300,0xFF007934);break;
                case "BN": rect(canvas,0,0,w,hh,0xFFF7E017);line(canvas,0,0,w,hh,W,dp(5));line(canvas,0,0,w,hh,Color.BLACK,dp(2));break;
                case "CY": rect(canvas,0,0,w,hh,W);disc(canvas,w*.5f,hh*.5f,hh*.14f,0xFFD57800);break;
                case "DM": rect(canvas,0,0,w,hh,0xFF006B3F);rect(canvas,0,hh*.34f,w,hh*.42f,0xFFFFD700);rect(canvas,0,hh*.58f,w,hh*.66f,0xFFFFD700);rect(canvas,w*.40f,0,w*.48f,hh,0xFFFFD700);rect(canvas,w*.52f,0,w*.60f,hh,0xFFFFD700);rect(canvas,w*.44f,0,w*.56f,hh,Color.BLACK);rect(canvas,0,hh*.44f,w,hh*.56f,Color.BLACK);disc(canvas,w*.5f,hh*.5f,hh*.12f,0xFFCE1126);break;
                case "GM": h(canvas,0xFFCE1126,W,0xFF0C1C8C);rect(canvas,0,hh*.39f,w,hh*.61f,0xFF0C1C8C);rect(canvas,0,hh*.66f,w,hh,0xFF3A7728);break;
                case "GN": h(canvas,0xFFCE1126,0xFFFCD116,0xFF009460);break;
                case "GW": h(canvas,0xFFFCD116,0xFF009E49,0xFFFCD116);rect(canvas,0,0,w*.38f,hh,0xFFCE1126);star(canvas,w*.19f,hh*.5f,hh*.13f,Color.BLACK);break;
                case "GY": rect(canvas,0,0,w,hh,0xFF009E49);Path gy=new Path();gy.moveTo(0,0);gy.lineTo(w*.92f,hh*.5f);gy.lineTo(0,hh);gy.close();p.setColor(0xFFFFD100);canvas.drawPath(gy,p);Path gy2=new Path();gy2.moveTo(0,0);gy2.lineTo(w*.62f,hh*.5f);gy2.lineTo(0,hh);gy2.close();p.setColor(W);canvas.drawPath(gy2,p);Path gy3=new Path();gy3.moveTo(0,0);gy3.lineTo(w*.52f,hh*.5f);gy3.lineTo(0,hh);gy3.close();p.setColor(Color.BLACK);canvas.drawPath(gy3,p);break;
                case "LY": h(canvas,0xFFE70013,Color.BLACK,0xFF239E46);crescent(canvas,w*.5f,hh*.5f,hh*.13f,W,Color.BLACK);break;
                case "LI": h(canvas,0xFF002B7F,0xFFCE1126,0xFFCE1126);rect(canvas,w*.72f,hh*.12f,w*.86f,hh*.30f,0xFFFFD700);break;
                case "MY": for(int i=0;i<14;i++)rect(canvas,0,hh*i/14,w,hh*(i+1)/14,i%2==0?0xFFCC0001:W);rect(canvas,0,0,w*.48f,hh*.54f,0xFF010066);crescent(canvas,w*.20f,hh*.27f,hh*.16f,0xFFFFCC00,0xFF010066);star(canvas,w*.33f,hh*.27f,hh*.12f,0xFFFFCC00);break;
                case "MT": v(canvas,W,0xFFCF142B,W);line(canvas,w*.22f,hh*.12f,w*.32f,hh*.22f,0xFF777777,dp(1.2f));line(canvas,w*.32f,hh*.12f,w*.22f,hh*.22f,0xFF777777,dp(1.2f));break;
                case "PS": h(canvas,Color.BLACK,W,0xFF009736);Path ps=new Path();ps.moveTo(0,0);ps.lineTo(w*.42f,hh*.5f);ps.lineTo(0,hh);ps.close();p.setColor(0xFFEE2A35);canvas.drawPath(ps,p);break;
                case "PE": h(canvas,0xFFD91023,W,0xFFD91023);break;
                case "SG": h(canvas,0xFFEF3340,W,0xFFEF3340);crescent(canvas,w*.30f,hh*.30f,hh*.14f,W,0xFFEF3340);for(int i=0;i<5;i++){double a=i*Math.PI*2/5;star(canvas,w*.30f+(float)Math.cos(a)*hh*.16f,hh*.30f+(float)Math.sin(a)*hh*.16f,hh*.035f,W);}break;
                case "SR": h(canvas,0xFF377E3F,W,0xFF377E3F);rect(canvas,0,hh*.30f,w,hh*.70f,0xFFB40A2D);star(canvas,w*.5f,hh*.5f,hh*.16f,0xFFFCD116);break;
                default: rect(canvas,0,0,w,hh,0xFF25364A);break;
            }
            canvas.restore();p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));p.setColor(0x667F91A5);canvas.drawRoundRect(r,dp(3),dp(3),p);p.setStyle(Paint.Style.FILL);
        }
    }

    private void confirmCountry(String countryEntry) {
        String[] parts = countryEntry.split("\\|", 2);
        String countryName = parts.length > 1 ? parts[1] : countryEntry;
        new AlertDialog.Builder(this)
                .setTitle("تأیید کشور")
                .setMessage("کشور «" + countryName + "» برای دوره «" + selectedEra + "» انتخاب شود؟")
                .setPositiveButton("تأیید", (dialog, which) -> {
                    android.content.Intent intent = new android.content.Intent(
                            this, GameDashboardActivity.class);
                    intent.putExtra("selected_era", selectedEra);
                    intent.putExtra("selected_country", countryName);
                    startActivity(intent);
                })
                .setNegativeButton("بازگشت", null)
                .show();
    }
}
