"""World group: survival, backpacks, fossils, Cataclysm spoils, underground, wilds, kitchen, undead."""
from quest_engine import *

GRN = (110, 190, 100)

# ================================================================== LEGENDARY SURVIVAL
art.strip("st_lso", "Stay alive", [
    ("legendarysurvivaloverhaul:canteen", "Drink"), ("legendarysurvivaloverhaul:thermometer", "Temperature"), ("legendarysurvivaloverhaul:bandage", "Wounds"),
    ("sereneseasons:calendar", "Seasons"), ("legendarysurvivaloverhaul:heart_container", "Hearts")], GRN)
art.strip("st_water", "Safe water", [
    ("minecraft:water_bucket", "Dirty water"), ("minecraft:glass_bottle", "Bottles"), ("create:blaze_burner", "Heat"),
    ("legendarysurvivaloverhaul:purified_water_bottle", "Purified")], GRN)
LSO = "legendarysurvivaloverhaul:"
chapter("lso", "&aLegendary Survival", LSO + "canteen", "world", "Thirst, temperature, injuries, seasons", [
    Q("l.intro", "check", "Survival overhaul", "@img:st_lso\nThree new systems: &bthirst&r, &6body temperature&r and &cinjuries&r. Natural Temperature is turned off: LSO replaces it. "
      "Serene Seasons shifts the weather and the crops. Tune all of it with Configured.\nWatch the thirst bar next to hunger; drink from water, but &cdirty water hurts&r.",
      "w.seasons", 0, 0, size=1.5, sh="gear", icon=LSO + "canteen", xp=30),
    Q("l.canteen", "item:" + LSO + "canteen", None, "Hold it and right-click water to fill it. &cWild water can make you ill&r, so boil the full canteen in a Furnace before you drink.", "l.intro", 2, -2),
    Q("l.large", "item:" + LSO + "large_canteen", None, "The same bottle with room for more sips. It takes a Netherite Scrap, so this is one for later.", "l.canteen", 4, -2, opt=True),
    Q("l.purifier", "item:" + LSO + "water_purifier", None, "A drowned may carry this rare charm. You cannot craft it. Wear it and you never get thirsty again.", "l.canteen", 4, -3.5),
    Q("l.purified", "item:" + LSO + "purified_water_bottle", None, "Heat three glass bottles and 750 mB of water in a Basin. You get three bottles of clean water at once. A Furnace works too, one bottle at a time.\n"
      "@card:convergence:mixing/purified_water_bottle\n"
      "@img:st_water",
      ["l.purifier", "b.basin"], 6, -3.5, size=1.25, sh="hexagon", xp=40),
    Q("l.juice", "item:" + LSO + "apple_juice", None, "Mix three apples with three bottles of clean water for three juices. Carrots, beetroot, melon, berries and pumpkin work too. Juice fills more of your thirst bar than water does.", "l.purified", 8, -3.5, opt=True),
    Q("l.thermo", "item:" + LSO + "thermometer", None, "Right-click to read the air around you. Wear it to see your own body heat as well.\n"
      "Machines count: engines, blaze burners, stoves and nitor warm the air, soul braziers cool it.", "l.intro", 2, 0),
    Q("l.snow", "item:" + LSO + "snow_chestplate", "Snow gear", "Going somewhere cold? Sew this from fur and hide first. Wear all four pieces, or stay near a fire.", "l.thermo", 4, 0),
    Q("l.desert", "item:" + LSO + "desert_chestplate", "Desert gear", "Leather and string, nothing heavy. Wear it when the sun starts to hurt.", "l.thermo", 4, 1.5),
    Q("l.sew", "item:" + LSO + "sewing_table", None, "Put a piece of armor and a coat on it to join the two. This way your good armor keeps you warm as well. A coat can be sewn on four times, enough for a whole set.", ["l.snow", "l.desert"], 6, 0.7, size=1.25, xp=40),
    Q("l.coat", "item:" + LSO + "thermal_coat_1", None, "Combine a warm and a cool coat, then add it to your armor at the Sewing Table. It helps in snow and in the desert.", "l.sew", 8, 0.7),
    Q("l.heater", "item:" + LSO + "heater", None, "Place it in your house and feed it fuel. It keeps a room warm all winter.", "l.thermo", 2, 2),
    Q("l.cooler", "item:" + LSO + "cooler", None, "Place it where it is too hot. A small room with one of these makes a good base in the desert or the Nether.", "l.heater", 4, 3),
    Q("l.ring", "item:" + LSO + "thermal_resistance_ring", None, "Four special strings and two rings in one. It softens both heat and cold. Press &eG&r to put it on.", ["l.coat", "l.string"], 10, 0.7, opt=True),
    Q("l.string", "item:" + LSO + "warm_string", None, "Plant Sun Ferns, then join a leaf with string at the Sewing Table or with a Deployer. Ice Ferns make the cold kind.", "l.sew", 8, 2.2, opt=True),
    Q("l.aid", "item:" + LSO + "first_aid_supplies", None, "Look in the chests of pillager outposts. Wear it, and hurt arms and legs get better on their own.", "l.intro", 0, -2.5),
    Q("l.bandage", "item:" + LSO + "bandage", None, "Press &eAlt + J&r to see where you are hurt. Use a bandage and choose the arm or leg. A broken leg makes you slow, so carry a few.", "l.herbs", 0, -4),
    Q("l.medkit", "item:" + LSO + "medkit", None, "For when it is really bad. Keep one at home and one in your backpack.", "l.bandage", 0, -5.5, opt=True),
    Q("l.herbs", "item:" + LSO + "healing_herbs", None, "Two flowers and two seeds. Your first medicine, and part of every better one.", "l.aid", -2, -2.5),
    Q("l.heart", "item:" + LSO + "heart_container", None, "Nine Heart Fragments make one. Use it and you have more health for good. Search mineshafts, jungle temples, buried treasure and bastions for the pieces.", "l.medkit", -2, -5.5, size=1.25, sh="hexagon", xp=80),
    Q("l.sun", "item:" + LSO + "sun_fern_seeds", None, "Break the Sun Ferns you find in hot places. Plant the seeds at home and you always have leaves for warm string and tea.", "l.herbs", -4, -2.5, opt=True),
    Q("l.tea", "item:wildorchard:sun_fern_tea", None, "Three leaves and sugar in a stockpot of water, then a Glass Bottle for each cup. A heated Create mixer works too. It keeps the heat off for three minutes and quenches some of your thirst.\n"
      "Ice Ferns, from cold places, make the tea against the cold.", "l.sun", -6, -2.5, opt=True),
    Q("l.goldtea", "item:wildorchard:twin_fern_tea", None, "About one ripe fern in a hundred turns &6gold&r. One gold leaf and a Honey Bottle make three cups that stop heat or cold completely for four minutes. "
      "With a gold leaf of each fern the tea stops both, for three minutes.", "l.tea", -8, -2.5, opt=True, size=1.25, sh="hexagon", xp=80),
    Q("l.cal", "item:sereneseasons:calendar", "Season calendar", "Eight sheets of paper around a clock. Look at it before you plant: many crops stop growing in the wrong season.\n"
      "A glass greenhouse with a Greenhouse Radiator keeps them growing all year.", "l.intro", -2, 0, size=1.25, xp=30),
    Q("l.sensor", "item:sereneseasons:season_sensor", None, "Gives a redstone signal that follows the season. Connect it to your heaters and they start by themselves when winter comes.", "l.cal", -4, 0, opt=True),
    Q("l.cal2", "item:" + LSO + "seasonal_calendar", None, "The same calendar, small enough for your pocket.", "l.cal", -4, 1.5, opt=True),
    Q("l.chalice", "item:" + LSO + "nether_chalice", None, "Piglins may give you one for gold. With it you can drink lava, which is handy where water boils away.", "l.coat", 10, -1.5, opt=True),
], xp=30, accent=GRN, icons=[LSO + "canteen", LSO + "thermometer"])

