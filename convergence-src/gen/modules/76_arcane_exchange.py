"""One magic economy: Iron's essence, Ars source gems and Thaumaturge salts convert into each other, each at the
bench of the mod you are entering. Every step costs source, vis or aspects, and no pair of steps makes a profit."""
REQUIRES = ["ars_nouveau", "irons_spellbooks", "thaumaturge", "cataclysm", "create"]


def build(g):
    g.need("ars_nouveau:source_gem", "irons_spellbooks:arcane_essence", "thaumaturge:salis_mundus")

    def imbue(name, inp, out, count, source):
        g.write(f"convergence:imbuement/{name}", {"type": "ars_nouveau:imbuement", "input": g.I(inp),
            "output": {"count": count, "id": out}, "pedestalItems": [], "source": source})

    imbue("source_gem_from_arcane_essence", "irons_spellbooks:arcane_essence", "ars_nouveau:source_gem", 1, 750)
    imbue("arcane_essence_from_salis_mundus", "thaumaturge:salis_mundus", "irons_spellbooks:arcane_essence", 2, 500)

    def crucible(name, inp, out, count, **aspects):
        for a in aspects:
            if f"thaumaturge:{a}" not in g.aspects:
                raise SystemExit(f"no such aspect {a}")
        g.write(f"convergence:crucible/{name}", {"type": "thaumaturge:crucible", "catalyst": g.I(inp),
            "aspects": [{"aspect": f"thaumaturge:{a}", "amount": n} for a, n in aspects.items()],
            "research": {"entry": "convergence:arcana"}, "result": {"count": count, "id": out}})

    # the research entry is written by 76b_convergence_arcana
    crucible("source_gem", "minecraft:amethyst_shard", "ars_nouveau:source_gem", 1, praecantatio=5, vitreus=5)
    crucible("arcane_essence", "minecraft:lapis_lazuli", "irons_spellbooks:arcane_essence", 1, praecantatio=5, spiritus=5)
