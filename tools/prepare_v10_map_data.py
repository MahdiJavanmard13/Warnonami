#!/usr/bin/env python3
"""Download, normalize, validate and gzip Natural Earth 5.1.1 map data.

The workflow rebases generated assets onto the latest branch before pushing.
"""
import gzip, hashlib, io, json, os, pathlib, urllib.request, zipfile
import shapefile

ROOT = pathlib.Path("app/src/main/assets/map")
VERSION = "5.1.1"
SOURCES = {
    "countries": "https://naturalearth.s3.amazonaws.com/10m_cultural/ne_10m_admin_0_countries.zip",
    "admin1": "https://naturalearth.s3.amazonaws.com/10m_cultural/ne_10m_admin_1_states_provinces.zip",
}

def download(url):
    req = urllib.request.Request(url, headers={"User-Agent": "WARNONAMI-V10-map-data/1.0"})
    with urllib.request.urlopen(req, timeout=120) as response:
        data = response.read()
    return data, hashlib.sha256(data).hexdigest()

def extract_shapefile(archive_bytes):
    zf = zipfile.ZipFile(io.BytesIO(archive_bytes))
    shp_name = next(n for n in zf.namelist() if n.lower().endswith(".shp"))
    folder = pathlib.Path("/tmp/ne_map")
    folder.mkdir(parents=True, exist_ok=True)
    for name in zf.namelist():
        if pathlib.PurePosixPath(name).suffix.lower() in (".shp", ".shx", ".dbf", ".prj", ".cpg"):
            (folder / pathlib.PurePosixPath(name).name).write_bytes(zf.read(name))
    return shapefile.Reader(str(folder / pathlib.PurePosixPath(shp_name).name), encoding="utf-8")

def prop(record, key):
    """Read DBF attributes without depending on field-name capitalization."""
    try:
        values = record.as_dict()
    except AttributeError:
        values = dict(zip(record.__class__.__mro__[0].__dict__.get("_fields", []), record))
    wanted = key.casefold()
    actual_key = next((name for name in values if str(name).casefold() == wanted), None)
    if actual_key is None:
        return ""
    value = values[actual_key]
    return str(value).strip() if value is not None else ""
def feature_geometry(shape):
    geom = shape.__geo_interface__
    if geom.get("type") not in ("Polygon", "MultiPolygon"):
        raise ValueError("Unsupported geometry type: " + str(geom.get("type")))
    points = []
    def walk(value):
        if isinstance(value, (list, tuple)):
            if len(value) >= 2 and isinstance(value[0], (int, float)) and isinstance(value[1], (int, float)):
                points.append((float(value[0]), float(value[1])))
            else:
                for child in value: walk(child)
    walk(geom.get("coordinates", []))
    if not points:
        raise ValueError("Empty geometry")
    for lon, lat in points:
        if not (-180.0001 <= lon <= 180.0001 and -90.0001 <= lat <= 90.0001):
            raise ValueError("Coordinate out of WGS84 range")
    return geom

def write_gzip(path, obj):
    raw = json.dumps(obj, ensure_ascii=False, separators=(",", ":")).encode("utf-8")
    with open(path, "wb") as f:
        with gzip.GzipFile(fileobj=f, mode="wb", mtime=0) as gz:
            gz.write(raw)
    return hashlib.sha256(pathlib.Path(path).read_bytes()).hexdigest(), len(raw), pathlib.Path(path).stat().st_size

def main():
    ROOT.mkdir(parents=True, exist_ok=True)
    archives, source_hashes = {}, {}
    for key, url in SOURCES.items():
        archives[key], source_hashes[key] = download(url)

    countries_reader = extract_shapefile(archives["countries"])
    countries, code_to_id = [], {}
    for record, shape in zip(countries_reader.records(), countries_reader.shapes()):
        name = prop(record, "ADMIN") or prop(record, "NAME")
        iso_a3 = prop(record, "ISO_A3")
        adm0_a3 = prop(record, "ADM0_A3")
        source_id = prop(record, "NE_ID") or prop(record, "SOV_A3") or iso_a3
        key = adm0_a3 if adm0_a3 and adm0_a3 != "-99" else iso_a3
        if not key or key == "-99":
            key = "NE-" + source_id
        country_id = "country:" + key
        for code in (adm0_a3, iso_a3, prop(record, "SOV_A3")):
            if code and code != "-99":
                code_to_id[code] = country_id
        countries.append({
            "type": "Feature", "id": country_id,
            "properties": {"id": country_id, "name": name, "isoA3": iso_a3,
                           "sourceId": source_id, "sourceVersion": VERSION},
            "geometry": feature_geometry(shape)
        })

    admin_reader = extract_shapefile(archives["admin1"])
    admin1, unmatched, invalid = [], [], []
    for record, shape in zip(admin_reader.records(), admin_reader.shapes()):
        parent_code = prop(record, "ADM0_A3")
        parent_id = code_to_id.get(parent_code)
        name = prop(record, "name") or prop(record, "NAME")
        source_id = prop(record, "adm1_code") or prop(record, "ADM1_CODE") or name
        if not parent_id:
            unmatched.append({"name": name, "parentCode": parent_code, "sourceId": source_id})
            continue
        try:
            geometry = feature_geometry(shape)
        except Exception as exc:
            invalid.append({"name": name, "sourceId": source_id, "reason": str(exc)})
            continue
        admin_id = "admin1:" + (source_id or hashlib.sha1((parent_id + "|" + name).encode()).hexdigest()[:16])
        admin1.append({
            "type": "Feature", "id": admin_id,
            "properties": {"id": admin_id, "name": name,
                           "nameLocal": prop(record, "name_local"),
                           "countryId": parent_id, "adminLevel": 1,
                           "sourceId": source_id, "sourceVersion": VERSION},
            "geometry": geometry
        })

    country_ids = {f["id"] for f in countries}
    assert countries and all(f["id"] in country_ids for f in countries)
    assert all(f["properties"]["countryId"] in country_ids for f in admin1)
    if invalid:
        raise RuntimeError("Invalid Admin-1 geometries: " + str(len(invalid)))

    c_hash, c_raw, c_size = write_gzip(ROOT / "countries.geojson.gz", {"type":"FeatureCollection","features":countries})
    a_hash, a_raw, a_size = write_gzip(ROOT / "admin1.geojson.gz", {"type":"FeatureCollection","features":admin1})
    manifest = {
        "dataset": "Natural Earth Vector", "version": VERSION, "scale": "1:10m",
        "license": "Public domain; attribution requested by Natural Earth",
        "sources": SOURCES, "sourceZipSha256": source_hashes,
        "countries": {"features":len(countries), "gzipSha256":c_hash, "jsonBytes":c_raw, "gzipBytes":c_size},
        "admin1": {"sourceFeatures":len(admin_reader), "features":len(admin1), "unmatchedParentFeatures":len(unmatched),
                   "unmatchedSamples":unmatched[:30], "gzipSha256":a_hash, "jsonBytes":a_raw, "gzipBytes":a_size},
        "validation": {"invalidGeometries":len(invalid), "allIncludedAdmin1HaveCountry":True,
                       "coordinateSystem":"WGS84 longitude/latitude"},
        "note": "Admin-1 is beta and has incomplete coverage for some small countries."
    }
    (ROOT / "manifest.json").write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps({"countries":len(countries),"admin1":len(admin1),"unmatchedAdmin1":len(unmatched),
                      "countriesGzipBytes":c_size,"admin1GzipBytes":a_size}, ensure_ascii=False))

if __name__ == "__main__":
    main()
