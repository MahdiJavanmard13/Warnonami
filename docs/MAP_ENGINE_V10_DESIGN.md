# WARNONAMI V10 — Map Engine Redesign

## Decision

Redesign the map subsystem without rewriting the game. Keep this work on
`feature/v10-global-map-foundation`. Do not modify flag assets, flag data, or
flag validation. Do not merge to `main` or publish a release as part of this
work.

## Audit findings (25 Dec 2026)

The current Android build now succeeds (Actions run 97), but that proves
compilation only; it does not prove map rendering performance or correct
runtime behavior.

The current implementation has these architectural limits:

1. `PoliticalWorldMapView` parses the compressed country GeoJSON inside its
   constructor, on the UI thread.
2. It creates and retains a full `Path` and a `Region` for every country.
   The 1:10m country dataset expands to about 21.6 MB before Java/Android
   object overhead.
3. Every frame iterates and draws every country. There is no viewport culling,
   level-of-detail selection, or spatial index.
4. The view forces software rendering with `setLayerType(SOFTWARE, null)`.
5. Geometry parsing assumes the GeoJSON geometry `type` appears before
   `coordinates`; JSON object member order should not be relied upon.
6. The 1:10m Admin-1 dataset is about 51.95 MB uncompressed (17.88 MB gzip).
   Loading all provinces into paths and hit regions at once is not an
   acceptable mobile strategy.
7. `CountrySelectionActivity` currently uses a text list and does not
   instantiate `PoliticalWorldMapView`. The new map renderer is therefore
   not yet connected to the normal country-selection flow.

## Target architecture

Separate the map into small components with explicit responsibilities:

- **Map screen / host:** owns the Android view lifecycle and sends selected
  country IDs to the existing game flow. Keep search/list selection available
  as a fallback and accessibility path.
- **MapCamera:** owns projection scale, zoom, pan, focal-point zoom, and
  viewport bounds. It contains no Android drawing code.
- **MapDataRepository:** opens compressed offline assets, parses on a
  background executor, reports loading/error states, and exposes immutable
  feature data. It must not block the UI thread.
- **MapGeometry / MapFeature:** stores stable IDs, names, country IDs,
  geometry bounds, and geometry parts independently from rendering.
- **MapRenderer:** draws ocean/background, graticule, country fills/borders,
  province borders, labels, and selection as separate layers.
- **MapHitTester:** uses a coarse spatial index and candidate geometry tests;
  do not create a heavyweight Android `Region` for every feature.
- **LayerController:** selects which detail level and administrative layers
  are active for the current zoom and selected country.

## Data strategy

Keep Natural Earth 5.1.1 source data and the existing normalized assets as the
authoritative offline source. Prepare display-oriented data separately:

1. Country boundaries: low, medium, and high detail (1:110m, 1:50m, 1:10m).
   Switch levels by zoom; preserve the full-resolution source.
2. Admin-1: split into per-country compressed chunks with a small index
   containing country ID, feature count, bounds, and asset path.
3. Load province chunks only when the user zooms into or selects a country.
   Keep a bounded in-memory cache and release distant chunks.
4. Generate simplified display geometry during data preparation, never by
   destructively replacing the authoritative geometry.
5. Keep all layers in the same WGS84-to-map projection pipeline. Preserve
   holes, islands, and multipart features.

Do not attempt to load the full 51.95 MB expanded Admin-1 collection into
memory on the Android UI thread.

## Rendering and interaction rules

- Keep rendering on Android Canvas initially; a new graphics API is not a
  prerequisite for the redesign.
- Remove the forced software layer after rendering correctness is verified.
- Draw only features intersecting the current viewport.
- Use zoom-dependent LOD and labels to avoid excessive detail at world scale.
- Separate visual geometry from hit testing; index feature bounds by spatial
  cells or an R-tree-like structure.
- Preserve pinch zoom, pan, country selection, and stable selected-country IDs.
- Render province boundaries only at appropriate zoom levels.
- Keep historical ownership/scenario overlays separate from geographic
  boundaries.

## Implementation sequence

### MAP-ENG-01 — Safe engine foundation
- Add independent camera, feature, repository, renderer, and hit-test
  interfaces/classes.
- Move all parsing off the UI thread.
- Make GeoJSON parsing independent of object-property order.
- Add a dedicated map preview/host so the engine can be tested independently
  from scenario flags and the existing list workflow.
- Compile and validate this stage before replacing the current selection UI.

### MAP-ENG-02 — Efficient country layer
- Add country LOD assets.
- Add viewport culling and spatial hit testing.
- Verify world fit, antimeridian geometry, islands, holes, and selection.

### MAP-ENG-03 — Province layer
- Generate per-country Admin-1 chunks and index.
- Add lazy loading, bounded cache, and zoom-dependent province rendering.
- Test small countries, large countries, and archipelagos.

### MAP-ENG-04 — Country-selection integration
- Connect the stable map host to country selection.
- Preserve text search/list fallback and existing era/country intent fields.
- Keep gameplay and scenario logic unchanged.

## Acceptance gates

A stage is not complete merely because it compiles. Require:

- Android build success.
- No synchronous asset parsing on the UI thread.
- No full Admin-1 dataset loaded into memory at once.
- Correct geometry for representative mainland, island, archipelago,
  multipolygon, and hole-containing countries.
- Stable pan/zoom and hit testing.
- No regressions in the existing list-based country selection.
- A manual on-device performance check on a modest Android device before
  declaring the map ready.

## Explicit non-goals

- No flag asset or flag validation work.
- No changes to historical scenario ownership.
- No rewrite of the entire game.
- No merge to `main`, release, or APK publication outside the test artifact.
