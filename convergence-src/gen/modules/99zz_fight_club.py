"""Fight Club: which weapon of the pack is what for its special moves, and its own weapons in the pack's metals.
Better Combat owns every normal swing (config/fight_club.toml switches the rest off). Here is only who may charge, pounce, spin,
throw and block. Items keep their own damage and speed ("spec_stats" stays off); Fight Club scales its moves by the item's damage.
DAGGERS pounce, THROWN ones can also be thrown; SPEARS charge and throw; LONGSWORDS spin. Everything else stays as it is: boss
weapons and staffs keep their own right click. Swords block by themselves; NO_BLOCK are items that are "swords" only for the
game's code or have a right click of their own (our mod weaponarts keeps them from blocking)."""
import glob, json, os, zipfile
REQUIRES = ["fight_club", "weaponarts"]
F = "fight_club:"
HERE = os.path.dirname(os.path.abspath(__file__))

KNIVES = """alloyed:steel_knife arsdelight:enchanters_knife betterend:aeternium_knife betterend:terminite_knife betterend:thallasium_knife
 betternether:cincinnasite_knife betternether:flaming_ruby_knife betternether:nether_ruby_knife ends_delight:dragon_egg_shell_knife
 ends_delight:dragon_tooth_knife ends_delight:end_stone_knife ends_delight:purpur_knife farmers_spell:boreal_knife farmers_spell:echoing_knife
 farmers_spell:grow_knife farmers_spell:hell_knife farmers_spell:mithril_knife farmersdelight:diamond_knife farmersdelight:flint_knife
 farmersdelight:golden_knife farmersdelight:iron_knife farmersdelight:netherite_knife farmersdelight:wolfram_knife
 kaleidoscope_cookery:diamond_kitchen_knife kaleidoscope_cookery:gold_kitchen_knife kaleidoscope_cookery:iron_kitchen_knife
 kaleidoscope_cookery:netherite_kitchen_knife lendersdelight:abyssal_knife lendersdelight:ancient_knife lendersdelight:black_steel_knife
 lendersdelight:cursium_knife lendersdelight:ignitium_knife lendersdelight:lacrima_anchor_knife lendersdelight:witherite_knife
 occultism:butcher_knife occultism:iesnium_butcher_knife oreganized:electrum_knife""".split()
THROWN = ["cataclysm:athame", "undead_revamp2:bonedagger"]
SPEARS = ["cataclysm:ancient_spear"]  # charges only
# two-handed swords without a right click of their own
LONGSWORDS = ["irons_spellbooks:claymore", "irons_spellbooks:keeper_flamberge", "irons_spellbooks:legionnaire_flamberge", "irons_spellbooks:boreal_blade",
              "legendary_monsters:void_sword", "legendary_monsters:shattered_greatsword", "undead_revamp2:bostroxsword"]

# its own weapons: what the pack has no other way to, in metals of the pack. The rest is hidden
OWN = {"longsword": ["iron", "diamond", "netherite"], "spear": ["stone", "iron", "diamond", "netherite"]}
MATERIALS = ["wood", "stone", "copper", "iron", "gold", "diamond", "netherite", "generic/silver", "oreganized/electrum"]


def build(g):
    real = set(open(os.path.join(HERE, "..", "..", "registered_items.txt"), encoding="utf-8").read().split()) | set(g.items)
    def kind(name, weapon, material, items, right=True, replaces=None):
        items = [i for i in items if i.split(":")[0] in g.loaded]
        lost = [i for i in items if i not in real]
        if lost: raise SystemExit("99zz_fight_club.py: no such item " + ", ".join(lost))
        o = {"weapon": weapon, "material": material, "items": items, "match_held_model": False}
        if not right: o["right_click"] = False
        if replaces: o["replaces"] = replaces
        g.file(f"data/fight_club/weapon_items/{name}.json", o)
    # Fight Club's own files for these would let kitchen knives fly, and its tag of all knives also holds a mace, a machete and a sword
    for n in ("diamond", "flint", "golden", "iron", "netherite"):
        kind(f"farmersdelight/{n}_knife", "dagger", "iron", [f"farmersdelight:{n}_knife"], right=False)
    kind("farmersdelight/dagger", "dagger", "iron", [k for k in KNIVES if not k.startswith("farmersdelight:") or k == "farmersdelight:wolfram_knife"], right=False, replaces="all")
    kind("convergence/daggers", "dagger", "iron", THROWN)
    kind("convergence/spears", "spear", "netherite", SPEARS, right=False, replaces=[x for x in MATERIALS if x not in OWN["spear"]])
    kind("convergence/longswords", "longsword", "iron", LONGSWORDS, replaces=[x for x in MATERIALS if x not in OWN["longsword"]])

    # Fight Club gives a charged spear only the damage of a normal blow, for a full second of waiting: here it is twice that
    with zipfile.ZipFile(glob.glob(os.path.join(g.mods_dir, "fight_club-*.jar"))[0]) as z:
        for m in OWN["spear"]:
            f = f"data/fight_club/weapons/{m}/spear.json"
            o = json.loads(z.read(f)); o["charge_damage"] = 2 * o["attack_damage"]
            g.file(f, o)

    # one answer to how these are swung, whatever order the mods load in: Better Combat's own
    for i, way in (("trident", "trident"), ("mace", "vanilla_mace")):
        g.file(f"data/minecraft/weapon_attributes/{i}.json", {"parent": f"bettercombat:{way}"})

    no_block = json.load(open(os.path.join(HERE, "..", "no_block.json"), encoding="utf-8"))
    g.tag("item", "weaponarts:no_block", sorted(i for i in no_block if i.split(":")[0] in g.loaded))

    # ---- its own weapons
    for w in ("dagger", "longsword", "spear"):
        for m in MATERIALS:
            i = F + (f"{m}/{w}" if "/" in m else f"{m}_{w}")
            if m in OWN.get(w, []): continue
            g.tag("item", "c:hidden_from_recipe_viewers", [i])
            for rid in (i, i.replace("oreganized/electrum/", "oreganized/electrum_")):
                if rid in g.orig_index and rid not in g.written: g.disable(rid)
    handle = "create_wt:handle"
    def forged(name, start, steps, result):
        def step(kind, *more): return {"type": f"create:{kind}", "ingredients": [g.I(start), *map(g.I, more)], "results": [g.res(start)]}
        g.write(f"convergence:sequenced_assembly/{name}", {"type": "create:sequenced_assembly", "ingredient": g.I(start), "loops": 1,
                "results": [g.res(result)], "sequence": [step(*s) for s in steps], "transitional_item": {"id": start}})
    for m in ("iron", "diamond"):
        blade = f"create_wt:{m}_sword_head"
        g.need(blade, handle)
        # a longsword: a second blade forged onto the first; a spear: a blade on two handles. The blade comes first: Create picks the recipe by the first step
        g.disable(F + f"{m}_longsword"); g.disable(F + f"{m}_spear")
        forged(f"{m}_longsword", blade, [("deploying", blade), ("pressing",), ("deploying", handle)], F + f"{m}_longsword")
        forged(f"{m}_spear", handle, [("deploying", blade), ("deploying", handle), ("pressing",)], F + f"{m}_spear")
    print(f"  fight club: {len(KNIVES) + len(THROWN)} daggers, {len(SPEARS)} spear, {len(LONGSWORDS)} longswords of the pack; {sum(map(len, OWN.values()))} of its own")
