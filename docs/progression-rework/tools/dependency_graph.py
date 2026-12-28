"""Builds dependency-graph.json from the live recipes: what each goal of the pack is made from, back to the raw finds.

    python dependency_graph.py BUILD_DIR OUT.json

BUILD_DIR is what gen/run.py writes. age: the first planned age in which the item can be had when every part of ages.FLOOR
keeps its planned age. earliest: the first age by recipes alone (0 Overworld, 2 Nether, 4 Outer Lands, 5 End or Upfall, 6 a boss
of the gauntlet), chests ignored. Where earliest is below age, the design hangs on quests and not on a recipe.
"""
import collections, json, re, sys
from packdata import load
from ways import build, reach
from ages import FLOOR, source_age, place

GOALS = """create:andesite_alloy create:andesite_casing create:mechanical_press create:mechanical_mixer thaumaturge:salis_mundus create:brass_ingot create:brass_casing create:blaze_burner create:precision_mechanism
create:mechanical_crafter create:crushing_wheel create:deployer create:steam_engine subterrous:wolfram_ingot subterrous:wolfram_chestplate immersiveengineering:ingot_steel createaddition:electrum_ingot createaddition:electric_motor createaddition:alternator
createaddition:tesla_coil createaddition:modular_accumulator irons_spellbooks:energized_core minecraft:netherite_ingot minecraft:netherite_chestplate irons_spellbooks:mithril_ingot irons_spellbooks:arcane_ingot
irons_spellbooks:arcane_anvil irons_spellbooks:scroll_forge ars_nouveau:enchanting_apparatus ars_nouveau:imbuement_chamber thaumaturge:infusion_matrix occultism:dimensional_mineshaft occultism:iesnium_ingot thaumaturge:eldritch_eye
simulated:gyroscopic_mechanism aeronautics:levitite minecraft:elytra minecraft:ender_eye minecraft:beacon upfall:skyward_key upfall:halo_frame upfall:nimbusite_ingot cataclysm:ignitium_chestplate cataclysm:burning_ashes cataclysm:abyssal_sacrifice
cataclysm:mech_eye cataclysm:flame_eye cataclysm:abyss_eye cataclysm:void_eye cataclysm:monstrous_eye cataclysm:desert_eye cataclysm:cursed_eye cataclysm:storm_eye
create:creative_blaze_cake supergear:convergent_alloy supergear:convergence_helmet supergear:convergence_chestplate supergear:convergence_leggings supergear:convergence_boots protection_pixel:heatoverlockingmechanism""".split()
MADE = {"loot", "structure", "trade", "world", "break", "access", "code", "bucket"}
FOUND = {"loot", "structure", "trade"}
EARLY = {"overworld": 0, "nether": 2, "outer_lands": 4, "end": 5, "upfall": 5}


def craft_only(w):
    """Chests and structures count only for things nothing else gives."""
    chest = lambda way: way[1] in ("structure", "trade") or way[1] == "loot" and not re.search(r"entities/|gameplay/fishing|archaeology|bartering", way[0])
    template = lambda way: any(o.endswith("smithing_template") for o in way[3])
    natural = {x for x in reach(w, lambda way: not chest(way) or template(way)) if not x.endswith("smithing_template") and x != "minecraft:elytra"}
    out = []
    for rid, kind, needs, outs in w.all:
        if chest((rid, kind, needs, outs)):
            outs = frozenset(outs - natural)
        if outs: out.append((rid, kind, needs, outs))
    return out


class Cut:
    def __init__(self, ways): self.all = ways


def ages(w, planned):
    ways = Cut(craft_only(w))
    age, how = {}, {}
    for a in range(8):
        ban = {i for i, f in FLOOR.items() if f > a} if planned else set()
        def ok(way):
            if way[1] not in MADE or way[1] == "access": return True
            if planned: return way[1] == "code" or source_age(way[0]) <= a
            return way[1] in ("code", "bucket", "break") or EARLY[place(way[0])] <= a or place(way[0]) in ("end", "nether", "outer_lands", "upfall")
        if not planned: ban = {"dim:" + d for d, e in EARLY.items() if e > a} | ({"boss:ender_dragon"} if a < 5 else set())
        have = reach(ways, ok, ban=ban)
        for x, i in have.items():
            if x not in age: age[x] = a; how[x] = i
    return age, how, ways


def main(build_dir, out):
    p = load(build_dir)
    w = build(p)
    age, how, ways = ages(w, True)
    early, _, _ = ages(w, False)
    by = collections.defaultdict(list)
    for i, way in enumerate(ways.all):
        for o in way[3]: by[o].append(i)

    def pick(alts, own):
        a = [x for x in alts if x in age]
        return min(a, key=lambda x: (x != own and age[x], not x.startswith(("minecraft:", "create:")), len(x), x)) if a else None

    def rank(i, x):
        """Prefer the pack's own recipe, then the one whose parts are the latest planned (the intended route), then the shortest id."""
        rid, kind, needs, _ = ways.all[i]
        return (x.split(":")[1].split("_ingot")[0] not in rid, "irons_original" in rid, kind in FOUND, not (p.src.get(rid) == "convergence"), kind in ("world", "break", "access"), len(rid), rid)
    nodes, edges, todo = {}, [], [g for g in GOALS]
    missing = [g for g in GOALS if g not in age]
    while todo:
        x = todo.pop()
        if x in nodes or x not in age: continue
        # recipes that can be made in the item's own age, without needing the item itself
        good = [i for i in by[x] if all(any(n in age and age[n] <= age[x] and n != x for n in alt) for alt in ways.all[i][2]) and (ways.all[i][1] not in MADE or source_age(ways.all[i][0]) <= age[x] or ways.all[i][1] in ("code", "access"))]
        good = good or [how[x]]
        first = how[x]
        best = min(good, key=lambda i: rank(i, x)) if x in GOALS else first
        rid, kind, needs, _ = ways.all[best]
        others = sorted({ways.all[i][0] for i in good if i != best})
        nodes[x] = {"name": p.names.get(x, x), "age": age[x], "earliest": early.get(x), "made_by": rid, "kind": kind, "other_ways": len(others), "others": others[:6]}
        if x in GOALS: nodes[x]["goal"] = True
        for alt in needs:
            y = pick(alt, x)
            if y and y != x:
                edges.append({"from": y, "to": x, "recipe": rid, "choices": len(alt)}); todo.append(y)
    edges.sort(key=lambda e: (e["to"], e["from"]))
    used = collections.Counter()
    for (rid, kind, needs, outs) in w.all:
        if kind in MADE: continue
        for n in needs:
            for y in n:
                if y in nodes: used[y] += 1
    for x in nodes: nodes[x]["used_in"] = used[x]
    json.dump({"about": "Made by docs/progression-rework/tools/dependency_graph.py from the live recipes. See its header for age and earliest.",
               "recipes": len(p.recipes), "nodes": dict(sorted(nodes.items(), key=lambda n: (n[1]["age"], n[0]))), "edges": edges}, open(out, "w", encoding="utf-8", newline="\n"), indent=1, ensure_ascii=False)
    print(len(nodes), "nodes", len(edges), "edges; per age", sorted(collections.Counter(n["age"] for n in nodes.values()).items()), "missing", missing)
    for g in GOALS:
        if g in nodes: n = nodes[g]; print(f"{n['age']} (earliest {n['earliest']})  {g:45} {n['made_by']}  +{n['other_ways']}")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
