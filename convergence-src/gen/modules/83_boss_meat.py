"""Lender's Delight ships a loot modifier class but no loot data, so none of its raw meats dropped from anything.
Each one now drops from the Cataclysm mob it is named after."""
REQUIRES = ["lendersdelight", "cataclysm"]

# item: (mobs, least, most)
DROPS = {
    "leviathan": (["the_leviathan"], 3, 5), "maledictus_heart": (["maledictus"], 1, 1), "scylla_snake": (["scylla"], 2, 4),
    "netherite_monstrosity_meat": (["netherite_monstrosity"], 3, 5), "ender_golem_meat": (["ender_golem"], 1, 3),
    "coral_golem_meat": (["coral_golem"], 1, 3), "crab_legs": (["amethyst_crab"], 2, 4), "berserker": (["ignited_berserker"], 1, 2),
    "koboleton_meat": (["koboleton"], 0, 1), "raw_deepling_meat": (["deepling", "deepling_angler", "deepling_priest"], 0, 2),
    "raw_brute_deepling_meat": (["deepling_brute"], 1, 2), "raw_warlock_deepling_meat": (["deepling_warlock"], 1, 2),
    "cindaria_hat": (["cindaria"], 0, 1), "hippocamtus": (["hippocamtus"], 0, 1), "symbiocto_tentacle": (["symbiocto"], 0, 2),
    "urchinkin": (["urchinkin"], 0, 1),
}


def build(g):
    for item, (mobs, lo, hi) in DROPS.items():
        g.need("lendersdelight:" + item)
        g.file(f"data/convergence/loot_table/entities/{item}.json", {"type": "minecraft:entity", "pools": [
            {"rolls": 1, "entries": [{"type": "minecraft:item", "name": "lendersdelight:" + item, "functions": [
                {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
                {"function": "minecraft:enchanted_count_increase", "enchantment": "minecraft:looting", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}]}]})
        for mob in mobs:
            g.loot(f"{item}_{mob}", f"cataclysm:entities/{mob}", f"convergence:entities/{item}")
