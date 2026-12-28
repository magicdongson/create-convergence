"""Iron's Spells: stations need Create parts; other mods' drops count as rune focus."""
REQUIRES = ["irons_spellbooks", "create", "create_wizardry"]

FOCUS = {
    "fire_focus": ["cataclysm:dying_ember", "thaumaturge:crystal_ignis", "ars_nouveau:fire_essence"],
    "ice_focus": ["cataclysm:pointed_icicle", "thaumaturge:crystal_aqua", "ars_nouveau:water_essence"],
    "lightning_focus": ["subterrous:sparkgel", "thaumaturge:crystal_aer", "ars_nouveau:air_essence"],
    "nature_focus": ["ec_ad:lush_core", "ec_ad:mossy_claw", "thaumaturge:crystal_terra", "ars_nouveau:earth_essence", "undead_revamp2:acidsack"],
    "ender_focus": ["ec_ad:chorus_fossil", "cataclysm:void_shard", "cataclysm:void_jaw", "ars_nouveau:manipulation_essence"],
    "blood_focus": ["ec_ad:raptor_talon", "undead_revamp2:suckermemebrane", "undead_revamp2:cloogerribs"],
    "evocation_focus": ["cataclysm:koboleton_bone", "thaumaturge:crystal_ordo", "ars_nouveau:conjuration_essence", "wan_ancient_beasts:glider_feather"],
    "eldritch_focus": ["ec_ad:sculk_toxin", "thaumaturge:crystal_vitium", "thaumaturge:crystal_perditio", "undead_revamp2:huntereye"],
    "holy_focus": ["cataclysm:blessed_amethyst_crab_meat", "ars_nouveau:abjuration_essence"],
}


def build(g):
    # Heavy metal stations are assembled by a Mechanical Crafter.
    for rid, k, new in (("irons_spellbooks:arcane_anvil", "D", "create:precision_mechanism"),
                        ("irons_spellbooks:alchemist_cauldron", "C", "create:fluid_tank")):
        r = g.orig(rid)
        r["key"][k] = g.I(new)
        g.write(rid, g.mechify(r))
    r = g.orig("irons_spellbooks:scroll_forge")
    assert r["pattern"] == ["DDD", " O ", "OOO"], r["pattern"]
    r["pattern"] = ["DDD", " B ", "OOO"]
    r["key"]["B"] = g.I("create_wizardry:arcane_casing")
    g.write("irons_spellbooks:scroll_forge", r)
    for t, vals in FOCUS.items():
        g.tag("item", f"irons_spellbooks:{t}", vals)
