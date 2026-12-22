"""School upgrade orbs need a boss/beast trophy: spell power follows boss progression."""
REQUIRES = ["irons_spellbooks", "cataclysm", "ec_ad"]

ORB = {"fire": "cataclysm:ignitium_ingot", "lightning": "cataclysm:essence_of_the_storm", "ice": "cataclysm:black_steel_ingot",
       "blood": "cataclysm:cursium_ingot", "evocation": "cataclysm:witherite_ingot", "ender": "cataclysm:void_core",
       "holy": "cataclysm:lacrima", "nature": "ec_ad:lush_core", "protection": "cataclysm:ancient_metal_ingot",
       "cooldown": "cataclysm:sandstorm_in_a_bottle", "mana": "cataclysm:amethyst_crab_shell"}


def build(g):
    for school, trophy in ORB.items():
        rid = f"irons_spellbooks:{school}_upgrade_orb"
        r = g.orig(rid)
        rune = [k for k, v in r["key"].items() if "rune" in v.get("item", "")]
        assert len(rune) == 1 and r["pattern"][0] == rune[0] * 3, (rid, r["pattern"])
        r["pattern"] = [rune[0] + "T" + rune[0]] + r["pattern"][1:]
        r["key"]["T"] = g.I(trophy)
        g.write(rid, r)
        mid = f"irons_spellbooks:mixing/{school}_upgrade_orb"  # Create: Wizardry basin version
        if g.exists(mid):
            m = g.orig(mid)
            m["ingredients"].append(g.I(trophy))
            g.write(mid, m)
