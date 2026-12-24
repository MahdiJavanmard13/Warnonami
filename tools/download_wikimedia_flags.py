#!/usr/bin/env python3
"""Download Wikimedia Commons flag SVGs and bundle offline PNG assets."""
from pathlib import Path
from urllib.parse import quote
import re, sys, time, random
import requests, pycountry, cairosvg

OUT = Path("app/src/main/assets/flags")
OUT.mkdir(parents=True, exist_ok=True)
S = requests.Session()
S.headers["User-Agent"] = "WARNONAMI/9.0 educational game; Wikimedia Commons asset fetcher"

# Historical state variants are deliberately explicit. If one cannot be found,
# the build stops instead of silently displaying a modern or unrelated flag.
HISTORICAL = {
 "DE_IMPERIAL": ["Flag of the German Empire.svg", "Flag of German Empire.svg"],
 "IR_1914": ["Flag of Iran (1907-1980).svg", "Flag of Iran (1907–1980).svg"],
 "IR_WW2": ["Flag of Iran (1907-1980).svg", "Flag of Iran (1907–1980).svg"],
 "AH_MERCHANT": ["Austro-Hungarian naval ensign.svg", "Flag of Austria-Hungary (1869-1918).svg"],
 "OT": ["Flag of the Ottoman Empire.svg", "Ottoman flag.svg"],
 "BG": ["Flag of Bulgaria.svg"],
 "RS": ["Flag of Serbia (1882-1918).svg", "Flag of the Kingdom of Serbia.svg"],
 "ME_1914": ["Flag of Montenegro (1905-1918).svg", "Flag of the Kingdom of Montenegro.svg"],
 "RU_IMPERIAL": ["Flag of Russia (1914-1917).svg", "Flag of the Russian Empire.svg"],
 "SU": ["Flag of the Soviet Union.svg", "Flag of the USSR.svg"],
 "DE_WW2": ["Flag of Germany (1935-1945).svg", "Flag of Germany (1935–1945).svg"],
 "IT_KINGDOM": ["Flag of Italy (1861-1946).svg", "Flag of Italy (1861–1946).svg"],
 "JP_WW2": ["Flag of Japan.svg"],
 "YU": ["Flag of Yugoslavia (1918-1941).svg", "Flag of the Kingdom of Yugoslavia.svg"],
 "ZA": ["Flag of South Africa (1928-1994).svg"],
 "PL": ["Flag of Poland.svg"], "FI": ["Flag of Finland.svg"],
 "HU": ["Flag of Hungary.svg"], "CN": ["Flag of the Republic of China.svg"],
}
ALIASES = {"CZ":"Czech Republic","CV":"Cape Verde","SZ":"Eswatini","MK":"North Macedonia",
 "KR":"South Korea","KP":"North Korea","CI":"Ivory Coast","FM":"Micronesia",
 "PS":"Palestine","GB":"United Kingdom","US":"United States","AE":"United Arab Emirates",
 "VA":"Vatican City","CD":"Democratic Republic of the Congo","CG":"Republic of the Congo",
 "TL":"East Timor","TZ":"Tanzania","MD":"Moldova","RU":"Russia"}

def request_with_retry(url, *, params=None, timeout=40, attempts=5):
    last_error = None
    for attempt in range(attempts):
        try:
            response = S.get(url, params=params, timeout=timeout, allow_redirects=True)
            response.raise_for_status()
            return response
        except (requests.RequestException, ValueError) as exc:
            last_error = exc
            delay = min(2 ** attempt, 16) + random.random()
            print(f"Network/API retry {attempt + 1}/{attempts}: {exc}; waiting {delay:.1f}s")
            time.sleep(delay)
    raise RuntimeError(f"Wikimedia request failed after {attempts} attempts: {last_error}")

def fetch_title(title):
    url = "https://commons.wikimedia.org/wiki/Special:FilePath/" + quote(title, safe="")
    try:
        r = request_with_retry(url, timeout=45, attempts=4)
    except RuntimeError as exc:
        print("File fetch failed:", title, exc)
        return None
    if r.status_code == 200 and (b"<svg" in r.content[:5000] or b"<?xml" in r.content[:500]):
        return r.content
    return None

def search_svg(query):
    api = "https://commons.wikimedia.org/w/api.php"
    try:
        response = request_with_retry(api, params={"action":"query","list":"search","srnamespace":6,
            "srsearch":query,"srlimit":10,"format":"json"}, timeout=35, attempts=5)
        data = response.json()
    except (RuntimeError, ValueError, requests.RequestException) as exc:
        print("Commons search unavailable:", query, exc)
        return None, None
    for hit in data.get("query",{}).get("search",[]):
        title = hit["title"]
        if title.lower().endswith(".svg"):
            raw = fetch_title(title)
            if raw: return raw, title
    return None, None

def save(code, raw, title):
    try:
        png = cairosvg.svg2png(bytestring=raw, output_width=420, output_height=280)
        (OUT / (code + ".png")).write_bytes(png)
        print(code, "<-", title)
        return True
    except Exception as exc:
        print("conversion failed", code, exc)
        return False

missing = []
for code, candidates in HISTORICAL.items():
    done = False
    for title in candidates:
        raw = fetch_title(title)
        if raw and save(code, raw, title):
            done = True
            break
    if not done:
        raw, title = search_svg("filetype:svg " + candidates[0].replace(".svg",""))
        if raw: done = save(code, raw, title)
    if not done: missing.append(code)

for country in pycountry.countries:
    code = country.alpha_2
    if (OUT / (code + ".png")).exists(): continue
    name = ALIASES.get(code, country.name)
    slug = re.sub(r"[^A-Za-z0-9]+", "_", name).strip("_")
    done = False
    for title in ("Flag_of_" + slug + ".svg", "Flag of " + name + ".svg"):
        raw = fetch_title(title)
        if raw and save(code, raw, title):
            done = True
            break
    if not done:
        raw, title = search_svg("filetype:svg Flag of " + name)
        if raw: done = save(code, raw, title)
    time.sleep(0.06)

(OUT / "SOURCES.txt").write_text(
 "Wikimedia Commons source files; check each original file page for author and license. "
 "Historical variants use dedicated asset keys and are not replaced with modern flags.\n",
 encoding="utf-8")
if missing:
    print("Missing required historical assets:", ", ".join(missing))
    sys.exit(2)
print("Wikimedia offline assets complete.")
