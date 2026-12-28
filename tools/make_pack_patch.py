#!/usr/bin/env python3
"""Compare a finished pack with the originals and write the patch that tools/build_packs.py needs to make it again.

    python3 tools/make_pack_patch.py "Eclipse Convergence"             (part of the output's file name in packs.json)
    python3 tools/make_pack_patch.py "Ashen Bundle"                    after changing the bundle
    python3 tools/make_pack_patch.py "Ashen Bundle" --dry              only the report; missing originals are allowed

Put the originals into tools/packs/cache first (python3 tools/build_packs.py --check lists them). For each finished file
the patch holds one of: take it from original X; an edit of a file in X; X's picture with new colours (colour numbers
only, no picture), also "onto" the bundle's own rock where the mod copied vanilla's; a shrunk sprite; a map icon (where to cut it from a mob's texture, see convergence-src/tools/map_icons.py); a bushy leaf; or our own new bytes. New bytes are only accepted for paths that match
"own" in packs.json or --own: anything else would be somebody's work that we cannot name a source for, so the maker stops
and lists it. Only for our side; players never run this. (Needs numpy for bushy leaves and Pillow for map icons.)
"""
import argparse, collections, glob, hashlib, io, json, os, re, struct, sys, time, zipfile, zlib
from array import array

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import build_packs as bp

GRADES = [None, [.77, .05, .62], [.80, .04, .62], [.89, .03, .89]]   # the rules in extend_ashen.py


def varint(n):
    out = bytearray()
    while True:
        out.append(n & 127 | (128 if n > 127 else 0))
        n >>= 7
        if not n:
            return bytes(out)


def same_run(a, i, b, j):
    """How many bytes a[i:] and b[j:] share at the start."""
    n, step = 0, 4096
    while step:
        x = a[i + n:i + n + step]
        if len(x) == step and x == b[j + n:j + n + step]:
            n += step
        else:
            step //= 2
    return n


def make_delta(base, new, key=16):
    """(patch, number of bytes that are not in the original)"""
    at = {}
    for i in range(0, len(base) - key + 1, 4):
        at.setdefault(base[i:i + key], i)
    out, i, start, fresh, expect = [], 0, 0, 0, 0
    while i < len(new):
        j, run = expect, same_run(base, expect, new, i)
        if run < key:
            j = at.get(new[i:i + key], -1)
            run = same_run(base, j, new, i) if j >= 0 else 0
        if run < key:
            i += 1
            continue
        while i > start and j > 0 and base[j - 1] == new[i - 1]:
            i, j, run = i - 1, j - 1, run + 1
        out += [varint(i - start), new[start:i], varint(j), varint(run)]
        fresh += i - start
        i += run
        start, expect = i, j + run
    if start < len(new):
        out += [varint(len(new) - start), new[start:], varint(0), varint(0)]
        fresh += len(new) - start
    return b"".join(out), fresh


