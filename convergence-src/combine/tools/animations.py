"""Writes the body movements of the combined weapons for the mod Player Animator (res/assets/combine/player_animations).

    python combine/tools/animations.py [preview.png]

A movement is a list of key poses in plain directions: where the right hand is and where the blade points, seen from the
shoulders, as (right, up, forward). The script finds the angles of arm and weapon for every tick, puts the left hand on the
handle, and keeps the feet under a leaning body. With a file name it also draws stick figures of everything, to look over.
Needs numpy."""
import json, math, os, sys, struct, zlib
import numpy as np

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "res", "assets", "combine", "player_animations")
V = lambda *a: np.array(a, float)
unit = lambda v: v / (np.linalg.norm(v) + 1e-9)
def rx(a): c, s = math.cos(a), math.sin(a); return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])
def ry(a): c, s = math.cos(a), math.sin(a); return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])
def rz(a): c, s = math.cos(a), math.sin(a); return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])
def euler(m, near):
    """The angles of Rz*Ry*Rx, the way of the two that is closer to the tick before, without jumps of a full turn."""
    y = math.asin(max(-1, min(1, -m[2, 0])))
    if abs(math.cos(y)) < 1e-4: x, z = near[0], math.atan2(-m[0, 1], m[1, 1]) + near[0] * np.sign(y)
    else: x, z = math.atan2(m[2, 1], m[2, 2]), math.atan2(m[1, 0], m[0, 0])
    best = None
    for t in ((x, y, z), (x + math.pi, math.pi - y, z + math.pi)):
        t = [near[i] + (t[i] - near[i] + math.pi) % (2 * math.pi) - math.pi for i in range(3)]
        far = sum((t[i] - near[i]) ** 2 for i in range(3))
        if best is None or far < best[0]: best = (far, t)
    return best[1]

RIGHT, LEFT, ARM = V(-5, 2, 0), V(5, 2, 0), 10.0   # shoulders and arm length of the player model: x to the left, y down, z back
HOLD = rx(-math.pi / 2) @ ry(math.pi)              # how the game turns an item in the hand
def model(v): return unit(V(-v[0], -v[1], -v[2]))
def aim(d, near):
    """Pitch and yaw that point an arm along d."""
    p, y = -math.acos(max(-1, min(1, d[1]))), math.atan2(-d[0], -d[2])
    if math.hypot(d[0], d[2]) < 0.06: y = near[1]
    return [near[0] + (p - near[0] + math.pi) % (2 * math.pi) - math.pi, near[1] + (y - near[1] + math.pi) % (2 * math.pi) - math.pi, 0]

BODY = {"lean": 0, "turn": 0, "tilt": 0, "drop": 0, "front": 0, "back": 0}  # degrees; drop in blocks; front/back: how far the left and right foot step out
def slerp(a, b, t):
    a, b = unit(a), unit(b)
    w = math.acos(max(-1, min(1, float(a @ b))))
    return b if w < 1e-3 else unit((math.sin((1 - t) * w) * a + math.sin(t * w) * b) / math.sin(w))

