"""No Iron's spell depends on luck alone. The Scroll Forge writes most of them from ink and a focus; the three it cannot write get
a recipe at the Enchanting Apparatus. Their boss, vault or knife stays the quicker way.
Stops when a spell has no way the player can plan: after adding a spell mod, refresh registered_spells.txt with the test word
`spells`, give its school two items in PLANNED and give each spell the forge cannot write a recipe in SCROLLS."""
import os

REQUIRES = ["irons_spellbooks", "farmers_spell", "ars_nouveau", "create"]
I, A, F = "irons_spellbooks:", "ars_nouveau:", "farmers_spell:"
# focus items that are crafted, grown, mined or called up; the rest of each tag is drops
PLANNED = {
    "blood_focus": {I + "blood_vial": "press raw meat, or heat a cauldron", "occultism:cruelty_essence": "ritual"},
    "ender_focus": {"minecraft:ender_pearl": "bartering, farms", A + "manipulation_essence": "imbuement"},
    "evocation_focus": {"minecraft:emerald": "mining, trades", A + "conjuration_essence": "imbuement", "thaumaturge:crystal_ordo": "mining, infusion"},
    "fire_focus": {"minecraft:blaze_rod": "fortress", A + "fire_essence": "imbuement, crucible", "thaumaturge:crystal_ignis": "mining, infusion"},
    "holy_focus": {I + "divine_pearl": "crafting", A + "abjuration_essence": "imbuement"},
    "ice_focus": {I + "frozen_bone": "freezing", A + "water_essence": "imbuement, crucible", "thaumaturge:crystal_aqua": "mining, infusion"},
    "lightning_focus": {I + "lightning_bottle": "spout", A + "air_essence": "imbuement, crucible", "thaumaturge:crystal_aer": "mining, infusion"},
    "nature_focus": {"minecraft:poisonous_potato": "potatoes", A + "earth_essence": "imbuement, crucible", "thaumaturge:crystal_terra": "mining, infusion"},
    "eldritch_focus": {"minecraft:echo_shard": "ancient cities", "thaumaturge:crystal_vitium": "infusion", "thaumaturge:crystal_perditio": "mining, infusion"},
    "gluttony_focus": {F + "foodgeist_seasoning": "feed a Foodgeist, or mix it"},
}
INKS = ["common", "uncommon", "rare", "epic", "legendary"]
# spells the forge refuses: (source, what goes around the paper)
SCROLLS = {
    F + "goodberry": (1000, [I + "uncommon_ink", F + "foodgeist_seasoning", "minecraft:sweet_berries", "minecraft:sweet_berries", A + "earth_essence"]),
    I + "fang_swirl": (5000, [I + "epic_ink", I + "evocation_rune", A + "conjuration_essence", I + "arcane_ingot", I + "evocation_rune", A + "conjuration_essence", I + "arcane_ingot"]),
    I + "raise_hell": (10000, [I + "legendary_ink", I + "fire_rune", A + "fire_essence", I + "arcane_ingot", "cataclysm:ignitium_ingot", I + "arcane_ingot", A + "fire_essence", I + "fire_rune"]),
}
INTERNAL = "ars_n_spells:ars_cross_"  # slots that hold a player's own Ars spell in an Iron's book, not spells to find

UNUSED = {I + n for n in ("cloud_of_regeneration", "creeper_revenge", "none", "thunder_step", "void_tentacles")}  # texts without a spell


def build(g):
    for spell, (source, parts) in SCROLLS.items():
        g.need(*parts)
        g.write(f"convergence:apparatus/scroll_{spell.split(':')[1]}", {"type": "ars_nouveau:enchanting_apparatus", "keepNbtOfReagent": False,
            "reagent": g.I("minecraft:paper"), "pedestalItems": [g.I(p) for p in parts], "sourceCost": source,
            "result": {"count": 1, "id": I + "scroll", "components": {I + "spell_container": {
                "data": [{"id": spell, "index": 0, "level": 1, "locked": True}], "maxSpells": 1, "mustEquip": False, "spellWheel": False}}}})
    g.need(F + "amethyst_beetroot", F + "foodgeist_seasoning")
    g.write("convergence:mixing/foodgeist_seasoning", {"type": "create:mixing", "heat_requirement": "heated",
        "ingredients": [g.I(F + "amethyst_beetroot")] * 2 + [g.I(I + "arcane_essence")] * 2 + [g.I("minecraft:glass_bottle")], "results": [g.res(F + "foodgeist_seasoning")]})

    # ---- the check
    here = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
    known, bad = {}, []
    for l in open(os.path.join(here, "registered_spells.txt"), encoding="utf-8"):
        if not l.startswith("#") and l.strip():
            spell, school, rarity, _, forge, loot, learn = l.split()
            known[spell] = (school.split(":")[1] + "_focus", forge == "yes")
    bad += [f"{s}: not in registered_spells.txt" for s in g.spells if s not in known and s not in UNUSED]
    for spell, (focus, forge) in known.items():
        if spell.startswith(INTERNAL) or spell in SCROLLS:
            continue
        if not forge:
            bad.append(f"{spell}: the forge cannot write it and it has no recipe")
        elif focus not in PLANNED:
            bad.append(f"{spell}: no planned item for {focus}")
    for focus, items in PLANNED.items():
        have = g.focus.get(focus, set()) | {v for (kind, tid), vals in g.tags.items() if tid.endswith(":" + focus) for v in vals}
        bad += [f"{focus}: {i} is not in the tag" for i in items if i not in have]
        bad += [f"{focus}: no such item {i}" for i in items if i not in g.items and not i.startswith("minecraft:")]
    for ink in INKS:
        if not any(r in g.orig_index and r not in g.written for r in (f"{I}mixing/{ink}_ink", f"{I}alchemist_cauldron/brew_{ink}_ink")):
            bad.append(f"{ink} ink cannot be brewed")
    if bad:
        raise SystemExit("spells without a planned way (99w_spell_ways.py):\n  " + "\n  ".join(sorted(bad)))
    print(f"  spell ways: {len(known)} spells, {len(SCROLLS)} new scroll recipes, all can be planned")
