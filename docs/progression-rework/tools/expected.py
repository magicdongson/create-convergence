"""What a finished build must look like: the gates, rulings, chances and quest ages static_check.py tests. Source: DESIGN.md
sections 2, 10 and 11, PROGRESSION.md section 8, DIMENSIONS.md section 7, QUESTBOOK.md section 10, decisions/lead.md, renewables.json. Change a line here only after the ruling changed there."""

CRUCIBLE = "thaumaturge:crucible/ingot_brass"          # DESIGN 10: keeps making brass, for research and aspects
NETHER_BRICKS = "create_ultimate_factory:crushing_netherite"  # ruling 16: stays
# LEAD-028: a boss and the End station may hold one. legendary_station reaches the game through the station's own two chests
PAID = ["loot:create_thaumaturgy:entities/brass_colossus", "loot:convergence:chests/legendary_station",
        "loot:legendary_monsters:chests/space_station_loot_table_basic", "loot:legendary_monsters:chests/space_station_loot_table_luxury"]
WOLFRAM_ORE = [f"{k}:subterrous:{o}" for k in ("world", "break") for o in ("wolfram_ore", "deepslate_wolfram_ore")] \
    + ["immersiveengineering:mineral/wolframite", "convergence:mineral/wolfram_lode", "occultism:miner/ores/tungsten_ore"]   # ore as well, dug by a machine or a spirit
CONVERGENCE = [f"supergear:convergence_{p}" for p in ("helmet", "chestplate", "leggings", "boots")]

# (age, target, what must be needed for it, "made" or "found", routes left open on purpose)
# made: no recipe, mob or block gets around it. found: no chest, structure or trader either.
GATES = [
    ("0-I", "create:mechanical_press", ["create:andesite_alloy"], "made", []),
    ("I", "create:blaze_burner", ["dim:nether"], "found", []),
    ("II", "create:brass_ingot", ["dim:nether"], "made", [CRUCIBLE]),
    ("II", "create:precision_mechanism", ["subterrous:wolfram_nugget"], "found", PAID),
    ("II", "subterrous:wolfram_nugget", ["an ore block"], "found", WOLFRAM_ORE),   # LEAD-015: only the ore gives the first one
    ("II", "create:crushing_wheel", ["create:brass_ingot"], "made", []),
    ("III", "createaddition:electric_motor", ["subterrous:wolfram_rod"], "found", []),
    ("III", "createaddition:alternator", ["subterrous:wolfram_rod"], "found", []),
    ("III", "createaddition:tesla_coil", ["create:precision_mechanism"], "made", []),
    ("III", "createaddition:tesla_coil", ["irons_spellbooks:energized_core"], "found", []),
    ("III", "minecraft:netherite_ingot", ["dim:nether"], "made", [NETHER_BRICKS]),
    ("III", "immersiveengineering:heavy_engineering", ["createaddition:electrum_ingot"], "found", []),
    ("IV", "ars_nouveau:enchanting_apparatus", ["create:precision_mechanism"], "made", []),
    ("IV", "ars_nouveau:enchanting_apparatus", ["createaddition:electrum_ingot"], "made", []),
    ("IV", "ars_nouveau:enchanting_apparatus", ["create_wizardry:mithril_nugget"], "found", []),      # LEAD-025
    ("IV", "dim:outer_lands", ["irons_spellbooks:mithril_ingot"], "found", ["loot:thaumaturge:entities/eldritch_guardian", "loot:worldtiers:elites/unblinking_guardian",
        "loot:worldtiers:chests/elites/unblinking_guardian"]),  # LEAD-021: his 5% stays; the elite lives only in the Outer Lands. The last one is only its page in the item list, nothing rolls it
    ("V", "dim:end", ["minecraft:ender_eye"], "found", []),
    ("V", "dim:end", ["dim:nether"], "found", []),
    ("V", "minecraft:end_stone", ["dim:end"], "made", []),
    ("V", "betterend:terminite_ingot", ["dim:end"], "made", []),
    ("V", "minecraft:dragon_breath", ["dim:end"], "found", ["loot:occultism:battlefield/minecraft/ender_dragon"]),  # 52, W2; a captured dragon counts
    ("V", "minecraft:shulker_shell", ["dim:end"], "made", []),
    ("V", "minecraft:elytra", ["dim:end"], "found", []),
    ("V", "aeronautics:levitite", ["dim:end"], "made", []),
    ("V", "simulated:gyroscopic_mechanism", ["irons_spellbooks:mithril_ingot"], "made", []),
    ("V", "upfall:skyward_key", ["simulated:gyroscopic_mechanism"], "found", []),
    ("V", "upfall:skyward_key", ["minecraft:nether_star"], "found", []),
    ("V", "dim:upfall", ["dim:end"], "found", []),
    ("V", "dim:upfall", ["minecraft:nether_star"], "found", []),
    ("V", "dim:upfall", ["aeronautics:levitite"], "found", []),
    ("VI", "create:creative_blaze_cake", ["minecraft:nether_star"], "found", []),
    ("VI", "create:creative_blaze_cake", ["cataclysm:essence_of_the_storm"], "found", []),
    ("VI", "create:creative_blaze_cake", ["aeronautics:levitite"], "found", []),
    ("VI", "create:creative_blaze_cake", ["upfall:kairite_gear"], "found", []),                        # LEAD-050
    ("VI", "cataclysm:abyssal_sacrifice", ["cataclysm:abyss_eye"], "found", []),                       # 48, 53
    ("VI", "cataclysm:burning_ashes", ["cataclysm:flame_eye"], "found", []),                           # 49, 55
    *(("VII", c, ["create:creative_blaze_cake"], "found", []) for c in CONVERGENCE),
    *(("VII", c, ["dim:upfall"], "found", []) for c in CONVERGENCE),
    ("VII", "supergear:convergence_chestplate", ["dim:outer_lands"], "made", []),
]

