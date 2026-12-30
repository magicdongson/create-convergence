"""The additions of docs/progression-rework/BRIEF-2.md, set into the pages they belong to: Fight Club and the four moves, Throwback's caves,
gear and bosses, boss bags, Villages Unbound, Offgrid. No page of its own: each quest hangs on the work that leads to it.
Import after every other chapter. Numbers: additions/combat.md, tbclass.md, tbworld.md, loot.md."""
from quest_engine import *  # noqa
import quest_engine as E
T, FC, W = "throwback:", "fight_club:", "create_wt:"


def into(page, *quests):
    next(c for c in E.CH if c["key"] == page)["quests"].extend(quests)


into("skills",
    Q("fc.hold", "check", "Tap, Hold, Right-click", "A &etap&r of the attack key is a normal swing. &eHold&r it and some weapons do more: a spear charges, a knife leaps, a mace winds up. "
      "&eRight-click&r with any sword to block, with a longsword to spin.\n---\nA raised sword stops &640%&r of a blow from the front and nothing from behind. A shield still stops all of it. "
      "Aim at a block and holding the key mines, as always.", "k.intro", -2, 4.5, icon=FC + "iron_longsword", xp=20),
    Q("fc.spear", f"item:{FC}stone_spear", None, "Craft it by hand. Hold attack, wait until the arm is back and let go: the blow counts &6double&r. Right-click throws it.\n"
      f"@recipe:{FC}stone_spear", "fc.hold", -4, 4.5),
    Q("fc.longsword", f"item:{FC}iron_longsword", None, "Lay a cast sword head on a Depot. A &6Deployer&r adds a second one, a &6Mechanical Press&r joins them, a Deployer adds the handle. "
      "Hold right-click to spin and hit everybody around you.\n@card:convergence:sequenced_assembly/iron_longsword", ["fc.hold", "cw.weapons"], -4, 6),
    Q("cl.ways", "check", "Fighter, Ranger or Mage", "You never choose a class. &6What you wear and hold&r decides. Heavy armor makes blades hit harder, leather and brass help bows and guns, robes help magic. "
      "Every tooltip tells you which.\n---\nIt counts for all mods. &eRanged Damage&r works for bows, crossbows, tridents and guns. &dMagic Damage&r works for wands, Iron's Spells, Ars Nouveau and Thaumaturge. "
      "You can mix, and you can change your mind by changing your clothes.", "k.intro", 4, 3, icon="minecraft:armor_stand", xp=20),
    Q("cl.wand", f"item:{T}wooden_wand", None, "Three sticks, and you are a mage. It uses the same &9mana&r as every spell in the pack, so watch the bar.\n"
      f"@recipe:{T}wooden_wand", "cl.ways", 6, 3),
    Q("cl.sling", f"item:{T}wooden_slingshot", None, "Planks and string. It shoots rocks, and one cobblestone gives eight. A ranger's first weapon.\n"
      f"@recipe:{T}wooden_slingshot", "cl.ways", 6, 4.5),
    Q("cl.accessory", "adv:throwback:dress_to_impress", "One Good Accessory", "Boots that run, a glove that digs, a charm that heals: look for them in caves, wrecks and old temples. Wear one in the "
      "&6Accessories&r tab of your inventory.\n---\nYou have &eone&r slot. A second opens with &6world tier 2&r, a third with &6tier 4&r. Pick what fits the day.",
      ["cl.ways", "nx.curio"], 6, 6, icon=T + "frog_leg", xp=40),
)

into("castforge",
    Q("cw.arts", "check", "Four Right-clicks", "Each of the four has one move, on &eright-click&r with both feet on the ground.\n"
      "&6Glaive&r: a wide reap around you. &6Katana&r: a dash through a row of foes. &6Mace&r: cracks armor. &6Hammer&r: a slam that lifts and slows.\n---\n"
      "The glaive hits weakly at arm's length, so keep them away. After the katana's dash you take more damage for a moment. A mace that misses still has to wait. A hit on you breaks the hammer's slam.\n"
      "The wait is the same for all weapons of a kind, so a second glaive does not help.", "cw.weapons", 12, 4.5, icon=W + "iron_glaive", xp=40),
)