class Move:
    """keys: tick -> dict(h=hand, b=blade, l=left hand or None for the handle, grip=how far along the handle, and body values)"""
    def __init__(self, begin, end, stop, keys, both=True):
        self.begin, self.end, self.stop = begin, end, stop
        ticks = sorted(keys)
        full, last = {}, dict(BODY, h=V(0, -1, 0), b=V(0, 0, 1), l=None, grip=-3.0)
        for t in ticks:
            last = {**last, **keys[t]}
            full[t] = last
        self.poses = {}
        near = {"r": [-1.5, 0, 0], "l": [-1.5, 0, 0], "i": [0, 0, 0]}
        tips, rows = {}, {}
        for t in range(ticks[0], ticks[-1] + 1):
            a = max(k for k in ticks if k <= t); b = min((k for k in ticks if k >= t), default=a)
            f = 0 if a == b else (t - a) / (b - a)
            A, B = full[a], full[b]
            rows[t] = {**{k: A[k] + (B[k] - A[k]) * f for k in (*BODY, "grip")}, "h": slerp(V(*A["h"]), V(*B["h"]), f), "b": slerp(V(*A["b"]), V(*B["b"]), f),
                       "l": None if not both and A["l"] is None else ("grip" if A["l"] is None or B["l"] is None else slerp(V(*A["l"]), V(*B["l"]), f))}
            tips[t] = model(rows[t]["b"])
        edge = V(0, 1, 0)
        for t in rows:
            p = rows[t]
            go = tips.get(t + 1, tips[t]) - tips.get(t - 1, tips[t])
            if np.linalg.norm(go) > 0.12: edge = unit(go)   # the edge leads
            arm = near["r"] = aim(model(p["h"]), near["r"])
            R = ry(arm[1]) @ rx(arm[0])
            blade = tips[t]
            flat = np.cross(blade, edge)
            flat = unit(flat) if np.linalg.norm(flat) > 0.05 else unit(np.cross(blade, V(0.01, 0.2, 1)))
            local = (R @ HOLD).T
            y, x = local @ blade, local @ flat
            # of the two sides of a blade take the one that needs less turning of the wrist
            best = None
            for s in (1, -1):
                m = np.stack([x * s, y, np.cross(x * s, y)], axis=1)
                e = euler(m, near["i"])
                w = sum((e[i] - near["i"][i]) ** 2 for i in range(3))
                if best is None or w < best[0] - 1e-6: best = (w, e)
            item = near["i"] = best[1]
            hand = RIGHT + R @ V(-1, ARM, 0)
            if p["l"] is None: left = None
            else:
                d = unit(hand + blade * p["grip"] - LEFT) if isinstance(p["l"], str) else model(p["l"])
                left = near["l"] = aim(d, near["l"])
            self.poses[t] = dict(p, arm=arm, item=item, left=left)

    def json(self, name):
        moves = []
        rad = math.radians
        def put(t, part, **v): moves.append({"tick": t, "easing": "LINEAR", "turn": 0, part: {k: round(float(x), 4) for k, x in v.items()}})
        for t, p in self.poses.items():
            lean = rad(p["lean"])
            put(t, "torso", pitch=-lean, yaw=rad(p["turn"]), roll=rad(p["tilt"]), y=-p["drop"], z=0, x=0)
            put(t, "head", pitch=lean * -0.75, yaw=max(-1.2, min(1.2, rad((p["turn"] + 180) % 360 - 180))) * 0.9, roll=0)
            put(t, "rightArm", pitch=p["arm"][0], yaw=p["arm"][1], roll=0)
            if p["left"]: put(t, "leftArm", pitch=p["left"][0], yaw=p["left"][1], roll=0)
            put(t, "rightItem", pitch=p["item"][0], yaw=p["item"][1], roll=p["item"][2])
            put(t, "leftLeg", pitch=-lean - rad(p["front"]), yaw=0, roll=-0.06)
            put(t, "rightLeg", pitch=-lean + rad(p["back"]), yaw=0, roll=0.06)
        return {"name": name, "author": "Convergence", "description": "Written by tools/animations.py",
                "emote": {"isLoop": "false", "returnTick": 2, "beginTick": self.begin, "endTick": self.end, "stopTick": self.stop, "degrees": False, "moves": moves}}

def k(h=None, b=None, **more): return {**({"h": h} if h else {}), **({"b": b} if b else {}), **more}

