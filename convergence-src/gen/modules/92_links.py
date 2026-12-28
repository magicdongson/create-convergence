"""Parts and mob drops from one mod in another mod's gear. Every swap replaces an ingredient with one that does the same job
better in the story of the thing: a gun that seeks takes the eye of the monster that hunts. SWAPS: recipe, old, new."""
import json, zipfile, glob, os
REQUIRES = ["create", "createaddition", "immersiveengineering", "irons_artifice", "irons_spellbooks", "protection_pixel", "occultism", "thaumaturge",
            "ars_nouveau", "undead_revamp2", "wan_ancient_beasts", "naturalist", "aeronautics", "aeronauticswinds", "cataclysm", "betterend", "backpacked",
            "ec_ad", "subterrous"]
IA, IE, PP, UR, OC, TH, AN, CR = ("irons_artifice:", "immersiveengineering:", "protection_pixel:", "undead_revamp2:", "occultism:", "thaumaturge:", "ars_nouveau:", "create:")
MC = "minecraft:"
SWAPS = [
    # the undead and the wild giants arm the steam knights
    (PP + "hunterloot", MC + "amethyst_shard", UR + "huntereye"),
    (PP + "plagueloot", "#c:ingots/brass", UR + "acidsack"),
    (PP + "bloodprisonerloot", MC + "glass_pane", UR + "suckermemebrane"),
    (PP + "nightdemonloot", MC + "quartz", UR + "heavytooth"),  # not the Somnolence extract: a boss drop in iron-tier armor
    (PP + "hammerloot", MC + "redstone", "wan_ancient_beasts:crusher_spike"),
    (PP + "wingloot", MC + "phantom_membrane", "wan_ancient_beasts:glider_feather"),
    (PP + "jetloot", CR + "andesite_alloy", "#c:plates/hop_graphite"),  # a rocket nozzle
    (UR + "chainedswords", MC + "iron_ingot", CR + "mechanical_saw"),
    (UR + "smokebombrep", MC + "string", IA + "blackpowder"),
    # wind chimes: metal tubes are rolled, bamboo ones are made by hand
    ("windchimes:copper_chime", MC + "copper_ingot", "#c:rods/copper"),
    ("windchimes:iron_chime", MC + "iron_ingot", "#c:rods/iron"),
    # guns: what a modifier does decides what it is made of
    (IA + "seeking_powder_modifier", MC + "amethyst_cluster", UR + "huntereye"),
    (IA + "antigravity_powder_modifier", MC + "ender_pearl", "aeronautics:levitite"),
    (IA + "bloodletting_tip_modifier", MC + "ghast_tear", "irons_spellbooks:blood_vial"),
    (IA + "frozen_jacket_modifier", MC + "blue_ice", "irons_spellbooks:frozen_bone"),
    (IA + "spiral_tip_modifier", "#c:ingots/iron", "#c:ingots/tungsten"),
    (IA + "steel_core_modifier", "#c:storage_blocks/iron", "#c:ingots/steel"),
    (IA + "bayonet_attachment_modifier", MC + "iron_sword", "alloyed:steel_sword"),
    (IA + "buffer_spring_modifier", "#c:ingots/iron", "#c:rods/steel"),
    (IA + "gun_oil_modifier", MC + "honey_bottle", IE + "plantoil_bucket"),
    (IA + "gas_vent_modifier", MC + "hopper", CR + "fluid_valve"),
    (IA + "voltaic_core_modifier", "#c:ingots/copper", "#c:wires/copper"),
    (IA + "mechanical_accelerator_modifier", MC + "chain", CR + "cogwheel"),
    (IA + "mechanical_repeater_modifier", MC + "chain", CR + "cogwheel"),
    # heavy industry
    (IE + "crafting/drillhead_steel", "#c:ingots/steel", "#c:ingots/tungsten"),
    (IE + "crafting/toolupgrade_revolver_magazine", IE + "component_iron", IA + "mechanical_components"),
    (IE + "crafting/toolupgrade_powerpack_tesla", IE + "treated_fence", "createaddition:tesla_coil"),
    (IE + "crafting/powerpack", IE + "connector_lv", "createaddition:capacitor"),
    (IE + "crafting/skyhook", IE + "component_iron", CR + "rope_pulley"),
    (IE + "crafting/toolupgrade_railgun_scope", "#c:glass_panes", "subterrous:citrine_shard"),
    (IE + "crafting/earmuffs", "#minecraft:wool", "naturalist:fur"),
    ("aeronauticswinds:thermometer", CR + "brass_sheet", "#c:plates/constantan"),
    ("cataclysm:mechanical_fusion_anvil", MC + "redstone_block", "#c:ingots/uranium"),
    ("cataclysm:mechanical_fusion_anvil", MC + "anvil", "irons_spellbooks:arcane_anvil"),
    ("cataclysm:laser_gatling", MC + "redstone", IE + "component_electronic_adv"),
    ("icys-better-horses:upgraded_saddle", MC + "copper_ingot", "#c:plates/steel"),
    ("backpacked:backpack_dock", MC + "hopper", CR + "andesite_funnel"),
    ("ec_ad:chorus_scythe", "#c:ingots/gold", "betterend:thallasium_ingot"),
    # Thaumaturge's devices are half machine
    (TH + "arcane_workbench/alembic", "#c:buckets/empty", CR + "fluid_tank"),
    (TH + "arcane_workbench/levitator", "#c:plates/iron", CR + "propeller"),
    (TH + "arcane_workbench/potion_sprayer", MC + "dispenser", CR + "spout"),
    (TH + "arcane_workbench/mind_clockwork", MC + "comparator", CR + "precision_mechanism"),
    (TH + "arcane_workbench/vis_generator", MC + "piston", "createaddition:alternator"),
    (TH + "infusion/arcane_bore", MC + "diamond_pickaxe", CR + "mechanical_drill"),
    # Ars Nouveau
    (AN + "basic_spell_turret", "#c:storage_blocks/redstone", IA + "simple_mechanical_components"),
    (AN + "timer_spell_turret", MC + "clock", CR + "cuckoo_clock"),
    (AN + "shapers_focus", MC + "piston", CR + "mechanical_piston"),
    (AN + "belt_of_levitation", MC + "feather", "aeronautics:levitite", 1),
    (AN + "amulet_of_mana_regen", "#c:ingots/gold", "irons_spellbooks:mithril_ingot", 1),
    # Occultism
    (OC + "ritual/craft_satchel", "#c:chests/wooden", "backpacked:backpack"),
    (OC + "ritual/craft_familiar_ring", "#c:ingots/gold", TH + "ring_mundane", 1),
    (OC + "ritual/craft_soul_gem", "#c:ingots/copper", "irons_spellbooks:arcane_essence"),
    (OC + "ritual/craft_miner_foliot_unspecialized", "#c:gravels", CR + "mechanical_drill"),
    (OC + "ritual/craft_stabilizer_tier2", MC + "ghast_tear", AN + "source_gem_block"),
    (OC + "ritual/craft_stabilizer_tier2_dark", MC + "ghast_tear", AN + "source_gem_block"),
    ("irons_spellbooks:greater_conjurers_talisman", "irons_spellbooks:arcane_rune", "#c:ingots/iesnium"),  # spirit metal for a summoner
    # one kind of tallow
    (TH + "arcane_workbench/seal_blank", TH + "tallow", "#c:tallow"),
    (TH + "candle_white", TH + "tallow", "#c:tallow"),
]


