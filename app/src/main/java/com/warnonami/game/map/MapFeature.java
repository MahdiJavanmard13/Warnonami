package com.warnonami.game.map;

import android.graphics.Path;
import android.graphics.RectF;

/** Immutable metadata wrapper for one geographic feature prepared for rendering. */
public final class MapFeature {
    private final String id;
    private final String name;
    private final String countryId;
    private final Path geometry;
    private final RectF bounds;

    public MapFeature(String id, String name, String countryId, Path geometry, RectF bounds) {
        this.id = id == null ? "" : id;
        this.name = name == null ? "" : name;
        this.countryId = countryId == null ? "" : countryId;
        this.geometry = geometry == null ? new Path() : new Path(geometry);
        this.bounds = bounds == null ? new RectF() : new RectF(bounds);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getCountryId() { return countryId; }

    /** Returns a defensive copy so renderers cannot mutate repository geometry. */
    public Path copyGeometry() { return new Path(geometry); }

    public RectF copyBounds() { return new RectF(bounds); }
}