# Attacks: the first key is the end of the wind-up, and the blade meets the target one or two ticks later. Better Combat fits the length to the weapon
M = {}
M["cleave"] = Move(9, 20, 27, {
    9: k((.35, .92, -.1), (.35, .35, -.87), lean=-12, turn=-38, back=12, front=6), 10: k((.38, .62, .7), (.35, .85, .4), lean=4, turn=-14, front=16),
    11: k((-.05, .05, 1), (-.1, .2, .97), lean=18, turn=18, front=26, drop=.06), 12: k((-.42, -.45, .78), (-.5, -.55, .66), lean=26, turn=38, front=30, back=14, drop=.1),
    14: k((-.55, -.62, .56), (-.72, -.68, .1), lean=28, turn=46), 20: k((-.55, -.64, .53), (-.74, -.62, -.05), lean=22, turn=40, front=24, drop=.07)})
M["rising"] = Move(9, 20, 27, {
    9: k((-.42, -.78, .46), (-.72, -.5, -.45), lean=22, turn=42, front=22, back=10, drop=.1), 10: k((-.2, -.4, .9), (-.35, -.35, .87), lean=14, turn=16, front=24),
    11: k((.2, .25, .95), (.25, .5, .83), lean=2, turn=-12, front=20, drop=.03), 12: k((.45, .7, .55), (.5, .84, .1), lean=-8, turn=-32, front=12, drop=0),
    14: k((.5, .82, .25), (.6, .62, -.5), lean=-10, turn=-40), 20: k((.5, .8, .3), (.6, .65, -.45), lean=-5, turn=-34, front=8)})
M["crush"] = Move(10, 20, 27, {
    10: k((.12, .97, -.2), (0, .1, -1), lean=-20, back=10, front=8), 11: k((.1, .8, .6), (0, .8, .6), lean=6, front=24),
    12: k((.05, .1, 1), (0, .3, .95), lean=30, front=40, back=6, drop=.1), 13: k((.04, -.42, .9), (0, -.3, .95), lean=44, front=46, back=12, drop=.2),
    16: k((.04, -.46, .88), (0, -.36, .93), lean=46, drop=.22), 20: k((.05, -.42, .9), (0, -.3, .95), lean=40, front=42, drop=.18)})
M["whirl"] = Move(9, 20, 27, {
    9: k((.55, -.1, .8), (.75, .05, .65), lean=8, turn=-75, front=10, back=14, drop=.05), 10: k((.35, 0, .94), (.35, .05, .93), turn=-15, lean=10, front=24),
    11: k((.2, .02, .98), (.15, .03, .98), turn=75), 12: k(turn=165, front=10, back=20), 13: k(turn=250 - 360, front=20),
    14: k((.05, -.05, 1), (-.1, 0, .99), turn=310 - 360, front=26, back=10), 16: k((-.1, -.12, .98), (-.4, -.05, .9), turn=5, lean=14, drop=.08), 20: k(turn=22, lean=12)})
M["reap"] = Move(9, 20, 27, {
    9: k((.88, .1, -.1), (.75, .5, -.45), lean=6, turn=-50, front=12, back=16, tilt=0), 10: k((.6, -.02, .8), (.85, .15, .5), turn=-18, lean=12, front=22),
    11: k((.1, -.1, .98), (.35, -.02, .94), turn=20, lean=18, front=28, drop=.07), 12: k((-.42, -.15, .88), (-.45, -.05, .9), turn=48, lean=20, drop=.1),
    14: k((-.65, -.15, .74), (-.95, .02, .25), turn=62, back=18), 20: k((-.65, -.12, .75), (-.96, .05, .2), turn=54, lean=15, front=22, drop=.06)})
M["reap_back"] = Move(9, 20, 27, {
    9: k((-.62, .05, .78), (-.9, .35, -.1), lean=8, turn=54, front=20, back=12), 10: k((-.35, -.02, .94), (-.7, .12, .7), turn=26, lean=12),
    11: k((.12, -.08, .98), (.05, 0, 1), turn=-6, lean=16, front=26, drop=.07), 12: k((.55, -.12, .82), (.65, .02, .75), turn=-30, drop=.09),
    14: k((.8, -.1, .55), (.97, .1, .1), turn=-46, back=20), 20: k((.8, -.08, .55), (.97, .14, .05), turn=-38, lean=10, front=18, drop=.05)})
