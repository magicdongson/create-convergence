#!/usr/bin/env python3
"""Download the resource and shader packs from their authors' own pages and build this pack's versions of them.

    python3 tools/build_packs.py              build what is missing or out of date
    python3 tools/build_packs.py --check      say what would be done; no downloads, no writing
    python3 tools/build_packs.py --offline    use only files already in tools/packs/cache
    python3 tools/build_packs.py --force      build again even if everything is up to date

Needs Python 3.8 or newer and nothing else. Run it after tools/fetch_mods.py, with the game closed.
tools/packs/packs.json lists the originals; the .patch files next to it hold only what we changed.
Every download is checked before use and every result is checked before it replaces the old file. If one pack cannot be
built, the others still are, and the game starts without it.
"""
import argparse, glob, hashlib, io, json, os, shutil, struct, sys, time, urllib.request, zipfile, zlib
from array import array

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACKS = os.path.join(ROOT, "tools", "packs")
AGENT = "Mozilla/5.0 (compatible; pack-setup)"
STAMP = "built by build_packs "


class Problem(Exception):
    """Something the player can read and act on."""


# ------------------------------------------------------------------ png
def png_decode(b):
    """(width, height, RGBA bytes) of any PNG."""
    if b[:8] != b"\x89PNG\r\n\x1a\n":
        raise ValueError("not a PNG")
    at, data, plte, trns = 8, [], b"", None
    while at < len(b):
        n, kind = struct.unpack(">I4s", b[at:at + 8])
        body = b[at + 8:at + 8 + n]
        at += n + 12
        if kind == b"IHDR":
            w, h, depth, ctype, _, _, lace = struct.unpack(">IIBBBBB", body)
        elif kind == b"PLTE":
            plte = body
        elif kind == b"tRNS":
            trns = body
        elif kind == b"IDAT":
            data.append(body)
        elif kind == b"IEND":
            break
    raw = zlib.decompress(b"".join(data))
    ch = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[ctype]
    if not lace:
        return w, h, _rgba(_unfilter(raw, 0, w, h, ch * depth)[0], w, h, depth, ctype, plte, trns)
    out, at = array("I", bytes(4 * w * h)), 0
    for x0, y0, dx, dy in ((0, 0, 8, 8), (4, 0, 8, 8), (0, 4, 4, 8), (2, 0, 4, 4), (0, 2, 2, 4), (1, 0, 2, 2), (0, 1, 1, 2)):
        pw, ph = (w - x0 + dx - 1) // dx, (h - y0 + dy - 1) // dy
        if pw <= 0 or ph <= 0:
            continue
        part, at = _unfilter(raw, at, pw, ph, ch * depth)
        px = array("I", _rgba(part, pw, ph, depth, ctype, plte, trns))
        for y in range(ph):
            s = (y0 + y * dy) * w + x0
            out[s:s + (pw - 1) * dx + 1:dx] = px[y * pw:(y + 1) * pw]
    return w, h, out.tobytes()


def _unfilter(raw, at, w, h, bits):
    n, bpp = (w * bits + 7) // 8, max(1, bits // 8)
    out, up = [], bytearray(n)
    for _ in range(h):
        f, line = raw[at], bytearray(raw[at + 1:at + 1 + n])
        at += n + 1
        if f == 1:
            for i in range(bpp, n):
                line[i] = (line[i] + line[i - bpp]) & 255
        elif f == 2:
            line = bytearray([(a + b) & 255 for a, b in zip(line, up)])
        elif f == 3:
            for i in range(min(bpp, n)):
                line[i] = (line[i] + (up[i] >> 1)) & 255
            for i in range(bpp, n):
                line[i] = (line[i] + ((line[i - bpp] + up[i]) >> 1)) & 255
        elif f == 4:
            for i in range(min(bpp, n)):
                line[i] = (line[i] + up[i]) & 255
            for i in range(bpp, n):
                a, b, c = line[i - bpp], up[i], up[i - bpp]
                pa, pb, pc = abs(b - c), abs(a - c), abs(a + b - c - c)
                line[i] = (line[i] + (a if pa <= pb and pa <= pc else b if pb <= pc else c)) & 255
        out.append(line)
        up = line
    return b"".join(out), at


