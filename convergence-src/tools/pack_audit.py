"""Looks for the small blemishes that make a pack feel like separate mods (after Vazkii's "How I Design Modpacks").
Usage (from convergence-src, after gen/run.py): python tools/pack_audit.py [names|clashes|loops|looks ...]
 names    different mods' items with the same name        clashes  same ingredients, different result
 loops    recipes that together make items from nothing    looks    missing names, models or textures"""
import collections, contextlib, io, itertools, json, math, os, re, sys, zipfile
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
with contextlib.redirect_stdout(io.StringIO()):
    import quest_flow as F
want = set(sys.argv[1:]) or {"names", "clashes", "loops", "looks"}
CRAFT = ("minecraft:crafting_shaped", "minecraft:crafting_shapeless")
live = {r: d for r, d in F.recs.items() if all(map(F.cond, d.get("neoforge:conditions", [])))}
lang, models, textures = {}, {}, set()


def assets(z):
    for n in z.namelist():
        try:
            if n.endswith(".jar"): assets(zipfile.ZipFile(io.BytesIO(z.read(n))))
            elif re.match(r"assets/[^/]+/lang/en_us\.json$", n): lang.update({k: v for k, v in F.load(z.read(n)).items() if isinstance(v, str)})
            elif m := re.match(r"assets/([^/]+)/models/(.+)\.json$", n): models[f"{m[1]}:{m[2]}"] = F.load(z.read(n))
            elif m := re.match(r"assets/([^/]+)/textures/(.+)\.png$", n): textures.add(f"{m[1]}:{m[2]}")
        except (ValueError, zipfile.BadZipFile): pass


assets(zipfile.ZipFile(F.need_vanilla()))
for f in sorted(F.glob.glob(F.MODS + "/*.jar")): assets(zipfile.ZipFile(f))
for f in F.glob.glob("build-data/assets/*/lang/en_us.json"): lang.update(json.load(open(f, encoding="utf-8")))  # our renames win
hidden = F.expand("c:hidden_from_recipe_viewers")


def name(i):
    a, b = i.split(":")
    return lang.get(f"item.{a}.{b.replace('/', '.')}") or lang.get(f"block.{a}.{b.replace('/', '.')}")


used = set(F.by) | F.loot | F.drops | {x for r in F.by.values() for a in r for y in a for x in y}
items = {m.replace("item/", "", 1) for m in models if ":item/" in m}
real = {i for i in items if i in used and name(i) and i not in hidden}
if "names" in want:
    same = collections.defaultdict(set)
    for i in real: same[re.sub(r"§.", "", name(i)).strip().lower()].add(i)
    tagsof = collections.defaultdict(set)
    for t in list(F.tags):
        if t.startswith("c:"):
            for i in F.expand(t): tagsof[i].add(t)
    for n, ids in sorted(same.items()):
        if len({i.split(":")[0] for i in ids}) > 1:
            shared = {t for t in set.intersection(*[tagsof[i] for i in ids]) if t.count("/")}
            print(f"  SAME NAME {n!r}: {', '.join(sorted(ids))}{'   (interchangeable: ' + min(shared) + ')' if shared else ''}")


def grid(d):
    k = {c: F.alts(v) for c, v in d["key"].items()}
    p = d["pattern"]
    return tuple(tuple(frozenset(k.get(c, ())) for c in row) for row in p)


def sig(d):
    t = d.get("type")
    if t == CRAFT[0]:
        g = grid(d); return ("shaped", len(g), len(g[0])), [c for r in g for c in r]
    if t == CRAFT[1]: return ("shapeless", len(d["ingredients"])), [frozenset(F.alts(x)) for x in d["ingredients"]]
    if t in ("minecraft:smelting", "minecraft:blasting", "create:crushing", "create:milling", "create:pressing", "create:splashing", "create:haunting", "farmersdelight:cutting"):
        i = [frozenset(F.alts(x)) for x in (d.get("ingredients") or [d["ingredient"]])]
        return (t, len(i), json.dumps(d.get("tool", 0))), i
    if t in ("create:mixing", "create:compacting"):
        fl = json.dumps(sorted(json.dumps(x, sort_keys=True) for x in d["ingredients"] if "fluid" in json.dumps(x)))
        i = [frozenset(F.alts(x)) for x in d["ingredients"] if "fluid" not in json.dumps(x)]
        return (t, len(i), fl, d.get("heat_requirement", "")), i
    return None, None


def meets(a, b, ordered):
    if ordered: return all((not x and not y) or x & y for x, y in zip(a, b))
    left = list(b)
    for x in sorted(a, key=len):
        m = next((y for y in left if x & y), None)
        if m is None: return False
        left.remove(m)
    return True


