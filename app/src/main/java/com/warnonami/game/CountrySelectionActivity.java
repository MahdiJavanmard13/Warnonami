package com.warnonami.game;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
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
            FlagView flag = new FlagView(flagCode(emoji, name));
            row.addView(flag, new LinearLayout.LayoutParams(dp(38), dp(25)));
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

    private String flagCode(String emoji, String name) {
        if (name.contains("شوروی")) return "SU";
        if (name.contains("امپراتوری آلمان")) return "DE_IMPERIAL";
        if (name.contains("اتریش-مجارستان")) return "AH";
        if (name.contains("عثمانی")) return "OT";
        if (name.contains("پادشاهی بلغارستان")) return "BG";
        if (name.contains("پادشاهی صربستان")) return "RS";
        if (name.contains("مونته‌نگرو")) return "ME";
        if (name.contains("امپراتوری روسیه")) return "RU_IMPERIAL";
        if (name.contains("اتحادیه آفریقای جنوبی")) return "ZA";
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
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas); float w=getWidth(),hh=getHeight(); int W=Color.WHITE, R=0xFFD52B1E, B=0xFF003399, G=0xFF009246, Y=0xFFFFD700;
            canvas.save(); Path clip=new Path(); r.set(0,0,w,hh);clip.addRoundRect(r,dp(3),dp(3),Path.Direction.CW);canvas.clipPath(clip);
            switch(code) {
                case "DE_IMPERIAL": h(canvas,Color.BLACK,W,0xFFCC0000); break;
                case "AH": h(canvas,0xFFCE2028,W,0xFFCE2028); rect(canvas,w*.42f,hh*.28f,w*.58f,hh*.72f,0xFFE7C65A); break;
                case "OT": rect(canvas,0,0,w,hh,0xFFE30A17); crescent(canvas,w*.43f,hh*.5f,hh*.27f,W,0xFFE30A17); break;
                case "RU_IMPERIAL": h(canvas,W,0xFF0039A6,R); break;
                case "SU": rect(canvas,0,0,w,hh,0xFFCC0000); star(canvas,w*.27f,hh*.28f,hh*.19f,Y); p.setColor(Y);p.setStrokeWidth(dp(2));canvas.drawLine(w*.20f,hh*.65f,w*.38f,hh*.65f,p);canvas.drawLine(w*.29f,hh*.52f,w*.29f,hh*.82f,p);canvas.drawLine(w*.23f,hh*.55f,w*.36f,hh*.77f,p);canvas.drawLine(w*.36f,hh*.55f,w*.23f,hh*.77f,p);break;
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
                default: h(canvas,0xFF1D4E89,W,0xFF1D4E89);break;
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
