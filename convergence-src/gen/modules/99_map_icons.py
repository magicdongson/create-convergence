"""Minimap/map radar icons for GeckoLib mobs. Diorama draws a face from the entity model for mobs with ordinary Minecraft
models, but GeckoLib mobs (Undead Revamped, Iron's Spellbooks, Wan's Ancient Beasts...) have no such model and showed as
plain dots. For each GeckoLib mob with a spawn egg, find its .geo.json, take the head bone's front face from its texture
(the Ashen bundle's version when it has one) and ship it as a Xaero-format icon, which Diorama reads:
assets/xaerominimap/entity/icon/definition/<ns>/<mob>.json -> "outlined_sprite:<ns>/<mob>.png". Mobs that already have
an icon file (Naturalist's) are left alone."""
import glob, io, json, os, re, zipfile
from PIL import Image

REQUIRES = []
BUNDLE = os.path.join("..", "minecraft", "resourcepacks", "Ashen Bundle (dino magic).zip")
HEAD = re.compile(r"^(head|skull|face|hed|helmet)(_?\d*)?$|head$", re.I)
MIN_FACE = 4


def _geo_face(geo, tw, th):
    """(u, v, w, h) of the front face of the head's largest cube, in texture pixels, or None."""
    bones = geo.get("bones", [])
    heads = [b for b in bones if HEAD.search(b.get("name", ""))] or [b for b in bones if "head" in b.get("name", "").lower()]
    found = []
    for b in heads:
        for c in b.get("cubes", []):
            w, h, d = (abs(x) for x in c.get("size", [0, 0, 0]))
            uv = c.get("uv")
            if isinstance(uv, list):                     # box UV: north face sits at (u+d, v+d)
                face = (uv[0] + d, uv[1] + d, w, h)
            elif isinstance(uv, dict) and "north" in uv:  # per-face UV
                n = uv["north"]
                s = n.get("uv_size", [w, h])
                face = (n["uv"][0], n["uv"][1], abs(s[0]), abs(s[1]))
            else:
                continue
            if face[2] >= MIN_FACE and face[3] >= MIN_FACE and face[0] + face[2] <= tw and face[1] + face[3] <= th:
                found.append(face)
    return sorted(set(found), key=lambda f: -f[2] * f[3])


def _norm(s):
    s = re.sub(r"(model|renderer|entity|geo|layer)$", "", s.lower().replace("_", ""))
    return re.sub(r"^(the|invisi(ble)?)|\d+$", "", s)


def _class_pairs(z, ns):
    """(class stem, geo path, texture path) for GeckoLib model classes that name both files as constants."""
    out, names = [], z.namelist()
    byname = {n.rsplit("/", 1)[-1]: n for n in names if n.endswith(".class")}
    for n in names:
        if not n.endswith(".class"):
            continue
        b = z.read(n)
        if b".geo.json" not in b:
            continue
        geos = re.findall(rb"geo/[a-z0-9_/.-]+\.geo\.json", b)
        texs = [t for t in re.findall(rb"textures/[a-z0-9_/.-]+\.png", b) if b"glow" not in t and b"emissive" not in t]
        stem = n.rsplit("/", 1)[-1][:-6].split("$")[0]
        if geos and not texs:
            # MCreator style: "textures/entities/" + entity.getTexture(); the default texture name is a string in the entity class
            pre = re.search(rb"textures/[a-z0-9_/]+/", b)
            ent = byname.get(re.sub(r"Model$", "", stem) + "Entity.class")
            if pre and ent:
                tps = []
                for cand in re.findall(rb"[a-z0-9_]{3,40}", z.read(ent)):
                    tp = f"assets/{ns}/{pre.group().decode()}{cand.decode()}.png"
                    if tp in names and tp not in tps and "empty" not in tp and "glow" not in tp:
                        tps.append(tp)
                if tps:
                    out.append((stem, f"assets/{ns}/" + geos[0].decode(), tps))
            continue
        if len(geos) >= 1 and len(texs) >= 1:
            out.append((stem, f"assets/{ns}/" + geos[0].decode(), [f"assets/{ns}/" + t.decode() for t in texs]))
    return out


