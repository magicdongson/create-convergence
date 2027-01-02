"""Two molten metals in a heated Basin become their alloy.

Every alloy of the pack that a Mixer makes from two metals that can both be melted, with the same share of each metal, the
same heat and the same extras as with ingots: 100 mB is one ingot. The Firebox mod lets these run in the Basin by itself,
without a Mixer, in whichever order the metals were poured in (Alloying.java). A Mixer does them too. Each one is checked
against its ingot recipe here, so a changed ratio there stops the build."""
REQUIRES = ["create_wt", "create", "firebox", "alloygear"]
W, A = "create_wt:molten_", "alloygear:molten_"
METALS = [W + m for m in ("copper", "zinc", "brass", "gold", "iron", "netherite", "steel")] + [A + m for m in (
    "aeternium", "black_steel", "bostrox", "bronze", "cincinnasite", "constantan", "electrum", "levitite", "netherite_diamond", "netherite_emerald",
    "netherite_gold", "netherite_iron", "nimbusite", "silver", "terminite", "thallasium", "thaumium", "void_metal", "wolfram")]
# alloy: (ingot recipe, what each ingredient of it is when molten, molten alloy)
ALLOYS = {
    "brass": ("create:mixing/brass_ingot", {"#c:ingots/copper": W + "copper", "#c:ingots/zinc": W + "zinc"}, W + "brass"),
    "electrum": ("createaddition:mixing/electrum", {"#c:ingots/gold": W + "gold", "#c:ingots/silver": A + "silver"}, A + "electrum"),
    "bronze": ("alloyed:mixing/bronze_ingot_x3", {"minecraft:copper_ingot": W + "copper", "#c:ingots/zinc": W + "zinc"}, A + "bronze"),
    "aeternium": ("convergence:mixing/aeternium", {"betterend:terminite_ingot": A + "terminite", "#c:ingots/netherite": W + "netherite"}, A + "aeternium"),
    "netherite_iron": ("convergence:mixing/netherite_iron_ingot", {"#advancednetherite:ingot/upgrade_to_netherite_iron": W + "netherite", "#c:plates/iron": W + "iron"}, A + "netherite_iron"),
    "netherite_gold": ("convergence:mixing/netherite_gold_ingot", {"#advancednetherite:ingot/upgrade_to_netherite_gold": A + "netherite_iron", "#c:plates/gold": W + "gold"}, A + "netherite_gold"),
}


def build(g):
    g.tag("fluid", "firebox:molten_metals", METALS)
    for name, (source, molten, alloy) in ALLOYS.items():
        r = g.written.get(source) or g.orig(source)
        parts, extras = {}, []
        for i in r["ingredients"]:
            fluid = molten.get("#" + i["tag"] if "tag" in i else i["item"])
            if fluid: parts[fluid] = parts.get(fluid, 0) + 100
            else: extras.append(i)
        if sorted(parts) != sorted(molten.values()) or len(r["results"]) != 1:
            raise SystemExit(f"alloying: {source} changed: {parts}")
        n = r["results"][0].get("count", 1) * 100
        if max(*parts.values(), n) > 1000: raise SystemExit(f"alloying: {name} does not fit a Basin")
        out = {"type": "create:mixing", "ingredients": extras + [{"type": "fluid_stack", "fluid": f, "amount": a} for f, a in parts.items()],
               "results": [{"id": alloy, "amount": n}]}
        heat = r.get("heat_requirement")
        if heat: out["heat_requirement"] = heat
        g.write(f"convergence:alloying/{name}", out)
    # every metal that can be molten can become an ingot again
    poured = set()
    for rid in set(g.orig_index) | set(g.written):
        if "filling/" not in rid or "ingot" not in rid: continue
        r = g.written.get(rid) or g.orig(rid)
        if not r or not any("ingot_pattern" in str(i.get("item")) for i in r.get("ingredients", [])): continue
        mods = [c["modid"] for c in r.get("neoforge:conditions", []) if c.get("type") == "neoforge:mod_loaded"]
        if all(x == "minecraft" or g.has(x) for x in mods): poured |= {i["fluid"] for i in r["ingredients"] if "fluid" in i}
    lost = sorted(set(METALS) - poured)
    if lost: raise SystemExit(f"alloying: no ingot is cast from {', '.join(lost)}")
    print(f"  alloying: {len(ALLOYS)} alloys from molten metals")
