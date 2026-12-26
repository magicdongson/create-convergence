#!/usr/bin/env python3
"""Everything around infused food in Flavor Buffs: the infusions with their reagents, effects and price, the recipes, badges,
effect icons, advancements for the quests, names, and the list of drinks that are no food to the game.
Change a table and run: python3 tools/infusions.py"""
import json, os, re, shutil, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import essences
from essences import AMOUNT, ESSENCES, FOOD_LEVEL, FOOD_TIME

RES = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "flavorbuffs", "res")
ARS = "bastion bombegrante dawnberry flashpine frostaya lightchee mendosteen source_berry".split()
DRINKS = {
    "legendarysurvivaloverhaul": [f + "_juice" for f in "apple beetroot cactus carrot chorus_fruit glistering_melon glow_berries golden_apple golden_carrot melon pumpkin sweet_berries".split()],
    "farmersdelight": ["apple_cider", "hot_cocoa", "melon_juice"],
    "wildorchard": [f + "_juice" for f in "pear plum orange cherry black_apple gildfruit enchanted_golden_apple root_fruit golden_root_fruit".split()] + ["lemonade", "coconut_water", "coffee", "espresso", "latte", "mocha", "iced_coffee",
                    "sun_fern_tea", "ice_fern_tea", "golden_sun_tea", "golden_ice_tea", "twin_fern_tea", "iraqi_chai"],
    "farmers_spell": ["goodberry_juice", "pumpkin_juice", "butterbeer", "arcane_cocoa"],
    "arsdelight": [f + k for f in ARS for k in ("_tea", "_hornbeer")],
    "ends_delight": ["bubble_tea", "chorus_flower_tea", "chorus_fruit_milk_tea", "chorus_fruit_wine"],
    "create": ["builders_tea"],
    "betterend": ["umbrella_cluster_juice"],
}
# These hold caffeine already: with washed redstone they are overcharged at once.
COFFEE = ["wildorchard:" + n for n in "coffee espresso latte mocha iced_coffee chocolate_coffee_beans tiramisu".split()]
# reagents: item tags, one item of each per food. last: how much longer the food's own effects last. level: levels added to them.
# gives: extra effects (id:seconds[:level from 0]). lasts: how long the price waits. after: what comes then. special: heart, teleport, burst.
INFUSIONS = {
    "lasting": dict(reagents=["c:dusts/redstone"], last=1.75, colour="c81414"),
    "potent": dict(reagents=["c:dusts/glowstone"], last=.5, level=1, colour="f0c040"),
    "caffeinated": dict(reagents=["flavorbuffs:reagents/coffee"], last=1.25, colour="b07a4a", gives=["speed:60", "haste:60", "flavorbuffs:quick_hands:60"]),
    "energized": dict(reagents=["flavorbuffs:reagents/washed_redstone"], last=1.5, colour="ff4a4a", gives=["speed:120:1", "haste:120:1", "flavorbuffs:quick_hands:120:1"], lasts=120, after=["flavorbuffs:energy_crash:60"]),
    "overcharged": dict(reagents=["flavorbuffs:reagents/coffee", "flavorbuffs:reagents/washed_redstone"], last=1.5, level=1, colour="ff40a0", gives=["speed:160:2", "haste:160:2", "flavorbuffs:quick_hands:160:2"],
                        lasts=160, after=["flavorbuffs:energy_crash:120:1", "nausea:10", "darkness:10"], special="heart"),
    "gilded": dict(reagents=["c:ingots/gold"], last=1.25, colour="fbcf57", gives=["luck:120", "absorption:80"]),
    "fiery": dict(reagents=["flavorbuffs:reagents/blaze_powder"], colour="ff8a20", gives=["strength:60", "legendarysurvivaloverhaul:cold_resistance:120"]),
    "frosted": dict(reagents=["flavorbuffs:reagents/packed_ice"], colour="8ad4ff", gives=["fire_resistance:40", "legendarysurvivaloverhaul:heat_resistance:120"]),
    "vital": dict(reagents=["flavorbuffs:reagents/ghast_tear"], colour="ff9ac0", gives=["regeneration:20", "health_boost:120"]),
    "arcane": dict(reagents=["c:gems/source"], colour="c080ff", gives=["ars_nouveau:mana_regen:120:1"]),
    "phased": dict(reagents=["c:ender_pearls"], colour="30c8a0", gives=["slow_falling:60", "jump_boost:60:1"], lasts=60, special="teleport"),
    "hushed": dict(reagents=["flavorbuffs:reagents/echo_shard"], colour="2aa0b4", gives=["invisibility:80", "night_vision:80"], lasts=80, after=["darkness:20", "slowness:10"]),
    "withered": dict(reagents=["flavorbuffs:reagents/wither_rose"], colour="8a8a9a", gives=["strength:80:1", "resistance:80"], lasts=80, after=["wither:8:1", "weakness:30"]),
    "volatile": dict(reagents=["flavorbuffs:reagents/blaze_powder", "flavorbuffs:reagents/gunpowder"], colour="ff5a14", gives=["strength:60:2", "speed:60:1", "fire_resistance:60"], lasts=60, special="burst"),
}
# The strongest ones, for the end of the game: one Essence for every effect a potion can hold. Table and rules: essences.py.
FULL = lambda e: e if ":" in re.sub(r"(:\d+)+$", "", e) else "minecraft:" + e
for _n, (_item, _, _, _gives, _c, _) in ESSENCES.items():
    INFUSIONS[_n] = dict(reagents=[f"flavorbuffs:reagents/{_item}_essence"], last=FOOD_TIME, level=FOOD_LEVEL, colour=_c, gives=_gives.split(","))
