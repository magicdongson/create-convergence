"""How to get things that mods hand out in code, so no recipe or loot table shows it. Taken from the mods' own tooltips and
research texts. HINTS: quest key -> text for the book. BASE: items tools/quest_flow.py may treat as obtainable."""
HINTS = {
    "bn.pick": "&eNether Reeds&r grow in the Nether's jungle, grasslands, swamps and bone reefs.",
    "bn.agave": "&eAgave Leaves&r come from agave plants in the Nether.",
    "ar.starby": "The charm needs a &eStarbuncle Token&r: give a wild Starbuncle a Gold Nugget.",
    "ar.whirli": "The charm needs a &eWhirlisprig Token&r: grow a tree near a wild Whirlisprig.",
    "ar.drygmy": "The charm needs a &eDrygmy Token&r: give a Drygmy a Wilden Horn.",
    "ar.wixie": "The charm needs a &eWixie Token&r: use Dispel on a Witch that is below half health.",
    "ar.bookwyrm": "Perform a &eRitual of Awakening&r augmented with Book and Quills to get the charm.",
    "ar.archmage": "Needs a &eWilden Tribute&r, dropped by the Wilden Chimera. Summon it with the Ritual of Summon Wilden.",
    "th.hierophant": "From the &5Eldritch Reliquary&r in the last hall. The Greater Crimson Portal and the Giant Taintacle drop one as well.",
    "th.workbench": "Not crafted: use &eSalis Mundus&r on a crafting table.",
    "th.golem": "Not crafted: build the golem press shown in the Thaumonomicon (Mind Clockwork), then use &eSalis Mundus&r on it.",
    "th.void": "Made from &eVoid Seeds&r, which come from destroying rifts, or from a Void Siphon later on.",
    "th.grapple": "Its tip needs &eRare Earth&r, an occasional bonus from the Infernal Furnace.",
    "s.scroll": "Forge them, or find them in libraries, towers, dungeons and Ancient City chests. Spellcasting mobs drop them too.",
    "th.exchange": "Craft it, or find it in Thaumaturge crates, urns and loot bags.",
    "z.ore": "Mine Bostrox ore in the deeps. The Heavy also drops it.",
    "l.sun": "Break wild sun ferns.",
    "x.pepper": "Break powdery cane or powdery cannons, or barter with Piglins for it.",
    "x.leviathan": "&eLeviathan&r meat is dropped by The Leviathan.",
    "x.maled": "The &eMaledictus Heart&r is dropped by Maledictus. Ender Blood is made from Ender Golem meat.",
    "x.lender": "Raw meats drop from the Cataclysm mob they are named after: Koboletons, Deeplings, Coral Golems, Amethyst Crabs, Ender Golems and the bosses.",
    "n.coconut": "Pick it from coconut palms.",
    "n.fern": "Grows wild. Break large flaxen ferns.",
    "n.hibiscus": "Grows wild.",
    "u.citrine": "Break citrine clusters underground.",
    "ek.beet": "Seeds also drop now and then from grass cut with a &eHarvest Sickle&r.",
    "ek.egg": "Ice Spiders always drop one, Strays sometimes. It can be planted.",
    "th.arcana": "Drop a source gem into a crucible holding 20 Ignis and 5 Praecantatio, or use an Imbuement Chamber.",
    "cg.tank": "Craft an empty Fluid Container, then fill it with water under a Spout.",
    "an.fly": "Use a &eCapture Net&r on one.",
    "ek.jam": "&eMendosteen Pods&r grow on green archwood trees.",
    "b.burner": "Craft an Empty Blaze Burner, then use it on a Blaze or a Blaze Spawner.",
    "th.ore": "Mine it underground. The quest needs the ore block, so use Silk Touch if it drops something else.",
}
NEEDS = {
    "tc.assembler": "Needs an &eArcane Workbench&r, from its own quest in this chapter.",
    "tc.ignis": "Needs an &eEssentia Tube&r, from its own quest in this chapter.",
}
# needed quests in the same chapter whose line would run through other quests; the text above names them instead
SAID = {("oc.stab", "oc.gem"), ("e.alt", "e.rod"), ("e.tesla", "e.spool"), ("tc.assembler", "th.workbench"), ("tc.ignis", "th.tube"), ("tc.packager", "th.jar"), ("ar.well", "ar.fiber")}
BASE = {"ec_ad:chorusoatl_egg", "occultism:book_of_binding_bound_foliot", "occultism:book_of_binding_bound_djinni", "occultism:book_of_binding_bound_afrit", "occultism:book_of_binding_bound_marid", "occultism:gambler", "ec_ad:obsidiceratops_egg", "ars_nouveau:frostaya_pod", "ars_nouveau:bombegranate_pod", "farmers_spell:amethyst_beetroot", "ars_nouveau:mendosteen_pod", "ars_nouveau:bastion_pod", "ars_nouveau:sourceberry_bush", "betternether:nether_reed_stem", "betternether:agave_leaf", "ars_nouveau:starbuncle_shards", "ars_nouveau:whirlisprig_shards", "ars_nouveau:drygmy_shard", "ars_nouveau:wixie_shards",
        "ars_nouveau:wilden_tribute", "ars_nouveau:bookwyrm_charm", "thaumaturge:arcane_workbench", "thaumaturge:golem_press",
        "thaumaturge:golem_builder", "thaumaturge:void_seed", "thaumaturge:rare_earth"}
# their loot entries are side finds, or the quest text already covers them
# trees that grow in the Nether and the End; the audit only knows the trunk as something made from its own bark
BASE |= {"betternether:rubeus_log", "betterend:dragon_tree_log", "betterend:helix_tree_log"}
NO_LINE = {"create:blaze_burner", "create:builders_tea", "create_connected:blue_fan_dyeing_catalyst", "create_wizardry:arcane_block",
           "farmersdelight:canvas_rug", "irons_spellbooks:mithril_ingot"}

# Legendary Monsters bosses drop these in code (seen in Frostbitten_GolemEntity and Withered_AbominationEntity), not in a loot table.
HINTS.update({
    "lm.greatfrost": "The &ePrimal Ice Shard&r is dropped by the Frostbitten Golem itself.",
    "lm.scythe": "The &eWithered Horn&r is dropped by the Withered Abomination itself.",
})
BASE |= {"legendary_monsters:primal_ice_shard", "legendary_monsters:withered_horn"}

# quests whose own text already says how to get the thing (found in the wild, or a recipe the audit cannot read)
COVERED = {"bb.bag", "kf.eggplant", "gx.shrine", "oc.intro", "an.fly"}
# given by code: olives picked off an olive branch, the Goodberry spell and the Growth Knife, small Ravenous when they die, a bowl used on a placed Glutton Hotchpotch
BASE |= {"farmers_spell:goodberry", "natures_spirit:olives", "the_ravenous:screecher_echolocation_organ", "farmers_spell:bowl_of_glutton_hotchpotch"}