into("under",
    Q("tb.desert", "adv:throwback:walk_without_rhythm", "A Desert Without a Sky", "Far under dry land lies a cave of sand and orange stone. Mine its &6Fossil Blocks&r and the yellow &eThunderstone&r. Antlions hide in the sand.",
      "u.raw", -4, 0, size=1.25, icon=T + "fossil_block", xp=60),
    Q("tb.fossil", f"item:{T}fossil_bar", None, "Crush a Fossil Block, wash the finds with a fan, then press four clean ones in a Basin.\n@card:convergence:compacting/fossil_bar", "tb.desert", -6, 0, xp=60),
    Q("tb.fossilarmor", f"item:{T}fossil_armor_chestplate", "Bones to Wear", "Eight bars in the &6Mechanical Crafter&r. Armor for a ranger: bows and guns hit harder.", ["tb.fossil", "b.crafter"], -8, 0, opt=True, xp=80),
    Q("tb.glint", f"item:{T}glintblade", None, "Two Thunderstones on a stick, in the Mechanical Crafter. The ore gives more when you crush it.", "tb.desert", -6, 1.5, opt=True),
    Q("tb.ice", "adv:throwback:slide_right_in", "The Coldest Room", "An ice cave under cold land. Dress warmly first, your body feels it. The Frostbitten there drop &bFrigid Scraps&r, and the little cabins hold more.",
      "u.raw", -4, -2, size=1.25, icon=T + "ice_shard", xp=60),
    Q("tb.frigid", f"item:{T}frigid_armor_chestplate", "Frigid Armor", "Eight scraps in the Mechanical Crafter. An old piece in the Crushing Wheels gives about half back.", ["tb.ice", "b.crafter"], -6, -2, opt=True, xp=80),
    Q("tb.jungle", "adv:throwback:raiders_of_the_lost_cave", "Green Below", "A jungle with a stone sky. Its trees are real mahogany. Look for the shrine, and for a Giant Bat you can tame.",
      "u.raw", -4, 2, size=1.25, icon=T + "poison_ivy", xp=60),
    Q("tb.bat", "adv:throwback:wing_of_the_jungle", "Bat Rider", "Hold out a &eRabbit's Foot&r to a Giant Bat until it likes you.", "tb.jungle", -6, 3, opt=True, icon="minecraft:feather", xp=80),
    Q("tb.mass", f"item:{T}organic_mass", None, "Eight odd things and milk in a &6Mechanical Mixer&r. It holds the Tribal armor together, whose full set heals you slowly. Do not eat it.\n@card:convergence:mixing/organic_mass",
      "tb.jungle", -6, 4.5, opt=True),
)

into("lso",
    Q("tb.life", f"item:{T}life_crystal_item", None, "A red crystal that grows in caves, and it is &6rare&r. Use it and you have one more heart for good. It counts with the Heart Containers, and both together stop at &cten extra hearts&r.",
      "l.heart", 0, 0, xp=80),
)

into("spells",
    Q("tb.mana", f"item:{T}mana_crystal_item", None, "Lapis, amethyst and an &dArcane Ingot&r in the Mechanical Crafter. Use it for more &9mana&r, for good. All your spells and wands drink from it.\n"
      "@recipe:throwback:mana_crystal_item", ["s.book", "m.arcaneingot", "b.crafter"], 1, -4.5, xp=80),
)

into("spells",
    Q("tb.tidal", f"item:{T}tidal_tome", "A Book of the Sea", "A book, kelp and Water Charges in the &6Mechanical Crafter&r. Hold the use key and it throws a jet of water for &9mana&r. It pushes, puts out fires and never wears out.\n@recipe:throwback:tidal_tome",
      ["s.book", "b.crafter"], 3, -4.5, opt=True, xp=60),
    Q("tb.soul", f"item:{T}soul_tome", "A Book of Souls", "It lies in the chests of &cNether fortresses&r. It breathes soul fire on up to three enemies close to you, for &9mana&r.",
      "tb.tidal", 5, -4.5, opt=True, xp=60),
    Q("tb.translate", "check", "Lost in Translation", "The &dEnchanting Apparatus&r turns a tome into a scroll for Iron's Spells or a glyph for Ars Nouveau. The &dRunic Matrix&r turns it into a focus. The tome is used up. "
      "Look up what a tome can become with &7U&r over it.", ["tb.tidal", "ar.apparatus"], 5, -6, opt=True, icon=T + "soul_tome", xp=60),
)