# ================================================================== BACKPACKS
art.strip("st_pack", "Backpack family", [
    ("backpacked:backpack", "Backpack"), ("backpacked:oak_backpack_shelf", "Shelf"), ("backpacked:unlock_token", "Skins"),
    ("create:iron_sheet", "Iron sheet")], (190, 130, 70))
chapter("packs", "&6Backpacks", "backpacked:backpack", "world", "Backpacked + Augmented, Shells, World of Color, Wet Backpacks", [
    Q("p.pack", "item:backpacked:backpack", None, "Six leather, two &6iron sheets&r and some string. Wear it and press &eB&r to open it. Your bag just got a lot bigger.\n"
      "@recipe:backpacked:backpack\n"
      "@img:st_pack",
      "a.sheet", 0, 0, size=1.5, sh="gear", xp=50),
    Q("p.shelf", "item:backpacked:oak_backpack_shelf", None, "Hang your backpack on the wall at home. Any wood will do.", "p.pack", 2, -1.5),
    Q("p.dock", "item:backpacked:backpack_dock", None, "Set your backpack on this and hoppers and funnels can fill or empty it while you do something else.", "p.shelf", 4, -1.5, opt=True),
    Q("p.token", "item:backpacked:unlock_token", None, "Look in dungeon, mineshaft, stronghold and temple chests. Each one opens another slot in your backpack and costs no levels.", "p.pack", 2, 1.5, sh="hexagon"),
    Q("p.skins", "check", "Challenges", "Press &eAlt + K&r and choose Customise. Each look has its own small goal, such as walking far or crafting a lot. Pick one you like and go for it.", "p.token", 4, 1.5, icon="backpacked:unlock_token", xp=30),
    Q("p.augment", "check", "Augmented Backpacks", "Press &eAlt + K&r and open the augments. They make your pack work for you: it can pick up drops, plant seeds, place torches, feed your bow or come home when you die.", "p.pack", 0, 2, icon="minecraft:crafting_table", xp=30),
    Q("p.woc", "check", "World of Color", "Skins in every dye colour. The plain one called null is a white base.", "p.skins", 6, 1.5, icon="minecraft:red_dye", opt=True),
    Q("p.shells", "check", "Backpacked Shells", "Two more skins, a Nautilus and a Snail. You win them at sea and by exploring.", "p.skins", 6, 3, icon="minecraft:nautilus_shell", opt=True),
    Q("p.wet", "check", "Wet Backpacks", "Fisherman, Explorer and Pirate King. For the Explorer you must walk 300,000 blocks, so start today.", "p.skins", 4, 3, icon="minecraft:fishing_rod", opt=True),
    Q("p.tip", "check", "Pickpockets", "On a server, others can take things out of your pack while you wear it. Keep your back to the wall, and leave your best things at home.", "p.pack", -2, 2, icon="minecraft:emerald", opt=True),
], xp=30, accent=(190, 130, 70), icons=["backpacked:backpack", "backpacked:oak_backpack_shelf"], links=[("b.vault", -2, 0)])

# ================================================================== FOSSILS & BEASTS
art.strip("st_fossil", "Fossil drops", [
    ("ec_ad:amber", "Amber"), ("ec_ad:mossy_claw", "Mossy claw"), ("ec_ad:coral_rib", "Coral rib"), ("ec_ad:obsidian_horn", "Obsidian horn"),
    ("ec_ad:raptor_talon", "Raptor talon"), ("ec_ad:chorus_fossil", "Chorus fossil")], (200, 160, 90))
art.strip("st_armor", "Fossil armor", [
    ("subterrous:wolfram_chestplate", "Wolfram piece"), ("ec_ad:lush_core", "8 drops"), ("ec_ad:lushsaur_chestplate", "Fossil piece")], (200, 160, 90))
