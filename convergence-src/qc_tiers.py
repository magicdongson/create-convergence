"""World tiers: one quest for each tier the mod in ../worldtiers opens, with its deeds as links under it.
The advancements worldtiers:tier_1 to tier_6 and the deeds come from gen/modules/96b_world_tiers.py. Import after every other chapter:
the last loop adds a line to the quests of the deeds."""
from quest_engine import *  # noqa
import quest_engine as E

# name, icon, how to open it, what comes with it, the quests of its deeds; GEAR: what is worth wearing next (EQUIPMENT.md, section 7)
TIERS = [
    ("The Dead Wake", "minecraft:rotten_flesh", "Beat &cThe Clogger&r or &cThe Dungeon&r. One of the two is enough.",
     "The Heavy, The Hunter, The Bomber and The Horrors now walk the night. So do Necromancers, and The Bruin with its wolves.\nSome Heavies are a &cSlagback&r: hits from the front do little until it has poured its fire and its plates stand open. You can always hurt it from behind.\n"
     "In forests and taigas, the &cPackleader&r carries a red banner on its back. Hit it while it blows its horn, or both wolves leap at you.", "z.clogger z.dungeon"),
    ("Embers", "minecraft:blaze_powder", "Beat the &cPossessed Paladin&r or &cCumulonimbus&r, the golem of the mountain temples.",
     "The Nether fills up. Blazes come in bigger groups in fortresses, and skeletons in soul sand valleys. Now and then an Ancient Knight walks with them.\nIn a fortress, look out for the &cHollow Marshal&r: a Wither Skeleton with a light blue banner and three archers.\n"
     "From day 20 on, a &cCrimson patrol&r may come for you by day. Its captain opens a portal that sends more of them: hide from its view, or break it. Each of the next two tiers brings more patrols.\n"
     "The &cCinder Herald&r is a big Blaze inside a ring of basalt rods. Arrows bounce off until a blow or a snowball breaks the ring.", "lm.paladin lm.cloud"),
    ("The Watched Hour", "minecraft:ender_eye", "Beat the &cWithered Abomination&r in the Nether.",
     "At night you may meet a Cultist with two skeletons as guards. In the Outer Lands more Eldritch Guardians wait.\n"
     "The &cHexbound Cantor&r is a Necromancer with three bones around it. They swallow your spells, but any weapon breaks them.\n"
     "In the maze, the &cUnblinking Guardian&r has three eyes floating over it. Its beam grows as long as it sees you, so step behind a wall.", "lm.wither"),
    ("Thin Sky", "minecraft:chorus_fruit", "Beat the boss at the end of a maze in the &5Outer Lands&r, the &cWilden Chimera&r or the &cDead King&r. Any boss of a maze will do. If Giant Taintacles wait there, beat them all: only the last one counts.",
     "Choruslings come in groups in the End. In the Upfall you meet more Cragmaws and Duskwings.\n"
     "The &cRift Stalker&r of the End heals until you break its two chorus flowers. Arrows and tridents do nothing to it.\n"
     "The &cGale Tyrant&r is a huge Duskwing of the End and the Upfall. When its feathers rain in a ring, stay in the middle.", "th.hierophant ar.chimera boss.deadking"),
    ("The Gauntlet", "minecraft:iron_sword", "Beat &cThe Obliterator&r in the End or the &cFold Warden&r in the Upfall.",
     "Old soldiers leave their ruins: Draugr in snow, Koboletons in deserts, Deeplings in deep oceans.\n"
     "The &cTide Reaver&r of the deep ocean wears a ring of coral and pulls swimmers in. Out of the water it is slow and weak.", "lm.obliterator uf.warden"),
    ("Convergence", "minecraft:nether_star", "Beat the &cNetherite Monstrosity&r, the last boss of the Gauntlet.",
     "No new enemies come with this tier. The world has shown you everything it has.", "boss.monstrous.kill"),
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
qs = [Q("wt.intro", "check", "Quiet Nights", "Your world has a &etier&r, from 0 to 6. It starts at 0 and rises when somebody beats the right boss. It never rises because time passes, and it never falls.\n"
        "A new tier brings new enemies. The old ones do not get tougher. Some newcomers are &celites&r: rare, with a name and moves of their own. No quest asks you to beat one.\n"
        "---\nThe tier belongs to the world, so one victory counts for everybody in it. Beat a boss too early and the world remembers it until its turn comes. Bosses you beat before world tiers existed do not count.\n"
        "Most of the newcomers need full darkness. Light your home well and they stay outside.\n"
        "Type &a/worldtiers&r in the chat to see your tier and the next boss.\n&6Good gear for now&r: " + GEAR[0],
        "w.start", 0, 0, size=1.5, sub="World tier 0", icon="minecraft:white_bed", xp=10)]
links = []
for n, (name, icon, deed, news, keys) in enumerate(TIERS, 1):
    qs.append(Q(f"wt.{n}", f"adv:worldtiers:tier_{n}", name, f"{deed}\n---\n{news}\n&6Good gear from here on&r: {GEAR[n]}", f"wt.{n - 1}" if n > 1 else "wt.intro", n * STEP, 0,
                size=1.5, sh="gear", sub=f"World tier {n}", icon=icon, xp=30 * n))
    keys = keys.split()
    links += [(k, n * STEP + (i - (len(keys) - 1) / 2) * 1.25, 2.5, {"shape": "octagon", "size": 1.0}) for i, k in enumerate(keys)]
chapter("tiers", "&cThe World Is Changing", "minecraft:clock", "guide", "World tiers: which boss wakes what", qs, accent=(200, 90, 80), links=links)

every = {q["key"]: q for c in E.CH for q in c["quests"]}
for n, (name, icon, deed, news, keys) in enumerate(TIERS, 1):
    wait = f", once your world has reached &e{TIERS[n - 2][0]}&r" if n > 1 else ""
    for k in keys.split():
        q, line = every[k], f"This victory opens world tier {n}, &e{name}&r{wait}."
        q["desc"] = q["desc"] + ["@div", line] if isinstance(q["desc"], list) else q["desc"] + "\n@div\n" + line
