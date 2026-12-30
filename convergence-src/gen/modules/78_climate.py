"""Temperature and seasons across mods: machines and magic flames warm you, modded armor insulates, and modded
saplings and crops follow Serene Seasons."""
REQUIRES = ["legendarysurvivaloverhaul"]

COLORS = ["white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue",
          "brown", "green", "red", "black"]
BLAZE = [({"blaze": "smouldering"}, 2.5), ({"blaze": "kindled"}, 5.0), ({"blaze": "seething"}, 7.5)]


def lit(t):
    return [({"lit": "true"}, t), ({"lit": "false"}, 0.0)]


HEAT = {"createaddition:liquid_blaze_burner": BLAZE, "create_thaumaturgy:ignis_burner": BLAZE,
        "mynethersdelight:nether_stove": lit(7.5), "ends_delight:end_stove": lit(5.0),
        "irons_spellbooks:brazier": lit(5.0), "irons_spellbooks:brazier_soul": lit(-3.0),
        "minecraft:soul_lantern": [({}, -2.5)], "framedblocks:framed_soul_lantern": [({}, -2.5)],  # soul torch: -1.5
        "thaumaturge:infernal_furnace": [({}, 8.0)], "cataclysm:altar_of_fire": [({}, 6.0)],
        **{f"simulated:{c}_portable_engine": lit(4.0) for c in COLORS},
        **{f"thaumaturge:nitor_{c}": [({}, 1.5)] for c in COLORS}}

# set: (heat resistance, cold resistance) of the chestplate; the other pieces scale down from it.
ARMOR = {"ec_ad:lushsaur": (1.0, 1.0), "ec_ad:therimoss": (0.5, 1.5), "ec_ad:coralosaur": (2.0, 0.0), "ec_ad:obsidiceratops": (3.0, 0.0),
         "ec_ad:sculksaur": (0.0, 2.0), "ec_ad:chorusoatl": (1.0, 1.0),
         "thaumaturge:cloth": (1.0, 1.0), "thaumaturge:crimson_robe": (0.5, 1.5), "thaumaturge:void_robe": (1.5, 1.5),
         "thaumaturge:fortress": (0.0, 1.5), "thaumaturge:crimson_plate": (0.0, 1.0),
         "irons_spellbooks:electromancer": (1.0, 0.5), "irons_spellbooks:shadowwalker": (0.5, 1.0), "irons_spellbooks:wizard": (0.5, 1.0),
         "irons_spellbooks:wandering_magician": (0.5, 0.5), "irons_spellbooks:cultist": (0.0, 1.0), "irons_spellbooks:priest": (1.0, 0.5),
         "irons_spellbooks:archevoker": (0.5, 1.0), "undead_revamp2:cloggerarmor": (0.0, 1.5), "undead_revamp2:primodialarmour": (0.5, 1.5)}
