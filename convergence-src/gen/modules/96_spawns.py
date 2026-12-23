"""More farm animals. Root cause: Naturalist adds ~40 CREATURE entries (weight ~10 each) to the same biome pool the vanilla
animals share, and its animals fill the shared creature cap, so cow/sheep/pig/chicken were ~20% of the animals that spawned
(world 'New World (3)': 74 farm animals vs ~300 Naturalist ones in 512 chunks).
This module (a) adds a second set of weighted vanilla farm-animal entries to every biome that already has them, honouring
Naturalist's deliberate removals (farm animals in savanna and swamp, pigs in forests), and (b) raises
creature_spawn_probability (default 0.1 = chance of an animal group per chunk at generation) for those biomes by shipping
a copy of the biome with only that field changed. Edit WEIGHTS / PROB below. Only NEW chunks are affected."""
import glob, io, json, os, re, zipfile
REQUIRES = []
PROB = 0.2      # farm-animal biomes: at least this (vanilla default 0.1)
BOOST = 1.65    # then every overworld biome with animals gets this x its chance of an animal group per chunk
                # (1.5 = +50% asked first; 1.65 = +10% more so modded animals rise while vanilla weights drop below)
VANILLA = 0.85  # vanilla creature and monster weights in every overworld biome (user: "decrease vanilla mob spawns slightly")
DINO = 1.5      # Archie's dinos that spawn naturally (sculkraptor, chorusoatl): weight x this. The big dinos come from
                # territories/structures and the archie from its own handler, so they have no spawn weight to change.
# entity: (weight, min, max, excluded tags)
WEIGHTS = {
    "minecraft:sheep": (20, 2, 4, ["minecraft:is_savanna", "c:is_swamp"]),
    "minecraft:cow": (14, 2, 4, ["minecraft:is_savanna", "c:is_swamp"]),
    "minecraft:chicken": (17, 2, 4, ["minecraft:is_savanna", "c:is_swamp"]),
    "minecraft:pig": (17, 1, 3, ["minecraft:is_savanna", "c:is_swamp", "minecraft:is_forest"]),
}
FARM = set(WEIGHTS)
SKIP_DIMS = ("nether", "end", "upfall")


def _jars(g):
    out = []
    base = os.environ.get("PRISM_DATA") or os.path.abspath(os.path.join(g.mods_dir, "..", "..", "..", ".."))  # <Prism>/instances/<i>/minecraft/mods -> <Prism>
    env = os.environ.get("MC_EXTRA_JAR")
    out += [env] if env else sorted(glob.glob(os.path.join(base, "libraries/net/minecraft/client/*/client-*-extra.jar")))[-1:]
    out += sorted(glob.glob(os.path.join(base, "libraries/net/neoforged/neoforge/*/neoforge-*-universal.jar")))[-1:]
    out += [os.path.join(g.mods_dir, f) for f in sorted(os.listdir(g.mods_dir)) if f.endswith(".jar") and not f.startswith("convergence")]
    if not any("extra.jar" in os.path.basename(j) for j in out if j) and not env:
        raise SystemExit("96_spawns: Minecraft's own biomes not found; set PRISM_DATA to Prism's data folder")
    return [j for j in out if j and os.path.exists(j)]


def build(g):
    biomes, tags = {}, {}
    for j in _jars(g):
        try:
            z = zipfile.ZipFile(j)
        except Exception:
            continue
        for n in z.namelist():
            m = re.match(r"data/([^/]+)/worldgen/biome/(.+)\.json$", n)
            t = re.match(r"data/([^/]+)/tags/worldgen/biome/(.+)\.json$", n)
            try:
                if m:
                    biomes[f"{m[1]}:{m[2]}"] = json.loads(z.read(n))
                elif t:
                    tags.setdefault(f"{t[1]}:{t[2]}", []).extend(v["id"] if isinstance(v, dict) else v for v in json.loads(z.read(n)).get("values", []))
            except Exception:
                pass

    def resolve(tid, seen=()):
        r = set()
        for v in tags.get(tid, []):
            if v.startswith("#"):
                if v[1:] not in seen:
                    r |= resolve(v[1:], seen + (tid,))
            else:
                r.add(v)
        return r

    homes = {b for b, d in biomes.items()
             if FARM & {e["type"] for e in d.get("spawners", {}).get("creature", [])}
             and not any(s in b for s in SKIP_DIMS)}
    # only biomes that already had farm animals; ones Naturalist cleared on purpose are excluded per animal below
    g.tag("worldgen/biome", "convergence:farm_homes", sorted(homes))
    for ent, (w, lo, hi, excl) in WEIGHTS.items():
        banned = set().union(*(resolve(t) for t in excl))
        mine = sorted(homes - banned)
        name = ent.split(":")[1]
        g.tag("worldgen/biome", f"convergence:farm_homes/{name}", mine)
        g.file(f"data/convergence/neoforge/biome_modifier/spawn_{name}.json", {
            "type": "neoforge:add_spawns", "biomes": f"#convergence:farm_homes/{name}",
            "spawners": {"type": ent, "weight": w, "minCount": lo, "maxCount": hi}})
    # higher chance of an animal group per chunk at generation: ship the biome with only the probability changed.
    # Farm-animal biomes start from at least PROB; every overworld biome with animals is then raised by BOOST.
    for b in sorted(biomes):
        d = biomes[b]
        sp = d.get("spawners", {})
        if any(s in b for s in SKIP_DIMS) or not (sp.get("creature") or sp.get("monster")):
            continue
        d = json.loads(json.dumps(d))
        changed = False
        if sp.get("creature"):
            base = d.get("creature_spawn_probability", 0.1)
            if b in homes:
                base = max(base, PROB)
            new = round(min(0.9, base * BOOST), 4)
            if new > d.get("creature_spawn_probability", 0.1):
                d["creature_spawn_probability"] = new
                changed = True
        for cat in ("creature", "monster"):
            for e in d["spawners"].get(cat, []):
                if e["type"].startswith("minecraft:") and e.get("weight", 0) > 1:
                    e["weight"] = max(1, round(e["weight"] * VANILLA))
                    changed = True
        if changed:
            ns, path = b.split(":", 1)
            g.file(f"data/{ns}/worldgen/biome/{path}.json", d)
    # Archie's dinos: ship their own biome modifiers with the weight raised
    for j in _jars(g):
        if "ec_ad" not in os.path.basename(j):
            continue
        z = zipfile.ZipFile(j)
        for n in z.namelist():
            if re.match(r"data/ec_ad/neoforge/biome_modifier/.+\.json$", n):
                d = json.loads(z.read(n))
                if "add_spawns" not in d.get("type", ""):
                    continue
                for e in d["spawners"] if isinstance(d["spawners"], list) else [d["spawners"]]:
                    e["weight"] = max(e["weight"] + 1, round(e["weight"] * DINO))
                g.file(n, d)