def _rgba(px, w, h, depth, ctype, plte, trns):
    ch = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}[ctype]
    key = None
    if trns and ctype in (0, 2):
        key = struct.unpack(">%dH" % ch, trns[:2 * ch])
    if depth == 16:
        if key:  # the see-through colour is compared at full depth
            v = struct.unpack(">%dH" % (len(px) // 2), px)
            clear = [v[i:i + ch] == key for i in range(0, len(v), ch)]
        px = px[::2]
    elif depth < 8:
        n, mask, vals = (w * depth + 7) // 8, (1 << depth) - 1, bytearray()
        for y in range(h):
            line = px[y * n:(y + 1) * n]
            vals += bytes([(b >> s) & mask for b in line for s in range(8 - depth, -1, -depth)][:w])
        px = bytes(vals)
        if key:
            clear = [v == key[0] for v in px]
        if ctype == 0:
            px = bytes([v * 255 // mask for v in px])
    elif key:
        clear = [tuple(px[i:i + ch]) == key for i in range(0, len(px), ch)]
    out = bytearray(b"\xff") * (4 * w * h)
    if ctype == 3:
        n = len(plte) // 3
        a = (trns or b"")[:n]
        for c, table in enumerate((plte[0::3], plte[1::3], plte[2::3], a + b"\xff" * (n - len(a)))):
            out[c::4] = px.translate(table + bytes(256 - n))
    elif ch >= 3:
        for c in range(ch):
            out[c::4] = px[c::ch]
    else:
        out[0::4] = out[1::4] = out[2::4] = px[0::ch]
        if ch == 2:
            out[3::4] = px[1::2]
    if key:
        out[3::4] = bytes([0 if c else 255 for c in clear])
    return bytes(out)


def png_encode(w, h, rgba):
    def chunk(kind, body):
        return struct.pack(">I", len(body)) + kind + body + struct.pack(">I", zlib.crc32(kind + body))
    px = array("I", rgba)
    cols = {c: i for i, c in enumerate(dict.fromkeys(px))}
    if len(cols) <= 256:
        pal = array("I", cols).tobytes()
        flat, n, ctype = bytes([cols[c] for c in px]), w, 3
        extra = chunk(b"PLTE", b"".join(pal[i:i + 3] for i in range(0, len(pal), 4))) + chunk(b"tRNS", pal[3::4])
    else:
        flat, n, ctype, extra = rgba, 4 * w, 6, b""
    raw = b"".join(b"\0" + flat[y * n:(y + 1) * n] for y in range(h))
    return (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, ctype, 0, 0, 0)) + extra
            + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


# ------------------------------------------------------------------ the steps a patch is made of
def grade(cols, g):
    """The colour rule [luma factor, luma offset, chroma factor] on RGBA bytes; nearly clear pixels stay as they are."""
    if not g:
        return bytes(cols)
    k, b, c = g
    out = bytearray(cols)
    for i in range(0, len(cols), 4):
        if cols[i + 3] > 5:
            r = [v / 255.0 for v in cols[i:i + 3]]
            lum = r[0] * .299 + r[1] * .587 + r[2] * .114
            for j in range(3):
                out[i + j] = int(min(max(k * lum + b + (r[j] - lum) * c, 0), 1) * 255 + .5)
    return bytes(out)


def recolour(img, frames, g, fix, spots):
    """Give every colour of a picture its new colour. `fix` corrects the rule per colour, sorted by the
    old colour, so it says nothing about where a colour is used."""
    w, h, rgba = img
    px, out, at = array("I", rgba), array("I"), 0
    step = len(px) // frames
    for f in range(frames):
        part = px[f * step:(f + 1) * step]
        cols = sorted(set(part))
        new = grade(array("I", cols).tobytes(), g)
        if fix:
            new = bytes([(a + b) & 255 for a, b in zip(new, fix[at:at + len(new)])])
            at += len(new)
        table = dict(zip(cols, array("I", new)))
        out.extend([table[p] for p in part])
    for i in range(0, len(spots), 8):
        out[struct.unpack("<I", spots[i:i + 4])[0]] = array("I", spots[i + 4:i + 8])[0]
    return w, h, out.tobytes()


def nine_slice(img, w2, h2, left, top, right, bottom):
    """Shrink a stretchable sprite: borders stay, the middle is resampled."""
    w, h, rgba = img
    px = array("I", rgba)

    def axis(n, n2, a, b):
        mid, room = n - a - b, n2 - a - b
        return list(range(a)) + [a + int((i + .5) * mid / room) for i in range(room)] + list(range(n - b, n))
    xs, ys = axis(w, w2, left, right), axis(h, h2, top, bottom)
    return w2, h2, array("I", [px[y * w + x] for y in ys for x in xs]).tobytes()


def bushy(leaf, shape, noise):
    """The shape and shading of one leaf picture in the colours of another (same rule as extend_ashen.py)."""
    def lum(p):
        return p[0] * .299 + p[1] * .587 + p[2] * .114
    src = [leaf[2][i:i + 4] for i in range(0, len(leaf[2]), 4) if leaf[2][i + 3] > 128]
    src.sort(key=lum)
    out = bytearray(shape[2])
    at = [i for i in range(0, len(out), 4) if out[i + 3] > 5]
    order = sorted(range(len(at)), key=lambda n: lum(out[at[n]:at[n] + 3]) + noise[n] * 6)
    for rank, n in enumerate(order):
        out[at[n]:at[n] + 3] = src[rank * len(src) // len(at)][:3]
    return shape[0], shape[1], bytes(out)


def cut(img, box, w2, h2):
    """A piece of a picture, scaled down without blending."""
    w, _, rgba = img
    px, (x0, y0, x1, y1) = array("I", rgba), box

    def steps(start, n, n2):    # adds up like Pillow does: multiplying rounds differently now and then
        out, at = [], n / n2 * .5
        for _ in range(n2):
            out.append(start + int(at))
            at += n / n2
        return out
    xs = steps(x0, x1 - x0, w2)
    return w2, h2, array("I", [px[y * w + x] for y in steps(y0, y1 - y0, h2) for x in xs]).tobytes()


def patchwork(a, b, c):
    """Picture a, with the pixels of c wherever c differs from b (the frost of one leaf put on another)."""
    if not a[:2] == b[:2] == c[:2]:
        raise Problem("pictures of different size")
    x, y, z = (array("I", i[2]) for i in (a, b, c))
    return a[0], a[1], array("I", [r if r != q and r >> 24 else p for p, q, r in zip(x, y, z)]).tobytes()


def onto(img, van, ash, *rule):
    """A block painted on vanilla's rock: the rock's own pixels come from the bundle's rock, the rest is recoloured."""
    w, h, rgba = img
    base, out = van[2][:w * w * 4], bytearray(rgba)
    at = [i for i in range(0, len(out), 4) if out[i + 3] > 127 and rgba[i:i + 3] == base[i % len(base):i % len(base) + 3]]
    for i in at:
        out[i:i + 4] = bytes(4)
    if not rule:
        return w, h, bytes(out)
    out = bytearray(recolour((w, h, bytes(out)), *rule)[2])
    for i in at:
        out[i:i + 4] = ash[2][i % len(base):i % len(base) + 3] + rgba[i + 3:i + 4]
    return w, h, bytes(out)


def tidy(b):
    """Valid JSON from a file with junk behind it."""
    return json.dumps(json.JSONDecoder().raw_decode(b.decode("utf-8-sig", "replace").lstrip())[0], indent=1).encode()


def varint(b, at):
    n = shift = 0
    while True:
        n |= (b[at] & 127) << shift
        at += 1
        if b[at - 1] < 128:
            return n, at
        shift += 7


def undelta(base, d):
    """[new bytes, copy (offset, length) of the original] again and again."""
    out, at = [], 0
    while at < len(d):
        n, at = varint(d, at)
        out.append(d[at:at + n])
        at += n
        off, at = varint(d, at)
        n, at = varint(d, at)
        out.append(base[off:off + n])
    return b"".join(out)


# ------------------------------------------------------------------ originals
class Zip:
    """A zip whose first folder can be ignored (GitHub names it after the branch or commit)."""
    def __init__(self, path, strip=False):
        self.z = zipfile.ZipFile(path)
        cut = (lambda n: n.split("/", 1)[1] if "/" in n else n) if strip else (lambda n: n)
        self.info = {cut(i.filename): i for i in self.z.infolist() if cut(i.filename)}

    def read(self, name):
        return self.z.read(self.info[name])

    def tree(self):
        """One checksum for the names and contents, whatever the zip itself looks like."""
        h = hashlib.sha1()
        for n in sorted(self.info):
            h.update(n.encode() + b"\0" + hashlib.sha1(self.read(n)).digest())
        return h.hexdigest()


class Pool:
    """The pictures inside the installed mods and the game itself, found by path and CRC. Nothing of them is in the repo."""
    def __init__(self, jars):
        self.at = {}
        for j in jars:
            try:
                self._add(zipfile.ZipFile(j), 0)
            except (OSError, zipfile.BadZipFile):
                print("  cannot read", j)

    def _add(self, z, deep):
        for i in z.infolist():
            if i.filename.startswith("assets/") and not i.is_dir():
                self.at.setdefault(i.filename, []).append((z, i))
            elif i.filename.endswith(".jar") and deep < 4:
                try:
                    self._add(zipfile.ZipFile(io.BytesIO(z.read(i))), deep + 1)
                except zipfile.BadZipFile:
                    pass

    def read(self, name, crc):
        for z, i in self.at.get(name, ()):
            if i.CRC == crc:
                return z.read(i)
        return None


def sha1_file(path):
    h = hashlib.sha1()
    with open(path, "rb") as f:
        for part in iter(lambda: f.read(1 << 20), b""):
            h.update(part)
    return h.hexdigest()


def is_source(path, s):
    """Is this file the original we need? By sha1, or by contents where the site makes the zip anew each time."""
    try:
        if s.get("sha1"):
            return os.path.getsize(path) == s["size"] and sha1_file(path) == s["sha1"]
        return Zip(path, s.get("strip_root")).tree() == s["tree"]
    except (OSError, zipfile.BadZipFile, zlib.error):
        return False


def find_source(sid, s, cache):
    names = [os.path.join(cache, s["file"])] + sorted(glob.glob(os.path.join(glob.escape(cache), "*.zip")))
    names += [os.path.join(ROOT, p) for p in s.get("also", [])]
    for p in dict.fromkeys(names):
        if os.path.isfile(p) and is_source(p, s):
            return p
    return None


def by_hand(s, cache, why):
    return Problem("%s\n     Please download it yourself:\n       page:    %s\n       version: %s\n       file:    %s\n"
                   "     Put the file (any name, still zipped) into\n       %s\n     and run this script again."
                   % (why, s["page"], s["version"], s["file"], cache))


def fetch(sid, s, cache):
    if not s.get("url"):
        raise by_hand(s, cache, "%s has to be downloaded by hand." % s["name"])
    print("  downloading %s (%.1f MB) from %s" % (s["name"], s["size"] / 1e6, s["url"].split("/")[2]), flush=True)
    tmp = os.path.join(cache, sid + ".part")
    limit = s["size"] + (0 if s.get("sha1") else s["size"] // 4 + 1000000)
    try:
        got = 0
        with urllib.request.urlopen(urllib.request.Request(s["url"], headers={"User-Agent": AGENT}), timeout=60) as r, open(tmp, "wb") as f:
            for part in iter(lambda: r.read(1 << 16), b""):
                got += len(part)
                if got > limit:
                    break
                f.write(part)
    except OSError as e:
        if os.path.exists(tmp):
            os.remove(tmp)
        raise by_hand(s, cache, "%s could not be downloaded (%s)." % (s["name"], e))
    if got > limit or not is_source(tmp, s):
        os.remove(tmp)
        raise by_hand(s, cache, "%s: what came back is not the file we expect. It was thrown away." % s["name"])
    path = os.path.join(cache, sid + ".zip")
    os.replace(tmp, path)
    return path


def make_pool(sources, cache, offline):
    mods = os.environ.get("PACK_MODS") or os.path.join(ROOT, "minecraft", "mods")
    jars = sorted(set(glob.glob(os.path.join(glob.escape(mods), "*.jar"))) | set(glob.glob(os.path.join(glob.escape(ROOT), "minecraft", "mods", "*.jar"))))
    s = sources["minecraft"]
    prism = os.environ.get("PRISM_DATA") or os.path.dirname(os.path.dirname(ROOT))
    game = os.path.join(prism, *s["prism"].split("/"))
    if not is_source(game, s):
        game = os.path.join(cache, "minecraft.zip")
        if not is_source(game, s):
            if offline:
                raise Problem("The game's own jar is missing. Start the instance once, or run without --offline.")
            game = fetch("minecraft", s, cache)
    return Pool([game] + jars)


# ------------------------------------------------------------------ building
class Patch:
    def __init__(self, path):
        with open(path, "rb") as f:
            raw = f.read()
        self.id = hashlib.sha1(raw).hexdigest()
        z = zipfile.ZipFile(io.BytesIO(raw))
        self.r, self.blob = json.loads(z.read("recipe.json").decode()), z.read("data.bin")
        self.made = set(self.r["recolour"]) | set(self.r["slice"]) | set(self.r["cut"]) | set(self.r["patchwork"]) | set(self.r["bushy"]) | set(self.r.get("onto", ()))

    def bytes(self, ref):
        return self.blob[ref[0]:ref[0] + ref[1]]


def content_sum(p, data):
    """Our own pictures are compared by their pixels, because zlib versions pack them differently."""
    if p:
        w, h, px = png_decode(data)
        data = struct.pack(">II", w, h) + px
    return hashlib.sha1(data).digest()


def total_sum(sums):
    h = hashlib.sha256()
    for n in sorted(sums):
        h.update(n.encode() + b"\0" + sums[n])
    return h.hexdigest()


def zip_total(path, patch):
    z = zipfile.ZipFile(path)
    return total_sum({n: content_sum(n in patch.made, z.read(n)) for n in z.namelist()})


def build(patch, packs, pool):
    """All files of the finished pack, and the ones that had to be left out because a mod is missing or has changed."""
    r, out, sums, missing = patch.r, {}, {}, []

    def read(ref):
        src, name = ref[0], ref[1]
        if src == "mods":
            return pool.read(name, ref[2])
        return out.get(name) if src == "out" else packs[src].read(name)

    def add(name, data, made=False, crc=None):
        if data is None:
            missing.append(name)
            return
        if made:
            w, h, px = data
            if zlib.crc32(px) != crc:
                missing.append(name)
                return
            sums[name] = hashlib.sha1(struct.pack(">II", w, h) + px).digest()
            data = png_encode(w, h, px)
        else:
            sums[name] = hashlib.sha1(data).digest()
        out[name] = data

    for src, names in r["same"].items():
        for n in names:
            add(r["root"] + n, packs[src].read(n))
    for n, ref in r["copy"].items():
        add(n, read(ref))
    for n, (refs, at) in r["delta"].items():
        base = [read(x) for x in refs]
        add(n, None if None in base else undelta(b"".join(base), patch.bytes(at)))
    for n, ref in r["tidy"].items():
        b = read(ref)
        add(n, b and tidy(b))
    for n, at in r["new"].items():
        add(n, patch.bytes(at))
    for n, (ref, frames, g, fix, spots, crc) in r["recolour"].items():
        b = read(ref)
        add(n, b and recolour(png_decode(b), frames, r["grades"][g], patch.bytes(fix), patch.bytes(spots)), True, crc)
    for n, (ref, size, crc) in r["slice"].items():
        b = read(ref)
        add(n, b and nine_slice(png_decode(b), *size), True, crc)
    for n, (refs, crc) in r["patchwork"].items():
        b = [read(x) for x in refs]
        add(n, None if None in b else patchwork(*map(png_decode, b)), True, crc)
    for n, (refs, frames, g, fix, spots, crc) in r.get("onto", {}).items():
        b = [read(x) for x in refs]
        add(n, None if None in b else onto(*map(png_decode, b), frames, r["grades"][g], patch.bytes(fix), patch.bytes(spots)), True, crc)
    for n, (ref, box, size, crc) in r["cut"].items():
        b = read(ref)
        add(n, b and cut(png_decode(b), box, *size), True, crc)
    noise = array("d", patch.bytes(r["noise"])) if r["bushy"] else ()
    if sys.byteorder == "big" and noise:
        noise.byteswap()
    for n, (leaf, shape, crc) in r["bushy"].items():
        a, b = read(leaf), read(shape)
        add(n, bushy(png_decode(a), png_decode(b), noise) if a and b else None, True, crc)
    if not missing and total_sum(sums) != r["total"]:
        raise Problem("The finished pack does not match the expected checksum, so it was not installed.")
    return out, missing


def write_zip(path, files, comment):
    tmp = path + ".tmp"
    try:
        with zipfile.ZipFile(tmp, "w", zipfile.ZIP_DEFLATED) as z:
            for n in sorted(files):
                i = zipfile.ZipInfo(n, (2025, 1, 1, 0, 0, 0))
                i.compress_type = zipfile.ZIP_STORED if n.endswith(("/", ".png", ".ogg")) else zipfile.ZIP_DEFLATED
                i.external_attr = 0o40755 << 16 | 16 if n.endswith("/") else 0o100644 << 16
                z.writestr(i, files[n])
            z.comment = comment.encode()
        os.replace(tmp, path)
    except PermissionError:
        raise Problem("%s is in use. Close the game and run this again." % os.path.basename(path))
    finally:
        if os.path.exists(tmp):
            os.remove(tmp)


def mods_mark():
    """Changes when mods are added, removed or updated."""
    names = []
    for d in {os.environ.get("PACK_MODS") or "", os.path.join(ROOT, "minecraft", "mods")}:
        names += ["%s %d" % (os.path.basename(j), os.path.getsize(j)) for j in glob.glob(os.path.join(glob.escape(d), "*.jar"))] if d else []
    return hashlib.sha1("\n".join(sorted(names)).encode()).hexdigest()[:12]


def is_current(path, patch):
    if not os.path.isfile(path):
        return False
    try:
        with zipfile.ZipFile(path) as z:
            c = z.comment.decode("ascii", "replace")
        if c.startswith(STAMP):
            _, pid, left_out, mark = c.rsplit(" ", 3)
            return pid == patch.id and (left_out == "0" or mark == mods_mark())
        return zip_total(path, patch) == patch.r["total"]
    except (OSError, ValueError, zipfile.BadZipFile, zlib.error):
        return False


def as_it_is(o, src, dest, args, cache):
    """An original that goes into the game unchanged."""
    if is_source(dest, src) and not args.force:
        print("  up to date")
        return
    p = find_source(o["original"], src, cache)
    if args.check:
        print("  %-9s %s" % ("have" if p else "needed", src["name"]))
        return
    if not p:
        if args.offline:
            raise by_hand(src, cache, "%s is not in the cache." % src["name"])
        p = fetch(o["original"], src, cache)
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    try:
        shutil.copyfile(p, dest + ".tmp")
        os.replace(dest + ".tmp", dest)
    except PermissionError:
        raise Problem("%s is in use. Close the game and run this again." % os.path.basename(dest))
    print("  installed, unchanged")


def one(o, cfg, args, cache, state):
    dest = os.path.join(args.out, *o["file"].split("/")) if args.out else os.path.join(ROOT, *o["file"].split("/"))
    if o.get("original"):
        return as_it_is(o, cfg["sources"][o["original"]], dest, args, cache)
    path = os.path.join(PACKS, o["patch"])
    if not os.path.isfile(path):
        print("  no patch for it yet; nothing done")
        return
    patch = Patch(path)
    if not args.force and is_current(dest, patch):
        print("  up to date")
        return
    need = [s for s in patch.r["sources"] if s != "mods"]
    if args.check:
        for s in need:
            print("  %-9s %s" % ("have" if find_source(s, cfg["sources"][s], cache) else "needed", cfg["sources"][s]["name"]))
        return
    files, troubles = {}, []
    for s in need:
        try:
            src = cfg["sources"][s]
            files[s] = find_source(s, src, cache)
            if not files[s]:
                if args.offline:
                    raise by_hand(src, cache, "%s is not in the cache." % src["name"])
                files[s] = fetch(s, src, cache)
        except Problem as e:   # ask for everything that is missing at once
            troubles.append(str(e))
    if troubles:
        raise Problem("\n  !! ".join(troubles))
    t = time.time()
    if "mods" in patch.r["sources"] and state.get("pool") is None:
        state["pool"] = make_pool(cfg["sources"], cache, args.offline)
    out, missing = build(patch, {s: Zip(p, cfg["sources"][s].get("strip_root")) for s, p in files.items()}, state.get("pool"))
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    write_zip(dest, out, "%s%s %d %s" % (STAMP, patch.id, len(missing), mods_mark()))
    print("  built %s: %d files, %.1f MB, %.1f s" % (os.path.basename(dest), len(out), os.path.getsize(dest) / 1e6, time.time() - t))
    if missing:
        print("  %d pictures left out because their mod is missing or was updated; those keep the mod's own look." % len(missing))
        for n in missing[:5]:
            print("    ", n)


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    for a, h in (("--check", "only report"), ("--offline", "never download"), ("--force", "build again")):
        ap.add_argument(a, action="store_true", help=h)
    ap.add_argument("--only", help="build only outputs whose file name contains this")
    ap.add_argument("--out", help="write below this folder instead of the instance (for tests)")
    ap.add_argument("--config", default=os.path.join(PACKS, "packs.json"), help=argparse.SUPPRESS)
    args = ap.parse_args()
    with open(args.config, encoding="utf-8") as f:
        cfg = json.load(f)
    cache = os.path.join(os.path.dirname(os.path.abspath(args.config)), "cache")
    globals()["PACKS"] = os.path.dirname(os.path.abspath(args.config))
    os.makedirs(cache, exist_ok=True)
    bad, state, off = 0, {}, []
    for o in cfg["outputs"]:
        if args.only and args.only.lower() not in o["file"].lower():
            continue
        print(o["file"], flush=True)
        try:
            one(o, cfg, args, cache, state)
        except Problem as e:
            bad += 1
            print("  !!", e)
        except Exception as e:  # one broken pack must not stop the others
            bad += 1
            print("  !! failed: %s: %s" % (type(e).__name__, e))
    # the game forgets a resource pack that was missing when it started
    options = os.path.join(ROOT, "minecraft", "options.txt")
    if os.path.isfile(options) and not (args.check or args.out):
        with open(options, encoding="utf-8", errors="replace") as f:
            line = next((x for x in f if x.startswith("resourcePacks:")), "")
        off = [os.path.basename(o["file"]) for o in cfg["outputs"] if "/resourcepacks/" in o["file"]
               and os.path.isfile(os.path.join(ROOT, o["file"])) and json.dumps("file/" + os.path.basename(o["file"])) not in line]
    if off:
        print("\nSwitched off in the game: %s. Turn on under Options > Resource Packs." % ", ".join(off))
    if bad:
        print("\n%d pack(s) not built. The game still starts; it only looks different until this is fixed." % bad)
    return 1 if bad else 0


if __name__ == "__main__":
    sys.exit(main())
