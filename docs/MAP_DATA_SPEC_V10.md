# WARNONAMI V10 — Global Map Data Specification

## Scope

This specification covers MAP-01 (higher-detail country boundaries) and MAP-02
(first-order internal administrative divisions). It does not change rendering,
gameplay, scenario ownership, or historical borders.

## Data sources

- Natural Earth Vector 5.1.1, 1:10m Admin-0 Countries.
- Natural Earth Vector 5.1.1, 1:10m Admin-1 States and Provinces.

Natural Earth describes these vector datasets as free for use in any type of
project. Admin-1 is marked beta by its publisher and does not cover every tiny
country. The game must therefore treat missing subdivisions as unavailable
data, not as evidence that a country has no internal divisions.

Source pages:
- https://www.naturalearthdata.com/downloads/10m-cultural-vectors/10m-admin-0-countries/
- https://www.naturalearthdata.com/downloads/10m-cultural-vectors/10m-admin-1-states-provinces/
- https://www.naturalearthdata.com/downloads/

## Runtime format

Keep the existing offline GeoJSON approach. Store normalized data as UTF-8
GeoJSON FeatureCollections under `app/src/main/assets/map/`.

Recommended files:
- `countries.geojson` — detailed Admin-0 geometries.
- `admin1.geojson` — first-order subdivisions.
- `manifest.json` — dataset versions, provenance, counts, checksums and
  known coverage limitations.

Do not replace the existing `world_countries.geojson` until the new data has
passed validation and the map view has been updated to consume the new format.

## Normalized feature properties

Country features:
- `id`: stable internal identifier.
- `name`: display name.
- `isoA3`: ISO alpha-3 code when supplied by source.
- `sourceId`: source dataset identifier.
- `sourceVersion`: pinned source version.

Admin-1 features:
- `id`: stable internal identifier.
- `name`: subdivision display name.
- `nameLocal`: local-language name when available.
- `countryId`: parent country identifier matching the country dataset.
- `adminLevel`: integer; use 1 for first-order subdivisions.
- `sourceId`: source dataset identifier.
- `sourceVersion`: pinned source version.

Preserve source attributes needed for matching and provenance. Do not invent
missing names, codes, or parent relationships. If a parent match is ambiguous,
record it in validation output and exclude the feature from interactive
selection until resolved.

## Geometry and rendering requirements

- Accept Polygon and MultiPolygon geometries.
- Preserve holes and disconnected islands.
- Use the same coordinate reference system and projection pipeline for both
  datasets (source coordinates are longitude/latitude, WGS84).
- Do not simplify source geometry destructively. If simplified display geometry
  is introduced later, retain the authoritative source geometry separately.
- Render country boundaries at all map scales; render Admin-1 boundaries only
  above a defined zoom threshold.
- Keep hit-testing and visual paths derived from the same geometry.

## Validation gates

Before integrating either dataset:

1. Parse every feature and geometry.
2. Reject invalid or empty geometries.
3. Confirm every Admin-1 feature has a resolvable parent country.
4. Report countries with no Admin-1 coverage separately.
5. Check coordinate ranges and geometry bounds.
6. Verify feature counts and SHA-256 checksums against the pinned source
   artifacts and generated normalized files.
7. Confirm islands, holes, and multi-part geometries remain present.
8. Test representative small, large, island, and archipelagic countries.

## Licensing and attribution

Include Natural Earth attribution and the pinned dataset version in
`manifest.json` and in the in-app map credits. Keep source download URLs and
checksums in the repository so builds are reproducible.

## Explicit non-goals for MAP-01 / MAP-02

- No changes to historical political ownership or WWI/WWII borders.
- No rivers, mountains, roads, or terrain layers yet.
- No change to the country-selection flow.
- No merging into `main` or release until the map data and Android build pass.
