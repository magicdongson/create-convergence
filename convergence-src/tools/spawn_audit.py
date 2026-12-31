#!/usr/bin/env python3
"""Where can each mob of the pack come from? Reads every jar and our own data; starts nothing.
usage: python3 -I tools/spawn_audit.py <mods folder> <build-data> [out.tsv]
For every mob with a spawn egg or a spawn entry: the biomes whose list holds it (biome files, then the biome modifiers of NeoForge,
tags resolved), the structures that name it, the structure files that hold it or its spawner. Lines of "TROUBLE" are entries
that name a biome, tag or mob that does not exist, or that end up with no biome at all."""
import collections, glob, gzip, io, json, os, re, sys, zipfile
sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
from pack_paths import NEOFORGE, need_vanilla

mods, build = sys.argv[1], sys.argv[2]
out = sys.argv[3] if len(sys.argv) > 3 else None
WANT = re.compile(r"data/([^/]+)/(worldgen/(?:biome|structure)|neoforge/biome_modifier|tags/worldgen/biome|tags/entity_type|structure|structures|dimension)/(.+)\.(json|nbt)$")
files, owner, lang, eggs, tags = {}, {}, {}, set(), collections.defaultdict(list)
nbt = collections.defaultdict(set)   # entity-looking string -> structure files


def take(name, data, jar):
    m = re.match(r"assets/([^/]+)/lang/en_us\.json$", name)
    if m:
        try:
            for k, v in json.loads(data.decode("utf-8-sig"), strict=False).items():
                mm = re.match(r"entity\.([a-z0-9_-]+)\.([a-z0-9_/]+)$", k)
                if mm: lang[f"{mm[1]}:{mm[2]}"] = v
                mm = re.match(r"item\.([a-z0-9_-]+)\.([a-z0-9_/]+?)_?(?:spawn_?egg)$", k)
                if mm: eggs.add(f"{mm[1]}:{mm[2]}")
        except Exception: pass
        return
    m = WANT.match(name)
    if not m: return
    kind, rid = m[2], f"{m[1]}:{m[3]}"
    if m[4] == "nbt":
        try: raw = gzip.decompress(data)
        except Exception: raw = data
        for s in set(re.findall(rb"\x00\x02id\x00.([a-z0-9_]+:[a-z0-9_/]+)", raw)): nbt[s.decode()].add(rid)
        return
    try: d = json.loads(re.sub(r"^\s*//.*$", "", data.decode("utf-8-sig"), flags=re.M), strict=False)
    except Exception as e:
        print("UNREADABLE", jar, name, e); return
    if kind.startswith("tags/"):
        if d.get("replace"): tags[kind, rid] = []
        gone = [x["id"] if isinstance(x, dict) else x for x in d.get("remove", [])]
        tags[kind, rid] = [v for v in tags[kind, rid] if v not in gone] + [x["id"] if isinstance(x, dict) else x for x in d.get("values", [])]
        for x in gone: removed[kind, rid].add(x)
    else: files[kind, rid], owner[kind, rid] = d, jar


removed = collections.defaultdict(set)


def scan(z, jar):
    for n in z.namelist():
        if n.endswith(".jar"):
            try: scan(zipfile.ZipFile(io.BytesIO(z.read(n))), jar)
            except Exception: pass
        elif n.startswith(("data/", "assets/")) and (WANT.match(n) or n.endswith("lang/en_us.json")): take(n, z.read(n), jar)


for j in [need_vanilla()] + list(NEOFORGE) + [f for f in sorted(glob.glob(os.path.join(glob.escape(mods), "*.jar"))) if not os.path.basename(f).startswith("convergence")]:
    try: scan(zipfile.ZipFile(j), os.path.basename(j))
    except zipfile.BadZipFile: pass
for root, _, fs in os.walk(os.path.join(build, "data")):
    for f in fs:
        p = os.path.join(root, f); n = os.path.relpath(p, build).replace(os.sep, "/")
        if WANT.match(n): take(n, open(p, "rb").read(), "convergence")

biomes = {r: d for (k, r), d in files.items() if k == "worldgen/biome"}


def resolve(t, kind="tags/worldgen/biome", seen=()):
    if t in seen: return set()
    r = set()
    for v in tags.get((kind, t), []):
        r |= resolve(v[1:], kind, seen + (t,)) if v.startswith("#") else {v if ":" in v else "minecraft:" + v}
    return {x for x in r if x not in removed[kind, t]}


