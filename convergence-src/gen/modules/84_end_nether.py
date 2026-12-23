"""BetterEnd and BetterNether. Boss arenas and fossil beasts were limited to a few vanilla biomes, which these mods
make rarer, so they also generate in the matching new ones. Create crushes their ores and mixes their alloys."""
REQUIRES = ["betterend", "betternether"]

END_LAND = ["amber_land", "blossoming_spires", "chorus_forest", "crystal_mountains", "dragon_graveyards", "dry_shrubland", "dust_wastelands",
            "foggy_mushroomland", "glowing_grasslands", "lantern_woods", "megalake_grove", "neon_oasis", "painted_mountains", "shadow_forest",
            "sulphur_springs", "umbra_valley", "umbrella_jungle"]
NETHER_OPEN = ["gravel_desert", "magma_land", "nether_grasslands", "poor_nether_grasslands", "bone_reef", "soul_plain"]
NETHER_WOODS = ["crimson_glowing_woods", "crimson_pinewood", "nether_jungle", "nether_mushroom_forest", "old_warped_woods", "wart_forest"]


def build(g):
    end = ["betterend:" + b for b in END_LAND]
    open_, woods = (["betternether:" + b for b in x] for x in (NETHER_OPEN, NETHER_WOODS))
    if g.has("cataclysm"):
        g.tag("worldgen/biome", "cataclysm:has_structure/ruined_citadel_biomes", end)
        g.tag("worldgen/biome", "cataclysm:has_structure/burning_arena_biomes", open_)
        g.tag("worldgen/biome", "cataclysm:has_structure/soul_black_smith_biomes", open_ + woods)
    if g.has("ec_ad"):
        g.tag("worldgen/biome", "ec_ad:spawns_chorusoatls", end)
        g.tag("worldgen/biome", "ec_ad:spawns_obsidiceratopses", ["betternether:" + b for b in ("soul_plain", "crimson_glowing_woods", "crimson_pinewood", "bone_reef")])

    def crush(name, inp, out, count, extra, rock):
        g.need(inp, out)
        g.write(f"convergence:crushing/{name}", {"type": "create:crushing", "processing_time": 300, "ingredients": [g.I(inp)],
            "results": [g.res(out, count), g.res(out, 1, extra), g.res("create:experience_nugget", 1, 0.75), g.res(rock, 1, 0.125)]})

    crush("thallasium_ore", "betterend:thallasium_ore", "betterend:thallasium_raw", 3, 0.75, "minecraft:end_stone")
    crush("end_amber_ore", "betterend:amber_ore", "betterend:raw_amber", 3, 0.75, "minecraft:end_stone")
    crush("ender_ore", "betterend:ender_ore", "betterend:ender_shard", 3, 0.75, "minecraft:end_stone")
    crush("cincinnasite_ore", "betternether:cincinnasite_ore", "betternether:cincinnasite", 3, 0.75, "minecraft:netherrack")
    crush("nether_ruby_ore", "betternether:nether_ruby_ore", "betternether:nether_ruby", 2, 0.75, "minecraft:netherrack")

    def alloy(name, heat, out, *inp):
        g.need(out)
        g.write(f"convergence:mixing/{name}", {"type": "create:mixing", "heat_requirement": heat, "ingredients": [g.I(i) for i in inp], "results": [g.res(out)]})

    alloy("terminite_from_iron", "heated", "betterend:terminite_ingot", "#c:ingots/iron", "#c:dusts/ender_pearl")
    alloy("terminite_from_thallasium", "heated", "betterend:terminite_ingot", "betterend:thallasium_ingot", "#c:dusts/ender_pearl")
    alloy("aeternium", "superheated", "betterend:aeternium_ingot", "betterend:terminite_ingot", "#c:ingots/netherite")
    # the mod only grinds these by hand, on an anvil with a hammer
    for name, inp in (("ender_pearl", "minecraft:ender_pearl"), ("ender_shard", "betterend:ender_shard")):
        g.write(f"convergence:milling/{name}_dust", {"type": "create:milling", "processing_time": 150, "ingredients": [g.I(inp)],
            "results": [g.res("betterend:ender_dust")]})  # one each: Occultism grows a pearl back from one dust
    # the Farmer's Delight pots take the new fish and berries
    g.tag("item", "c:foods/safe_raw_fish", ["betterend:end_fish_raw"])
    g.tag("item", "c:foods/berry", ["betterend:blossom_berry", "betterend:shadow_berry_raw", "upfall:cloudberry", "farmers_spell:goodberry"])
    # Flaming ruby armor and weapons (20 armor, knockback resistance 0.3) took one Sculk Catalyst: now a netherite ingot.
    for piece in ("helmet", "chestplate", "leggings", "boots", "sword", "axe"):
        rid = f"betternether:flaming_ruby_{piece}"
        r = g.orig(rid)
        assert r["addition"] == {"item": "minecraft:sculk_catalyst"}, r
        r["addition"] = g.I("#c:ingots/netherite")
        g.write(rid, r)

    # Kaleidoscope Nether names a loot modifier type its own cookery mod no longer has, My Nether's Delight an old field
    # name: the game skips both, so their bastion chests and piglin barters gave nothing. Same tables, a type that loads.
    # (Kaleidoscope's blocks/nether_wart modifier has the same fault but its loot table is not in the jar.)
    def table(ns, name, adds, target):
        g.file(f"data/{ns}/loot_modifiers/{name}.json", {"type": "neoforge:add_table", "table": f"{ns}:{adds}",
               "conditions": [{"condition": "neoforge:loot_table_id", "loot_table_id": f"minecraft:{target}"}]})
    for t in ("chests/bastion_treasure", "chests/bastion_hoglin_stable", "gameplay/piglin_bartering"):
        if g.has("kaleidoscope_nether"):
            table("kaleidoscope_nether", t, t, t)
    for t in ("bastion_treasure", "bastion_hoglin_stable"):
        if g.has("mynethersdelight"):
            table("mynethersdelight", f"add_loot_{t}", f"chests/mnd_{t}", f"chests/{t}")
