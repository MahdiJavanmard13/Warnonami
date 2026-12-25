package com.warnonami.game;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Region;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.widget.Toast;
import android.util.JsonReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.zip.GZIPInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Offline political map with fitted projection, labels, pan, pinch zoom and country hit-testing. */
public class PoliticalWorldMapView extends View {
    public interface CountryTapListener { void onCountryTap(String name, String code); }
    private static final float MAP_W=1000f, MAP_H=500f;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<CountryShape> countries=new ArrayList<>();
    private final ScaleGestureDetector scaleDetector;
    private final CountryTapListener listener;
    private float zoom=1f, offsetX, offsetY, downX, downY, lastX, lastY, baseScale=1f;
    private boolean dragged;
    private CountryShape selected;

    private static class CountryShape {
        String name,code; Path path; Region hit; RectF bounds=new RectF(); int color;
    }

    public PoliticalWorldMapView(Context context, CountryTapListener listener) {
        super(context); this.listener=listener; setLayerType(View.LAYER_TYPE_SOFTWARE,null);
        scaleDetector=new ScaleGestureDetector(context,new ScaleGestureDetector.SimpleOnScaleGestureListener(){
            @Override public boolean onScale(ScaleGestureDetector d){
                float old=zoom; zoom=Math.max(1f,Math.min(7f,zoom*d.getScaleFactor()));
                float ratio=zoom/old, fx=d.getFocusX(), fy=d.getFocusY();
                offsetX=fx-(fx-offsetX)*ratio; offsetY=fy-(fy-offsetY)*ratio;
                clampOffsets(); invalidate(); return true;
            }
        });
        loadMap();
    }

    private void loadMap(){
        try(InputStream raw=getContext().getAssets().open("map/countries.geojson.gz");
            GZIPInputStream gzip=new GZIPInputStream(raw);
            JsonReader reader=new JsonReader(new InputStreamReader(gzip,StandardCharsets.UTF_8))){
            reader.beginObject();
            while(reader.hasNext()){
                String key=reader.nextName();
                if("features".equals(key)){
                    reader.beginArray();
                    while(reader.hasNext()){
                        CountryShape c=readCountryFeature(reader);
                        if(c!=null && !c.bounds.isEmpty()){
                            c.hit=new Region();
                            c.hit.setPath(c.path,new Region(0,0,(int)MAP_W,(int)MAP_H));
                            c.color=palette((c.code.isEmpty()?c.name:c.code).hashCode());
                            countries.add(c);
                        }
                    }
                    reader.endArray();
                } else reader.skipValue();
            }
            reader.endObject();
        }catch(Exception e){
            Toast.makeText(getContext(),"بارگذاری نقشهٔ آفلاین ناموفق بود",Toast.LENGTH_LONG).show();
        }
        invalidate();
    }

    private CountryShape readCountryFeature(JsonReader reader)throws Exception{
        CountryShape c=new CountryShape();
        c.path=new Path();
        c.path.setFillType(Path.FillType.EVEN_ODD);
        reader.beginObject();
        while(reader.hasNext()){
            String key=reader.nextName();
            if("id".equals(key)){
                c.code=reader.nextString();
            }else if("properties".equals(key)){
                reader.beginObject();
                while(reader.hasNext()){
                    String property=reader.nextName();
                    if("name".equals(property)) c.name=reader.nextString();
                    else if("isoA3".equals(property) && (c.code==null || c.code.isEmpty())) c.code=reader.nextString();
                    else reader.skipValue();
                }
                reader.endObject();
            }else if("geometry".equals(key)){
                readCountryGeometry(reader,c);
            }else reader.skipValue();
        }
        reader.endObject();
        if(c.name==null)c.name="Unknown";
        if(c.code==null)c.code="";
        return c;
    }

    private void readCountryGeometry(JsonReader reader,CountryShape c)throws Exception{
        String type="";
        reader.beginObject();
        while(reader.hasNext()){
            String key=reader.nextName();
            if("type".equals(key)) type=reader.nextString();
            else if("coordinates".equals(key)){
                if("Polygon".equals(type)) readPolygonCoordinates(reader,c);
                else if("MultiPolygon".equals(type)){
                    reader.beginArray();
                    while(reader.hasNext()) readPolygonCoordinates(reader,c);
                    reader.endArray();
                }else reader.skipValue();
            }else reader.skipValue();
        }
        reader.endObject();
    }

    private void readPolygonCoordinates(JsonReader reader,CountryShape c)throws Exception{
        reader.beginArray();
        while(reader.hasNext()){
            reader.beginArray();
            boolean first=true;
            while(reader.hasNext()){
                reader.beginArray();
                float lon=(float)reader.nextDouble();
                float lat=(float)reader.nextDouble();
                while(reader.hasNext())reader.skipValue();
                reader.endArray();
                float x=(lon+180f)/360f*MAP_W;
                double rad=Math.toRadians(Math.max(-85f,Math.min(85f,lat)));
                float y=(float)((1d-Math.log(Math.tan(Math.PI/4d+rad/2d))/Math.PI)/2d*MAP_H);
                if(first){c.path.moveTo(x,y);first=false;}else c.path.lineTo(x,y);
                c.bounds.union(x,y);
            }
            c.path.close();
            reader.endArray();
        }
        reader.endArray();
    }

    private int palette(int seed){
        int[] colors={0xFF426B68,0xFF526D83,0xFF6D765C,0xFF806C59,0xFF536F70,0xFF687B91,0xFF77705A,0xFF4E7564};
        return colors[Math.floorMod(seed,colors.length)];
    }

