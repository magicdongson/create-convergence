"""World tiers: one quest for each tier the mod in ../worldtiers opens, with its deeds as links under it.
The advancements worldtiers:tier_1 to tier_6 and the deeds come from gen/modules/96b_world_tiers.py. Import after every other chapter:
the last loop adds a line to the quests of the deeds."""
from quest_engine import *  # noqa
import quest_engine as E

# name, icon, how to open it, what comes with it, its elites, the quests of its deeds; GEAR: what is worth wearing next (EQUIPMENT.md, section 7).
# The numbers are those of 96b_world_tiers.py: GATES, GUESTS, PATROLS and ELITES. elites() writes the lines with health and damage from that table.
TIERS = [
    ("The Dead Wake", "minecraft:rotten_flesh", "Beat &cThe Clogger&r or &cThe Dungeon&r. One of the two is enough.",
     "&eAt night and in caves:&r The Heavy, The Hunter, The Bomber, The Horrors, The Pregnant, The Bigger Suck, The Royal, The Immortal and Iron's Necromancers. The Bruin hunts with its wolves.\n"
     "&eIn lush caves:&r the Amethyst Crab.\n"
     "All of them need full darkness, so one torch is enough to keep a spot free. What changes for you: a walk at night is now a real fight. Sleep through it, or go out in iron with a shield.",
     [("slagback", "some Heavies, three in ten", "Hits from the front do little until it has poured its fire and its plates stand open. You can always hurt it from behind."),
      ("packleader", "some Bruins in forests and taigas, three in ten", "It carries a red banner and brings two wolves. Hit it while it blows its horn, or both wolves leap at you. When a wolf dies, it charges.")],
     "z.clogger z.dungeon"),
    ("Embers", "minecraft:blaze_powder", "Beat the &cPossessed Paladin&r or &cCumulonimbus&r, the golem of the mountain temples.",
     "&eIn Nether fortresses:&r Blazes also come in groups of three to five. More rods, and more fire.\n"
     "&eIn soul sand valleys, soul plains and bone reefs:&r skeletons in groups of four to six. Now and then an &cAncient Knight&r walks with them. This one drops no scrap: that lies in its citadel.\n"
     "---\n&6Crimson patrols&r\nFrom &eday 20&r on, cultists of Thaumaturge may come by day for one of the players in the Overworld. The game rolls for it about every ten minutes: &e5%&r at this tier, 10% at the next and 15% from tier 4 on. Before day 20 or below this tier they never come.\n"
     "Rangers come with a captain, who opens a portal that sends more of them. Hide from its view, or break the portal. Fight near a wall and have a way home.",
     [("hollow_marshal", "3 in 100 Wither Skeletons", "It carries a light blue banner and a shield, with three archers. Nothing hurts it while an archer stands within ten blocks, so kill them first."),
      ("cinder_herald", "3 in 100 Blazes, and rarely out in the open Nether", "A big Blaze in a ring of basalt rods. Arrows bounce off until a blow, a snowball or a water bottle breaks the ring for six seconds. When it drops on its mark and misses, it lies stunned.")],
     "lm.paladin lm.cloud"),
    ("The Watched Hour", "minecraft:ender_eye", "Beat the &cWithered Abomination&r in the Nether.",
     "&eAt night, under the open sky:&r a Cultist with two skeletons as guards. It is after players only and leaves your villagers alone.\n"
     "&eIn the Outer Lands:&r more Eldritch Guardians, one or two at a time.\n"
     "&eBy day:&r Crimson patrols come twice as often as before, with a chance of 10%.\nMagic hurts through plain armor. This is the time for a mage's robe, or for potions of healing.",
     [("hexbound_cantor", "3 in 100 Necromancers", "Three bones circle it and swallow your spells, but any weapon breaks them. It trades places with one of its two zombies: the one that glows."),
      ("unblinking_guardian", "3 in 100 Eldritch Guardians", "Its beam grows as long as it sees you: whoever stands still for five seconds takes 60. Step behind a wall. It also shoots through a rift behind your back.")],
     "lm.wither"),
    ("Thin Sky", "minecraft:chorus_fruit", "Beat the boss at the end of a maze in the &5Outer Lands&r, the &cWilden Chimera&r or the &cDead King&r. Any boss of a maze will do. If Giant Taintacles wait there, beat them all: only the last one counts.",
     "&eIn the End:&r Choruslings in groups of two or three.\n"
     "&eIn the Upfall:&r more Cragmaws, two or three together, and more Duskwings.\n"
     "&eBy day:&r Crimson patrols now come at their full 15%.\nMost of this happens high above the void. Carry something that catches a fall before you go there.",
     [("rift_stalker", "3 in 100 Choruslings", "It heals and jumps between two chorus flowers until you break both. Arrows and tridents do nothing to it."),
      ("gale_tyrant", "3 in 100 Duskwings, in the End and the Upfall", "It is huge. When its feathers rain in a ring, stay in the middle. If its wind drags you along, turn sharply.")],
     "th.hierophant ar.chimera boss.deadking"),
    ("The Gauntlet", "minecraft:iron_sword", "Beat &cThe Obliterator&r in the End or the &cFold Warden&r in the Upfall.",
     "Old soldiers leave their ruins, so the wild parts of the Overworld are no longer empty:\n"
     "&eIn snow at night:&r two or three Draugr.\n&eIn deserts at night:&r two to four Koboletons.\n&eIn deep oceans:&r Deeplings, though rarely.\n"
     "They drop what you otherwise fetch from their ruins. Before a long boat trip or a night in the snow, dress for a fight.",
     [("tide_reaver", "1 in 10 Deepling Brutes, or in place of a Deepling", "It wears a ring of coral and pulls swimmers in. A shield stops its harpoon. Out of the water it is slow and weak: it takes half again as much damage and deals half.")],
     "lm.obliterator uf.warden"),
    ("Convergence", "minecraft:nether_star", "Beat the &cNetherite Monstrosity&r, the last boss of the Gauntlet.",
     "No new enemies come with this tier. The world has shown you everything it has, and all that came before stays. What is left is the cake.", [], "boss.monstrous.kill"),
]
GEAR = [
    "bronze and constantan. Bronze likes water, constantan gains from heat.",
    "wolfram, steel and brass. Wolfram stands firm but runs slower, steel softens heavy hits, brass runs faster.",
    "electrum, a steam suit or netherite.",
    "thaumium and void metal, or a mage's robe for more mana and spell power.",
    "aeternium, which holds you above the void, or sky levitite, the best plain armor.",
    "the weapons and armor of the bosses. Every weapon has a power of its own.",
    "Convergence Armor. It is all of it at once.",
]
STEP = 4
# the whole ladder on one page: which boss, and in a few words where the world changes; the same order as TIERS
GLANCE = [
    ("The Clogger or The Dungeon", "nights and caves: the heavy undead"),
    ("the Possessed Paladin or Cumulonimbus", "the Nether: more soldiers. Crimson patrols by day from day 20"),
    ("the Withered Abomination", "Cultists at night, more Guardians in the Outer Lands"),
    ("a maze boss of the Outer Lands, the Wilden Chimera or the Dead King", "the End and the Upfall"),
    ("The Obliterator or the Fold Warden", "snow, deserts and deep oceans"),
    ("the Netherite Monstrosity", "nothing new: the last step"),
]


