"""Electric Age: tungsten-cored motors; the alternator is cased in the Nether's cincinnasite; the Tesla Coil needs Iron's Energized Core and two Precision Mechanisms."""
REQUIRES = ["createaddition", "subterrous", "irons_spellbooks", "betternether"]


def build(g):
    r = g.orig("createaddition:mechanical_crafting/alternator")
    assert r["key"]["I"] == {"tag": "c:plates/iron"}, r["key"]
    r["key"]["R"] = g.I("subterrous:wolfram_rod")
    r["key"]["I"] = g.I("betternether:cincinnasite_ingot")
    g.need("betternether:cincinnasite_ingot")
    g.write("createaddition:mechanical_crafting/alternator", r)
    g.replace_key("createaddition:mechanical_crafting/electric_motor", "R", "subterrous:wolfram_rod")
    r = g.orig("createaddition:mechanical_crafting/tesla_coil")
    assert r["key"]["P"] == {"tag": "c:plates/brass"}, r["key"]
    r["key"]["E"] = g.I("irons_spellbooks:energized_core")
    r["key"]["P"] = g.I("create:precision_mechanism")
    g.write("createaddition:mechanical_crafting/tesla_coil", r)