OWN_TAGS = {"coffee": ["?wildorchard:ground_coffee"], "washed_redstone": ["flavorbuffs:washed_redstone"], "blaze_powder": ["minecraft:blaze_powder"], "gunpowder": ["minecraft:gunpowder"], "packed_ice": ["minecraft:packed_ice"],
            "ghast_tear": ["minecraft:ghast_tear"], "echo_shard": ["minecraft:echo_shard"], "wither_rose": ["minecraft:wither_rose"]}
OWN_TAGS.update({e[0] + "_essence": [f"flavorbuffs:{e[0]}_essence"] for e in ESSENCES.values()})
PRICE = {"energized": "Energy Crash when it ends", "overcharged": "Strains the heart; a second one can kill. Heavy crash when it ends", "phased": "Throws you somewhere nearby when it ends",
         "hushed": "The dark catches up when it ends", "withered": "Withers you when it ends", "volatile": "Bursts when it ends: keep away from friends"}
FEEL = {"energized": "Speed, Haste and Quick Hands now, an Energy Crash later. Milk does not help.", "overcharged": "Your heart hurts every ten seconds. Do not take another stimulant now.", "phased": "You will be thrown a few blocks away when this ends.",
        "hushed": "Darkness follows when this ends.", "withered": "Wither and weakness follow when this ends.", "volatile": "You burst when this ends. Blocks are safe, people are not."}

BOLT = "...000.\n..0330.\n.03200.\n0332220\n.00220.\n.0220..\n.000..."
ART = {  # 7x7: 0 outline, 1 dark, 2 colour, 3 light
    "lasting": ".00000.\n0333330\n.02220.\n..030..\n.02120.\n0222220\n.00000.",
    "potent": "...0...\n..030..\n0003000\n0333330\n.02320.\n0230320\n00...00",
    "caffeinated": "..000..\n.03200.\n0332020\n0320220\n0202210\n.00210.\n..000..",
    "energized": BOLT,
    "overcharged": "0.000.0\n.03330.\n0313130\n0333330\n.02220.\n0.020.0\n..000..",
    "gilded": ".......\n.00000.\n0333330\n0322220\n0222210\n.00000.\n.......",
    "fiery": "..0....\n..00.0.\n.02000.\n.032200\n0233220\n0233210\n.00000.",
    "frosted": "...0...\n0.030.0\n.03230.\n0323230\n.03230.\n0.030.0\n...0...",
    "vital": ".......\n.00.00.\n0330220\n0322220\n.02220.\n..020..\n...0...",
    "arcane": "...0...\n..030..\n.03320.\n0333210\n.02210.\n..010..\n...0...",
    "phased": "..000..\n.02220.\n0231320\n0210120\n0221220\n.02220.\n..000..",
    "hushed": "..00...\n.0320..\n032000.\n0320...\n0322000\n.022230\n..0000.",
    "withered": ".00000.\n0333330\n0103010\n0332330\n.03230.\n.03030.\n..0.0..",
    "mighty": ".....00\n....030\n00.0320\n030320.\n.0220..\n030030.\n00..00.",
    "swift": "0000...\n033200.\n.003320\n0332210\n.003320\n033200.\n0000...",
    "renewing": "..000..\n..030..\n0003000\n0333220\n0002000\n..020..\n..000..",
    "fireproof": "0000000\n0332220\n0320220\n0200120\n0200110\n.02110.\n..000..",
    "nocturnal": ".......\n..000..\n.03320.\n0301020\n.03220.\n..000..\n.......",
    "volatile": "....0.0\n...030.\n..01000\n.02210.\n0322210\n0222210\n.00000.",
}
ART.update(essences.ART)