def glance():
    return ("&6All tiers on one page&r\n&e0 · Quiet Nights&r: how every world starts.\n"
            + "\n".join(f"&e{n} · {t[0]}&r: beat &c{boss}&r.\n&7Changes: {what}&r" for n, (t, (boss, what)) in enumerate(zip(TIERS, GLANCE), 1))
            + "\nA tier opens only after the one before it. The next quests tell about each tier in full.")


def _table():
    """ELITES of the generator's module: their health, damage and names."""
    import importlib.util, os
    spec = importlib.util.spec_from_file_location("world_tiers", os.path.join(os.path.dirname(os.path.abspath(__file__)), "gen", "modules", "96b_world_tiers.py"))
    m = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(m)
    return m.ELITES


ELITES = _table()
DROPS = {"slagback": "a Heavy Tooth Upgrade and Heavy Teeth", "packleader": "Bostrox Ingots and a Hunter's Eye Ball", "hollow_marshal": "two Black Steel Ingots",
         "cinder_herald": "two Cinder Essence", "hexbound_cantor": "a Blank Runestone and a scroll", "unblinking_guardian": "an Eldritch Eye",
         "rift_stalker": "Infected Chorus Fruit and two Enderitium Gems", "gale_tyrant": "four Duskwing Plumes", "tide_reaver": "two Lacrima"}


