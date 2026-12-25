package com.warnonami.game.map;

import android.graphics.RectF;

/**
 * Camera transform for the offline world map.
 * Keeps map coordinates independent from Android View and Canvas drawing code.
 */
public final class MapCamera {
    private final float worldWidth;
    private final float worldHeight;
    private final float minZoom;
    private final float maxZoom;

    private float viewportWidth;
    private float viewportHeight;
    private float baseScale = 1f;
    private float zoom = 1f;
    private float offsetX;
    private float offsetY;

    public MapCamera(float worldWidth, float worldHeight) {
        this(worldWidth, worldHeight, 1f, 8f);
    }

    public MapCamera(float worldWidth, float worldHeight, float minZoom, float maxZoom) {
        if (worldWidth <= 0f || worldHeight <= 0f) {
            throw new IllegalArgumentException("World dimensions must be positive");
        }
        if (minZoom <= 0f || maxZoom < minZoom) {
            throw new IllegalArgumentException("Invalid zoom range");
        }
        this.worldWidth = worldWidth;
        this.worldHeight = worldHeight;
        this.minZoom = minZoom;
        this.maxZoom = maxZoom;
    }

    public void setViewport(float width, float height) {
        viewportWidth = Math.max(0f, width);
        viewportHeight = Math.max(0f, height);
        if (viewportWidth == 0f || viewportHeight == 0f) return;

        baseScale = Math.min(viewportWidth / worldWidth, viewportHeight / worldHeight);
        if (baseScale <= 0f) baseScale = 1f;
        if (zoom == minZoom) centerWorld();
        clampOffsets();
    }

    public void reset() {
        zoom = minZoom;
        centerWorld();
        clampOffsets();
    }

    public void panBy(float dx, float dy) {
        offsetX += dx;
        offsetY += dy;
        clampOffsets();
    }

    /** Zoom around a screen-space focal point, keeping the point beneath the fingers fixed. */
    public void zoomAt(float scaleFactor, float focusX, float focusY) {
        if (scaleFactor <= 0f || viewportWidth <= 0f || viewportHeight <= 0f) return;
        float oldZoom = zoom;
        zoom = Math.max(minZoom, Math.min(maxZoom, zoom * scaleFactor));
        float ratio = zoom / oldZoom;
        offsetX = focusX - (focusX - offsetX) * ratio;
        offsetY = focusY - (focusY - offsetY) * ratio;
        clampOffsets();
    }

    public float screenToWorldX(float screenX) {
        return (screenX - offsetX) / getScale();
    }

    public float screenToWorldY(float screenY) {
        return (screenY - offsetY) / getScale();
    }

    public float worldToScreenX(float worldX) {
        return offsetX + worldX * getScale();
    }

    public float worldToScreenY(float worldY) {
        return offsetY + worldY * getScale();
    }

    public float getScale() {
        return baseScale * zoom;
    }

    public float getZoom() {
        return zoom;
    }

    public void getVisibleWorldBounds(RectF outBounds) {
        if (outBounds == null) throw new IllegalArgumentException("outBounds == null");
        float scale = getScale();
        if (scale <= 0f) {
            outBounds.setEmpty();
            return;
        }
        outBounds.set(
                Math.max(0f, screenToWorldX(0f)),
                Math.max(0f, screenToWorldY(0f)),
                Math.min(worldWidth, screenToWorldX(viewportWidth)),
                Math.min(worldHeight, screenToWorldY(viewportHeight))
        );
    }

    private void centerWorld() {
        if (viewportWidth <= 0f || viewportHeight <= 0f) return;
        offsetX = (viewportWidth - worldWidth * getScale()) / 2f;
        offsetY = (viewportHeight - worldHeight * getScale()) / 2f;
    }

    private void clampOffsets() {
        if (viewportWidth <= 0f || viewportHeight <= 0f) return;
        float scaledWidth = worldWidth * getScale();
        float scaledHeight = worldHeight * getScale();

        if (scaledWidth <= viewportWidth) {
            offsetX = (viewportWidth - scaledWidth) / 2f;
        } else {
            offsetX = Math.max(viewportWidth - scaledWidth, Math.min(0f, offsetX));
        }

        if (scaledHeight <= viewportHeight) {
            offsetY = (viewportHeight - scaledHeight) / 2f;
        } else {
            offsetY = Math.max(viewportHeight - scaledHeight, Math.min(0f, offsetY));
        }
    }
}
