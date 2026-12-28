"""What it takes to reach a place, mine an ore or wake a boss, and the age each signature part is planned for.

ACCESS: facts read from the jars (portal items, mining tiers, how a boss is woken). FLOOR and source_age(): the design.
"""
import re

ACCESS = {   # token -> list of ways to get it, each a list of sets
    "dim:nether": [[{"minecraft:flint_and_steel"}, {"minecraft:obsidian", "minecraft:bucket"}]],
    "dim:end": [[{"minecraft:ender_eye"}]],
    "dim:outer_lands": [[{"thaumaturge:eldritch_eye"}]],
    "dim:upfall": [[{"upfall:skyward_key"}, {"upfall:halo_frame"}]],
    # a pickaxe that mines blocks of this tier (from the tier classes and incorrect_for_* tags of each mod)
    "tier:stone": [[{"minecraft:stone_pickaxe"}]],
    "tier:iron": [[{"minecraft:iron_pickaxe", "create_wt:iron_pickaxe_head", "alloyed:steel_pickaxe", "immersiveengineering:pickaxe_steel", "tier:diamond"}]],
    "tier:diamond": [[{"minecraft:diamond_pickaxe", "subterrous:wolfram_pickaxe", "oreganized:electrum_pickaxe", "occultism:iesnium_pickaxe", "thaumaturge:elemental_pick", "betternether:nether_ruby_pickaxe",
                       "betternether:cincinnasite_diamond_pickaxe", "betterend:terminite_pickaxe", "tier:netherite"}]],
    "tier:netherite": [[{"minecraft:netherite_pickaxe", "thaumaturge:void_pickaxe", "betterend:aeternium_pickaxe", "advancednetherite:netherite_iron_pickaxe", "tier:nimbusite"}]],
    "tier:nimbusite": [[{"upfall:nimbusite_pickaxe", "upfall:levitite_pickaxe"}]],
    "mob:blaze": [[{"dim:nether"}]],
    # bosses that must be woken with an item (Cataclysm class files: mobInteract and the altar block entities)
    "boss:the_harbinger": [[{"minecraft:nether_star"}]],
    "boss:ignis": [[{"cataclysm:burning_ashes"}, {"dim:nether"}]],
    "boss:the_leviathan": [[{"cataclysm:abyssal_sacrifice"}]],
    "boss:ancient_remnant": [[{"cataclysm:necklace_of_the_desert"}]],
    "boss:wither": [[{"minecraft:wither_skeleton_skull"}, {"minecraft:soul_sand", "minecraft:soul_soil"}]],
    "boss:ender_dragon": [[{"dim:end"}]],
    "boss:wilden_chimera": [[{"ars_nouveau:ritual_wilden_summon"}, {"ars_nouveau:ritual_brazier"}]],
}
CODE = {   # given by code, with what it needs
    "create:blaze_burner": [["create:empty_blaze_burner"], ["mob:blaze"]], "minecraft:nether_star": [["boss:wither"]], "minecraft:dragon_egg": [["boss:ender_dragon"]],
    # its recipe names no result; ingredients as in the mod's book, not read from the class file
    "thaumaturge:salis_mundus": [["minecraft:flint"], ["minecraft:bowl"], ["minecraft:redstone"], ["thaumaturge:crystal_aer", "thaumaturge:crystal_terra"]],
    "ars_nouveau:wilden_tribute": [["boss:wilden_chimera"]], "minecraft:dragon_breath": [["dim:end"], ["minecraft:glass_bottle"]],
}
NETHER = re.compile(r"(minecraft:(red_)?nether_brick|blaze|ghast(?!_hive)|wither_skeleton|piglin|hoglin|zoglin|magma_cube|strider|bastion|nether_bridge|bartering|ancient_debris|nether_gold|nether_quartz|glowstone|magma_block|soul_s|netherrack|nylium|crimson|warped|basalt|blackstone|"
                    r"betternether:|kaleidoscope_nether:|mynethersdelight:|irons_spellbooks:(entities/(fire_boss|citadel_keeper)|chests/(citadel|battleground|additional_nether))|farmers_spell:entities/citadel|"
                    r"cataclysm:entities/(ignis|ignited|netherite_)|obsidiceratops|legendary_monsters:entities/(lava_eater|skeletosaurus|warped_fung|flame|withered_abom|beheaded|bomber)|occultism:iesnium_ore|occultism:entities/(possessed_(ghast|hoglin|zombie_piglin)|wild_hunt))")