ARMOR |= {  # light robes keep the sun off, heavy ones and metal for deep cold keep the warmth in
         "ars_nouveau:sorcerer": (1.0, 0.5), "ars_nouveau:arcanist": (1.0, 1.0), "ars_nouveau:battlemage": (0.5, 1.5),
         "irons_spellbooks:plagued": (0.5, 1.0), "irons_spellbooks:pumpkin": (0.5, 1.0), "irons_spellbooks:paladin": (1.0, 0.5),
         "irons_spellbooks:infernal_sorcerer": (0.0, 2.5), "farmers_spell:gluttony_chef": (1.0, 0.5),
         "kaleidoscope_cookery:farmer": (1.0, 0.0), "create:cardboard": (0.0, 1.0), "create:copper_diving": (0.5, 0.5), "create:netherite_diving": (0.5, 2.0),
         "minecraft:chainmail": (0.5, 0.0), "alloyed:steel": (1.0, 0.0), "immersiveengineering:armor_steel": (1.0, 0.0),
         "immersiveengineering:armor_faraday": (0.5, 0.0), "protection_pixel:linkplate": (1.0, 0.0), "protection_pixel:tosaki": (1.0, 0.0),
         "advancednetherite:netherite_iron": (1.0, 2.0), "advancednetherite:netherite_gold": (0.0, 3.0),
         "advancednetherite:netherite_emerald": (1.0, 2.5), "advancednetherite:netherite_diamond": (1.5, 2.0),
         "oreganized:silver": (1.0, 0.0), "oreganized:electrum": (1.0, 0.5), "subterrous:wolfram": (1.5, 0.0),
         "betternether:cincinnasite": (1.5, 0.0), "betternether:nether_ruby": (1.5, 0.0), "betternether:flaming_ruby": (0.0, 2.0),
         "cataclysm:cursium": (3.0, 0.0),
         "thaumaturge:thaumium": (1.0, 0.0), "thaumaturge:void": (1.0, 1.0), "thaumaturge:crimson_captain": (0.0, 1.0),
         "thaumaturge:crimson_ranger": (0.0, 1.0), "thaumaturge:crimson_praetor": (0.0, 1.5), "thaumaturge:crimson": (0.0, 1.0),
         "undead_revamp2:bostroxset": (0.5, 1.5),
         "alloygear:bronze": (0.5, 0.5), "alloygear:brass": (1.0, 0.0), "alloygear:constantan": (0.5, 0.5),  # constantan's set adds thermal resistance
         "supergear:convergence": (3.0, 3.0),  # single pieces; the whole set takes any temperature
         "upfall:levitite": (1.0, 1.0), "upfall:nimbusite": (1.5, 0.5)}
ARMOR |= {  # Throwback. Ruby is not shown any more, it has the values of the nether ruby it became
         "throwback:blood_gold_armor": (0.5, 1.5), "throwback:blood_gold_headgear": (0.5, 1.5), "throwback:blood_gold_helmet": (0.5, 1.5), "throwback:blood_gold_mask": (0.5, 1.5),
         "throwback:fossil_armor": (1.5, 0.0), "throwback:frigid_armor": (3.0, 0.0), "throwback:redstone_armor": (0.0, 1.0),
         "throwback:tribal_armor": (1.5, 0.0), "throwback:wizard_set": (0.5, 1.0), "throwback:ruby_armor_armor": (1.5, 0.0)}
PIECES = {"helmet": .5, "helm": .5, "hood": .5, "hat": .5, "chestplate": 1, "chest": 1, "chest_plate": 1, "robes": 1, "apron": 1,
          "leggings": .8, "legs": .8, "boots": .35}
