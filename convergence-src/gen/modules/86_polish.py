"""One pack, not a pile of mods: recipes that fight over the same ingredients, twin items, look-alike names.
Found with tools/pack_audit.py; the approach follows Vazkii's "How I Design Modpacks"."""
REQUIRES = []


def build(g):
    # ---- the same ingredients gave one of two results, at random or by load order
    if g.has("thaumaturge"):  # both mods accept any brass, so 9 nuggets could turn into the other metal
        T, C = "thaumaturge:", "create:crafting/materials/brass_"
        for rid, item in {T + "metal_brass": "ingot_brass", T + "nugget_brass_from_nuggets": "nugget_brass"}.items():
            g.replace_key(rid, "#", T + item)
        for rid, item in {C + "block_from_compacting": "brass_ingot", C + "ingot_from_compacting": "brass_nugget"}.items():
            g.replace_key(rid, "#", "create:" + item)
        for rid, item in {T + "ingot_brass_from_block": T + "metal_brass", T + "nugget_brass": T + "ingot_brass",
                          C + "ingot_from_decompacting": "create:brass_block", C + "nugget_from_decompacting": "create:brass_ingot"}.items():
            r = g.orig(rid)
            r["ingredients"] = [g.I(item)]
            g.write(rid, r)
        g.replace_key(T + "amber_block", "#", T + "amber")
    if g.has("ars_nouveau"):
        g.disable("create:crushing/amethyst_block")  # ours splits the block into shards and Source Gems
    if g.has("terrain_slabs"):
        r = g.orig("terrain_slabs:snow_slab")  # it hid the vanilla recipe for snow layers
        r["pattern"] = ["#", "#", "#"]
        g.write("terrain_slabs:snow_slab", r)
        if g.has("betternether"):  # Terrain Slabs places these in the world, so its slabs stay
            for s in ("basalt", "netherrack"):
                g.disable(f"betternether:{s}_{s}_slab")
                g.disable(f"betternether:{s}_slab_stonecutting")
    if g.has("betterend"):
        for k in ("cracked", "weathered"):  # both walls were made from plain end stone bricks, like the vanilla wall
            g.replace_key(f"betterend:end_stone_brick_{k}_wall", "#", f"betterend:end_stone_brick_{k}")
    if g.has("betternether", "cataclysm"):
        g.replace_key("betternether:obsidian_tile", "#", "cataclysm:obsidian_bricks")
    if g.has("sereneseasons", "legendarysurvivaloverhaul"):
        r = g.shaped(["R", "C"], {"R": "minecraft:redstone", "C": "sereneseasons:calendar"}, "legendarysurvivaloverhaul:seasonal_calendar")
        g.write("legendarysurvivaloverhaul:seasonal_calendar", r)
    if g.has("naturalist", "farmersdelight"):  # chicken eggs make Farmer's Delight's Fried Egg
        for rid in ("cooked_egg", "cooked_egg_from_smoking", "cooked_egg_from_campfire_cooking"):
            r = g.orig("naturalist:" + rid)
            r["ingredient"] = [g.I("naturalist:" + e) for e in ("alligator_egg", "duck_egg", "ostrich_egg", "tortoise_egg")]
            g.write("naturalist:" + rid, r)
    if g.has("undead_revamp2"):  # the cherry one asked for a spruce log
        r = g.orig("undead_revamp2:blossominducer")
        r["ingredients"] = [g.I("undead_revamp2:devilurchin"), g.I("minecraft:cherry_log")]
        g.write("undead_revamp2:blossominducer", r)
    if g.has("create_thaumaturgy"):
        r = g.orig("create_thaumaturgy:decor/void_door")
        r["ingredients"] = [{"type": "neoforge:difference", "base": {"tag": "minecraft:wooden_doors"},
                             "subtracted": {"item": "thaumaturge:door_silverwood"}}, g.I("thaumaturge:plate_void")]
        g.write("create_thaumaturgy:decor/void_door", r)

    # ---- one job, one price
    if g.has("ars_nouveau", "brassterminal"):  # four chests bought the same storage the Brass Terminal asks diamonds for
        r = g.orig("ars_nouveau:storage_lectern")
        r["pedestalItems"][:2] = [g.I("brassterminal:storage_link")] * 2
        g.write("ars_nouveau:storage_lectern", r)
    if g.has("undead_revamp2"):  # its mobs only spawn in the Overworld, but they filled the Nether's and the End's spawn lists too
        import glob, json, os, zipfile
        z = zipfile.ZipFile(glob.glob(os.path.join(g.mods_dir, "theundeadrevamped*.jar"))[0])
        for n in z.namelist():
            if "/biome_modifier/" in n and n.endswith(".json"):
                d = json.loads(z.read(n))
                if d.get("biomes") == {"type": "neoforge:any"}:
                    g.file(n, {**d, "biomes": "#minecraft:is_overworld"})

    # ---- nothing from nothing, and Create stays the best way to make metal
    if g.has("thaumaturge"):  # dissolving an iron ingot paid for 1.67 new ones
        for metal, extra in (("iron", 0), ("gold", 2)):
            rid = f"thaumaturge:crucible/{metal}_nugget_transmutation"
            r = g.orig(rid)
            r["result"]["count"] = 2
            for a in r["aspects"]:
                if a["aspect"] == "thaumaturge:desiderium":
                    a["amount"] = extra
            g.write(rid, r)
    if g.has("betterend"):  # 3 ingots from 2 raw metal, for the price of coal
        for rid in ("additional_iron", "additional_gold", "additional_copper", "thallasium_ingot_alloy"):
            g.disable("betterend:" + rid)
    if g.has("createaddition", "irons_spellbooks"):  # gold plus power skipped the mithril
        for k in ("ingot", "nugget", "sheet", "rod", "wire", "block"):
            g.disable("createaddition:charging/electrify_gold_" + k)
    if g.has("upfall"):  # one nugget gilded two blocks, and each of those breaks into up to 24 nuggets
        r = g.orig("upfall:gilded_duskslate")
        r["ingredients"] = [g.I("upfall:duskslate"), g.I("#c:ingots/gold")]
        r["result"]["count"] = 1
        g.write("upfall:gilded_duskslate", r)
    if g.has("irons_spellbooks"):  # a Deployer stacked two books, and the stack breaks into three; the crafting table takes three
        g.disable("irons_spellbooks:deploying/book_stack")
    if g.has("betterend"):  # four shards make a crystal, and Fortune took up to 16 back out: at most four now, like glowstone
        import glob, json, os, zipfile
        path = "data/betterend/loot_table/blocks/aurora_crystal.json"
        t = json.loads(zipfile.ZipFile(glob.glob(os.path.join(g.mods_dir, "BetterEnd-*.jar"))[0]).read(path))
        shards = t["pools"][0]["entries"][0]["children"][1]
        assert shards["name"] == "betterend:crystal_shards"
        shards["functions"].insert(2, {"function": "minecraft:limit_count", "limit": {"min": 1, "max": 4}})
        g.file(path, t)
    if g.has("ec_ad"):  # eggs bought for 32 emeralds sold for up to 48
        for rid in ("egg_to_horn", "egg_to_fossil"):
            r = g.orig("ec_ad:archie_trade/" + rid)
            r["output"][0]["max"] = 2
            g.write("ec_ad:archie_trade/" + rid, r)
    if g.has("ars_nouveau", "cataclysm", "ec_ad"):  # a Drygmy gave boss trophies while the boss lived
        g.tag("entity_type", "ars_nouveau:drygmy_blacklist", ["#c:bosses", "#ec_ad:dinosaur"] + ["cataclysm:" + m for m in (
            "the_baby_leviathan", "ender_golem", "amethyst_crab", "kobolediator", "wadjet", "aptrgangr", "clawdian")])

    # ---- twins: one stays, the other leaves JEI
    hide = []
    if g.has("legendarysurvivaloverhaul"):
        hide += ["legendarysurvivaloverhaul:sponge"]
        if g.has("farmersdelight"):
            g.disable("legendarysurvivaloverhaul:melon_juice")
            hide += ["legendarysurvivaloverhaul:melon_juice"]
    if g.has("terrain_slabs", "betternether"):
        hide += ["betternether:basalt_slab", "betternether:netherrack_slab"]
    if g.has("terrain_slabs", "betterend"):
        hide += ["betterend:end_stone_slab"]
    import json, os  # items no recipe, loot table, trade or structure gives (each with its reason)
    hide += json.load(open(os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "hidden_items.json"), encoding="utf-8"))
    g.tag("item", "c:hidden_from_recipe_viewers", hide)

    # ---- different things that shared a name
    names = {
        "create_wizardry:block.arcane_casing": "Wizardry Casing",
        "ars_nouveau:block.redstone_relay": "Source Redstone Relay",
        "createaddition:block.redstone_relay": "Electric Redstone Relay",
        "thaumaturge:block.redstone_relay": "Thaumic Redstone Relay",
        "thaumaturge:block.pedestal_arcane": "Arcane Stone Pedestal",
        "thaumaturge:item.girdle_mundane": "Mundane Girdle",
        "irons_spellbooks:block.pedestal": "Spell Pedestal",
        "upfall:block.pedestal": "Upfall Pedestal",
        "upfall:block.rope": "Sky Rope",
        "aeronauticswinds:block.steam_flap_valve": "Steam Thruster",
        "aeronauticswinds:block.thermometer": "Redstone Thermometer",
        "aeronauticswinds:item.steam_flap_valve": "Steam Thruster",
        "aeronauticswinds:item.thermometer": "Redstone Thermometer",
        "createaddition:item.straw": "Drinking Straw",
        "farmers_spell:item.pumpkin_juice": "Enchanted Pumpkin Juice",
        "betternether:item.stalagnate_bowl_mushroom": "Stalagnate Mushroom Stew",
        "betternether:block.nether_mushroom_stem": "Nether Mushroom Stem",
        "betternether:block.nether_brick_wall": "Large Nether Brick Wall",
        "betternether:block.jungle_grass": "Nether Jungle Grass",
        "betternether:block.obsidian_bricks": "Polished Obsidian Bricks",
        "betternether:block.obsidian_bricks_slab": "Polished Obsidian Brick Slab",
        "betternether:block.obsidian_bricks_stairs": "Polished Obsidian Brick Stairs",
        "thaumaturge:block.obsidian_tile": "Thaumic Obsidian Tile",
        "betterend:block.amber_block": "End Amber Block",
        "betterend:block.amber_ore": "End Amber Ore",
        "betterend:item.raw_amber": "Raw End Amber",
        "betterend:block.bubble_coral": "End Bubble Coral",
        "ec_ad:block.raw_amber_block": "Raw Amber Block",
        "ec_ad:block.amber_bricks": "Fossil Amber Bricks",
        "subterrous:block.andesite_pillar": "Carved Andesite Pillar",
        "subterrous:block.diorite_pillar": "Carved Diorite Pillar",
        "subterrous:block.granite_pillar": "Carved Granite Pillar",
    }
    for c in ("white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black").split():
        for k in ("banner_", "wall_banner_"):
            names[f"thaumaturge:block.{k}{c}"] = c.replace("_", " ").title() + " Thaumic Banner"
    mods = {}
    for k, v in names.items():
        ns, key = k.split(":")
        kind, path = key.split(".", 1)
        if g.has(ns):
            mods.setdefault(ns, {})[f"{kind}.{ns}.{path}"] = v
    for ns, d in mods.items():
        g.lang(ns, d)