def make_recolour(src, dst, limit=.10):
    """(frames, rule, corrections, single pixels, colours, solid pixels) that turn src into dst; None if it is another picture."""
    w, h, a = src
    if (w, h) != dst[:2]:
        return None
    pa, pb = array("I", a), array("I", dst[2])
    best = None
    for frames in dict.fromkeys((1, h // w if h > w and h % w == 0 else 1)):
        step, maps, odd = len(pa) // frames, [], []
        for f in range(frames):
            seen = {}
            for p, q in zip(pa[f * step:(f + 1) * step], pb[f * step:(f + 1) * step]):
                c = seen.setdefault(p, {})
                c[q] = c.get(q, 0) + 1
            m = {p: max(c, key=c.get) for p, c in sorted(seen.items())}
            maps.append(m)
            if any(len(c) > 1 for c in seen.values()):
                odd += [i for i in range(f * step, (f + 1) * step) if m[pa[i]] != pb[i]]
        if best is None or len(odd) < len(best[2]):
            best = frames, maps, odd
        if not odd:
            break
    frames, maps, odd = best
    solid = sum(1 for v in dst[2][3::4] if v)
    colours = sum(len(m) for m in maps)
    if len(odd) > max(2, limit * solid):
        return None
    fixes = []
    for n, g in enumerate(GRADES):
        fix = b"".join(bytes([(y - x) & 255 for x, y in zip(bp.grade(array("I", m).tobytes(), g), array("I", m.values()).tobytes())]) for m in maps)
        fixes.append((len(fix) - fix.count(0), n, fix if any(fix) else b""))
    _, n, fix = min(fixes)
    # where nearly every pixel has a colour of its own, ANY picture fits such a list: then it must also resemble the source
    if fix and colours > .5 * solid and solid > 64 and sum(min(v, 256 - v) for i, v in enumerate(fix) if i % 4 < 3) > 40 * len(fix) * .75:
        return None
    spots = b"".join(struct.pack("<I", i) + array("I", [pb[i]]).tobytes() for i in odd)
    return frames, n, fix, spots, colours, solid


HOSTS = "convergence_hosts.json"        # written by extend_ashen.py, not shipped: {"onto": {picture: rock}, "look": {picture: drawn after}}
ICONS = "assets/xaerominimap/entity/icon/(definition|sprite)/"


class Maker:
    def __init__(self, final, packs, pool, own, o):
        self.z, self.packs, self.pool, self.own, self.root = final, packs, pool, own, o.get("root", "")
        self.look, self.mix, self.onto = dict(o.get("look", {})), o.get("patchwork", {}), {}
        if HOSTS in final.NameToInfo:
            hosts = json.loads(final.read(HOSTS))
            self.look.update(hosts["look"])
            self.onto = hosts["onto"]
        self.icons = bool(o.get("map_icons"))
        self.paint = o.get("paint", {})
        skip = [o.get("drop"), "^" + re.escape(HOSTS) + "$", "^" + ICONS if self.icons else None] + ["^" + re.escape(n) + "$" for n in self.paint]
        drop = re.compile("|".join(x for x in skip if x) or r"(?!)")
        self.files = [i for i in final.infolist() if not drop.search(i.filename)]
        self.names = {i.filename for i in self.files}
        self.r = {"root": self.root, "sources": [], "grades": GRADES, "same": {}, "copy": {}, "delta": {}, "new": {}, "recolour": {},
                  "slice": {}, "tidy": {}, "cut": {}, "patchwork": {}, "onto": {}, "bushy": {}, "noise": [0, 0], "total": ""}
        self.blob, self.size, self.longest, self.shapes, self.extra = [], 0, 0, None, {}
        self.count, self.fresh = collections.Counter(), collections.Counter()
        self.unknown, self.dense, self.spots, self.used = [], [], [], set()
        self.by_crc, self.over = {}, {}
        for s, p in packs.items():         # later packs win, like in the bundle
            self.over[s] = sorted({n.split("/")[0] + "/" for n in p.info if "/assets/" in n and not n.startswith("assets/")})
            for n, i in p.info.items():
                self.by_crc[i.CRC, i.file_size, i.is_dir()] = s, n

    def put(self, b):
        if not b:
            return [0, 0]
        self.blob.append(b)
        self.size += len(b)
        return [self.size - len(b), len(b)]

    def sources_for(self, name):
        """Every original with this path: packs from the top one down (with their overlay folders), then mods and the game."""
        short = self.look.get(name) or (name[len(self.root):] if name.startswith(self.root) else name)
        for s, p in reversed(list(self.packs.items())):
            for d in [""] + self.over[s]:
                if d + short in p.info:
                    yield [s, d + short], p.read(d + short)
        for z, i in self.pool.at.get(short, ()) if self.pool else ():
            yield ["mods", short, i.CRC], z.read(i)

    def file(self, info):
        name, short = info.filename, info.filename[len(self.root):]
        rooted = name.startswith(self.root)
        hit = self.by_crc.get((info.CRC, info.file_size, info.is_dir()))
        for s, p in self.packs.items() if rooted else ():    # the same path is the shortest thing to write down
            i = p.info.get(short)
            if i and (i.CRC, i.file_size) == (info.CRC, info.file_size):
                hit = s, short
        data = self.z.read(info)
        if hit and self.packs[hit[0]].read(hit[1]) == data:
            self.used.add(hit[0])
            if rooted and hit[1] == short:
                self.r["same"].setdefault(hit[0], []).append(short)
            else:
                self.r["copy"][name] = list(hit)
            self.count["taken from a pack"] += 1
            return
        if self.own.search(name):
            self.r["new"][name] = self.put(data)
            self.count["our own file"] += 1
            self.fresh["our own file"] += len(data)
            return
        src = list(self.sources_for(name))
        for ref, b in src:
            if b == data:
                self.used.add(ref[0])
                self.r["copy"][name] = ref
                self.count["taken from a mod or the game"] += 1
                return
        if name.endswith(".png"):
            return self.picture(name, data, src)
        for ref, b in src if name.endswith((".json", ".mcmeta")) else ():
            try:
                same = bp.tidy(b) == data
            except ValueError:
                continue
            if same:
                self.used.add(ref[0])
                self.r["tidy"][name] = ref
                self.count["tidied JSON"] += 1
                return
        if src:
            d, fresh = make_delta(b"".join(b for _, b in src), data)
            if fresh <= .6 * len(data) or len(data) < 400:
                self.used.update(ref[0] for ref, _ in src)
                self.r["delta"][name] = [[ref for ref, _ in src], self.put(d)]
                self.count["edited text"] += 1
                self.fresh["edited text"] += fresh
                return
        self.unknown.append(name)

    def picture(self, name, data, srcs):
        dst = bp.png_decode(data)
        crc = zlib.crc32(dst[2])
        if name in self.onto and self.rock(name, dst, srcs, crc):
            return
        for ref, b in srcs:
            try:
                src = bp.png_decode(b)
            except (ValueError, KeyError, zlib.error):
                continue
            m = make_recolour(src, dst)
            if m:
                frames, g, fix, spots, colours, solid = m
                self.r["recolour"][name] = [ref, frames, g, self.put(fix), self.put(spots), crc]
                self.used.add(ref[0])
                self.count["recoloured"] += 1
                self.fresh["colour numbers"] += len(fix)
                if spots:
                    self.spots.append((name, len(spots) // 8, solid))
                if fix and colours > .5 * solid and solid > 64:
                    self.dense.append((name, colours, solid))
                return
            try:
                b4 = json.loads(self.z.read(name + ".mcmeta"))["gui"]["scaling"]["border"]
                size = [dst[0], dst[1]] + ([b4] * 4 if isinstance(b4, int) else [b4[k] for k in ("left", "top", "right", "bottom")])
                if src[0] >= dst[0] and src[1] >= dst[1] and bp.nine_slice(src, *size) == dst:
                    self.r["slice"][name] = [ref, size, crc]
                    self.used.add(ref[0])
                    self.count["shrunk sprite"] += 1
                    return
            except (KeyError, TypeError, ValueError, ZeroDivisionError):
                pass
        if name in self.mix:
            refs = [["out", n] if n in self.names else ["mods", n, self.pool.at[n][0][1].CRC] for n in self.mix[name]]
            px = [bp.png_decode(self.z.read(r[1]) if r[0] == "out" else self.pool.read(r[1], r[2])) for r in refs]
            if bp.patchwork(*px) == dst:
                self.r["patchwork"][name] = [refs, crc]
                self.used.update({r[0] for r in refs} - {"out"})
                self.count["patchwork"] += 1
                return
        if not (name.endswith("_bushy.png") and self.leaf(name, dst, crc)):
            self.unknown.append(name)

    def rock(self, name, dst, srcs, crc):
        """Only what is not rock needs colour numbers."""
        path = "assets/minecraft/textures/block/%s.png" % self.onto[name]
        z, i = self.pool.at[path][0]        # the first one is the game's
        van, ash = bp.png_decode(z.read(i)), bp.png_decode(self.z.read(path))
        for ref, b in srcs:
            src = bp.png_decode(b)
            if src[:2] != dst[:2]:
                continue
            hole = bp.onto(src, van, ash)
            bare = bytearray(dst[2])
            for k in range(0, len(bare), 4):
                if not hole[2][k + 3] and src[2][k + 3]:
                    bare[k:k + 4] = bytes(4)
            m = make_recolour(hole, (dst[0], dst[1], bytes(bare)))
            if not m:
                continue
            frames, g, fix, spots, _, _ = m
            if bp.onto(src, van, ash, frames, GRADES[g], fix, spots) != dst:
                continue
            self.r["onto"][name] = [[ref, ["mods", path, i.CRC], ["out", path]], frames, g, self.put(fix), self.put(spots), crc]
            self.used.update({ref[0], "mods"})
            self.count["on the bundle's own rock"] += 1
            self.fresh["colour numbers"] += len(fix)
            return True
        return False

    def leaf(self, name, dst, crc):
        """A leaf made by bushy() in extend_ashen.py: find the picture that gave the shape and the one that gave the colours."""
        if self.shapes is None:
            import numpy as np
            self.shapes, self.noise = {}, np.random.default_rng(7).random(64 * 64).tolist()
            for n in self.z.namelist():
                if n.endswith("_bushy.png"):
                    img = bp.png_decode(self.z.read(n))
                    self.shapes.setdefault((img[0], img[1], img[2][3::4]), []).append((n, img))
        px = [dst[2][i:i + 4] for i in range(0, len(dst[2]), 4)]
        mask, cols = dst[2][3::4], {p[:3] for p in px if p[3] > 5}
        stem, want = name.rsplit("/", 1)[1][:-10], name.rsplit("/", 1)[0] + "/"
        names = [n for n in list(self.z.namelist()) + list(self.pool.at if self.pool else ()) if n.startswith(want) and n.endswith(".png") and "lea" in n]
        for n in sorted(dict.fromkeys(names), key=lambda n: (stem not in n, n)):
            tries = [(["out", n], self.z.read(n))] if n in self.z.NameToInfo else [(["mods", n, i.CRC], z.read(i)) for z, i in self.pool.at[n]]
            for ref, b in tries:
                img = bp.png_decode(b)
                if n == name or not cols <= {img[2][i:i + 3] for i in range(0, len(img[2]), 4)}:
                    continue
                for sn, simg in self.shapes.get((dst[0], dst[1], mask), ()):
                    if sn != name and bp.bushy(img, simg, self.noise) == dst:
                        self.r["bushy"][name] = [ref, ["out", sn], crc]
                        self.used.update({ref[0]} - {"out"})
                        self.count["bushy leaf"] += 1
                        self.longest = max(self.longest, len(mask))
                        return True
        return False

    def painted(self, here):
        """Our own pixels on somebody's picture: only ours go into the patch."""
        for name, (base, art) in self.paint.items():
            w, h, px = bp.png_decode(self.z.read(base))
            with open(os.path.join(here, art), "rb") as f:
                aw, ah, ours = bp.png_decode(f.read())
            if (w, h) != (aw, ah):
                raise SystemExit("%s and %s differ in size" % (base, art))
            at = [i for i in range(0, len(ours), 4) if ours[i + 3]]
            spots = b"".join(struct.pack("<I", i // 4) + ours[i:i + 4] for i in at)
            done = bytearray(px)
            for i in at:
                done[i:i + 4] = ours[i:i + 4]
            self.r["recolour"][name] = [["out", base], 1, 0, [0, 0], self.put(spots), zlib.crc32(done)]
            self.extra[name] = hashlib.sha1(struct.pack(">II", w, h) + done).digest()
            self.names.add(name)
            self.count["our pixels on a picture"] += 1

    def map_icons(self):
        """The radar icons are not in the finished pack we compare with: they are looked up in the mods each time."""
        sys.path.insert(0, os.path.join(bp.ROOT, "convergence-src", "tools"))
        import map_icons
        mods = os.environ.get("PACK_MODS") or os.path.join(bp.ROOT, "minecraft", "mods")
        made, skipped = map_icons.picks(glob.glob(os.path.join(glob.escape(mods), "*.jar")), self.z)
        for key, (tex, in_mod, box, icon) in made.items():
            name = map_icons.ROOT + "sprite/" + key + ".png"
            want = icon.width, icon.height, icon.tobytes()
            data = self.pool.read(tex, in_mod) if in_mod is not None else self.z.read(tex)
            if bp.cut(bp.png_decode(data), box, *icon.size) != want:
                raise SystemExit("cannot cut the map icon " + key)
            self.r["cut"][name] = [["out", tex] if in_mod is None else ["mods", tex, in_mod], box, list(icon.size), zlib.crc32(want[2])]
            self.extra[name] = hashlib.sha1(struct.pack(">II", *icon.size) + want[2]).digest()
            name, text = map_icons.ROOT + "definition/" + key + ".json", map_icons.definition(key)
            self.r["new"][name] = self.put(text)
            self.extra[name] = hashlib.sha1(text).digest()
        self.used.add("mods")
        self.names |= set(self.extra)
        self.count["map icon"] = len(made)
        if skipped:
            print("  mobs without a map icon: %d (%s)" % (len(skipped), ", ".join(skipped)))

    def finish(self):
        if self.r["bushy"]:
            a = array("d", self.noise[:self.longest])
            if sys.byteorder == "big":
                a.byteswap()
            self.r["noise"] = self.put(a.tobytes())
        order, left = {}, dict(self.r["bushy"])   # a leaf may use another made leaf: put them in an order that works
        while left:
            ready = [n for n, v in left.items() if not any(x[0] == "out" and x[1] in left for x in v[:2])]
            if not ready:
                raise SystemExit("bushy leaves refer to each other")
            for n in ready:
                order[n] = left.pop(n)
        self.r["bushy"] = order
        self.r["sources"] = sorted(self.used)
        for v in self.r["same"].values():
            v.sort()
        made = set(self.r["recolour"]) | set(self.r["slice"]) | set(self.r["patchwork"]) | set(self.r["onto"]) | set(order)
        self.r["total"] = bp.total_sum({n: bp.content_sum(n in made, self.z.read(n)) for n in self.names - set(self.extra)} | self.extra)


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("output")
    ap.add_argument("--final", help="the finished pack, if it is not where packs.json says")
    ap.add_argument("--own", help="more paths (regex) that are our own work")
    ap.add_argument("--dry", action="store_true", help="report only; originals may be missing")
    ap.add_argument("--config", default=os.path.join(bp.PACKS, "packs.json"))
    a = ap.parse_args()
    with open(a.config, encoding="utf-8") as f:
        cfg = json.load(f)
    here = os.path.dirname(os.path.abspath(a.config))
    hits = [o for o in cfg["outputs"] if "patch" in o and a.output.lower() in o["file"].lower()]
    if len(hits) != 1:
        raise SystemExit("name one of: " + ", ".join(o["file"] for o in cfg["outputs"]))
    o, t, cache = hits[0], time.time(), os.path.join(here, "cache")
    packs, gone = {}, []
    for s in o["from"]:
        if s != "mods":
            p = bp.find_source(s, cfg["sources"][s], cache)
            if p:
                packs[s] = bp.Zip(p, cfg["sources"][s].get("strip_root"))
            else:
                gone.append(cfg["sources"][s]["name"])
    if gone:
        print("originals not in", cache + ":", ", ".join(gone))
        if not a.dry:
            raise SystemExit("Nothing written. Put them there first (build_packs.py --check lists them).")
    pool = bp.make_pool(cfg["sources"], cache, True) if "mods" in o["from"] else None
    final = zipfile.ZipFile(a.final or os.path.join(bp.ROOT, o["file"]))
    m = Maker(final, packs, pool, re.compile("|".join(x for x in (o.get("own"), a.own) if x) or r"(?!)"), o)
    for i in m.files:
        m.file(i)
    if m.icons:
        m.map_icons()
    m.painted(here)
    if len(m.files) < len(final.infolist()):
        print("  dropped (\"drop\" in packs.json)   %5d" % (len(final.infolist()) - len(m.files)))
    for k, v in m.count.most_common():
        print("  %-30s %6d%s" % (k, v, "   (%d new bytes)" % m.fresh[k] if k in m.fresh else ""))
    print("  colour numbers: %d bytes" % m.fresh["colour numbers"])
    if m.spots:
        print("  pictures with a few single pixels stored: %d (%d pixels in all)" % (len(m.spots), sum(x[1] for x in m.spots)))
        for x in sorted(m.spots, key=lambda x: -x[1])[:10]:
            print("      %s: %d of %d pixels" % x)
    if m.dense:
        print("  pictures with more than one colour per two pixels (their colour list comes closest to being the picture): %d" % len(m.dense))
        for x in m.dense[:10]:
            print("      %s: %d colours, %d pixels" % x)
    if m.unknown:
        print("  NO SOURCE FOUND for %d files. They are not ours to ship unless you know better (--own):" % len(m.unknown))
        kinds = collections.Counter("/".join(n.split("/")[1:4]) + " *" + os.path.splitext(n)[1] for n in m.unknown)
        for k, v in kinds.most_common(25):
            print("      %5d %s" % (v, k))
        with open(os.path.join(cache, "no-source.txt"), "w", encoding="utf-8") as f:
            f.write("\n".join(m.unknown))
        if not a.dry:
            raise SystemExit("Nothing written. The full list is in " + os.path.join(cache, "no-source.txt"))
    m.finish()
    dest = os.path.join(cache if a.dry else here, o["patch"])
    with zipfile.ZipFile(dest + ".tmp", "w", zipfile.ZIP_DEFLATED) as z:
        for n, d in (("recipe.json", json.dumps(m.r, ensure_ascii=False, separators=(",", ":")).encode()), ("data.bin", b"".join(m.blob))):
            i = zipfile.ZipInfo(n, (2025, 1, 1, 0, 0, 0))
            z.writestr(i, d, zipfile.ZIP_DEFLATED, 9)
    if not m.unknown:       # prove it before keeping it
        out, missing = bp.build(bp.Patch(dest + ".tmp"), packs, pool)
        if missing or set(out) != m.names:
            raise SystemExit("the patch does not rebuild the pack: %s" % missing[:5])
    os.replace(dest + ".tmp", dest)
    print("wrote %s: %d bytes, %.1f s" % (dest, os.path.getsize(dest), time.time() - t))


if __name__ == "__main__":
    main()
