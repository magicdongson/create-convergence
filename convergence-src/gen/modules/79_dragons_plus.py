"""Create: Dragons Plus fans: bulk freezing and ending make magic and survival materials."""
REQUIRES = ["create_dragons_plus"]


def build(g):
    def fan(kind, name, inp, *out):
        ids = [o[0] for o in out]
        if not all(i.startswith("minecraft:") or g.has(i.split(":")[0]) for i in ids + [inp]):
            return
        g.need(inp, *ids)
        g.write(f"convergence:{kind}/{name}", {"type": f"create_dragons_plus:{kind}", "ingredients": [g.I(inp)],
                                               "results": [g.res(*o) for o in out]})

    fan("freezing", "frozen_bone", "minecraft:bone", ("irons_spellbooks:frozen_bone", 1, 0.5))
    fan("freezing", "cold_string", "minecraft:string", ("legendarysurvivaloverhaul:cold_string", 1, 0.5))
    fan("freezing", "pointed_icicle", "minecraft:pointed_dripstone", ("cataclysm:pointed_icicle",))
    fan("ending", "void_stone", "minecraft:obsidian", ("cataclysm:void_stone",))
