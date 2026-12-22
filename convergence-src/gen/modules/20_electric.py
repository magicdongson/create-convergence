"""Electric Age: tungsten-cored motors; the Tesla Coil needs Iron's Energized Core."""
REQUIRES = ["createaddition", "subterrous", "irons_spellbooks"]


def build(g):
    g.replace_key("createaddition:mechanical_crafting/alternator", "R", "subterrous:wolfram_rod")
    g.replace_key("createaddition:mechanical_crafting/electric_motor", "R", "subterrous:wolfram_rod")
    g.replace_key("createaddition:mechanical_crafting/tesla_coil", "E", "irons_spellbooks:energized_core")
