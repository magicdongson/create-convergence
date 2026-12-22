"""The Big Picture: a flowchart of the whole pack, from the first Andesite Alloy to the Creative Blaze Cake.
Pick milestones in NODES; the arrows, columns and positions are worked out from the quests' real dependencies.
gen_quests.py calls build() after it has added the links between chapters."""
import collections
from quest_engine import *  # noqa
import quest_engine as E

TECH, MAGIC, WILD, SKY, POWER, BOSS, GOLD = (222, 166, 74), (186, 120, 235), (120, 205, 110), (100, 195, 230), (235, 120, 75), (230, 75, 75), (255, 220, 110)
NODES = {  # group colour, starting height (small = top), quests
    "Magic": (MAGIC, 0, "ar.gem ar.imbue ar.apparatus ar.archmage th.book th.crucible th.thaumium th.matrix tc.assembler th.exchange m.essence m.book m.mithril m.rune m.core m.orb s.orbs wz.caster ia.powder ia.rifle"),
    "Create": (TECH, 5, "a.alloy a.casing a.press a.crush a.wolfram b.brass b.casing b.precision b.crafter t.terminal d.saw x.arm"),
    "Electricity": (POWER, 6, "e.cap e.motor e.electrum e.tesla"),
    "Flight": (SKY, 7, "k.assembler k.gyro k.levitite k.envelope v.sail"),
    "Survival and exploring": (WILD, 9, "w.start p.pack f.amber f.core f.coral f.horn f.talon f.chorus f.armor l.canteen l.purified l.coat x.pot x.lender z.intro z.ingot n.intro n.horse"),
    "Bosses": (BOSS, 5, "g.intro boss.desert.kill boss.abyss.kill boss.mech.kill boss.storm.kill boss.cursed.kill boss.flame.kill boss.monstrous.kill boss.void.kill boss.firelord"),
    "The end": (GOLD, 5, "c.cake c.done"),
}
SIZE = {"w.start": 1.5, "b.brass": 1.5, "b.precision": 1.75, "g.intro": 1.75, "c.cake": 3.0, "c.done": 1.75, "m.essence": 1.25, "k.levitite": 1.25, "e.electrum": 1.25}
NAME = {"w.start": "Start here", "g.intro": "The Boss Gauntlet", "s.orbs": "School Orbs", "c.done": "Pack complete", "th.exchange": "Magic Exchange", "l.purified": "Clean Water",
        "x.lender": "Boss Cooking", "n.horse": "Better Horses", "z.intro": "Harder Nights", "n.intro": "New Biomes", "x.pot": "Cooking Pot", "v.sail": "Sails and Wind", "f.armor": "Fossil Armor", "z.ingot": "Bostrox",
        "th.thaumium": "Thaumium", "l.coat": "Warm Coat", "k.envelope": "Airships", "p.pack": "Backpack", "e.electrum": "Electrum", "d.saw": "Framed Blocks", "c.cake": "Creative Blaze Cake"}
U, COL, ROW = 32, 3.6, 2.5  # art pixels per grid unit, column step, smallest row step