def build(g):
    def swap(rid, old, new, most=99):
        r = g.written.pop(rid, None) or g.orig(rid)
        if not new.startswith("#"):
            g.need(new)
        n = 0

        def walk(o):
            nonlocal n
            if isinstance(o, dict):
                if (o.get("item") == old or "#" + str(o.get("tag")) == old) and n < most:
                    n += 1
                    return g.I(new)
                return {k: v if k in ("result", "results", "output", "research") else walk(v) for k, v in o.items()}
            return [walk(v) for v in o] if isinstance(o, list) else o
        r = walk(r)
        assert n, (rid, old)
        g.write(rid, r)
    for s in SWAPS:
        swap(*s)
    # a lead battery: steel case, lead plates, and the circuits of the heavy industry
    r = g.written.pop("createaddition:crafting/modular_accumulator")
    r["pattern"] = ["SRS", "CBC", "LWL"]
    r["key"]["L"] = g.I("#c:plates/lead")
    assert r["key"]["C"] == {"item": "createaddition:capacitor"}, r["key"]
    r["key"]["C"] = g.I("immersiveengineering:component_electronic")
    g.write("createaddition:crafting/modular_accumulator", r)

    # ---- ways round the machines: sheets by hand, and Iron's tables without the parts we ask for
    for rid in (TH + "plate_iron", TH + "plate_brass", *("irons_spellbooks:sequenced_assembly/" + x for x in ("scroll_forge", "arcane_anvil", "alchemist_cauldron", "greater_conjurers_talisman"))):
        g.disable(rid)
    g.tag("item", "c:hidden_from_recipe_viewers", [TH + "plate_iron", TH + "plate_brass"])

    # ---- the same stuff from different mods
    g.tag("item", "c:tallow", [TH + "tallow", "naturalist:fat"])
    r = g.orig(OC + "crafting/tallow_block")
    r["ingredients"] = [g.I(OC + "tallow")] * 9  # Thaumaturge packs its own tallow the same way
    g.write(OC + "crafting/tallow_block", r)
    g.need("betterend:crystalline_sulphur")
    g.tag("item", "c:dusts/sulfur", ["betterend:crystalline_sulphur"])
