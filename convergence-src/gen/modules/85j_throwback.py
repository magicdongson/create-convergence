"""Throwback's materials: what the pack already has is taken out of its recipes and out of the item list, the rest is made with
Create's machines in the age it belongs to. World, chests and code are in the mod `throwbackfit`; the table with every reason is
docs/progression-rework/additions/tbworld.md.

Ruby is BetterNether's nether ruby, mahogany is Nature's Spirit's, the bandage Legendary Survival Overhaul's, reptile meat Flavor
Buffs'. Nothing here reads or copies a file of Throwback except its recipes, and those from the player's own jar."""
import glob, json, os, re, zipfile
REQUIRES = ["throwback", "create", "betternether", "natures_spirit", "legendarysurvivaloverhaul"]
T, C, MC, RUBY = "throwback:", "convergence:", "minecraft:", "betternether:nether_ruby"

# made in the Mechanical Crafter instead of by hand (the shape stays). Its parts decide the age
MACHINE = """blood_gold_axe_recipe blood_gold_hoe_recipe blood_gold_pickaxe_recipe blood_gold_shovel_recipe blood_gold_spear_recipe
blood_gold_sword_recipe blood_gold_wand_recipe blood_gold_repeater_crafting netherite_repeater_crafting diamond_slingshot_craft
fossi_l_chain_leggings_recipe fossil_boots_recipe fossil_headgear_recipe fossil_plate_recipe frigid_bascinet_craft frigid_boots_craft
frigid_plate_craft redstone_boots redstone_chestplate redstone_helmet redstone_leggings redstone_coil_recipe emerald_wand_recipe
ruby_wand_recipe forbidden_idol_craft feuerstern_craft seismic_blade_craft shellshocker_craft tidal_tome_craft the_seer_wand_recipe
power_scarf_crafting experience_pearl_craft glintblade_craft inferno_arrow_craft""".split()


