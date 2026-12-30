"""The Mod Map: every content mod's progression as one row of live quests, and which mods it shares recipes with.
Recipe counts come from mod_links.json (tools/quest_flow.py), so they match the pack and need no upkeep by hand."""
import json, math, os
from quest_engine import *  # noqa
import quest_engine as E

TECH, MAGIC, WILD, FOOD, HOME = (214, 160, 70), (170, 110, 220), (110, 190, 100), (225, 130, 80), (120, 170, 215)
# key: name, icon, colour, mod ids, stages (quest keys), what it is for in this pack
MODS = {
    "create": ("Create", "create:cogwheel", TECH, ["create"], ["a.alloy", "a.press", "b.brass", "b.precision", "b.crafter", "c.cake"],
               "The spine of the pack. Every other mod's machines, gear or materials pass through it, and it ends in the Creative Blaze Cake."),
    "electric": ("Crafts & Additions", "createaddition:electric_motor", TECH, ["createaddition"], ["e.rolling", "e.cap", "e.alt", "e.motor", "e.tesla"],
                 "The power plant. Its alternators run Immersive Engineering, and the Mechanical Eye needs its parts."),
    "immersive": ("Immersive Eng.", "immersiveengineering:hammer", TECH, ["immersiveengineering"], ["ie.hammer", "ie.coke", "ie.steel", "ie.crusher", "ie.arc", "ie.excavator"],
                  "Heavy industry. Create moves its goods and makes its power, and its steel goes back into engines, guns and armor."),
    "pixel": ("Protection Pixel", "protection_pixel:powerengine", TECH, ["protection_pixel"], ["pp.reactor", "pp.lining", "pp.helm", "pp.alloy", "pp.tosaki"],
              "Steam armor. Precision parts from Create over linings of steel."),
    "guns": ("Gunsmithing", "cgs:gatling", TECH, ["cgs"], ["cg.flint", "cg.round", "cg.revolver", "cg.gatling", "cg.launcher"],
             "Create: Gunsmithing. Steam-age guns that fire Iron's Artifice bullets and are built from Immersive Engineering steel."),
    "subterrous": ("Subterrous", "subterrous:raw_wolfram", TECH, ["subterrous"], ["u.raw", "a.wolfram", "e.rod", "u.tools"],
                   "Wolfram from deep underground. Precision Mechanisms, alternators and fossil armor all need it."),
    "sky": ("Aeronautics", "aeronautics:propeller_bearing", TECH, ["aeronautics", "simulated", "offroad"], ["k.assembler", "k.gyro", "k.bearing", "k.levitite", "k.envelope", "k.cannon"],
            "Airships and vehicles. Gyroscopes take mithril and Arcane Essence, Levitite takes amber, and Levitite makes the Void Eye."),
    "weather": ("Weather & Seasons", "aeronauticswinds:cotton_sail", TECH, ["aeronauticswinds", "sereneseasons"], ["w.seasons", "v.sail", "v.anem", "v.green", "v.anchor"],
                "Create: Atmospherics and Serene Seasons. Weather moves ships, and seasons change crops and body temperature."),
    "addons": ("Create Add-ons", "create_connected:brass_gearbox", TECH, ["create_connected", "create_dragons_plus", "trading_floor"], ["v.hatch", "v.freeze", "v.ending", "v.clutch", "v.gearbox"],
               "Create: Connected and Create: Dragons Plus. More parts, plus Bulk Freezing and Bulk Ending with fans."),
    "xp": ("Enchantment Ind.", "create_enchantment_industry:experience_cake", TECH, ["create_enchantment_industry"], ["ei.grind", "ei.xp", "ei.template", "ei.enchanter", "ei.forger", "ei.cake"],
           "Create: Enchantment Industry. Liquid experience and Blazes that enchant; its forger and printer are built on Iron's tables."),
    "storage": ("Brass Terminal", "brassterminal:storage_terminal", TECH, ["brassterminal"], ["b.vault", "t.link", "t.terminal", "t.crafting"],
                "One screen for every vault and chest. Built from brass sheets and Precision Mechanisms."),
    "irons": ("Iron's Spells", "irons_spellbooks:iron_spell_book", MAGIC, ["irons_spellbooks", "aces_spell_utils"], ["m.essence", "m.book", "m.mithril", "m.orb", "s.orbs", "boss.deadking"],
              "The main magic mod. Its runes, essence and mithril feed Create machines and boss eyes, and boss trophies make its school orbs."),
    "wizardry": ("Create: Wizardry", "create_wizardry:blaze_caster", MAGIC, ["create_wizardry"], ["wz.casing", "wz.pipe", "wz.mithril", "wz.sheet", "wz.caster"],
                 "Mana as a fluid, and machines that cast spells. Its mithril nuggets go into the Enchanting Apparatus."),
    "artifice": ("Iron's Artifice", "irons_artifice:flintlock", MAGIC, ["irons_artifice"], ["ia.powder", "ia.parts", "ia.flint", "ia.mech", "ia.rifle"],
                 "Guns that work with magic. Powder is mixed and parts are pressed in Create."),
    "ars": ("Ars Nouveau", "ars_nouveau:source_gem", MAGIC, ["ars_nouveau", "ars_creo", "ars_n_spells"], ["ar.gem", "ar.book", "ar.imbue", "ar.apparatus", "ar.archmage", "ar.press"],
            "Build your own spells. Its tables need brass and Precision Mechanisms; Ars 'n Spells joins it to Iron's Spells."),
    "arsfood": ("Ars Flavors & Delight", "arsdelight:wilden_meat", MAGIC, ["arsdelight"], ["ek.bark", "ek.jam", "ek.wilden", "ek.stew", "ek.chimera", "ek.honey"],
                "Ars Nouveau's pods, bark and beasts, cooked in Farmer's Delight pots. Meals that boost mana and spells."),
    "spellfood": ("Farmer's Spell", "farmers_spell:alchemist_pot", MAGIC, ["farmers_spell"], ["ek.pot", "ek.season", "ek.cheese", "ek.mithril", "ek.mknife", "ek.orb"],
                  "Iron's Spells in the kitchen: an arcane pot, helpful Foodgeists, mithril knives and a school of Gluttony."),
    "occult": ("Occultism", "occultism:dictionary_of_spirits", MAGIC, ["occultism"], ["oc.dream", "oc.chalk", "oc.foliot", "oc.iesnium", "oc.storage", "oc.marid"],
               "Spirits that work for you. Their storage takes Brass Terminal links, and a fan with soul fire makes their stone."),
    "thaum": ("Thaumaturge", "thaumaturge:thaumonomicon", MAGIC, ["thaumaturge"], ["th.book", "th.table", "th.crucible", "th.thaumium", "th.matrix", "th.golem"],
              "Research and aspects. Its ores crush in Create, and its crucible turns one mod's magic into another's."),
    "thaumcreate": ("Create: Thaumaturgy", "create_thaumaturgy:arcane_assembler", MAGIC, ["create_thaumaturgy"], ["tc.plating", "tc.casing", "tc.assembler", "tc.engine", "tc.crusher"],
                    "Machines that run on Thaumaturge metal and Create rotation."),
    "cataclysm": ("Cataclysm", "cataclysm:void_eye", WILD, ["cataclysm"], ["boss.desert.kill", "boss.mech.kill", "boss.flame.kill", "boss.void.kill", "x.ignitium", "x.helm"],
                  "Eight bosses. Each eye is built from other mods' parts, and each trophy goes on to orbs, gear and the final cake."),
    "fossils": ("Archie's Fossils", "ec_ad:amber", WILD, ["ec_ad"], ["f.amber", "f.claw", "f.wolfarmor", "f.armor", "f.lushmace"],
                "Dinosaurs, their fossils and their armor. Fossils go into boss eyes, and the armor builds on wolfram."),
    "undead": ("Undead Revamped", "undead_revamp2:rawbostrox", WILD, ["undead_revamp2"], ["z.intro", "z.tooth", "z.ore", "z.ingot", "z.set", "z.prim"],
               "Harder nights and the Bostrox metal. Monster parts wash and crush into useful materials."),
    "nether": ("BetterNether", "betternether:nether_ruby", WILD, ["betternether", "fcbn"], ["bn.cinc", "bn.ingot", "bn.ruby", "bn.rubyarmor", "bn.template", "bn.flame"],
               "New Nether biomes, metal and gems. Its rubies go into the Flame Eye, and its ores crush in Create."),
    "farend": ("BetterEnd", "betterend:aeternium_ingot", WILD, ["betterend", "fcbe"], ["be.raw", "be.term", "be.aet", "be.aarmor", "be.cryst", "be.eternal"],
               "New End islands and three metals. Create mixes the alloys, Terminite leads to Aeternium, and Aeternium makes the Creative Crate."),
    "upfall": ("The Upfall", "upfall:skyward_key", WILD, ["upfall"], ["uf.key", "uf.enter", "uf.nimb", "uf.lev", "uf.larmor", "uf.warden"],
               "A dimension above the clouds. Levitite and Aeternium open the way, and Create crushes and mixes its two metals."),
    "beasts": ("Wan's Ancient Beasts", "wan_ancient_beasts:eater_tooth", WILD, ["wan_ancient_beasts"], ["wb.intro", "wb.club", "f.shield", "f.glider", "wb.walker", "wb.soarer"],
               "Beasts you hatch from eggs in old ruins, to ride or to fear. Their teeth and spikes crush in Create."),
    "lso": ("Survival Overhaul", "legendarysurvivaloverhaul:canteen", WILD, ["legendarysurvivaloverhaul"], ["l.canteen", "l.purified", "l.thermo", "l.coat", "l.heart"],
            "Thirst and temperature. Create purifies water and mixes juice, and cold string comes from Bulk Freezing."),
    "animals": ("Naturalist", "naturalist:antler", WILD, ["naturalist"], ["an.intro", "an.net", "an.antler", "an.venison", "an.fur", "an.gland"],
                "47 animals. Their meat goes in any pot, fur makes snow gear, and Create washes hides and grinds antlers."),
    "wilds": ("Nature's Spirit", "natures_spirit:coconut", WILD, ["natures_spirit"], ["n.intro", "n.coconut", "n.cattail", "n.chert", "n.lantern"],
              "New biomes and woods. Ores found in chert crush in Create like any other."),
    "horses": ("Icy's Better Horses", "icys-better-horses:upgraded_saddle", WILD, ["icys-better-horses"], ["n.horse", "n.hearth", "n.cart"],
               "Breeds, saddles and carts: early transport before you can fly. Cart wheels turn on a Create shaft."),
    "packs": ("Backpacked", "backpacked:backpack", HOME, ["backpacked"], ["p.pack", "p.shelf", "p.dock", "p.token", "p.skins"],
              "Bags with looks to unlock. The bag needs pressed iron sheets, and slot tokens turn up in dungeon chests."),
    "kitchen": ("One kitchen", "kaleidoscope_cookery:stockpot", FOOD, ["farmersdelight", "mynethersdelight", "ends_delight", "oceansdelight", "lendersdelight"],
                ["x.knife", "x.stove", "x.pot", "x.ocean", "x.nether", "x.lender"],
                "Kaleidoscope's stations cook every Delight dish, from the first stove to meals made of boss meat. Kaleidoscope Contraption puts the kitchen on a train."),
    "farming": ("Slice & Dice, Farming", "sliceanddice:slicer", FOOD, ["sliceanddice", "create_integrated_farming"], ["x.slicer", "x.sprinkler", "x.roost", "x.net"],
                "Automatic slicing, watering, egg roosts and fishing nets, all driven by Create."),
    "castforge": ("Cast and Forge", "create_wt:iron_pickaxe_head", TECH, ["create_wt", "advancednetherite", "cataclysm_weaponery"], ["cw.handle", "cw.molten", "cw.head", "an.iron", "an.armor"],
                  "Create Weaponry casts metal tools in Create Spouts. Advanced Netherite adds four tiers above netherite, and Cataclysm Weaponery makes Ignitium tools."),
    "metals": ("Lead and Silver", "oreganized:silver_mirror", WILD, ["oreganized", "alloyed"], ["og.intro", "og.bolt", "og.mirror", "og.gargoyle", "og.electrum", "al.forge"],
               "Oreganized lead, silver and electrum gear, and Alloyed's bronze and steel from the Alloy Forge."),
    "legends": ("Legendary Monsters", "legendary_monsters:eye_of_moss", WILD, ["legendary_monsters"], ["lm.eyes", "lm.frost", "lm.paladin", "lm.skeleto", "lm.chorusent", "lm.obliterator"],
                "Bosses in lairs across all three worlds. Each drops the material for its own weapon or armor."),
    "kaleido": ("Kaleidoscope Kitchen", "kaleidoscope_cookery:pot", FOOD, ["kaleidoscope_cookery", "kaleidoscope_nether", "kaleidoscope_chinesefood"], ["kc.stove", "kc.wok", "kc.stockpot", "kc.teapot", "kn.intro", "kf.intro"],
                "The pack's one kitchen: a hands-on wok, stockpot, steamer and teapot, with Nether and Chinese dishes."),
    "brew": ("Orchard & Infusions", "wildorchard:coffee", FOOD, ["wildorchard", "flavorbuffs"], ["cb.intro", "cb.coffee", "cb.caffeinated", "cb.washed", "cb.over", "cb.price"],
             "Wild fruit, coffee and infused food. Redstone washed by a Create fan, Source Gems and ghast tears all go into lunch."),
    "throwback": ("Throwback", "throwback:redstone_geode", WILD, ["throwback", "throwbackfit"], ["tb.desert", "tb.fossil", "tb.golem", "tb.idol", "tb.worm", "tb.blood"],
                  "Three caves, three bosses and gear for fighters, rangers and mages. Create washes, presses and mixes its finds, and its wands share the mana of all spells."),
    "fightclub": ("Fight Club", "fight_club:iron_longsword", TECH, ["fight_club"], ["fc.hold", "fc.spear", "cw.weapons", "fc.longsword", "cw.arts"],
                  "Charges, leaps, spins and blocks. Its longswords and spears are built from cast sword heads by Deployer and Press."),
    "framed": ("FramedBlocks", "framedblocks:framing_saw", HOME, ["framedblocks"], ["d.cube", "d.saw", "d.power", "d.paste"],
               "Blocks in any shape that copy any texture. Use them to dress up machines."),
}
QKEYS = {q["key"]: q for c in E.CH for q in c["quests"]}
if MODS["beasts"][4] is None:  # these quests sit in the fossil and boss chapters
    found = [q["key"] for q in QKEYS.values() if "wan_ancient_beasts:" in q["task"]]
    MODS["beasts"] = MODS["beasts"][:4] + (found[:6],) + MODS["beasts"][5:]
