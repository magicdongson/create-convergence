"""BetterEnd and BetterNether. Boss arenas and fossil beasts were limited to a few vanilla biomes, which these mods
make rarer, so they also generate in the matching new ones. Create crushes their ores and mixes their alloys."""
import glob, json, os, zipfile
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

    alloy("terminite_from_thallasium", "heated", "betterend:terminite_ingot", "betterend:thallasium_ingot", "#c:dusts/ender_pearl")
    alloy("aeternium", "superheated", "betterend:aeternium_ingot", "betterend:terminite_ingot", "#c:ingots/netherite")
    # the mod only grinds these by hand, on an anvil with a hammer
    for name, inp in (("ender_pearl", "minecraft:ender_pearl"), ("ender_shard", "betterend:ender_shard")):
        g.write(f"convergence:milling/{name}_dust", {"type": "create:milling", "processing_time": 150, "ingredients": [g.I(inp)],
            "results": [g.res("betterend:ender_dust")]})  # one each: Occultism grows a pearl back from one dust
    # the Farmer's Delight pots take the new fish and berries
    g.tag("item", "c:foods/safe_raw_fish", ["betterend:end_fish_raw"])
    g.tag("item", "c:foods/berry", ["betterend:blossom_berry", "betterend:shadow_berry_raw", "upfall:cloudberry", "farmers_spell:goodberry"])
    # Flaming ruby armor and tools (20 armor, knockback resistance 0.3) took one Sculk Catalyst: now a netherite ingot.
    for piece in ("helmet", "chestplate", "leggings", "boots", "sword", "axe", "pickaxe", "shovel", "hoe"):
        rid = f"betternether:flaming_ruby_{piece}"
        r = g.orig(rid)
        assert r["addition"] == {"item": "minecraft:sculk_catalyst"}, r
        r["addition"] = g.I("#c:ingots/netherite")
        g.write(rid, r)

    # The Nether City and the Ghast Hive held nothing from the rest of the pack: the lair table of 92c_legendary_gaps.py
    # (brass, tubes, steel, essences: nothing newer than Age II) joins their best chests.
    if g.has("legendary_monsters", "create", "ars_nouveau", "irons_spellbooks", "irons_artifice", "occultism", "cataclysm"):
        for t in ("city_surprise", "ghast_hive"):
            g.loot("nether_" + t, f"betternether:chests/{t}", "convergence:chests/legendary_lair")

    # The Nether City's chests could hold finished gear that costs a netherite ingot by recipe. It goes; the scrap, debris,
    # netherite block and templates beside it stay. In the tower and the library its place and chance go to what the same gear
    # is made of, all but the ingot, or to a material other Nether chests hold already.
    essence = "irons_spellbooks:cinder_essence" if g.has("irons_spellbooks") else "betternether:nether_ruby"
    FR, armor = "betternether:flaming_ruby_", ("helmet", "chestplate", "leggings", "boots")
    swaps = {"city_surprise": {FR + "chestplate": None},
             "wither_tower_bonus": {FR + "sword": (essence, 2, 4), **{FR + a: ("betternether:nether_ruby_block", 1, 1) for a in armor}},
             "library": {FR + "pickaxe": (essence, 1, 3), "minecraft:netherite_pickaxe": ("minecraft:netherite_scrap", 1, 1)}}
    with zipfile.ZipFile(glob.glob(os.path.join(g.mods_dir, "BetterNether-*.jar"))[0]) as z:
        chests = {t: json.loads(z.read(f"data/betternether/loot_table/chests/{t}.json")) for t in swaps}
    for t, swap in swaps.items():
        found = set()
        for pool in chests[t]["pools"]:
            for e in [e for e in pool["entries"] if e.get("name") in swap]:
                found.add(e["name"])
                new = swap[e["name"]]
                if new is None:
                    pool["entries"].remove(e)
                    continue
                g.need(new[0])
                e["name"] = new[0]
                e["functions"] = [{"function": "minecraft:set_count", "add": False,
                                   "count": {"type": "minecraft:uniform", "min": float(new[1]), "max": float(new[2])}}]
        assert found == set(swap), (t, set(swap) - found)
        g.file(f"data/betternether/loot_table/chests/{t}.json", chests[t])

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