    private void updateBase(){
        baseScale=Math.min(getWidth()/MAP_W,getHeight()/MAP_H);
        if(baseScale<=0)baseScale=1f;
        if(zoom==1f){offsetX=(getWidth()-MAP_W*baseScale)/2f;offsetY=(getHeight()-MAP_H*baseScale)/2f;}
        clampOffsets();
    }
    private void clampOffsets(){
        float w=MAP_W*baseScale*zoom,h=MAP_H*baseScale*zoom;
        if(w<=getWidth())offsetX=(getWidth()-w)/2f;else offsetX=Math.max(getWidth()-w,Math.min(0,offsetX));
        if(h<=getHeight())offsetY=(getHeight()-h)/2f;else offsetY=Math.max(getHeight()-h,Math.min(0,offsetY));
    }
    @Override protected void onSizeChanged(int w,int h,int ow,int oh){super.onSizeChanged(w,h,ow,oh);updateBase();}

    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);
        // WARNONAMI's custom 2D atlas style: deep ocean, quiet graticule and layered land.
        p.setStyle(Paint.Style.FILL);
        p.setShader(new android.graphics.LinearGradient(0,0,getWidth(),getHeight(),
                new int[]{0xFF102C43,0xFF071827,0xFF0B2032},null,android.graphics.Shader.TileMode.CLAMP));
        canvas.drawRect(0,0,getWidth(),getHeight(),p);
        p.setShader(null);

        canvas.save();
        canvas.translate(offsetX,offsetY);
        canvas.scale(baseScale*zoom,baseScale*zoom);

        // Subtle latitude/longitude grid stays behind the land.
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(.55f);
        p.setColor(0x443F7188);
        for(int lon=-150;lon<=150;lon+=30){
            float x=(lon+180f)/360f*MAP_W;
            canvas.drawLine(x,0,x,MAP_H,p);
        }
        for(int lat=-60;lat<=60;lat+=30){
            double r=Math.toRadians(lat);
            float y=(float)((1-Math.log(Math.tan(Math.PI/4+r/2))/Math.PI)/2*MAP_H);
            canvas.drawLine(0,y,MAP_W,y,p);
        }
        p.setStrokeWidth(1.05f);
        p.setColor(0x665A91A4);
        float equator=(float)(0.5d*MAP_H);
        canvas.drawLine(0,equator,MAP_W,equator,p);

        // A soft offset shadow separates continents from the ocean without 3D geometry.
        for(CountryShape c:countries){
            p.setStyle(Paint.Style.FILL);
            p.setShadowLayer(2.4f,0,1.4f,0x99020B12);
            p.setColor(0xFF020B12);
            canvas.drawPath(c.path,p);
            p.clearShadowLayer();

            p.setColor(c==selected?0xFFD8B36B:c.color);
            canvas.drawPath(c.path,p);

            // Thin warm coastline and internal political borders.
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(c==selected?1.8f:0.72f);
            p.setColor(c==selected?0xFFFFE5A6:0xFFB5C9C5);
            canvas.drawPath(c.path,p);
        }

        float labelThreshold=zoom>2.2f?950f:zoom>1.35f?2600f:9000f;
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(8.5f/Math.max(.7f,baseScale*zoom));
        p.setColor(0xFFF0F4EF);
        for(CountryShape c:countries){
            float area=c.bounds.width()*c.bounds.height();
            if(area>=labelThreshold && c.bounds.width()>25 && c.bounds.height()>8){
                float x=c.bounds.centerX(),y=c.bounds.centerY();
                p.setShadowLayer(2.2f,0,1.1f,0xFF06131D);
                canvas.drawText(c.name,x,y,p);
                p.clearShadowLayer();
            }
        }
        if(selected!=null){
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(2.7f);
            p.setColor(0xFFFFD98A);
            canvas.drawPath(selected.path,p);
        }
        canvas.restore();

        // Quiet frame accent and a useful localized empty state.
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1f);
        p.setColor(0x665B8C9B);
        canvas.drawRect(0.5f,0.5f,getWidth()-0.5f,getHeight()-0.5f,p);
        if(countries.isEmpty()){
            p.setStyle(Paint.Style.FILL);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTextSize(14);
            p.setColor(0xFFEAF1F4);
            canvas.drawText("داده‌های نقشه در دسترس نیست",getWidth()/2f,getHeight()/2f,p);
        }
    }

    @Override public boolean onTouchEvent(MotionEvent e){
        scaleDetector.onTouchEvent(e);
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:downX=lastX=e.getX();downY=lastY=e.getY();dragged=false;return true;
            case MotionEvent.ACTION_POINTER_DOWN:dragged=true;return true;
            case MotionEvent.ACTION_MOVE:
                if(e.getPointerCount()==1&&!scaleDetector.isInProgress()){
                    float dx=e.getX()-lastX,dy=e.getY()-lastY;
                    if(Math.abs(e.getX()-downX)+Math.abs(e.getY()-downY)>10)dragged=true;
                    if(dragged){offsetX+=dx;offsetY+=dy;clampOffsets();invalidate();}
                    lastX=e.getX();lastY=e.getY();
                }return true;
            case MotionEvent.ACTION_UP:if(!dragged&&!scaleDetector.isInProgress())selectAt(e.getX(),e.getY());performClick();return true;
            case MotionEvent.ACTION_CANCEL:return true;
        }return true;
    }
    private void selectAt(float x,float y){
        float mx=(x-offsetX)/(baseScale*zoom),my=(y-offsetY)/(baseScale*zoom);
        for(int i=countries.size()-1;i>=0;i--){CountryShape c=countries.get(i);if(c.hit.contains((int)mx,(int)my)){selected=c;invalidate();if(listener!=null)listener.onCountryTap(c.name,c.code);return;}}
        selected=null;invalidate();
    }
    @Override public boolean performClick(){super.performClick();return true;}
}