package com.warnonami.game;

import android.app.Activity;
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

/** Offline political world map built from simplified Natural Earth country boundaries. */
public class PoliticalWorldMapView extends View {
    public interface CountryTapListener { void onCountryTap(String name, String code); }

    private static final float MAP_W = 1000f, MAP_H = 500f;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<CountryShape> countries = new ArrayList<>();
    private final ScaleGestureDetector scaleDetector;
    private final CountryTapListener listener;
    private float zoom = 1f, offsetX, offsetY, downX, downY, lastX, lastY;
    private boolean dragged;
    private CountryShape selected;

    private static class CountryShape {
        String name, code;
        Path path;
        Region hit;
        int color;
    }

    public PoliticalWorldMapView(Context context, CountryTapListener listener) {
        super(context);
        this.listener = listener;
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override public boolean onScale(ScaleGestureDetector detector) {
                float old = zoom;
                zoom = Math.max(1f, Math.min(5f, zoom * detector.getScaleFactor()));
                float ratio = zoom / old;
                float focusX = detector.getFocusX(), focusY = detector.getFocusY();
                offsetX = focusX - (focusX - offsetX) * ratio;
                offsetY = focusY - (focusY - offsetY) * ratio;
                invalidate();
                return true;
            }
        });
        loadMap();
    }

    private void loadMap() {
        try {
            InputStream in = getContext().getAssets().open("world_countries.geojson");
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192]; int n;
            while ((n = in.read(buffer)) > 0) out.write(buffer, 0, n);
            in.close();
            JSONObject root = new JSONObject(new String(out.toByteArray(), StandardCharsets.UTF_8));
            JSONArray features = root.getJSONArray("features");
            for (int i = 0; i < features.length(); i++) {
                JSONObject feature = features.getJSONObject(i);
                JSONObject props = feature.optJSONObject("properties");
                JSONObject geometry = feature.optJSONObject("geometry");
                if (props == null || geometry == null) continue;
                CountryShape shape = new CountryShape();
                shape.name = props.optString("name", "Unknown");
                shape.code = feature.optString("id", "");
                shape.path = new Path();
                shape.path.setFillType(Path.FillType.EVEN_ODD);
                String type = geometry.optString("type");
                JSONArray coordinates = geometry.optJSONArray("coordinates");
                if (coordinates == null) continue;
                if ("Polygon".equals(type)) addPolygon(coordinates, shape.path);
                else if ("MultiPolygon".equals(type)) {
                    for (int p = 0; p < coordinates.length(); p++) addPolygon(coordinates.getJSONArray(p), shape.path);
                } else continue;
                RectF bounds = new RectF(0, 0, MAP_W, MAP_H);
                shape.hit = new Region(0, 0, (int) MAP_W, (int) MAP_H);
                shape.hit.setPath(shape.path, new Region((int) bounds.left, (int) bounds.top,
                        (int) bounds.right, (int) bounds.bottom));
                shape.color = palette(shape.code.isEmpty() ? shape.name.hashCode() : shape.code.hashCode());
                countries.add(shape);
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "بارگذاری نقشهٔ آفلاین ناموفق بود", Toast.LENGTH_LONG).show();
        }
    }

    private void addPolygon(JSONArray rings, Path path) throws Exception {
        for (int r = 0; r < rings.length(); r++) {
            JSONArray ring = rings.getJSONArray(r);
            if (ring.length() < 3) continue;
            for (int i = 0; i < ring.length(); i++) {
                JSONArray point = ring.getJSONArray(i);
                float lon = (float) point.getDouble(0);
                float lat = (float) point.getDouble(1);
                float x = (lon + 180f) / 360f * MAP_W;
                float safeLat = Math.max(-85f, Math.min(85f, lat));
                double rad = Math.toRadians(safeLat);
                float y = (float) ((1d - Math.log(Math.tan(Math.PI / 4d + rad / 2d)) / Math.PI) / 2d * MAP_H);
                if (i == 0) path.moveTo(x, y); else path.lineTo(x, y);
            }
            path.close();
        }
    }

    private int palette(int seed) {
        int[] colors = {0xFF426B68, 0xFF526D83, 0xFF6D765C, 0xFF806C59,
                0xFF536F70, 0xFF687B91, 0xFF77705A, 0xFF4E7564};
        return colors[Math.floorMod(seed, colors.length)];
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float sx = getWidth() / MAP_W, sy = getHeight() / MAP_H;
        canvas.drawColor(0xFF0A2034);
        canvas.save();
        canvas.translate(offsetX, offsetY);
        canvas.scale(zoom * sx, zoom * sy);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(0.7f);
        paint.setColor(0xFF25445A);
        for (int lon = -150; lon <= 150; lon += 30) {
            float x = (lon + 180f) / 360f * MAP_W;
            canvas.drawLine(x, 0, x, MAP_H, paint);
        }
        for (int lat = -60; lat <= 60; lat += 30) {
            double rad = Math.toRadians(lat);
            float y = (float) ((1d - Math.log(Math.tan(Math.PI / 4d + rad / 2d)) / Math.PI) / 2d * MAP_H);
            canvas.drawLine(0, y, MAP_W, y, paint);
        }
        for (CountryShape country : countries) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(country == selected ? 0xFFE0B66A : country.color);
            canvas.drawPath(country.path, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(country == selected ? 2.4f : 0.85f);
            paint.setColor(country == selected ? 0xFFFFE6A6 : 0xFFB8C9C1);
            canvas.drawPath(country.path, paint);
        }
        canvas.restore();
        if (countries.isEmpty()) {
            paint.setStyle(Paint.Style.FILL);
            paint.setTextSize(15);
            paint.setColor(0xFFFFFFFF);
            canvas.drawText("WORLD MAP DATA UNAVAILABLE", 18, getHeight() / 2f, paint);
        }
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        scaleDetector.onTouchEvent(event);
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = lastX = event.getX(); downY = lastY = event.getY();
                dragged = false; return true;
            case MotionEvent.ACTION_POINTER_DOWN:
                dragged = true; return true;
            case MotionEvent.ACTION_MOVE:
                if (event.getPointerCount() == 1 && !scaleDetector.isInProgress()) {
                    float dx = event.getX() - lastX, dy = event.getY() - lastY;
                    if (Math.abs(event.getX() - downX) + Math.abs(event.getY() - downY) > 10) dragged = true;
                    if (dragged) { offsetX += dx; offsetY += dy; invalidate(); }
                    lastX = event.getX(); lastY = event.getY();
                }
                return true;
            case MotionEvent.ACTION_UP:
                if (!dragged && !scaleDetector.isInProgress()) selectAt(event.getX(), event.getY());
                performClick(); return true;
            case MotionEvent.ACTION_CANCEL: return true;
        }
        return true;
    }

    private void selectAt(float x, float y) {
        float sx = zoom * getWidth() / MAP_W, sy = zoom * getHeight() / MAP_H;
        float mapX = (x - offsetX) / sx, mapY = (y - offsetY) / sy;
        for (int i = countries.size() - 1; i >= 0; i--) {
            CountryShape c = countries.get(i);
            if (c.hit.contains((int) mapX, (int) mapY)) {
                selected = c; invalidate();
                if (listener != null) listener.onCountryTap(c.name, c.code);
                return;
            }
        }
        selected = null; invalidate();
    }

    @Override public boolean performClick() { super.performClick(); return true; }
}
