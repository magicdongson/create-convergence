#!/usr/bin/env python3
"""Writes data/settlements and the two pools of villagers that Villages Unbound asks for but nobody has. Run: python data.py (needs the mod's jar in PACK_MODS).
Only names are read from the author's jar, to check that every table, block and item below is really there and that no chest table is left out; nothing of it is copied."""
import collections, glob, gzip, io, json, os, re, shutil, struct, sys, zipfile
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, os.path.dirname(HERE))
from pack_paths import MODS
OUT = os.path.join(HERE, "res", "data")
V = "minecraft:chests/village/village_"
KINDS = {"cold_ocean": ["streets", "supports", "town_centers"], "cold_taiga": ["houses", "streets", "town_centers"], "jungle": ["houses", "streets", "town_centers"],
         "mushroom_fields": ["houses", "streets", "town_centers"], "nether": ["streets", "town_centers"]}

# A chest in a village holds what villages hold: nobody guards it, so it is no dungeon, no wreck and no fortress.
LOOT = {"stronghold_library": "cartographer", "stronghold_corridor": "toolsmith", "simple_dungeon": "toolsmith", "abandoned_mineshaft": "toolsmith", "pillager_outpost": "fletcher",
        "jungle_temple": "temple", "ruined_portal": "temple", "shipwreck_treasure": "fisher", "shipwreck_supply": "fisher", "shipwreck_map": "cartographer",
        "underwater_ruin_big": "fisher", "underwater_ruin_small": "fisher", "stone": "mason"}  # "stone" is a table that does not exist: those chests were empty
NETHER_STORE = ["simple_dungeon", "stronghold_library", "shipwreck_supply", "shipwreck_treasure", "underwater_ruin_big", "underwater_ruin_small", "bastion_other",
                "nether_fortress/fort_inside_generic", "village/village_fisher"]
BLOCKS = {"diamond_block": "warped_wart_block", "gold_block": "honeycomb_block", "raw_gold_block": "honeycomb_block", "enchanting_table": "bookshelf", "ender_chest": "barrel"}
ITEMS = {"enchanted_book": "book", "tipped_arrow": "arrow", "diamond": "amethyst_shard", "diamond_boots": "iron_boots", "golden_apple": "apple", "bow": "bow", "crossbow": "crossbow"}

SHARE = 0.3  # of the chests hold their trade's goods, the others a few household things: these villages have 70 to 130 chests, a vanilla one about ten
# Share of the places for people that are used. As built, the village on the ice had 60 people for 26 beds and the Nether village 27 for 13.
PEOPLE = {"cold_ocean": ("snowy", .45), "cold_taiga": ("taiga", .7), "nether": ("desert", .5)}
# The village on stilts needs the open sea: no rivers, and no frozen oceans, whose icebergs grow through the houses after everything is planned
LESS = {"cold_ocean": ["minecraft:frozen_river", "natures_spirit:tundra_river", "minecraft:frozen_ocean", "minecraft:deep_frozen_ocean"], "cold_taiga": ["natures_spirit:taiga_river"]}
# Nature's Spirit's forests of the same kind carry none of the tags the mod asks for
MORE = {"cold_ocean": ["minecraft:cold_ocean", "minecraft:deep_cold_ocean"], "cold_taiga": ["natures_spirit:boreal_taiga", "natures_spirit:fir_forest", "natures_spirit:redwood_forest"],
        "jungle": ["natures_spirit:tropical_woods", "natures_spirit:sparse_tropical_woods", "natures_spirit:tropical_basin"]}


def write(path, obj):
    path = os.path.join(OUT, path); os.makedirs(os.path.dirname(path), exist_ok=True)
    if isinstance(obj, bytes): open(path, "wb").write(obj)
    else: open(path, "w", encoding="utf-8", newline="\n").write(json.dumps(obj, indent=2) + "\n")


