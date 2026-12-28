"""Skyward: gyroscopes start from a mithril ingot and need arcane essence; levitite needs amber (either mod's)."""
REQUIRES = ["simulated", "aeronautics", "irons_spellbooks"]


def build(g):
    r = g.orig("simulated:sequenced_assembly/gyroscopic_mechanism")
    assert r["ingredient"] == {"tag": "c:plates/iron"}, r["ingredient"]
    r["ingredient"] = g.I("irons_spellbooks:mithril_ingot")
    step = r["sequence"][2]
    assert step["ingredients"][1] == {"tag": "c:nuggets/brass"}, step
    step["ingredients"][1] = g.I("irons_spellbooks:arcane_essence")
    g.write("simulated:sequenced_assembly/gyroscopic_mechanism", r)
    r = g.orig("aeronautics:mixing/levitite_blend")
    r["ingredients"].insert(0, g.I("#c:gems/amber"))
    g.write("aeronautics:mixing/levitite_blend", r)
    # Levitite crystallized in the world drops nothing, so without this the Void Eye and the final cake cannot be made.
    g.need("aeronautics:levitite")
    g.write("convergence:compacting/levitite", {"type": "create:compacting", "heat_requirement": "heated",
            "ingredients": [{"type": "neoforge:single", "amount": 1000, "fluid": "aeronautics:levitite_blend"}],
            "results": [g.res("aeronautics:levitite")]})
