"""Legendary Monsters, Living Wind, Bioscanner, The Ravenous, Better Horses and Nature's Spirit join the rest of the pack.
Boss drops become the matching part of another mod's gear (each needs ONE per item), and boss gear takes parts from the
machines and magic of other mods. School orbs that already need a Cataclysm trophy accept the Legendary Monsters one instead."""
REQUIRES = ["legendary_monsters", "create", "irons_spellbooks", "cataclysm", "create_wizardry", "immersiveengineering", "irons_artifice", "ars_nouveau",
            "occultism", "thaumaturge", "aeronautics", "betterend", "ec_ad", "naturalist"]
MC, LM, IS, IE, OC = "minecraft:", "legendary_monsters:", "irons_spellbooks:", "immersiveengineering:", "occultism:"

# one of the listed ingredient becomes the new one: (recipe, old, new)
ONE = [
    # boss drops go out
    (IS + "fireward_ring", IS + "cinder_essence", LM + "lava_eaters_skin"),          # the lizard fire can't burn
    (OC + "ritual/craft_stabilizer_tier3", MC + "totem_of_undying", LM + "corrupted_soul"),
    (OC + "ritual/craft_stabilizer_tier3_dark", MC + "totem_of_undying", LM + "corrupted_soul"),
    (OC + "ritual/craft_dimensional_battlefield", "#c:ingots/netherite", LM + "withered_horn"),
    ("thaumaturge:infusion/hand_mirror", MC + "map", LM + "warped_mushroom_cap_part"),
    (IE + "crafting/toolupgrade_skyhook_mace", "#c:ingots/netherite", LM + "molten_metal_ingot"),
    # other mods' parts come in
    (LM + "guard_summoner", MC + "iron_ingot", OC + "spirit_attuned_gem"),
    (LM + "soul_summoner", MC + "iron_ingot", OC + "spirit_attuned_gem"),
]
# every one of the listed ingredient becomes the new one
ALL = [
    (IS + "frostward_ring", IS + "permafrost_shard", LM + "primal_ice_shard"),
    (IS + "expulsion_ring", MC + "wind_charge", LM + "air_rune"),
    (IS + "poisonward_ring", IS + "nature_rune", LM + "nature_crystal"),
    (LM + "wand_of_clouds", MC + "iron_ingot", "#c:ingots/brass"),
    (LM + "axe_of_lightning", MC + "iron_ingot", "#c:ingots/electrum"),
    (LM + "monstrous_anchor", MC + "iron_block", "#c:storage_blocks/steel"),
    (LM + "monstrous_anchor", MC + "iron_ingot", "#c:ingots/steel"),
    (LM + "fiery_jaw", MC + "iron_ingot", "#c:ingots/steel"),
    (LM + "sand_cannon", MC + "gunpowder", "irons_artifice:blackpowder"),
    (LM + "chorus_cannon", MC + "gold_ingot", "create:precision_mechanism"),
    (LM + "atmospheric_boots", MC + "diamond", "aeronautics:levitite"),
    (LM + "blastproof_helmet", MC + "gold_nugget", "#c:plates/steel"),
    (LM + "shattered_greatsword", MC + "iron_nugget", "#c:nuggets/steel"),
    (LM + "resurrected_javelin", MC + "iron_nugget", "#c:nuggets/steel"),
    (LM + "totem_of_moss", MC + "cobblestone", "ars_nouveau:earth_essence"),
    (LM + "ender_anchor", MC + "end_stone", "betterend:terminite_ingot"),
    ("livingwind:anemometer", MC + "copper_ingot", "#c:plates/copper"),
    ("livingwind:windmill", MC + "iron_ingot", "create:shaft"),
    ("livingwind:windmill", MC + "oak_planks", "#minecraft:planks"),
    ("livingwind:wind_vane", MC + "iron_ingot", "#c:plates/iron"),
    ("livingwind:wind_compass", MC + "iron_ingot", "#c:plates/iron"),
    # a cart and tack from the workshop
    ("icys-better-horses:wheel", MC + "stick", "#c:rods/treated_wood"),
    ("icys-better-horses:horse_cart_gear", "#minecraft:planks", IE + "treated_wood_horizontal"),
    ("icys-better-horses:canister", MC + "gold_ingot", "create:fluid_pipe"),
    ("icys-better-horses:horse_stabilizer_gear", MC + "copper_ingot", "#c:plates/copper"),
    ("icys-better-horses:horse_stabilizer_gear", MC + "leather", "naturalist:hide"),
    ("icys-better-horses:horse_hooves_gear", MC + "copper_ingot", "#c:plates/iron"),
    ("bioscanner:scanner_senza_ravenous", MC + "redstone", "create:electron_tube"),
    ("the_ravenous:anti_ravenous_recipe", MC + "iron_ingot", "#c:plates/iron"),
]
RINGS = {"frostward": LM + "primal_ice_shard", "expulsion": LM + "air_rune", "fireward": LM + "lava_eaters_skin", "poisonward": LM + "nature_crystal"}
ORBS = {"ice": ("cataclysm:black_steel_ingot", LM + "frozen_rune"), "nature": ("ec_ad:lush_core", LM + "nature_crystal"),
        "cooldown": ("cataclysm:sandstorm_in_a_bottle", LM + "crystal_of_sandstorm"), "ender": ("cataclysm:void_core", LM + "portal_shard")}
