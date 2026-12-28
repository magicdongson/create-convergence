"""Immersive Engineering and Create as one tech tree: Create moves things and makes the power, Immersive Engineering does
the heavy industry (steel, big ore machines, high voltage). Each metal part exists once, and both sides need the other."""
import json, re
REQUIRES = ["create", "createaddition", "immersiveengineering", "subterrous", "irons_spellbooks", "irons_artifice", "ec_ad", "thaumaturge"]
IE, CA = "immersiveengineering:", "createaddition:"
METALS = ("iron", "copper", "gold", "zinc", "silver", "lead", "nickel", "aluminum", "uranium")  # Create has a crushed ore for each


def build(g):
    hide = []

    def change(rid, new, pattern=None, count=None):
        """Swap key letters (and pattern rows) of an Immersive Engineering recipe."""
        r = g.orig(IE + "crafting/" + rid)
        for k, v in new.items():
            if not v.startswith("#"):
                g.need(v)
            assert pattern or k in r["key"], (rid, k)
            r["key"][k] = g.I(v)
        if pattern:
            r["pattern"] = pattern
        if count:
            r["result"]["count"] = count
        g.write(IE + "crafting/" + rid, r)

    def drop(*rids, items=()):
        for rid in rids:
            g.disable(IE + rid)
        for i in items:
            g.need(IE + i)
        hide.extend(IE + i for i in items)

    # ---- one of each metal part: Create's sheets, Crafts & Additions' electrum, rods and wires
    for tag, gone in {"plates/iron": "plate_iron", "plates/copper": "plate_copper", "plates/gold": "plate_gold", "plates/electrum": "plate_electrum",
                      "nuggets/copper": "nugget_copper", "nuggets/electrum": "nugget_electrum", "ingots/electrum": "ingot_electrum",
                      "storage_blocks/electrum": "storage_electrum", "wires/copper": "wire_copper", "wires/electrum": "wire_electrum", "rods/iron": "stick_iron"}.items():
        g.untag("item", "c:" + tag, [IE + gone])
        hide.append(IE + gone)
    hide.append(IE + "slab_storage_electrum")
    drop(*["crafting/" + r for r in ("copper_ingot_to_nugget_copper", "nugget_copper_to_copper_ingot", "ingot_electrum_to_nugget_electrum", "nugget_electrum_to_ingot_electrum",
                                     "ingot_electrum_to_storage_electrum", "storage_electrum_to_ingot_electrum", "storage_electrum_to_slab", "storage_electrum_from_slab", "stick_iron")])
    for rid in ("smelting/ingot_electrum_from_dust", "smelting/ingot_electrum_from_dust_from_blasting"):
        r = g.orig(IE + rid)
        r["result"]["id"] = CA + "electrum_ingot"
        g.write(IE + rid, r)
    change("toolupgrade_revolver_electro", {"w": "#c:wires/copper"})
    for rid in ("pressing/compat/immersiveengineering/plate_electrum", "cutting/compat/immersiveengineering/wire_copper", "cutting/compat/immersiveengineering/wire_electrum"):
        g.disable("create:" + rid)  # the Mechanical Press and Rolling Mill already make these
    # sheets come from a Mechanical Press and wires from a Rolling Mill, until there is a Metal Press
    for rid in sorted(g.orig_index):
        if re.fullmatch(IE + r"crafting/(plate_\w+_hammering|wire_\w+)", rid):
            g.disable(rid)

    # ---- Create turns the generators and moves the goods
    drop("crafting/dynamo", "crafting/watermill", "crafting/waterwheel_segment", "crafting/windmill", "crafting/windmill_blade", "crafting/windmill_sail",
         items=("dynamo", "watermill", "waterwheel_segment", "windmill", "windmill_blade", "windmill_sail"))
    for kind in ("dropper", "extract", "splitter", "vertical"):
        drop(f"crafting/conveyor_{kind}", f"crafting/conveyor_{kind}_covered", items=(f"conveyor_{kind}",))
    drop("crafting/conveyor_basic_covered", "crafting/conveyor_redstone", items=("conveyor_redstone",))
    drop(*["crafting/chute_" + m for m in ("aluminum", "copper", "iron", "steel")], items=["chute_" + m for m in ("aluminum", "copper", "iron", "steel")])
    hide += [i for i in sorted(g.items) if i.startswith(IE + "chute_colored_")]
    for rid in sorted(g.orig_index):
        if rid.startswith(IE) and "chute_colored" in json.dumps(json.loads(g.orig_index[rid]).get("result", "")) and rid not in g.written:
            g.disable(rid)
    drop("crafting/sorter", "crafting/item_batcher", "crafting/fluid_sorter", items=("sorter", "item_batcher", "fluid_sorter"))
    # farms belong to Create, wings to Archie's and the End, coils and barbed wire to Crafts & Additions
    drop("crafting/cloche", "crafting/glider", "crafting/tesla_coil", "crafting/razor_wire", items=("cloche", "glider", "tesla_coil", "razor_wire"))
    for rid in sorted(g.orig_index):
        if rid.startswith(IE + "cloche/") or "/immersiveengineering/cloche/" in rid:
            g.disable(rid)
    drop("blueprint/banner_windmill", items=("bannerpattern_windmill",))

    # ---- the machines are built from Create parts
    change("conveyor_basic", {"l": "create:belt_connector"})
    change("fluid_pipe", {"p": "#c:plates/iron", "c": "create:fluid_pipe"}, ["ppp", "ccc", "ppp"])
    change("fluid_pump", {"c": "create:mechanical_pump"})
    change("component_iron", {"c": "create:cogwheel"})
    change("component_steel", {"c": "#c:ingots/brass"})
    change("light_engineering", {"c": "create:andesite_casing"})
    change("rs_engineering", {"c": "create:electron_tube"})
    change("generator", {"g": CA + "alternator"})
    change("drill", {"c": "create:mechanical_drill"})
    change("railgun", {"p": "irons_spellbooks:energized_core"})
    for rid, old, new in (("component_iron", "c:ingots/copper", "create:cogwheel"), ("component_steel", "c:ingots/copper", "#c:ingots/brass"),
                          ("electron_tube", "c:dusts/redstone", "create:polished_rose_quartz"), ("component_electronic", "c:gems/quartz", "create:electron_tube")):
        r = g.orig(f"{IE}blueprint/{rid}")
        at = [i for i, x in enumerate(r["inputs"]) if x.get("tag") == old]
        assert len(at) == 1, rid
        r["inputs"][at[0]] = g.I(new)
        g.write(f"{IE}blueprint/{rid}", r)

    # ---- and Create's big machines, the guns and the power bank need steel
    g.need(IE + "plate_steel", IE + "ingot_steel")
    g.replace_key("create:crafting/kinetics/steam_engine", "P", "#c:plates/steel")
    g.written.pop(CA + "crafting/modular_accumulator", None)  # 80_machine_routing moved both of these to the Mechanical Crafter
    g.written.pop("irons_artifice:clockwork_rifle", None)
    r = g.orig(CA + "crafting/modular_accumulator")
    r["pattern"] = ["SRS", "CBC", "SWS"]
    r["key"]["S"] = g.I("#c:plates/steel")
    g.write(CA + "crafting/modular_accumulator", g.mechify(r))
    r = g.orig("irons_artifice:clockwork_rifle")
    r["pattern"] = ["IS ", "SHR", " LM"]
    r["key"]["S"] = g.I("#c:ingots/steel")
    assert r["key"]["R"] == {"item": "minecraft:repeater"}, r["key"]
    r["key"]["R"] = g.I("create:electron_tube")
    g.write("irons_artifice:clockwork_rifle", g.mechify(r))

    # ---- one ore line: the big Crusher gives Create's crushed ore, which can be washed or smelted anywhere
    def crusher(name, inp, results, energy=6000):
        """The same yields as a Crushing Wheel recipe, for the electric Crusher."""
        main = next(x for x in results if x.get("chance", 1) == 1)
        g.write(name, {"type": IE + "crusher", "energy": energy, "input": inp, "result": {"count": main.get("count", 1), "id": main["id"]},
                       "secondaries": [{"chance": x.get("chance", 1), "output": {"count": x.get("count", 1), "id": x["id"]}}
                                       for x in results if x is not main and x["id"] != "create:experience_nugget"]})
    for m in METALS:
        crushed = "create:crushed_raw_" + m
        g.need(crushed)
        for rid, n in ((f"ore_{m}", 8 if m == "copper" else 3), (f"raw_ore_{m}", 1), (f"raw_block_{m}", 12)):
            r = g.orig(f"{IE}crusher/{rid}")
            r["result"] = {"count": n, "id": crushed}
            r.pop("neoforge:conditions", None)  # it asked for a dust of the metal, and zinc has none here
            r["secondaries"] = [x for x in r.get("secondaries", []) if "platinum" not in json.dumps(x)]
            for x in r.get("secondaries", []):
                if x["output"].get("tag") == "c:dusts/" + m:
                    x["output"] = {"count": 1, "id": crushed}
            g.write(f"{IE}crusher/{rid}", r)
        r = g.orig(f"{IE}arcfurnace/raw_ore_{m}")
        r["input"] = {"item": crushed}
        r.pop("secondaries", None)
        r.pop("neoforge:conditions", None)
        r["slag"] = {"tag": "c:slag"}
        g.write(f"convergence:arc_furnace/crushed_{m}", r)
    # wolfram has no crushed form here, and this pack's other ores had no electric route at all
    done = 0
    for rid, r in list(g.written.items()):
        if not r or r.get("type") != "create:crushing" or not re.search(r"_ore(_|$)|ore_|raw_|_ores?$", rid) or "chert" in rid:
            continue
        name = rid.replace(":crushing/", ":ie_crusher/").split(":")[1]
        main = next(x for x in r["results"] if x.get("chance", 1) == 1)
        crusher("convergence:" + name, r["ingredients"][0], r["results"] + [{"id": main["id"], "chance": 0.5}])  # half a one more than the wheels
        done += 1
    assert done > 15, done
    for i in ("tungsten",):
        for kind in ("ore_", "raw_ore_", "raw_block_"):
            g.disable(f"{IE}crusher/{kind}{i}")

    for ore, n in (("diamond", 3), ("emerald", 3), ("lapis", 13), ("redstone", 8)):  # never worse than the wheels
        r = g.orig(f"{IE}crusher/ore_{ore}")
        r["result"]["count"] = n
        g.write(f"{IE}crusher/ore_{ore}", r)

    # these ores have a crusher recipe of their own, so the general one leaves them out
    for ore, own in (("gold", ["minecraft:nether_gold_ore"]), ("quartz", ["thaumaturge:ore_quartz", "thaumaturge:deepslate_ore_quartz"])):
        own = [i for i in own if i.startswith("minecraft:") or i in g.items]
        if not own:
            continue
        rid = f"{IE}crusher/ore_{ore}"
        r = g.written.pop(rid, None) or g.orig(rid)
        assert r["input"] == {"tag": "c:ores/" + ore}, r["input"]
        r["input"] = {"type": "neoforge:difference", "base": r["input"], "subtracted": [g.I(i) for i in own]}
        g.write(rid, r)

    # ---- fuels: either mod's bio fuel works in the other's machines
    g.tag("fluid", "c:ethanol", [CA + "bioethanol", CA + "flowing_bioethanol"])

    # ---- the Excavator can strike this pack's own treasure
    def vein(name, title, weight, fail, *ores):
        g.need(*[o[0] for o in ores])
        g.write("convergence:mineral/" + name, {"type": IE + "mineral_mix", "biome_predicates": [["minecraft:is_overworld"]], "fail_chance": fail, "weight": weight,
                "ores": [{"chance": c, "output": {"id": i}} for i, c in ores],
                "spoils": [{"chance": 0.5, "output": {"id": "minecraft:cobblestone"}}, {"chance": 0.5, "output": {"id": "minecraft:gravel"}}]})
        g.lang("immersiveengineering", {f"desc.immersiveengineering.info.mineral.{name}": title})
    vein("fossil_amber", "Fossil Amber", 12, 0.2, ("ec_ad:amber_ore", 0.5), ("thaumaturge:ore_amber", 0.3), ("minecraft:coal_ore", 0.2))
    vein("deep_mithril", "Deep Mithril", 5, 0.4, ("irons_spellbooks:deepslate_mithril_ore", 0.3), ("minecraft:deepslate_gold_ore", 0.4), ("minecraft:deepslate_iron_ore", 0.3))

    # two different tubes, two different workbenches
    g.lang("immersiveengineering", {"item.immersiveengineering.electron_tube": "Vacuum Tube", "block.immersiveengineering.fluid_pipe": "Heavy Fluid Pipe",
           "block.immersiveengineering.pipe_valve": "Heavy Pipe Valve", "block.immersiveengineering.hatch": "Engineer's Item Hatch",
           "block.immersiveengineering.lantern": "Engineer's Lantern", "block.immersiveengineering.turntable": "Engineer's Turntable",
           "block.immersiveengineering.lightning_rod": "Engineer's Lightning Rod", "block.immersiveengineering.silo": "Engineer's Item Silo", "block.immersiveengineering.tank": "Engineer's Fluid Tank"})
    if g.has("natures_spirit"):  # Occultism's ritual chalk has the same colour names
        g.lang("natures_spirit", {f"block.natures_spirit.{c}_chalk": c.replace("_", " ").title() + " Chalk Stone" for c in (
               "white orange magenta light_blue yellow lime pink gray light_gray cyan purple blue brown green red black").split()})
    if g.has("aeronauticswinds"):  # iron sheetmetal has the same four plates
        r = g.orig("aeronauticswinds:mast_ring")
        assert r["pattern"] == [" I ", "I I", " I "], r
        r["pattern"] = [" I ", "ISI", " I "]
        r["key"]["S"] = g.I("create:shaft")
        g.write("aeronauticswinds:mast_ring", r)
    g.need(IE + "capacitor_creative", IE + "ingot_hop_graphite")
    g.tag("item", "c:hidden_from_recipe_viewers", hide + [IE + "capacitor_creative", IE + "ingot_hop_graphite"])
