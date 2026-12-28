"""Applies the lead's rulings (DESIGN.md sections 10 and 11) to the model, not to the pack, and asks which gates then hold.

    python what_if.py BUILD_DIR

Each line shows before -> after. HOLDS: no way around. finds: only a chest, structure, loot bag or trader. open: can be made
or fought for without it (the way is named). Loot changes take an item out of a table; swaps add the new part to the needs.
"""
import sys
from packdata import load
from ways import build, reach
from gate_check import made
from chain import CLOSERS

UF = "create_ultimate_factory:"
REMOVE = {"immersiveengineering:alloysmelter/brass", "convergence:mixing/terminite_from_iron", "ars_nouveau:conjuration_essence_to_end_stone", "occultism:miner/basic_resources/end_stone",
          UF + "crushing_blackstone", "thaumaturge:blaze_powder_from_cinderpearl", "create_thaumaturgy:milling/cinderpearl", UF + "crushing_scoria", UF + "compat/aeronautics_mixing_endstonepowder",
          UF + "compat/aeronautics_crushing_endstone", UF + "haunting_apple", "convergence:mixing/electrum_from_mithril", "thaumaturge:arcane_workbench/mechanism_complex"}
PM, ARC, NETH = "create:precision_mechanism", "create_wizardry:arcane_casing", "minecraft:netherite_ingot"
NEED = {"createaddition:mechanical_crafting/tesla_coil": PM, "simulated:sequenced_assembly/gyroscopic_mechanism": "irons_spellbooks:mithril_ingot", "ars_nouveau:enchanting_apparatus": "createaddition:electrum_ingot",
        "upfall:skyward_key": "simulated:gyroscopic_mechanism", "createaddition:crafting/modular_accumulator": "immersiveengineering:component_electronic",
        "betternether:flaming_ruby_pickaxe": NETH, "betternether:flaming_ruby_shovel": NETH, "betternether:flaming_ruby_hoe": NETH,
        "create_wizardry:arcane_casing": "create:brass_casing", "create_wizardry:deploying/arcane_casing": "create:brass_casing", "create_wizardry:item_application/arcane_casing": "create:brass_casing",
        "aeronautics:gyroscopic_propeller_bearing": ARC, "aeronautics:smart_propeller": ARC, "simulated:gimbal_sensor": ARC, "irons_spellbooks:scroll_forge": ARC,
        "cataclysm:mechanical_fusion_anvil": "irons_spellbooks:arcane_anvil", "cataclysm:laser_gatling": "immersiveengineering:component_electronic_adv", "cataclysm:void_eye": "thaumaturge:ingot_void",
        "legendary_monsters:annihilator_upgrade": "aeronautics:levitite", "undead_revamp2:clogup": "undead_revamp2:bostroxingot", "cgs:mechanical_crafting/launcher": PM,
        "cataclysm:cursed_eye": "irons_spellbooks:arcane_ingot", "cataclysm:desert_eye": "createaddition:electrum_ingot", "createaddition:mechanical_crafting/alternator": "betternether:cincinnasite_ingot",
        "upfall:updraft_compass": "simulated:gimbal_sensor", "convergence:creative_fluid_tank": "create_wizardry:mana_siphon", "convergence:creative_energy": "createaddition:tesla_coil",
        "cataclysm:abyssal_sacrifice": "cataclysm:abyss_eye", "cataclysm:burning_ashes": "cataclysm:flame_eye"}
STAR, PEARL = "minecraft:nether_star", "thaumaturge:primordial_pearl"
DROP = [("loot:occultism:entities/possessed_endermite", "minecraft:end_stone"), ("loot:thaumaturge:gameplay/loot_bag_rare", STAR), ("loot:thaumaturge:gameplay/loot_bag_rare", PEARL), ("loot:ec_ad:entities/sculksaur", "minecraft:netherite_scrap"),
        ("loot:create_thaumaturgy:chests/engineers_vault", PM), ("loot:create_thaumaturgy:chests/foundry_vault", PM), ("loot:cataclysm:entities/ignited_revenant", "cataclysm:burning_ashes")]
