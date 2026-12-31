"""Three questions about the finished quest book that quest_audit.py does not ask: is something asked for twice, does a reward skip a
step, does every chapter hang together with the rest?

    python quest_paths.py <build folder> <quests folder> [--json F]

Rewards: for every item the recipe model (ways.py) says what cannot be avoided on the way to it: every way to get it passes there. A step is
an item some quest asks for, a dimension or a tier of pickaxe. A reward skips a step if the way to it needs one that neither the quest's
own task nor any quest before it needs. Ways the model does not know (trades, code) are left out, so a find has to be looked at.
Prints numbers and every find; exit 1 if there is one that stands in none of the lists below. static_check.py runs this as a part of "book"."""
import collections, json, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE); sys.path.insert(0, os.path.join(HERE, "..", "..", "..", "convergence-src"))
from quest_audit import GATE, read

INDEX = {"web", "goals", "flow"}    # pages that only point at other chapters
# (quest id, reward) -> why it may stay
FINE = {
    ("6F7968E8A76EA11F", "minecraft:blaze_rod"): "the ritual of the Unbound Afrit takes netherrack and an Iesnium ingot, so the player has been in the Nether",
    ("6CF8F8859EAE97DE", "create:creative_blaze_cake"): "the last set of the book; the cake quest beside it is meant to follow (quest_rewards.MAY_FINISH)",
}
BASIC = {"minecraft:iron_ingot", "minecraft:copper_ingot", "minecraft:string", "minecraft:stick"}   # the first evening
# eaten, drunk or put on a wound. It helps, and no step can be made from it before its time
USED_UP = re.compile(r"^(legendarysurvivaloverhaul:(plaster|.*_juice)|kaleidoscope_nether:(warped_fruit|blazing_kabob)|oceansdelight:(kelp_encrusted_cod|honey_fried_kelp)|farmers_spell:cinderous_hotpot)$")


def musts(w, steps):
    """{thing: bits of the steps nobody can avoid on the way to it}"""
    import ways
    bit = {x: 1 << n for n, x in enumerate(sorted(steps))}; every = (1 << len(bit)) - 1
    have = ways.reach(w); users = collections.defaultdict(set)
    got = [i for i, way in enumerate(w.all) if all(any(x in have for x in n) for n in way[2])]
    for i in got:
        for n in w.all[i][2]:
            for x in n: users[x].add(i)
    of = collections.defaultdict(list)
    for i in got:
        for o in w.all[i][3]: of[o].append(i)
    must = {x: every for x in have}; cost = {}

    def way(i):
        c = 0
        for n in w.all[i][2]:
            k = every
            for x in n:
                if x in must: k &= must[x]
            c |= k
        return c
    todo, inside = collections.deque(got), set(got)
    while todo:
        i = todo.popleft(); inside.discard(i); c = way(i)
        for o in w.all[i][3]:
            new = must[o] & (c | bit.get(o, 0))
            if new != must[o]:
                must[o] = new
                for u in users[o]:
                    if u not in inside: inside.add(u); todo.append(u)
    return must, bit


def key(t):
    k = t["type"]
    if k == "item": return k, t["item"]["id"], json.dumps(t["item"].get("components"), sort_keys=True)
    if k == "kill": return k, t["entity"], json.dumps(t.get("nbt_filter"), sort_keys=True)
    if k == "advancement": return k, t["advancement"], str(t.get("criterion"))
    if k == "dimension": return k, t["dimension"], ""


def eaten():
    """What the reward tables call a snack or a feast."""
    import quest_rewards
    return quest_rewards.FOOD


