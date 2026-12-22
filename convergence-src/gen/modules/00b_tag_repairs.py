"""Repairs for other mods' broken tag files. One missing (required) entry makes Minecraft drop the WHOLE tag for every
mod, so a single bad file can break recipes pack-wide.
- Kaleidoscope Nether's c:foods/meat names two tags nobody defines (#c:foods/meat/raw, /cooked): define them.
- Its c:cooked_meats names kaleidoscope_cookery:cooked_donkey_meat, which does not exist: ship the tag with replace and
  every other mod's entries, each optional."""
import json, os, re, zipfile
REQUIRES = ["kaleidoscope_nether"]
BAD = {"kaleidoscope_cookery:cooked_donkey_meat"}


def build(g):
    g.tag("item", "c:foods/meat/raw", ["#c:foods/raw_meat"])
    g.tag("item", "c:foods/meat/cooked", ["#c:foods/cooked_meat"])
    vals = []
    for f in sorted(os.listdir(g.mods_dir)):
        if not f.endswith(".jar") or f.startswith("convergence"):
            continue
        try:
            z = zipfile.ZipFile(os.path.join(g.mods_dir, f))
            d = json.loads(z.read("data/c/tags/item/cooked_meats.json"))
        except (KeyError, ValueError, zipfile.BadZipFile):
            continue
        for v in d.get("values", []):
            vid = v["id"] if isinstance(v, dict) else v
            if vid not in BAD and vid not in vals:
                vals.append(vid)
    g.file("data/c/tags/item/cooked_meats.json", {"replace": True, "values": [{"id": v, "required": False} for v in vals]})