M["thrust"] = Move(8, 20, 27, {
    8: k((.45, -.72, -.5), (.02, .1, 1), grip=7, lean=2, turn=-46, back=16, front=10, drop=.05), 9: k((.35, -.45, .7), (0, .04, 1), turn=-8, lean=14, front=30, grip=5),
    10: k((.18, -.08, .98), (0, 0, 1), turn=26, lean=26, front=44, back=22, drop=.14, grip=4), 14: k((.18, -.1, .98), turn=28, lean=27), 20: k((.25, -.25, .93), (0, .05, 1), turn=16, lean=18, front=32, drop=.08)})

# Abilities: these run at 20 ticks a second, from the moment of the click
M["raise"] = Move(4, 17, 23, {4: k((.12, .98, .12), (0, 1, .05), lean=-10, turn=-8, back=8, front=8), 6: k((.1, 1, .05), (0, 1, 0), lean=-14), 17: k(lean=-10)})
M["plant"] = Move(3, 14, 20, {3: k((.08, .8, .6), (0, -.75, .65), grip=2.5, lean=-14, front=10, back=8), 5: k((.03, -.05, 1), (0, -1, .12), lean=20, front=36, back=16, drop=.16),
    6: k((.02, -.4, .92), (0, -1, .05), lean=32, front=44, back=26, drop=.28), 14: k(lean=30)})
shiver = {t: k((.12, -.12 + (.05 if t % 4 else -.05), .98), (.05 if t % 4 else -.05, .3, .95), turn=3 if t % 4 else -3, lean=22, front=32, back=16, drop=.1) for t in range(3, 40, 2)}
M["grind"] = Move(3, 39, 44, shiver)
M["rite"] = Move(3, 16, 22, {3: k((.25, .2, .95), (-.35, .93, 0), l=(.1, .32, .95), lean=4), 6: k((.3, .25, .92), (-.35, .93, 0), l=(.2, .38, .9)),
    9: k((.85, .4, .35), (.55, .83, 0), l=(-.85, .4, .35), lean=-14, back=8), 16: k(lean=-10)}, both=False)
M["lunge"] = Move(1, 9, 14, {1: k((.3, -.1, .95), (0, .02, 1), grip=4, lean=22, turn=14, front=30, back=26), 3: k((.15, 0, 1), (0, 0, 1), lean=44, turn=24, front=30, back=40), 9: k(lean=36)})
M["leap"] = Move(3, 62, 66, {3: k((.12, .97, -.2), (0, .15, -1), lean=-16, front=36, back=30), 8: k(lean=-6, front=46, back=20), 62: k(lean=-6)})
M["land"] = Move(0, 13, 20, {0: k((.1, .8, .6), (0, .8, .6), lean=6, front=26), 1: k((.05, .1, 1), (0, .3, .95), lean=32, front=42, back=10, drop=.12),
    2: k((.04, -.42, .9), (0, -.3, .95), lean=48, front=50, back=20, drop=.27), 13: k(lean=42, drop=.22)})
M["hurl"] = Move(3, 14, 20, {3: k((.5, .7, -.5), (.2, .3, -.93), lean=-18, turn=-48, back=18, front=12), 5: k((.25, .5, .83), (0, .75, .66), lean=8, turn=2, front=30),
    6: k((0, 0, 1), (-.05, .1, .99), lean=26, turn=30, front=40), 8: k((-.42, -.5, .75), (-.4, -.55, .73), lean=34, turn=44, back=20, drop=.1), 14: k(lean=26, turn=36)})
def quick(name, first, end, stop):
    """The same movement without its long follow-through, for abilities."""
    src = M[name]
    m = Move.__new__(Move)
    m.begin, m.end, m.stop = first, end, stop
    m.poses = {t - src.begin + first: p for t, p in src.poses.items() if t - src.begin + first <= end}
    return m
