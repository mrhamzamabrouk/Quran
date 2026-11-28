"""Check that the bundled edition is byte-identical to quran-json 3.1.2."""
from pathlib import Path
import hashlib
import gzip
import json
import sys
from zipfile import ZipFile

asset = Path(__file__).resolve().parents[1] / "app/src/main/assets/quran.data"
if len(sys.argv) > 1:
    with ZipFile(sys.argv[1]) as apk:
        data = apk.read("assets/quran.data")
else:
    data = asset.read_bytes()
raw = gzip.decompress(data)
assert hashlib.sha256(raw).hexdigest() == "d8a8adff387f60ce3ff7dbe3238dd9b27120bfe29d8fcb07ad2e89cad37cefd4"
chapters = json.loads(raw)
assert [c["id"] for c in chapters] == list(range(1, 115))
assert sum(len(c["verses"]) for c in chapters) == 6236
for chapter in chapters:
    verses = chapter["verses"]
    assert [v["id"] for v in verses] == list(range(1, chapter["total_verses"] + 1))
    assert all(v["text"].strip() for v in verses)
print("Verified edition checksum, 114 surahs, and 6,236 numbered verses.")