def elites(rows):
    return "".join(f"\n---\n&c{ELITES[k]['name']}&r: {who}\n&7{ELITES[k]['health']} health, hits for {ELITES[k]['hit']} before armor&r\n{how}\n&eDrops&r {DROPS[k]}, and often a loot bag."
                   if i == 0 else
                   f"\n@div\n&c{ELITES[k]['name']}&r: {who}\n&7{ELITES[k]['health']} health, hits for {ELITES[k]['hit']} before armor&r\n{how}\n&eDrops&r {DROPS[k]}, and often a loot bag."
                   for i, (k, who, how) in enumerate(rows))


qs = [Q("wt.intro", "check", "Quiet Nights", "Your world has a &etier&r, from 0 to 6. It starts at 0 and rises when somebody beats the right boss. It never rises because time passes, and it never falls.\n"
        "A new tier brings new enemies and new places for old ones. Those you know do not get tougher, and blocks, ores and weather stay as they are.\n"
        "---\n" + glance() + "\n"
        "---\n&cElites&r are rare enemies with a name, a sign you can see from afar and moves of their own. Every big move has a warning of a second or more. They drop parts you would otherwise get from bosses and ruins, but no quest asks you to beat one.\n"
        "---\nThe tier belongs to the world, so one victory counts for everybody in it, also when your golem or a summoned creature strikes last and you are within 64 blocks. Large letters and a line in the chat tell you when it rises. Beat a boss too early and the world remembers it until its turn comes. Bosses you beat before world tiers existed do not count.\n"
        "Most of the newcomers need full darkness: no block light at all. Light your home well and they stay outside. None of the big undead breaks a door here.\n"
        "Type &a/worldtiers&r in the chat to see your tier and the next boss.\n&6Good gear for now&r: " + GEAR[0],
        "w.start", 0, 0, size=1.5, sub="World tier 0", icon="minecraft:white_bed", xp=10)]
links = []
for n, (name, icon, deed, news, rare, keys) in enumerate(TIERS, 1):
    qs.append(Q(f"wt.{n}", f"adv:worldtiers:tier_{n}", name, f"{deed}\n---\n{news}\n&6Good gear from here on&r: {GEAR[n]}{elites(rare)}", f"wt.{n - 1}" if n > 1 else "wt.intro", n * STEP, 0,
                size=1.5, sh="gear", sub=f"World tier {n}", icon=icon, xp=30 * n))
    keys = keys.split()
    links += [(k, n * STEP + (i - (len(keys) - 1) / 2) * 1.25, 2.5, {"shape": "octagon", "size": 1.0}) for i, k in enumerate(keys)]
chapter("tiers", "&cThe World Is Changing", "minecraft:clock", "guide", "World tiers: which boss wakes what", qs, accent=(200, 90, 80), links=links)

every = {q["key"]: q for c in E.CH for q in c["quests"]}
for n, (name, icon, deed, news, rare, keys) in enumerate(TIERS, 1):
    wait = f", once your world has reached &e{TIERS[n - 2][0]}&r" if n > 1 else ""
    for k in keys.split():
        q, line = every[k], f"This victory opens world tier {n}, &e{name}&r{wait}."
        q["desc"] = q["desc"] + ["@div", line] if isinstance(q["desc"], list) else q["desc"] + "\n@div\n" + line
