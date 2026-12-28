"""The Cursed Pyramid and the Frosted Prison twice as dense in each direction, WORLD-042: one try for every 40 x 40 chunks instead of
80 x 80. In the first world measured the nearest ones found were about 15400 and 6400 blocks away. Take a building out of DENSER
to leave it as the mod has it. The files are read from the mod, so salt, rules and the zone around it stay.
Only new chunks get more. Cataclysm's eyes follow the new grid, so they no longer lead to buildings that stand already."""
import glob, json, os, zipfile
REQUIRES = ["cataclysm"]
DENSER = ["cursed_pyramid", "frosted_prison"]
SPACING, SEPARATION = 40, 25


def build(g):
    with zipfile.ZipFile(glob.glob(os.path.join(glob.escape(g.mods_dir), "L_Ender*ataclysm*.jar"))[0]) as z:
        for name in DENSER:
            path = f"data/cataclysm/worldgen/structure_set/{name}.json"
            s = json.loads(z.read(path))
            place = s["placement"]
            assert place["type"] == "cataclysm:cataclysm_random_spread" and place["spacing"] > SPACING, (name, place)
            place.update(spacing=SPACING, separation=SEPARATION)
            g.file(path, s)