ADD = [("ruled:amber", "create:compacting", [{"farmersdelight:tree_bark"}, {"fluid:create:honey"}, {"create:mechanical_press"}, {"create:basin"}, {"create:blaze_burner"}], {"thaumaturge:amber"}),
       ("ruled:glance", "create:crushing", [{"oreganized:glance"}, {"create:crushing_wheel"}], {"immersiveengineering:nugget_silver"}), ("ruled:pearl", "create:crushing", [{"minecraft:end_stone"}, {"create:crushing_wheel"}], {"minecraft:ender_pearl"})]
# changes 52 to 56, DESIGN.md section 11 (W1 to W4, W6, W7, purple chalk, apparatus) and LEAD-027 to LEAD-029
NEED["cataclysm:abyssal_sacrifice2"] = "cataclysm:abyss_eye"
MITHRIL, NUGGET, FLOUR = "irons_spellbooks:mithril_ingot", "create_wizardry:mithril_nugget", "create:cinder_flour"
PECH, MITE, TOWER = "trade:thaumaturge:thaumaturge/pech_trade/", "loot:occultism:entities/possessed_endermite", "loot:irons_spellbooks:chests/pyromancer_tower/pyromancer_supplies"
SWAP = {"thaumaturge:infusion/eldritch_eye": ("minecraft:gold_ingot", MITHRIL), "ars_nouveau:enchanting_apparatus": ("minecraft:gold_nugget", NUGGET),
        "occultism:crafting/chalk_purple_impure": ("occultism:crushed_end_stone", "betterend:ender_dust")}
GIVE = {TOWER: FLOUR, PECH + "forager": FLOUR, PECH + "stalker": "minecraft:ender_pearl", MITE: "minecraft:ender_pearl"}
BOXES = [f"{k}:thaumaturge:loot_{b}_{r}" for k in ("structure", "break") for b in ("urn", "crate") for r in ("rare", "uncommon", "common")]
DROP += [(TOWER, "minecraft:blaze_rod"), (PECH + "forager", "minecraft:blaze_rod"), (PECH + "forager", "minecraft:dragon_breath"), (PECH + "stalker", "thaumaturge:eldritch_eye"),
         (MITE, "minecraft:ender_eye"), (MITE, "minecraft:end_stone_bricks")] + [(b, x) for b in BOXES for x in (STAR, PEARL)] \
    + [(f"loot:thaumaturge:gameplay/loot_bag_{r}", PEARL) for r in ("uncommon", "common")] + [(f"loot:thaumaturge:labyrinth/reward/{r}", STAR) for r in ("warden", "golem", "hierophant", "taint_swarm", "crimson_portal")] \
    + [(f"loot:create_thaumaturgy:chests/{c}", PM) for c in ("foundry_hall", "silent_engine")] \
    + [(f"loot:irons_spellbooks:{t}", "cataclysm:burning_ashes") for t in ("chests/component_storage", "chests/generic_magic_treasure", "magic_items/all_focuses")]
ADD += [("ruled:wolfram", "create:compacting", [{"subterrous:wolfram_nugget"}, {"minecraft:deepslate"}, {"create:mechanical_press"}, {"create:basin"}, {"create:blaze_burner"}], {"subterrous:wolfram_nugget"}),
        ("ruled:mithril", "create:mixing", [{NUGGET}, {"ars_nouveau:sourcestone"}, {"fluid:create_wizardry:mana"}, {"create:mechanical_mixer"}, {"create:basin"}, {"create:blaze_burner"}], {"irons_spellbooks:mithril_scrap", NUGGET})]