chapter("fossils", "&eFossils & Beasts", "ec_ad:amber", "world", "Archie's Dinosaurs", [
    Q("f.amber", "item:ec_ad:amber", None, "Look for orange ore in badlands, or near ruined portals in deserts. Crush it for more. &6Levitite&r, the &cDesert Eye&r and every fossil totem need amber.\n"
      "@img:st_fossil",
      "w.archie", 0, 0, size=1.25, sh="hexagon", sub="Fossil resin", xp=50),
    Q("f.claw", "item:ec_ad:mossy_claw", None, "Hunt the Therimoss in the &2jungle&r. Its claw makes strong weapons and counts as a Nature focus.\n---\n&6To tame it&r, pile up 20 blocks it likes: melons, pumpkins, bamboo blocks or mushroom blocks. When it eats from the pile and has had two of them, feed it melon slices, apples or berries by hand. About one in seven works. It stops when fewer than 15 are left, so build big. With a saddle it carries you up walls.", "f.amber", 2, -4.5),
    Q("f.core", "item:ec_ad:lush_core", None, "Hunt the Lushsaur in &alush caves&r. Its core is a Nature focus and the prize for the &aNature orb&r.\n---\n&6To tame it&r, feed it glow berries. The first four never work, after that one in five does. Grown and saddled, it carries you.", "f.amber", 2, -3),
    Q("f.coral", "item:ec_ad:coral_rib", None, "Hunt the Coralosaur in &bwarm oceans&r. You need its ribs for the Abyss Eye and the Storm Eye.\n---\n&6To tame it&r, find one asleep in the sand and feed its head five &bCoral Stews&r. They always work, but do not wake it. Grown and saddled, it carries you through the sea.", "f.amber", 2, -1.5),
    Q("f.horn", "item:ec_ad:obsidian_horn", None, "Hunt the Obsidiceratops in the &cNether&r. Its horn goes into the Flame Eye and the Monstrous Eye.\n---\n&6To tame it&r, feed it magma blocks. The first 13 never work, after that one in ten does. Grown, it takes a saddle, and it stores 15 buckets of lava for you: put them in and take them out with a bucket.", "f.amber", 2, 0, xp=60),
    Q("f.talon", "item:ec_ad:raptor_talon", None, "Hunt the Sculkraptor in the &3Deep Dark&r. Walk softly there. The talon is a Blood focus and goes into the Cursed Eye.\n---\n&6You cannot tame a wild one.&r Take an egg from its nest when no raptor is near, and set it down at home in the dark. What hatches is yours and hunts with you.", "f.amber", 2, 1.5, xp=60),
    Q("f.toxin", "item:ec_ad:sculk_toxin", None, "Hunt the Sculksaur in the &3Deep Dark&r. Its poison is an Eldritch focus. This one can never be tamed.", "f.talon", 4, 1.5),
    Q("f.chorus", "item:ec_ad:chorus_fossil", None, "Hunt the Chorusoatl in the &5End&r. Its fossil is an Ender focus and goes into the Void Eye.\n---\n&6To tame it&r, feed it chorus fruit. One in two works, but when it fails it screams and attacks. Calm it down before you try again. With a saddle, you fly.", "f.amber", 2, 3, xp=80),
    Q("f.guidebook", "item:ec_ad:guidebook", "Dinosaur Guidebook", "Craft a book with cobblestone and kelp. It lists every dinosaur, where it lives and what it drops, so read it before you go hunting.\n---\n&6Taming:&r a dinosaur eats from your hand only while it hunts nobody, so come slowly and unarmed. Yours sits down when you sneak and right-click it with an empty hand.\nAn egg you set down yourself hatches into a tame young one. Therimoss and Lushsaur eggs want grass, Obsidiceratops eggs netherrack, and Chorusoatl eggs the End. A honeycomb stops an egg from hatching.\nThe &6Scorching Horn&r, an Obsidian Horn and two gold ingots, calls any of them to you.\nArchie comes along as well, if you ask him.", "f.amber", 0, 2),
    Q("f.wolfarmor", "item:subterrous:wolfram_chestplate", "Wolfram Armor", "Eight wolfram and two Precision Mechanisms in the Mechanical Crafter. It protects like netherite, and each fossil armor is built on top of it.\n"
      "@img:st_armor", ["a.wolfram", "b.precision"], 4, -1.5),
    Q("f.armor", "item:ec_ad:lushsaur_chestplate", "Fossil Armor", "Pick your favourite dinosaur and ring a wolfram piece with eight of its drops. Each set can do something special.\n"
      "@recipe:ec_ad:lushsaur_chestplate",
      ["f.wolfarmor", "f.core"], 6, -1.5, size=1.25, sub="Wolfram, upgraded", xp=100),
    Q("f.coralarmor", "item:ec_ad:coralosaur_chestplate", None, "Wear it to breathe under water and swim fast. Great for ocean monuments.", ["f.wolfarmor", "f.coral"], 6, 0, opt=True),
    Q("f.obsarmor", "item:ec_ad:obsidiceratops_chestplate", None, "Fire no longer hurts you. Wear it before you explore the Nether.", ["f.wolfarmor", "f.horn"], 6, 1.5, opt=True),
    Q("f.sculkarmor", "item:ec_ad:sculksaur_chestplate", None, "Your steps make no sound. Made for the ancient cities.", ["f.wolfarmor", "f.toxin"], 6, 3, opt=True),
    Q("f.chorusarmor", "item:ec_ad:chorusoatl_chestplate", None, "Light armor for people who fight in the air.", ["f.wolfarmor", "f.chorus"], 6, 4.5, opt=True),
    Q("f.therimossarmor", "item:ec_ad:therimoss_chestplate", None, "Tough green armor from the jungle.", ["f.wolfarmor", "f.claw"], 6, -3, opt=True),
    Q("f.lushmace", "item:ec_ad:lush_mace", None, "A Lush Core on two dripstone blocks. Swing it.", "f.core", 4, -3, opt=True),
    Q("f.ribbow", "item:ec_ad:rib_bow", None, "Coral ribs, raptor talons and string. A fine bow for a hunter.", ["f.coral", "f.talon"], 4, -0.2, opt=True),
    Q("f.totem", "item:ec_ad:lush_totem", None, "Seven amber around a totem core. You must collect every stamp of that dinosaur before you can place it. Your guidebook shows which ones are missing.", "f.core", -2, 0, opt=True),
    Q("f.archie", "kill:ec_ad:lushsaur", None, "It can take a beating, so bring good armor. Each one may drop the core you need.", "f.core", 0, -3, opt=True),
], xp=40, accent=(200, 160, 90), icons=["ec_ad:amber", "ec_ad:lush_core"])

# ================================================================== ANCIENT BEASTS
# Facts from wab-1.21.1-1.3.2.jar: no beast spawns in the wild (only the Toxlacanth has a biome modifier), so each one starts as an egg from its own ruin.
WB, WA = "item:wan_ancient_beasts:", "adv:wan_ancient_beasts:beasts/"
art.strip("st_beasts", "From egg to beast", [
    ("minecraft:brush", "Brush a ruin"), ("wan_ancient_beasts:walker_egg", "Find an egg"), ("wan_ancient_beasts:nest", "Hatch it")], (190, 150, 100))
