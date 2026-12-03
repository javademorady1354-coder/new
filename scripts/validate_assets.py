#!/usr/bin/env python3
from html.parser import HTMLParser
from pathlib import Path
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "app/src/main/assets"
GAMES = [
    "challenge-mind.html", "number-sequence.html", "eagle-eye.html",
    "color-recognition.html", "multi-point-tracking.html", "odd-shape.html"
]
EXTRA = ("subscription.html", "updates.html", "privacy-policy.html", "academy.html")

class AssetParser(HTMLParser):
    def __init__(self):
        super().__init__()
        self.links = []
        self.scripts = []
        self.in_script = False
        self.current_script = []
    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if tag in ("a", "script", "link") and attrs.get("href"):
            self.links.append(attrs["href"])
        if tag == "script":
            self.in_script = True
            self.current_script = []
    def handle_data(self, data):
        if self.in_script:
            self.current_script.append(data)
    def handle_endtag(self, tag):
        if tag == "script" and self.in_script:
            self.scripts.append("".join(self.current_script))
            self.in_script = False

home = ASSETS / "index.html"
assert home.is_file(), "index.html is missing"
parser = AssetParser()
parser.feed(home.read_text(encoding="utf-8"))
for page in list(GAMES) + list(EXTRA):
    assert (ASSETS / page).is_file(), f"Missing asset: {page}"
    assert page in parser.links, f"Page is not linked from home: {page}"

for html_file in sorted(ASSETS.glob("*.html")):
    page = AssetParser()
    page.feed(html_file.read_text(encoding="utf-8"))
    for link in page.links:
        if link.endswith(".html") and "://" not in link and not link.startswith("#"):
            assert (ASSETS / link).is_file(), f"Broken local link in {html_file.name}: {link}"

checked = 0
for html_file in sorted(ASSETS.glob("*.html")):
    page = AssetParser()
    page.feed(html_file.read_text(encoding="utf-8"))
    for script in page.scripts:
        if not script.strip():
            continue
        with tempfile.NamedTemporaryFile("w", suffix=".js", encoding="utf-8") as tmp:
            tmp.write(script)
            tmp.flush()
            subprocess.run(["node", "--check", tmp.name], check=True)
        checked += 1

assert (ROOT / "app/src/main/res/drawable/ic_launcher.xml").is_file(), "Launcher icon is missing"

# Quran memory module: exact 286-number mapping, source text coverage, prompts and offline JS bundle.
import json
quran_index = ASSETS / "quran-memory-index-1-286.json"
quran_bundle = ASSETS / "quran-memory-data.js"
quran_page = ASSETS / "quran-memory.html"
assert quran_index.is_file() and quran_bundle.is_file(), "Quran memory data files are missing"
quran_data = json.loads(quran_index.read_text(encoding="utf-8"))
entries = quran_data.get("entries", [])
quran_html_text = quran_page.read_text(encoding="utf-8")
home_text = home.read_text(encoding="utf-8")
bundle_text = quran_bundle.read_text(encoding="utf-8")
bundle_payload = bundle_text.split("=", 1)[1].strip().rstrip(";")
bundle_data = json.loads(bundle_payload)
assert bundle_data.get("entries") == entries, "Offline JS bundle and JSON index must contain identical entries"
assert "حافظه قرآنی اعداد ۱ تا ۲۸۶" in home_text, "Home screen must show the complete Quran memory range"
assert "e.visual_symbol" in quran_html_text, "Each Quran memory card must display its visual symbol"
assert "image_prompt" not in quran_html_text, "Separate image-description block must not be shown in Quran memory cards"
assert len(entries) == 286, f"Expected 286 Quran memory entries, got {len(entries)}"
assert [e.get("number") for e in entries] == list(range(1, 287)), "Quran memory numbers must be continuous from 1 to 286"
assert all(e.get("memory_key") and e.get("image_prompt") and e.get("visual_symbol") for e in entries), "Every Quran memory entry needs a key, visual symbol and image prompt"
assert all(entries[i-1].get("basis") == "surah_name" and entries[i-1].get("surah_number") == i for i in range(1, 115)), "Numbers 1-114 must map to surah order"
assert all(entries[i-1].get("basis") == "baqarah_ayah" and entries[i-1].get("surah_number") == 2 and entries[i-1].get("ayah_number") == i and entries[i-1].get("ayah_text_uthmani") and entries[i-1].get("meaning_fa") for i in range(115, 287)), "Numbers 115-286 must map to sourced Baqarah ayahs and translations"
assert len(quran_data.get("review_groups", [])) == 15, "Expected fifteen review groups"
assert quran_data["review_groups"][-1]["start"] == 281 and quran_data["review_groups"][-1]["end"] == 286, "Final review group must cover 281-286"
assert "quran-memory-data.js" in quran_page.read_text(encoding="utf-8"), "Quran memory page must load the offline data bundle"
with tempfile.NamedTemporaryFile("w", suffix=".js", encoding="utf-8") as tmp:
    tmp.write(quran_bundle.read_text(encoding="utf-8"))
    tmp.flush()
    subprocess.run(["node", "--check", tmp.name], check=True)

print(f"OK: {len(GAMES)} games, {len(EXTRA)} support pages, local links, launcher icon and {checked} JavaScript blocks validated.")