OWNER = {m: k for k, v in MODS.items() for m in v[3]}
SHARED = {k: {} for k in MODS}  # mod -> other mod -> [recipes, example result ids]
for pair, (n, ex) in json.load(open(os.path.join(E.HERE, "mod_links.json"), encoding="utf-8")).items():
    a, b = (OWNER.get(m) for m in pair.split())
    if a and b and a != b:
        for x, y in ((a, b), (b, a)):
            cur = SHARED[x].setdefault(y, [0, []])
            cur[0] += n
            cur[1] += [e for e in ex if e not in cur[1]]

U = 48  # pixels per quest-grid unit
PITCH, STEP, X0, XL, WIDTH, CHIPS = 2.25, 1.8, 7.4, 17.9, 26.4, 8


def row_art(key):
    name, _, col, _, stages, _ = MODS[key]
    im = art.panel(int(WIDTH * U), 2 * U, col)
    assert art.text_w(name, 2) < (X0 - 0.6) * U - 92, f"{name} is too long for its row"
    art.text(im, 92, 26, name, art.BRASS_L, 2)
    n = len(SHARED[key])
    note = "stands on its own" if not n else f"shares recipes with {n} mod" + "s" * (n > 1) + (f" (top {CHIPS} shown)" if n > CHIPS else "")
    art.text(im, 92, 54, note, art.CREAM, 1)
    for i in range(len(stages) - 1):
        art.arrow(im, int((X0 + i * STEP + 0.6) * U), U, col, w=int((STEP - 1.15) * U))
    d = art.ImageDraw.Draw(im)
    d.line((int((XL - 0.65) * U), 12, int((XL - 0.65) * U), 2 * U - 13), fill=col + (255,))
    for i, (o, (n, _)) in enumerate(sorted(SHARED[key].items(), key=lambda t: -t[1][0])[:CHIPS]):
        x = int(XL * U) + i * U
        art.slot(im, x, 22, MODS[o][1], 1, 40)
        art.text_c(im, x + 20, 68, str(n), art.CREAM, 1)
    return art._save(im, "web_" + key)[0]


