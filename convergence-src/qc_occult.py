"""Quest chapter for Occultism: spirits as workers, and where they meet Create, Immersive Engineering and Iron's Spells."""
from quest_engine import *  # noqa
O = "occultism:"
VIO = (140, 90, 200)
BOOK = "The &5Dictionary of Spirits&r shows the pentacle."

art.strip("st_occult", "The four ranks of spirit", [(O + "book_of_binding_foliot", "Foliot"), (O + "book_of_binding_djinni", "Djinni"),
    (O + "book_of_binding_afrit", "Afrit"), (O + "book_of_binding_marid", "Marid")], VIO)
art.strip("st_ritual", "Every ritual", [(O + "chalk_white", "Draw the pentacle"), (O + "golden_sacrificial_bowl", "Golden bowl"),
    (O + "sacrificial_bowl", "Items in bowls nearby"), (O + "book_of_binding_bound_foliot", "Use the bound book")], VIO)
art.strip("st_spiritstore", "Spirit storage", [("brassterminal:storage_link", "Storage Links"), (O + "storage_controller_base", "Base"),
    (O + "storage_controller", "Actuator")], VIO)

art.card_recipe("convergence:imbuement/spirit_attuned_gem", name="cd_attuned", title="Spirit Attuned Gem")

chapter("occult", "&5Occultism", O + "dictionary_of_spirits", "magic", "Chalk circles and the spirits that work for you", [
    Q("oc.intro", f"item:{O}dictionary_of_spirits", None, "Break grass until it drops &5Demon's Dream Seeds&r, then craft one with a book. Every ritual and every chalk circle is in here, so keep it close.\n"
      "@recipe:occultism:dictionary_of_spirits\n@img:st_occult", "w.start", 0, 0, size=1.5, sh="gear", sub="Start here", xp=30),
    Q("oc.dream", f"item:{O}datura", None, "Plant the seeds and eat the fruit. With some luck it opens your &5Third Eye&r: you see things from the Otherworld, and can harvest its stone and trees. It can also make you unwell.",
      "oc.intro", 2, 0, sub="See what is hidden"),
    Q("oc.fire", f"item:{O}otherstone", "Spiritfire", "Drop a Demon's Dream Fruit on the ground and light it with Flint and Steel. &5Spiritfire&r does not hurt you, and it changes what you throw in. Andesite becomes &bOtherstone&r.\n"
      "For large amounts, blow a Create fan through soul fire onto polished andesite.\n@card:convergence:haunting/otherstone", "oc.dream", 4, 0, size=1.25, sh="hexagon", icon=O + "spirit_fire", xp=40),
    Q("oc.wood", f"item:{O}otherworld_ashes", None, "Throw an oak sapling into Spiritfire and plant what comes out. The tree looks like an oak, so eat Demon's Dream before you cut it. Burn the &5Otherworld Logs&r in Spiritfire for ashes.",
      "oc.fire", 6, -2),
    Q("oc.chalk", f"item:{O}chalk_white", None, "Smelt Otherstone into &bBurnt Otherstone&r and fill two columns of the crafting grid: three Burnt Otherstone and three ashes. The chalk comes out impure: Spiritfire cleans it. Only the colour of a mark matters, not its shape.", "oc.wood", 8, -2),
    Q("oc.bowl", f"item:{O}golden_sacrificial_bowl+item:{O}sacrificial_bowl*4", "Bowls and Candles", "One golden bowl goes in the middle of the circle. Put at least four plain ones within 8 blocks of it to hold the ingredients.\n"
      "Most circles also want candles. Normal ones work. Large ones need &eTallow&r: kill cows, pigs or sheep with a &6Butcher Knife&r.\n@recipe:occultism:golden_sacrificial_bowl", "oc.fire", 6, 2),
    Q("oc.foliot", f"item:{O}book_of_binding_bound_foliot", "Bind a Foliot", "Throw a feather, a black dye and a book into Spiritfire. Craft the results with blue dye, then craft that book with your Dictionary to write a name in it. The Dictionary is not used up.\n"
      "@card:occultism:crafting/book_of_binding_foliot", "oc.fire", 6, 0, sub="The weakest spirits"),
    Q("oc.crusher", "adv:occultism:occultism/summon_foliot_crusher", "Your First Spirit", "Draw &5Aviar's Circle&r with white chalk and four candles. Put an ingot each of iron, gold, copper and &7silver&r in the bowls, then use the bound book on the golden bowl.\n"
      "@img:st_ritual\nA &bFoliot Crusher&r appears. Drop ore beside it and it doubles. Raw metal does not gain, so bring ore blocks. The Djinni, Afrit and Marid crushers give more.",
      ["oc.chalk", "oc.bowl", "oc.foliot", "ie.ores"], 10, 0, size=1.5, sh="gear", icon="immersiveengineering:dust_iron", sub="The first ritual", xp=100),
    Q("oc.lumber", f"item:{O}book_of_calling_foliot_lumberjack", "Foliot Lumberjack", "Cuts the trees in its area, replants them and fills a chest. The ritual takes an axe, three kinds of sapling and a &5Stable Otherworld Sapling&r, which another Foliot trades for the natural kind.\n"
      "Its Book of Calling sets the work area and the chest.", "oc.crusher", 10, -2, opt=True),
    Q("oc.colour", f"item:{O}chalk_gold+item:{O}chalk_purple", "Yellow and Purple", "&eYellow&r chalk is for spirits in living bodies: glowstone and gold dust. Summon a &5Possessed Endermite&r with it, by throwing an egg when the ritual asks, and it drops ender pearls.\n"
      "&5Purple&r chalk is for spirits in items: ender dust and obsidian dust. Your crusher makes both, and a pearl gives the ender dust.\n@card:occultism:crafting/chalk_purple_impure", "oc.crusher", 12, 0, size=1.25, sh="hexagon", xp=80),
    Q("oc.gem", f"item:{O}spirit_attuned_gem", None, "Throw a diamond into Spiritfire. An Ars Nouveau &dImbuement Chamber&r does it too.\n@img:cd_attuned", "oc.fire", 4, 4, xp=50),
    Q("oc.rod", f"item:{O}divination_rod", None, "Finds Otherworld blocks. Sneak and use it on a normal block, then hold it to search:\nAndesite finds Otherstone. Oak wood or leaves find an underground &5Otherworld Grove&r. Netherrack finds &dIesnium&r.\n"
      "Craft it from an attuned gem, two glass and two gold ingots.", "oc.gem", 4, 6),
    Q("oc.goggles", f"item:{O}otherworld_goggles", None, "The Third Eye for as long as you wear them, and no more bad fruit. The lenses need a Foliot infusion with two silver and a gold ingot. " + BOOK + "\n"
      "They only let you see. To harvest, you still need the right tool.\n@recipe:occultism:otherworld_goggles", ["oc.gem", "oc.colour"], 12, 4, size=1.25, sh="hexagon", xp=100),
    Q("oc.djinni", f"item:{O}book_of_binding_bound_djinni", "Bind a Djinni", "The book takes purple dye. The circle takes more: &alime&r chalk (emerald dust, slime and Research Fragment Dust from a Foliot infusion), &7light gray&r chalk (silver, iron and calcite dust) and skeleton skulls.\n"
      "A &5Possessed Skeleton&r always drops its skull.\n@card:occultism:crafting/book_of_binding_djinni", "oc.colour", 14, 0, size=1.5, sh="gear", sub="The second rank", xp=120),
    Q("oc.pick", f"item:{O}infused_pickaxe", None, "Three attuned gems make the head. A Djinni infusion adds two sticks and two silver ingots. It breaks fast, so save it for Iesnium. " + BOOK, ["oc.djinni", "oc.goggles"], 14, 4, xp=80),
    Q("oc.iesnium", f"item:{O}iesnium_ingot", None, "Looks like netherrack until you wear the goggles. Find it in the Nether with your Divination Rod and mine it with the Infused Pickaxe. Make an &dIesnium Pickaxe&r first: it lasts far longer.\n"
      "Crushing Wheels get more out of the ore and the raw metal.\n@card:convergence:crushing/raw_iesnium", "oc.pick", 16, 4, size=1.5, sh="gear", sub="Metal of the Otherworld", xp=150),
    Q("oc.matrix", f"item:{O}dimensional_matrix", None, "A small dimension in a crystal, held open by a Djinni. The infusion takes three quartz blocks and an ender pearl. " + BOOK, "oc.djinni", 16, 0, xp=80),
    Q("oc.storage", f"item:{O}storage_controller", None, "The base is a Foliot infusion: an Otherstone Pedestal, a gold ingot and two &6Brass Terminal Storage Links&r. Put the matrix on top.\n"
      "It holds 128 kinds of item and 256,000 items in one block, and keeps them when you break it.\n@img:st_spiritstore", ["oc.matrix", "t.link"], 18, 0, size=1.5, sh="gear", sub="A warehouse in one block", xp=150),
    Q("oc.stab", f"item:{O}storage_stabilizer_tier1", "Storage Stabilizers", "Each one adds space. Point it at the matrix, one block above the actuator, from up to 5 blocks away with a clear view.\n"
      "Tier 1 is a Foliot infusion: a stabilizer base, a copper block, blaze powder and an attuned gem. Three more tiers need stronger spirits.", "oc.storage", 20, 0, opt=True, xp=80),
    Q("oc.remote", f"item:{O}storage_remote", None, "Opens your storage from anywhere, even another dimension. Sneak and use it on the actuator to link it. The Djinni infusion takes the inert remote, two ender pearls and a Create &6Transmitter&r.\n"
      "For a fixed spot, build a &5Stable Wormhole&r instead.\n@recipe:occultism:storage_remote_inert", ["oc.storage", "oc.iesnium"], 18, 4, xp=120),
    Q("oc.mine", f"item:{O}dimensional_mineshaft", None, "A door to a mining dimension, too small for you. The Djinni infusion takes four Otherstone, an Iesnium block, a &6Precision Mechanism&r and a Spirit Attuned Crystal, which is four gems. " + BOOK,
      ["oc.iesnium", "b.precision"], 14, 6, size=1.25, sh="hexagon", xp=150),
    Q("oc.miner", f"item:{O}miner_foliot_unspecialized", "Miner Spirits", "A Foliot in a &eMagic Lamp&r. The infusion takes the lamp, an Iesnium Pickaxe, an iron ingot and a &6Mechanical Drill&r. Put it in the mineshaft and it brings back blocks until the lamp breaks.\n"
      "Empty the mineshaft with hoppers or funnels: what does not fit is lost. Djinni, Afrit and Marid miners find better ore.\n@recipe:occultism:magic_lamp_empty", "oc.mine", 12, 6, xp=120),
    Q("oc.soul", f"item:{O}soul_gem", None, "Use it on a creature to catch it, and again to let it out. Bosses do not fit. Make a &bFragile Soul Gem&r first. The Djinni infusion adds a diamond, &dArcane Essence&r, a silver and a gold ingot, and three soul sand or soul soil.",
      "oc.djinni", 14, -2, xp=80),
    Q("oc.familiar", f"item:{O}familiar_ring", None, "A soul gem, a &5Mundane Ring&r from Thaumaturge, a gold ingot and two silver ingots. Use the ring on a familiar you own, then wear it to get its gift.\n"
      "Familiars come from yellow chalk rituals. The &bBlacksmith&r mends your gear, the &bGreedy&r one picks up items, the &bDeer&r makes you fast and the &bBeaver&r fells wood. A Foliot is enough for these.\n---\n&6You need no food to tame a familiar.&r It is yours when the ritual ends; one without an owner is yours when you right-click it. An empty hand makes it sit.\n&eWith a Djinni:&r Bat (night vision), Cthulhu (water breathing), Devil (no fire damage), Dragon (more experience), Drikwing (extra jumps), Fairy (keeps the others alive), Mummy and Beholder (fight), Headless Ratman (more damage), Chimera (feed it until you can ride it).\n&eWith an Afrit:&r the Guardian saves you from death.\nGive a Blacksmith iron and it improves the others.\n---\nA Djinni can also become a &dDemonic Husband or Wife&r: fights for you, cooks raw food you hand over, and makes the potions you give last five times as long.", "oc.soul", 16, -2, size=1.25, sh="hexagon", xp=120),
    Q("oc.sky", "check", "Time and Weather", "A Djinni can make it day, night or clear. For clear skies, offer a beetroot, a carrot, a potato and wheat. Rain and thunder take an Afrit. Each spirit does its work once, then leaves.",
      "oc.djinni", 12, -2, opt=True, icon="minecraft:clock"),
    Q("oc.afrit", f"item:{O}afrit_essence", "Unbound Afrit", "This one is not on your side. The circle needs gray and orange chalk. Offer netherrack, an Iesnium ingot, Flint and Steel and gunpowder, then kill a cow beside it. &cBe ready to fight.\n"
      "Its essence makes &cred chalk&r, which controls the next Afrit. It is also a &cFire&r focus for Iron's Spells.", "oc.iesnium", 16, 6, size=1.5, sh="gear", sub="The third rank", xp=250),
    Q("oc.marid", f"item:{O}marid_essence", "Unbound Marid", "The strongest rank. The circle adds red and black chalk, attuned crystals and four &8Wither Skeleton Skulls&r. Offer a conduit, a prismarine crystal and shard, and a ghast tear. When gray sparks appear, use a &bTrident&r.\n"
      "Kill it for the essence that makes &9blue chalk&r.", "oc.afrit", 18, 6, size=1.75, sh="gear", sub="The highest rank", xp=400),
    Q("oc.cruelty", f"item:{O}cruelty_essence", None, "Dropped by the &5Goat of Mercy&r, which only a bound Marid can call. The ritual wants a villager's life. Do you?\nIt is a &4Blood&r focus for Iron's Spells.",
      "oc.marid", 20, 6, opt=True, xp=150),
], xp=40, accent=VIO, icons=[O + "dictionary_of_spirits", O + "golden_sacrificial_bowl"])