SINGLE = {  # piece: (heat resistance, cold resistance)
          "betterend:terminite_leggings": (1.0, 0.0), "betterend:terminite_boots": (1.0, 0.0),  # as its helmet and chestplate from Legendary Survival
          "betterend:elytra_armored": (3.0, 0.0), "betterend:elytra_crystalite": (2.0, 0.0),
          "create:copper_backtank": (0.5, 0.5), "create:netherite_backtank": (0.5, 2.0),
          "kaleidoscope_cookery:straw_hat": (1.0, 0.0), "kaleidoscope_cookery:straw_hat_flower": (1.0, 0.0),
          "icys-better-horses:cowboy_hat": (0.5, 0.0), "icys-better-horses:sombrero": (1.0, 0.0), "icys-better-horses:poncho": (0.5, 0.5),
          "icys-better-horses:chaps": (0.0, 0.5), "icys-better-horses:cowboy_boots": (0.25, 0.25),
          "irons_artifice:cowboy_hat": (0.5, 0.0), "irons_artifice:tricorne": (0.0, 0.5), "irons_spellbooks:speed_boots": (0.0, 0.5),
          "minecraft:turtle_helmet": (0.5, 0.0), "thaumaturge:traveller_boots": (0.0, 0.5), "protection_pixel:socks_boots": (0.0, 0.5),
          "upfall:veil_mask": (0.25, 0.25),
          "aeronautics:aviators_goggles": (0.0, 0.5), "aeronauticswinds:captains_hat": (0.5, 0.0), "aeronauticswinds:wind_rider": (0.0, 1.0),
          "create:goggles": (0.25, 0.0), "thaumaturge:goggles_revealing": (0.25, 0.0), "occultism:otherworld_goggles": (0.25, 0.25),
          "thaumaturge:thaumostatic_harness": (0.5, 0.5), "kaleidoscope_nether:ghast_pendant": (1.5, 0.0),
          "irons_spellbooks:tarnished_helmet": (0.0, 0.5), "irons_spellbooks:gold_crown": (0.0, 0.5),
          "subterrous:pink_azalea_crown": (0.5, 0.0), "subterrous:yellow_azalea_crown": (0.5, 0.0), "subterrous:white_azalea_crown": (0.5, 0.0),
          "subterrous:citrine_spectacles": (0.25, 0.0), "minecraft:elytra": (0.5, 0.0), "immersiveengineering:glider": (0.5, 0.0),
          "minecraft:carved_pumpkin": (0.0, 0.5),
          **{f"undead_revamp2:{m}mask_helmet": (0.0, 0.5) for m in ("imbue", "nullify", "shield", "withercharge")}}
# Protection Pixel: every plate is a set of its own, plain and reinforced ("as"), so each one counts as an iron piece
PIXEL = {"helmet": ("bloodprisoner", "closed", "hammer", "hunter", "lancer", "nightdemon", "plague"),
         "chestplate": ("breaker", "falconnest", "hellsnake", "magneticstorm", "pioneer", "typhoon", "wingsofprism", "workerhornet"),
         "leggings": ("anchorpoint", "buoyancy", "slingshot")}
SINGLE |= {f"protection_pixel:{n}{a}_{p}": (PIECES[p], 0.0) for p, names in PIXEL.items() for n in names for a in ("", "as")}
SINGLE["protection_pixel:floatshield_chestplate"] = (1.0, 0.0)

SEASONS = {  # sapling or crop -> seasons it grows in
    "spring summer": ["natures_spirit:blue_wisteria_sapling", "natures_spirit:pink_wisteria_sapling", "natures_spirit:purple_wisteria_sapling",
                      "natures_spirit:white_wisteria_sapling", "natures_spirit:willow_sapling", "natures_spirit:sugi_sapling",
                      "natures_spirit:mahogany_sapling", "legendarysurvivaloverhaul:water_plant_crop"],
    "summer": ["natures_spirit:joshua_sapling", "natures_spirit:palo_verde_sapling", "natures_spirit:saxaul_sapling", "natures_spirit:ghaf_sapling",
               "natures_spirit:coconut_sprout", "legendarysurvivaloverhaul:sun_fern_crop"],
    "summer autumn": ["natures_spirit:olive_sapling", "natures_spirit:cypress_sapling"],
    "spring autumn": ["natures_spirit:red_maple_sapling", "natures_spirit:orange_maple_sapling", "natures_spirit:yellow_maple_sapling",
                      "natures_spirit:aspen_sapling", "natures_spirit:cedar_sapling"],
    "spring autumn winter": ["natures_spirit:fir_sapling", "natures_spirit:larch_sapling", "natures_spirit:redwood_sapling"],
    "winter": ["legendarysurvivaloverhaul:ice_fern_crop"],
    "year_round": ["thaumaturge:sapling_greatwood", "thaumaturge:sapling_silverwood"],
}
SEED = {"legendarysurvivaloverhaul:water_plant_crop": "legendarysurvivaloverhaul:water_plant_seeds",
        "legendarysurvivaloverhaul:sun_fern_crop": "legendarysurvivaloverhaul:sun_fern_seeds",
        "legendarysurvivaloverhaul:ice_fern_crop": "legendarysurvivaloverhaul:ice_fern_seeds",
        "natures_spirit:coconut_sprout": "natures_spirit:coconut"}