def build():
    quests = {q["key"]: q for c in E.CH for q in c["quests"]}
    group = {k: g for g, (_, _, ks) in NODES.items() for k in ks.split()}
    deps = {k: set(q["deps"]) for k, q in quests.items()}
    deps["a.alloy"] = {"w.start"}
    memo = {}

    def up(k):
        if k not in memo:
            memo[k] = set(deps[k]).union(*(up(d) for d in deps[k]))
        return memo[k]

    par = {}
    for k in group:
        a = up(k) & set(group)
        par[k] = [x for x in sorted(a) if not any(x in up(y) for y in a)]  # only the direct step
    kids = collections.defaultdict(list)
    for k, ps in par.items():
        for p in ps:
            kids[p].append(k)
    order = sorted(group, key=lambda k: len(up(k) & set(group)))
    col = {}
    for k in order:
        col[k] = 1 + max((col[p] for p in par[k]), default=-1)
    for k in reversed(order):  # things only needed later sit just before their use, so lines stay short
        if kids[k] and group[k] in ("Survival and exploring", "Electricity", "Flight", "Magic") and k != "w.start":
            col[k] = max(col[k], min(col[c] for c in kids[k]) - 1)
    # long lines get waypoints, so they pass between quests instead of through them
    chain, layers, start = {}, collections.defaultdict(list), {}
    for k in order:
        layers[col[k]].append(k)
        start[k] = NODES[group[k]][1]
    segs = []
    for k in order:
        for p in par[k]:
            path = [p]
            for c in range(col[p] + 1, col[k]):
                w = ("way", p, c)  # shared by every line out of p: they run as one trunk and split at the end
                if w not in start:
                    start[w] = (start[p] + start[k]) / 2
                    layers[c].append(w)
                    col[w] = c
                path.append(w)
            path.append(k)
            chain[p, k] = path
            segs += [s for s in zip(path, path[1:]) if s not in segs]
    left, right = collections.defaultdict(list), collections.defaultdict(list)
    for a, b in segs:
        left[b].append(a)
        right[a].append(b)
    n = max(layers) + 1
    for c in layers:
        layers[c].sort(key=lambda k: (start[k], str(k)))
    at = {}

    def number():
        for c in layers:
            for i, k in enumerate(layers[c]):
                at[k] = i

    def crossings():
        t = 0
        for c in range(n - 1):
            s = [(at[a], at[b]) for a in layers[c] for b in right[a]]
            t += sum((x[0] - y[0]) * (x[1] - y[1]) < 0 for i, x in enumerate(s) for y in s[i + 1:])
        return t

    number()
    best = (crossings(), {c: list(v) for c, v in layers.items()})
    for sweep in range(60):
        fwd = sweep % 2 == 0
        for c in (range(1, n) if fwd else range(n - 2, -1, -1)):
            near = left if fwd else right
            layers[c].sort(key=lambda k: sum(at[x] for x in near[k]) / len(near[k]) if near[k] else at[k])
            for i, k in enumerate(layers[c]):
                at[k] = i
        better = True
        while better:  # swap neighbours while that removes crossings
            better = False
            for c in range(n):
                for i in range(len(layers[c]) - 1):
                    a, b = layers[c][i:i + 2]
                    d = sum((at[x] - at[y] > 0) - (at[x] - at[y] < 0) for side in (left, right) for x in side[a] for y in side[b])
                    if d > 0:
                        layers[c][i:i + 2] = [b, a]
                        at[a], at[b] = i + 1, i
                        better = True
        if crossings() < best[0]:
            best = (crossings(), {c: list(v) for c, v in layers.items()})
    layers = best[1]
    size = lambda k: SIZE.get(k, 1.0) if isinstance(k, str) else 0
    gap = lambda a, b: (1.0 if not (size(a) and size(b)) else ROW) + max(0, size(a) - 1) / 2 + max(0, size(b) - 1) / 2 + (0.9 if size(a) and not size(b) else 0) + (0.4 if size(a) >= 1.5 else 0)
    y = {k: i * ROW - len(layers[c]) * ROW / 2 for c in layers for i, k in enumerate(layers[c])}
    for step in range(400):  # pull towards what each node is joined to, keeping order and spacing
        for c in range(n):
            ks = layers[c]
            want = [sum(y[x] for x in left[k] + right[k]) / len(left[k] + right[k]) if left[k] + right[k] else y[k] for k in ks]
            blocks = []  # nearest positions that respect the gaps
            off = 0
            for i, k in enumerate(ks):
                off += gap(ks[i - 1], k) if i else 0
                blocks.append([want[i] - off, 1, [(k, off)]])
                while len(blocks) > 1 and blocks[-2][0] > blocks[-1][0]:
                    v, m, z = blocks.pop()
                    b = blocks[-1]
                    b[0] = (b[0] * b[1] + v * m) / (b[1] + m)
                    b[1] += m
                    b[2] += z
            for v, _, z in blocks:
                for k, o in z:
                    y[k] += 0.5 * (v + o - y[k])
    x = {k: col[k] * COL + (1.2 if k == "c.cake" else 2.4 if k == "c.done" else 0) for k in y}
    y = {k: round(v * 4) / 4 if isinstance(k, str) else v for k, v in y.items()}
    x0, y0 = -2.0, min(y.values()) - 2.0
    W, H = int((max(x.values()) + 2.5 - x0) * U), int((max(y.values()) + 3.6 - y0) * U)
    im = art.Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = art.ImageDraw.Draw(im)
    px = lambda k: ((x[k] - x0) * U, (y[k] - y0) * U)
    shade = lambda c, f: tuple(min(255, int(v * f)) for v in c) + (255,)
    drawn = []
    for a, b in segs:
        (ax, ay), (bx, by) = px(a), px(b)
        src = a if isinstance(a, str) else a[1]
        c = NODES[group[src]][0] if b != "c.cake" else GOLD
        m = (ax + bx) / 2
        pts = [((1 - t) ** 3 * ax + 3 * t * (1 - t) ** 2 * m + 3 * t * t * (1 - t) * m + t ** 3 * bx,
                (1 - t) ** 3 * ay + 3 * t * (1 - t) ** 2 * ay + 3 * t * t * (1 - t) * by + t ** 3 * by) for t in [i / 32 for i in range(33)]]
        drawn.append((pts, c, b))
    for w, f in ((9, 0.12), (6, 0.5), (2, 1.15)):  # dark edge, body, bright core
        for pts, c, _ in drawn:
            d.line(pts, fill=shade(c, f), width=w, joint="curve")
    for pts, c, b in drawn:  # an arrow head where a line reaches a quest
        if isinstance(b, str):
            tip = px(b)[0] - size(b) * U * 3 / 7 - 3
            ty = px(b)[1]
            d.polygon([(tip - 11, ty - 8), (tip, ty), (tip - 11, ty + 8)], fill=shade(c, 0.12))
            d.polygon([(tip - 9, ty - 5), (tip - 2, ty), (tip - 9, ty + 5)], fill=shade(NODES[group[b]][0], 1.2))
    for k in group:
        cx, cy = px(k)
        q, c = quests[k], NODES[group[k]][0]
        r = size(k) * U * 3 / 7
        t = NAME.get(k) or q["title"] or nice(q["task"].split(":", 1)[1].split("*")[0].split("+")[0])
        t = strip_codes(t).replace("Defeat the ", "").replace("Defeat ", "")
        big = 2 if size(k) >= 1.5 else 1
        for i, w in enumerate(art.wrap(t, 13)):
            tw, ty = art.text_w(w, big), int(cy + r + 5 + i * 10 * big)
            d.rectangle((cx - tw / 2 - 3, ty - 2, cx + tw / 2 + 2, ty + 8 * big), fill=(22, 20, 24, 225))
            art.text_c(im, int(cx), ty, w, tuple(min(255, int(v * 0.5 + 128)) for v in c), big)
    lx = 24
    for g, (c, _, _) in NODES.items():  # what the colours mean
        d.rectangle((lx, H - 34, lx + 16, H - 18), fill=shade(c, 1), outline=(20, 18, 16, 255))
        art.text(im, lx + 24, H - 34, g, art.CREAM, 2)
        lx += 24 + art.text_w(g, 2) + 40
    art._save(im, "flowchart")

    def look(k):
        q = quests[k]
        s = q["sh"] or ("octagon" if q["task"].startswith("kill") else "gear" if size(k) >= 1.5 else "hexagon" if size(k) > 1 else "rsquare")
        return {"shape": s, "size": float(size(k))}

    chapter("flow", "&6The Big Picture", "create:creative_blaze_cake", "guide", "The whole pack, start to finish", [],
            accent=GOLD, icons=["create:andesite_alloy", "create:creative_blaze_cake"], extra_images=[("flowchart", x0, y0, W / U)],
            links=[(k, round(x[k], 3), y[k], look(k)) for k in group])
    return best[0], sorted(k for k in group if not par[k]), len(chain)
