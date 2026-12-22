"""Iron's Spells: stations need Create parts; other mods' drops count as rune focus."""
REQUIRES = ["irons_spellbooks", "create"]

FOCUS = {
    "fire_focus": ["cataclysm:dying_ember", "cataclysm:burning_ashes", "thaumaturge:crystal_ignis"],
    "ice_focus": ["cataclysm:pointed_icicle"],
    "lightning_focus": ["subterrous:sparkgel"],
    "nature_focus": ["ec_ad:lush_core", "ec_ad:mossy_claw", "thaumaturge:crystal_terra"],
    "ender_focus": ["ec_ad:chorus_fossil", "cataclysm:void_shard"],
    "blood_focus": ["ec_ad:raptor_talon"],
    "evocation_focus": ["cataclysm:koboleton_bone", "thaumaturge:crystal_ordo"],
    "eldritch_focus": ["ec_ad:sculk_toxin", "thaumaturge:crystal_vitium"],
    "holy_focus": ["cataclysm:blessed_amethyst_crab_meat"],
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
    r["key"]["B"] = g.I("create:brass_casing")
    g.write("irons_spellbooks:scroll_forge", r)
    for t, vals in FOCUS.items():
        g.tag("item", f"irons_spellbooks:{t}", vals)
