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
PIECES = {"helmet": .5, "helm": .5, "chestplate": 1, "chest": 1, "leggings": .8, "legs": .8, "boots": .35}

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


def build(g):
    base = "data/{}/legendarysurvivaloverhaul/temperature/{}/{}.json"
    for block, states in HEAT.items():
        ns, path = block.split(":")
        if g.has(ns):
            g.file(base.format(ns, "blocks", path), [{"properties": p, "temperature": t} for p, t in states])
    for armor, (heat, cold) in ARMOR.items():
        ns, path = armor.split(":")
        if not g.has(ns):
            continue
        found = [p for p in PIECES if f"{armor}_{p}" in g.items]
        if not found:
            raise SystemExit(f"no armor pieces for {armor}")
        for p in found:
            g.file(base.format(ns, "items", f"{path}_{p}"), {"cold_resistance": round(cold * PIECES[p], 2),
                   "heat_resistance": round(heat * PIECES[p], 2), "temperature": 0.0, "thermal_resistance": 0.0})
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
