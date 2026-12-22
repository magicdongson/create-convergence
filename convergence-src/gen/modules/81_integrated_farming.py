"""Create: Integrated Farming: the pack's own seeds feed poultry, in the wild and in roosts."""
REQUIRES = ["create_integrated_farming"]


def build(g):
    seeds = [s for s in ("aeronauticswinds:cotton_seeds", "legendarysurvivaloverhaul:sun_fern_seeds",
                         "legendarysurvivaloverhaul:ice_fern_seeds", "legendarysurvivaloverhaul:water_plant_seeds")
             if g.has(s.split(":")[0])]
    g.need(*seeds)
    g.tag("item", "minecraft:chicken_food", seeds)