def rgb(h): return tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
def mix(a, b, t): return tuple(int(x * (1 - t) + y * t) for x, y in zip(a[:3], b[:3])) + (255,)


def save(path, data):
    p = os.path.join(RES, path); os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, "w") as f: json.dump(data, f, indent=1, ensure_ascii=False)


def picture(path, img):
    p = os.path.join(RES, "assets", "flavorbuffs", "textures", path + ".png"); os.makedirs(os.path.dirname(p), exist_ok=True); img.save(p)


def badge(how):
    c = rgb(INFUSIONS[how]["colour"])
    pal = {"0": mix(c, (12, 6, 10), .85), "1": mix(c, (12, 6, 10), .45), "2": c, "3": mix(c, (255, 255, 255), .55)}
    img = Image.new("RGBA", (7, 7), (0, 0, 0, 0))
    for y, row in enumerate(ART[how].split("\n")):
        assert len(row) == 7, (how, row)
        for x, ch in enumerate(row):
            if ch != ".": img.putpixel((x, y), pal[ch])
    return img


def icon(how):
    """The badge at twice the size, a little smoother, as an effect icon (18x18)."""
    img = Image.new("RGBA", (18, 18), (0, 0, 0, 0)); img.paste(badge(how).resize((14, 14), Image.NEAREST), (2, 2)); return img


def drawn(text, pal):
    img = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
    for y, row in enumerate(text.strip("\n").split("\n")):
        for x, ch in enumerate(row):
            if ch != ".": img.putpixel((x, y), rgb(pal[ch]))
    return img


HANDS = """
..................
..........000.....
.........03320....
....00..033210....
...0330033210.....
...03320332100....
....0332332033 0..
.00..03322203320..
0330..0222233210..
.03300222222210...
..0332222222210...
...032222222100...
....02222222110...
.....0222221100...
......01221110....
......0555550.....
......0545450.....
.......00000......
""".replace(" ", "3")
CRASH = """
..................
..00000000000000..
.0222222222222220.
.0211111111111120.
.0211111111111120000
.0214411111111120.0
.0214411111111120.0
.0214411111111120.0
.0214411111111120000
.0211111111111120.
.0222222222222220.
..00000000000000..
......0..0........
.....03003 0......
.....0330330......
......03330.......
.......030........
........0.........
""".replace(" ", "3")
# washed redstone: a smooth clean pile in the muted reds of the Ashen pack, still wet
WASHED = """
................
................
.......00.......
......0340......
.....034430.....
....03433220....
....03332220.6..
...0333232210...
..034332222210..
..0333222221210.
.03322322112110.
.0222221211110.6
..00111110000...
.6..00000...56..
.....6..........
................
"""


# an essence: a small corked flask, a glowing drop of the potion in dark glass with a band of netherite
FLASK = """
................
......000.......
.....0ab10......
......0b0.......
.....0ggg0......
......0h0.......
.....0hgg0......
....0h455g0.....
...0h455431g0...
...0h554332g0...
...0mnnnnnmm0...
...0h433221g0...
....0g3221g0....
.....0gggg0.....
......0000......
................
"""


def flask(colour):
    c, dark = rgb(colour), (12, 6, 10)
    p = {"0": (18, 14, 18, 255), "a": rgb("8a6a48"), "b": rgb("6a4a30"), "g": rgb("4a4650"), "h": rgb("8c8894"), "m": rgb("2e2a2e"), "n": rgb("5a5054"),
         "1": mix(c, dark, .55), "2": mix(c, dark, .35), "3": mix(c, dark, .15), "4": mix(c, (255, 255, 255), .2), "5": mix(c, (255, 255, 255), .55)}
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(FLASK.strip("\n").split("\n")):
        for x, ch in enumerate(row):
            if ch != ".": img.putpixel((x, y), p[ch])
    return img


# what a food fills beyond hunger: a gold rim around the hunger icon of the Ashen pack, like the water mod rims its drops
RIM = """
.....00..
....0000.
...0...00
..0.....0
.0.....0.
0.....0..
0....0...
00..0....
.000.....
"""


def saturation():
    """The rim as an icon for the tooltip (HungerTip.java), whole and left half dim."""
    for name, pal in (("saturation_full", ("f4d35e", "f4d35e")), ("saturation_half", ("6e5a2a", "f4d35e"))):
        img = Image.new("RGBA", (9, 9), (0, 0, 0, 0))
        for y, row in enumerate(RIM.strip("\n").split("\n")):
            for x, ch in enumerate(row):
                if ch == "0": img.putpixel((x, y), rgb(pal[x > 4]))
        picture("gui/" + name, img)