if "clashes" in want:
    kinds = collections.defaultdict(list)
    for r, d in live.items():
        try: k, s = sig(d)
        except (KeyError, IndexError, TypeError): continue
        o = F.outs(d)
        if k and o and s and all(s if k[0] != "shaped" else [any(s)]): kinds[k].append((r, s, o))
    for k, rs in sorted(kinds.items(), key=str):
        index = collections.defaultdict(set)
        for n, (r, s, o) in enumerate(rs):
            pos, first = next((p, c) for p, c in enumerate(s) if c)
            for x in (first if k[0] == "shaped" else set().union(*s)): index[pos if k[0] == "shaped" else 0, x].add(n)
        done = set()
        for ns in index.values():
            for a, b in itertools.combinations(sorted(ns), 2):
                if (a, b) in done: continue
                done.add((a, b)); (r1, s1, o1), (r2, s2, o2) = rs[a], rs[b]
                if o1 != o2 and meets(s1, s2, k[0] == "shaped") and not (r1.split(":")[0] == r2.split(":")[0] == "minecraft"):
                    print(f"  CLASH {k[0].split(':')[-1]} {r1} -> {sorted(o1)[0]}  |  {r2} -> {sorted(o2)[0]}")

if "loops" in want:  # one kind of item in, some of another out: a circle that multiplies to more than 1 is a dupe
    best = {}
    for r, d in live.items():
        t = d.get("type", "")
        if t == CRAFT[0]: cells = [F.alts(d["key"][c]) for row in d["pattern"] for c in row if c != " " and c in d["key"]]
        elif t == CRAFT[1] or t.startswith("create:") and "ingredients" in d: cells = [F.alts(x) for x in d["ingredients"]]
        elif t.startswith("minecraft:") and "ingredient" in d: cells = [F.alts(d["ingredient"])]
        else: continue
        if not cells or not all(cells) or "sequence" in d or "fluid" in json.dumps(d.get("ingredients", "")): continue
        one = set.intersection(*map(set, cells))
        res = d.get("results") or d.get("result")
        res = res if isinstance(res, list) else [res]
        got = collections.Counter()
        for x in res:
            if isinstance(x, str): got[x] += 1
            elif isinstance(x, dict) and "fluid" not in json.dumps(x):
                i = x.get("id") or x.get("item"); i = i.get("id") if isinstance(i, dict) else i
                if i: got[i] += x.get("count", x.get("item", {}).get("count", 1) if isinstance(x.get("item"), dict) else 1) * x.get("chance", 1)
        for a in one:
            for b, c in got.items():
                w = math.log(c / len(cells))
                if a != b and w > best.get((a, b), (-99,))[0]: best[a, b] = (w, r)
                if a == b and w > 1e-6: print(f"  GROWS {r}: {len(cells)} {a} -> {c:g}")
    out = collections.defaultdict(list)
    for (a, b), (w, r) in best.items(): out[a].append((b, w, r))
    seen = set()

    def walk(path, w, rs):
        for b, w2, r in out[path[-1]]:
            if b == path[0] and w + w2 > 1e-6:
                k = frozenset(rs + [r])
                if k not in seen:
                    seen.add(k); print(f"  LOOP x{math.exp(w + w2):.2f}: {' -> '.join(path + [b])}   via {', '.join(rs + [r])}")
            elif len(path) < 4 and b not in path and b > path[0]: walk(path + [b], w + w2, rs + [r])
    for a in sorted(out): walk([a], 0.0, [])

if "looks" in want:
    full = lambda x: x if ":" in x else "minecraft:" + x
    for i in sorted(x for x in items if x in used and not x.startswith("minecraft:")):
        m, tex, broken = models.get(i.replace(":", ":item/", 1)), {}, None
        for _ in range(12):
            if not isinstance(m, dict): break
            tex = {**{k: v for k, v in m.get("textures", {}).items() if isinstance(v, str)}, **tex}
            p = m.get("parent")
            if not p or m.get("loader"): break
            p = full(p)
            if p not in models:
                if not p.startswith("minecraft:builtin") and p.split(":")[0] not in ("neoforge", "forge"): broken = "no model " + p
                break
            m = models[p]
        bad = [v for v in tex.values() if not v.startswith("#") and full(v) not in textures and full(v).split(":")[0] in F.mods]
        if m and "elements" in m: broken = None  # draws itself, so an odd parent does no harm
        if broken or bad: print(f"  NO TEXTURE {i}: {broken or ', '.join(bad)}")
        if not name(i): print(f"  NO NAME {i}")