def biomeset(v):
    if v is None: return set()
    if isinstance(v, dict):
        t = v.get("type", "")
        if t.endswith("any"): return set(biomes)
        if t.endswith("and"): 
            s = [biomeset(x) for x in v["values"]]; return set.intersection(*s) if s else set()
        if t.endswith("or"): return set().union(*[biomeset(x) for x in v["values"]])
        if t.endswith("not"): return set(biomes) - biomeset(v["value"])
        return set()
    r = set()
    for x in ([v] if isinstance(v, str) else v):
        if x.startswith("#"):
            if ("tags/worldgen/biome", x[1:]) not in tags: trouble.append(f"no biome tag {x}")
            r |= resolve(x[1:])
        else: r.add(x if ":" in x else "minecraft:" + x)
    return {x for x in r if x in biomes}


trouble, where, types = [], collections.defaultdict(lambda: collections.defaultdict(list)), collections.Counter()
full = lambda e: e if ":" in e else "minecraft:" + e
lists = {b: collections.defaultdict(list) for b in biomes}
for b, d in biomes.items():
    for cat, l in d.get("spawners", {}).items():
        for e in l: lists[b][full(e["type"])].append((cat, e.get("weight", 1), "biome file"))
mod = {r: d for (k, r), d in files.items() if k == "neoforge/biome_modifier"}
for phase in ("add", "remove"):
    for r, d in sorted(mod.items()):
        t = d.get("type", ""); 
        if phase == "add": types[t] += 1
        if phase == "add" and t.endswith("add_spawns"):
            before = len(trouble); s = biomeset(d.get("biomes"))
            sp = d.get("spawners"); sp = sp if isinstance(sp, list) else [sp]
            for i in range(before, len(trouble)): trouble[i] += f" in {r}"
            if not s: trouble.append(f"{r} ({owner['neoforge/biome_modifier', r]}) reaches no biome: {d.get('biomes')} for {[e['type'] for e in sp]}")
            for e in sp:
                for b in s: lists[b][full(e["type"])].append(("?", e.get("weight", 1), r))
        if phase == "remove" and t.endswith("remove_spawns"):
            s = biomeset(d.get("biomes")); en = d.get("entity_types"); en = en if isinstance(en, list) else [en]
            for e in en:
                for x in (resolve(e[1:], "tags/entity_type") if e.startswith("#") else {e}):
                    for b in s:
                        if lists[b].pop(x, None): where[x]["taken by"].append(r)
for b, l in lists.items():
    for e, v in l.items(): where[e]["biomes"].append(b); where[e]["weights"] += [x[1] for x in v]; where[e]["by"] += [x[2] for x in v]
for (k, r), d in files.items():
    if k == "worldgen/structure":
        for cat, o in d.get("spawn_overrides", {}).items():
            for e in o.get("spawns", []): where[full(e["type"])]["structures"].append(r)
known = set(lang) | eggs
for e in list(where):
    if e not in known and not e.startswith("minecraft:"): trouble.append(f"entry for a mob without a name: {e} {sorted(set(where[e]['by']))[:3]}")
rows = []
for e in sorted(eggs | set(where)):
    w = where[e]
    rows.append((e, lang.get(e, ""), len(set(w["biomes"])), ",".join(map(str, sorted(set(w["weights"])))), ",".join(sorted(set(w["by"])))[:200], ",".join(sorted(set(w["structures"])))[:200], ",".join(sorted(nbt.get(e, [])))[:160], ",".join(sorted(set(w["taken by"])))))
text = "mob\tname\tbiomes\tweights\tby\tstructures\tin structure files\ttaken by\n" + "\n".join("\t".join(map(str, r)) for r in rows) + "\n"
if out: open(out, "w", encoding="utf-8", newline="\n").write(text)
print("modifier types", dict(types)); print(len(rows), "mobs")
for t in sorted(set(trouble)): print("TROUBLE", t[:400])
print("NO PLACE FOUND:"); by = collections.defaultdict(list)
for r in rows:
    if not r[2] and not r[5] and not r[6]: by[r[0].split(":")[0]].append(r[0].split(":")[1] + ("(taken)" if r[7] else ""))
for k, v in by.items(): print(" ", k, " ".join(v))
