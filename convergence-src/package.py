#!/usr/bin/env python3
"""Package conv/build into mods/convergence-1.0.0.jar (lowcode data/asset mod)."""
import glob, json, os, sys, zipfile
from pack_paths import MODS
BUILD, OUT = sys.argv[1], sys.argv[2]
AFTER = ["auric", "fight_club", "weaponarts", "kaleidoscope_nether", "kaleidoscope_chinesefood", "kaleidoscope_compat", "kaleidoscope_contraption", "emi", "create", "createaddition", "create_wizardry", "irons_spellbooks", "cataclysm", "ec_ad", "subterrous", "simulated",
         "aeronautics", "ftbquests", "lithostitched", "tectonic", "natures_spirit", "ars_nouveau", "thaumaturge",
         "create_thaumaturgy", "legendarysurvivaloverhaul", "backpacked", "farmersdelight", "brassterminal", "undead_revamp2",
         "upfall", "create_enchantment_industry", "arsdelight", "farmers_spell", "naturalist", "betterend", "betternether", "icys_better_horses",
         "terrain_slabs", "sereneseasons", "aeronauticswinds", "immersiveengineering", "occultism", "protection_pixel", "irons_artifice",
         "wan_ancient_beasts", "create_connected", "offroad", "ends_delight", "mynethersdelight", "oceansdelight", "lendersdelight",
         "leans_extra_backpacks", "cgs", "ntgl", "windchimes", "waystones", "create_dragons_plus", "streamsreflowing", "trading_floor", "deployer",
         "alloyed", "create_wt", "kaleidoscope_cookery", "advancednetherite", "cataclysm_weaponery", "legendary_monsters",
         "alloygear", "oreganized", "oreganized_argentum", "oreganized_plumbum", "oreganized_electrum", "oreganized_engraved",
         "oreganized_armament", "oreganized_antiques", "oreganized_device", "oreganized_glance", "oreganized_gothic", "oreganized_waxed", "firebox", "comforts", "supergear", "combine", "bettercombat", "throwback", "throwbackfit", "classes", "tomes", "settlements", "offgrid", "handcrafted", "ars_n_spells"]
toml = '''modLoader="lowcodefml"
loaderVersion="[4,)"
license="MIT"

[[mods]]
modId="convergence"
version="1.0.0"
displayName="Create: Convergence"
authors="Generated for this instance"
description=\'\'\'Create-centred progression tying the pack together: cross-mod gates, boss-eye crafting, spell-power trophies, biome cohesion, quest art. Quest book: FTB Quests.\'\'\'

[[dependencies.convergence]]
modId="neoforge"
type="required"
versionRange="[21.1,)"
ordering="NONE"
side="BOTH"
'''
for d in AFTER:
    toml += f'\n[[dependencies.convergence]]\nmodId="{d}"\ntype="optional"\nversionRange="*"\nordering="AFTER"\nside="BOTH"\n'
TMP = OUT + ".tmp"  # write then rename: a running game keeps its open copy intact
with zipfile.ZipFile(TMP, "w", zipfile.ZIP_DEFLATED) as z:
    z.writestr("META-INF/neoforge.mods.toml", toml)
    z.writestr("pack.mcmeta", json.dumps({"pack": {"pack_format": 48, "description": "Create: Convergence"}}))
    n = 0
    for root, _, fs in os.walk(BUILD):
        for f in fs:
            p = os.path.join(root, f)
            rel = os.path.relpath(p, BUILD)
            if rel.split(os.sep)[0] in ("data", "assets"):
                z.write(p, rel); n += 1
    # files Kaleidoscope Compat's always-on data packs also have: worldrules loads these copies above them
    top = 0
    # the mod may sit next to the finished jar, or only in PACK_MODS (git worktree)
    jars = next((j for d in (os.path.dirname(OUT) or ".", MODS) if (j := glob.glob(os.path.join(glob.escape(d), "kaleidoscope_compat-*.jar")))), None)
    if not jars: sys.exit(f"kaleidoscope_compat is not in {MODS}: without it our kitchen files would lose to its own")
    for jar in jars:
        with zipfile.ZipFile(jar) as k:
            theirs = {n.split("/", 2)[2] for n in k.namelist() if n.startswith(("packs/always/data/", "packs/compat/data/")) and n.endswith(".json")}
        for rel in sorted(theirs):
            p = os.path.join(BUILD, rel)
            if os.path.exists(p):
                z.write(p, "packs/zz_top/" + rel); top += 1
    # this pack is on top of all others, so its filter hides files of any mod (gen/modules/00c_quiet_log.py)
    block = json.load(open(os.path.join(BUILD, "pack_filter.json"), encoding="utf-8"))
    z.writestr("packs/zz_top/pack.mcmeta", json.dumps({"pack": {"pack_format": 48, "description": "Create: Convergence overrides"}, "filter": {"block": block}}))
os.replace(TMP, OUT)
print(f"{top} files repeated above Kaleidoscope Compat")
print(f"packaged {n} files -> {OUT}")
