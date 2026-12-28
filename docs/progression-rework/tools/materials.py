"""Every metal, gem, magic material and component: age, sources, and which later ages use it.

    python materials.py BUILD_DIR > table.txt
Candidates: c:ingots/*, c:gems/*, c:raw_materials/*, and the hand-picked components in EXTRA. One item per tag (the pack keeps one of each metal).
"""
import collections, json, re, sys
from packdata import load, expand
from ways import build
from dependency_graph import MADE, ages
from ages import place

METALS = """irons_spellbooks:arcane_ingot betterend:thallasium_ingot betterend:terminite_ingot betterend:aeternium_ingot betternether:cincinnasite_ingot cataclysm:black_steel_ingot cataclysm:ancient_metal_ingot cataclysm:ignitium_ingot
cataclysm:cursium_ingot cataclysm:witherite_ingot advancednetherite:netherite_iron_ingot advancednetherite:netherite_gold_ingot advancednetherite:netherite_emerald_ingot advancednetherite:netherite_diamond_ingot legendary_monsters:molten_metal_ingot upfall:kairite_gear upfall:kairite_dust""".split()
EXTRA = """create:andesite_alloy create:andesite_casing create:copper_casing create:brass_casing create:railway_casing create:electron_tube create:precision_mechanism create:sturdy_sheet create:rose_quartz create:polished_rose_quartz create:blaze_cake
simulated:gyroscopic_mechanism createaddition:capacitor createaddition:copper_spool createaddition:electrum_wire createaddition:electrum_spool subterrous:wolfram_rod immersiveengineering:component_iron immersiveengineering:component_steel
immersiveengineering:component_electronic immersiveengineering:component_electronic_adv immersiveengineering:coal_coke immersiveengineering:light_engineering immersiveengineering:heavy_engineering irons_spellbooks:arcane_essence irons_spellbooks:energized_core irons_spellbooks:cinder_essence irons_spellbooks:upgrade_orb
irons_spellbooks:mithril_weave irons_spellbooks:magic_cloth irons_spellbooks:divine_soulshard irons_spellbooks:dragonskin thaumaturge:salis_mundus thaumaturge:mechanism_simple thaumaturge:mechanism_complex thaumaturge:fabric thaumaturge:void_seed thaumaturge:primordial_pearl
occultism:spirit_attuned_gem occultism:marid_essence occultism:afrit_essence ars_nouveau:magebloom_fiber ars_nouveau:wilden_tribute ars_nouveau:manipulation_essence ars_nouveau:arcane_core create_wizardry:arcane_casing create_thaumaturgy:thaumic_mechanism
aeronautics:levitite aeronautics:end_stone_powder protection_pixel:alloyarmorplate protection_pixel:heatoverlockingmechanism protection_pixel:armorplatekit minecraft:nether_star minecraft:echo_shard minecraft:shulker_shell minecraft:blaze_rod minecraft:ghast_tear minecraft:heart_of_the_sea minecraft:netherite_scrap
cataclysm:essence_of_the_storm cataclysm:monstrous_horn cataclysm:void_core cataclysm:lacrima cataclysm:gauntlet_of_guard cataclysm:abyssal_egg ec_ad:raptor_talon ec_ad:obsidian_horn ec_ad:coral_rib ec_ad:lush_core ec_ad:chorus_fossil ec_ad:sculk_toxin
supergear:convergent_alloy supergear:convergence_core upfall:fold_heart legendary_monsters:portal_shard legendary_monsters:corrupted_soul legendary_monsters:withered_bone undead_revamp2:heavytooth undead_revamp2:huntereye undead_revamp2:acidsack""".split()
SHAPE = re.compile(r"(_block|_nugget|_dust|_sheet|_plate|_wire|_rod|_stick|_slab|_stairs|_gear|crushed_|raw_|molten_)")


def rows(p, w, age):
    seen, out = set(), []
    for t in sorted(p.tags["item"]):
        m = re.match(r"c:(ingots|gems|raw_materials)/([a-z_0-9]+)$", t)
        if m:
            for x in sorted(expand(p, t, "item")):
                if x not in seen and x in p.items and x in age: seen.add(x); out.append((m[1], x))
    for x in METALS:
        if x not in seen: seen.add(x); out.append(("ingots", x))
    for x in EXTRA:
        if x not in seen: seen.add(x); out.append(("component", x))
    return out