def look(build, folder):
    import packdata, ways
    chapters, lang = read(folder); Q = {q["id"]: (c, q) for c in chapters for q in c["quests"] if GATE not in (q["id"], c["id"])}
    pack = packdata.load(build); w = ways.build(pack)

    def name(i):
        c, q = Q[i]; t = (q.get("tasks") or [{}])[0]
        s = lang.get(f"quest.{i}.title") or pack.names.get(t.get("item", {}).get("id"), "") or t.get("entity") or t.get("advancement") or "?"
        return f"{c['filename']}: {re.sub('&.', '', str(s))} ({i})"
    bad, notes = [], []
    # 1. asked twice
    who, lists = collections.defaultdict(list), collections.defaultdict(list)
    for i, (c, q) in Q.items():
        ts = [(key(t), t.get("count") or t.get("value") or 1) for t in q.get("tasks", []) if key(t)]
        for k, n in ts: who[k].append((i, n, len(q["tasks"])))
        if ts: lists[frozenset(ts)].append(i)
    twice = {k: v for k, v in who.items() if len(v) > 1}
    alone = {k: v for k, v in twice.items() if sum(size == 1 for _, _, size in v) > 1}
    same = [v for v in lists.values() if len(v) > 1]
    notes.append(f"objectives: {len(who)}; asked twice: {len(twice)}, always once alone and once in a collection: {len(twice) - len(alone)}; two quests with the same list: {len(same)}")
    bad += [("twice", name(v[0][0]), k[1] + " also in " + ", ".join(name(x[0]) for x in v[1:])) for k, v in alone.items()]
    bad += [("twice", name(v[0]), "same list as " + ", ".join(map(name, v[1:]))) for v in same]
    # 2. rewards that skip a step
    before = {}

    def up(i):
        if i not in before:
            before[i] = {i}
            for d in Q[i][1].get("dependencies", []):
                if d in Q: before[i] |= up(d)
        return before[i]
    sys.setrecursionlimit(5000)
    steps = {t["item"]["id"] for _, q in Q.values() for t in q.get("tasks", []) if t["type"] == "item"} | {x for way in w.all for n in way[2] for x in n if x.startswith(("dim:", "tier:"))}
    must, bit = musts(w, steps); back = {b: x for x, b in bit.items()}
    # what lives where: a creature the quest asks for shows that the player was there
    own = {}
    for i, (c, q) in Q.items():
        b = 0
        for t in q.get("tasks", []):
            if t["type"] == "item": b |= must.get(t["item"]["id"], 0) | bit.get(t["item"]["id"], 0)
            elif t["type"] == "dimension": b |= bit.get("dim:" + t["dimension"].split(":")[-1].replace("the_", ""), 0) | bit.get("dim:" + t["dimension"], 0) | bit.get("dim:" + t["dimension"].split(":")[-1], 0)
        own[i] = b
    seen = skips = meals = basic = 0
    food = packdata.expand(pack, "c:foods") | packdata.expand(pack, "c:drinks") | set(eaten())
    for i, (c, q) in Q.items():
        base = 0
        for x in up(i): base |= own[x]
        for r in q.get("rewards", []):
            if r["type"] != "item": continue
            x = r["item"]["id"]; seen += 1; extra = must.get(x, 0) & ~base & ~bit.get(x, 0)
            miss = [s for b, s in back.items() if b & extra]
            if miss and (x in food or USED_UP.search(x)): meals += 1
            elif miss and set(miss) <= BASIC: basic += 1
            elif miss:
                skips += 1
                bad.append(("skips", name(i), f"{r.get('count', 1)} {x} needs {', '.join(miss)}")) if (i, x) not in FINE else None
            others = [v[0] for k, l in who.items() if k[0] == "item" and k[1] == x for v in l if v[0] != i]
            if others and (i, x) not in FINE: bad.append(("finishes", name(i), x + " finishes " + ", ".join(map(name, others))))
    notes.append(f"item rewards: {seen}; ahead of the way to the quest: {meals} meals, drinks and remedies, {basic} parts that need no more than iron, copper, string or a stick, {skips} others, of which {len([x for x in FINE if x[1] != 'create:creative_blaze_cake'])} looked at and right")
    # 3. pieces
    near = collections.defaultdict(set)
    for i, (c, q) in Q.items():
        for d in q.get("dependencies", []):
            if d in Q: near[i].add(d); near[d].add(i)
    left, parts = {i for i in Q if Q[i][0]["filename"] not in INDEX}, []
    while left:
        s = {left.pop()}; todo = list(s)
        while todo:
            for y in near[todo.pop()] - s: s.add(y); todo.append(y)
        left -= s; parts.append(s)
    parts.sort(key=len, reverse=True)
    lone = parts[1:]
    notes.append(f"quests outside the index pages: {sum(map(len, parts))}; the biggest connected part has {len(parts[0])}; cut off from it: {sum(map(len, lone))} in {len(lone)} parts")
    bad += [("cut off", name(sorted(s)[0]), f"{len(s)} quests of " + ", ".join(sorted({Q[i][0]['filename'] for i in s}))) for s in lone]
    return bad, notes


if __name__ == "__main__":
    bad, notes = look(*sys.argv[1:3])
    if "--json" in sys.argv: json.dump({"found": bad, "note": "; ".join(notes)}, open(sys.argv[sys.argv.index("--json") + 1], "w", encoding="utf-8")); sys.exit(0)
    for k, q, what in sorted(bad): print(f"{k:9} {q}: {what}")
    print("\n".join(notes)); sys.exit(bool(bad))
