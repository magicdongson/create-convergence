"""Renewables, as approved in docs/progression-rework/RENEWABLES-MATRIX.md: slow ways to repeat what a player already has.
None of them hands over the first piece of a gate. Runs after 85b_metals (glance) and 99a_gates (end stone)."""
REQUIRES = ["create", "create_ultimate_factory", "aeronautics", "oreganized", "immersiveengineering", "farmersdelight", "thaumaturge", "subterrous",
            "create_wizardry", "irons_spellbooks", "ars_nouveau"]
UF = "create_ultimate_factory:"


def build(g):
    def fluid(fid, mb):
        return {"type": "fluid_stack", "amount": mb, "fluid": fid}

    def compact(name, items, liquid, *results):
        g.need(*items, *[r["id"] for r in results])
        g.write("convergence:compacting/" + name, {"type": "create:compacting", "heat_requirement": "heated",
                "ingredients": [g.I(i) for i in items] + [liquid], "results": list(results)})

    # ---- amber: resin pressed out of bark. Levitite stays behind the End through its powder
    compact("amber_from_bark", ["farmersdelight:tree_bark"] * 9, fluid("create:honey", 100), g.res("thaumaturge:amber", 1, .3))
    # ---- wolfram: a nugget draws more out of deepslate. It takes one in, so the first still comes from the ore. In the
    # mixer, because a press would pack nine loose nuggets into an ingot. The id says compacting: quests and documents use it
    nugget = "subterrous:wolfram_nugget"
    g.need(nugget)
    g.write("convergence:compacting/wolfram_nugget", {"type": "create:mixing", "heat_requirement": "heated",
            "ingredients": [g.I(i) for i in [nugget] + ["minecraft:deepslate"] * 4] + [fluid("minecraft:lava", 100)],
            "results": [g.res(nugget), g.res(nugget, 1, .5)]})

    # ---- mithril: the same idea, far slower. The seed nugget only comes out of crushed raw mithril: scrap and ingots do
    # not go back into nuggets. In the mixer, because a press would do the same to it. 0.05 scrap for 8 blocks
    seed = "create_wizardry:mithril_nugget"
    g.need(seed, "ars_nouveau:sourcestone", "irons_spellbooks:mithril_scrap")
    g.write("convergence:mixing/mithril_scrap", {"type": "create:mixing", "heat_requirement": "heated", "processing_time": 400,
            "ingredients": [g.I(seed)] + [g.I("ars_nouveau:sourcestone")] * 8 + [fluid("create_wizardry:mana", 250)],
            "results": [g.res(seed), g.res("irons_spellbooks:mithril_scrap", 1, .05)]})

    # ---- silver: a trace in the lead ore. Not in the recipe for cut glance
    r = g.written.pop("oreganized:crushing/glance")
    r["results"].append(g.res("immersiveengineering:nugget_silver", 1, .3))
    g.write("oreganized:crushing/glance", r)

    # A block is cut into two slabs, and each paid lead like a whole block. Now a slab gives half of one.
    O = "oreganized:"
    slabs = [O + i for i in ("glance_slab", "polished_glance_slab", "glance_brick_slab")]
    whole = [O + i for i in ("glance", "polished_glance", "glance_bricks", "chiseled_glance", "glance_stairs", "polished_glance_stairs",
                             "glance_brick_stairs", "glance_wall", "polished_glance_wall", "glance_brick_wall")]
    g.need(*slabs, *whole)
    g.tag("item", "convergence:glance/slabs", slabs)
    g.tag("item", "convergence:glance/whole", whole)
    r = g.written.pop("oreganized:crushing/glance_recycling")
    assert r["ingredients"] == [{"tag": "oreganized:stone_types/glance"}] and [o["chance"] for o in r["results"]] == [.8, .8], r
    g.write("oreganized:crushing/glance_recycling", {**r, "ingredients": [g.I("#convergence:glance/whole")]})
    g.write("convergence:crushing/glance_slab", {"type": "create:crushing", "processing_time": 250, "ingredients": [g.I("#convergence:glance/slabs")],
            "results": [{**o, "chance": .4} for o in r["results"]]})

    # ---- Ultimate Factory's own, at a slower pace. Its soul sand recipe misspells the time, so the game took the default
    r = g.orig(UF + "crushing_soulsand")
    r.pop("processingTime")
    r["processing_time"] = 250
    g.write(UF + "crushing_soulsand", r)
    for name, item, was, chance in (("crushing_cryingobsidian", "minecraft:amethyst_shard", .375, .1), ("haunting_witherrose", "minecraft:wither_rose", 1, .01)):
        r = g.orig(UF + name)
        out = [o for o in r["results"] if o["id"] == item]
        assert len(out) == 1 and out[0].get("chance", 1) == was, r
        out[0]["chance"] = chance
        g.write(UF + name, r)
    g.disable(UF + "compat/aeronautics_mixing_endstonepowder")  # the ending fan makes end stone out of cobblestone