def wheel():
    """All mods in a ring; a thicker line means more shared recipes."""
    S = 1360
    im = art.panel(S, S, art.BRASS)
    keys, c, r = list(MODS), S // 2, 545
    at = {k: (c + r * math.sin(2 * math.pi * i / len(keys)), c - r * math.cos(2 * math.pi * i / len(keys))) for i, k in enumerate(keys)}
    lines = sorted({(n[0], *sorted((a, b))) for a in keys for b, n in SHARED[a].items()})
    for n, a, b in lines:
        layer = art.Image.new("RGBA", im.size, (0, 0, 0, 0))
        p = [at[a], at[b]]
        pts = [tuple((1 - t) ** 2 * p[0][j] + 2 * t * (1 - t) * (c + (p[0][j] + p[1][j] - 2 * c) * 0.18) + t * t * p[1][j] for j in (0, 1)) for t in [i / 24 for i in range(25)]]
        col = MODS[a if a != "create" else b][2]
        art.ImageDraw.Draw(layer).line(pts, fill=col + (min(230, 110 + 12 * int(n ** 0.5)),), width=max(2, min(12, round(1.6 * math.log2(n + 1)))), joint="curve")
        im.alpha_composite(layer)
    for k, (x, y) in at.items():
        art.ImageDraw.Draw(im).ellipse((x - 33, y - 33, x + 33, y + 33), fill=(24, 20, 16, 255), outline=MODS[k][2] + (255,), width=3)
        art.put(im, MODS[k][1], x - 24, y - 24, 48)
        words = art.wrap(MODS[k][0], 14)
        up = y < c - 400
        for i, w in enumerate(words):
            tx = min(max(x, 12 + art.text_w(w) / 2), S - 12 - art.text_w(w) / 2)
            art.text_c(im, int(tx), int(y - 38 - 11 * (len(words) - i) if up else y + 40 + 11 * i), w, art.CREAM, 1)
    art.text(im, 24, S - 34, "Thicker line = more shared recipes", art.BRASS_L, 1)
    return art._save(im, "web_wheel")[0]


