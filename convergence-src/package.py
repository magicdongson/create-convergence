#!/usr/bin/env python3
"""Package conv/build into mods/convergence-1.0.0.jar (lowcode data/asset mod)."""
import json, os, sys, zipfile
BUILD, OUT = sys.argv[1], sys.argv[2]
AFTER = ["kaleidoscope_nether", "kaleidoscope_chinesefood", "kaleidoscope_compat", "kaleidoscope_contraption", "emi", "create", "createaddition", "create_wizardry", "irons_spellbooks", "cataclysm", "ec_ad", "subterrous", "simulated",
         "aeronautics", "ftbquests", "lithostitched", "tectonic", "natures_spirit", "ars_nouveau", "thaumaturge",
         "create_thaumaturgy", "legendarysurvivaloverhaul", "backpacked", "farmersdelight", "brassterminal", "undead_revamp2",
         "upfall", "create_enchantment_industry", "arsdelight", "farmers_spell", "naturalist", "betterend", "betternether", "icys_better_horses",
         "terrain_slabs", "sereneseasons", "aeronauticswinds", "immersiveengineering", "occultism", "protection_pixel", "irons_artifice",
         "wan_ancient_beasts", "create_connected", "offroad", "ends_delight", "mynethersdelight", "oceansdelight", "lendersdelight",
         "leans_extra_backpacks", "cgs", "ntgl", "windchimes", "waystones", "create_dragons_plus", "streamsreflowing", "trading_floor", "deployer",
         "alloyed", "create_wt", "kaleidoscope_cookery", "advancednetherite", "cataclysm_weaponery", "legendary_monsters",
         "alloygear", "oreganized", "oreganized_argentum", "oreganized_plumbum", "oreganized_electrum", "oreganized_engraved",
         "oreganized_armament", "oreganized_antiques", "oreganized_device", "oreganized_glance", "oreganized_gothic", "oreganized_waxed"]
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
os.replace(TMP, OUT)
print(f"packaged {n} files -> {OUT}")
