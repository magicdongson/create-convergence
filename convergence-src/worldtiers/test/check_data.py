"""Test 2 of worldtiers: do the generated files fit the installed mods and each other? Needs no game.
usage: check_data.py <mods folder> <generator output folder>   (PRISM_DATA as for the generator)"""
import glob, importlib.util, io, json, os, re, sys, zipfile
mods, out = sys.argv[1:3]
here = os.path.dirname(os.path.abspath(__file__))
spec = importlib.util.spec_from_file_location("spawns", os.path.join(here, "../../gen/modules/96_spawns.py")); spawns = importlib.util.module_from_spec(spec); spec.loader.exec_module(spawns)
biomes, tags, added, structures, items, mobs, blocks, loot, maze, encounter = set(), {}, {}, set(), set(), set(), set(), set(), [], {}

def read(name, data):
    if m := re.match(r"data/([^/]+)/worldgen/biome/(.+)\.json$", name): biomes.add(f"{m[1]}:{m[2]}")
    elif m := re.match(r"data/([^/]+)/worldgen/structure/(.+)\.json$", name): structures.add(f"{m[1]}:{m[2]}")
    elif m := re.match(r"assets/([^/]+)/blockstates/(.+)\.json$", name): blocks.add(f"{m[1]}:{m[2]}")
    elif m := re.match(r"data/([^/]+)/loot_table/(.+)\.json$", name): loot.add(f"{m[1]}:{m[2]}")
    elif name == "data/thaumaturge/thaumaturge/labyrinth/eldritch.json": maze.extend(e["encounter"] for e in json.loads(data())["encounters"])
    elif m := re.match(r"data/([^/]+)/thaumaturge/labyrinth_encounter/(.+)\.json$", name): encounter[f"{m[1]}:{m[2]}"] = json.loads(data())
    elif m := re.match(r"assets/([^/]+)/models/item/(.+)\.json$", name): items.add(f"{m[1]}:{m[2]}")
    elif m := re.match(r"assets/([^/]+)/lang/en_us\.json$", name): mobs.update(f"{a}:{b}" for a, b in re.findall(r'"entity\.([a-z0-9_]+)\.([a-z0-9_]+)"\s*:', data().decode("utf-8", "replace")))
    elif m := re.match(r"data/([^/]+)/tags/worldgen/biome/(.+)\.json$", name): tags.setdefault(f"{m[1]}:{m[2]}", []).extend(v["id"] if isinstance(v, dict) else v for v in json.loads(data().decode("utf-8-sig"), strict=False).get("values", []))
    elif m := re.match(r"data/([^/]+)/neoforge/biome_modifier/(.+)\.json$", name):
        o = json.loads(data().decode("utf-8-sig"), strict=False)
        if o.get("type") == "neoforge:add_spawns":
            s = o["spawners"]
            for e in s if isinstance(s, list) else [s]: added.setdefault(e["type"], name)

class G: mods_dir = mods
for j in spawns._jars(G):
    with zipfile.ZipFile(j) as z:
        for n in z.namelist():
            if n.endswith(".json"): read(n, lambda: z.read(n))
for f in glob.glob(out + "/data/**/*.json", recursive=True): read(os.path.relpath(f, out).replace("\\", "/"), lambda: open(f, "rb").read())

def resolve(b, seen=()):
    if not b.startswith("#"): return {b} & biomes
    return set() if b in seen else set().union(*(resolve(v, seen + (b,)) for v in tags.get(b[1:], [])), set())

load = lambda kind: {os.path.basename(f)[:-5]: json.load(open(f, encoding="utf-8")) for f in sorted(glob.glob(f"{out}/data/worldtiers/worldtiers/{kind}/*.json"))}
tiers, gates, guests = load("tiers"), load("gates"), load("guests")
bad = []
def ok(cond, text):
    if not cond: bad.append(text)
tier_of = {}
for n, g in gates.items():
    for m in g["entities"]:
        ok(m in mobs, f"gate {n}: no mob {m}"); ok(m not in tier_of, f"{m} has two gates"); tier_of[m] = g["min_tier"]