def about(key):
    name, _, _, _, stages, text = MODS[key]
    out = [text, "", "&6Progression&r: " + " > ".join(QKEYS[s]["title"] or nice(QKEYS[s]["task"].split(":", 1)[1].split("*")[0].split("+")[0]) for s in stages)]
    if not SHARED[key]:
        out += ["", "It shares no recipes with other mods."]
    else:
        out += ["---", "&6Shares recipes with&r"]
        for o, (n, ex) in sorted(SHARED[key].items(), key=lambda t: -t[1][0]):
            out.append(f"&e{MODS[o][0]}&r: {n}" + (f", such as {nice(ex[0])}" if ex else ""))
    return out


_q, _l, _im = [], [], []
for i, k in enumerate(MODS):
    y = i * PITCH
    _q.append(Q("web." + k, "check", MODS[k][0], about(k), (), 0.95, y, sh="gear", size=1.25, xp=0, icon=MODS[k][1], opt=True))
    _l += [(s, X0 + j * STEP, y) for j, s in enumerate(MODS[k][4])]
    _im.append((row_art(k), 0, y - 1, WIDTH))
_y = len(MODS) * PITCH
_q.append(Q("web.quiet", "check", "Mods without a tech tree", [
    "These change the world or the interface, so they have nothing to progress through or craft with.", "",
    "&6World&r: Tectonic, Terrain Slabs, Offgrid, Villages Unbound, YUNG's structures, Streams Reflowing, Traveler's Titles, TreeChop",
    "&6Combat and levels&r: Tyz's Skills, Combat Roll, Block XP, World Tiers (see The World Is Changing), Boss Bags",
    "&6Handy&r: EMI, Jade, Mouse Tweaks, Klee Slabs, Sorted, Better Days, Advanced Loot Info, Cosmetic Armor (see Gear Extras)",
    "&6Looks&r: Iris, Subtle Effects, Rustling Leaves, Item Physic, Diorama"],
    (), 0.95, _y, sh="gear", size=1.25, xp=0, icon="minecraft:map", opt=True))
_im.append((wheel(), WIDTH + 1.5, -1, 27))
chapter("web", "&bMod Map", "create:display_link", "guide", "Every mod's path, and how they link", _q,
        accent=(120, 200, 220), icons=["create:precision_mechanism", "irons_spellbooks:blank_rune"], extra_images=_im, links=_l)