def build(g):
    ours = {rid for rid in g.orig_index if rid.startswith(T)}

    # ---- the same thing twice
    merged = {"ruby": RUBY, "ruby_ore": RUBY + "_ore", "ruby_block": RUBY + "_block", "bandage": "legendarysurvivaloverhaul:bandage"}
    if g.has("flavorbuffs"):
        merged |= {"reptile_meat": "flavorbuffs:raw_reptile_meat", "cooked_reptile_meat": "flavorbuffs:cooked_reptile_meat"}
    merged |= {"mahogany_" + p: "natures_spirit:mahogany_" + p for p in "log wood planks leaves sapling stairs slab fence fence_gate button pressure_plate".split()}
    merged |= {"stripped_mahogany_" + p: "natures_spirit:stripped_mahogany_" + p for p in ("log", "wood")}
    merged |= {"ruby_tool_" + p: f"{RUBY}_{p}" for p in "pickaxe axe shovel hoe sword".split()}
    merged |= {"ruby_armor_armor_" + p: f"{RUBY}_{p}" for p in "helmet chestplate leggings boots".split()}
    g.need(*merged.values(), *(T + n for n in merged))
    gone = {T + n: to for n, to in merged.items()}
    done = set()
    for rid in sorted(ours):
        r = g.orig(rid)
        res = r.get("result")
        if (res.get("id") if isinstance(res, dict) else res) in gone or rid in (T + "ruby_ore_smelting", T + "mahogany_stick_recipe"):
            g.disable(rid)
            done.add(rid)
    with zipfile.ZipFile(glob.glob(os.path.join(g.mods_dir, "throwback-*.jar"))[0]) as z:  # "any planks" and the like do not name them either
        for n in z.namelist():
            m = re.match(r"data/([a-z_]+)/tags/item/(.+)\.json$", n)
            values = [v if isinstance(v, str) else v["id"] for v in json.loads(z.read(n))["values"]] if m else []
            if m and set(values) & set(gone):
                g.untag("item", f"{m[1]}:{m[2]}", sorted(set(values) & set(gone)))

    # Create makes cutting recipes for every wood by its names while the game starts. Nature's Spirit's mahogany gets the same
    # ones, so Throwback's go. Mod data lies above Create's own pack of them. A file and not g.disable: they are in no jar
    m, sm, p = "mahogany_", "stripped_mahogany_", "mahogany_planks_to_mahogany_"
    for n in [f"{m}{x}_to_{sm}{x}" for x in ("log", "wood")] + [f"{sm}{x}_to_{m}planks" for x in ("log", "wood")] + \
             [p + x for x in "stairs slab fence fence_gate button pressure_plate".split()]:
        g.file(f"data/create/recipe/cutting/runtime_generated/compat/throwback/{n}.json", {"neoforge:conditions": [{"type": "neoforge:false"}],
               "type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:barrier"}], "result": {"id": "minecraft:barrier"}})

    def swap(r):
        """The pack's own materials in a recipe of Throwback."""
        return json.loads(re.sub(r'"(throwback:[a-z_0-9]+)"', lambda m: f'"{gone.get(m[1], m[1])}"', json.dumps(r)))

    def edit(name, r):
        done.add(T + name)
        g.write(T + name, r)

    # ---- by machine, by age
    for n in MACHINE:
        edit(n, g.mechify(swap(g.orig(T + n))))
    legs = T + "frigid_armor_leggings"  # it was shapeless, and so made from any seven scraps lying in the grid
    edit("frigid_leggings_craft", g.mech(["SSS", "S S", "S S"], {"S": T + "frigid_scraps"}, legs))
    tribal = {"tribal_boots", "tribal_legs", "tribal_mask", "tribal_plate"}
    for n in sorted(tribal):
        edit(n, swap(g.orig(T + n)))

    def mix(name, needs, out, count=1, heat=None, **more):
        r = {"type": "create:mixing", "ingredients": [g.I(x) for x in needs] + more.pop("fluids", []), "results": [g.res(out, count)], **more}
        if heat:
            r["heat_requirement"] = heat
        g.write(C + "mixing/" + name, r)

    def crush(name, item, results, time=250):
        g.write(C + "crushing/" + name, {"type": "create:crushing", "ingredients": [g.I(item)], "processing_time": time, "results": results})

    def press(name, needs, out, count=1, heat=None):
        g.write(C + "compacting/" + name, {"type": "create:compacting", "ingredients": [g.I(x) for x in needs], "results": [g.res(out, count)], **({"heat_requirement": heat} if heat else {})})

    # Age II: fossils. Break or crush the block, wash the find, press the clean pieces
    g.disable(T + "sturdy_fossil_recipe")
    g.disable(T + "fossil_bar_recipe")
    done |= {T + "sturdy_fossil_recipe", T + "fossil_bar_recipe"}
    crush("fossil_block", T + "fossil_block", [g.res(T + "desert_fossil", 4), g.res(T + "desert_fossil", 1, .5), g.res(MC + "bone_meal", 2, .5)])
    g.write(C + "splashing/sturdy_fossil", {"type": "create:splashing", "ingredients": [g.I(T + "desert_fossil")], "results": [g.res(T + "sturdy_fossil"), g.res(MC + "sand", 1, .25)]})
    press("fossil_bar", [T + "sturdy_fossil"] * 4, T + "fossil_bar")
    crush("thunderstone_ore", T + "thunderstone_ore", [g.res(T + "thunderstone", 2), g.res(T + "thunderstone", 1, .5), g.res("create:experience_nugget", 1, .75)])
    for a in ("limestone", "niveus"):  # the rocks of the caves give what their colour promises
        extra = {"limestone": (MC + "gold_nugget", .12), "niveus": (MC + "snowball", .25)}[a]
        crush(a, T + a, [g.res(MC + "gravel" if a == "niveus" else MC + "sand"), g.res(extra[0], 1, extra[1])], 150)

    # frigid armor came back whole from a dismantled piece, however worn: crushing gives about half
    for n, piece, scraps in (("bascinet", "helmet", 5), ("plate", "chestplate", 8), ("leggings", "leggings", 7), ("boots", "boots", 4)):
        g.disable(f"{T}frigid_{n}_dismantle")
        done.add(f"{T}frigid_{n}_dismantle")
        crush("frigid_" + piece, f"{T}frigid_armor_{piece}", [g.res(T + "frigid_scraps", scraps // 2), g.res(T + "frigid_scraps", 1, .5)])

    # Age II: organic mass, nine odds and ends stirred together with milk
    g.disable(T + "organic_mass_recipe")
    done.add(T + "organic_mass_recipe")
    mix("organic_mass", ["#throwback:eye", T + "jungle_spores", MC + "slime_ball", MC + "sugar", "#minecraft:leaves", MC + "rotten_flesh", "#c:eggs", "#c:mushrooms"], T + "organic_mass", 2,
        fluids=[{"type": "fluid_tag", "fluid_tag": "c:milk", "amount": 250}])

    # Age IV: blood gold, from the Hellmuncher. Seven armor pieces had no recipe at all
    g.disable(T + "blood_gold_recipe")
    done.add(T + "blood_gold_recipe")
    bar = T + "blood_gold_bar"
    mix("blood_gold_bar", [MC + "gold_ingot"] * 4 + [T + "blood_of_the_devourer"] * 4, bar, 2, "heated")
    for name, pat in {"armor_chestplate": ["B B", "BBB", "BBB"], "armor_leggings": ["BBB", "B B", "B B"], "armor_boots": ["B B", "B B"],
                      "helmet_helmet": ["BBB", "B B"], "headgear_helmet": ["BGB", "B B"], "mask_helmet": ["BBB", "BLB"]}.items():
        key = {"B": bar, "G": "#c:ingots/gold", "L": "#c:leathers"}
        g.write(f"{C}mechanical_crafting/blood_gold_{name}", g.mech(pat, {k: v for k, v in key.items() if k in "".join(pat)}, f"{T}blood_gold_{name}"))
    if g.has("irons_spellbooks"):  # its use outside its own gear: one bar does the work of eight vials
        mix("blood_rune_from_blood_gold", ["irons_spellbooks:blank_rune", bar], "irons_spellbooks:blood_rune", 1, "heated")
        r = g.orig(T + "mana_crystal_crafting")  # more mana for ever: not for lapis and one gold ingot
        r["key"][next(k for k, v in r["key"].items() if v.get("item") == MC + "gold_ingot")] = {"item": "irons_spellbooks:arcane_ingot"}
        edit("mana_crystal_crafting", g.mechify(r))

    # its three guns are retired (throwbackfit/Retired.java), and nothing else shoots their bullets
    for n in ("musket_balls", "diamond_bullets", "ap_rounds"):
        g.disable(f"{T}{n}_craft")
        done.add(f"{T}{n}_craft")
    g.write(C + "frostbite_arrow", g.shaped(["I", "S", "F"], {"I": T + "ice_shard", "S": MC + "stick", "F": MC + "feather"}, T + "frostbite_arrow_item", 4))  # it had no recipe
    r = g.orig(T + "pauldron_craft")
    r["key"] = {k: g.I("create:iron_sheet") for k in r["key"]}
    edit("pauldron_craft", r)

    # ---- stone that is only stone
    for n in ("polished_basalt_stairs_craft", "polished_basalt_brick_stairs_craft"):  # six blocks gave one stair
        r = g.orig(T + n)
        r["result"]["count"] = 4
        edit(n, r)
    for n in ("polished_basalt_wall_cut", "polished_basalt_brick_wall_cut"):  # one block gave two walls
        r = g.orig(T + n)
        r["result"]["count"] = 1
        edit(n, r)

    # ---- the kitchen
    for raw, cooked in (("bug_meat", "cooked_bug_meat"), ("spiketail_leg", "cooked_spiketail_leg")):
        have = {json.dumps(g.orig(r)["type"]) for r in ours if (g.orig(r).get("result") or {}).get("id") == T + cooked}
        for kind, time in (("smelting", 200), ("smoking", 100), ("campfire_cooking", 600)):
            if f'"minecraft:{kind}"' not in have:
                g.write(f"{C}{kind}/{cooked}", {"type": MC + kind, "category": "food", "ingredient": g.I(T + raw), "result": {"id": T + cooked}, "experience": .35, "cookingtime": time})
    if g.has("flavorbuffs"):
        for t, i in (("c:foods/raw_meat", ("bug_meat", "spiketail_leg")), ("c:foods/cooked_meat", ("cooked_bug_meat", "cooked_spiketail_leg"))):
            g.tag("item", t, [T + x for x in i])

    # ---- nothing may be left that names something the pack does not show
    for rid in sorted(ours - done):
        left = set(re.findall(r'"(throwback:[a-z_0-9]+)"', json.dumps(g.orig(rid)))) & set(gone)
        if left:
            raise SystemExit(f"{rid} still names {left}")
