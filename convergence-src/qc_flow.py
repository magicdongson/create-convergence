"""The Big Picture: a flowchart of the whole pack, read from top to bottom: the first days and the seven ages.
Pick milestones in NODES and place their sections in STAGES. The rest is worked out from the quests' real dependencies:
lines join quests inside a section, and a quest that needs something from another section shows that quest's icon beside it.
gen_quests.py calls build() after it has added the links between chapters."""
import collections
from quest_engine import *  # noqa
import quest_engine as E

GOLD = (255, 220, 110)
STAGES = [  # top to bottom: number, name, then the sections in the left, middle and right column
    ('', 'First days', [['Farm and kitchen'], ['Survival'], ['Wilds and bags', 'Animals']]),
    ('I', 'Andesite Age', [['Fossils and caves'], ['Andesite Age'], ['The undead']]),
    ('II', 'Brass Age', [['Create extras'], ['Brass Age'], ['Enchanting']]),
    ('III', 'Electric Age', [['The new Nether', 'Gunsmithing'], ['Electric Age'], ['Heavy industry']]),
    ('IV', 'Arcane Age', [['Thaumaturge', "Iron's Spells"], ['Arcane Age', 'Spell machines and guns', 'Magic kitchen'], ['Ars Nouveau', 'Occultism']]),
    ('V', 'Skyward Age', [['The new End'], ['Flight and weather'], ['The Upfall', 'Steam armor']]),
    ('VI', 'The Boss Gauntlet', [['Lairs'], ['Bosses'], ['Boss gear']]),
    ('VII', 'Convergence', [['?'], ['The end'], ['World tiers']]),
]
NODES = {  # section: colour, quests
    'Survival': ((120, 205, 110), 'w.start w.blockxp k.menu l.intro l.canteen l.purifier l.purified l.thermo l.snow l.desert l.sew l.coat l.heater l.cooler l.herbs l.medkit l.heart'),
    'Farm and kitchen': ((165, 215, 60), 'x.board x.stove x.pot x.stew x.pie x.rice x.tomato x.rich x.ocean x.nether x.end x.dragon x.slicer x.sprinkler x.arm x.roost x.vacuum'),
    'Wilds and bags': ((90, 200, 160), 'p.pack p.token p.skins p.augment n.intro n.coconut n.chert n.horse n.cart'),
    'Animals': ((205, 190, 95), 'an.intro an.net an.goop an.hide an.sack an.fur an.antler an.venison an.stew an.mammoth an.fat an.gland'),
    'Fossils and caves': ((225, 205, 130), 'f.amber f.claw f.core f.coral f.horn f.talon f.toxin f.chorus f.wolfarmor f.armor f.lushmace f.archie f.glider f.crusher u.raw u.tools u.citrine u.arkose u.bulwark'),
    'Andesite Age': ((190, 195, 180), 'a.alloy a.pick a.cog a.casing a.wheel a.press a.sheet a.mill a.zinc a.fan a.belt a.drill d.cube d.saw d.copycat b.basin b.firebox b.mixer b.portal b.empty b.burner'),
    'The undead': ((90, 190, 160), 'z.intro z.hunter z.heavy z.tooth z.dagger z.ore z.ingot z.set z.immortal z.somno z.horrors z.prim z.parts'),
    'Thaumaturge': ((150, 130, 255), 'th.book th.scribe th.table th.workbench th.vis th.meter th.goggles th.ore th.quick th.crucible th.brass th.alembic th.thaumium th.void th.armor th.matrix th.golem th.eldritch tc.plating tc.casing tc.turbine tc.assembler tc.engine tc.drill tc.packager th.exchange th.arcana th.hierophant'),
    'Brass Age': ((222, 166, 74), 'b.spout b.tool b.diamond b.brass b.sheet b.casing b.deployer b.tank b.precision b.arm b.vault b.crafter a.crush b.cake b.sturdy a.wolfram'),
    'Ars Nouveau': ((235, 120, 215), 'ar.gem ar.book ar.jar ar.volcanic ar.table ar.imbue ar.thread ar.pedestal ar.core ar.relay ar.apprentice ar.archmage ar.starby ar.drygmy ar.wixie ar.creo ar.ritual ar.flight ar.turret ar.press ar.loom ar.chimera'),
    "Iron's Spells": ((200, 110, 240), 's.book s.scroll s.staff s.pyro s.orbs s.orb.fire s.orb.ice s.orb.lightning s.orb.ender s.orb.blood s.orb.nature'),
    'Electric Age': ((240, 125, 70), 'e.rolling e.wire e.spool e.rod e.cap e.alt e.connector e.motor e.electrum e.electrumwire e.accum e.tesla e.biomass e.component m.core e.bottle e.netherite e.npick'),
    'Heavy industry': ((225, 140, 60), 'ie.intro ie.hammer ie.coke ie.treated ie.blast ie.steel ie.ores ie.bench ie.parts ie.light ie.heavy ie.wires ie.press ie.crusher ie.arc ie.refinery ie.diesel ie.sample ie.excavator ie.drill ie.railgun'),
    'Occultism': ((150, 95, 190), 'oc.intro oc.dream oc.fire oc.wood oc.chalk oc.bowl oc.foliot oc.crusher oc.gem oc.rod oc.goggles oc.pick oc.iesnium oc.djinni oc.storage oc.remote oc.mine oc.miner oc.soul oc.familiar oc.afrit oc.marid'),
    'Steam armor': ((205, 150, 110), 'pp.intro pp.reactor pp.flare pp.lining pp.link pp.plate pp.helm pp.chest pp.legs pp.alloy pp.overlock pp.tosaki pp.jet pp.hook pp.cannon'),
    'Gunsmithing': ((200, 165, 90), 'cg.intro cg.flint cg.paper cg.form cg.blank cg.round cg.revolver cg.pierce cg.shotgun cg.nailgun cg.engine cg.gatling cg.hammer cg.blaze cg.rocket cg.launcher'),
    'Create extras': ((235, 195, 120), 'v.intro v.bearing v.steam v.track v.clutch v.schem v.freeze v.ending t.intro t.link t.terminal t.crafting t.ticker'),
    'Magic kitchen': ((255, 150, 170), 'ek.intro ek.bark ek.soup ek.jam ek.wilden ek.stew ek.chimera ek.honey ek.eknife ek.pot ek.season ek.cheese ek.mithril ek.mknife ek.rune ek.ring ek.orb'),
    'Spell machines and guns': ((165, 125, 235), 'wz.casing wz.pipe wz.mithril wz.sheet wz.siphon wz.channeler wz.caster ia.powder ia.parts ia.flint ia.musket ia.mech ia.six ia.rifle'),
    'Flight and weather': ((100, 195, 230), 'k.assembler k.bearing k.prop k.gyro k.levitite k.envelope k.burner k.wheel k.steer k.sail v.sail v.anem v.green k.gimbal k.eyes be.dragon ar.wither uf.key uf.frame uf.enter'),
    'Enchanting': ((175, 235, 90), 'ei.grind ei.xp ei.hatch ei.lantern ei.printer ei.template ei.upgrade ei.enchanter ei.forger ei.cake'),
    'The new Nether': ((225, 100, 150), 'bn.intro bn.cinc bn.ingot bn.forge bn.armor bn.pick bn.knife bn.ruby bn.rubyarmor bn.city bn.template bn.flame bn.apple bn.herbal bn.naga'),
    'Bosses': ((230, 75, 75), 'g.intro boss.desert.kill boss.abyss.kill boss.mech.kill boss.storm.kill boss.cursed.kill boss.flame.kill boss.monstrous.kill boss.void.kill boss.firelord'),
    'Arcane Age': ((190, 120, 245), 'm.essence m.table m.book m.cauldron m.mithril m.anvil m.arcaneingot m.rune m.orb boss.deadking ar.apparatus'),
    'Boss gear': ((235, 130, 90), 'x.helm x.cursed x.forge x.gauntlet x.elytra x.annihilator x.lender x.leviathan'),
    'Lairs': ((215, 120, 120), 'lm.intro lm.eyes lm.frost lm.moss lm.cloud lm.guardian lm.paladin lm.sentinel lm.nether lm.skeleto lm.fungus lm.lava lm.wither lm.end lm.chorusent lm.mimic lm.obliterator lm.annihilator'),
    'World tiers': ((240, 200, 90), 'wt.intro z.dungeon wt.1 wt.2 wt.3 wt.4 wt.5 wt.6'),
    'The new End': ((170, 170, 245), 'be.intro be.raw be.thal be.dust be.smelter be.term be.tarmor be.knife be.aet be.anvil be.aarmor be.sword be.amber be.crystal be.pedestal be.cryst be.elytra be.eternal be.portal be.slime be.walker be.village'),
    'The end': ((255, 220, 110), 'c.cake c.motor c.energy c.tank c.crate c.done'),
    'The Upfall': ((150, 215, 255), 'uf.source uf.hamlet uf.kairite uf.mask uf.watch uf.glass uf.nimb uf.ntemp uf.narmor uf.compass uf.sceptre uf.shard uf.lev uf.larmor uf.quantum uf.fold uf.warden uf.heart'),
}
SIZE = {"w.start": 1.5, "b.burner": 1.75, "e.tesla": 1.75, "ar.apparatus": 1.75, "m.mithril": 1.25, "ar.wither": 1.25, "boss.monstrous.kill": 1.5, "b.brass": 1.5, "b.precision": 1.75, "g.intro": 1.75, "c.cake": 3.0, "c.done": 1.75, "m.essence": 1.25, "k.levitite": 1.25, "e.electrum": 1.25, "uf.enter": 1.75, "ie.steel": 1.5, "oc.iesnium": 1.25, "pp.reactor": 1.25, "uf.warden": 1.75, "ei.enchanter": 1.25}
NAME = {"ie.steel": "Steel", "oc.dream": "Demon's Dream", "oc.afrit": "Afrit", "oc.marid": "Marid", "oc.fire": "Spiritfire", "oc.storage": "Spirit Storage", "oc.remote": "Storage Remote", "oc.gem": "Attuned Gem", "oc.chalk": "Ritual Chalk", "ie.intro": "Immersive Engineering", "oc.intro": "Occultism", "pp.intro": "Protection Pixel", "cg.intro": "Gunsmithing", "cg.engine": "Weapon Engine", "ek.intro": "Magic Food", "ek.orb": "Gluttony Orb", "ei.upgrade": "Blaze Upgrade", "ei.xp": "Liquid Experience", "uf.ntemp": "Nimbusite Template", "uf.shard": "Sky Levitite", "w.start": "Start here", "g.intro": "The Boss Gauntlet", "s.orbs": "School Orbs", "c.done": "Pack complete", "th.exchange": "Magic Exchange", "l.purified": "Clean Water",
        "x.lender": "Boss Cooking", "n.horse": "Better Horses", "z.intro": "Harder Nights", "n.intro": "New Biomes", "x.pot": "Stockpot", "v.sail": "Sails and Wind", "f.armor": "Fossil Armor", "z.ingot": "Bostrox",
        "th.thaumium": "Thaumium", "l.coat": "Warm Coat", "k.envelope": "Airships", "p.pack": "Backpack", "e.electrum": "Electrum", "d.saw": "Framed Blocks", "c.cake": "Creative Blaze Cake",
        "z.hunter": "The Hunter", "z.heavy": "The Heavy", "z.tooth": "Heavy Tooth", "z.dagger": "Bone Dagger", "z.ore": "Bostrox Ore", "z.immortal": "The Immortal", "z.somno": "The Somnolence",
        "z.horrors": "The Horrors", "z.set": "Bostrox Armor", "z.prim": "Primordial Armor", "z.parts": "Mob Part Recycling", "th.brass": "Alchemical Brass", "th.void": "Void Metal", "th.goggles": "Goggles of Revealing",
        "th.vis": "Vis Relay", "th.ore": "Cinnabar and Amber", "th.armor": "Thaumium Armor", "ar.creo": "Starbuncle Wheel", "ar.flight": "Flight Ritual", "ar.thread": "Spell Thread", "ar.turret": "Spell Turret",
        "ar.relay": "Source Relay", "s.book": "Better Spell Books", "s.pyro": "Pyromancer Set", "ia.parts": "Simple Gun Parts", "ia.mech": "Gun Mechanism", "l.intro": "Heat and Thirst", "l.snow": "Snow Gear", "l.desert": "Desert Gear",
        "v.intro": "Create Extras", "v.clutch": "Create: Connected", "v.ending": "Bulk Ending", "v.freeze": "Bulk Freezing", "t.intro": "Brass Terminal", "x.helm": "Ignitium Armor", "x.cursed": "Cursium Armor", "x.elytra": "Ignitium Elytra",
        "x.nether": "Nether Cooking", "x.end": "End Cooking", "x.ocean": "Ocean Cooking", "n.cart": "Horse Cart", "p.skins": "Backpack Skins", "wz.casing": "Wizardry Casing", "s.orb.fire": "Fire Orb", "s.orb.ice": "Ice Orb",
        "s.orb.lightning": "Lightning Orb", "s.orb.ender": "Ender Orb", "s.orb.blood": "Blood Orb", "s.orb.nature": "Nature Orb"}
