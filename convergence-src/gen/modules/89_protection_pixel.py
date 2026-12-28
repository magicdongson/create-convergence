"""Protection Pixel: steam armor that sits on top of both tech mods. Create shapes it, Create Alloyed's steel armor is its lining,
Immersive Engineering's parts drive the best tier."""
import json
REQUIRES = ["create", "protection_pixel", "immersiveengineering", "alloyed"]
P, IE = "protection_pixel:", "immersiveengineering:"


def build(g):
    def swap(rid, old, new):
        """Replace one ingredient of a recipe wherever it appears, but never the result."""
        r = g.written.pop(P + rid, None) or g.orig(P + rid)
        if not new.startswith("#"):
            g.need(new)
        n = 0

        def walk(o):
            nonlocal n
            if isinstance(o, dict):
                if o.get("item") == old or o.get("tag") == old:
                    n += 1
                    return g.I(new)
                return {k: v if k in ("result", "results") else walk(v) for k, v in o.items()}
            return [walk(v) for v in o] if isinstance(o, list) else o
        r = walk(r)
        assert n, (rid, old)
        g.write(P + rid, r)

    # the mod ships this one with a tag from the old Forge, so it could not be made
    swap("bloodprisonerloot", "forge:ingots/brass", "#c:ingots/brass")
    # every suit starts from steel armor
    for h in ("bloodprisoner", "closed", "hammer", "hunter", "lancer", "nightdemon", "plague"):
        swap(h + "loot", "minecraft:iron_helmet", "alloyed:steel_helmet")
    swap("tosakihelmetloot", "minecraft:iron_helmet", "alloyed:steel_helmet")
    swap("chestplatelingingloot", "minecraft:iron_chestplate", "alloyed:steel_chestplate")
    swap("leggingsliningloot", "minecraft:iron_leggings", "alloyed:steel_leggings")
    # the alloy tier needs Immersive Engineering's best parts
    swap("alloyplate", "create:iron_sheet", "#c:plates/steel")
    swap("heatoverlockmechanismloot", "minecraft:diamond", IE + "component_electronic_adv")
    swap("magneticloot", "minecraft:netherite_scrap", IE + "electromagnet")
    swap("hrcsheetloot", "minecraft:gold_ingot", "#c:ingots/aluminum")
    swap("steamexoskeletonloot", "create:iron_sheet", "#c:plates/steel")
    # a full alloy suit takes five of these; seven rounds each asked for 35 Precision Mechanisms
    r = g.written.pop(P + "heatoverlockmechanismloot")
    r["loops"] = 3
    g.write(P + "heatoverlockmechanismloot", r)
    g.tag("item", "c:hidden_from_recipe_viewers", [P + "openmaneuveringwing"])  # the wing while it is open
    # coke burns hot enough to stretch the blaze rods
    g.need(P + "flarerod")
    g.write("convergence:mixing/flarerod_from_coke", {"type": "create:mixing", "heat_requirement": "heated",
            "ingredients": [g.I("minecraft:blaze_powder"), g.I("#c:coal_coke"), g.I("create:andesite_alloy")], "results": [g.res(P + "flarerod")]})