# what must be possible without a dimension: spirit storage and the miners belong to Age IV (LEAD-024)
EARLY = [("occultism:chalk_purple_impure", "dim:end")]

# ruling number -> (recipe id, "off" | "on", items it must take, items it must not take, items it must give, items it must not give)
RULES = [
    ("1", "immersiveengineering:alloysmelter/brass", "off"),
    ("2", "createaddition:mechanical_crafting/tesla_coil", "on", ["create:precision_mechanism", "irons_spellbooks:energized_core"], ["create:brass_sheet"]),
    ("3", "simulated:sequenced_assembly/gyroscopic_mechanism", "on", ["irons_spellbooks:mithril_ingot"], ["create:iron_sheet"]),
    ("4", "ars_nouveau:enchanting_apparatus", "on", ["createaddition:electrum_ingot", "create_wizardry:mithril_nugget", "create:precision_mechanism"], ["minecraft:gold_ingot", "minecraft:gold_nugget"]),
    ("5", "upfall:skyward_key", "on", ["simulated:gyroscopic_mechanism", "minecraft:feather"], []),
    ("6", "createaddition:crafting/modular_accumulator", "on", ["immersiveengineering:component_electronic"], ["createaddition:capacitor"]),
    ("7", "convergence:mixing/terminite_from_iron", "off"),
    ("7", "convergence:mixing/terminite_from_thallasium", "on"),
    ("8", "ars_nouveau:conjuration_essence_to_end_stone", "off"),
    ("9", "occultism:miner/basic_resources/end_stone", "off"),
    ("11", "create_ultimate_factory:crushing_blackstone", "off"),
    ("13", "thaumaturge:blaze_powder_from_cinderpearl", "on", [], [], ["create:cinder_flour"], ["minecraft:blaze_powder"]),
    ("13", "create_thaumaturgy:milling/cinderpearl", "on", [], [], ["create:cinder_flour"], ["minecraft:blaze_powder"]),
    ("14", "create_ultimate_factory:crushing_scoria", "on", [], [], ["create:cinder_flour"], ["minecraft:blaze_powder"]),
    ("16", NETHER_BRICKS, "on", [], [], ["minecraft:netherite_scrap"]),
    ("18", "create_ultimate_factory:compat/aeronautics_crushing_endstone", "off"),
    ("19", "create_ultimate_factory:haunting_apple", "off"),
    ("20", "betternether:flaming_ruby_pickaxe", "on", ["minecraft:netherite_ingot"], ["minecraft:sculk_catalyst"]),
    ("21", "betternether:flaming_ruby_shovel", "on", ["minecraft:netherite_ingot"], ["minecraft:sculk_catalyst"]),
    ("22", "betternether:flaming_ruby_hoe", "on", ["minecraft:netherite_ingot"], ["minecraft:sculk_catalyst"]),
    ("23", "convergence:mixing/electrum_from_mithril", "off"),
    *(("24", f"create_{r}", "on", ["create:brass_casing", "irons_spellbooks:arcane_ingot"], ["minecraft:lapis_block"])
      for r in ("wizardry:arcane_casing", "wizardry:deploying/arcane_casing", "wizardry:item_application/arcane_casing")),
    *((n, r, "on", ["create_wizardry:arcane_casing"], ["create:brass_casing"]) for n, r in (
        ("25", "aeronautics:gyroscopic_propeller_bearing"), ("26", "aeronautics:smart_propeller"), ("27", "simulated:gimbal_sensor"), ("37", "irons_spellbooks:scroll_forge"))),
    ("28", "cataclysm:mechanical_fusion_anvil", "on", ["irons_spellbooks:arcane_anvil"], ["minecraft:anvil"]),
    ("29", "cataclysm:laser_gatling", "on", ["immersiveengineering:component_electronic_adv"], ["createaddition:capacitor"]),
    ("30", "cataclysm:void_eye", "on", ["thaumaturge:ingot_void"], ["betterend:terminite_ingot"]),
    ("31", "legendary_monsters:annihilator_upgrade", "on", ["aeronautics:levitite"], ["minecraft:end_stone"]),
    ("32", "undead_revamp2:clogup", "on", ["undead_revamp2:bostroxingot"], ["minecraft:gold_block"]),
    ("33", "cgs:mechanical_crafting/launcher", "on", ["create:precision_mechanism", "create:andesite_alloy"], []),
    ("34", "irons_artifice:clockwork_rifle", "on", ["create:electron_tube"], ["minecraft:repeater"]),
    ("35", "cataclysm:cursed_eye", "on", ["irons_spellbooks:arcane_ingot"], ["irons_spellbooks:arcane_essence"]),
    ("36", "cataclysm:desert_eye", "on", ["createaddition:electrum_ingot"], ["minecraft:gold_ingot"]),
    ("38", "createaddition:mechanical_crafting/alternator", "on", ["betternether:cincinnasite_ingot"], ["create:iron_sheet"]),
    ("39", "upfall:updraft_compass", "on", ["simulated:gimbal_sensor"], ["minecraft:compass"]),
    ("40", "convergence:creative_fluid_tank", "on", ["create_wizardry:mana_siphon"], ["create:spout"]),
    ("41", "convergence:creative_energy", "on", ["createaddition:tesla_coil"], ["createaddition:alternator"]),
    ("43", "irons_spellbooks:filling/arcane_ingot", "on", ["minecraft:iron_ingot"], ["cataclysm:ignitium_ingot"]),
    ("44", "create_wizardry:filling/arcane_sheet", "on", [], ["minecraft:water_bucket", "create_wizardry:mana_bucket"]),
    ("45", "thaumaturge:arcane_workbench/mechanism_complex", "off"),
    ("45", "create_thaumaturgy:arcane_workbench/mechanism_complex_from_precision_mechanism", "on"),
    ("47", "occultism:spirit_trade/gambler_iesnium", "on", ["minecraft:diamond"], ["minecraft:quartz"]),
    ("48", "cataclysm:abyssal_sacrifice", "on", ["cataclysm:abyss_eye"], ["minecraft:iron_block"]),
    ("49", "cataclysm:burning_ashes", "on", ["cataclysm:flame_eye"], []),
    ("crucible brass stays", CRUCIBLE, "on", [], [], ["create:brass_ingot"]),
    ("53", "cataclysm:abyssal_sacrifice2", "on", ["cataclysm:abyss_eye"], []),
    ("W4", "thaumaturge:infusion/eldritch_eye", "on", ["irons_spellbooks:mithril_ingot"], ["minecraft:gold_ingot", "irons_spellbooks:arcane_ingot"]),
    ("Q1", "occultism:crafting/chalk_purple_impure", "on", ["betterend:ender_dust"], ["aeronautics:end_stone_powder"]),
    ("LEAD-050", "convergence:mechanical_crafting/creative_blaze_cake", "on", ["upfall:kairite_gear"]),
    ("mithril without a seed", "convergence:crushing/sourcestone_mithril", "off"),
    ("wolfram without a seed", "convergence:crushing/deepslate_wolfram", "off"),
]
# ruling 42 names no id: some recipe of this type must give this item
MAKES = [("42", "createaddition:charging", "minecraft:glass_bottle", "irons_spellbooks:lightning_bottle")]
STAR, PEARL, PM = "minecraft:nether_star", "thaumaturge:primordial_pearl", "create:precision_mechanism"
VAULTS = ("engineers_vault", "foundry_vault", "foundry_hall", "silent_engine")
# (ruling, loot table, must not hold, must hold)
LOOT = [
    ("10", "occultism:entities/possessed_endermite", ["minecraft:end_stone", "minecraft:end_stone_bricks", "minecraft:ender_eye"], ["minecraft:ender_pearl"]),  # W3, LEAD-029
    *(("12", f"thaumaturge:{t}_rare", [STAR], []) for t in ("gameplay/loot_bag", "blocks/loot_urn", "blocks/loot_crate")),                                      # W6
    *(("12", f"thaumaturge:labyrinth/reward/{t}", [STAR], [PEARL]) for t in ("warden", "golem", "hierophant", "taint_swarm", "crimson_portal")),
    *(("W7", f"thaumaturge:{t}_{r}", [PEARL], []) for t in ("gameplay/loot_bag", "blocks/loot_urn", "blocks/loot_crate") for r in ("common", "uncommon", "rare")),
    ("15", "ec_ad:entities/sculksaur", ["minecraft:netherite_scrap"], ["minecraft:echo_shard"]),
    *(("17", f"create_thaumaturgy:chests/{t}", [PM, "subterrous:wolfram_nugget"], ["create:golden_sheet"]) for t in VAULTS),                                   # LEAD-028
    ("49", "cataclysm:entities/ignited_revenant", ["cataclysm:burning_ashes"], []),
    ("W1", "irons_spellbooks:chests/pyromancer_tower/pyromancer_supplies", ["minecraft:blaze_rod"], ["create:cinder_flour"]),
    ("W9", "betternether:chests/city_surprise", ["betternether:flaming_ruby_chestplate"], ["convergence:chests/legendary_lair"]),                              # LEAD-034
    ("W9", "betternether:chests/ghast_hive", [], ["convergence:chests/legendary_lair"]),
]
# the same for what a Pech trades
TRADES = [
    ("W2", "thaumaturge:thaumaturge/pech_trade/forager", ["minecraft:blaze_rod", "minecraft:dragon_breath"], ["create:cinder_flour", "thaumaturge:quicksilver"]),
    ("W2", "thaumaturge:thaumaturge/pech_trade/stalker", ["thaumaturge:eldritch_eye"], ["minecraft:ender_pearl"]),
]
# (ruling, item tag, must not hold, must hold)
TAGS = [("55", "irons_spellbooks:fire_focus", ["cataclysm:burning_ashes"], ["cataclysm:dying_ember"])]
# (ruling, biome tag our generator writes, biomes it must name)
BIOMES = [
    ("W5", "cataclysm:has_structure/cursed_pyramid_biomes", [f"natures_spirit:{b}" for b in ("blooming_dunes", "lively_dunes", "scorched_dunes", "stratified_desert")]),  # LEAD-063
    ("W5", "cataclysm:has_structure/frosted_prison_biomes", ["natures_spirit:tundra", "minecraft:ice_spikes"]),
]
# Not checked here, because no data file shows them: W10 (quests ask for a beaten maze), W11 and W12 (worldtiers), W8 and W13 (put off).