def main():
    p = load(sys.argv[1]); w = build(p); age, how, _ = ages(w, True)
    index = collections.defaultdict(list)
    for i, (rid, kind, needs, outs) in enumerate(w.all):
        if kind in MADE: continue
        for n in needs:
            if len(n) <= 12:
                for x in n: index[x].append(i)

    def users(x):
        """Results per age, looking through plain changes of shape (block, nugget, sheet, dust, molten)."""
        got, todo, seen = collections.defaultdict(set), [x], {x}
        stem = re.sub(r"(_ingot|raw_|_gem|ingot_)", "", x.split(":")[1])
        while todo:
            y = todo.pop()
            for i in index[y]:
                for o in w.all[i][3]:
                    if o in seen or o not in age: continue
                    same = stem in o and SHAPE.search(o)
                    if same: seen.add(o); todo.append(o)
                    else: got[age[o]].add(o)
        return got
    PLACE = {"overworld": "Overworld", "nether": "Nether", "end": "End", "outer_lands": "Outer Lands", "upfall": "Upfall"}

    def source(x):
        """Where it comes from first: ore, then recipe, then mob, then chest."""
        ways_ = [w.all[i][:2] for i in w.by[x]]
        raw = {x, x.replace("_ingot", "").replace("ingot_", "raw_")} | {o for o in p.items if o.split(":")[0] == x.split(":")[0] and re.search(r"(raw_|ore_|_ore)", o) and re.sub(r"_ingot|ingot_|_gem|_shard", "", x.split(":")[1]) in o}
        ore = sorted({PLACE[place(w.all[i][0])] for o in raw for i in w.by[o] if w.all[i][1] == "world"})
        out = []
        if ore: out.append("ore or block: " + ", ".join(ore))
        craft = [r for r, k in ways_ if k not in MADE and not re.search(r"block|nugget|compact|storage|merge|smelting|blasting|dust|raw|crystallize|irons_original|crushing/|crusher/", r)]
        craft.sort(key=lambda r: (p.src.get(r) != "convergence", len(r)))
        out += [f"`{r}`" for r in craft[:2]]
        out += [f"mob `{r[5:]}`" for r, k in ways_ if k == "loot" and "entities/" in r][:0 if len(out) > 1 else 2]
        out += [f"chest `{r[5:]}`" for r, k in ways_ if k == "loot" and "entities/" not in r][:0 if out else 2]
        if not out: out = [f"`{r}`" for r, k in ways_[:1]] if ways_ else ["none"]
        return "; ".join(out)
    last, alive = None, collections.defaultdict(list)
    TITLE = {"gems": "Gems and crystals", "ingots": "Metals and alloys", "component": "Components, magic materials and trophies"}
    for kind, x in sorted((r for r in rows(p, w, age) if r[0] != "raw_materials"), key=lambda r: (["ingots", "gems", "component"].index(r[0]), age.get(r[1], 9), r[1])):
        if kind != last: print(f"\n### {TITLE[kind]}\n\n| Item | Id | Age | Sources | Direct uses | Used in later ages, for example |\n|---|---|---|---|---|---|"); last = kind
        u, a = users(x), age.get(x)
        skip = lambda o: o.startswith(("mob:", "fluid:")) or re.search(r"nugget|crushed_raw|slag|enchanted_book|spawn_egg|_slab|_stairs|_wall", o)
        n = {k: sorted((o for o in v if not skip(o)), key=lambda o: (len(o), o)) for k, v in u.items()}
        later = [k for k in sorted(n) if n[k] and a is not None and k > a]
        eg = "; ".join(f"{k}: " + ", ".join(f"`{o}`" for o in n[k][:2]) for k in later) or ("top of the pack" if a == 7 else "**nothing**")
        print(f"| {p.names.get(x, x)} | `{x}` | {a} | {source(x)} | {sum(map(len, n.values()))} | {eg} |")

if __name__ == "__main__": main()
