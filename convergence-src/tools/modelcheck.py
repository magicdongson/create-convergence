#!/usr/bin/env python3
"""CEM (.jem) checker: textureSize vs the texture actually served, box UVs vs texture bounds, ETF random variants vs base size.

usage: python3 -I modelcheck.py <bundle.zip> [--all]
Served texture = bundle > mod jars > vanilla. Prints only problems unless --all.
Checks per .jem:
  RATIO    served texture aspect differs from jem textureSize (UV scale wrong -> faces fall on transparent texels, mob looks like loose planes)
  UVFIT    a box/uv* region reaches outside textureSize
  VARIANT  optifine/random/entity/<mob>/<name>N.png has a different size than the base texture <name>.png
"""
import io, json, os, re, struct, sys, zipfile, glob
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
from pack_paths import MODS, need_vanilla

def sz(b): return struct.unpack(">II", b[16:24])
def jl(b): return json.loads(b.decode("utf-8-sig"))

def main(path, show_all=False):
    bz = zipfile.ZipFile(path); bn = set(bz.namelist())
    van = zipfile.ZipFile(need_vanilla()); vn = set(van.namelist())
    mods = {}
    for j in glob.glob(f"{MODS}/*.jar"):
        try:
            z = zipfile.ZipFile(j)
            for n in z.namelist():
                if n.startswith("assets/") and "/textures/entity/" in n and n.endswith(".png"): mods.setdefault(n, z)
        except Exception: pass
    def tex(n):
        for z, names in ((bz, bn), (None, mods), (van, vn)):
            if z is None and n in mods: return mods[n].read(n)
            if z is not None and n in names: return z.read(n)
    def tsize(n):
        d = tex(n); return sz(d) if d else None
    bad = []
    def uvmax(o, acc):
        if isinstance(o, dict):
            if "coordinates" in o and "textureOffset" in o:
                x, y, z_ = o["coordinates"][3:6]; u, v = o["textureOffset"]
                x, y, z_ = (abs(t) for t in (x, y, z_)); a = o.get("sizeAdd", 0)
                x, y, z_ = x + 0, y + 0, z_ + 0
                acc.append((u + 2 * (z_) + 2 * x, v + z_ + y, "box"))
            for k in ("uvNorth", "uvEast", "uvSouth", "uvWest", "uvUp", "uvDown"):
                if k in o and len(o[k]) == 4: acc.append((max(o[k][0], o[k][2]), max(o[k][1], o[k][3]), k))
            for v in o.values(): uvmax(v, acc)
        elif isinstance(o, list):
            for v in o: uvmax(v, acc)
    jems = sorted(n for n in bn if re.match(r"assets/minecraft/optifine/cem/[a-z0-9_]+\.jem$", n))
    for n in jems:
        ent = n.rsplit("/", 1)[1][:-4]
        try: j = jl(bz.read(n))
        except Exception as e: bad.append(f"{ent}: unparseable jem"); continue
        ts = j.get("textureSize")
        if not ts: continue
        t = j.get("texture"); cands = []
        if t:
            t = t.replace("minecraft:", ""); cands.append(t if t.startswith("assets") else "assets/minecraft/" + (t if "/" in t and t.startswith("textures") else "textures/entity/" + t.split("/")[-1]))
            if not t.endswith(".png"): cands = [c + ".png" for c in cands]
        base = re.sub(r"_(baby|head|saddle|armor|outer|inner|collar|decor)$", "", ent)
        cands += [f"assets/minecraft/textures/entity/{ent}.png", f"assets/minecraft/textures/entity/{base}/{ent}.png", f"assets/minecraft/textures/entity/{base}/{base}.png", f"assets/minecraft/textures/entity/{base}.png"]
        hit = next((c for c in cands if tsize(c)), None)
        acc = []; uvmax(j, acc)
        for sub in re.findall(r'"model"\s*:\s*"([^"]+\.jpm)"', bz.read(n).decode("utf-8-sig")):
            p = "assets/minecraft/optifine/cem/" + sub
            if p in bn:
                try: uvmax(jl(bz.read(p)), acc)
                except Exception: pass
        over = [(u, v, k) for u, v, k in acc if u > ts[0] + 0.01 or v > ts[1] + 0.01]
        if over: bad.append(f"UVFIT {ent}: jem {ts} but a {over[0][2]} reaches {over[0][0]:g},{over[0][1]:g} ({len(over)} regions)")
        if hit:
            w, h = tsize(hit)
            if abs(w / h - ts[0] / ts[1]) > 0.01: bad.append(f"RATIO {ent}: jem {ts} vs {hit.split('textures/')[-1]} {w}x{h}")
            elif show_all: print(f"ok {ent} {ts} {w}x{h}")
    for n in sorted(bn):
        m = re.match(r"assets/minecraft/optifine/random/entity/(.+?)/([a-z0-9_]+?)(\d+)\.png$", n)
        if not m: continue
        for b in (f"assets/minecraft/textures/entity/{m[1]}/{m[2]}.png", f"assets/minecraft/textures/entity/{m[2]}.png"):
            bs = tsize(b)
            if bs: break
        else: continue
        vs = sz(bz.read(n))
        if vs != bs: bad.append(f"VARIANT {n.split('entity/',1)[1]}: {vs[0]}x{vs[1]} vs base {bs[0]}x{bs[1]}")
    print("\n".join(bad) or "no problems"); print(len(bad), "problems")

if __name__ == "__main__":
    main(sys.argv[1], "--all" in sys.argv)