# renewables.json may still hold these two, which were rejected as written. The approved forms stand below.
NOT_AS_WRITTEN = {"convergence:crushing/deepslate_wolfram": "wolfram", "convergence:crushing/sourcestone_mithril": "mithril"}


def _basin(kind, items, fluid, results, **more):
    return {"type": kind, "heat_requirement": "heated", "ingredients": [{"item": i} for i in items] + [{"type": "fluid_stack", "fluid": fluid[0], "amount": fluid[1]}], "results": results, **more}


# approved after the matrix was written: DESIGN 10 with PROGRESSION 8, and LEAD-027. Typed in here, so a wrong build cannot confirm itself.
APPROVED = {
    "convergence:compacting/wolfram_nugget": _basin("create:mixing", ["subterrous:wolfram_nugget"] + ["minecraft:deepslate"] * 4, ("minecraft:lava", 100),
                                                    [{"id": "subterrous:wolfram_nugget"}, {"id": "subterrous:wolfram_nugget", "chance": .5}]),
    "convergence:mixing/mithril_scrap": _basin("create:mixing", ["create_wizardry:mithril_nugget"] + ["ars_nouveau:sourcestone"] * 8, ("create_wizardry:mana", 250),
                                               [{"id": "create_wizardry:mithril_nugget"}, {"id": "irons_spellbooks:mithril_scrap", "chance": .05}], processing_time=400),
}
# a machine recipe that gives the first of these must also take something of the same metal
SEEDED = [("subterrous:wolfram_nugget", "wolfram"), ("irons_spellbooks:mithril_scrap", "mithril"), ("create_wizardry:mithril_nugget", "mithril")]
# LEAD-030: two slabs are cut from one block, so a slab pays at most half
GLANCE = ("oreganized:crushing/glance", ["create:crushed_raw_lead", "immersiveengineering:nugget_lead"])