# Biomes whose own temperature number says something else than what they look like. Legendary Survival brings numbers for the biomes of the
# game's Nether, but other mods' biomes there all say 2.0, which made each of them hotter than basalt deltas.
BIOMES = {
    "betternether": {**dict.fromkeys("""bone_reef gravel_desert gloomwood nether_grasslands nether_swampland nether_swampland_terraces old_swampland poor_nether_grasslands
                                     soul_plain sulfuric_bone_reef""".split(), 1.0),
                     **dict.fromkeys("""crimson_glowing_woods crimson_pinewood nether_jungle nether_mushroom_forest nether_mushroom_forest_edge old_fungiwoods old_warped_woods
                                     upside_down_forest upside_down_forest_cleared wart_forest wart_forest_edge""".split(), 0.75),
                     "magma_land": 1.45, "flooded_deltas": 1.45},
    "natures_spirit": {"tundra": 0.0, "tundra_river": 0.0},  # snow lies there
    "betterend": {"ice_starfield": 0.1, "sulphur_springs": 1.1},  # the survival mod has these under the old name of the mod
}


def build(g):
    base = "data/{}/legendarysurvivaloverhaul/temperature/{}/{}.json"
    for block, states in HEAT.items():
        ns, path = block.split(":")
        if g.has(ns) or ns == "minecraft":
            g.file(base.format(ns, "blocks", path), [{"properties": p, "temperature": t} for p, t in states])
    def wear(ns, path, heat, cold):
        g.file(base.format(ns, "items", path), {"cold_resistance": round(cold, 2), "heat_resistance": round(heat, 2),
               "temperature": 0.0, "thermal_resistance": 0.0})

    for armor, (heat, cold) in ARMOR.items():
        ns, path = armor.split(":")
        if not (g.has(ns) or ns == "minecraft"):
            continue
        found = [p for p in PIECES if f"{armor}_{p}" in g.items or ns == "minecraft"]
        if not found:
            raise SystemExit(f"no armor pieces for {armor}")
        for p in found:
            if ns == "minecraft" and p not in ("helmet", "chestplate", "leggings", "boots"):
                continue
            wear(ns, f"{path}_{p}", heat * PIECES[p], cold * PIECES[p])
    for piece, (heat, cold) in SINGLE.items():
        ns, path = piece.split(":")
        if g.has(ns.replace("-", "_")) or ns == "minecraft":
            g.need(piece)
            wear(ns, path, heat, cold)
    for ns, table in BIOMES.items():
        if g.has(ns):
            for biome, t in table.items():
                g.file(f"data/{ns}/legendarysurvivaloverhaul/temperature/biomes/{biome}.json", {"is_dry": False, "temperature": t})
    if g.has("create"):
        # Insulated string without the sewing table: a Deployer presses the fern leaf in.
        for kind in ("cold_string_from_sewing_string_ice_fern_leaf", "warm_string_from_sewing_string_sun_fern_leaf"):
            r = g.orig(f"legendarysurvivaloverhaul:{kind}")
            g.write(f"convergence:deploying/{r['result']['id'].split(':')[1]}", {"type": "create:deploying",
                "ingredients": [r["base"], r["addition"]], "results": [{"id": r["result"]["id"]}]})
    if g.has("sereneseasons"):
        blocks, items = {}, {}
        for seasons, crops in SEASONS.items():
            for c in crops:
                if not g.has(c.split(":")[0]):
                    continue
                seed = SEED.get(c, c)
                g.need(seed)
                for s in seasons.split():
                    blocks.setdefault(s, []).append(c)
                    items.setdefault(s, []).append(seed)
        for kind, table in (("block", blocks), ("item", items)):
            for s, vals in table.items():
                g.tag(kind, f"sereneseasons:{s}_crops", vals)