ASK = [("create:brass_ingot", "dim:nether"), ("dim:end", "dim:nether"), ("minecraft:netherite_ingot", "dim:nether"), (STAR, "dim:nether"), ("minecraft:end_stone", "dim:end"), ("minecraft:chorus_fruit", "dim:end"),
       ("betterend:terminite_ingot", "dim:end"), ("betterend:aeternium_ingot", "dim:end"), ("minecraft:shulker_shell", "dim:end"), ("aeronautics:levitite", "dim:end"), ("cataclysm:void_eye", "dim:end"), ("minecraft:dragon_breath", "dim:end"),
       ("createaddition:tesla_coil", PM), ("ars_nouveau:enchanting_apparatus", "createaddition:electrum_ingot"), ("simulated:gyroscopic_mechanism", "irons_spellbooks:mithril_ingot"),
       ("dim:upfall", "simulated:gyroscopic_mechanism"), ("dim:upfall", STAR), ("dim:upfall", "dim:end"), ("cataclysm:abyssal_sacrifice", "cataclysm:abyss_eye"), ("cataclysm:burning_ashes", "cataclysm:flame_eye"),
       (PEARL, "dim:outer_lands"), (PM, "subterrous:wolfram_nugget"), ("createaddition:tesla_coil", "dim:nether"), ("createaddition:alternator", "dim:nether"), ("subterrous:wolfram_ingot", "create:crushing_wheel"),
       ("dim:outer_lands", MITHRIL), ("ars_nouveau:enchanting_apparatus", MITHRIL), ("ars_nouveau:enchanting_apparatus", NUGGET), (NUGGET, "tier:netherite"), ("occultism:chalk_purple", "dim:end")]


def apply(w):
    out = []
    for rid, kind, needs, outs in w.all:
        if rid in REMOVE: continue
        if rid in SWAP:
            old, new = SWAP[rid]
            assert any(old in n for n in needs), rid
            needs = [frozenset({new}) if old in n else n for n in needs]
        if rid in NEED: needs = needs + [frozenset({NEED[rid]})]
        outs = frozenset(outs) - {x for r, x in DROP if r == rid} | ({GIVE[rid]} if rid in GIVE else set())
        if outs: out.append((rid, kind, needs, outs))
    w.all = out + [(r, k, [frozenset(n) for n in ns], frozenset(o)) for r, k, ns, o in ADD]


def verdicts(w):
    got = {}
    for t, g in ASK:
        a = reach(w, made, ban={g})
        if t in a: got[t, g] = ("open", w.all[a[t]][0]); continue
        b = reach(w, ban={g})
        got[t, g] = ("finds", w.all[b[t]][0]) if t in b else ("HOLDS", "")
    return got


if __name__ == "__main__":
    w = build(load(sys.argv[1]))
    ids = {x[0] for x in w.all}
    print("ids not in the model:", [x for x in [*REMOVE, *NEED, *SWAP, *GIVE, *(r for r, _ in DROP)] if x not in ids])
    before_all, before_made, before = set(reach(w)), set(reach(w, made)), verdicts(w)
    apply(w)
    after = verdicts(w)
    lost = before_all - set(reach(w))
    print("closers lost:", [c for c in CLOSERS if c in lost], " all things lost:", len(lost), sorted(lost)[:25])
    lost = before_made - set(reach(w, made))
    print("no longer makeable, only found:", len(lost), sorted(lost)[:40])
    for k in ASK: print(f"{before[k][0]:5} -> {after[k][0]:5}  {k[0]} needs {k[1]}  {after[k][1]}")
    print("columns:", " ".join(f"{i}={c.split(':')[1]}" for i, c in enumerate(CLOSERS)))
    for i, g in enumerate(CLOSERS):
        a, b = reach(w, made, ban={g}), reach(w, ban={g})
        print(f"{i:2} {g:38} " + " ".join(f"{'.' if t == g else 'H' if t not in b else 'c' if t not in a else '-':>2}" for t in CLOSERS))