# DESIGN 2: these close their age, although the place for them only opens with the next. The Age I player makes one short trip for a blaze
CLOSES = {"create:blaze_burner": 1}

# Items without a recipe or a find in any file, because a mod's code makes them. Only with the class that does it.
CODED = {"create_enchantment_industry:super_experience_block": "lightning into a lightning rod on a Block of Experience: ExperienceLightningCharger",
         "throwback:bug_meat": "dropped by code: BugDiesProcedure", "throwback:spiketail_leg": "dropped by code: SpiketailEntityDiesProcedure",
         "throwback:thunderstone_ore": "the ore gives its stone when mined; the recipes for the block itself are for creative players"}

# Recipes that give more than they take on purpose, because they cost aspects, which the loop check does not count
GROWS = {"thaumaturge:crucible/ingot_brass": "LEAD-071: one ingot, 10 Metallum and 5 Instrumentum make two"}

# Pairs of recipes with one input and two results that were looked at one by one. In all of them the first one always wins by BCLib's order
# (namespace by alphabet, minecraft last), and the second keeps other inputs or another way. (pattern, why it does no harm)
FINE = [
    (r"better(end|nether):\w+_furnace = minecraft:furnace", "a stone with a furnace of its own gives that furnace"),
    (r"betternether:gloomwood_transition_\w+ = (minecraft:stick|convergence:qol/crafting/sticks_from_logs)", "only when two kinds of gloomwood are mixed"),
    (r"betternether:compat/farmersdelight/gloomwood_transition_cabinet = minecraft:chest", "the ring of eight is that wood's cabinet; other woods give the chest"),
    (r"create:haunting/soul_sand = create:haunting/soul_soil", "only for natures_spirit:sandy_soil"),
    (r"create:splashing/industrial_iron_window_pane = create:splashing/stained_glass_pane", "the iron pane weathers, as Create means it"),
    (r"oreganized:crushing/glance = oreganized:crushing/glance_recycling", "the block gives its silver; measured in the game"),
    (r"framedblocks:framed_(vertical_)?sliced_sloped_stairs_(slab|panel) = framedblocks:framed_(vertical_)?sloped_stairs", "the framing saw makes the second"),
    (r"legendary_monsters:polished_diorite_pillar = subterrous:diorite_pillar", "the stonecutter makes the second"),
]

# the main line of the quest book: chapter key -> age
CHAPTER_AGE = {"first": 0, "andesite": 1, "brass": 2, "electric": 3, "arcane": 4, "sky": 5, "gauntlet": 6, "convergence": 7}
