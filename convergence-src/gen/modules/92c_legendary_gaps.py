"""Legendary Monsters, second pass (92b_boss_links.py holds the first): what still had no place in the pack.
Late gear is built in the Mechanical Crafter, enderitium is tagged and used like the other End metals, the lesser bosses
are protected from farming, two broken data files are repaired, lairs and mobs appear in the pack's own biomes, and the
armor insulates. Balance of weapon damage is in config/legendary_monsters-common.toml."""
import json, zipfile, os
REQUIRES = ["legendary_monsters", "create", "ars_nouveau", "irons_spellbooks", "irons_artifice", "occultism", "cataclysm"]
MC, LM, AN = "minecraft:", "legendary_monsters:", "ars_nouveau:"

# gear that already takes steel, electrum, levitite, blackpowder, precision parts or Obliterator loot
MACHINE = ["axe_of_lightning", "monstrous_anchor", "fiery_jaw", "sand_cannon", "chorus_cannon", "atmospheric_boots", "blastproof_helmet",
           "withered_scythe", "withered_ripcage", "atom_splitter", "the_tesseract", "buckler_of_annihilation", "ender_anchor", "annihilator_upgrade"]

# mini-bosses the mod leaves out of c:bosses: without this a Drygmy or a soul gem hands out their trophies again and again
LESSER = ["skeletosaurus", "overgrown_colossus", "warped_fungussus", "frostbitten_golem", "lava_eater", "endersent", "shulker_mimic",
          "withered_abomination", "ancient_guardian", "dune_sentinel", "beheaded_knight", "resurrected_knight", "annihilation_pursuer"]
BOSSES = ["the_obliterator", "cloud_golem", "posessed_paladin"]

FOCUS = {"ice": ["primal_ice_shard"], "fire": ["lava_eaters_skin"], "lightning": ["cloud_rod"], "ender": ["enderitium_gem", "infected_chorus_fruit"],
         "blood": ["withered_bone"], "evocation": ["dinosaur_bone"], "eldritch": ["eye_crystal"]}

TAGS = {"c:ingots": ["enderitium_ingot"], "c:ingots/enderitium": ["enderitium_ingot"], "c:gems": ["enderitium_gem"], "c:gems/enderitium": ["enderitium_gem"],
        "c:storage_blocks": ["enderitium_block"], "c:storage_blocks/enderitium": ["enderitium_block"], "c:ores": ["enderitium_ore"],
        "c:ores/enderitium": ["enderitium_ore"], "c:ores_in_ground/end_stone": ["enderitium_ore"],
        "c:tools/shield": ["dinosaur_bone_shield", "shulker_shield", "frostbitten_shield", "spiky_shield", "buckler_of_annihilation"],
        "minecraft:beacon_payment_items": ["enderitium_ingot"]}

END = ["amber_land", "blossoming_spires", "chorus_forest", "crystal_mountains", "dragon_graveyards", "dry_shrubland", "dust_wastelands",
       "foggy_mushroomland", "glowing_grasslands", "lantern_woods", "neon_oasis", "painted_mountains", "shadow_forest", "sulphur_springs",
       "umbra_valley", "umbrella_jungle"]
DUNES = ["blooming_dunes", "drylands", "lively_dunes", "scorched_dunes", "stratified_desert"]
WARPED = ["old_warped_woods"]

# (heat resistance, cold resistance), on the scale of 78_climate.py
ARMOR = {"annihilator_helmet": (.75, .75), "annihilator_chestplate": (1.5, 1.5), "annihilator_leggings": (1.2, 1.2), "annihilator_boots": (.5, .5),
         "fiery_boots": (1.0, .35), "atmospheric_boots": (.5, .5), "mossy_chestplate": (1.0, .5), "withered_ribcage": (1.0, 0.0),
         "blastproof_helmet": (1.0, 0.0), "shulker_helmet": (.25, .75), "chorus_mask": (.25, .5)}