into("brass",
    Q("tb.golem", f"kill:{T}redstone_golem", None, "It marches in the &cfifth wave of a raid&r, so not on easy. Beat a captain, drink his Ominous Bottle and walk into a village you can defend.\n---\n"
      "300 health. Stay beside it, not in front, and step back when it raises its arms. Everybody who hurts it gets a bag with &cRedstone Geodes&r.\n&cSave the villagers first:&r shut their doors.",
      "b.brass", 0, 3, size=1.25, opt=True, icon=T + "redstone_geode", xp=200),
    Q("tb.redarmor", f"item:{T}redstone_armor_chestplate", "Redstone Armor", "Eight geodes in the Mechanical Crafter. Armor for a mage. One geode on a stick makes the &cRedstone Coil&r, a wand of sparks.",
      ["tb.golem", "b.crafter"], 2, 3, opt=True, xp=80),
)

into("undead",
    Q("tb.lamp", f"item:{T}suspicious_looking_lamp", None, "Somebody left it in a woodland mansion, one chest in four. Using it on the ground calls the &bFrightener&r. &cNot in your base.", "z.intro", 6, -8, xp=60),
    Q("tb.fright", f"kill:{T}frightener", None, "450 health, and it &edashes&r at you several times in a row. Clear a wide flat place first and step aside, not back.\n---\n"
      "Its bag can hold &9Djinn's Belt&r, a second jump in the air, or the &9Eviscerator&r. It does not guard the Nether here: you can go there without it.", "tb.lamp", 8, -8, size=1.25, icon=T + "djinns_belt", xp=300),
)

into("nether",
    Q("tb.idol", f"item:{T}forbidden_idol", None, "Redstone Geodes, &cNether Rubies&r and a Totem of Undying in the Mechanical Crafter. Throw it into &6lava in the Nether&r and step back.\n@recipe:throwback:forbidden_idol",
      ["bn.ruby", "tb.golem", "b.crafter"], 4, -4.5, xp=80),
    Q("tb.worm", f"kill:{T}hellmuncher_head", None, "A worm as long as a train. It dives into the ground and comes out again, so &ekeep moving&r. 650 health. Bring fire resistance: there is lava about.\n---\n"
      "Its bag gives &cBlood of the Devourer&r, and perhaps the &6Monster Heart&r. Go before the End, not after: the blood makes gear for the Dragon.", "tb.idol", 6, -4.5, size=1.25, icon=T + "blood_of_the_devourer", xp=400),
    Q("tb.blood", f"item:{T}blood_gold_bar", None, "Four blood and four gold in a &6heated&r mixer give two bars. Tools, a spear, a wand, a repeater and three different helmets, one for each way to fight.\n"
      "@card:convergence:mixing/blood_gold_bar\n---\nOne bar and a Blank Rune also make a &4Blood Rune&r, without all the vials.", "tb.worm", 8, -4.5, size=1.25, sh="hexagon", xp=150),
    Q("tb.bloodarmor", f"item:{T}blood_gold_armor_chestplate", "Blood Gold Armor", "Eight bars in the Mechanical Crafter. Then pick the head: the &6mask&r for blades, the &6headgear&r for bows, the &6helmet&r for magic.",
      "tb.blood", 10, -4.5, opt=True, sh="gear", xp=150),
)

into("legends",
    Q("bb.bag", "item:bossbags:boss_bag", "Your Own Bag", "When a boss falls, &eeverybody who hurt it&r gets a bag of their own. Only you can pick yours up. Lava, fire and the void cannot take it. Use it in your hand to open it.\n---\n"
      "Were you dead, far away or offline? It comes to you later. &e/bossbags&r lists what you have not opened, &e/bossbags recall&r brings lost bags back.\nPets, spells and arrows count as your hits. Healing friends does not, so throw at least one stone.",
      "lm.intro", -2, -2, xp=60),
)

into("wilds",
    Q("vl.far", "check", "Villages Off the Map", "People live in odd places. A dark town stands on stilts in &bcold oceans&r. Grass roofs hide in the &2taiga&r and round huts in the &ajungle&r. There is one between giant &cmushrooms&r, "
      "and a walled castle in the &4Nether&r, where they will still trade with you.\n---\nThey are rare, and only in land nobody has seen yet. Your old villages stay as they are.", "w.start", 0, 0, icon="minecraft:bell", opt=True, xp=30),
)

into("home",
    Q("og.place", "check", "Off the Grid", "Blocks can share a space. Put two &edifferent slabs&r in one block, a &eglass pane&r into a slab or stairs, snow or a carpet over almost anything. "
      "Paintings and frames hang on every flat side. Just place it: there is no key to learn.\n---\nEach part breaks by itself and gives itself back.", "d.slabs", 0, 0, icon="minecraft:white_carpet", opt=True, xp=20),
)
