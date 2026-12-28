"""What one age makes goes into the next: casings, parts and boss items that take something of the age they belong to.
Runs last of the recipe modules, so it changes a recipe as the earlier ones left it."""
import json, os
REQUIRES = ["create", "create_wizardry", "irons_spellbooks", "aeronautics", "simulated", "legendary_monsters", "undead_revamp2", "cgs", "upfall", "createaddition",
            "thaumaturge", "create_thaumaturgy", "occultism", "cataclysm", "create_enchantment_industry", "alloyed", "immersiveengineering", "alloygear"]
BRASS, ARCANE = "create:brass_casing", "create_wizardry:arcane_casing"


def swap(g, rid, old, new, times):
    """Replace an ingredient in the recipe as it stands now. Stops the build when it is not there as often as expected."""
    r = g.written.pop(rid, None) or g.orig(rid)
    if not new.startswith("#"):
        g.need(new)
    was, n = g.I(old), 0

    def walk(o):
        nonlocal n
        if isinstance(o, dict):
            if all(o.get(k) == v for k, v in was.items()):
                n += 1
                return g.I(new)
            return {k: v if k in ("result", "results", "neoforge:conditions") else walk(v) for k, v in o.items()}
        return [walk(v) for v in o] if isinstance(o, list) else o
    r = walk(r)
    if n != times:
        raise SystemExit(f"{rid}: {old} found {n} times, expected {times}")
    r.pop("neoforge:conditions", None) if rid.startswith("convergence:") else None  # write() adds them anew
    g.write(rid, r)


