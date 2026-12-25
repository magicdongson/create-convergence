"""Files other mods ship for mods that are not installed, or that are plainly broken, and that fill the log with errors at
every start. FILTER names them for the topmost data pack (packs/zz_top, see package.py), which hides them from the game.
Files for a missing mod are only hidden while it is missing. Broken files that matter are repaired instead."""
import io, json, os, re, zipfile
REQUIRES = ["kaleidoscope_nether", "kaleidoscope_cookery", "kaleidoscope_compat"]
CK, KN = "kaleidoscope_cookery", "kaleidoscope_nether"
# recipes that name items of the mod they are filed under
ABSENT = ["corn_delight", "spectrum", "trailandtales_delight", "farm_and_charm", "bakeries", "pineapple_delight", "botanypots", "carryon", "youkaisfeasts"]
BROKEN = [  # namespace, path
    ("farmersdelight", r"recipe/pot/add/cooked_mutton_chops\.json"),     # its result has quotes in its name; the pan has its own chops
    ("cataclysm", r"recipe/pot/(giant_beast_croissant|magma_sweet_and_sour_pork)\.json"),   # dishes the mod no longer has
    (CK, r"tags/block/sickle_breakable_(no|with)_drops\.json"),          # both empty files
]
FOR = [  # hidden while the mod in front is missing
    ("kaleidoscope_tavern", KN, r"recipe/pressing_tub/.*\.json"),
    ("kaleidoscope_world_liquor", "kaleidoscope_chinesefood", r"recipe/freezer/refrigerating/kaleidoscope_world_liquor_compat/.*\.json"),
    ("dye_depot", "create_connected", r"loot_table/blocks/dye_depot_.*\.json"),
    ("minersdelight", "minersdelight", r"data_maps/.*\.json"),
    ("the_ravenous", "bioscanner", r"recipe/scanner\.json"),
]


def data_files(g):
    """(namespace, path) -> contents, for every data file of every mod, also in the packs some mods carry inside."""
    out = {}

    def scan(z):
        for n in z.namelist():
            m = re.match(r"(?:packs/[^/]+/|resourcepacks/[^/]+/)?data/([^/]+)/(.+\.json)$", n)
            if n.endswith(".jar"):
                scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
            elif m:
                out.setdefault((m[1], m[2]), []).append((z, n))
    for f in sorted(os.listdir(g.mods_dir)):
        if f.endswith(".jar") and not f.startswith("convergence"):
            scan(zipfile.ZipFile(os.path.join(g.mods_dir, f)))
    return out


def build(g):
    files = data_files(g)
    rules = [(m, r"(recipe|tags|loot_table|data_maps)/.*") for m in ABSENT if not g.has(m)] + BROKEN
    rules += [(ns, p) for mod, ns, p in FOR if not g.has(mod)]
    # the plush dolls' loot tables, for dolls that were taken out
    rules += [(ns, r"loot_table/blocks/doll_\d+\.json") for ns in (KN, "kaleidoscope_chinesefood")]
    hide = {(ns, path) for ns, path in files for n, p in rules if ns == n and re.fullmatch(p, path)}
    # The game checks a path against ALL patterns once the namespace is in the list, whichever pattern named it. So every
    # path is written out in full, and one that another listed mod has too stays visible.
    spaces = {ns for ns, _ in hide}
    hide -= {(ns, p) for ns, p in hide if any((o, p) in files and (o, p) not in hide for o in spaces)}
    paths = {p for _, p in hide}
    also = sorted((ns, p) for ns, p in files if ns in spaces and p in paths and (ns, p) not in hide)
    assert not also, f"the filter would hide these too: {also}"
    g.file("pack_filter.json", [{"namespace": f"^{re.escape(ns)}$", "path": f"^{re.escape(p)}$"} for ns, p in sorted(hide)])

    # one missing item throws the whole tag away: the same entries, none of them required
    for tag in (f"{KN}:mod_items", f"{CK}:cookery_mod_items"):
        ns, path = tag.split(":")
        vals = []
        for z, n in files[ns, f"tags/item/{path}.json"]:
            for v in json.loads(z.read(n)).get("values", []):
                v = v["id"] if isinstance(v, dict) else v
                if v not in vals and not (v.startswith(f"{CK}:kalc/quark/") and not g.has("quark")) and not (v.startswith(KN + ":glowing_") and not g.has("regions_unexplored")):
                    vals.append(v)
        assert len(vals) > 20, tag
        g.file(f"data/{ns}/tags/item/{path}.json", {"replace": True, "values": [{"id": v, "required": False} for v in vals]})

    # the roast lists a donkey meat that does not exist among its meats
    r = g.orig(KN + ":pot/gilded_barbaric_roast")
    for i, x in enumerate(r["ingredients"]):
        if isinstance(x, list):
            r["ingredients"][i] = [y for y in x if y.get("item") != CK + ":raw_donkey_meat"]
    g.write(KN + ":pot/gilded_barbaric_roast", r)

    # loot modifiers that are empty files, or add a loot table that does not exist
    off = {"neoforge:conditions": [{"type": "neoforge:false"}]}
    if not g.has("eternalnether"):
        for m in ("wither_skeleton_knight", "wraither", "wither_skeleton_horse", "piglin_prisoner", "corpor", "wex", "piglin_hunter"):
            g.file(f"data/{KN}/loot_modifiers/integration/eternalnether/{m}.json", off)
    g.file(f"data/{KN}/loot_modifiers/blocks/nether_wart.json", off)
