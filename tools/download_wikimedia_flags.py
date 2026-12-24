#!/usr/bin/env python3
"""Download only the offline flag assets used by scenario one (WWI)."""
from pathlib import Path
from urllib.parse import quote
import random
import re
import sys
import time

import cairosvg
import pycountry
import requests

OUT = Path("app/src/main/assets/flags")
OUT.mkdir(parents=True, exist_ok=True)
SESSION = requests.Session()
SESSION.headers["User-Agent"] = "WARNONAMI/10.0 (offline scenario-one flag assets)"

# Scenario one is the WWI scenario. Do not fetch assets for later scenarios
# or the full world country catalogue in this build.
SCENARIO_ONE_CODES = [
    "DE_IMPERIAL", "AH_MERCHANT", "OT", "BG", "RS", "ME_1914", "RU_IMPERIAL", "FR", "GB", "BE",
    "IT", "JP", "RO", "GR", "PT", "US", "BR", "TH", "CN", "LR",
    "AL", "NL", "LU", "ES", "SE", "NO", "DK", "CH", "IR_1914",
    "AF", "ET", "MX", "AR", "CL", "CA", "AU", "NZ", "ZA", "IN",
]

HISTORICAL = {
    "DE_IMPERIAL": ["Flag of the German Empire.svg", "Flag of German Empire.svg"],
    "AH_MERCHANT": ["Austro-Hungarian naval ensign.svg", "Flag of Austria-Hungary (1869-1918).svg"],
    "OT": ["Flag of the Ottoman Empire.svg", "Ottoman flag.svg"],
    "RS": ["Flag of Serbia (1882-1918).svg", "Flag of the Kingdom of Serbia.svg"],
    "ME_1914": ["Flag of Montenegro (1905–1918).svg", "Flag of the Kingdom of Montenegro (1905–1918).svg", "Flag of Montenegro (1905-1918).svg", "Flag of the Kingdom of Montenegro.svg"],
    "RU_IMPERIAL": ["Flag of Russia (1914-1917).svg", "Flag of the Russian Empire.svg"],
    "IR_1914": ["Flag of Iran (1907-1980).svg", "Flag of Iran (1907–1980).svg"],
}
ALIASES = {
    "TR": "Turkey", "GB": "United Kingdom", "US": "United States",
    "RU": "Russia", "CZ": "Czech Republic", "GR": "Greece",
    "KR": "South Korea", "CN": "China", "IR": "Iran",
}

def get_with_retry(url, params=None, attempts=5):
    last = None
    for attempt in range(attempts):
        try:
            response = SESSION.get(url, params=params, timeout=45, allow_redirects=True)
            if response.status_code == 429 or response.status_code >= 500:
                retry_after = response.headers.get("Retry-After")
                delay = float(retry_after) if retry_after and retry_after.isdigit() else min(8 * (attempt + 1), 40) + random.random()
                print(f"HTTP {response.status_code}; waiting {delay:.1f}s before retry")
                time.sleep(delay)
                last = requests.HTTPError(f"HTTP {response.status_code}")
                continue
            response.raise_for_status()
            return response
        except requests.HTTPError as exc:
            # A 404 is a missing title, not a transient error. Try the next candidate.
            if getattr(exc.response, "status_code", None) == 404:
                return None
            last = exc
        except requests.RequestException as exc:
            last = exc
        if attempt < attempts - 1:
            delay = min(3 * (attempt + 1), 12) + random.random()
            print(f"Request retry {attempt + 1}/{attempts}: {last}; waiting {delay:.1f}s")
            time.sleep(delay)
    print("Request failed after retries:", last)
    return None

def fetch_title(title):
    url = "https://commons.wikimedia.org/wiki/Special:FilePath/" + quote(title, safe="")
    response = get_with_retry(url)
    if response and response.status_code == 200:
        data = response.content
        if b"<svg" in data[:10000] or b"<?xml" in data[:1000]:
            return data
    return None

def search_svg(query):
    api = "https://commons.wikimedia.org/w/api.php"
    response = get_with_retry(api, {
        "action": "query", "list": "search", "srnamespace": 6,
        "srsearch": query, "srlimit": 8, "format": "json"
    })
    if not response:
        return None, None
    try:
        hits = response.json().get("query", {}).get("search", [])
    except ValueError:
        return None, None
    for hit in hits:
        title = hit.get("title", "")
        if title.lower().endswith(".svg"):
            raw = fetch_title(title)
            if raw:
                return raw, title
    return None, None

def save(code, raw, title):
    try:
        png = cairosvg.svg2png(bytestring=raw, output_width=420, output_height=280)
        (OUT / (code + ".png")).write_bytes(png)
        print(f"{code} <- {title}")
        return True
    except Exception as exc:
        print(f"Conversion failed for {code}: {exc}")
        return False

def country_title(code):
    country = pycountry.countries.get(alpha_2=code)
    name = ALIASES.get(code, country.name if country else code)
    slug = re.sub(r"[^A-Za-z0-9]+", "_", name).strip("_")
    return name, ["Flag_of_" + slug + ".svg", "Flag of " + name + ".svg"]

missing = []
for index, code in enumerate(SCENARIO_ONE_CODES):
    if code in HISTORICAL:
        candidates = HISTORICAL[code]
    else:
        _, candidates = country_title(code)
    done = False
    for title in candidates:
        raw = fetch_title(title)
        if raw and save(code, raw, title):
            done = True
            break
        time.sleep(1.2)
    if not done:
        query = candidates[0].replace(".svg", "").replace("_", " ")
        raw, title = search_svg("filetype:svg " + query)
        if raw:
            done = save(code, raw, title)
    if not done:
        missing.append(code)
    # Keep requests gentle to Wikimedia Commons.
    time.sleep(1.2)

(OUT / "SOURCES.txt").write_text(
    "WARNONAMI V10 includes only flags used by scenario one (WWI). "
    "See each Wikimedia Commons file page for author and license details.\\n",
    encoding="utf-8",
)
if missing:
    print("Missing scenario-one assets:", ", ".join(missing))
    sys.exit(2)
print("Scenario-one offline flag assets complete.")