END = re.compile(r"(lootr:chests/elytra|shulker|ender_dragon|end_city|purpur|chorus|end_stone|legendary_monsters:enderstone|minecraft:end_|minecraft:dragon_|betterend:|ends_delight:|cataclysm:entities/(ender_|endermapt)|legendary_monsters:(entities/(endersent|shulker|chorusling|annihil|the_oblit|wandering_eye|ancient_guard)|chests/space_station|enderitium)|convergence:chests/legendary_station|additional_end_city)")
OUTER = re.compile(r"(outer_lands|labyrinth|thaumaturge:(entities/(eldritch_(golem|hierophant|warden|crab)|taintacle_giant)|eldritch_stone))")
UPFALL = re.compile(r"^(loot|world|structure|code|trade):upfall:")
WAKE = {"the_harbinger": "boss:the_harbinger", "ignis": "boss:ignis", "the_leviathan": "boss:the_leviathan", "ancient_remnant": "boss:ancient_remnant"}
# dropped by a mob that only a ritual brings
RITUAL = re.compile(r"loot:occultism:entities/(.+)")
BOSS6 = re.compile(r"entities/(ancient_remnant|ender_guardian|ignis|maledictus|netherite_monstrosity|scylla|the_harbinger|the_leviathan|fire_boss|dead_king|the_obliterator|annihil|frostbitten_golem|withered_abom|posessed_paladin|overgrown_col|cloud_golem|dune_sent|fold_warden|eldritch_hierophant|cultist_portal_greater)")


def place(src):
    """The dimension a source is in."""
    if UPFALL.search(src): return "upfall"
    if OUTER.search(src): return "outer_lands"
    if END.search(src): return "end"
    if NETHER.search(src) and "ruined_portal" not in src: return "nether"
    return "overworld"


def source_age(src):
    """The age a find is planned for (draft, owner Progression Architect)."""
    if BOSS6.search(src): return 6
    if "nether_star" in src: return 5
    pl = place(src)
    if pl == "nether": return 3 if re.search(r"betternether:|ancient_debris|citadel|battleground|cataclysm", src) else 2
    if pl == "outer_lands": return 4
    if pl in ("end", "upfall"): return 5
    if re.search(r"ec_ad:|wan_ancient_beasts:|cataclysm:|legendary_monsters:|colossus|foundry|engineers", src): return 2
    if re.search(r"undead_revamp2:", src): return 1
    return 0


FLOOR = {   # planned age of the parts that define an age; everything else follows from recipes
    "alloyed:bronze_ingot": 1,   # EQUIPMENT-018; its cinder flour comes from a flower, so by recipe alone it would be 0
    "create:andesite_alloy": 1, "create:mechanical_press": 1, "thaumaturge:salis_mundus": 1, "immersiveengineering:cokebrick": 1, "immersiveengineering:alloybrick": 1,
    "create:brass_ingot": 2, "create:brass_sheet": 2, "create:brass_nugget": 2, "create:brass_block": 2, "create:blaze_burner": 2, "subterrous:raw_wolfram": 2, "subterrous:wolfram_ingot": 2, "subterrous:wolfram_nugget": 2, "subterrous:wolfram_ore": 2, "subterrous:wolfram_block": 2, "create:precision_mechanism": 2, "create:crushing_wheel": 2, "immersiveengineering:ingot_steel": 2, "ars_nouveau:source_gem": 2,
    "createaddition:electrum_ingot": 3, "irons_spellbooks:energized_core": 3, "createaddition:electric_motor": 3, "minecraft:netherite_scrap": 3, "immersiveengineering:component_steel": 3, "immersiveengineering:steel_scaffolding_standard": 3,
    "irons_spellbooks:mithril_scrap": 4, "irons_spellbooks:raw_mithril": 4, "create_wizardry:crushed_mithril": 4, "irons_spellbooks:mithril_ore": 4, "irons_spellbooks:arcane_ingot": 4, "ars_nouveau:enchanting_apparatus": 4, "thaumaturge:infusion_matrix": 4, "occultism:raw_iesnium": 4, "occultism:iesnium_ore": 4, "occultism:iesnium_ingot": 4, "occultism:iesnium_nugget": 4, "occultism:iesnium_dust": 4, "thaumaturge:eldritch_eye": 4, "minecraft:blaze_rod": 2, "occultism:book_of_binding_djinni": 4,
    "simulated:gyroscopic_mechanism": 5, "aeronautics:end_stone_powder": 5, "minecraft:elytra": 5, "minecraft:end_stone": 5, "legendary_monsters:enderitium_ingot": 5, "betterend:aeternium_ingot": 5, "betterend:aeternium_block": 5, "minecraft:shulker_shell": 5, "dim:end": 5,
    "minecraft:nether_star": 5, "create:creative_blaze_cake": 7, "supergear:convergent_alloy": 7,
}