# ---- a very small NBT writer, enough for one villager ----
class Byte(int): pass
class Short(int): pass
class Double(float): pass
def tag(v): return 1 if isinstance(v, Byte) else 2 if isinstance(v, Short) else 6 if isinstance(v, Double) else 3 if isinstance(v, int) else 5 if isinstance(v, float) else 8 if isinstance(v, str) else 9 if isinstance(v, list) else 10
def name(s): b = s.encode(); return struct.pack(">H", len(b)) + b
def body(v):
    t = tag(v)
    if t in (1, 2, 3, 5, 6): return struct.pack({1: ">b", 2: ">h", 3: ">i", 5: ">f", 6: ">d"}[t], v)
    if t == 8: return name(v)
    if t == 9: return struct.pack(">bi", tag(v[0]) if v else 0, len(v)) + b"".join(map(body, v))
    return b"".join(struct.pack(">b", tag(x)) + name(k) + body(x) for k, x in v.items()) + b"\0"
def villager(kind, profession="none", age=0):
    """One villager on a joint, in the form the game's own village people have."""
    d = {"DataVersion": 3955, "size": [1, 3, 1], "palette": [{"Name": "minecraft:air"}, {"Name": "minecraft:jigsaw", "Properties": {"orientation": "down_south"}}],
         "blocks": [{"pos": [0, 1, 0], "state": 0}, {"pos": [0, 2, 0], "state": 0},
                    {"pos": [0, 0, 0], "state": 1, "nbt": {"id": "minecraft:jigsaw", "name": "minecraft:bottom", "target": "minecraft:bottom", "pool": "minecraft:empty", "joint": "rollable", "final_state": "minecraft:structure_void"}}],
         "entities": [{"blockPos": [0, 1, 0], "pos": [Double(.5), Double(1), Double(.5)],
                       "nbt": {"id": "minecraft:villager", "Age": age, "VillagerData": {"type": f"minecraft:{kind}", "profession": f"minecraft:{profession}", "level": 1}}}]}
    return gzip.compress(b"\x0a\0\0" + body(d), mtime=0)


