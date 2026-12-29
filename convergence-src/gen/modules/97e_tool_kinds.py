"""One kind of tool, one set of tags. Every mod has a tag of its own for "a knife" or "shears" and asks only that one, so BetterEnd's and
BetterNether's knives did not cut on Kaleidoscope's chopping board, and steel shears took no Efficiency.

Knives go into all the kitchen tags. The enchantment tags and minecraft:swords follow by themselves, they list Farmer's Delight's tag.
Left out on purpose: daggers and machetes that only fight, Immersive Engineering's hammer and BetterEnd's (one forms machines, the
other works on the anvil), and Occultism's own knife tag, which decides which animals drop ritual materials.

Straw: Farmer's Delight's knives get it from short and tall grass at 20 %. Sickles count as well now, and the grass of
Nature's Spirit and Terrain Slabs gives it too."""
REQUIRES = ["farmersdelight", "kaleidoscope_cookery"]

KNIVES = """betterend:thallasium_knife betterend:terminite_knife betterend:aeternium_knife
            betternether:cincinnasite_knife betternether:nether_ruby_knife betternether:flaming_ruby_knife
            occultism:butcher_knife occultism:iesnium_butcher_knife kaleidoscope_nether:primitive_machete""".split()
KNIFE_TAGS = ["kaleidoscope_cookery:kitchen_knife", "farmersdelight:tools/knives", "c:tools/knife"]
SHEARS = "minecraft:shears alloyed:steel_shears betternether:cincinnasite_shears".split()

GRASS = {
    "natures_spirit": "beach_grass frigid_grass melic_grass oat_grass scorched_grass sedge_grass "
                      "tall_beach_grass tall_frigid_grass tall_melic_grass tall_oat_grass tall_scorched_grass tall_sedge_grass",
    "terrain_slabs": "short_grass_on_top",
}


def build(g):
    knives = [k for k in KNIVES if g.has(k.split(":")[0])]
    g.need(*knives)
    for t in KNIFE_TAGS:
        g.tag("item", t, knives)
    g.tag("item", "c:tools/knives", ["#farmersdelight:tools/knives"])  # only a few mods fill the plural
    shears = [s for s in SHEARS if s.startswith("minecraft:") or g.has(s.split(":")[0])]
    g.need(*shears)
    for t in ("c:tools/shear", "c:tools/shears", "c:shears"):
        g.tag("item", t, shears)

    if g.has("worldrules"):
        g.tag("item", "farmersdelight:straw_harvesters", ["#worldrules:sickles"])
    blocks = [f"{ns}:{n}" for ns, names in GRASS.items() if g.has(ns) for n in names.split()]
    if not blocks:
        return
    g.file("data/convergence/loot_modifiers/straw_from_modded_grass.json", {"type": "farmersdelight:add_item", "item": "farmersdelight:straw", "conditions": [
        {"condition": "minecraft:match_tool", "predicate": {"items": "#farmersdelight:straw_harvesters"}},
        {"condition": "minecraft:random_chance", "chance": 0.2},
        {"condition": "minecraft:any_of", "terms": [{"condition": "minecraft:block_state_property", "block": b} for b in blocks]}]})
    g.modifiers = getattr(g, "modifiers", []) + ["convergence:straw_from_modded_grass"]
    g.file("data/neoforge/loot_modifiers/global_loot_modifiers.json", {"replace": False, "entries": g.modifiers})
