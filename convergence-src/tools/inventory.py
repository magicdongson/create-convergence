#!/usr/bin/env python3
"""Inventory items, recipes, tags, loot tables of every jar (incl. nested) in a mods dir."""
import io, json, os, re, sys, zipfile, collections

MODS = sys.argv[1]
OUT = sys.argv[2]
data = {"items": {}, "recipes": {}, "recipe_types": collections.Counter(), "tags": {}, "loot": [], "jar_of": {}}


def scan(z, jarname):
    names = z.namelist()
    for n in names:
        if n.endswith(".jar"):
            try:
                scan(zipfile.ZipFile(io.BytesIO(z.read(n))), jarname + "!" + n.rsplit("/", 1)[-1])
            except Exception:
                pass
            continue
        m = re.match(r"assets/([^/]+)/lang/en_us\.json$", n)
        if m:
            try:
                lang = json.loads(z.read(n).decode("utf-8-sig"))
            except Exception:
                continue
            for k, v in lang.items():
                mm = re.match(r"(item|block)\.([a-z0-9_.-]+)\.([a-z0-9_/]+)$", k)
                if mm and mm.group(2) == m.group(1):
                    data["items"][f"{mm.group(2)}:{mm.group(3)}"] = v
            data["jar_of"].setdefault(m.group(1), jarname)
            continue
        m = re.match(r"data/([^/]+)/recipes?/(.+)\.json$", n)
        if m:
            try:
                r = json.loads(z.read(n).decode("utf-8-sig"))
            except Exception:
                continue
            rid = f"{m.group(1)}:{m.group(2)}"
            t = r.get("type", "?")
            data["recipe_types"][t] += 1
            res = r.get("result") or r.get("results") or r.get("output")
            data["recipes"][rid] = {"type": t, "result": json.dumps(res)[:160]}
            continue
        m = re.match(r"data/([^/]+)/tags/(item|items|block|blocks)/(.+)\.json$", n)
        if m:
            try:
                t = json.loads(z.read(n).decode("utf-8-sig"))
            except Exception:
                continue
            key = f"{m.group(2).rstrip('s')}#{m.group(1)}:{m.group(3)}"
            data["tags"].setdefault(key, []).extend(str(v) for v in t.get("values", []))
            continue
        m = re.match(r"data/([^/]+)/loot_tables?/(entities|chests)/(.+)\.json$", n)
        if m:
            data["loot"].append(f"{m.group(1)}:{m.group(2)}/{m.group(3)}")


for f in sorted(os.listdir(MODS)):
    if f.endswith(".jar"):
        try:
            scan(zipfile.ZipFile(os.path.join(MODS, f)), f)
        except Exception as e:
            print("ERR", f, e)
data["recipe_types"] = dict(data["recipe_types"].most_common())
json.dump(data, open(OUT, "w", encoding="utf-8", newline="\n"), indent=0)
ns = collections.Counter(i.split(":")[0] for i in data["items"])
print("items per namespace:", dict(ns.most_common()))
print("recipe types:", list(data["recipe_types"].items())[:60])
print("tags:", len(data["tags"]), "loot tables:", len(data["loot"]))
