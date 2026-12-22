"""Shared tags that let recipes accept equivalent items from different mods."""
REQUIRES = []


def build(g):
    # Amber: Archie's Dinosaurs and Thaumaturge both add one. Recipes use #c:gems/amber.
    g.tag("item", "c:gems/amber", ["ec_ad:amber", "thaumaturge:amber"] + (["betterend:amber_gem"] if g.has("betterend") else []))
    g.tag("item", "c:storage_blocks/amber", ["thaumaturge:amber_block"])
    # Quicksilver from Thaumaturge's cinnabar, so Create's compat crushed ore applies.
    g.tag("item", "c:ingots/quicksilver", ["thaumaturge:quicksilver"])
    g.tag("item", "c:nuggets/quicksilver", ["thaumaturge:nugget_quicksilver"])
    g.tag("item", "c:raw_materials/quicksilver", ["thaumaturge:raw_cinnabar"])
    g.tag("item", "c:raw_materials/cinnabar", ["thaumaturge:raw_cinnabar"])
