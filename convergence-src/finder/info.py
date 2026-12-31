"""Where things come from that no recipe, loot table or ore page shows: caught, milked, grown, traded or knocked off in code.

Read from the installed mods' code. finder/src/.../Notes.java shows them in EMI as information pages; an item that is not
there is left out. Write res/assets/finder/notes.json with: python finder/info.py
"""
import json, os

NET = "Use a Capture Net on a live {} to pick it up."
WATER = "Use a Water Bucket on a live {} to pick it up."
notes = []


def note(text, *items):
    notes.append({"text": text, "items": list(items)})


for i, name in {"crab": "Crab", "caterpillar": "Caterpillar", "butterfly": "Butterfly", "ant": "Ant", "rat": "Rat", "scorpion": "Scorpion", "snail": "Snail"}.items():
    note(NET.format(name), "naturalist:" + i)
for i, name in {"minecraft:salmon_bucket": "Salmon", "minecraft:tropical_fish_bucket": "Tropical Fish", "minecraft:pufferfish_bucket": "Pufferfish", "minecraft:axolotl_bucket": "Axolotl",
                "minecraft:tadpole_bucket": "Tadpole", "naturalist:catfish_bucket": "Catfish", "naturalist:bass_bucket": "Bass", "naturalist:starfish_bucket": "Starfish",
                "naturalist:giant_isopod_bucket": "Giant Isopod", "naturalist:anglerfish_bucket": "Anglerfish", "naturalist:jellyfish_bucket": "Jellyfish", "naturalist:ray_bucket": "Ray",
                "naturalist:blobfish_bucket": "Blobfish", "naturalist:piranha_bucket": "Piranha", "betterend:bucket_end_fish": "End Fish",
                "betterend:bucket_cubozoa": "Cubozoa", "wan_ancient_beasts:toxlacanth_bucket": "Toxlacanth"}.items():
    note(WATER.format(name), i)
note("Use a Water Bucket on your own tamed Baby Leviathan to pick it up.", "cataclysm:the_baby_leviathan_bucket")
note("Use an empty Bucket on your own tamed Modern Remnant to pick it up.", "cataclysm:modern_remnant_bucket")
note("Use an empty Bucket on your own tamed Netherite Ministrosity to pick it up.", "cataclysm:netherite_ministrosity_bucket")
note("Use a Glass Bottle on a Glowbug.", "throwback:bottled_glowbug")
note("Use an empty Warded Jar on a badly wounded Taintacle.", "create_thaumaturgy:captured_taintacle")
note("Laid by grown Ducks, as chickens lay eggs.", "naturalist:duck_egg")
note("Laid now and then by a Tainted Chicken.", "thaumaturge:tainted_egg")
note("About one wild fox in fifty carries it in its mouth.", "naturalist:music_disc_wild_ones")
note("Put milk in a cauldron and wait until it has turned into cheese. Then take it out with a Bucket.", "natures_spirit:cheese_bucket")
note("Use a Brush on a Calcite Bud or a Calcite Cluster.", "natures_spirit:chalk_powder")
note("Use Shears on a full silk moth nest or hive in the End. A full hive gives it one time in four.", "betterend:silk_moth_matrix")
note("Boil anything the Teapot has no recipe for.", "kaleidoscope_cookery:mystery_tea")
note("Rarely grows in the wild in the place of an Ice Fern.", "legendarysurvivaloverhaul:ice_fern_gold")
note("Rarely grows in the wild in the place of a Sun Fern.", "legendarysurvivaloverhaul:sun_fern_gold")
note("Sold by a Cryomancer for Fire Ale.", "irons_spellbooks:music_disc_whispers_of_ice")
note("Sold by the horse mod's Wrangler villagers in savanna villages.", "icys-better-horses:sombrero")
note("Breaks off the Withered Abomination during the fight: one horn when it is cracked, the second when it is badly cracked.", "legendary_monsters:withered_horn")
note("Breaks off the Frostbitten Golem during the fight: one shard when it is cracked, the second when it is badly cracked.", "legendary_monsters:primal_ice_shard")
note("Left behind by the knight you summoned, when it falls.", "legendary_monsters:deactivated_knight_summoner")
note("Left behind by the guard you summoned, when it falls.", "legendary_monsters:deactivated_guard_summoner")

if __name__ == "__main__":
    seen = [i for n in notes for i in n["items"]]
    assert len(seen) == len(set(seen)), "an item twice"
    path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "res/assets/finder/notes.json")
    with open(path, "w", encoding="utf-8", newline="\n") as f:
        json.dump(notes, f, indent=1)
    print(len(notes), "notes")
