"""One pack, not a pile of mods: recipes that fight over the same ingredients, twin items, look-alike names.
Found with tools/pack_audit.py; the approach follows Vazkii's "How I Design Modpacks"."""
REQUIRES = []


def build(g):
    # ---- the same ingredients gave one of two results, at random or by load order
    if g.has("thaumaturge"):
        T = "thaumaturge:"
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
        # wizard clothes: Throwback's gives 13 armor and 3% spell damage a piece, Iron's 15 to 16 armor, 125 mana and 5% spell power
        "throwback:item.wizard_set_helmet": "Shabby Wizard's Hat",
        "throwback:item.wizard_set_chestplate": "Shabby Wizard's Robe",
        "throwback:item.wizard_set_leggings": "Shabby Wizard's Leggings",
        "throwback:item.wizard_set_boots": "Shabby Wizard's Boots",
        # weapons and gear (Throwback colors its names by rarity, so the color stays)
        "legendary_monsters:item.void_sword": "Void Greatsword",
        "throwback:item.ice_staff": "§aRicochet Ice Staff",
        "throwback:item.musket": "§9Bastion Musket",
        "throwback:item.blood_gold_repeater": "§9Blood Gold Repeater",
        "throwback:item.extendo_grip": "§9Extendo Glove",
        "throwback:item.treasure_bag": "§dRedstone Golem Treasure Bag",
        "throwback:item.treasure_bag_frightener": "§dFrightener Treasure Bag",
        "throwback:item.treasure_bag_hellmuncher": "§dHellmuncher Treasure Bag",
        "throwback:item.seed_bag": "§aBag of Random Seeds",
        "irons_artifice:item.cowboy_hat": "Gunslinger's Hat",
        "oreganized:item.thermometer": "Lead Thermometer",
        "oreganized:item.speedometer": "Electrum Speedometer",
        # scrolls: one holds a spell, one is bound to a waystone, Ars Nouveau's Warp Scroll keeps its name
        "ars_n_spells:item.blank_scroll": "Blank Spell Scroll",
        "waystones:item.blank_scroll": "Blank Waystone Scroll",
        "waystones:item.warp_scroll": "Waystone Warp Scroll",
        "waystones:item.warp_scroll_bound": "Waystone Warp Scroll (Bound)",
        # machines, plants and materials
        "aeronauticswinds:block.anemometer": "Kinetic Anemometer",
        "aeronauticswinds:item.anemometer": "Kinetic Anemometer",
        "aeronauticswinds:block.wind_vane": "Kinetic Wind Vane",
        "aeronauticswinds:item.wind_vane": "Kinetic Wind Vane",
        "kaleidoscope_cookery:block.millstone": "Animal Millstone",
        "kaleidoscope_cookery:block.straw_block": "Rice Straw Bale",
        "betternether:block.smoker": "Smoker Plant",
        "ec_ad:item.amber": "Fossil Amber",
        "ec_ad:block.amber_ore": "Fossil Amber Ore",
        "lendersdelight:item.raw_brute_deepling_meat": "Raw Deepling Brute Meat",
        "lendersdelight:item.raw_warlock_deepling_meat": "Raw Deepling Warlock Meat",
        "undead_revamp2:block.darkoakinducerinactive": "Dark Oak Log Inducer",
    }
    for m in ("stone", "iron", "diamond", "netherite"):  # they go on the gun; the cast heads of the same name go on a tool
        for t in ("axe", "hammer"):
            names[f"cgs:item.{t}_{m}"] = f"{m.title()} Pneumatic {t.title()} Head"
    for w in "oak spruce birch jungle acacia dark_oak mangrove cherry bamboo crimson warped".split():
        for t in ("chair", "table"):  # other mods make chairs and tables of the same woods; these go with its Dining Bench
            names[f"handcrafted:block.{w}_{t}"] = f"{w.replace('_', ' ').title()} Dining {t.title()}"
        names[f"betternether:block.{w}_chair"] = f"Rustic {w.replace('_', ' ').title()} Chair"  # Kaleidoscope's keep the plain name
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
