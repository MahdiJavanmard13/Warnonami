#!/usr/bin/env python3
"""Build compact offline Natural Earth 1:10m world and admin-1 GeoJSON assets.

Source: https://github.com/nvkelso/natural-earth-vector
Natural Earth data is public domain. The app bundles the generated files so map
rendering remains offline; downloads happen only during the Android build.
"""
import json
from pathlib import Path

import requests
from shapely.geometry import shape, mapping

BASE = "https://raw.githubusercontent.com/nvkelso/natural-earth-vector/master/geojson"
DATASETS = {
    "ne_10m_admin_0_countries.geojson": "world_countries.geojson",
    "ne_10m_admin_1_states_provinces.geojson": "world_admin1.geojson",
}
OUT = Path("app/src/main/assets/maps")
TOLERANCE_DEGREES = 0.015


def compact_feature(feature, level):
    props = feature.get("properties") or {}
    geometry_data = feature.get("geometry")
    if not geometry_data:
        return None
    geometry = shape(geometry_data)
    if geometry.is_empty:
        return None
    geometry = geometry.simplify(TOLERANCE_DEGREES, preserve_topology=True)
    if geometry.is_empty:
        return None

    if level == 0:
        code = props.get("ADM0_A3") or props.get("ISO_A3") or feature.get("id") or ""
        attributes = {
            "name": props.get("NAME") or props.get("ADMIN") or "",
            "name_fa": props.get("NAME_FA") or "",
            "code": str(code),
            "continent": props.get("CONTINENT") or "",
        }
    else:
        code = props.get("adm0_a3") or props.get("ADM0_A3") or ""
        attributes = {
            "name": props.get("name") or "",
            "name_fa": props.get("name_fa") or "",
            "country_code": str(code),
            "iso_code": props.get("iso_3166_2") or "",
            "region_type": props.get("type_en") or props.get("type") or "",
        }

    if not attributes["name"]:
        return None
    return {
        "type": "Feature",
        "id": str(feature.get("id") or (attributes.get("code") if level == 0 else attributes.get("iso_code")) or ""),
        "properties": attributes,
        "geometry": mapping(geometry),
    }


def main():
    OUT.mkdir(parents=True, exist_ok=True)
    session = requests.Session()
    session.headers.update({"User-Agent": "WARNONAMI-Map-Data-Builder/1.0"})
    for filename, output_name in DATASETS.items():
        url = f"{BASE}/{filename}"
        response = session.get(url, timeout=(30, 240))
        response.raise_for_status()
        source = response.json()
        level = 0 if "admin_0" in filename else 1
        features = []
        for feature in source.get("features", []):
            compact = compact_feature(feature, level)
            if compact is not None:
                features.append(compact)
        result = {
            "type": "FeatureCollection",
            "name": output_name,
            "source": "Natural Earth 1:10m",
            "features": features,
        }
        target = OUT / output_name
        target.write_text(
            json.dumps(result, ensure_ascii=False, separators=(",", ":")),
            encoding="utf-8",
        )
        print(f"{target}: {len(features)} features, {target.stat().st_size} bytes")


if __name__ == "__main__":
    main()