chapter("beasts", "&6Ancient Beasts", "wan_ancient_beasts:eater_tooth", "world", "Find the eggs, raise the beasts", [
    Q("wb.intro", "check", "Life Finds a Way", "Six ancient beasts live in this pack, but you will not meet them in the wild. Each one starts as an &6egg&r, hidden in the ruins of its own land.\n@img:st_beasts\n"
      "Bring a &6Brush&r and look for suspicious sand and gravel. Never dig those blocks up: that destroys what is inside.\n"
      "---\n&cEater:&r badlands temples. &6Crusher:&r desert ruins. &aGlider:&r abandoned villages in the jungle.\n"
      "&bWalker:&r castles in the ice spikes. &fSoarer:&r nests on mountains. &3Surfer:&r dead coral on stony shores.\n"
      "Dig sites can hold any egg but the Surfer's. They are rarer there.",
      "f.guidebook", 0, 0, size=1.5, sh="gear", icon="minecraft:brush", xp=30),
    # tools and helpers
    Q("wb.trader", WA + "paleontologist_trade", "Digging Deals", "Every dig site has a &6Paleontologist&r who trades for emeralds. Look for one in badlands, deserts, savannas, jungles, plains, taigas, ice spikes and mountains.\n"
      "They always sell a digging tool and pottery sherds. With luck they also have a tooth, a spike, a skull or even an egg.", "wb.intro", -2, -2, icon="minecraft:emerald"),
    Q("wb.skulls", WA + "get_all_skulls", "Home Museum", "Collect all nine skulls. Dig sites hide six of them. The &eSurfer&r, &eCharger&r and &eRaider&r skulls only come from Paleontologists, so visit many.",
      "wb.trader", -4, -2, icon="wan_ancient_beasts:eater_skull", opt=True, xp=150),
    Q("wb.nest", WB + "nest", None, "Five straw blocks, made from wheat and sticks. Right-click it with an egg. A beast's egg hatches in about six minutes there, much sooner than on the ground.\n"
      "Want to keep the egg as a decoration? Use a Chisel on the nest and it never hatches.\n@recipe:wan_ancient_beasts:nest", "wb.intro", -2, 0),
    Q("wb.breed", WA + "bred_all_beasts", "The Whole Zoo", "Breed all six beasts and the Sniffer. Parents lay a new egg, so you never have to dig for that one again.\n"
      "---\n&cEater:&r raw meat. &bWalker:&r Spore Blossom. &6Crusher:&r Hanging Roots. &aGlider:&r raw Salmon.\n&fSoarer:&r Pufferfish. &3Surfer:&r Sea Pickle. &eSniffer:&r Torchflower Seeds.",
      "wb.nest", -4, 0, size=1.25, icon="wan_ancient_beasts:nest", opt=True, xp=200),
    Q("wb.quicksand", WB + "quick_sand_bucket", None, "It looks like sand, but you sink in. Your breath is gone in about three seconds, and then it hurts right through armor. It hides in desert ruins. Badlands temples have the red kind.\n"
      "Scoop it up with an empty bucket and use it for a trap of your own.", "wb.intro", -2, 2, opt=True),
    # Eater
    Q("wb.eateregg", WB + "eater_egg", None, "Brush the suspicious red sand in &6badlands temples&r. Husks guard them, and the floor may be quicksand.", "wb.intro", 2, -6),
    Q("wb.tooth", WB + "eater_tooth", None, "An Eater hunts animals, villagers and raiders, and about one bite in twenty costs it a tooth. Let it hunt and pick up what falls. Keep your farm far away.\n"
      "After six bites it lies down to sleep. Do not bump into it. Paleontologists sell teeth too.", "wb.eateregg", 4, -6),
    Q("wb.club", WB + "ancient_club", None, "Five teeth, planks and a stick. A slow weapon that hits for 7. It counts your hits on the same target, so in a long fight its blows get stronger.\n@recipe:wan_ancient_beasts:ancient_club", "wb.tooth", 6, -6),
    Q("wb.fear", WA + "eater_fear", "Don't Move a Muscle", "A grown Eater leaves you alone, unless you hit it, wake it or come near its young. Then it roars, and everything within 16 blocks is frozen for seven seconds.\n"
      "&cCareful&r: it has 100 health and a bite does 30 damage.", "wb.eateregg", 4, -4.5, icon="wan_ancient_beasts:eater_skull", opt=True, xp=60),
    Q("wb.goat", WA + "eater_kill_goat", "Where's the Goat?", "Bring a goat to a grown Eater and stay within 32 blocks to watch.\nFeed an Eater raw ancient meat and it becomes an &6Alpha&r for three minutes: every kill makes its bite stronger.",
      "wb.fear", 6, -4.5, icon="minecraft:goat_horn", opt=True),
    # Crusher
    Q("wb.crusheregg", WB + "crusher_egg", None, "Brush the suspicious sand in &6desert ruins&r. Test the floor first: some of it is quicksand.", "wb.intro", 2, -3),
    Q("wb.spike", WB + "crusher_spike", None, "Use a &6Chisel&r on a Crusher to break off a spike, then run. It lashes out all around and comes after you. It has a new spike five minutes later.\n"
      "Dig sites and Paleontologists have spikes too. Placed on the ground, they hurt whoever walks into them.", ["wb.crusheregg"], 4, -3),
    Q("f.shield", WB + "reinforced_shield", None, "At a Smithing Table, add a Crusher's spike to a shield. The Ancient Upgrade template hides in every ruin and dig site, so bring a brush.\n"
      "An Eater's bite breaks any other shield in your hands. This one holds.", "wb.spike", 6, -3, opt=True),
    Q("f.crusher", "kill:wan_ancient_beasts:crusher", None, "A walking tank with heavy armor and 50 health. It only fights when you start it. Arrows bounce off, and every hit you land hurts you as well.\n"
      "It drops raw ancient meat. For spikes, keep it alive and use a Chisel.", "wb.crusheregg", 4, -1.5, opt=True),
    # Glider
    Q("wb.glideregg", WB + "glider_egg", None, "Look for &6abandoned villages&r in the jungle and brush the suspicious gravel there.", "wb.intro", 2, 0),
    Q("wb.dance", WA + "glider_dance", "Funky Moves", "Tame a Glider with Pufferfish; about one in three works. Raw Salmon heals it and makes it breed.\n"
      "Now play a disc in a Jukebox next to it. It dances, and drops a &6Glider Feather&r every couple of minutes.", "wb.glideregg", 4, 0, icon="wan_ancient_beasts:glider_feather"),
    Q("f.glider", WB + "hang_glider", None, "Four Glider Feathers and three sticks. The feathers come from a dancing Glider, or from brushing dig sites.\n"
      "Jump off something high, then hold right-click to sail down, long before your first airship. Repair it with another feather.", "wb.dance", 6, 0),
    # Surfer
    Q("wb.surferegg", WB + "surfer_egg", None, "Dead coral lies on &6stony shores&r. Brush the suspicious gravel around it. Dig sites never have this egg.", "wb.intro", 2, 2),
    Q("wb.surfer", WA + "surfer_max_jump", "Surf's Up", "On a dry day a grown Surfer comes ashore to rest. &6Sneak&r up to it and right-click it, then feed it coral fans within half a minute. About one in five tames it.\n"
      "Put a saddle on it, hold jump until the bar is full and let go. Out of breath under water? Press the &eSpecial Ability&r key (') and it shares its air with you.",
      "wb.surferegg", 4, 2, icon="minecraft:tube_coral_fan", xp=80),
    Q("wb.surferarmor", WB + "surfer_armor", None, "Five Turtle Scutes. It protects your Surfer, but slows it a little in the water.", "wb.surfer", 6, 1.5, opt=True),
    Q("wb.reef", WA + "surfer_colors", "Lively Reef", "Keep feeding a Surfer one kind of coral fan and it takes that colour, after 64 fans at the latest. It never changes again, so all five colours need five Surfers.",
      "wb.surfer", 6, 3, icon="minecraft:fire_coral_fan", opt=True, xp=150),
    # Walker, Soarer: both under ice
    Q("wb.chisel", WB + "chisel", None, "An iron ingot, a copper ingot and a stick. A brush does nothing to &bSuspicious Ice&r. Hold right-click with the Chisel instead. You need it for the ice spikes and the mountains.", "wb.intro", 2, 5),
    Q("wb.walkeregg", WB + "walker_egg", None, "Search the &6castles in the ice spikes&r and chisel open their suspicious ice. Strays live there.", "wb.chisel", 4, 4.5),
    Q("wb.walker", WA + "walker_chest", "Strolling Storage", "Only a young Walker can be tamed: feed it Spore Blossoms, about one in three works. Azalea Leaves make it grow faster.\n"
      "When it is big, right-click it with a chest. It carries 21 stacks and up to four riders. Sneak and right-click to open its bags and give it a saddle, so you can steer.",
      "wb.walkeregg", 6, 4.5, icon="minecraft:chest", xp=80),
    Q("wb.soareregg", WB + "soarer_egg", None, "Climb to the &6ancient nests&r on mountain peaks and slopes. The egg is in the suspicious ice.", "wb.chisel", 4, 6),
    Q("f.toxl", "kill:wan_ancient_beasts:toxlacanth", "Toxlacanth", "The one beast that lives wild: in swamps, warm oceans and deep underground water. If you hurt it and it survives, it squirts poison at everything close by. Shoot it, or kill it in one blow. It has only 10 health.\n"
      "Never eat it raw. Keep some raw for a Soarer, though: it loves them.", "wb.soareregg", 6, 7.5),
    Q("wb.soarer", WA + "fly_soarer", "Sky's the Limit", "Feed raw Toxlacanth to a grown Soarer; about every second one tames it. Then give it a saddle and climb on.\n"
      "Each jump is one beat of its wings, and it has strength for 15. It gets one back every eight seconds on the ground, or ten from a Toxlacanth. Stay out of deep water.",
      ["wb.soareregg", "f.toxl"], 8, 6, size=1.25, icon="wan_ancient_beasts:soarer_skull", xp=100),
    Q("f.meat", WB + "cooked_ancient_meat", None, "Mountain nests, ice castles and cold dig sites hold &bFrozen Ancient Meat&r in their ice. Thaw it on a campfire, then cook it. Crushers and most other beasts drop it raw.\n"
      "One piece keeps you going for a long time.", "wb.chisel", 2, 7, opt=True),
    Q("wb.stew", "item:flavorbuffs:primal_stew", None, "Cooked ancient meat, brown mushroom, potato and tomato in the stockpot make three bowls. Each one fills you up and gives Strength and Haste.",
      "f.meat", 4, 8.5, opt=True),
], xp=40, accent=(190, 150, 100), icons=["wan_ancient_beasts:eater_tooth", "wan_ancient_beasts:glider_feather"])

