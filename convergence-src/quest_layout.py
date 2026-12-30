"""Finds tangled dependency lines in the quest book (lines that cross, or run through another quest) and moves
quests just enough to clear them. `python quest_layout.py` rewrites quest_layout.json, which gen_quests.py applies."""
import json, math, os, random, sys

FILE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "quest_layout.json")
GAP = 1.5  # smallest distance between the centres of two normal quests


def edges(qs):
    keys = {q["key"] for q in qs}
    return [(d, q["key"]) for q in qs if not q["hide"] for d in q["deps"] if d in keys]


def _side(a, b, c):
    v = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0])
    return 0 if abs(v) < 1e-9 else (1 if v > 0 else -1)


def cross(a, b, c, d):
    return _side(a, b, c) * _side(a, b, d) < 0 and _side(c, d, a) * _side(c, d, b) < 0


def seg_dist(p, a, b):
    dx, dy = b[0] - a[0], b[1] - a[1]
    n = dx * dx + dy * dy
    t = 0 if n == 0 else max(0, min(1, ((p[0] - a[0]) * dx + (p[1] - a[1]) * dy) / n))
    return math.hypot(p[0] - a[0] - t * dx, p[1] - a[1] - t * dy)


def tangles(pos, size, es):
    """(crossing pairs, [(edge, quest)] where a line runs through a quest that is not its end)."""
    x = [(e, f) for i, e in enumerate(es) for f in es[i + 1:]
         if not set(e) & set(f) and cross(pos[e[0]], pos[e[1]], pos[f[0]], pos[f[1]])]
    t = [(e, k) for e in es for k in pos if k not in e and seg_dist(pos[k], pos[e[0]], pos[e[1]]) < size[k] / 2 + 0.12]
    return x, t


def _local(k, pos, size, es, home):
    """Cost of everything that quest k takes part in."""
    p, c = pos[k], 0.0
    mine = [e for e in es if k in e]
    for o, q in pos.items():
        if o != k:
            need = GAP + (size[k] + size[o] - 2) / 2
            if abs(p[0] - q[0]) < need and abs(p[1] - q[1]) < need:
                c += 60
    for e in mine:
        a, b = pos[e[0]], pos[e[1]]
        length = math.hypot(a[0] - b[0], a[1] - b[1])
        c += 0.25 * length + (0.15 if a[0] != b[0] and a[1] != b[1] else 0) + (0.8 if b[0] < a[0] else 0)
        for f in es:
            if not set(e) & set(f) and cross(a, b, pos[f[0]], pos[f[1]]):
                c += 25
        for o, q in pos.items():
            if o not in e and seg_dist(q, a, b) < size[o] / 2 + 0.12:
                c += 25
    for f in es:
        if k not in f and seg_dist(p, pos[f[0]], pos[f[1]]) < size[k] / 2 + 0.12:
            c += 25
    return c + 0.2 * math.hypot(p[0] - home[k][0], p[1] - home[k][1])


def untangle(qs, seed):
    rnd = random.Random(seed)
    home = {q["key"]: (q["x"], q["y"]) for q in qs}
    size = {q["key"]: q["size"] for q in qs}
    es, pos = edges(qs), dict(home)
    keys = list(pos)
    x0, x1 = min(p[0] for p in home.values()) - 2, max(p[0] for p in home.values()) + 2
    y0, y1 = min(p[1] for p in home.values()) - 3, max(p[1] for p in home.values()) + 3
    best, bestn = dict(pos), sum(map(len, tangles(pos, size, es)))
    steps = 9000
    for i in range(steps):
        temp = 6 * (1 - i / steps) ** 2 + 0.02
        k = rnd.choice(keys)
        old = pos[k]
        if rnd.random() < 0.25:
            o = rnd.choice(keys)
            if o == k:
                continue
            before = _local(k, pos, size, es, home) + _local(o, pos, size, es, home)
            pos[k], pos[o] = pos[o], pos[k]
            d = _local(k, pos, size, es, home) + _local(o, pos, size, es, home) - before
            if d > 0 and rnd.random() >= math.exp(-d / temp):
                pos[k], pos[o] = pos[o], pos[k]
            continue
        before = _local(k, pos, size, es, home)
        if rnd.random() < 0.5:
            new = (old[0] + rnd.choice((-1, 0, 1)), old[1] + rnd.choice((-1, -.5, 0, .5, 1)))
        else:
            new = (rnd.randint(int(x0), int(x1)), rnd.randint(int(y0 * 2), int(y1 * 2)) / 2)
        pos[k] = (min(x1, max(x0, new[0])), min(y1, max(y0, new[1])))
        d = _local(k, pos, size, es, home) - before
        if d > 0 and rnd.random() >= math.exp(-d / temp):
            pos[k] = old
    n = sum(map(len, tangles(pos, size, es)))
    return pos, n, sum(_local(k, pos, size, es, home) for k in keys)


def apply(chapters):
    """Move quests to their saved places. Quests without one keep the position in qc_*.py."""
    saved = json.load(open(FILE, encoding="utf-8")) if os.path.exists(FILE) else {}
    for c in chapters:
        for q in c["quests"]:
            if q["key"] in saved:
                q["x"], q["y"] = map(float, saved[q["key"]])


def report(chapters):
    out = []
    for c in chapters:
        pos = {q["key"]: (q["x"], q["y"]) for q in c["quests"]}
        x, t = tangles(pos, {q["key"]: q["size"] for q in c["quests"]}, edges(c["quests"]))
        if x or t:
            out.append((c["key"], len(x), len(t)))
    return out


def _job(a):
    qs, seed = a
    return untangle(qs, seed)


if __name__ == "__main__":
    from concurrent.futures import ProcessPoolExecutor
    import quest_engine as E
    import qc_main, qc_magic, qc_world, qc_tech, qc_dims, qc_new, qc_immersive, qc_occult, qc_pixel, qc_guns, qc_combine, qc_guides, qc_everyday, qc_brew, qc_super, qc_beyond  # noqa
    apply(E.CH)
    bad = {r[0] for r in report(E.CH)} | {o[0] for o in E.overlaps()}
    print("tangled before:", report(E.CH))
    todo = [c for c in E.CH if c["key"] in bad]
    saved = json.load(open(FILE, encoding="utf-8")) if os.path.exists(FILE) else {}
    with ProcessPoolExecutor(max_workers=8) as ex:
        jobs = {c["key"]: [ex.submit(_job, (c["quests"], s)) for s in range(6)] for c in todo}
        for c in todo:
            pos, n, cost = min((j.result() for j in jobs[c["key"]]), key=lambda r: (r[1], r[2]))
            print(f"  {c['key']}: {n} left")
            saved.update({k: list(p) for k, p in pos.items()})
    json.dump(saved, open(FILE, "w", encoding="utf-8", newline="\n"), indent=0, sort_keys=True)