M["whirl_quick"], M["reap_quick"], M["reap_return"] = quick("whirl", 1, 9, 13), quick("reap", 1, 6, 10), quick("reap_back", 1, 6, 10)


def draw(path):
    """Rows of stick figures, each pose from the front and from its right side, blade in red."""
    cell, per = 92, 14
    names = list(M)
    img = np.full((len(names) * cell * 2, per * cell, 3), 250, np.uint8)
    def line(x0, y0, x1, y1, c, w):
        n = int(max(abs(x1 - x0), abs(y1 - y0)) * 2) + 2
        for s in np.linspace(0, 1, n):
            x, y = int(x0 + (x1 - x0) * s), int(y0 + (y1 - y0) * s)
            img[max(0, y - w):y + w + 1, max(0, x - w):x + w + 1] = c
    for row, name in enumerate(names):
        m = M[name]
        ticks = list(m.poses)
        if len(ticks) > per: ticks = [ticks[round(i * (len(ticks) - 1) / (per - 1))] for i in range(per)]
        for col, t in enumerate(ticks):
            p = m.poses[t]
            lean, turn, tilt = math.radians(p["lean"]), math.radians(p["turn"]), math.radians(p["tilt"])
            B = rz(tilt) @ ry(turn) @ rx(-lean)
            def world(q): # model pixels to blocks, y up, z back, x to the player's right... mirrored like the game does
                v = V(-q[0] / 16, (24 - q[1]) / 16, q[2] / 16)
                return B @ (v - V(0, .7, 0)) + V(0, .7 - p["drop"], 0)
            R = ry(p["arm"][1]) @ rx(p["arm"][0]); hand = RIGHT + R @ V(-1, ARM, 0)
            i = p["item"]
            tip = hand + R @ HOLD @ rz(i[2]) @ ry(i[1]) @ rx(i[0]) @ V(0, 20, 0)
            seg = [((0, 0, 0), (0, 12, 0), (60, 60, 60), 1), (tuple(RIGHT), tuple(hand), (30, 110, 200), 1), (tuple(hand), tuple(tip), (215, 40, 30), 1), ((0, 0, 0), (0, -7, 0), (120, 120, 120), 3), ((-5, 1, 0), (5, 1, 0), (60, 60, 60), 1)]
            if p["left"]: seg.append((tuple(LEFT), tuple(LEFT + ry(p["left"][1]) @ rx(p["left"][0]) @ V(1, ARM, 0)), (40, 160, 70), 1))
            for x, a in ((1.9, -lean - math.radians(p["front"])), (-1.9, -lean + math.radians(p["back"]))): seg.append(((x, 12, 0), tuple(V(x, 12, 0) + rx(a) @ V(0, 12, 0)), (110, 80, 40), 1))
            for view in (0, 1):
                left, foot = col * cell + cell / 2, (row * 2 + view + 1) * cell - 12
                for a, b, c, w in seg:
                    (ax, ay, az), (bx, by, bz) = world(a), world(b)
                    # from the front the player's right is on the left; from the side the player looks to the right
                    if view == 0: line(left - ax * 24, foot - ay * 24, left - bx * 24, foot - by * 24, c, w)
                    else: line(left - az * 24, foot - ay * 24, left - bz * 24, foot - by * 24, c, w)
        img[row * 2 * cell, :] = 0
    raw = b"".join(b"\0" + img[y].tobytes() for y in range(img.shape[0]))
    def chunk(t, d): return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d))
    open(path, "wb").write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", img.shape[1], img.shape[0], 8, 2, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(raw)) + chunk(b"IEND", b""))

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    for name, m in M.items():
        with open(os.path.join(OUT, name + ".json"), "w", encoding="utf8", newline="\n") as f: json.dump(m.json(name), f, separators=(",", ":"))
    print(len(M), "animations")
    if len(sys.argv) > 1: draw(sys.argv[1])