U, STEP, ROW, WIDE = 26, 3.3, 2.9, 5  # art pixels per grid unit, space per quest across and down, most quests side by side
PAD, HEAD, GUT, BAR = 1.0, 2.6, 1.6, 3.4  # inside a section, its title, between sections, stage title


def section(keys, up, size):
    """Rows of quests under what they need. Returns {quest: (x, y)}, lines as point lists, width, height."""
    inside = set(keys)
    par = {}
    for k in keys:
        a = up(k) & inside
        par[k] = [x for x in keys if x in a and not any(x in up(y) for y in a)]
    below = {k: sum(k in up(o) for o in keys) for k in keys}
    row, rows = {}, []
    while len(row) < len(keys):  # quests that lead somewhere come first; the rest fill up the rows
        ready = [k for k in keys if k not in row and all(p in row and row[p] < len(rows) for p in par[k])]
        ready.sort(key=lambda k: (-below[k], keys.index(k)))
        take, room = [], WIDE
        for k in ready:
            if room >= max(1, size(k) / 1.5):
                take.append(k)
                room -= max(1, size(k) / 1.5)
        for k in take:
            row[k] = len(rows)
        rows.append(take)
    layers = [list(r) for r in rows]
    paths, left, right = [], collections.defaultdict(list), collections.defaultdict(list)
    for k in keys:
        for p in par[k]:
            path = [p]
            for r in range(row[p] + 1, row[k]):
                w = ("way", p, r)  # shared by every line out of p
                if w not in layers[r]:
                    layers[r].append(w)
                path.append(w)
            path.append(k)
            paths.append(path)
            for a, b in zip(path, path[1:]):
                if a not in left[b]:
                    left[b].append(a)
                    right[a].append(b)
    at = {}

    def number():
        for r in layers:
            for i, k in enumerate(r):
                at[k] = i

    def crossings():
        t = 0
        for r in layers[:-1]:
            s = [(at[a], at[b]) for a in r for b in right[a]]
            t += sum((x[0] - y[0]) * (x[1] - y[1]) < 0 for i, x in enumerate(s) for y in s[i + 1:])
        return t

    number()
    best = (crossings(), [list(r) for r in layers])
    for sweep in range(40):
        near = left if sweep % 2 == 0 else right
        for r in (layers if sweep % 2 == 0 else layers[::-1]):
            r.sort(key=lambda k: sum(at[x] / max(1, len(near[k])) for x in near[k]) if near[k] else at[k])
            for i, k in enumerate(r):
                at[k] = i
        better = True
        while better:
            better = False
            for r in layers:
                for i in range(len(r) - 1):
                    a, b = r[i:i + 2]
                    if sum((at[x] > at[y]) - (at[x] < at[y]) for side in (left, right) for x in side[a] for y in side[b]) > 0:
                        r[i:i + 2] = [b, a]
                        at[a], at[b] = i + 1, i
                        better = True
        if crossings() < best[0]:
            best = (crossings(), [list(r) for r in layers])
    layers = best[1]
    real = lambda k: isinstance(k, str)
    gap = lambda a, b: STEP + max(0, size(a) - 1) / 2 + max(0, size(b) - 1) / 2 if real(a) and real(b) else 2.1 if real(a) or real(b) else 0.8
    x = {k: i * STEP - (len(r) - 1) * STEP / 2 for r in layers for i, k in enumerate(r)}
    for step in range(300):  # pull towards what each quest is joined to, keeping order and spacing
        for ks in layers:
            blocks, off = [], 0
            for i, k in enumerate(ks):
                off += gap(ks[i - 1], k) if i else 0
                near = left[k] + right[k]
                want = sum(x[n] for n in near) / len(near) if near else x[k] * 0.9
                blocks.append([want - off, 1, [(k, off)]])
                while len(blocks) > 1 and blocks[-2][0] > blocks[-1][0]:
                    v, m, z = blocks.pop()
                    b = blocks[-1]
                    b[0] = (b[0] * b[1] + v * m) / (b[1] + m)
                    b[1] += m
                    b[2] += z
            for v, _, z in blocks:
                for k, o in z:
                    x[k] += 0.5 * (v + o - x[k])
    # separate trees stand side by side, as close as their rows allow
    todo, trees = set(x), []
    while todo:
        tree, more = set(), [next(k for r in layers for k in r if k in todo)]
        while more:
            k = more.pop()
            if k not in tree:
                tree.add(k)
                more += left[k] + right[k]
        todo -= tree
        trees.append(tree)
    trees.sort(key=lambda t: (-len(t), min(keys.index(k) for k in t if real(k))))
    edge = {}
    for t in trees:
        rows_of = {i: [k for k in r if k in t] for i, r in enumerate(layers)}
        move = max([edge[i][0] + gap(edge[i][1], r[0]) - x[r[0]] for i, r in rows_of.items() if r and i in edge] or [0.0])
        for i, r in rows_of.items():
            for k in r:
                x[k] += move
            if r:
                edge[i] = (x[r[-1]], r[-1])
    ys, y = [], 0.0
    for i, r in enumerate(layers):
        big = max([size(k) for k in r if real(k)] or [1])
        y += (big - 1) / 2 if i else max(0, big - 1) / 2
        ys.append(y)
        y += ROW + (big - 1) / 2 + (0.5 if big >= 1.5 else 0)
    lo = min(x[k] - (STEP / 2 if real(k) else 0.4) for k in x)
    hi = max(x[k] + (STEP / 2 if real(k) else 0.4) for k in x)
    pos = {k: (x[k] - lo, ys[i]) for i, r in enumerate(layers) for k in r}
    return pos, paths, hi - lo, y - ROW + 2.1, best[0]