CRUSH = {
    "metal_debris": [("create:crushed_raw_iron", 1, None), ("minecraft:iron_nugget", 5, 0.5)],
    "knights_sword_blade_half": [("create:crushed_raw_iron", 1, None), ("create:crushed_raw_iron", 1, 0.5)],
    "dinosaur_bone": [("minecraft:bone_meal", 9, None), ("minecraft:quartz", 1, 0.25)],
    "ancient_spike": [("minecraft:bone_meal", 4, None), ("minecraft:pointed_dripstone", 1, 0.5)],
    "ancient_sandstone_shard": [("minecraft:sand", 1, None), ("minecraft:gold_nugget", 3, 0.5)],
    "chiseled_ancient_dripstone_shard": [("minecraft:pointed_dripstone", 2, None), ("minecraft:amethyst_shard", 1, 0.5)],
    "enderitium_ore": [("legendary_monsters:enderitium_gem", 3, None), ("legendary_monsters:enderitium_gem", 1, 0.75), ("create:experience_nugget", 1, 0.75)],
}


def build(g):
    def current(rid):
        r = g.written.pop(rid, None)
        return r if r else g.orig(rid)

    def is_old(o, old):
        return isinstance(o, dict) and (o.get("item") == old or "#" + str(o.get("tag")) == old)

    def swap(rid, old, new, one):
        if rid not in g.orig_index and not any(i.startswith(rid.split(":")[0] + ":") for i in g.orig_index):
            return  # mod not installed (a recipe id that went missing still fails below)
        if not new.startswith("#"):
            g.need(new)
        r = current(rid)
        if one and "key" in r:  # shaped: the first cell gets a letter of its own
            k = next((k for k, v in r["key"].items() if is_old(v, old)), None)
            assert k and "%" not in r["key"], (rid, old)
            rows = "\n".join(r["pattern"]).replace(k, "%", 1)
            r["pattern"] = rows.split("\n")
            r["key"]["%"] = g.I(new)
            if k not in rows:
                del r["key"][k]
        elif "key" in r:
            hit = [k for k, v in r["key"].items() if is_old(v, old)]
            assert hit, (rid, old)
            for k in hit:
                r["key"][k] = g.I(new)
        else:
            f = next(f for f in ("components", "ingredients") if f in r)
            n = [i for i, x in enumerate(r[f]) if is_old(x, old)]
            assert n, (rid, old)
            for i in n[:1] if one else n:
                r[f][i] = g.I(new)
        g.write(rid, r)
    for s in ONE:
        swap(*s, True)
    for s in ALL:
        swap(*s, False)

    # Create: Wizardry assembles the ward rings too. It loops five times, so the boss drop moves to a single pass.
    ingot = IS + "arcane_ingot"

    def step(*add):
        return {"type": "create:deploying" if add else "create:pressing", "ingredients": [g.I(ingot), *map(g.I, add)], "results": [{"id": ingot}]}
    for ring, drop in RINGS.items():
        rid = f"{IS}sequenced_assembly/{ring}_ring"
        r = current(rid)
        r["sequence"] = [step("create_wizardry:mithril_nugget")] * 5 + [step(drop), step()]
        r["loops"] = 1
        g.write(rid, r)

    # the Teleportation Amulet: a crystal from the monster that teleports
    chain = {"item": MC + "chain"}
    rid = IS + "sequenced_assembly/teleportation_amulet"
    r = current(rid)
    parts = ["create_wizardry:mithril_nugget"] * 3 + [MC + "ender_pearl"] * 2 + [LM + "chorus_crystal"]
    r["sequence"] = [{"type": "create:deploying", "ingredients": [chain, g.I(p)], "results": [{"id": MC + "chain"}]} for p in parts] \
        + [{"type": "create:pressing", "ingredients": [chain], "results": [{"id": MC + "chain"}]}]
    r["loops"] = 1
    g.write(rid, r)

    # either boss line gives the trophy a school orb needs
    for school, pair in ORBS.items():
        tag = f"convergence:orb_trophies/{school}"
        g.need(*pair)
        g.tag("item", tag, list(pair))
        swap(f"{IS}{school}_upgrade_orb", pair[0], "#" + tag, False)
        swap(f"{IS}mixing/{school}_upgrade_orb", pair[0], "#" + tag, False)

    for item, out in CRUSH.items():
        g.need(LM + item, *[o[0] for o in out])
        g.write(f"convergence:crushing/{item}", {"type": "create:crushing", "processing_time": 200, "ingredients": [g.I(LM + item)],
                                                 "results": [g.res(*o) for o in out]})
    # olives and coconuts are pressed for oil, flaxen fern is spun like hemp
    if g.has("natures_spirit"):
        NS = "natures_spirit:"
        g.need(NS + "olives", NS + "coconut_half", NS + "coconut_shell", NS + "flaxen_fern", IE + "hemp_fiber")
        for fruit, mb, left in (("olives", 80, None), ("coconut_half", 60, NS + "coconut_shell")):
            r = {"type": IE + "squeezer", "energy": 6400, "fluid": {"amount": mb, "id": IE + "plantoil"}, "input": {"item": NS + fruit}}
            if left:
                r["result"] = {"id": left}
            g.write(f"convergence:squeezer/{fruit}", r)
            if g.has("createaddition"):
                g.write(f"convergence:compacting/{fruit}_oil", {"type": "create:compacting", "ingredients": [g.I(NS + fruit)],
                                                                "results": [{"amount": mb, "id": "createaddition:seed_oil"}] + ([g.res(left)] if left else [])})
        g.write("convergence:milling/flaxen_fern", {"type": "create:milling", "processing_time": 100, "ingredients": [g.I(NS + "flaxen_fern")],
                                                    "results": [g.res(IE + "hemp_fiber"), g.res(IE + "hemp_fiber", 1, 0.25)]})
    g.need(LM + "large_shulker_shell", LM + "infected_chorus_fruit")
    g.write("convergence:cutting/large_shulker_shell", {"type": "create:cutting", "processing_time": 100, "ingredients": [g.I(LM + "large_shulker_shell")],
                                                        "results": [g.res(MC + "shulker_shell", 4)]})
    g.write("convergence:splashing/infected_chorus_fruit", {"type": "create:splashing", "ingredients": [g.I(LM + "infected_chorus_fruit")],
                                                            "results": [g.res(MC + "chorus_fruit")]})