# ================================================================== CATACLYSM SPOILS
chapter("spoils", "&cCataclysm Spoils", "cataclysm:ignitium_ingot", "world", "What the bosses leave behind", [
    Q("x.intro", "check", "Boss loot", "The Gauntlet shows you where the bosses live. Here is what to build from what they drop. Keep one of each ingot: the &6Creative Blaze Cake&r wants them.",
      "g.intro", 0, 0, size=1.25, icon="cataclysm:ignitium_ingot", xp=30),
    Q("x.ancient", "item:cataclysm:ancient_metal_ingot", None, "Search the chests of the desert ruins, or beat the Koboletons and the Ancient Remnant that live there. It makes the Protection orb.", "boss.desert.kill", 2, -2),
    Q("x.black", "item:cataclysm:black_steel_ingot", None, "Fight the Draugr in the Frosted Prison and open the chests. It makes the Ice orb.", "x.intro", 2, 0),
    Q("x.witherite", "item:cataclysm:witherite_ingot", None, "Beat The Harbinger. It makes the Evocation orb, and it opens the way to the Monstrous Eye.", "boss.mech.kill", 2, 2),
    Q("x.cursium", "item:cataclysm:cursium_ingot", None, "Beat Maledictus. It makes the Blood orb and a full set of armor.", "boss.cursed.kill", 4, -2),
    Q("x.ignitium", "item:cataclysm:ignitium_ingot", None, "Beat Ignis. It makes the Fire orb, armor and tools that burn.", "boss.flame.kill", 4, 0),
    Q("x.forge", "item:cataclysm:infernal_forge", None, "The Netherite Monstrosity drops it. It looks like a hammer and digs like a pickaxe. Right-click a block and everything around you feels it.", "boss.monstrous.kill", 4, 2),
    Q("x.helm", "item:cataclysm:ignitium_chestplate", "Ignitium armor", "Take a netherite chestplate, an Ignitium Ingot and an Ignitium Upgrade template to a Smithing Table. Fire will not touch you again.", "x.ignitium", 6, 0, size=1.25, xp=70),
    Q("x.elytra", "item:cataclysm:ignitium_elytra_chestplate", None, "Join your Ignitium Chestplate and an elytra in the Mechanical Fusion Anvil. Armor and wings in one slot.", "x.helm", 8, 0, opt=True),
    Q("x.cursed", "item:cataclysm:cursium_chestplate", "Cursium armor", "A netherite chestplate, a Cursium Ingot and its template at a Smithing Table. Heavy, dark and very strong.", "x.cursium", 6, -2, opt=True),
    Q("x.bulwark", "item:cataclysm:bulwark_of_the_flame", None, "Two Ignitium, blaze rods and nether bricks around a shield. Sneak while you block, then let go: you charge forward. Push something into a wall to stun it.", "x.ignitium", 8, -2, opt=True),
    Q("x.gauntlet", "item:cataclysm:gauntlet_of_guard", None, "The Ender Guardian drops it. Hold it and right-click to pull enemies towards you.", "boss.void.kill", 6, 2),
    Q("x.annihilator", "item:cataclysm:the_annihilator", None, "Two Cursium and one Black Steel in the Mechanical Crafter. Its critical hits hurt more. Hold one in each hand and charge for two seconds to hit everyone around you.", "x.witherite", 6, 4, opt=True),
    Q("x.incinerator", "item:cataclysm:the_incinerator", None, "A netherite sword wrapped in Ignitium and blaze rods. Hold right-click for three seconds and a line of fire bursts out in front of you. &cItems lying there may burn up.", "x.ignitium", 8, 2, opt=True),
    Q("x.tidal", "item:cataclysm:abyssal_egg", None, "The Leviathan leaves this egg behind. The Creative Blaze Cake needs one, so keep it safe.", "boss.abyss.kill", 2, -4, sh="hexagon"),
    Q("x.crab", "kill:cataclysm:amethyst_crab", None, "It lives among amethyst deep below. Its meat protects you from the darkness and burns of the abyss, so eat some before you fight the Leviathan.", "x.intro", -2, 0, opt=True),
    Q("x.golem", "kill:cataclysm:ender_golem", None, "They guard the Ruined Citadel in the End. Bring one down for a &5Void Core&r.", "boss.void.kill", 8, 4, opt=True),
    Q("x.kobo", "kill:cataclysm:koboleton", None, "They come in groups in the desert ruins. Fight them with a wall behind you. Their bones are an Evocation focus.", "x.intro", -2, 2, opt=True),
    Q("x.coral", "kill:cataclysm:coral_golem", None, "It lives in sunken ruins. Beat the Leviathan first, then come back with the same water breathing.", "boss.abyss.kill", -2, -2, opt=True),
], xp=40, accent=(220, 80, 60), icons=["cataclysm:ignitium_ingot", "cataclysm:cursium_ingot"])

# ================================================================== UNDERGROUND
chapter("under", "&bThe Underground", "subterrous:wolfram_ingot", "world", "Subterrous: caves, wolfram, citrine", [
    Q("u.raw", "item:subterrous:raw_wolfram", None, "Dig deep with an iron pickaxe. Then use Crushing Wheels: one raw wolfram gives &a9 to 12 nuggets&r, and a Furnace never more than nine. Crushed ore blocks give more raw wolfram as well. Keep a big supply of the nuggets: every Precision Mechanism takes some.\n"
      "@card:convergence:crushing/raw_wolfram",
      "a.wolfram", 0, 0, size=1.25, sh="hexagon", xp=30),
    Q("u.nugget", "item:subterrous:wolfram_nugget", None, "The small pins inside every Precision Mechanism. Keep a big supply.", "u.raw", 2, -1.5),
    Q("u.tools", "item:subterrous:wolfram_pickaxe", "Wolfram Tools", "Three ingots and a &6Precision Mechanism&r in the Mechanical Crafter. It lasts as long as netherite, but it only mines what diamond mines. For &dmithril&r you still need a netherite pickaxe.", ["u.raw", "b.precision"], 2, 1.5),
    Q("u.spark", "item:subterrous:sparkgel", None, "Kill Sparkslimes in deep caves. The gel counts as a &elightning focus&r, so save it for Energized Cores and lightning runes.", "u.raw", 0, 3, sub="Sparkslime"),
    Q("u.sparkslime", "kill:subterrous:sparkslime", None, "It leaps at you and explodes. Hit it while it is in the air and it will not.", "u.spark", 0, 5, opt=True),
    Q("u.citrine", "item:subterrous:citrine_shard", None, "Mine the yellow crystals inside geodes. They glow by themselves.", "u.raw", 0, -3),
    Q("u.torch", "item:subterrous:citrine_torch", None, "Four torches around a shard. The light is warm and soft.", "u.citrine", 2, -3, opt=True),
    Q("u.arkose", "item:subterrous:arkose", None, "You will see new stone on your way down: arkose, gabbro, dacite and marlstone. Take some home for your walls.", "u.raw", 4, 1.5, opt=True),
    Q("u.bulwark", "item:subterrous:bulwark", None, "A shield as big as a door, made from a wolfram block, three ingots and planks. Hold right-click to raise it, then attack to bash up to three mobs in front of you.\n"
      "@recipe:subterrous:bulwark", "u.arkose", 6, 1.5, opt=True),
    Q("u.miasmer", "kill:subterrous:miasmer", None, "It breathes out a red mist that hurts. Hold your distance and shoot it.", "u.arkose", 6, 3, opt=True),
    Q("u.warden", "kill:minecraft:warden", None, "It hears every step. Sneak, throw something to lead it away, and leave. If you must fight, know that one hit costs 15 hearts.", "u.raw", -2, 1.5, opt=True, xp=150),
    Q("u.node", "item:subterrous:gray_inventory_node", None, "Place one against a chest and link it to a &6Ledger&r. Now you can read what is inside from the Ledger. The colours help you keep them apart.", "u.arkose", 4, 3, opt=True),
], xp=25, accent=art.ANDES, icons=["subterrous:wolfram_ingot", "subterrous:sparkgel"], links=[("e.rod", 4, -1.5)])