INSTANT = {"instant_health", "instant_damage", "instant_mana", "antivenom"}


def about(n, i, how):
    """All of an infusion in one text, for the tooltip of its reagent."""
    names = {"flavorbuffs:quick_hands": "Quick Hands", "legendarysurvivaloverhaul:cold_resistance": "Cold Resistance", "legendarysurvivaloverhaul:heat_resistance": "Heat Resistance", "ars_nouveau:mana_regen": "Mana Regeneration",
             "flavorbuffs:energy_crash": "Energy Crash", "oreganized:stunning": "Brain Damage", "undead_revamp2:honeysplat": "Stinky Honey", "undead_revamp2:moonflowersscent": "Scent of Minos", "undead_revamp2:sleepwalking": "Sleep Walking"}
    def effect(e):
        *key, last = e.split(":")
        level = 0
        if len(key) > 1 and key[-1].isdigit(): level, last = int(last), key.pop()
        key = ":".join(key)
        return names.get(key, key.split(":")[-1].replace("_", " ").title()) + " " * (level > 0) + ["", "II", "III", "IV", "V"][level], 0 if key.split(":")[-1] in INSTANT else int(last)
    def group(l):
        by = {}
        for e in l: name, t = effect(e); by.setdefault(t, []).append(name)
        return ", ".join(" and ".join(v) + (f" for {t // 60}:{t % 60:02d}" if t else " at once") for t, v in by.items())
    text = []
    if how: text.append("The food's own effects " + ", ".join(how).replace("lasts", "last").replace("one level", "and are one level").replace("two levels", "and are two levels") + ".")
    if i.get("gives"): text.append("Gives " + group(i["gives"]) + ".")
    if i.get("after"): text.append("Then " + group(i["after"]) + ".")
    special = {"heart": "Hurts you every 10 seconds.", "teleport": "Then throws you a few blocks away.", "burst": "You burst when it ends."}.get(i.get("special"))
    if special: text.append(special)
    return " ".join(text)

