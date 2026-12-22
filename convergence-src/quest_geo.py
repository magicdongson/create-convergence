"""Side view of a GeckoLib (Bedrock) model as a 32x32 icon, for items that have no flat picture (Create: Gunsmithing's guns)."""
import math
from PIL import Image

ARMS = {"right_arm_anim", "left_arm_anim", "muzzle_flash", "muzzle_smoke", "muzzle_effect"}
# parts that are only there once an attachment is fitted
FITTED = {"flintlock": "scope long_blunderbuss_barrel blunderbuss_barrel long_barrel grenade_launcher melee2 multi_shot blunderbuss_back stock",
          "revolver": "scope silencer long_barrel belt piston_head piston stock", "shotgun": "stock long_barrels spread_barrels drum pump drum_reload drum_back",
          "nailgun": "steam_engine split_barrel stock", "gatling": "big_drum_base steam_engine", "hammer": "axe shotgun_receiver", "blazegun": "engine potion_tank",
          "launcher": "scope rocket_container auto_launcher grappling_hook ballistazooka item_launcher"}


def _rot(r):
    x, y, z = (math.radians(a) for a in (-r[0], -r[1], r[2]))
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    return [[cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx], [sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx], [-sy, cy * sx, cy * cx]]


def _turn(piv, r):
    if not r or not any(r):
        return lambda p: p
    m, c = _rot(r), (-piv[0], piv[1], piv[2])
    return lambda p: tuple(c[i] + sum(m[i][k] * (p[k] - c[k]) for k in range(3)) for i in range(3))


def render(geo, tex, name, angle=35, size=32, over=4):
    geo = geo["minecraft:geometry"][0]
    bones = {b["name"]: b for b in geo["bones"]}
    skip = ARMS | set(FITTED.get(name, "").split())
    k = tex.width / geo["description"]["texture_width"]
    px, faces = tex.load(), []
    for b in bones.values():
        line, n = [], b
        while n:
            line.append(n)
            n = bones.get(n.get("parent"))
        if any(n["name"] in skip for n in line):
            continue
        turns = [_turn(n.get("pivot", (0, 0, 0)), n.get("rotation")) for n in line]
        for c in b.get("cubes", []):
            t0, g = _turn(c.get("pivot", (0, 0, 0)), c.get("rotation")), c.get("inflate", 0)
            (ox, oy, oz), (w, h, d) = c["origin"], c["size"]
            x0, x1, y0, y1, z0, z1 = -ox - w - g, -ox + g, oy - g, oy + h + g, oz - g, oz + d + g

            def at(p):
                p = t0(p)
                for t in turns:
                    p = t(p)
                return p
            uv = c.get("uv", [0, 0])
            if isinstance(uv, list):
                u, v = uv
                w, h, d = (math.floor(q) for q in (w, h, d))
                uv = {"east": ([u, v + d], [d, h]), "north": ([u + d, v + d], [w, h]), "west": ([u + d + w, v + d], [d, h]), "south": ([u + 2 * d + w, v + d], [w, h]),
                      "up": ([u + d, v], [w, d]), "down": ([u + d + w, v + d], [w, -d])}
            else:
                uv = {f: (q["uv"], q["uv_size"]) for f, q in uv.items() if "uv_size" in q}
            # corner, where u goes, where v goes
            corner = {"north": ((x1, y1, z0), (x0, y1, z0), (x1, y0, z0)), "south": ((x0, y1, z1), (x1, y1, z1), (x0, y0, z1)), "east": ((x1, y1, z1), (x1, y1, z0), (x1, y0, z1)),
                      "west": ((x0, y1, z0), (x0, y1, z1), (x0, y0, z0)), "up": ((x0, y1, z0), (x1, y1, z0), (x0, y1, z1)), "down": ((x0, y0, z1), (x1, y0, z1), (x0, y0, z0))}
            faces += [(tuple(at(p) for p in corner[f]), *uv[f]) for f in uv]
    a = math.radians(angle)

    def flat(p):  # from the gun's left, muzzle to the upper right
        x, y = -p[2], p[1]
        return x * math.cos(a) - y * math.sin(a), -(x * math.sin(a) + y * math.cos(a)), p[0]
    faces = [(tuple(flat(p) for p in f), o, s) for f, o, s in faces]
    pts = [q for (o, u, v), _, _ in faces for q in (o, u, v, tuple(u[i] + v[i] - o[i] for i in range(3)))]
    mx, my = min(p[0] for p in pts), min(p[1] for p in pts)
    W, H = max(p[0] for p in pts) - mx, max(p[1] for p in pts) - my
    n = size * over
    s = (n - 2 * over) / max(W, H)
    dx, dy = (n - W * s) / 2 - mx * s, (n - H * s) / 2 - my * s
    out, depth = Image.new("RGBA", (n, n)), {}
    op = out.load()
    for (o, u, v), (tu, tv), (tw, th) in faces:
        ax, ay, bx, by = (u[0] - o[0]) * s, (u[1] - o[1]) * s, (v[0] - o[0]) * s, (v[1] - o[1]) * s
        det = ax * by - ay * bx
        if abs(det) < 1e-6:
            continue
        X, Y = o[0] * s + dx, o[1] * s + dy
        xs, ys = (X, X + ax, X + bx, X + ax + bx), (Y, Y + ay, Y + by, Y + ay + by)
        for j in range(max(0, int(min(ys))), min(n, int(max(ys)) + 1)):
            for i in range(max(0, int(min(xs))), min(n, int(max(xs)) + 1)):
                rx, ry = i + .5 - X, j + .5 - Y
                p, q = (rx * by - ry * bx) / det, (ax * ry - ay * rx) / det
                if not (0 <= p < 1 and 0 <= q < 1):
                    continue
                z = o[2] + p * (u[2] - o[2]) + q * (v[2] - o[2])
                if z <= depth.get((i, j), -1e9):
                    continue
                c = px[min(tex.width - 1, max(0, int((tu + p * tw) * k))), min(tex.height - 1, max(0, int((tv + q * th) * k)))]
                if c[3] > 100:
                    depth[i, j] = z
                    op[i, j] = c[:3] + (255,)
    r = out.resize((size, size), Image.BOX)
    r.putdata([(p[0], p[1], p[2], 255) if p[3] > 90 else (0, 0, 0, 0) for p in r.getdata()])
    return r