def build(g):
    # ---- andesite, brass, arcane: the casing grows with the player, and carries mithril's age into the sky
    for rid in ("arcane_casing", "deploying/arcane_casing", "item_application/arcane_casing"):
        swap(g, "create_wizardry:" + rid, "minecraft:lapis_block", BRASS, 1)
    for rid in ("aeronautics:gyroscopic_propeller_bearing", "aeronautics:smart_propeller", "simulated:gimbal_sensor"):
        swap(g, rid, BRASS, ARCANE, 1)

    # ---- signature parts get a second use, one or two ages later
    swap(g, "legendary_monsters:annihilator_upgrade", "minecraft:end_stone", "aeronautics:levitite", 1)
    swap(g, "undead_revamp2:clogup", "minecraft:gold_block", "undead_revamp2:bostroxingot", 1)
    swap(g, "upfall:updraft_compass", "minecraft:compass", "simulated:gimbal_sensor", 1)
    r = g.written.pop("cgs:mechanical_crafting/launcher")  # the gatling has a Precision Mechanism, so the launcher gets two
    assert r["pattern"] == ["APLLPA", "ICCCCI", "WAWWA ", " WW   "] and "M" not in r["key"], r["pattern"]
    r["pattern"][2] = "WMWWM "
    r["key"]["M"] = g.I("create:precision_mechanism")
    g.write("cgs:mechanical_crafting/launcher", r)

    # ---- machine work
    # four bottles are the 1000 mB of an Energized Core, so a core costs 800,000 FE this way
    g.write("convergence:charging/lightning_bottle", {"type": "createaddition:charging", "energy": 200000, "max_charge_rate": 2000,
            "ingredients": [g.I("minecraft:glass_bottle")], "results": [g.res("irons_spellbooks:lightning_bottle")]})
    swap(g, "irons_spellbooks:filling/arcane_ingot", "#c:ingots", "#irons_spellbooks:arcane_ingot_base", 1)
    # the mod's own tag also lists the filled buckets, and the spout ate them
    sheets = ["create:iron_sheet", "create:golden_sheet", "create:copper_sheet", "create:sturdy_sheet", "create:brass_sheet"]
    g.need(*sheets)
    g.tag("item", "convergence:arcane_sheet_base", sheets)
    swap(g, "create_wizardry:filling/arcane_sheet", "#create_wizardry:create_wizardry_buckets", "#convergence:arcane_sheet_base", 1)
    g.orig("create_thaumaturgy:arcane_workbench/mechanism_complex_from_precision_mechanism")  # the way that stays
    g.disable("thaumaturge:arcane_workbench/mechanism_complex")
    swap(g, "occultism:spirit_trade/gambler_iesnium", "#c:gems", "#c:gems/diamond", 1)

    # ---- two eyes are keys: the sacrifice that calls the Leviathan and the ashes that wake Ignis
    for rid in ("cataclysm:abyssal_sacrifice", "cataclysm:abyssal_sacrifice2"):
        swap(g, rid, "minecraft:iron_block", "cataclysm:abyss_eye", 1)
    r = g.orig("cataclysm:burning_ashes")
    assert r["pattern"] == ["##", "##"], r["pattern"]
    r["pattern"] = ["##", "#E"]
    r["key"]["E"] = g.I("cataclysm:flame_eye")
    g.write("cataclysm:burning_ashes", r)
    rel = "data/cataclysm/loot_table/entities/ignited_revenant.json"
    assert not os.path.exists(os.path.join(g.out, rel)), rel
    g.file(rel, {"type": "minecraft:entity", "pools": [{"name": "ignited_revenant", "rolls": 1, "entries": [{"type": "minecraft:item", "name": "cataclysm:dying_ember", "weight": 1}]}]})

    # ---- one level above the limit comes with the first boss of the gauntlet
    CEI = "create_enchantment_industry:"
    g.need(CEI + "super_enchanting_template", CEI + "super_experience_block", "cataclysm:witherite_ingot")
    g.disable(CEI + "pressing/super_enchanting_template")
    g.write("convergence:deploying/super_enchanting_template", {"type": "create:deploying",
            "ingredients": [g.I(CEI + "super_experience_block"), g.I("cataclysm:witherite_ingot")], "results": [g.res(CEI + "super_enchanting_template")]})

    # ---- bronze is a metal of the first machines: no Blaze Burner
    for rid in ("alloyed:mixing/bronze_ingot", "alloyed:mixing/bronze_ingot_x3"):
        r = g.orig(rid)
        assert r.pop("heat_requirement") == "heated", rid
        g.write(rid, r)

    # ---- one steel gear set: Create Alloyed's. Pieces that exist keep working and can still be smelted down
    IE, AL = "immersiveengineering:", "alloyed:steel_"
    pairs = {IE + "armor_steel_" + p: AL + p for p in ("helmet", "chestplate", "leggings", "boots")}
    pairs.update({IE + t + "_steel": AL + t for t in ("sword", "axe", "pickaxe", "shovel", "hoe")})
    g.need(*pairs, *pairs.values())
    for old in pairs:
        g.disable(IE + "crafting/" + old.split(":")[1])
    # whatever asks for a piece of the set that is gone takes the one that stays
    RES = ("result", "results", "neoforge:conditions")
    for rid in sorted({*g.orig_index, *g.written}):
        r = g.written[rid] if rid in g.written else None
        if r is None and rid in g.written or r is None and not any(p.encode() in g.orig_index[rid] for p in pairs):
            continue
        r = r or g.orig(rid)
        if r["type"] in ("minecraft:smelting", "minecraft:blasting"):
            continue
        need = json.dumps({k: v for k, v in r.items() if k not in RES})
        for old, new in pairs.items():
            if f'"{old}"' in need:
                swap(g, rid, old, new, need.count(f'"{old}"'))
    g.tag("item", "c:hidden_from_recipe_viewers", sorted(pairs))

    # ---- W8: a use outside their own mod for two finds of the last worlds
    g.need("upfall:kairite_gear", "create:rotation_speed_controller", "create:brass_casing", "betterend:dragon_bone_block", "betterend:ender_dust")
    g.write("convergence:crafting/speed_controller_from_kairite", g.shaped(["G", "C"], {"G": "upfall:kairite_gear", "C": "create:brass_casing"}, "create:rotation_speed_controller"))
    # 7.5 bone meal at most: the bone block that goes into dragon bone is worth nine
    g.write("convergence:crushing/dragon_bone_block", {"type": "create:crushing", "processing_time": 250, "ingredients": [g.I("betterend:dragon_bone_block")],
            "results": [g.res("minecraft:bone_meal", 6), g.res("minecraft:bone_meal", 3, .5), g.res("betterend:ender_dust", 1, .25)]})