# ================================================================== WILDS
chapter("wilds", "&2The Wilds", "natures_spirit:coconut", "world", "Nature's Spirit, Tectonic terrain, horses, titles", [
    Q("n.intro", "check", "Exploring", "Walk until the land changes. The oceans are wider here and the mountains higher, and new biomes wait behind them. Take a canteen, some food and a sleeping bag.", "w.world", 0, 0, size=1.5, sh="gear", icon="minecraft:compass", xp=30),
    Q("n.coconut", "item:natures_spirit:coconut", None, "Look for palms on warm beaches. Eat it, or press the halves for &6oil&r in a Basin or an Industrial Squeezer. Olives work too.", "n.intro", 2, -1.5),
    Q("n.cattail", "item:natures_spirit:cattail", None, "Pick the tall brown reeds at the edge of rivers and ponds.", "n.intro", 2, 0),
    Q("n.fern", "item:natures_spirit:flaxen_fern", None, "Pick one up on your travels. New plants grow in almost every biome, so fill your pockets.", "n.intro", 2, 1.5),
    Q("n.hibiscus", "item:natures_spirit:hibiscus", None, "A bright flower from warm places. Plant it at home or turn it into dye.", "n.fern", 4, 1.5, opt=True),
    Q("n.lantern", "item:natures_spirit:blue_paper_lantern", None, "Paper Lanterns come in every colour. Hang a row of them over your path.", "n.hibiscus", 6, 1.5, opt=True),
    Q("n.chert", "item:natures_spirit:chert", None, "A new stone. Kaolin and travertine are out there too. Look at cliffs and river banks.", "n.cattail", 4, 0),
    Q("n.thatch", "item:natures_spirit:coconut_thatch", None, "Four coconut leaves make a roof that belongs on a beach.", "n.chert", 6, 0, opt=True),
    Q("n.cheese", "item:natures_spirit:cheese_bucket", "Cheese", "Pour milk into a cauldron and wait. When it has turned to cheese, scoop it out with a bucket.", "n.coconut", 4, -1.5, opt=True),
    Q("n.horse", "item:icys-better-horses:upgraded_saddle", "Better Horses", "Climb on a wild horse with an empty hand until it stops throwing you off. Apples, sugar, wheat, carrots or berries before that make it quicker. Then it is yours alone, and nobody else can ride it.\nThis saddle takes diamonds and rolled &7steel&r. Better horseshoes and a medkit follow.\n---\n&6Bond&r runs from 0 to 100, and every 20 points make your horse faster and a better jumper. It grows while you are near. A name tag gives 10, a golden apple 2, a brush 1.\nThe Horse Whistle key calls your horse, and the Command Wheel key tells it to follow, stay or go home. If it dies, you can call it back for 10 levels.\nGolden carrots or golden apples make a mare and a stallion breed.\n&6Breeds&r: 18 horses, 7 donkeys, their mules and the zebra each have an ability that grows with the bond. A book and any piece of horse gear make the &eStable Handbook&r, which lists them all and has its own slot in Nexus.\n&eZebras&r live in savannas. They are hard to tame and may throw you off until they trust you. After that, one blow in five misses you both.", "n.intro", 0, 3, xp=30),
    Q("n.hearth", "check", "Hearthlight", "Look for the lantern for your horse and ride through the night.", "n.horse", 2, 3, icon="minecraft:lantern", opt=True),
    Q("n.cart", "item:icys-better-horses:horse_cart_gear", None, "Two wheels and &6treated wood&r from Immersive Engineering. Your horse pulls the heavy things from now on.", "n.horse", 2, 4.5, opt=True),
    Q("n.elder", "kill:minecraft:elder_guardian", None, "Three of them guard every ocean monument. They make you too tired to mine, and a bucket of milk cures that. Bring water breathing.", "n.intro", -2, 2, opt=True, xp=100),
    Q("n.tree", "item:minecraft:iron_axe", "TreeChop", "Chop at the bottom of a tree and all of it comes down. Sneak if you want only one log.", "n.intro", -2, 0, opt=True),
    Q("n.titles", "check", "Biome titles", "Walk into a new biome and its name appears. How many can you find?", "n.intro", -2, -2, icon="minecraft:map", opt=True),
], xp=25, accent=(90, 170, 90), icons=["natures_spirit:coconut", "minecraft:compass"])

# ================================================================== KITCHEN
art.strip("st_kitchen", "Kitchen family", [
    ("kaleidoscope_cookery:stockpot", "Kaleidoscope"), ("oceansdelight:guardian_soup", "Ocean's"), ("mynethersdelight:nether_stove", "My Nether's"),
    ("ends_delight:chorus_fruit_milk_tea", "End's"), ("lendersdelight:ignitium_knife", "Lender's")], (230, 150, 70))
