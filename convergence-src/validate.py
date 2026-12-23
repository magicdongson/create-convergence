#!/usr/bin/env python3
"""Validate every item / tag / entity id referenced by the generated data and quests."""
import glob, io, json, os, re, sys, zipfile

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from pack_paths import MODS, NEOFORGE as NEO, need_vanilla

VAN = need_vanilla()
BUILD = sys.argv[1]
QUESTS = sys.argv[2] if len(sys.argv) > 2 else None

items, entities, tags = set(), set(), set()
models = set()  # ids with an item model; a lang entry alone may be a block or fluid that has no item
UNREGISTERED = {"irons_spellbooks:arcane_salvage", "irons_spellbooks:casters_tea"}  # leftover assets, no such item


def scan(z):
    for n in z.namelist():
        if n.endswith(".jar"):
            try:
                scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
            except Exception:
                pass
            continue
        m = re.match(r"assets/([^/]+)/lang/en_us\.json$", n)
        if m:
            try:
                lang = json.loads(z.read(n).decode("utf-8-sig"))
            except Exception:
                continue
            for k in lang:
                mm = re.match(r"(item|block|entity|fluid_type)\.([a-z0-9_.-]+)\.([a-z0-9_/]+)$", k)
                if mm:
                    (entities if mm.group(1) == "entity" else items).add(f"{mm.group(2)}:{mm.group(3)}")
        m = re.match(r"assets/([^/]+)/models/item/(.+)\.json$", n)
        if m:
            items.add(f"{m.group(1)}:{m.group(2)}")
            models.add(f"{m.group(1)}:{m.group(2)}")
        m = re.match(r"data/([^/]+)/tags/(item|items)/(.+)\.json$", n)
        if m:
            tags.add(f"{m.group(1)}:{m.group(3)}")


for f in os.listdir(MODS):
    if f.endswith(".jar"):
        scan(zipfile.ZipFile(os.path.join(MODS, f)))
scan(zipfile.ZipFile(VAN))
for j in NEO:
    scan(zipfile.ZipFile(j))
for p in glob.glob(f"{BUILD}/data/*/tags/item/**/*.json", recursive=True):
    rel = os.path.relpath(p, f"{BUILD}/data").split(os.sep)
    tags.add(f"{rel[0]}:{'/'.join(rel[3:])[:-5]}")

errors = []
# registered_items.txt: every item the running game knows (see HANDOFF.md, "Server test"). A texture or a name alone does not
# make an item, so for the mods in that list this is the last word. Mods added later are not in it and only get the checks above.
REAL = set(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), "registered_items.txt"), encoding="utf-8").read().split())
REAL_NS = {i.split(":")[0] for i in REAL}


def fake(i):
    return i.split(":")[0] in REAL_NS and i not in REAL


def walk(o, where):
    if isinstance(o, dict):
        if "amount" in o and ("tag" in o or "fluid" in o or "fluids" in o):
            return  # fluid ingredient
        if "amount" in o and "id" in o and "count" not in o:
            return  # fluid result
        for k, v in o.items():
            if k == "components":
                continue
            if k in ("item", "id") and isinstance(v, str) and ":" in v and not where.endswith("results_meta"):
                if v not in items or fake(v) and k == "item":
                    errors.append(f"{where}: unknown item {v}")
            elif k == "tag" and isinstance(v, str):
                if v not in tags:
                    errors.append(f"{where}: unknown tag #{v}")
            else:
                walk(v, where)
    elif isinstance(o, list):
        for v in o:
            walk(v, where)


for p in glob.glob(f"{BUILD}/data/*/recipe/**/*.json", recursive=True):
    d = json.load(open(p, encoding="utf-8"))
    if d.get("type") == "createaddition:liquid_burning":
        continue
    walk({k: v for k, v in d.items() if k not in ("type", "category", "transitional_item_meta")},
         os.path.relpath(p, BUILD))
for p in glob.glob(f"{BUILD}/data/*/tags/item/**/*.json", recursive=True):
    for v in json.load(open(p, encoding="utf-8"))["values"]:
        if "hidden_from_recipe_viewers" in p:
            continue  # optional names of things to hide; some exist only as leftovers
        if v["id"].startswith("#"):
            if v["id"][1:] not in tags and v.get("required", True):
                errors.append(f"{os.path.relpath(p, BUILD)}: unknown tag member {v['id']}")
            continue
        if v["id"] not in items or v.get("required", True) and fake(v["id"]):
            errors.append(f"{os.path.relpath(p, BUILD)}: unknown tag member {v['id']}")

if QUESTS:
    q = json.load(open(QUESTS, encoding="utf-8"))
    for it in q["items"]:
        if it not in models or it in UNREGISTERED or fake(it):
            errors.append(f"quests: no such item {it}")
    for e in q["entities"]:
        if e not in entities:
            errors.append(f"quests: unknown entity {e}")

print("\n".join(errors) if errors else "OK: all ids resolve")
print(f"(registry: {len(items)} items, {len(entities)} entities, {len(tags)} item tags)")
sys.exit(1 if errors else 0)
