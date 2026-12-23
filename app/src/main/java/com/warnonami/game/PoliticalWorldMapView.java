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
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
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
        try(InputStream in=getContext().getAssets().open("world_countries.geojson");
            ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] b=new byte[8192]; int n; while((n=in.read(b))>0)out.write(b,0,n);
            JSONObject root=new JSONObject(new String(out.toByteArray(),StandardCharsets.UTF_8));
            JSONArray features=root.getJSONArray("features");
            for(int i=0;i<features.length();i++){
                JSONObject f=features.getJSONObject(i), props=f.optJSONObject("properties"), geo=f.optJSONObject("geometry");
                if(props==null||geo==null)continue;
                CountryShape c=new CountryShape(); c.name=props.optString("name","Unknown"); c.code=f.optString("id","");
                c.path=new Path(); c.path.setFillType(Path.FillType.EVEN_ODD);
                JSONArray coords=geo.optJSONArray("coordinates"); if(coords==null)continue;
                String type=geo.optString("type");
                if("Polygon".equals(type))addPolygon(coords,c);
                else if("MultiPolygon".equals(type)){for(int j=0;j<coords.length();j++)addPolygon(coords.getJSONArray(j),c);}
                else continue;
                if(c.bounds.isEmpty())continue;
                c.hit=new Region(); c.hit.setPath(c.path,new Region(0,0,(int)MAP_W,(int)MAP_H));
                c.color=palette((c.code.isEmpty()?c.name:c.code).hashCode()); countries.add(c);
            }
        }catch(Exception e){Toast.makeText(getContext(),"بارگذاری نقشهٔ آفلاین ناموفق بود",Toast.LENGTH_LONG).show();}
    }

    private void addPolygon(JSONArray rings,CountryShape c)throws Exception{
        for(int r=0;r<rings.length();r++){
            JSONArray ring=rings.getJSONArray(r); if(ring.length()<3)continue;
            for(int i=0;i<ring.length();i++){
                JSONArray pt=ring.getJSONArray(i); float lon=(float)pt.getDouble(0),lat=(float)pt.getDouble(1);
                float x=(lon+180f)/360f*MAP_W; double rad=Math.toRadians(Math.max(-85f,Math.min(85f,lat)));
                float y=(float)((1d-Math.log(Math.tan(Math.PI/4d+rad/2d))/Math.PI)/2d*MAP_H);
                if(i==0)c.path.moveTo(x,y);else c.path.lineTo(x,y);
                c.bounds.union(x,y);
            } c.path.close();
        }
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
        super.onDraw(canvas); canvas.drawColor(0xFF071A2C);
        canvas.save(); canvas.translate(offsetX,offsetY); canvas.scale(baseScale*zoom,baseScale*zoom);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.65f);p.setColor(0xFF25445A);
        for(int lon=-150;lon<=150;lon+=30){float x=(lon+180f)/360f*MAP_W;canvas.drawLine(x,0,x,MAP_H,p);}
        for(int lat=-60;lat<=60;lat+=30){double r=Math.toRadians(lat);float y=(float)((1-Math.log(Math.tan(Math.PI/4+r/2))/Math.PI)/2*MAP_H);canvas.drawLine(0,y,MAP_W,y,p);}
        for(CountryShape c:countries){
            p.setStyle(Paint.Style.FILL);p.setColor(c==selected?0xFFE0B66A:c.color);canvas.drawPath(c.path,p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(c==selected?2.2f:0.8f);p.setColor(c==selected?0xFFFFE9B5:0xFFB8C9C1);canvas.drawPath(c.path,p);
        }
        float labelThreshold=zoom>2.2f?950f:zoom>1.35f?2600f:9000f;
        p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(8.5f/Math.max(.7f,baseScale*zoom));p.setColor(0xFFEAF1F4);
        for(CountryShape c:countries){
            float area=c.bounds.width()*c.bounds.height();
            if(area>=labelThreshold && c.bounds.width()>25 && c.bounds.height()>8){
                float x=c.bounds.centerX(),y=c.bounds.centerY();
                p.setShadowLayer(2f,0,1,0xFF00101C);canvas.drawText(c.name,x,y,p);p.clearShadowLayer();
            }
        }
        if(selected!=null){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3.2f);p.setColor(0xFFFFD98A);canvas.drawPath(selected.path,p);}
        canvas.restore();
        if(countries.isEmpty()){p.setStyle(Paint.Style.FILL);p.setTextSize(15);p.setColor(0xFFFFFFFF);canvas.drawText("WORLD MAP DATA UNAVAILABLE",18,getHeight()/2f,p);}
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