chapter("kitchen", "&6Kitchen & Farm", "kaleidoscope_cookery:stockpot", "world", "One kitchen: Kaleidoscope + the Delight dishes", [
    Q("x.board", "item:kaleidoscope_cookery:chopping_board", None, "Six pressure plates. Put food on it and use a knife.\n"
      "This pack has &6one kitchen&r, Kaleidoscope Cookery. Dishes from Farmer's Delight and its add-ons are made here too, so you never need a second board, pot or stove.\n"
      "@img:st_kitchen", "w.flavor", 0, 0, xp=25),
    Q("x.knife", "item:kaleidoscope_cookery:iron_kitchen_knife", None, "Three iron and a stick. Hold it and right-click food on the board to cut it. Knives from the other cooking mods work too.", "x.board", 2, -1.5),
    Q("x.stove", "item:kaleidoscope_cookery:stove", None, "Place it and light it with Flint and Steel. The wok, the stockpot and the steamer go on top. A campfire or a Blaze Burner heats them as well.", "x.board", 2, 1.5),
    Q("x.skillet", "item:kaleidoscope_cookery:pot", "Wok Meals", "Put the wok on a lit stove, add a little oil and the ingredients, and stir. Fried rice, pasta and most plates are made this way. Press &eR&r on a dish to see what goes in.", "x.stove", 4, 3),
    Q("x.pot", "item:kaleidoscope_cookery:stockpot", None, "For every soup, stew and drink. Put it on heat, fill it with water, add the ingredients and close the lid.", "x.stove", 4, 1.5, size=1.25, xp=30),
    Q("x.rice", "item:kaleidoscope_cookery:rice_panicle", None, "Wear a straw hat and break grass to find seeds for rice, lettuce, tomato and chili. Plant rice in shallow water. Onions grow wild.", "x.board", 0, -2),
    Q("x.tomato", "item:kaleidoscope_cookery:tomato", None, "Plant the seeds and pick them when they are red. One tomato fits every recipe in this pack.", "x.rice", 0, -3.5),
    Q("x.rich", "item:farmersdelight:rich_soil", None, "Make organic compost and let it rest, or pour fertilizer on it with a Spout. Crops on this soil grow faster.", "x.rice", -2, -2),
    Q("x.basket", "item:farmersdelight:bamboo_basket", None, "Hang it under your farm or beside a belt. It catches what falls in.", "x.rich", -2, -3.5, opt=True),
    Q("x.stew", "item:farmersdelight:beef_stew", None, "Beef, a carrot and a potato in the stockpot, served in a bowl. Your first real meal, and it keeps you strong for a while.", "x.pot", 6, 0.5),
    Q("x.soup", "item:farmersdelight:vegetable_soup", None, "Carrot, potato, beetroot and some leaves. It fills your thirst bar a little too, so it is good on long trips.", "x.pot", 6, 2.5),
    Q("x.tea", "item:create:builders_tea", None, "Fill a glass bottle with tea from a Spout. It wakes you up and helps against thirst.", "x.pot", 6, 4, opt=True),
    Q("x.pie", "item:farmersdelight:apple_pie", None, "Bake a pie crust, then add apples, wheat and sugar. Place it and cut slices with a knife, one for each friend.", "x.stew", 8, 0.5, opt=True),
    Q("x.slicer", "item:sliceanddice:slicer", None, "Its work has moved to the Chopping Board, so you can leave it out. Build one if you want the whole set. The Sprinkler is the part worth having.", ["x.board", "a.wheel"], 2, -3.5, xp=40, sub="Slice & Dice"),
    Q("x.sprinkler", "item:sliceanddice:sprinkler", None, "Hang it below a pipe over your field and send water or fertilizer through. It looks after every plant below.", "x.slicer", 4, -3.5),
    Q("x.fert", "item:sliceanddice:fertilizer_bucket", None, "Pipe this into the Sprinkler. Crops shoot up.", "x.sprinkler", 6, -3.5, opt=True),
    Q("x.ocean", "item:oceansdelight:guardian_soup", None, "Take a guardian, an onion, two eggs and two tomatoes to the stockpot. Yes, the whole guardian.", ["x.pot", "x.tomato"], 8, 2.5, sub="Ocean's Delight"),
    Q("x.squid", "item:oceansdelight:squid_rings", None, "Fry cut tentacles and dough in the wok. Crispy.", "x.ocean", 10, 2.5, opt=True),
    Q("x.fugu", "item:oceansdelight:fugu_roll", None, "Two slices of fugu and some rice. A brave little snack.", "x.ocean", 10, 4, opt=True),
    Q("x.nether", "item:mynethersdelight:hoglin_loin", None, "Look in bastion hoglin stables, or let a Piglin sell you one for gold. Nether food cooks in the same wok and stockpot.", "x.pot", 8, 4.5, sub="My Nether's Delight"),
    Q("x.pepper", "item:mynethersdelight:bullet_pepper", None, "A Nether crop with a kick. Grow it next to the kitchen and use it in stews.", "x.nether", 10, 5.5, opt=True),
    Q("x.hoglin", "item:mynethersdelight:roast_stuffed_hoglin", None, "A whole stuffed hoglin. The stuffing needs a &6Crimson&r and a &6Warped Fungus Colony&r: set both kinds of fungus on &eResurgent Soil&r from the bastion stables and wait. Then call everyone.", "x.nether", 12, 4.5, opt=True),
    Q("x.end", "item:ends_delight:chorus_fruit_milk_tea", None, "Milk and chorus fruit in the stockpot. It fills your thirst bar, and where else can you drink a teleport?", "x.pot", 8, -1.5, sub="End's Delight"),
    Q("x.dragon", "item:ends_delight:dragon_leg", None, "Bring a knife to the dragon fight and take a leg home.", "x.end", 10, -1.5, opt=True),
    Q("x.shulker", "item:ends_delight:shulker_meat", None, "Shulkers drop it. Cook it well.", "x.end", 10, 0, opt=True),
    Q("x.arm", "item:create:mechanical_arm", "Kitchens on Contraptions", "Glue your kitchen to a train or a ship: the wok, stockpot, stove and seats all keep working while it moves. An Arm can load the pots.",
      ["x.slicer", "x.pot"], 2, -5, size=1.25, xp=80, sub="Kaleidoscope Contraption"),
    Q("x.saw", "item:create:mechanical_saw", "Saw and Deployer cutting", "A Mechanical Saw takes the bark off logs. Give a Deployer a knife and it cuts beef, cod and salmon for you.", "x.arm", 4, -5, opt=True),
    Q("x.roost", "item:create_integrated_farming:roost", None, "Right-click a chicken with it to put the bird inside. It lays eggs without running around. Feed it seeds or &6plant oil&r and it lays faster.",
      "x.board", -2, -3.5, xp=40, sub="Create: Integrated Farming"),
    Q("x.net", "item:create_integrated_farming:fishing_net", None, "Glue nets to a boat, or to a slow wheel that turns through water. They fill with fish while you do something else.",
      ["x.roost", "a.casing"], -4, -3.5, xp=50),
    Q("x.vacuum", "item:create_integrated_farming:vacuum_harvester", None, "Place it in your field and give it rotation. When it is charged it pulls in every ripe crop around it at once. More speed charges it faster.",
      ["x.roost", "b.casing"], -4, -5, size=1.25, xp=80),
    Q("x.lender", "item:lendersdelight:ignitium_knife", None, "An Ignitium blade on a stick. Kill a boss with it and you may take home dinner.", ["x.pot", "boss.flame.kill"], 8, -3, sub="Lender's Delight", xp=100),
    Q("x.leviathan", "item:lendersdelight:cooked_leviathan", None, "Cook a piece of the Leviathan. You earned it.", ["x.lender", "boss.abyss.kill"], 10, -3, opt=True),
    Q("x.maled", "item:lendersdelight:ender_blood_glazed_maledictus_heart", None, "The heart of Maledictus, ender blood and sweet berries in the wok. Do not think about it too much.", ["x.lender", "boss.cursed.kill"], 12, -3, opt=True),
], xp=25, accent=(230, 150, 70), icons=["kaleidoscope_cookery:stockpot", "sliceanddice:slicer"])

# ================================================================== UNDEAD
U = "undead_revamp2:"
art.strip("st_undead", "Undead tiers", [
    (U + "bostroxingot", "Bostrox"), (U + "bostroxsword", "Sword"), (U + "cloggerarmor_chestplate", "Clogger armor"),
    (U + "primodialarmour_chestplate", "Primordial")], (170, 190, 150))