def build():
    quests = {q["key"]: q for c in E.CH for q in c["quests"]}
    group = {k: g for g, (_, ks) in NODES.items() for k in ks.split()}
    deps = {k: set(q["deps"]) for k, q in quests.items()}
    deps["a.alloy"] = {"w.start"}
    memo = {}

    def up(k):
        if k not in memo:
            memo[k] = set(deps[k]).union(*(up(d) for d in deps[k]))
        return memo[k]

    size = lambda k: SIZE.get(k, 1.0) if isinstance(k, str) else 0
    made = {g: section(ks.split(), up, size) for g, (_, ks) in NODES.items()}
    placed = [g for _, _, cols in STAGES for c in cols for g in c if g != "?"]
    assert sorted(placed) == sorted(NODES), "every section needs one place in STAGES"
    colw = [max(made[g][2] if g != "?" else 14 for _, _, cols in STAGES for g in cols[i]) + 2 * PAD for i in range(3)]
    colw = [max(colw)] * 3
    tall = lambda g: made[g][3] + HEAD + PAD
    colx = [0, colw[0] + GUT, colw[0] + colw[1] + 2 * GUT]
    W = colx[2] + colw[2]
    y, bars, box = 0.0, [], {}
    for num, name, cols in STAGES:
        bars.append((num, name, y))
        y += BAR
        hs = [sum(tall(g) for g in c if g != "?") + GUT * (len(c) - 1) for c in cols]
        h = max(hs)
        for i, c in enumerate(cols):
            yy, spare = y, (h - hs[i]) / len(c)  # sections in a stage end on the same line
            for g in c:
                b = h if g == "?" else tall(g) + spare
                box[g] = (colx[i], yy, colw[i], b)
                yy += b + GUT
        y += h + GUT + 0.6
    H = y
    at, paths = {}, []
    for g, (pos, ps, w, h, _) in made.items():
        bx, by, bw, bh = box[g]
        ox, oy = bx + (bw - w) / 2, by + HEAD + 0.5
        for k, (px, py) in pos.items():
            at[g, k] = (round((ox + px) * 4) / 4 if isinstance(k, str) else ox + px, round((oy + py) * 4) / 4)
        paths += [(g, p) for p in ps]
    x0 = y0 = -1.0
    im = art.Image.new("RGBA", (int((W + 2) * U), int((H + 1) * U)), (0, 0, 0, 0))
    d = art.ImageDraw.Draw(im)
    P = lambda x, y: ((x - x0) * U, (y - y0) * U)
    shade = lambda c, f: tuple(min(255, int(v * f)) for v in c) + (255,)
    main = [cols[1] for _, _, cols in STAGES]
    for i in range(len(main) - 1):  # the main path runs down the middle column
        a, b = box[main[i][-1]], box[main[i + 1][0]]
        cx, ya = P(a[0] + a[2] / 2, a[1] + a[3])
        yb = P(0, b[1])[1]
        for w, f in ((26, 0.2), (18, 0.75), (8, 1.1)):
            d.line((cx, ya - 4, cx, yb - 20), fill=shade(GOLD, f), width=w)
        d.polygon([(cx - 34, yb - 32), (cx + 34, yb - 32), (cx, yb)], fill=shade(GOLD, 0.2))
        d.polygon([(cx - 26, yb - 29), (cx + 26, yb - 29), (cx, yb - 5)], fill=shade(GOLD, 1.0))
    for num, name, by in bars:
        cx, cy = P(W / 2, by + BAR / 2 - 0.4)
        t = f"{num}. {name}" if num else name
        tw = art.text_w(t, 4)
        d.line((*P(0, by + BAR / 2 - 0.4), cx - tw / 2 - 40, cy), fill=shade(GOLD, 0.55), width=3)
        d.line((cx + tw / 2 + 40, cy, *P(W, by + BAR / 2 - 0.4)), fill=shade(GOLD, 0.55), width=3)
        d.rectangle((cx - tw / 2 - 22, cy - 27, cx + tw / 2 + 22, cy + 25), fill=(24, 20, 16, 255), outline=shade(GOLD, 0.8), width=3)
        art.text_c(im, int(cx), int(cy - 15), t, GOLD, 4)
    for g, (bx, by, bw, bh) in box.items():
        c = NODES[g][0] if g != "?" else GOLD
        px, py = P(bx, by)
        im.alpha_composite(art.panel(int(bw * U), int(bh * U), c), (int(px), int(py)))
        d.rectangle((px + 10, py + 10, px + bw * U - 11, py + 46), fill=shade(c, 0.28))
        art.text_c(im, int(px + bw * U / 2), int(py + 21), g if g != "?" else "How to read this", c, 2)
    for w, f in ((7, 0.15), (4, 0.6), (2, 1.0)):
        for g, path in paths:
            c = NODES[g][0]
            for a, b in zip(path, path[1:]):
                (ax, ay), (cx, cy) = P(*at[g, a]), P(*at[g, b])
                cy -= size(b) * U * 3 / 7 + 5 if isinstance(b, str) else 0
                ay += (size(a) * U * 3 / 7 + 22) if isinstance(a, str) else 0
                m = (ay + cy) / 2
                pts = [((1 - t) ** 3 * ax + 3 * t * (1 - t) ** 2 * ax + 3 * t * t * (1 - t) * cx + t ** 3 * cx,
                        (1 - t) ** 3 * ay + 3 * t * (1 - t) ** 2 * m + 3 * t * t * (1 - t) * m + t ** 3 * cy) for t in [i / 24 for i in range(25)]]
                if isinstance(a, str):
                    pts.insert(0, (ax, ay - 20))
                d.line(pts, fill=shade(c, f), width=w, joint="curve")
    for g, path in paths:
        tx, ty = P(*at[g, path[-1]])
        ty -= size(path[-1]) * U * 3 / 7 + 1
        d.polygon([(tx - 7, ty - 9), (tx + 7, ty - 9), (tx, ty)], fill=shade(NODES[g][0], 1.2))

    def look_icon(k):
        q = quests[k]
        kind, _, arg = q["task"].partition(":")
        return q["icon"] or (arg.split("*")[0].split("+")[0] if kind == "item" else {"b": "cataclysm:void_eye"}.get(k[0], "minecraft:iron_sword") if kind == "kill" else "minecraft:book")

    def chip(x, y, k):
        d.rectangle((x, y, x + 17, y + 17), fill=(20, 18, 16, 255), outline=shade(NODES[group[k]][0], 1.0), width=1)
        art.put(im, look_icon(k), int(x) + 2, int(y) + 2, 14)

    n = 0
    for k, g in group.items():
        cx, cy = P(*at[g, k])
        q, c = quests[k], NODES[g][0]
        r = size(k) * U * 3 / 7
        t = NAME.get(k) or q["title"] or nice(q["task"].split(":", 1)[1].split("*")[0].split("+")[0])
        t = strip_codes(t).replace("Defeat the ", "").replace("Defeat ", "")
        big = 2 if size(k) >= 1.5 else 1
        for i, w in enumerate(art.wrap(t, 13)):
            tw, ty = art.text_w(w, big), int(cy + r + 5 + i * 10 * big)
            d.rectangle((cx - tw / 2 - 3, ty - 2, cx + tw / 2 + 2, ty + 8 * big), fill=(22, 20, 24, 235))
            art.text_c(im, int(cx), ty, w, tuple(min(255, int(v * 0.5 + 128)) for v in c), big)
        a = up(k) & set(group) - {"w.start"}
        out = [x for x in sorted(a, key=lambda x: (placed.index(group[x]), x)) if group[x] != g and not any(x in up(y) for y in a)]
        n += len(out)
        spots = [(cx + r + 4, cy - 19), (cx + r + 4, cy), (cx - r - 22, cy - 19), (cx - r - 22, cy)]
        for (sx, sy), x in zip(spots, out if len(out) <= 4 else out[:3]):
            chip(sx, sy, x)
        if len(out) > 4:
            art.text(im, int(spots[3][0]) - 2, int(spots[3][1]) + 5, f"+{len(out) - 3}", art.CREAM, 1)
    bx, by, bw, _ = box["?"]
    tx, ty = P(bx + PAD, by + HEAD + 0.6)
    for t in ("Start at the top. The gold path down the middle takes you to the end of the pack.",
              "The biggest quest of an age ends it. Boxes beside the path can be done in any order. They are worth starting around that age.",
              "Inside a box, a line means: do the upper quest first.",
              "A small icon beside a quest means it also needs something from another box. The frame has that box's colour.",
              "The box World tiers runs beside all seven ages. It shows which boss makes the world more dangerous.",
              "Click any quest to open it."):
        for w in art.wrap(t, int((bw - 2 * PAD) * U / 12.5)):
            art.text(im, int(tx), int(ty), w, art.CREAM, 2)
            ty += 24
        ty += 16
    art._save(im, "flowchart")

    def look(k):
        q = quests[k]
        s = q["sh"] or ("octagon" if q["task"].startswith("kill") else "gear" if size(k) >= 1.5 else "hexagon" if size(k) > 1 else "rsquare")
        return {"shape": s, "size": float(size(k))}

    print(f"flowchart: {len(group)} milestones in {len(NODES)} sections, {n} needs from other sections")
    chapter("flow", "&6The Big Picture", "create:creative_blaze_cake", "guide", "The whole pack, start to finish", [],
            accent=GOLD, icons=["create:andesite_alloy", "create:creative_blaze_cake"], extra_images=[("flowchart", x0, y0, im.width / U)],
            links=[(k, *at[g, k], look(k)) for k, g in group.items()])
    return sum(m[4] for m in made.values()), sorted(k for k in NODES["Survival"][1].split() if not up(k) & set(group)), len(paths)