ok(sorted(int(n) for n in tiers) == list(range(7)), "tiers are not 0 to 6")
seen = set()
for n, t in sorted(tiers.items()):
    ok(t["tier"] == int(n), f"tier {n} has another number inside"); ok(bool(t["deeds"]) == (n != "0"), f"tier {n}: deeds")
    ok(n == "0" or os.path.exists(f"{out}/data/worldtiers/advancement/tier_{n}.json"), f"tier {n}: no advancement")
    for d in t["deeds"]:
        k = d["kill"]
        ok(k in mobs, f"deed: no mob {k}"); ok(k not in seen, f"deed {k} twice"); seen.add(k)
        ok(tier_of.get(k, 0) < int(n), f"tier {n} asks for {k}, which only comes at that tier")
for n, g in guests.items():
    e = g["entity"]; found = set().union(*(resolve(b) for b in g["biomes"]))
    for b in g["biomes"]: ok(resolve(b), f"guest {n}: {b} matches no biome")
    ok(e in mobs, f"guest {n}: no mob {e}"); ok(tier_of.get(e, 0) <= g["min_tier"], f"guest {n}: {e} is still held back at tier {g['min_tier']}")
    ok("structure" not in g or g["structure"] in structures, f"guest {n}: no such structure"); ok("escort" not in g or g["escort"]["entity"] in mobs, f"guest {n}: escort")
    ok(0 < g["min"] <= g["max"] and g["weight"] > 0, f"guest {n}: numbers")
    for i in g.get("no_drops", []): ok(i in items, f"guest {n}: no item {i}")
    print(f"guest {n}: tier {g['min_tier']}, {e}, {len(found)} biomes")
# every boss that ends a maze opens tier 4, and of a swarm only the last one
thin = {d["kill"]: d.get("last", False) for d in tiers["4"]["deeds"]}
ok(maze, "no maze found")
for e in maze: ok(thin.get(encounter[e]["entity"]) == (encounter[e]["type"] == "thaumaturge:swarm"), f"tier 4: maze boss {encounter[e]['entity']} is missing, or 'last' is wrong")
elites, passive = load("elites"), {"closed_plates", "shield_line", "rod_ring", "wards", "anchors", "trade", "hunt", "beached"}
ok(elites, "no elites")
for n, e in elites.items():
    ok(e["base"] in mobs, f"elite {n}: no mob {e['base']}"); ok(tier_of.get(e["base"], 0) <= e["min_tier"], f"elite {n}: its kind is still held back"); ok(0 < e["chance"] <= 1, f"elite {n}: chance")
    for b in e["biomes"]: ok(resolve(b), f"elite {n}: {b} matches no biome")
    for i in e.get("equipment", {}).values(): ok(i in items, f"elite {n}: no item {i}")
    for i in e.get("instead_of", {}): ok(i in mobs, f"elite {n}: no mob {i}")
    for b in (e["sign"][k] for k in ("closed", "open") if "sign" in e): ok(b in blocks, f"elite {n}: no block {b}")
    ok(e.get("sign", {}).get("shine", "open") in ("open", "closed"), f"elite {n}: shine")
    ok(e["loot"] in loot, f"elite {n}: no loot table"); ok("guards" not in e or e["guards"]["entity"] in mobs, f"elite {n}: guards")
    for m in e["moves"]: ok(m["id"] in passive or m["windup"] >= 20, f"elite {n}: {m['id']} has a wind-up under one second")
    for p in json.load(open(f"{out}/data/worldtiers/loot_table/elites/{n}.json"))["pools"]:
        for x in p["entries"]: ok(x.get("name") in items or x.get("value") in loot, f"elite {n}: drop {x}")
loose = sorted(m for m in added if m.startswith("undead_revamp2:") and m not in tier_of)
ok(not loose, f"Undead Revamped mobs that spawn in the wild without the light rule: {loose}")
print(f"{len(tiers)} tiers, {len(seen)} deeds, {len(tier_of)} mobs held to a rule, {len(guests)} guests, {len(elites)} elites ({sum(e.get("trial", False) for e in elites.values())} on trial), against {len(mobs)} mob names and {len(biomes)} biomes")
print("\n".join("BAD " + b for b in bad) or "all good"); sys.exit(bool(bad))