chapter("undead", "&2The Undead", U + "bostroxingot", "world", "The Undead Revamped: new zombies and horrors", [
    Q("z.intro", "check", "A worse night", "The nights are worse here. Do not stay outside after dark until you have armor. Build walls, light everything, and fight from a place only one of them can reach.\n"
      "@img:st_undead",
      "w.start", 0, 0, size=1.5, sh="gear", icon=U + "bostroxingot", xp=30),
    Q("z.hunter", "kill:undead_revamp2:thehunter", None, "It leaps at you from far away, and one bite heals it. It has only 16 health, so a good hit or two is enough. Wooden doors and fences do not stop it, and daylight burns it. Do not drop meat near it: it eats that and heals.", "z.intro", 2, -2),
    Q("z.eye", "item:undead_revamp2:huntereye", None, "The Hunter drops it. Wash it with a fan for a spider eye and sometimes an ender pearl, or keep it as an Eldritch focus for runes.", "z.hunter", 4, -2, sh="hexagon"),
    Q("z.spitter", "kill:undead_revamp2:thespitter", None, "It spits acid and backs off when you come close. A raised shield stops the spit. It has only 8 health, so one or two arrows end it.", "z.intro", 2, 0),
    Q("z.acid", "item:undead_revamp2:acidsack", None, "The Spitter drops it. Wash it with a fan for slime balls, or keep it as a Nature focus.", "z.spitter", 4, 0, opt=True),
    Q("z.heavy", "kill:undead_revamp2:theheavy", None, "It has 120 health and armor. Explosions do nothing to it. Hit it too fast and it blocks, then grabs you: hold up your shield and the grab fails. It drops heavy teeth and sometimes Raw Bostrox.", "z.intro", 2, 2),
    Q("z.tooth", "item:undead_revamp2:heavytooth", None, "The Heavy drops these. Collect five: four for the mace, one for a dagger.", "z.heavy", 4, 2, sh="hexagon"),
    Q("z.mace", "item:undead_revamp2:toothmace", None, "Four heavy teeth on a stick. Slow, but it knocks the undead flat.", "z.tooth", 6, 2),
    Q("z.smoker", "kill:undead_revamp2:thesmoker", None, "It stops, breathes in, and lets out a cloud that makes you weak and blind. Raise your shield or step behind a wall before the cloud comes. Set it on fire and there is no cloud at all.", "z.intro", 0, -2.5),
    Q("z.smokebomb", "item:undead_revamp2:sleepingsmokebomb", None, "Throw it at a group and they fall asleep. Then walk away, or do not.", ["z.smoker", "z.extract"], 0, -4, opt=True),
    Q("z.swarmer", "kill:undead_revamp2:theswarmer", None, "It throws the beehive from its shoulders. The honey slows you down for a long time, so block it or step aside. It carries only one, but it runs faster once the hive is gone.", "z.hunter", 4, -3.5, opt=True),
    Q("z.pregnant", "kill:undead_revamp2:thepregnant", None, "It spits at you from a distance. A second after it dies, its body bursts and small ones come out, so finish it with a bow. Below half health, fire hurts it even more with every hit.", "z.spitter", 6, 0, opt=True),
    Q("z.dagger", "item:undead_revamp2:bonedagger", None, "One tooth, one stick. A quick blade for your first bad night.", "z.tooth", -2, 0),
    Q("z.ore", "item:undead_revamp2:rawbostrox", "Bostrox ore", "Dig deep for this ore, or take some from a Heavy. It makes strong gear.", "z.dagger", -4, 0, sh="hexagon"),
    Q("z.ingot", "item:undead_revamp2:bostroxingot", None, "Smelt it, or crush it in Create: that way you may get a second ingot.\n"
      "@card:convergence:crushing/raw_bostrox", "z.ore", -4, -1.5, size=1.25),
    Q("z.sword", "item:undead_revamp2:bostroxsword", None, "A Bostrox blade and a &6Handle&r. It hits hard, so it is a good answer to the Heavy.", "z.ingot", -6, -1.5),
    Q("z.set", "item:undead_revamp2:bostroxset_chestplate", "Bostrox armor", "Eight ingots and a &6Precision Mechanism&r in the Mechanical Crafter. It stops a lot of damage but wears out fast, so bring spare ingots.", ["z.ingot", "b.precision"], -6, -3),
    Q("z.dungeon", "kill:undead_revamp2:thedungeon", None, "It guards a room of carved dripstone deep under the Overworld, below &eY -30&r. Such rooms are rare, so do not dig for one: look around when you mine that deep. "
      "It has 50 health and good armor. Bring an iron sword and a shield, and break the spawners around it first.\n"
      "Necroths are a sign: they only appear near such a room or its pillars.", "z.intro", 1, 4.5, opt=True),
    Q("z.clogger", "kill:undead_revamp2:clogger", None, "Look for a mound of flesh on the ground. They are rare, and one wakes up when you come near. It has 210 health, and arrows, falls and explosions do nothing to it: bring a strong sword. Your shield softens its rush. If you only run and hide, it digs itself away.\n"
      "Its body stays behind. Break that for ribs and the template for the armor below.", "z.intro", -2, 2.5, opt=True),
    Q("z.carmor", "item:undead_revamp2:cloggerarmor_chestplate", None, "Use a Clogger template and a diamond on netherite armor at a Smithing Table.", "z.clogger", -4, 2.5, opt=True),
    Q("z.immortal", "kill:undead_revamp2:theimmortal", None, "It has little health, but when you kill it, it mostly comes back as a hidden one. Set it on fire first: then it drops to almost no health and stays dead. &6Flint and Steel&r is enough.", ["z.heavy", "z.hunter"], 6, 4, size=1.25, hvis=True, xp=250),
    Q("z.somno", "kill:undead_revamp2:thesomnolence", None, "Small, fast and flying, with only 16 health. They come in groups in the dark, down where the stone is deepslate. Water kills them in a moment, so bring a bucket.", "z.immortal", 8, 4, size=1.25, hvis=True, xp=250),
    Q("z.extract", "item:undead_revamp2:the_somnolenceextract", None, "Taken from The Somnolence. It puts others to sleep: use it in smoke bombs.", "z.somno", 10, 4, sh="hexagon"),
    Q("z.horrors", "kill:undead_revamp2:thehorrors", None, "You cannot see it until it is close, and it leaves false copies of itself around you. A copy is gone after one hit. The real one hits for six hearts and jumps back when you strike it, so wear good armor.", "z.somno", 8, 5.5, size=1.25, hvis=True, xp=250),
    Q("z.prim", "item:undead_revamp2:primodialarmour_chestplate", "Primordial armor", "The Heavy may drop a template. Use it on a leather chestplate with green dye at a Smithing Table.", "z.horrors", 10, 5.5, size=1.25, sh="gear", xp=150),
    Q("z.chain", "item:undead_revamp2:chainsword", None, "Four heavy teeth, a &6Mechanical Saw&r and a block of redstone. Yes, it is what you think it is.", ["z.horrors", "z.tooth"], 8, 7, opt=True),
    Q("z.moon", "kill:undead_revamp2:the_moonflower", None, "Four of them come together in the dark, and they leap. They notice you from very far away. Get your back against a wall and let them come to you.", "z.intro", 2, -4, opt=True),
    Q("z.wolf", "kill:undead_revamp2:thewolf", None, "It lives high up in the hills and on snow, alone or in pairs. When it stops for a moment, it is about to swing its axe all around. Raise your shield: a blocked swing does no damage.", "z.moon", 4, -4.7, opt=True),
    Q("z.bear", "kill:undead_revamp2:thebeartamer", None, "It lives where The Wolf does, high up or on snow. It has 50 health and you cannot push it back, so do not let it corner you. Shoot it while it comes closer, then use your shield.", "z.wolf", 6, -4.7, opt=True),
    Q("z.parts", "check", "Nothing is wasted", "Do not throw anything away. Crush &7heavy teeth&r and &7clogger ribs&r for bone meal, and wash sucker membranes for leather. Scan skulls and sacs with your Thaumometer to learn their aspects.\n"
      "@card:convergence:crushing/heavytooth",
      ["z.tooth", "a.crush"], 4, 5.5, icon="undead_revamp2:heavytooth", xp=40),
], xp=30, accent=(170, 190, 150), icons=[U + "bostroxingot", U + "bostroxsword"])