def main():
    jar = zipfile.ZipFile(glob.glob(os.path.join(glob.escape(MODS), "villages-unbound-*.jar"))[0])
    text = collections.defaultdict(str)
    for n in jar.namelist():
        m = re.match(r"data/villages_unbound/structure/village/(\w+)/.+\.nbt$", n)
        if m: b = jar.read(n); text[m[1]] += (gzip.decompress(b) if b[:2] == b"\x1f\x8b" else b).decode("latin-1")
    everything = "".join(text.values())
    tables = {k: set(re.findall(r"minecraft:chests/([a-z_/]+)", t)) for k, t in text.items()}
    for k in KINDS:
        known = NETHER_STORE if k == "nether" else LOOT
        left = {t for t in tables[k] if not t.startswith("village/") and t not in known}
        if left: raise SystemExit(f"{k}: chest tables without a rule: {left}")
    for x in [*BLOCKS, *ITEMS]:
        if f"minecraft:{x}" not in everything: raise SystemExit(f"no longer in the mod: {x}")
    pools = {f"villages_unbound:village/{k}/{p}" for k, v in KINDS.items() for p in v}
    theirs = {"villages_unbound:" + n.split("template_pool/")[1][:-5] for n in jar.namelist() if "/template_pool/" in n and n.endswith(".json")}
    if pools != theirs: raise SystemExit(f"pools changed: {pools ^ theirs}")

    for d in ("settlements", "minecraft", "villages_unbound"): shutil.rmtree(os.path.join(OUT, d), ignore_errors=True)
    mc = lambda d: {"minecraft:" + a: "minecraft:" + b for a, b in d.items()}
    for where, loot in (("overworld", {"minecraft:chests/" + a: V + b for a, b in LOOT.items()}), ("nether", {"minecraft:chests/" + a: "settlements:chests/nether_store" for a in NETHER_STORE})):
        write(f"settlements/worldgen/processor_list/{where}.json", {"processors": [{"processor_type": "settlements:by_age", "blocks": mc(BLOCKS), "loot": loot, "items": mc(ITEMS), "share": SHARE, "rest": "settlements:chests/household"}]})
        write(f"settlements/lithostitched/worldgen_modifier/{where}_by_age.json", {"type": "lithostitched:set_pool_element_processors",
              "template_pools": sorted(p for p in pools if ("/nether/" in p) == (where == "nether")), "processor_list": f"settlements:{where}", "append": True})

    def pool(path, *people):
        write(f"minecraft/worldgen/template_pool/village/{path}.json", {"fallback": "minecraft:empty", "elements": [
            {"weight": w, "element": {"element_type": "minecraft:legacy_single_pool_element", "location": f"settlements:villagers/{n}", "processors": "minecraft:empty", "projection": "rigid"}} for n, w in people]})
    for n, d in {"jungle": villager("jungle"), "jungle_nitwit": villager("jungle", "nitwit"), "jungle_child": villager("jungle", age=-24000), "swamp_child": villager("swamp", age=-24000)}.items():
        write(f"settlements/structure/villagers/{n}.nbt", d)
    pool("jungle/villagers", ("jungle", 10), ("jungle_nitwit", 1), ("jungle_child", 1))
    pool("swamp/villager_baby", ("swamp_child", 1))

    for k, (people, share) in PEOPLE.items():
        el = lambda w, n: {"weight": w, "element": {"element_type": "minecraft:legacy_single_pool_element", "location": f"minecraft:village/{people}/villagers/{n}", "processors": "minecraft:empty", "projection": "rigid"}}
        write(f"settlements/worldgen/template_pool/people/{k}.json", {"fallback": "minecraft:empty", "elements": [el(10, "nitwit"), el(10, "baby"), el(100, "unemployed"),
              {"weight": round(120 / share - 120), "element": {"element_type": "minecraft:empty_pool_element"}}]})
        write(f"settlements/lithostitched/worldgen_modifier/{k}_people.json", {"type": "lithostitched:set_pool_aliases", "structures": f"villages_unbound:village_{k}", "append": True,
              "pool_aliases": [{"type": "minecraft:direct", "alias": f"minecraft:village/{people}/villagers", "target": f"settlements:people/{k}"}]})
    opt = lambda ids: [{"id": x, "required": False} for x in ids]
    for k, v in MORE.items(): write(f"villages_unbound/tags/worldgen/biome/village_{k}.json", {"values": opt(v), "remove": opt(LESS.get(k, []))})

    row = lambda i, w, a, b: {"type": "minecraft:item", "name": "minecraft:" + i, "weight": w, "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": a, "max": b}}]}
    write("settlements/loot_table/chests/nether_store.json", {"type": "minecraft:chest", "random_sequence": "settlements:chests/nether_store", "pools": [{"rolls": {"type": "minecraft:uniform", "min": 3, "max": 6}, "entries": [
        row("nether_brick", 10, 2, 6), row("gold_nugget", 10, 2, 8), row("cooked_porkchop", 9, 1, 3), row("quartz", 8, 1, 4), row("leather", 7, 1, 3), row("arrow", 6, 2, 8), row("bone", 5, 1, 4),
        row("glowstone_dust", 5, 1, 4), row("crimson_fungus", 4, 1, 2), row("warped_fungus", 4, 1, 2), row("magma_cream", 2, 1, 2), row("obsidian", 1, 1, 2)]}]})

    write("settlements/loot_table/chests/household.json", {"type": "minecraft:chest", "random_sequence": "settlements:chests/household", "pools": [{"rolls": {"type": "minecraft:uniform", "min": 1, "max": 3}, "entries": [
        row("stick", 10, 1, 4), row("string", 8, 1, 3), row("bread", 7, 1, 2), row("bowl", 6, 1, 2), row("coal", 6, 1, 2), row("paper", 5, 1, 3), row("leather", 4, 1, 1), row("candle", 4, 1, 2), row("glass_bottle", 4, 1, 2)]}]})

    all_ = [f"villages_unbound:village_{k}" for k in KINDS]
    tags = {"keeps_apart": all_, "needs_land": [x for x in all_ if "cold_ocean" not in x], "needs_water": ["villages_unbound:village_cold_ocean"], "under_a_roof": ["villages_unbound:village_nether"], "ignored_by_villages": IGNORED}
    for t, v in tags.items(): write(f"settlements/tags/worldgen/structure/{t}.json", {"values": [{"id": x, "required": False} for x in v]})
    print("written;", len(everything) // 1024, "KB of buildings read")


# too small or too common to give way to
IGNORED = []
if __name__ == "__main__": main()