def build(g):
    # skip our own jar: it holds the icons this module made last time
    jars = [zipfile.ZipFile(os.path.join(g.mods_dir, f)) for f in sorted(os.listdir(g.mods_dir)) if f.endswith(".jar") and not f.startswith("convergence-")]
    bundle = zipfile.ZipFile(BUNDLE) if os.path.exists(BUNDLE) else None
    eggs, geos, texs, have = set(), {}, {}, set()
    for z in jars:
        for n in z.namelist():
            m = re.match(r"assets/([^/]+)/models/item/(.+)_spawn_egg\.json$", n)
            if m and m[1] != "minecraft":
                eggs.add((m[1], m[2]))
            m = re.match(r"assets/([^/]+)/geo/(?:entity/|entities/|mobs?/)?([^/]+?)\.geo\.json$", n)
            if m:
                geos.setdefault((m[1], m[2]), (z, n))
            m = re.match(r"assets/([^/]+)/textures/(?:entity|entities|mobs?)/(?:.*/)?([^/]+?)\.png$", n)
            if m:
                texs.setdefault((m[1], m[2]), (z, n))
            m = re.match(r"assets/xaerominimap/entity/icon/definition/([^/]+)/(.+)\.json$", n)
            if m:
                have.add((m[1], m[2]))
    # model classes pair geo and texture explicitly; prefer them over filename guesses
    pairs = {}
    for z in jars:
        nss = {m[1] for n in z.namelist() for m in [re.match(r"assets/([^/]+)/geo/", n)] if m}
        for ns in nss:
            for stem, gp, tp in _class_pairs(z, ns):
                tp = [t for t in tp if t in z.namelist()]
                if gp in z.namelist() and tp:
                    for key in {_norm(stem), _norm(gp.rsplit("/", 1)[-1][:-9]), _norm(tp[0].rsplit("/", 1)[-1][:-4])}:
                        pairs.setdefault((ns, key), (z, gp, tp))
    import shutil
    shutil.rmtree(os.path.join(g.out, "assets", "xaerominimap"), ignore_errors=True)
    made, skipped = 0, []
    for ns, mob in sorted(eggs):
        if (ns, mob) in have:
            continue
        pick = pairs.get((ns, _norm(mob)))
        if pick is None:   # fall back to a pair whose name contains the mob's (or the reverse)
            nm = _norm(mob)
            cands = [v for (pns, k), v in pairs.items() if pns == ns and len(k) >= 4 and len(nm) >= 4 and (k in nm or nm in k)]
            pick = cands[0] if cands else None
        if pick is not None:
            z, gpath, tpaths = pick
            tex = (z, tpaths)
        elif (ns, mob) in geos:
            z, gpath = geos[(ns, mob)]
            t = texs.get((ns, mob))
            tex = (t[0], [t[1]]) if t else None
        else:
            continue
        if tex is None:
            skipped.append(f"{ns}:{mob} (no texture)")
            continue
        try:
            geo = json.loads(z.read(gpath))["minecraft:geometry"][0]
            desc = geo.get("description", {})
            tw, th = desc.get("texture_width", 64), desc.get("texture_height", 64)
            faces = _geo_face(geo, tw, th)
            if not faces:
                skipped.append(f"{ns}:{mob} (no head bone)")
                continue
            tz, tpaths = tex
            crop = None
            for tpath in tpaths:                                # first texture + head cube that is mostly painted
                data = bundle.read(tpath) if bundle is not None and tpath in bundle.namelist() else tz.read(tpath)
                img = Image.open(io.BytesIO(data)).convert("RGBA")
                sx, sy = img.width / tw, img.height / th       # HD textures: scale the UVs
                for u, v, w, h in faces:
                    c = img.crop((round(u * sx), round(v * sy), round((u + w) * sx), round((v + h) * sy)))
                    a = c.getchannel("A").histogram()
                    if sum(a[128:]) >= 0.5 * c.width * c.height:
                        crop = c
                        break
                if crop is not None:
                    break
            if crop is None:
                skipped.append(f"{ns}:{mob} (blank face)")
                continue
            if max(crop.size) > 16:                             # icons read best at map size
                f = 16 / max(crop.size)
                crop = crop.resize((max(1, round(crop.width * f)), max(1, round(crop.height * f))), Image.NEAREST)
        except Exception as e:
            skipped.append(f"{ns}:{mob} ({type(e).__name__})")
            continue
        out = os.path.join(g.out, "assets", "xaerominimap", "entity", "icon", "sprite", ns, mob + ".png")
        os.makedirs(os.path.dirname(out), exist_ok=True)
        crop.save(out, optimize=True)
        g.file(f"assets/xaerominimap/entity/icon/definition/{ns}/{mob}.json", {"variants": {"default": f"outlined_sprite:{ns}/{mob}.png"}})
        made += 1
    print(f"     map icons: {made} GeckoLib mobs, {len(skipped)} skipped: {', '.join(skipped[:12])}{' ...' if len(skipped) > 12 else ''}")
