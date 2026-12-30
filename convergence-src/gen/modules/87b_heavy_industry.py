"""What Immersive Engineering is good for in this pack: a second way to make Create's parts, in bulk and without shafts, and
jobs for its machines on the ores, crops and metals of the other mods. Everything Create makes can still be made with Create."""
REQUIRES = ["create", "createaddition", "immersiveengineering"]
IE, CR, CA, CV = "immersiveengineering:", "create:", "createaddition:", "convergence:"
BLUEPRINT = "create_parts"   # the category's name is in the language file below


def many(g, x, n):
    return g.I(x) if n == 1 else {"basePredicate": g.I(x), "count": n}


def build(g):
    def blueprint(name, inputs, result, count=1):
        g.need(result, *[x for x, _ in inputs if not x.startswith("#")])
        g.write(f"{CV}blueprint/{name}", {"type": IE + "blueprint", "category": BLUEPRINT, "inputs": [many(g, x, n) for x, n in inputs],
                "result": {"count": count, "id": result}})

    # ---- a blueprint for Create's parts: the Engineer's Workbench makes one at a time, the Automated one by itself
    blueprint("electron_tube", [(CR + "polished_rose_quartz", 1), ("#c:plates/iron", 1), ("#c:wires/copper", 2)], CR + "electron_tube", 2)
    blueprint("precision_mechanism", [("#c:plates/gold", 1), (IE + "component_steel", 1), (CR + "cogwheel", 3), (CR + "large_cogwheel", 2)] + ([("subterrous:wolfram_nugget", 3)] if g.has("subterrous") else []), CR + "precision_mechanism")
    blueprint("factory_gauge", [(CR + "stock_link", 1), (IE + "component_electronic", 1)], CR + "factory_gauge", 2)
    if g.has("brassterminal"):
        blueprint("storage_link", [("#c:plates/brass", 4), (CR + "andesite_casing", 1), (IE + "circuit_board", 1)], "brassterminal:storage_link", 8)
        if "brassterminal:storage_pipe" in g.items:   # brassterminal from before the pipes does not have it
            blueprint("storage_pipe", [("#c:plates/brass", 2), ("minecraft:green_stained_glass_pane", 1), (IE + "circuit_board", 1)], "brassterminal:storage_pipe", 8)
    r = g.orig(IE + "crafting/blueprint_components")
    r["key"].update({"j": g.I("#c:plates/brass"), "k": g.I(CR + "electron_tube"), "l": g.I("#c:ingots/steel")})
    r["result"]["components"] = {IE + "blueprint": BLUEPRINT}
    g.write(CV + "blueprint_create_parts", r)
    g.lang("immersiveengineering", {f"desc.immersiveengineering.info.blueprint.{BLUEPRINT}": "Create Parts"})

    # ---- kilns and presses
    for metal in ("iron", "zinc"):   # a mixer gets nine from as much metal
        g.write(f"{CV}alloy_smelter/andesite_alloy_from_{metal}", {"type": IE + "alloy", "input0": many(g, "minecraft:andesite", 8), "input1": g.I("#c:ingots/" + metal),
                "result": {"count": 10, "id": CR + "andesite_alloy"}})
    for mod, ingot, plate in (("thaumaturge", "#c:ingots/thaumium", "thaumaturge:plate_thaumium"), ("thaumaturge", "#c:ingots/void_metal", "thaumaturge:plate_void"),
                              ("create_wizardry", "irons_spellbooks:arcane_ingot", "create_wizardry:arcane_sheet")):
        if g.has(mod):
            g.need(plate)
            g.write(f"{CV}metal_press/{plate.split(':')[1]}", {"type": IE + "metal_press", "energy": 2400, "input": g.I(ingot), "mold": IE + "mold_plate", "result": {"id": plate}})

    # ---- parts in bulk from steel, treated wood, hemp and duroplast
    def bulk(name, pattern, key, result, count):
        g.need(result, *[v for v in key.values() if not v.startswith("#")])
        g.write(f"{CV}industry/{name}", g.shaped(pattern, key, result, count))
    bulk("track", ["RRR", "WWW"], {"R": "#c:rods/steel", "W": IE + "slab_treated_wood_horizontal"}, CR + "track", 12)
    bulk("belt_connector", ["FPF"], {"F": IE + "hemp_fabric", "P": "#c:plates/plastic"}, CR + "belt_connector", 6)
    bulk("item_vault", ["P", "C", "P"], {"P": "#c:plates/steel", "C": "#c:barrels/wooden"}, CR + "item_vault", 3)
    bulk("fluid_tank", [" P ", "PCP", " P "], {"P": "#c:plates/copper", "C": IE + "metal_barrel"}, CR + "fluid_tank", 4)
    if g.has("aeronautics"):
        bulk("envelope", ["FS", "SF"], {"F": IE + "hemp_fabric", "S": "#c:rods/treated_wood"}, "aeronautics:white_envelope", 8)

    # ---- oil and alcohol from this pack's farms
    def squeeze(name, item, oil):
        g.need(item)
        g.write(f"{CV}squeezer/{name}", {"type": IE + "squeezer", "energy": 6400, "input": g.I(item), "fluid": {"amount": oil, "id": IE + "plantoil"}})

    def ferment(name, item, alcohol):
        g.need(item)
        g.write(f"{CV}fermenter/{name}", {"type": IE + "fermenter", "energy": 6400, "input": g.I(item), "fluid": {"amount": alcohol, "id": IE + "ethanol"}})
    if g.has("wildorchard"):
        for i, oil in (("olive_pit", 60), ("apple_seeds", 40), ("pear_seeds", 40), ("orange_seeds", 40), ("lemon_seeds", 40), ("cherry_pit", 40), ("plum_pit", 40), ("coffee_beans", 60)):
            squeeze(i, "wildorchard:" + i, oil)
        for i in ("cherries", "orange", "pear", "plum"):
            ferment(i, "wildorchard:" + i, 80)
    if g.has("kaleidoscope_cookery"):
        for i in ("chili_seed", "lettuce_seed", "tomato_seed"):
            squeeze(i, "kaleidoscope_cookery:" + i, 60)
        ferment("rice", "kaleidoscope_cookery:rice", 60)
    if g.has("betterend"):
        ferment("blossom_berry", "betterend:blossom_berry", 80)
        ferment("shadow_berry", "betterend:shadow_berry_raw", 80)
    ferment("chorus_fruit", "minecraft:chorus_fruit", 100)

    # ---- strengthened biodiesel burns hot enough for a superheated Blaze Burner
    r = g.orig(CA + "liquid_burning/biofuel")
    r["ingredients"][0]["tag"] = "c:high_power_biodiesel"
    r["superheated"] = True
    g.write(CV + "liquid_burning/high_power_biodiesel", r)

    # ---- veins for the Excavator in every dimension
    def vein(name, title, biomes, weight, fail, spoil, *ores):
        ores = [(i, c) for i, c in ores if i.startswith("minecraft:") or g.has(i.split(":")[0])]
        g.need(*[i for i, _ in ores])
        g.write(f"{CV}mineral/{name}", {"type": IE + "mineral_mix", "biome_predicates": [[biomes]], "fail_chance": fail, "weight": weight, "sample_background": spoil,
                "ores": [{"chance": c, "output": {"id": i}} for i, c in ores], "spoils": [{"chance": 1.0, "output": {"id": spoil}}]})
        g.lang("immersiveengineering", {f"desc.immersiveengineering.info.mineral.{name}": title})
    if g.has("thaumaturge"):
        vein("crystal_seam", "Crystal Seam", "minecraft:is_overworld", 10, 0.2, "minecraft:cobblestone", ("thaumaturge:ore_quartz", 0.45), ("thaumaturge:ore_cinnabar", 0.45), ("minecraft:amethyst_shard", 0.1))
    if g.has("subterrous"):
        vein("wolfram_lode", "Wolfram Lode", "minecraft:is_overworld", 10, 0.25, "minecraft:cobbled_deepslate", ("subterrous:deepslate_wolfram_ore", 0.5), ("minecraft:deepslate_iron_ore", 0.5))
    if g.has("betternether"):
        vein("cincinnasite", "Cincinnasite", "minecraft:is_nether", 12, 0.15, "minecraft:netherrack", ("betternether:cincinnasite_ore", 0.5), ("betternether:nether_redstone_ore", 0.2),
             ("betternether:nether_lapis_ore", 0.2), ("betternether:nether_ruby_ore", 0.1))
    if g.has("betterend"):
        vein("thallasium", "Thallasium", "minecraft:is_end", 20, 0.15, "minecraft:end_stone", ("betterend:thallasium_ore", 0.6), ("betterend:ender_ore", 0.25), ("betterend:amber_ore", 0.15))
