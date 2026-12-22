"""Make a fresh test world from an existing world's level.dat (template only; the source is not changed).
usage: python3 -I tools/test_world.py "<source world>" "<new world name>"   (run from the instance root)
New random seed, no saved player, time 0, not initialized, so the game generates it as a new world with the
source's world type and game rules. Copies serverconfig (mod world configs) too."""
import gzip, io, os, random, shutil, struct, sys

def rd(f, t):
    r = lambda n: f.read(n)
    if t == 1: return struct.unpack(">b", r(1))[0]
    if t == 2: return struct.unpack(">h", r(2))[0]
    if t == 3: return struct.unpack(">i", r(4))[0]
    if t == 4: return struct.unpack(">q", r(8))[0]
    if t == 5: return struct.unpack(">f", r(4))[0]
    if t == 6: return struct.unpack(">d", r(8))[0]
    if t == 7: n = rd(f, 3); return bytearray(r(n))
    if t == 8: n = struct.unpack(">H", r(2))[0]; return r(n).decode("utf-8", "surrogateescape")
    if t == 9:
        et = rd(f, 1); n = rd(f, 3); return ("list", et, [rd(f, et) for _ in range(n)])
    if t == 10:
        d = {}
        while True:
            tt = rd(f, 1)
            if tt == 0: return d
            k = rd(f, 8); d[k] = (tt, rd(f, tt))
    if t == 11: n = rd(f, 3); return ("ia", list(struct.unpack(f">{n}i", r(4 * n))))
    if t == 12: n = rd(f, 3); return ("la", list(struct.unpack(f">{n}q", r(8 * n))))
    raise ValueError(t)

def wr(o, t, v):
    w = o.write
    if t == 1: w(struct.pack(">b", v))
    elif t == 2: w(struct.pack(">h", v))
    elif t == 3: w(struct.pack(">i", v))
    elif t == 4: w(struct.pack(">q", v))
    elif t == 5: w(struct.pack(">f", v))
    elif t == 6: w(struct.pack(">d", v))
    elif t == 7: w(struct.pack(">i", len(v))); w(bytes(v))
    elif t == 8: b = v.encode("utf-8", "surrogateescape"); w(struct.pack(">H", len(b))); w(b)
    elif t == 9:
        _, et, items = v; w(struct.pack(">b", et)); w(struct.pack(">i", len(items)))
        for i in items: wr(o, et, i)
    elif t == 10:
        for k, (tt, vv) in v.items(): w(struct.pack(">b", tt)); wr(o, 8, k); wr(o, tt, vv)
        w(b"\0")
    elif t == 11: w(struct.pack(">i", len(v[1]))); w(struct.pack(f">{len(v[1])}i", *v[1]))
    elif t == 12: w(struct.pack(">i", len(v[1]))); w(struct.pack(f">{len(v[1])}q", *v[1]))

src, name = sys.argv[1], sys.argv[2]
saves = os.path.join("minecraft", "saves")
dst = os.path.join(saves, name)
if os.path.exists(dst): sys.exit(f"{dst} exists")
os.makedirs(dst)
f = io.BytesIO(gzip.open(os.path.join(saves, src, "level.dat")).read())
assert rd(f, 1) == 10; rd(f, 8); root = rd(f, 10)
data = root["Data"][1]
data.pop("Player", None)
seed = random.getrandbits(63)
data["WorldGenSettings"][1]["seed"] = (4, seed)
for k in ("Time", "DayTime"): data[k] = (4, 0)
data["initialized"] = (1, 0)
data["LevelName"] = (8, name)
for k in ("SpawnX", "SpawnY", "SpawnZ"): data.pop(k, None)
o = io.BytesIO(); o.write(b"\x0a"); wr(o, 8, ""); wr(o, 10, root)
with gzip.open(os.path.join(dst, "level.dat"), "wb") as g: g.write(o.getvalue())
if os.path.isdir(os.path.join(saves, src, "serverconfig")):
    shutil.copytree(os.path.join(saves, src, "serverconfig"), os.path.join(dst, "serverconfig"))
print(f"made {dst} seed {seed}")
