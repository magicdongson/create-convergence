"""The Upfall, Enchantment Industry, Ars Nouveau's Flavors & Delight, Farmer's Spell and Naturalist, joined to the rest."""
REQUIRES = ["create", "upfall", "create_enchantment_industry", "arsdelight", "farmers_spell", "naturalist", "aeronautics", "betterend", "irons_spellbooks", "ars_nouveau", "simulated"]
U, E, A, F, N = "upfall:", "create_enchantment_industry:", "arsdelight:", "farmers_spell:", "naturalist:"


def build(g):
    def proc(kind, name, inp, *out, **more):
        g.need(*[i for i in inp if not i.startswith("#")], *[o[0] for o in out])
        g.write(f"convergence:{kind}/{name}", {"type": f"create:{kind}", **more, "ingredients": [g.I(i) for i in inp], "results": [g.res(*o) for o in out]})

    # ---- The Upfall: Levitite, Gyroscopic Mechanisms and Aeternium open the way, Create works its ores
    r = g.orig(U + "skyward_key")
    assert r["pattern"][2].strip() == "F", r["pattern"]
    r["pattern"][2] = " L "
    r["key"]["L"] = g.I("aeronautics:levitite")
    assert r["pattern"][1] == "FEF", r["pattern"]
    r["pattern"][1] = "GEG"
    r["key"]["G"] = g.I("simulated:gyroscopic_mechanism")
    g.write(U + "skyward_key", r)
    g.replace_key(U + "halo_frame", "N", "betterend:aeternium_ingot")
    xp = ("create:experience_nugget", 1, 0.75)
    for ore, out, n, rock in (("nimbusite_ore", "raw_nimbusite", 1, "cobbled_pearlstone"), ("duskslate_nimbusite_ore", "raw_nimbusite", 1, "cobbled_duskslate"),
                              ("levitite_ore", "levitite_shard", 2, "cobbled_duskslate"), ("kairite_ore", "kairite_dust", 6, "cobbled_rustslate")):
        proc("crushing", "upfall_" + ore, [U + ore], (U + out, n), (U + out, 1, 0.75), xp, (U + rock, 1, 0.125), processing_time=350)
    for ore, out, n in (("coal", "minecraft:coal", 1), ("iron", "create:crushed_raw_iron", 1), ("diamond", "minecraft:diamond", 1)):
        for rock in ("pearlstone", "rustslate"):
            proc("crushing", f"upfall_{rock}_{ore}", [f"{U}{rock}_{ore}_ore"], (out, n), (out, 1, 0.75), xp, (f"{U}cobbled_{rock}", 1, 0.125), processing_time=300)
    # one shard and one ingot cheaper than by hand
    proc("mixing", "sky_levitite", [U + "levitite_shard"] * 3 + [U + "nimbusite_ingot"] * 3, (U + "levitite_ingot",), heat_requirement="superheated")
    proc("mixing", "levitite_from_sky_shard", [U + "levitite_shard"] + ["aeronautics:end_stone_powder"] * 4, ("aeronautics:levitite", 2), heat_requirement="heated")
    for shard in ("lumen_shard",):
        g.need(U + shard)
        g.write("convergence:imbuement/source_gem_from_lumen_shard", {"type": "ars_nouveau:imbuement", "input": g.I(U + shard),
                "output": {"count": 1, "id": "ars_nouveau:source_gem"}, "pedestalItems": [], "source": 250})
    # two different Levitites: the crystal that lifts airships, and the metal from the sky
    lang = {f"item.upfall.levitite_{p}": "Sky Levitite " + t for p, t in dict(axe="Axe", boots="Boots", chestplate="Chestplate", helmet="Helmet", hoe="Hoe", ingot="Ingot",
            leggings="Leggings", pickaxe="Pickaxe", shard="Shard", shovel="Shovel", sword="Sword").items()}
    lang |= {"block.upfall.levitite_block": "Block of Sky Levitite", "block.upfall.levitite_ore": "Sky Levitite Ore", "upgrade.upfall.levitite_upgrade": "Sky Levitite Upgrade",
             "item.upfall.smithing_template.levitite_upgrade.additions_slot_description": "Add Sky Levitite Ingot",
             "item.upfall.smithing_template.levitite_upgrade.ingredients": "Sky Levitite Ingot",
             "message.upfall.incantation.no_piece": "Place a Sky Levitite piece on the Quantum Pedestal first"}
    g.lang("upfall", lang)

    # ---- Enchantment Industry: Iron's tables sit inside its machines
    g.replace_key(E + "crafting/printer", "=", "irons_spellbooks:inscription_table")
    r = g.orig(E + "smithing/blaze_forger")
    r["addition"] = g.I("irons_spellbooks:arcane_anvil")
    g.write(E + "smithing/blaze_forger", r)

    # the mod can only copy this template, never make the first one (config/create_dragons_plus-common.toml switches it on)
    g.need("create_dragons_plus:blaze_upgrade_smithing_template")
    g.write("convergence:mechanical_crafting/blaze_upgrade", g.mech(["BSB", "BNB", "BBB"], {"B": "minecraft:blaze_rod", "S": "create:sturdy_sheet", "N": "minecraft:netherrack"},
            "create_dragons_plus:blaze_upgrade_smithing_template"))

    # ---- Ars Nouveau's Flavors & Delight
    for part in ("horn", "spike"):
        proc("milling", f"wilden_{part}", [f"ars_nouveau:wilden_{part}"], (f"{A}wilden_{part}_powder", 2), processing_time=100)
    r = g.orig(A + "enchanters_knife")
    r["sourceCost"] = 2000
    g.write(A + "enchanters_knife", r)

    # ---- Farmer's Spell: its four bottle-filling recipes name an ingredient type that does not exist
    for drink in ("amethyst_tequila", "catacombs_wine", "ice_venom_wine", "original_nectar"):
        rid = f"{F}create_compat/create_fill_{drink}"
        r = g.orig(rid)
        assert r["ingredients"][1]["type"] == "neoforge:fluid", rid
        r["ingredients"][1]["type"] = "neoforge:single"
        g.write(rid, r)
    proc("mixing", "amethyst_sugar", [F + "amethyst_beetroot"] * 3 + ["minecraft:glass_bottle"], (F + "amethyst_sugar",), heat_requirement="heated")

    # otherwise only a 2% drop from grass cut with a Harvest Sickle
    proc("deploying", "amethyst_beetroot_seeds", ["minecraft:beetroot_seeds", "minecraft:amethyst_shard"], (F + "amethyst_beetroot_seeds",))

    # ---- Naturalist: nothing an animal drops is a dead end
    proc("splashing", "hide", [N + "hide"], ("minecraft:leather",))
    proc("milling", "antler", [N + "antler"], ("minecraft:bone_meal", 4), ("minecraft:bone_meal", 2, 0.5), processing_time=100)
    proc("milling", "tooth", [N + "tooth"], ("minecraft:bone_meal", 2), processing_time=80)
    proc("milling", "snail_shell", [N + "snail_shell"], ("minecraft:bone_meal", 1), ("minecraft:slime_ball", 1, 0.25), processing_time=80)
    proc("mixing", "fat_candle", [N + "fat", "minecraft:string"], ("minecraft:candle", 2), heat_requirement="heated")
    proc("mixing", "glow_ink", [N + "glow_goop", "minecraft:ink_sac"], ("minecraft:glow_ink_sac",))
    g.need(N + "scorpion_poison_gland", N + "fur")
    g.tag("item", "irons_spellbooks:nature_focus", [N + "scorpion_poison_gland"])
    for piece in ("helmet", "chestplate", "leggings", "boots"):
        r = g.orig(f"legendarysurvivaloverhaul:snow_{piece}")
        r["key"] = {k: (g.I(N + "fur") if v.get("tag") == "minecraft:wool" else g.I(N + "hide")) for k, v in r["key"].items()}
        g.write(f"convergence:snow_{piece}_from_fur", r)
    # Better Horses: cart wheels turn on a shaft, canisters are pressed copper
    if g.has("icys_better_horses"):
        r = g.orig("icys-better-horses:wheel")
        assert r["pattern"][1] == "SPS", r["pattern"]
        r["pattern"][1] = "SHS"
        r["key"]["H"] = g.I("create:shaft")
        g.write("icys-better-horses:wheel", r)
        g.replace_key("icys-better-horses:canister", "C", "#c:plates/copper")
    # cooking pots and boards take the new meats
    red, bird = ["bushmeat", "venison", "mammoth_meat"], ["drumstick", "duck"]
    g.tag("item", "c:foods/raw_beef", [N + i for i in red] + [U + "raw_skygrazer_meat"])
    g.tag("item", "c:foods/cooked_beef", [f"{N}cooked_{i}" for i in red] + [U + "cooked_skygrazer_meat"])
    g.tag("item", "c:foods/raw_chicken", [N + i for i in bird])
    g.tag("item", "c:foods/cooked_chicken", [f"{N}cooked_{i}" for i in bird])
