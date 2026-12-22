#!/usr/bin/env python3
"""Validate every item / tag / entity id referenced by the generated data and quests."""
import glob, io, json, os, re, sys, zipfile

ROOT = "/home/mathew/.var/app/org.prismlauncher.PrismLauncher/data/PrismLauncher"
MODS = f"{ROOT}/instances/1.21.1(1)/minecraft/mods"
VAN = f"{ROOT}/libraries/com/mojang/minecraft/1.21.1/minecraft-1.21.1-client.jar"
NEO = glob.glob(f"{ROOT}/libraries/net/neoforged/neoforge/21.1.268/*universal*.jar")
BUILD = sys.argv[1]
QUESTS = sys.argv[2] if len(sys.argv) > 2 else None

items, entities, tags = set(), set(), set()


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
                mm = re.match(r"(item|block|entity)\.([a-z0-9_.-]+)\.([a-z0-9_/]+)$", k)
                if mm:
                    (entities if mm.group(1) == "entity" else items).add(f"{mm.group(2)}:{mm.group(3)}")
        m = re.match(r"assets/([^/]+)/models/item/(.+)\.json$", n)
        if m:
            items.add(f"{m.group(1)}:{m.group(2)}")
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


def walk(o, where):
    if isinstance(o, dict):
        if "amount" in o and ("tag" in o or "fluid" in o or "fluids" in o):
            return  # fluid ingredient
        for k, v in o.items():
            if k == "components":
                continue
            if k in ("item", "id") and isinstance(v, str) and ":" in v and not where.endswith("results_meta"):
                if v not in items:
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
    d = json.load(open(p))
    if d.get("type") == "createaddition:liquid_burning":
        continue
    walk({k: v for k, v in d.items() if k not in ("type", "category", "transitional_item_meta")},
         os.path.relpath(p, BUILD))
for p in glob.glob(f"{BUILD}/data/*/tags/item/**/*.json", recursive=True):
    for v in json.load(open(p))["values"]:
        if v["id"] not in items:
            errors.append(f"{os.path.relpath(p, BUILD)}: unknown tag member {v['id']}")

if QUESTS:
    q = json.load(open(QUESTS))
    for it in q["items"]:
        if it not in items:
            errors.append(f"quests: unknown item {it}")
    for e in q["entities"]:
        if e not in entities:
            errors.append(f"quests: unknown entity {e}")

print("\n".join(errors) if errors else "OK: all ids resolve")
print(f"(registry: {len(items)} items, {len(entities)} entities, {len(tags)} item tags)")
sys.exit(1 if errors else 0)