def build(g):
    def take(rid):
        return g.written.pop(rid, None) or g.orig(rid)

    def one(rid, field, old, new):
        """One of the listed ingredient becomes the new one."""
        r = take(rid)
        g.need(new)
        i = next((i for i, x in enumerate(r[field]) if old in (x.get("item"), "#" + str(x.get("tag")))), None)
        assert i is not None, (rid, old)
        r[field][i] = g.I(new)
        g.write(rid, r)

    for name in MACHINE:
        g.write(LM + name, g.mechify(take(LM + name)))

    # ---- drops that led nowhere
    one(AN + "jump_ring", "pedestalItems", AN + "wilden_wing", LM + "cloud_rod")
    one(AN + "void_jar", "pedestalItems", "#c:ender_pearls", LM + "bottle_of_annihilation")
    one("occultism:ritual/craft_true_sight_staff", "ingredients", "#c:ingots/netherite", LM + "eye_crystal")
    if g.has("create_thaumaturgy", "thaumaturge"):
        one("create_thaumaturgy:infusion/mirror_gate", "components", "#c:ender_pearls", LM + "enderitium_ingot")
    rid = "irons_artifice:singularity_charge_modifier"
    r = take(rid)
    assert r["key"]["*"] == {"item": MC + "ender_eye"}, r
    r["key"]["*"] = g.I(LM + "bottle_of_annihilation")
    g.write(rid, r)
    for school, items in FOCUS.items():
        g.need(*[LM + i for i in items])
        g.tag("item", f"irons_spellbooks:{school}_focus", [LM + i for i in items])

    # the Void Greatsword's gem had no source: the Enchanting Apparatus makes one from enderitium
    g.need(LM + "void_gem", "cataclysm:void_jaw", AN + "manipulation_essence")
    g.write("convergence:apparatus/void_gem", {"type": AN + "enchanting_apparatus", "keepNbtOfReagent": False, "sourceCost": 2000,
        "reagent": g.I(LM + "enderitium_gem"), "result": {"count": 1, "id": LM + "void_gem"},
        "pedestalItems": [g.I(x) for x in ("cataclysm:void_jaw", "cataclysm:void_jaw", AN + "manipulation_essence", LM + "infected_chorus_fruit")]})

    # ---- building blocks
    g.need(*[LM + b for b in ("cloud_block", "cloud_bricks", "ancient_dripstone_brick_pillar", "enderstone", "cobbled_enderstone")])
    r = take(LM + "cobbled_enderstone")  # it smelted into itself
    assert r["result"]["id"] == LM + "cobbled_enderstone", r
    r["result"]["id"], r["experience"] = LM + "enderstone", 0.1
    g.write(LM + "cobbled_enderstone", r)
    g.write("convergence:crafting/cloud_block", g.shaped(["WWW", "WRW", "WWW"], {"W": MC + "white_wool", "R": LM + "cloud_rod"}, LM + "cloud_block", 8))
    g.write("convergence:crafting/cloud_bricks", g.shaped(["CC", "CC"], {"C": LM + "cloud_block"}, LM + "cloud_bricks", 4))
    g.write("convergence:crafting/ancient_dripstone_brick_pillar", g.shaped(["B", "B"], {"B": LM + "ancient_dripstone_bricks"}, LM + "ancient_dripstone_brick_pillar", 2))
    for b, src in (("cloud_bricks", "cloud_block"), ("ancient_dripstone_brick_pillar", "ancient_dripstone_bricks")):
        g.write(f"convergence:stonecutting/{b}", {"type": MC + "stonecutting", "ingredient": g.I(LM + src), "result": {"count": 1, "id": LM + b}})
    for b in ("cloud_block", "cloud_bricks", "ancient_dripstone_brick_pillar"):  # they dropped nothing when broken
        g.file(f"data/legendary_monsters/loot_table/blocks/{b}.json", {"type": MC + "block", "pools": [{"rolls": 1, "bonus_rolls": 0,
            "conditions": [{"condition": MC + "survives_explosion"}], "entries": [{"type": MC + "item", "name": LM + b}]}]})
    if g.has("aeronautics"):
        g.need("aeronautics:end_stone_powder")
        g.write("convergence:crushing/enderstone", {"type": "create:crushing", "processing_time": 250, "ingredients": [g.I(LM + "enderstone")],
                                                    "results": [g.res(LM + "cobbled_enderstone", 1, .5), g.res("aeronautics:end_stone_powder")]})

    # ---- enderitium
    for tag, items in TAGS.items():
        g.tag("item", tag, [LM + i for i in items])
    for tag in ("c:storage_blocks", "c:storage_blocks/enderitium"):
        g.tag("block", tag, [LM + "enderitium_block"])
    for tag in ("c:ores", "c:ores/enderitium", "c:ores_in_ground/end_stone"):
        g.tag("block", tag, [LM + "enderitium_ore"])
    g.tag("block", "minecraft:beacon_base_blocks", [LM + "enderitium_block"])
    # The ore applied Fortune first and then set the count over it, so Fortune did nothing and one ore gave more than Create's wheels.
    path = "data/legendary_monsters/loot_table/blocks/enderitium_ore.json"
    t = original(g, path)
    f = t["pools"][0]["entries"][0]["children"][1]["functions"]
    assert [x["function"] for x in f[:2]] == [MC + "apply_bonus", MC + "set_count"], f
    f[1]["count"] = {"type": MC + "uniform", "min": 1, "max": 3}
    f[0], f[1] = f[1], f[0]
    g.file(path, t)

    # ---- bosses cannot be farmed alive
    ids = [LM + m for m in LESSER]
    g.tag("entity_type", AN + "drygmy_blacklist", ids)
    g.tag("entity_type", AN + "rewind_blacklist", ids)
    g.tag("entity_type", "c:capturing_not_supported", [LM + m for m in BOSSES] + ids)
    g.tag("entity_type", "occultism:trinity_gem_deny_list", ids)
    g.tag("entity_type", "farmers_spell:phantom_loot_blacklist", ids)
    # Cumulonimbus always dropped finished Atmospheric Boots, so nobody needed their levitite recipe. Rods now, boots at times.
    pool = lambda item, lo=1, hi=1, chance=None: {"rolls": 1, "entries": [{"type": MC + "item", "name": LM + item, **({} if hi == 1 else {
        "functions": [{"function": MC + "set_count", "count": {"type": MC + "uniform", "min": lo, "max": hi}}]})}],
        **({"conditions": [{"condition": MC + "random_chance", "chance": chance}]} if chance else {})}
    g.file("data/legendary_monsters/loot_table/entities/cloud_golem.json", {"type": MC + "entity", "pools": [
        pool("air_rune"), pool("cloud_rod", 2, 4), pool("atmospheric_boots", chance=0.2)]})

    # ---- lairs hold something from the rest of the pack (their chests had vanilla loot only)
    def chest(name, rolls, items):
        items = [i for i in items if g.has("createaddition" if i[0].startswith("createaddition") else i[0].split(":")[0])]
        g.need(*[i[0] for i in items])
        g.file(f"data/convergence/loot_table/chests/{name}.json", {"type": MC + "chest", "pools": [{"rolls": {"type": MC + "uniform", "min": rolls[0], "max": rolls[1]},
            "entries": [{"type": MC + "item", "name": i, "weight": w, "functions": [{"function": MC + "set_count", "count": {"type": MC + "uniform", "min": lo, "max": hi}}]}
                        for i, w, lo, hi in items]}]})
    chest("legendary_lair", (1, 3), [("create:brass_ingot", 6, 1, 4), ("create:electron_tube", 3, 1, 2), (AN + "source_gem", 6, 2, 5),
        ("irons_spellbooks:arcane_essence", 6, 2, 5), ("occultism:otherworld_essence", 2, 1, 1), ("immersiveengineering:ingot_steel", 4, 1, 3)])
    chest("legendary_station", (1, 2), [("create:precision_mechanism", 2, 1, 1), ("aeronautics:levitite", 4, 1, 2), ("betterend:terminite_ingot", 4, 1, 3),
        ("irons_spellbooks:arcane_ingot", 3, 1, 2), ("irons_spellbooks:ender_rune", 2, 1, 1)])
    for t in ("abandoned_crypt_loot_table", "ancient_stronghold_loot_table", "ancient_stronghold_luxury_loot_table", "cloudy_temple_loot_table",
              "collapsed_kingdom_basic_loot_table", "collapsed_kingdom_luxury_loot_table"):
        g.loot("legends_" + t.replace("_loot_table", ""), f"{LM}chests/{t}", "convergence:chests/legendary_lair")
    for t in ("space_station_loot_table_basic", "space_station_loot_table_luxury"):
        g.loot("legends_" + t.replace("_loot_table", ""), f"{LM}chests/{t}", "convergence:chests/legendary_station")

    # ---- world: lairs and mobs in this pack's biomes. Only new chunks are affected.
    has = LM + "has_structure/"
    end = ["betterend:" + b for b in END] if g.has("betterend") else []
    for t in ("space_station_biomes", "shulker_tower_biomes", "ancient_tower_remains_biomes"):
        g.tag("worldgen/biome", has + t, end)
    g.tag("worldgen/biome", "convergence:legends/chorusling", [MC + b for b in ("end_highlands", "end_midlands", "small_end_islands")] + end)
    g.tag("worldgen/biome", "convergence:legends/bomber", [MC + "desert"] + (["natures_spirit:" + b for b in DUNES] if g.has("natures_spirit") else []))
    for mob in ("chorusling", "bomber"):
        path = f"data/legendary_monsters/neoforge/biome_modifier/{mob}.json"
        m = original(g, path)
        m["biomes"] = f"#convergence:legends/{mob}"
        g.file(path, m)
    # The Fungussus nest named one biome directly and stood every 7 chunks; every other Nether lair keeps 30 or more apart.
    g.tag("worldgen/biome", has + "warped_fungussus_nest_biomes", [MC + "warped_forest"] + (["betternether:" + b for b in WARPED] if g.has("betternether") else []))
    path = "data/legendary_monsters/worldgen/structure/warped_fungussus_nest.json"
    s = original(g, path)
    s["biomes"] = f"#{has}warped_fungussus_nest_biomes"
    g.file(path, s)
    path = "data/legendary_monsters/worldgen/structure_set/warped_fungussus_nest.json"
    s = original(g, path)
    s["placement"].update(spacing=20, separation=12)
    g.file(path, s)

    if g.has("legendarysurvivaloverhaul"):
        for item, (heat, cold) in ARMOR.items():
            g.need(LM + item)
            g.file(f"data/legendary_monsters/legendarysurvivaloverhaul/temperature/items/{item}.json",
                   {"cold_resistance": cold, "heat_resistance": heat, "temperature": 0.0, "thermal_resistance": 0.0})


def original(g, path):
    for f in os.listdir(g.mods_dir):
        if f.startswith("legendary_monsters") and f.endswith(".jar"):
            with zipfile.ZipFile(os.path.join(g.mods_dir, f)) as z:
                return json.loads(z.read(path))
    raise SystemExit("legendary_monsters jar not found")