def main():
    for d in ("recipe", "advancement", "tags", "damage_type"): shutil.rmtree(os.path.join(RES, "data", "flavorbuffs", d), ignore_errors=True)
    shutil.rmtree(os.path.join(RES, "assets", "flavorbuffs", "textures", "gui"), ignore_errors=True)
    save("flavorbuffs_drinks.json", [f"{m}:{d}" for m, l in DRINKS.items() for d in l])
    save("flavorbuffs_infusions.json", {n: {"last": 1, "level": 0, "gives": [], "lasts": 0, "after": [], "special": "", **i} for n, i in INFUSIONS.items()})
    tag = lambda path, v: save(f"data/{path}.json", {"values": [{"id": x[1:], "required": False} if x[0] == "?" else x for x in v]})
    for t, v in OWN_TAGS.items(): tag("flavorbuffs/tags/item/reagents/" + t, v)
    tag("flavorbuffs/tags/item/coffee", ["?" + c for c in COFFEE])
    lang_file = os.path.join(RES, "assets", "flavorbuffs", "lang", "en_us.json")
    lang = {k: v for k, v in json.load(open(lang_file)).items() if not k.startswith(("flavorbuffs.infus", "advancements.flavorbuffs"))}
    for n, i in INFUSIONS.items():
        need = [{"type": "neoforge:mod_loaded", "modid": m} for m in sorted({FULL(e).split(":")[0] for e in i.get("gives", [])} - {"minecraft", "flavorbuffs"}) if n in ESSENCES]
        need += [{"type": "neoforge:not", "value": {"type": "neoforge:tag_empty", "tag": r}} for r in i["reagents"]]
        save(f"data/flavorbuffs/recipe/infusing/{n}.json", {"neoforge:conditions": need, "type": "flavorbuffs:infusing", "infusion": n})
        save(f"data/flavorbuffs/advancement/infused/{n}.json", {"criteria": {"eaten": {"trigger": "minecraft:impossible"}}})  # given by the mod, asked for by the quests
        picture("gui/" + n, badge(n))
        name = n.capitalize()
        lang["flavorbuffs.infused." + n] = name + " %s"
        lang["flavorbuffs.infusion." + n] = name
        how = []
        if i.get("last", 1) != 1: how.append("lasts %s as long" % ("half" if i["last"] == .5 else f"{i['last']:g}x"))
        if i.get("level"): how.append(["", "one level", "two levels"][i["level"]] + " stronger")
        lang[f"flavorbuffs.infusion.{n}.how"] = ("Own effects: " + ", ".join(how)) if how else ""
        lang[f"flavorbuffs.infusion.{n}.desc"] = about(n, i, how)
        if n in PRICE:
            lang[f"flavorbuffs.infusion.{n}.price"] = PRICE[n]
            lang["effect.flavorbuffs." + n] = name; lang[f"effect.flavorbuffs.{n}.description"] = FEEL[n]
            picture("mob_effect/" + n, icon(n))
    for item, name, made, gives, colour, _ in ESSENCES.values():
        n = item + "_essence"
        picture("item/" + n, flask(colour))
        save(f"assets/flavorbuffs/models/item/{n}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "flavorbuffs:item/" + n}})
        lang["item.flavorbuffs." + n] = "Essence of " + name
        base = [{"item": v[1:]} if v[0] == "=" else {"type": "neoforge:components", "items": "minecraft:potion", "components": {"minecraft:potion_contents": {"potion": v if ":" in v else "minecraft:" + v}}} for v in made]
        mods = sorted({(v.strip("=") if ":" in v else "minecraft:").split(":")[0] for v in made} | {FULL(e).split(":")[0] for e in gives.split(",")})
        need = [{"type": "neoforge:mod_loaded", "modid": m} for m in mods if m != "minecraft"]
        save(f"data/flavorbuffs/recipe/essence/{item}.json", {**({"neoforge:conditions": need} if need else {}), "type": "minecraft:crafting_shapeless", "category": "misc", "group": "essence",
             "ingredients": [base[0] if len(base) == 1 else {"type": "neoforge:compound", "children": base}, {"item": "minecraft:dragon_breath"}, {"item": "minecraft:netherite_scrap"}], "result": {"id": "flavorbuffs:" + n, "count": AMOUNT}})
    lang.update({"emi.category.flavorbuffs.infusing": "Food Infusion", "flavorbuffs.reagent": "Craft with any food: %s", "effect.flavorbuffs.quick_hands": "Quick Hands", "effect.flavorbuffs.quick_hands.description": "Attacks and places blocks faster.",
                 "effect.flavorbuffs.energy_crash": "Energy Crash", "effect.flavorbuffs.energy_crash.description": "Slower steps, swings and digging. Milk does not help.", "item.flavorbuffs.washed_redstone": "Washed Redstone",
                 "death.attack.flavorbuffs.overcharge": "%1$s's heart could not keep up", "death.attack.flavorbuffs.overcharge.player": "%1$s's heart could not keep up while fighting %2$s"})
    json.dump(lang, open(lang_file, "w"), indent=1, ensure_ascii=False)
    picture("mob_effect/quick_hands", drawn(HANDS, {"0": "3a2413", "1": "b87a3a", "2": "e8b070", "3": "ffd9a4", "4": "ffffff", "5": "4a9ad8"}))
    picture("mob_effect/energy_crash", drawn("\n".join(r[:18] for r in CRASH.strip("\n").split("\n")), {"0": "1c1418", "1": "3a3038", "2": "8a8088", "3": "e03838", "4": "e03838"}))
    w = drawn(WASHED, {"0": "47020e", "1": "730a0a", "2": "a3241c", "3": "c8452e", "4": "e58a68", "5": "718aa4", "6": "a6bccb"}).crop((0, 0, 16, 16))
    picture("item/washed_redstone", w)
    saturation()
    save("assets/flavorbuffs/models/item/washed_redstone.json", {"parent": "minecraft:item/generated", "textures": {"layer0": "flavorbuffs:item/washed_redstone"}})
    save("data/flavorbuffs/damage_type/overcharge.json", {"message_id": "flavorbuffs.overcharge", "exhaustion": 0.1, "scaling": "never"})
    tag("minecraft/tags/damage_type/bypasses_armor", ["flavorbuffs:overcharge"]); tag("minecraft/tags/damage_type/no_knockback", ["flavorbuffs:overcharge"])
    # clean redstone: a fan with water, or a wet bamboo tray. By hand it also works in a water cauldron (Infusions.java).
    save("data/flavorbuffs/recipe/washing/fan.json", {"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "create"}], "type": "create:splashing", "ingredients": [{"item": "minecraft:redstone"}], "results": [{"id": "flavorbuffs:washed_redstone"}]})
    save("data/flavorbuffs/recipe/washing/tray.json", {"neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": "kaleidoscope_cookery"}], "type": "kaleidoscope_cookery:bamboo_tray", "subtype": "wetting", "duration": 900,
                                                        "ingredient": {"item": "minecraft:redstone"}, "result": {"id": "flavorbuffs:washed_redstone", "count": 1}})


if __name__ == "__main__": main()
