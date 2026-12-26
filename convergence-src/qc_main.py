"""Welcome guide + the seven-tier main questline."""
from quest_engine import *

art.strip("st_tiers", "The Seven Tiers", [
    ("create:andesite_alloy", "I Andesite"), ("create:brass_ingot", "II Brass"), ("createaddition:electric_motor", "III Electric"),
    ("irons_spellbooks:arcane_anvil", "IV Arcane"), ("aeronautics:propeller_bearing", "V Skyward"),
    ("cataclysm:flame_eye", "VI Bosses"), ("create:creative_blaze_cake", "VII Cake")])
art.strip("st_gates", "Cross-mod gates", [
    ("subterrous:wolfram_nugget", "Wolfram pins"), ("create:precision_mechanism", "Precision part"),
    ("irons_spellbooks:arcane_anvil", "Arcane Anvil"), ("cataclysm:desert_eye", "Boss eyes"), ("create:creative_blaze_cake", "Capstone")])

# ================================================================== WELCOME
chapter("welcome", "&6Welcome to Convergence", "create:creative_blaze_cake", "guide", "Read this first: how the pack and this book work", [
    Q("w.start", "check", "Create: Convergence", "@img:st_tiers\n"
      "Every mod in this pack feeds into &6Create&r. Machines are the spine; magic, beasts, food and bosses supply the parts.\n"
      "@div\n&eThe Main Questline&r walks seven tiers in order. The other groups are &aField Guides&r: take them in any order, when a mod interests you.\n"
      "---\n&6Tip:&r quests complete by themselves when the item is in your inventory. Every item in this book is live, in the tasks, the pictures and the text: &aleft-click&r it for recipes, &aright-click&r it for uses.",
      x=0, y=0, size=2.0, sh="gear", xp=10, sub="Welcome, engineer", nxt="fs.wood w.book w.jei"),
    Q("w.book", "check", "Using this Book", "&6Shapes&r tell you what a quest is:\n&7Gear&r: a milestone of a tier. &7Hexagon&r: raw materials and checkmarks. &7Octagon&r: a boss kill. "
      "&7Pentagon&r: a mob kill. &7Diamond&r: &boptional&r side quest. &7Rounded square&r: a normal craft.\n"
      "The lines are advice: they show what usually comes first. &6Nothing is locked.&r Do any quest whenever you can, in any order, and claim it at once.\n"
      "Every quest gives &aexperience&r and something useful: a meal, or part of the materials you used. Click the rewards in a finished quest to claim them.", sub="Reading the map", deps="w.start", x=-2.5, y=-2, icon="minecraft:writable_book", xp=10),
    Q("w.jei", "check", "EMI: Your Recipe Book", "Press &aR&r over an item for how it is made, &aU&r for what it makes. Every recipe this pack changed is shown there, "
      "including mixing, crushing, sequenced assembly and mechanical-crafter grids. It works on this page too. Try it on a Precision Mechanism, then close EMI and you are back here.", sub=None, deps="w.start", x=-2.5, y=2, icon="minecraft:book", xp=10),
    Q("w.gates", "check", "The Gates", "@img:st_gates\n&6Precision Mechanisms&r need &bWolfram Nuggets&r (Subterrous).\n&6Electric Motors and Alternators&r use &bWolfram Rods&r; the "
      "&6Tesla Coil&r needs an Iron's &dEnergized Core&r.\n&6Electrum&r is gold plus silver, or gold plus &dCrushed Mithril&r.\n"
      "---\n&dArcane Anvil, Scroll Forge, Alchemist Cauldron&r and most of Iron's gear can be made with Create parts or with Iron's own recipes. Ars Nouveau's Enchanting Apparatus needs a Precision Mechanism; "
      "its Imbuement Chamber and Arcane Core need brass.\n&6Gyroscopic Mechanisms&r need &dArcane Essence&r; &6Levitite&r needs &eamber&r.\n"
      "&eFossil armor&r upgrades wolfram armor. All &cCataclysm eyes&r are mechanical-crafted. &dSchool orbs&r take eight runes, or fewer and a boss or beast trophy.", sub="What changed, at a glance", deps="w.start", x=2.5, y=-2, size=1.25, icon="create:precision_mechanism", xp=15),
    Q("w.blockxp", "check", "Block XP", "Breaking blocks gives &aexperience&r: ores most, stone least.\n"
      "&7/blockxp check&r shows the value of the block you are looking at. &7/blockxp reload&r re-reads the config.\n"
      "Edit values in game: &eMods > Block XP > Config&r, or &7config/blockxp-common.toml&r. XP feeds your level, the Tyz's Skills tree and enchanting.", sub="Mining pays", deps="w.start", x=2.5, y=2, icon="minecraft:experience_bottle", xp=10),
    Q("w.flavor", "check", "Flavor Buffs", "Every food gives a buff that suits it: fish helps you breathe water, bread gives extra hearts. Hover a food to see which.\n"
      "&6More work, better buffs.&r Slicing, milling, mixing and cooking each count as a step, and meat from rare creatures and bosses does even more.\n"
      "Eat the same thing again and the time adds up, to twice its length. Every fruit does something else, and its juice, jam and pie do it longer.\n---\n&cFull?&r Whatever fills the bar is fine. Eat on after that and you get 10% slower and dizzy for 5 seconds per drumstick.", sub="Eat to be effective", deps="w.blockxp", x=5, y=2, icon="minecraft:cooked_cod", xp=10),
    Q("w.jade", "check", "Jade", "Look at any block or creature: &aJade&r shows its name, mod, harvest tool, crop growth and machine contents. "
      "Open its settings from the Mods screen to move or trim the tooltip.", sub="Know what you are looking at", deps="w.start", x=5, y=-2,
      icon="minecraft:spyglass", xp=10),
    Q("w.configured", "check", "Configured", "Almost every mod can be tuned without leaving the game: &eMods &rscreen, pick a mod, press &eConfig&r. "
      "Handy for Block XP values, Flavor Buffs rules, difficulty of thirst and temperature, and Backpacked limits.", sub="In-game config", deps="w.jade", x=7.5, y=-2, icon="minecraft:comparator", xp=10),
    Q("w.qol", "check", "Quality of life", "&aInventory Essentials&r and &aMouse Tweaks&r: drag to split or spread stacks, scroll to move items. "
      "&aSorted&r adds a sort button to chests. &aTreeChop&r fells a whole tree. &aItem Physic&r lets drops lie around. "
      "&aTravelers Titles&r announces biomes. &aCombat Roll&r gives you a dodge roll (see Controls).", sub="Small things that add up", deps="w.jei", x=-5, y=2, icon="minecraft:chest", xp=10, opt=True),
    Q("w.world", "check", "A new world helps", "Terrain comes from &aTectonic&r with softened biome tuning, and &aLithostitched&r regions are enlarged so biomes feel coherent. "
      "This affects only &bnew chunks&r: start a fresh world for the full effect. Voxy and Distant-style world gen mods extend your view distance.", sub="Biomes in big regions", deps="w.start", x=-5, y=-2, icon="minecraft:grass_block", xp=10),
    Q("w.seasons", "check", "Seasons & survival", "&aSerene Seasons&r changes crop growth and weather by season; &aLegendary Survival Overhaul&r adds thirst, temperature and "
      "injuries. Both have their own guides: pick a &aCanteen&r early.", sub="Read: Legendary Survival", deps="w.start", x=0, y=3.5,
      icon="legendarysurvivaloverhaul:canteen", xp=10),
    Q("w.archie", "check", "Archie the Paleontologist", "Archie spawns where dinosaurs live. He &abuys and sells every fossil drop&r for emeralds, so a missing biome never blocks you. "
      "Trade him a &fBook&r for the &eDinosaur Guidebook&r.", sub="Your safety net", deps="w.start", x=-2.5, y=4.5,
      icon="ec_ad:guidebook", xp=10),
    Q("w.map", "check", "Where to go next", "&6Main Questline&r: Andesite, Brass, Electric, Arcane, Skyward, Boss Gauntlet, Convergence.\n"
      "&eStart Here&r also has the Nexus Inventory, the wishes and The Collection.\n&dMagic&r: Ars Nouveau, Thaumaturge, Iron's Spells, Artifice.\n&aSurvival&r: Legendary Survival, Backpacks, Fossils, Cataclysm spoils, Underground, Wilds, Kitchen, Legendary Monsters, Kaleidoscope Kitchen, Lead and Silver.\n"
      "&bEngineering&r: Handy Recipes, Brass Terminal storage, Create extras, Home & decor, Skills, Cast and Forge, Gear Extras.", sub="Chapter index", deps="w.start", x=2.5, y=4.5,
      icon="minecraft:filled_map", xp=10, nxt="fs.wood"),
], xp=10, accent=art.BRASS_L, icons=["create:creative_blaze_cake", "create:precision_mechanism"])

# ================================================================== FIRST STEPS
SKY = (150, 205, 150)
art.strip("st_first", "Your first day", [
    ("minecraft:oak_log", "Wood"), ("minecraft:stone_pickaxe", "Stone"), ("minecraft:furnace", "Fire"),
    ("minecraft:campfire", "Food"), ("minecraft:iron_ingot", "Iron"), ("create:andesite_alloy", "Machines")], SKY)
chapter("first", "&aFirst Steps", "minecraft:oak_sapling", "guide", "Your first day, one step at a time", [
    Q("fs.wood", "item:minecraft:stick*4", "Knock on Wood", "Find a tree and hold left-click on its trunk. &6TreeChop&r brings the whole tree down after a few chops, so nothing is left floating.\n"
      "Then open your inventory. Put a log in the small grid to get planks, and two planks on top of each other to get sticks.\n@img:st_first", (), 0, 0, size=1.5, sh="gear", sub="Everything starts with a tree", icon="minecraft:oak_log", xp=10),
    Q("fs.table", "item:minecraft:crafting_table", "Table Manners", "Fill the small grid with four planks. Do not leave the table behind when you go: while you carry one, your inventory has the full 3x3 grid.\n@recipe:minecraft:crafting_table",
      "fs.wood", 2, 0, sub="Four planks", xp=10),
    Q("fs.pick", "item:minecraft:wooden_pickaxe", "First Pick", "Three planks on top, two sticks below. It is slow and breaks soon, and you only need it for three blocks of stone.\n@recipe:minecraft:wooden_pickaxe",
      "fs.table", 4, 0, sub="Good for three blocks", xp=10),
    Q("fs.stone", "item:minecraft:stone_pickaxe", "Rock Beats Wood", "Dig down to stone with the wooden pickaxe and mine at least three cobblestone. The same shape in stone gives a pickaxe that can mine &6iron&r.\n@recipe:minecraft:stone_pickaxe",
      "fs.pick", 6, 0, size=1.25, sub="Now you can mine iron", xp=20),
    Q("fs.sword", "item:minecraft:stone_sword", "Pointy End Out", "Make this before dark. The dead hit harder in this pack, so on the first night a door is a better friend than a fight.\n@recipe:minecraft:stone_sword",
      "fs.stone", 6, -2, sub="Before the sun goes down", xp=15, nxt="z.intro"),
    Q("fs.furnace", "item:minecraft:furnace", "Some Like It Hot", "Eight cobblestone in a ring. Put what you want to melt or cook on top and something that burns below. Logs and planks will do.\n@recipe:minecraft:furnace",
      "fs.stone", 8, 0, sub="Eight cobblestone", xp=15),
    Q("fs.torch", "item:minecraft:torch*8", "Let There Be Light", "Mine coal, the stone with black specks. None around? Burn logs in the Furnace to make charcoal. Monsters come out in the dark, so light up the place where you sleep.\n@recipe:minecraft:torch",
      "fs.furnace", 8, -2, sub="Coal or charcoal", xp=15),
    Q("fs.fire", "item:minecraft:campfire", "Dinner Is Served", "Hunt an animal, then right-click a Campfire with the raw meat. It cooks four pieces at once, needs no fuel and keeps you warm.\n@recipe:minecraft:campfire",
      "fs.torch", 10, -2, sub="Cook four things at once", xp=20, nxt="w.flavor"),
    Q("fs.water", "item:legendarysurvivaloverhaul:purified_water_bottle", "Think Before You Drink", "You get thirsty in this pack: watch the bar next to your hunger. Water straight from a river can make you ill.\n"
      "Melt sand into glass, make a Glass Bottle from three glass, and fill it at any water. Then heat the full bottle in a Furnace. Now it is safe to drink.",
      "fs.furnace", 8, 2, sub="Boil it first", xp=30, nxt="l.intro"),
    Q("fs.bed", "adv:minecraft:adventure/sleep_in_bed", "Sleep on It", "Three wool of one colour and three planks make a bed. No sheep? Four string from spiders make one wool. If you die, you wake up at the last bed you slept in.\n@recipe:minecraft:white_bed",
      "fs.table", 2, -2, icon="minecraft:red_bed", sub="Sets where you come back", xp=20, nxt="gx.shrine"),
    Q("fs.bag", "adv:convergence:sleeping_bag", "Home Is Elsewhere", "Three wool of one colour, two string and a leather. Use it on the ground at night and you are asleep at once; in the morning it is back in your hand. "
      "It never changes where you come back, so your bed at home keeps that job.\n@recipe:comforts:sleeping_bag_red",
      "fs.bed", 4, -2, icon="comforts:sleeping_bag_red", sub="Skips the night, keeps your bed", xp=20, opt=True, nxt="n.intro"),
    Q("fs.iron", "item:minecraft:iron_ingot*3", "Irony", "Look for stone with light orange specks, in hills or a little below ground. Mine it with a stone pickaxe and melt the raw iron in the Furnace.",
      "fs.furnace", 10, 0, size=1.25, sh="hexagon", sub="Your first real metal", xp=30),
    Q("fs.shield", "item:minecraft:shield", "Better Safe", "One iron ingot and six planks. Hold right-click to block. An arrow in a shield is an arrow that is not in you.\n@recipe:minecraft:shield",
      "fs.iron", 12, -2, sub="Only one iron", xp=25),
    Q("fs.canteen", "item:legendarysurvivaloverhaul:canteen", "One for the Road", "Two iron ingots and five leather. Right-click water to fill it. A Furnace cleans the water inside, just like a bottle.\n@recipe:legendarysurvivaloverhaul:canteen",
      ["fs.iron", "fs.water"], 12, 2, sub="Water to go", xp=30, nxt="l.intro"),
    Q("fs.andesite", "item:minecraft:andesite*8", "Grey Matter", "Andesite is the plain grey stone you have been throwing away. Keep it! With a few iron nuggets it becomes &6Andesite Alloy&r, and every machine in this pack begins with that. One iron ingot gives nine nuggets.",
      "fs.iron", 12, 0, size=1.25, sub="Do not throw it away", xp=25, nxt="a.alloy"),
    Q("fs.death", "check", "When It Goes Wrong", "You will die at some point. A grave appears where you fell and keeps everything: your items, your backpack and your experience. Walk back and open it. For 15 minutes nobody else can.",
      "fs.bed", 0, -2, icon="yagm:grave_tier_2", sub="Nothing is lost", xp=10, nxt="gx.grave"),
    Q("fs.now", "check", "The World Is Yours", "You have food, water, light and iron. From here you can go where you like.\n&61.&r Follow the &eMain Questline&r. It starts with Andesite Alloy and ends with a cake.\n"
      "&62.&r Open &eWhat Do You Want to Do?&r, pick a wish and work back from it.\n&63.&r Collect something from every corner of the world in &eThe Collection&r.\n---\n"
      "Every quest tells you what comes after it. Click a name behind &6Next&r to go there.", "fs.andesite", 14, 0, size=1.5, sh="gear", icon="minecraft:filled_map", sub="Three ways to go on", xp=20, nxt="a.alloy co.start"),
], xp=15, accent=SKY, icons=["minecraft:oak_sapling", "minecraft:campfire"])

# ================================================================== I ANDESITE
art.strip("st_andesite", "Your first machines", [
    ("create:andesite_alloy", "Alloy"), ("create:shaft", "Shafts"), ("create:water_wheel", "Wheel"),
    ("create:mechanical_press", "Press"), ("subterrous:wolfram_ingot", "Wolfram")])
chapter("andesite", "&7I · Andesite Age", "create:andesite_alloy", "main", "Your first machines", [
    Q("a.alloy", "item:create:andesite_alloy", None, "Put two andesite and two iron nuggets in a square, crosswise. Make at least sixteen: every machine in this tier is built from it.\n"
      "@recipe:create:andesite_alloy\n"
      "@img:st_andesite",
      x=0, y=0, size=1.5, sub="The first metal of Create"),
    Q("a.pick", "item:minecraft:iron_pickaxe", "Pressed for Time", "Your stone pickaxe has done its job. Set a Basin two blocks below the Mechanical Press, throw in four Iron Sheets, and out comes an &6Iron Pickaxe Head&r.\n"
      "Put it on a &6Handle&r, which is a stick bound with string, leather or wool. Now you can mine gold, redstone, zinc, wolfram and diamond.\n@card:convergence:compacting/iron_pickaxe_head\n@recipe:create:basin", ["a.sheet", "a.press"], 8, -4,
      size=1.25, sh="hexagon", sub="Your first iron pickaxe", xp=60, nxt="a.zinc a.wolfram"),
    Q("a.wrench", "item:create:wrench", None, "Right-click a machine to turn it. Sneak and right-click to pick it up at once, with nothing lost. It needs gold sheets, so build a press first.\n"
      "@recipe:create:wrench", "a.cog", -2, -1.5),
    Q("a.goggles", "item:create:goggles", "Engineer's Goggles", "Wear these and look at a machine. You see how fast it turns, how much stress it uses and what is inside. If something stands still, they tell you why.\n"
      "@recipe:create:goggles", "a.alloy", -2, 1.5),
    Q("a.cog", "item:create:cogwheel", None, "Everything in Create runs on rotation. A Shaft carries it in a straight line. Cogwheels carry it sideways: put two next to each other and the second turns the other way. A large cog against a small one doubles the speed of the small one.\n"
      "@recipe:create:cogwheel",
      "a.alloy", 2, 0),
    Q("a.wheel", "item:create:water_wheel", None, "Place the wheel so that flowing water runs over or under it, then lead its rotation to your machines with shafts.\n"
      "A power source gives &6stress&r and machines use it up. When everything stops at once, you have too many machines: add another wheel.\n"
      "@recipe:create:water_wheel", ["a.cog", "a.casing"], 4, 0, sub="First power", xp=40),
    Q("a.windmill", "item:create:windmill_bearing", None, "Put the bearing on top of a tower and build sails or wool around it, held together with Super Glue. Right-click it to start. More sails, more power.", "a.wheel", 4, -2, opt=True),
    Q("a.crank", "item:create:hand_crank", None, "Place it on a shaft and hold right-click. You are the engine now! Good for a quick test before you have a water wheel.", "a.cog", 2, -2.5, opt=True),
    Q("a.press", "item:create:mechanical_press", None, "Set it two blocks above the ground, with one free block below. Give it rotation and drop iron under it: out comes a sheet. Sheets are in nearly every recipe from here on.\n"
      "@recipe:create:mechanical_press", "a.wheel", 6, -2),
    Q("a.sheet", "item:create:iron_sheet", None, "Press an iron ingot, and make a stack while you are at it. Six leather, two sheets and a string make your first Backpack.\n"
      "@recipe:backpacked:backpack", "a.press", 8, -2),
    Q("a.mill", "item:create:millstone", None, "Drop things in from the top and give it rotation. It grinds ore, flowers and grain, and gives more than your hands would. Take the result out by hand or with a chute.\n"
      "@recipe:create:millstone", "a.wheel", 6, 2),
    Q("a.fan", "item:create:encased_fan", None, "A fan blows, and what stands in the wind decides what happens. Water in front of it washes items. Fire smokes them. Lava smelts them, a whole stack at once. Soul fire haunts them.\n"
      "Throw the items on the ground in front of it, or let them pass on a belt.\n"
      "@recipe:create:encased_fan", "a.wheel", 6, 0),
    Q("a.drill", "item:create:mechanical_drill", None, "Give it rotation and it breaks the block in front of it, again and again. Point it at a cobblestone generator and you never have to mine stone again.\n"
      "@recipe:create:mechanical_drill", "a.wheel", 4, 2.5),
    Q("a.saw", "item:create:mechanical_saw", None, "Facing up, it cuts what you drop on it: a log gives more planks than your hands do. Facing sideways, it fells trees.\n"
      "@recipe:create:mechanical_saw", "a.drill", 2, 2.5, opt=True),
    Q("a.depot", "item:create:depot", None, "A small table that holds one stack. Put it under a press and right-click with the item, so nothing rolls away.", "a.fan", 8, 0),
    Q("a.belt", "item:create:belt_connector", "Mechanical Belt", "Craft it from dried kelp. Then right-click one shaft and another in the same line, up to twenty blocks apart. Turn one of them and the belt carries items, animals and you.", "a.depot", 10, -1),
    Q("a.chute", "item:create:chute", None, "Items fall straight down through it. Put one under a drill or a Millstone, with a chest below, and the work goes on without you.", "a.depot", 10, 1),
    Q("a.casing", "item:create:andesite_casing", None, "Strip a log by right-clicking it with an axe. Then right-click the stripped log with Andesite Alloy in your hand. Casings are the body of nearly every machine, so make a few at once.", "a.alloy", 0, 2.5),
    Q("a.zinc", "item:create:zinc_ingot", None, "Zinc is the pale green ore below ground. Collect a good pile: together with copper it makes &6brass&r, and the whole next tier is built from that.", ["a.pick", "a.mill"], 8, 2, sh="hexagon"),
    Q("a.wolfram", "item:subterrous:wolfram_ingot", "Wolfram", "Look for Wolfram Ore deep underground and bring an iron pickaxe. Melt it into ingots. Its nuggets are the pins in every &6Precision Mechanism&r, so nothing in the next tier works without it.\n"
      "---\n"
      "Later, &6Crushing Wheels&r turn one raw wolfram into 12 to 18 nuggets, so keep some raw if you can wait. The Underground guide shows where to look.",
      ["a.zinc", "a.chute"], 12, 1, size=1.5, sh="hexagon", sub="Gate to the Brass Age", xp=90),
], xp=25, accent=art.ANDES, icons=["create:andesite_alloy", "create:water_wheel"])

# ================================================================== II BRASS
art.strip("st_brass", "Brass in five steps", [
    ("create:blaze_burner", "Burner"), ("create:mechanical_mixer", "Mixer"), ("create:basin", "Basin"),
    ("create:copper_ingot" if False else "minecraft:copper_ingot", "Copper"), ("create:brass_ingot", "Brass")])
art.strip("st_firebox", "Heat before the Nether", [
    ("create:encased_fan", "Fan"), ("firebox:firebox", "Firebox"), ("create:basin", "Basin"),
    ("create:mechanical_mixer", "Mixer"), ("create:spout", "Spout")])
chapter("brass", "&6II · Brass Age", "create:precision_mechanism", "main", "Heat, brass and automation", [
    Q("b.basin", "item:create:basin", None, "A bowl for recipes with more than one ingredient. Place it, and set a press or a mixer two blocks above it. Throw the ingredients in.\n"
      "@recipe:create:basin", "a.press", -12, 0),
    Q("b.firebox", "item:firebox:firebox", None, "Heat without a blaze. Load it with coal, charcoal or coal coke and aim an &6Encased Fan&r at its side, at 64 RPM or more. "
      "After half a minute of steady air it is hot enough to melt &6copper, zinc, iron, gold, silver and bronze&r in the Basin above.\n@img:st_firebox\n@recipe:firebox:firebox\n"
      "---\nFuel burns only while air blows, and the heat drops fast when it stops. The fan can stand up to four blocks away. Goggles show the heat, the fuel and whether air reaches it.\n"
      "It is too cool for brass, steel and everything else marked &6Heated&r.",
      ["b.basin", "a.fan"], -10, 1, size=1.5, sh="gear", sub="Your first real heat", xp=80),
    Q("b.mixer", "item:create:mechanical_mixer", None, "Place it two blocks above a Basin and turn it with a cogwheel from the side. With heat under the Basin it melts metal and makes alloys.\n"
      "@recipe:create:mechanical_mixer", "b.basin", -10, -2),
    Q("b.tank", "item:create:fluid_tank", None, "Place a few next to and on top of each other and they become one big tank. Molten metal goes in here.\n"
      "@recipe:create:fluid_tank", "b.basin", -12, 3),
    Q("b.pump", "item:create:mechanical_pump", None, "Put it between two pieces of pipe and give it rotation. The arrow on it shows which way the liquid flows. Use the wrench to turn it around.", "b.tank", -10, 3.5),
    Q("b.spout", "item:create:spout", None, "Lead a pipe into it and put a Depot two blocks below. It fills whatever lies there: a pattern with molten metal, a bucket, even bread with honey.\n"
      "@recipe:create:spout", "b.pump", -8, 3.5),
    Q("b.drain", "item:create:item_drain", None, "Empties fluid out of items into a pipe or tank.", "b.spout", -6, 4, opt=True),
    Q("b.tool", "item:minecraft:iron_sword", "Cast an Iron Sword", "Now make a weapon worth carrying. Press clay into Blank Patterns and cut one into a &6Sword Head Pattern&r at a Stonecutter.\n"
      "Melt iron over the Firebox, pump it into a Spout and fill the pattern below it. Join head and Handle in an &6Anvil&r. Axes and the rest work the same way, and copper, gold, silver and bronze do too.\n"
      "@img:st_cast\n"
      "---\n"
      "&6Cast and Forge&r shows every pattern.",
      ["b.firebox", "b.mixer", "b.spout"], -7.5, 0, size=1.25, sh="hexagon", xp=100),
    Q("b.diamond", "item:minecraft:diamond_pickaxe", "Set in Diamond", "Diamond does not melt. Throw an &6Iron Pickaxe Head&r and three diamonds into a Basin and let the &6Mechanical Press&r set them. Add a Handle in an &6Anvil&r, and you can mine obsidian.\n"
      "@card:convergence:compacting/diamond_pickaxe_head", "b.tool", -5.5, 2, sh="hexagon", sub="For the obsidian", xp=60),
    Q("b.portal", "dim:minecraft:the_nether", "Into the Nether", "Ten obsidian and a &6Flint and Steel&r make a portal. No diamonds yet? Pour water over lava in the shape of the frame.\n"
      "---\nTake the sword you just cast and a shield. Find a &cfortress&r: that is where the blazes are.", "b.tool", -5, 0,
      size=1.25, icon="minecraft:flint_and_steel", xp=60),
    Q("b.empty", "item:create:empty_blaze_burner", None, "Six Iron Sheets around netherrack. Make a few, go to a fortress and right-click a &6Blaze&r with one to catch it.\n"
      "@recipe:create:empty_blaze_burner",
      "b.portal", -2.5, 0),
    Q("b.burner", "item:create:blaze_burner", None, "Put the caught Blaze under your Basin and feed it coal or wood with right-click. It is hotter than a Firebox and needs no fan. Recipes marked &6Heated&r work now: brass, steel and many more.",
      ["a.wolfram", "b.empty"], 0, 0, size=1.25, xp=60),
    Q("b.cake", "item:create:blaze_cake", None, "Feed the burner one of these and its flame turns blue. That is what &6Superheated&r recipes ask for. High-Cetane Biodiesel through a straw does the same.", "b.burner", 0, 2, opt=True),
    Q("b.brass", "item:create:brass_ingot", None, "One copper and one zinc in a Basin, with a mixer above and a burning Blaze below. You get two ingots. Make a lot: the rest of this tier asks for little else.\n"
      "@img:st_brass", "b.burner", 4, -1.5, size=1.25, xp=60),
    Q("b.sheet", "item:create:brass_sheet", None, "Press a brass ingot, just like iron.", "b.brass", 4, -3.5),
    Q("b.casing", "item:create:brass_casing", None, "Right-click a stripped log with a brass ingot. It is the frame of every advanced machine, and of a few magical ones.", "b.brass", 6, -1.5),
    Q("b.deployer", "item:create:deployer", None, "A robot hand. Give it an item and it does what you would do with it: place, use or hit. Set it above a Depot or a belt, two blocks up. Recipes with several steps need it.\n"
      "@recipe:create:deployer", "b.brass", 4, 1.5, xp=60),
    Q("b.precision", "item:create:precision_mechanism", None, "Start with a gold sheet on a belt or Depot. Deployers add a cogwheel, then a large cogwheel, then a &bwolfram nugget&r. Repeat that five times.\n"
      "@card:create:sequenced_assembly/precision_mechanism\n"
      "---\n"
      "It does not always work out, but a failed one gives back useful parts. With steel, the &6Engineer's Workbench&r makes them one by one and never fails.\n"
      "This one part opens the way to robot arms, Iron's &dArcane Anvil&r, Ars Nouveau's Enchanting Apparatus and most boss eyes.", ["b.deployer", "b.casing"], 7.5, 0, size=1.75, sh="gear", sub="Now with tungsten", xp=200),
    Q("b.crafter", "item:create:mechanical_crafter", None, "Place several side by side, one for each square of the recipe. Use the wrench to point their arrows at each other until they all lead to one corner. Put the ingredients in and give them rotation.\n"
      "They craft shapes up to 9x9: Crushing Wheels first, and one day the &6Creative Blaze Cake&r.\n"
      "@recipe:create:mechanical_crafter", "b.casing", 6, -5.5, size=1.25, sub="Big recipes", xp=100),
    Q("a.crush", "item:create:crushing_wheel*2", "Crushing Wheels", "You need a pair, and one round in 21 Mechanical Crafters, set up in the shape below, makes both. Place the wheels with one block between them, turning towards each other, and drop ore in from the top.\n"
      "Crushed ore goes through a washing fan and gives about &a1.75x&r the metal.\n"
      "@card:create:mechanical_crafting/crushing_wheel\n"
      "---\n"
      "@card:convergence:crushing/raw_wolfram\n"
      "They hurt. Do not stand between them.", ["b.crafter", "a.mill"], 9, -5.5, size=1.25, xp=60),
    Q("b.arm", "item:create:mechanical_arm", None, "Hold the arm and right-click the blocks it should take from, then the ones it should give to. Then place it. One arm can serve a whole room of machines.\n"
      "@recipe:create:mechanical_arm", "b.precision", 10, 1.5, xp=100),
    Q("b.vault", "item:create:item_vault", None, "A chest for factories. Place them in a row or a square and they join into one. The Brass Terminal can read them all. Steel plates make three at once.\n"
      "@recipe:create:item_vault", "b.casing", 8, -3.5),
    Q("b.funnel", "item:create:brass_funnel", None, "Stick it on a chest or a machine to push items in or pull them out. Right-click it with an item to let only that one through.", "b.casing", 8, -1.5, opt=True),
    Q("b.sturdy", "item:create:sturdy_sheet", None, "Powdered obsidian, a spoonful of lava and two hits of the press. Trains run on it.\n"
      "@card:create:sequenced_assembly/sturdy_sheet", "b.precision", 12, 0, opt=True),
], xp=40, accent=art.BRASS, icons=["create:brass_ingot", "create:precision_mechanism"])

# ================================================================== III ELECTRIC
chapter("electric", "&bIII · Electric Age", "createaddition:electric_motor", "main", "Create Crafts & Additions", [
    Q("e.rolling", "item:createaddition:rolling_mill", None, "Give it rotation and drop an ingot in: out come rods. Sheets become wire. Roll some &bwolfram ingots&r now, you will need the rods soon.\n"
      "@recipe:createaddition:rolling_mill", "b.precision", 0, 0, size=1.25, xp=70),
    Q("e.wire", "item:createaddition:copper_wire", None, "Send a copper sheet through the Rolling Mill.", "e.rolling", 2, -1.5),
    Q("e.spool", "item:createaddition:copper_spool", None, "Wind four copper wires around an empty spool. Every motor and generator has some of these inside.\n"
      "@recipe:createaddition:copper_spool", "e.wire", 4, -1.5, xp=40),
    Q("e.cap", "item:createaddition:capacitor", None, "Holds a small charge. You need one in every motor, and in the &cMech Eye&r that leads to The Harbinger.\n"
      "@recipe:createaddition:capacitor", "e.rolling", 2, 1.5),
    Q("e.rod", "item:subterrous:wolfram_rod", None, "Motors and alternators wind copper around a &bwolfram rod&r instead of iron.", "e.rolling", 2, -3.5, sub="Tungsten cores"),
    Q("e.alt", "item:createaddition:alternator", None, "Lead rotation into it and electricity comes out, measured in FE. Hook it to a big water wheel or a steam engine.\n"
      "@card:createaddition:mechanical_crafting/alternator", "e.spool", 6, -2.5, size=1.25, sub="Rotation to energy", xp=100),
    Q("e.motor", "item:createaddition:electric_motor", None, "The other way around: feed it FE and it turns, at the speed you set on its side. Put one next to a machine that is far from any wheel.\n"
      "@card:createaddition:mechanical_crafting/electric_motor", ["e.spool", "e.rod", "e.cap"], 6, -0.5, size=1.25, sub="Energy to rotation", xp=100),
    Q("e.connector", "item:createaddition:connector", None, "Place one on the generator and one on the machine. Right-click the first with a spool of wire, then the second. Now they share power.\n"
      "@recipe:createaddition:connector", "e.alt", 8, -2.5),
    Q("e.accum", "item:createaddition:modular_accumulator", None, "A battery. Place several together and they become one large block. Fill it at night, use it by day.", ["e.connector", "e.electrumwire"], 10, -2.5),
    Q("e.pei", "item:createaddition:portable_energy_interface", None, "Charges contraptions and vehicles on the move.", "e.accum", 12, -2.5, opt=True),
    Q("e.electrum", "item:createaddition:electrum_ingot", None, "Mix gold and silver, or gold and &dCrushed Mithril&r, in a heated basin. Silver ore is deep underground.\n@card:convergence:mixing/electrum_from_mithril",
      ["e.cap", "m.mithril"], 4, 2, size=1.25, sh="hexagon", sub="Gold meets mithril", xp=70),
    Q("e.electrumwire", "item:createaddition:electrum_wire", None, "Better conductors and the Tesla Coil's wiring.", "e.electrum", 6, 2),
    Q("e.tesla", "item:createaddition:tesla_coil", None, "Zaps mobs and charges items. Needs an Iron's &dEnergized Core&r.\n@card:createaddition:mechanical_crafting/tesla_coil",
      ["e.electrumwire", "m.core"], 8, 2, size=1.25, xp=120),
    Q("e.pump", "item:createaddition:electric_pump", None, "Electric fluid pump for places without a shaft.", "e.motor", 8, -0.5, opt=True),
    Q("e.servo", "item:createaddition:servo_motor", None, "Precise rotation for contraptions, set with exact degrees and speed.", "e.motor", 10, -0.5, opt=True),
    Q("e.biomass", "item:createaddition:biomass_pellet", None, "Burn plant waste in a liquid blaze burner, a green way to heat.", "e.cap", 2, 3.5, opt=True),
    Q("e.lbb", "item:createaddition:straw", "Liquid Blaze Burner", "Use a &aStraw&r on a Blaze Burner and it runs on oils and bioethanol instead of cakes.", "e.biomass", 4, 3.5, opt=True),
    Q("e.barbed", "item:createaddition:barbed_wire", None, "Hurts everything that walks into it. Handy at your gate.", "e.wire", 4, -3.5, opt=True),
], xp=60, accent=art.BLUE if hasattr(art, "BLUE") else (110, 170, 230), icons=["createaddition:electric_motor", "createaddition:tesla_coil"])

# ================================================================== IV ARCANE
chapter("arcane", "&dIV · Arcane Engineering", "irons_spellbooks:arcane_anvil", "main", "Iron's Spells 'n Spellbooks + Create: Wizardry", [
    Q("m.essence", "item:irons_spellbooks:arcane_essence", None, "Kill a wizard, or raid a tower: every magic building has a chest with some. You can also mix lapis, amethyst shards and an experience nugget in a Basin.", "b.brass", 0, 0, size=1.25, sub="Magic's raw material", xp=60),
    Q("m.table", "item:irons_spellbooks:inscription_table", None, "Put a spell book and a scroll on it, pick a slot and press the button. The spell now lives in the book and can be cast again and again.\n"
      "So do not read your first scrolls. Save them for this.", "m.essence", 2, -2),
    Q("m.book", "item:irons_spellbooks:iron_spell_book", "First Spell Book", "Wear it in the spell book slot: press &eG&r to open your Curios. Hold &e`&r (the key above Tab) to choose a spell and press &eV&r to cast it.", "m.table", 4, -2),
    Q("m.forge", "item:irons_spellbooks:scroll_forge", None, "Makes new scrolls from ink, paper and a focus. The ink sets how strong the spell is. The focus sets its school: a blaze rod for fire, for example.\n"
      "@card:irons_spellbooks:scroll_forge\n---\nIron's own recipe works as well:\n@card:convergence:irons_original/scroll_forge",
      ["m.essence", "b.casing"], 2, 0, sub="Brass-framed", xp=60),
    Q("m.cauldron", "item:irons_spellbooks:alchemist_cauldron", None, "Set it over a campfire and pour water in. Boil a scroll and you may get its ink back. Four of one ink make one of the next. &6Create: Wizardry&r pipes can fill and drain it.\n"
      "@card:irons_spellbooks:alchemist_cauldron\n---\nIron's own recipe works as well:\n@card:convergence:irons_original/alchemist_cauldron", ["m.essence", "b.tank"], 2, 2, sub="Tank-built", xp=60),
    Q("m.mithril", "item:irons_spellbooks:mithril_ingot", None, "Dig below &eY -38&r with a &6netherite pickaxe&r. The ore hides inside solid rock, so caves will not show it. Crush it with Create for &aCrushed Mithril&r: you get more metal, and it can replace silver in electrum.",
      "m.essence", 4, 0, size=1.25, sh="hexagon", sub="Deep ore", xp=90),
    Q("m.anvil", "item:irons_spellbooks:arcane_anvil", None, "Your strongest workbench. Put two equal scrolls in to raise the spell by a level, a scroll and a sword to put the spell in the sword, or armor and an orb to upgrade it.\n"
      "@card:irons_spellbooks:arcane_anvil\n---\nIron's own recipe works as well:\n@card:convergence:irons_original/arcane_anvil", ["m.mithril", "b.precision"], 6, 0, size=1.25, sub="Precision-forged", xp=100),
    Q("m.rune", "item:irons_spellbooks:blank_rune", None, "Pour mana over tuff on an assembly line to get a blank rune. Then ring it with eight focus items of one school. Many drops in this pack count:\n"
      "&cFire&r: Dying Ember, Burning Ashes. &bIce&r: Pointed Icicle. &eLightning&r: Sparkgel.\n"
      "&aNature&r: Lush Core, Mossy Claw. &5Ender&r: Chorus Fossil, Void Shard. &4Blood&r: Raptor Talon.\n"
      "&6Evocation&r: Koboleton Bone. &3Eldritch&r: Sculk Toxin. &fHoly&r: Blessed Crab Meat.",
      "m.anvil", 8, -1.5, xp=70),
    Q("m.orb", "item:irons_spellbooks:upgrade_orb", None, "Break the piles of armor in the Nether to wake an Ancient Knight: it drops &6Cinder Essence&r. Four of those, four arcane ingots and some mithril go into a crafting table or the Mechanical Crafter.\n"
      "The &dSpellcraft&r guide turns this orb into one for your school.", "m.anvil", 8, 1.5, size=1.25, sub="The base of spell power", xp=120),
    Q("m.core", "item:irons_spellbooks:energized_core", None, "Ring a copper block with eight lightning focus items. Sparkgel counts, so kill Sparkslimes in deep caves. The &6Tesla Coil&r and the &cStorm Eye&r both need this core.", "m.essence", 0, -3, xp=60, sub="Eight sparks"),
    Q("m.arcaneingot", "item:irons_spellbooks:arcane_ingot", None, "Ring an ingot base with eight arcane essence. Keep a stack: armor, orbs and spell books all ask for it.", "m.anvil", 10, 0),
    Q("m.armor", "item:irons_spellbooks:wizard_chestplate", "Wizard armor", "Weave eight pieces of Magic Cloth into a robe. It gives more mana and stronger spells, and later a rune turns it into the armor of your school.", "m.book", 6, -3.5, opt=True),
    Q("m.mana", "item:irons_spellbooks:mana_ring", None, "Set a diamond in an arcane ingot, then wear the ring: press &eG&r and put it in a ring slot. More mana means more spells before you have to rest.", ["m.armor", "m.arcaneingot"], 8, -3.5, opt=True),
    Q("m.compass", "item:irons_spellbooks:wayward_compass", None, "Fill a compass with mana and add a Soul Lantern. Hold it and follow the needle. It leads to a boss, so pack food first.", "m.rune", 10, -1.5, opt=True),
], xp=80, accent=(170, 110, 220), icons=["irons_spellbooks:arcane_anvil", "irons_spellbooks:upgrade_orb"])

# ================================================================== V SKYWARD
art.strip("st_sky", "Getting airborne", [
    ("simulated:physics_assembler", "Assembler"), ("simulated:gyroscopic_mechanism", "Gyro mech"), ("aeronautics:propeller_bearing", "Propeller"),
    ("aeronautics:levitite", "Levitite"), ("aeronautics:white_envelope", "Envelope")])
chapter("sky", "&3V · Skyward", "aeronautics:propeller_bearing", "main", "Create Aeronautics, Simulated, Offroad, Winds", [
    Q("k.assembler", "item:simulated:physics_assembler", None, "Build a small platform with this block on it. Mark all of it with Super Glue, then hold right-click on the lever. The blocks come loose and move like a real vehicle.\n"
      "Pull the lever of any assembler again to turn it back into blocks.\n"
      "@img:st_sky",
      "b.brass", 0, 0, size=1.25, sub="Contraptions with real physics", xp=100),
    Q("k.gyro", "item:simulated:gyroscopic_mechanism", None, "Start an assembly line with an iron sheet. The last step is a Deployer that adds &dArcane Essence&r, so bring some from the Arcane chapter.\n"
      "@card:simulated:sequenced_assembly/gyroscopic_mechanism",
      ["k.assembler", "m.essence"], 2, 0, size=1.5, sh="gear", sub="Arcane-stabilised", xp=250),
    Q("k.bearing", "item:aeronautics:propeller_bearing", None, "Glue a few sails or planks around the block in front of it and give it rotation. The spinning blades push your vehicle. If it goes the wrong way, use a wrench on it.", "k.assembler", 2, -2),
    Q("k.prop", "item:aeronautics:andesite_propeller", None, "A ready-made propeller: no sails to glue. Put it on your vehicle and turn it with a shaft.", "k.bearing", 4, -3),
    Q("k.smart", "item:aeronautics:smart_propeller", None, "A propeller that turns itself to push the way you need. Use it when a fixed one keeps sending you sideways.", "k.gyro", 4, -1, xp=100),
    Q("k.gbearing", "item:aeronautics:gyroscopic_propeller_bearing", None, "Put one on top with big blades and you have a helicopter. It keeps the blades level by itself, and more speed takes you higher.", "k.gyro", 4, 1, xp=100),
    Q("k.levitite", "item:aeronautics:levitite", None, "Mix &eamber&r with four end stone powder, two zinc nuggets and water over heat. Amber comes from amber ore, or from Archie.\n"
      "@card:aeronautics:mixing/levitite_blend\n"
      "Then &epress a bucket of the blend in a heated Basin&r to cast a block you can carry. Do not pour it out in the world: it hardens near heat too, but that Levitite cannot be picked up again.\n"
      "@card:convergence:compacting/levitite\n"
      "---\n"
      "Glue enough of it to a ship and the ship stays in the air by itself. It holds you up but does not lift you, so you still need a propeller or a balloon to climb.\n"
      "&5The Void Eye&r needs some too.", ["k.gyro", "f.amber"], 6, 0, size=1.5, sh="hexagon", sub="Stone that floats", xp=250),
    Q("k.envelope", "item:aeronautics:white_envelope", None, "Build a hollow balloon from these, open at the bottom and closed everywhere else. Right-click with dye to paint it. Bigger balloons lift more.", ["k.bearing", "k.levitite"], 6, -3),
    Q("k.burner", "item:aeronautics:adjustable_burner", None, "Place it under the opening of your balloon and power it with redstone. It fills the balloon with hot air and you rise. Less redstone means less lift, so a dial lets you choose your height.", "k.envelope", 8, -3),
    Q("k.wheel", "item:offroad:wheel_mount", None, "Put one at each corner of a car and right-click with a tire. Turn it with a shaft to drive. Redstone from the side steers the wheel.", "k.assembler", 2, 2),
    Q("k.tire", "item:offroad:large_tire", None, "Right-click a Wheel Mount with it. Big tires roll over rocks that stop small ones.", "k.wheel", 4, 2.5, opt=True),
    Q("k.rock", "item:offroad:rockcutting_wheel", None, "Place some in front of a digging machine with a chest on board. They cut every block around them, not only the one ahead, and they need no glue.", "k.tire", 6, 2.5, opt=True),
    Q("k.sail", "item:aeronauticswinds:canvas_sail", None, "Deploy wool and string onto wool until it becomes a sail. Build a mast, hang a yard on it and use the sail on the yard. Now the wind moves your boat.", "k.assembler", 0, 2, sub="Wind power"),
    Q("k.steer", "item:simulated:steering_wheel", None, "Set it in front of your seat and connect it to the wheels. Turn it by hand to steer. A comparator behind it can read the angle.", "k.assembler", -2, 0),
    Q("k.rope", "item:simulated:rope_winch", None, "Winds a rope in and out. Lift cargo into your ship, tie the ship down, or let yourself into a cave.", "k.steer", -2, -2, opt=True),
    Q("k.goggles", "item:aeronautics:aviators_goggles", None, "Engineer's Goggles with some leather. They look right at the helm.", "k.steer", -2, 2, opt=True),
    Q("k.cannon", "item:aeronautics:mounted_potato_cannon", None, "Mount it on your ship, give it rotation to charge and redstone to fire. It eats the same ammo as the hand cannon, and hoppers can load it.", "k.levitite", 8, 0, opt=True),
], xp=100, accent=(90, 190, 220), icons=["aeronautics:propeller_bearing", "aeronautics:levitite"])

# ================================================================== VI GAUNTLET
# Easiest to hardest: each eye quest depends on the kill before it.
BOSS = [
    ("mech", "cataclysm:mech_eye", "cataclysm:the_harbinger", "The Harbinger", "A machine made from a Wither. Keep moving and do not stand in the open. It drops &8Witherite&r: you need that for the Evocation orb, the Mechanical Fusion Anvil and the Monstrous Eye.", ["e.cap"], -1, -2),
    ("abyss", "cataclysm:abyss_eye", "cataclysm:the_leviathan", "The Leviathan", "You fight it under water, so bring water breathing and plenty of it. It drops the Abyssal Egg and Tidal Claws. Look for Lacrima from the sea creatures too: it makes the Holy orb.", ["boss.mech.kill", "b.crafter", "f.coral"], 3, -2),
    ("flame", "cataclysm:flame_eye", "cataclysm:ignis", "Ignis", "Everything here burns. Drink Fire Resistance and carry more. It drops &6Ignitium&r for the Fire orb, armor and tools.", ["boss.abyss.kill", "f.horn", "m.rune"], 7, -4),
    ("cursed", "cataclysm:cursed_eye", "cataclysm:maledictus", "Maledictus", "Clear the Draugr in the Frosted Prison first and keep their Black Steel for the Ice orb. Maledictus drops &4Cursium&r for the Blood orb.", ["boss.abyss.kill", "f.talon", "m.essence"], 7, 0),
    ("storm", "cataclysm:storm_eye", "cataclysm:scylla", "Scylla", "The queen of the storm. She drops the &eEssence of the Storm&r for the Lightning orb. After her, the bosses of Iron's Spells are ready for you as well.", ["boss.flame.kill", "boss.cursed.kill", "m.core", "f.coral"], 11, -2),
    ("void", "cataclysm:void_eye", "cataclysm:ender_guardian", "Ender Guardian", "It waits in the Ruined Citadel in the End. Beat the Ender Golems on your way for a &5Void Core&r, which makes the Ender orb. The Guardian drops the Gauntlet of Guard.", ["boss.storm.kill", "k.levitite", "f.chorus"], 13, 2.5),
    ("desert", "cataclysm:desert_eye", "cataclysm:ancient_remnant", "Ancient Remnant", "It sleeps below the desert. It drops Ancient Metal for the Protection orb and the &eSandstorm in a Bottle&r for the Cooldown orb.", ["boss.void.kill", "b.crafter", "f.amber"], 9, 2.5),
    ("monstrous", "cataclysm:monstrous_eye", "cataclysm:netherite_monstrosity", "Netherite Monstrosity", "The last and the hardest. Bring everything you have earned so far. It drops the Monstrous Horn and the Infernal Forge.", ["boss.desert.kill", "f.horn"], 5, 2.5),
]
art.strip("st_eyes", "Eight eyes", [(b[1], b[3].replace("The ", "")) for b in BOSS[:7]])
qs = [Q("g.intro", "check", "The Gauntlet", "Eight bosses wait for you. Build an &cEye&r in the &6Mechanical Crafter&r, throw it and follow it to the boss.\n@img:st_eyes\n"
        "Start with The Harbinger. They get harder as you go, and each boss you beat opens the next. Pack food, a spare bed and your best armor.",
        "b.crafter", -3, 0, size=1.5, sh="octagon", icon="cataclysm:flame_eye", sub="Eight eyes, eight bosses", xp=60)]
# the kill sits beside its eye, on the side the chain runs: right on the top rows, left on the bottom row
for i, (key, eye, ent, name, trophy, extra, x, y) in enumerate(BOSS):
    qs.append(Q(f"boss.{key}.eye", f"item:{eye}", f"{name}: the Eye", f"Build it in the Mechanical Crafter. Go outside, throw it and walk where it flies. Throw it again now and then until it leads you to {name.replace('The ', 'the ')}.\n@card:{eye}",
                (["g.intro"] if i == 0 else []) + extra, x, y, xp=150))
    qs.append(Q(f"boss.{key}.kill", f"kill:{ent}", f"Defeat {name}", trophy, f"boss.{key}.eye", x + (2 if y < 1 else -2), y, size=1.25, xp=500))
qs.append(Q("boss.deadking", "kill:irons_spellbooks:dead_king", "Defeat the Dead King", "He sits deep in the Catacombs and has 500 health. Clear the undead around him first, so that you fight him alone. He drops the Blood Staff and the Necronomicon.",
            ["m.book", "boss.storm.kill"], 15, -4, size=1.25, sub="Iron's Spells", xp=450))
qs.append(Q("boss.firelord", "kill:irons_spellbooks:fire_boss", "Defeat the Tyros Fire Lord", "He throws fire and has 1000 health. Wear Ignitium armor, or drink Fire Resistance. He drops the &6Divine Soulshard&r, and you cannot finish the last chapter without it.",
            ["m.anvil", "boss.storm.kill"], 15, 0, size=1.25, sub="Iron's Spells", xp=450))
qs.append(Q("boss.necro", "kill:irons_spellbooks:necromancer", "Necromancer", "A mage who calls the dead to help. Go for the mage, not the helpers. Drops arcane salvage.", "boss.deadking", 17, -4, opt=True))
qs.append(Q("boss.cryo", "kill:irons_spellbooks:cryomancer", "Cryomancer", "A mage of ice. Keep moving, because its spells slow you down. Good for an Ice focus.", "boss.firelord", 17, 0, opt=True))
chapter("gauntlet", "&cVI · The Boss Gauntlet", "cataclysm:flame_eye", "main", "L_Ender's Cataclysm + Iron's bosses", qs, xp=150,
        accent=(220, 80, 60), icons=["cataclysm:flame_eye", "cataclysm:void_eye"])

# ================================================================== VII CONVERGENCE
WIN = {
    "ancient_metal_ingot": "Beat the Ancient Remnant or the Koboletons in the desert.", "ignitium_ingot": "Beat Ignis.", "witherite_ingot": "Beat The Harbinger.",
    "cursium_ingot": "Beat Maledictus.", "black_steel_ingot": "Fight the Draugr in the Frosted Prison, or open the chests there.", "essence_of_the_storm": "Beat Scylla.",
    "abyssal_egg": "Beat The Leviathan.", "gauntlet_of_guard": "Beat the Ender Guardian.", "monstrous_horn": "Beat the Netherite Monstrosity.",
    "void_core": "Beat an Ender Golem in the Ruined Citadel.", "divine_soulshard": "Beat the Tyros Fire Lord.",
}
TROPHIES = ["cataclysm:ancient_metal_ingot", "cataclysm:ignitium_ingot", "cataclysm:witherite_ingot", "cataclysm:cursium_ingot",
            "cataclysm:black_steel_ingot", "cataclysm:essence_of_the_storm", "cataclysm:abyssal_egg", "cataclysm:gauntlet_of_guard",
            "cataclysm:monstrous_horn", "cataclysm:void_core", "irons_spellbooks:divine_soulshard"]
# who drops it; Black Steel (Draugr) and the Void Core (Ender Golems) come from ordinary mobs
SLAYER = {"ancient_metal_ingot": "boss.desert.kill", "ignitium_ingot": "boss.flame.kill", "witherite_ingot": "boss.mech.kill",
          "cursium_ingot": "boss.cursed.kill", "essence_of_the_storm": "boss.storm.kill", "abyssal_egg": "boss.abyss.kill",
          "gauntlet_of_guard": "boss.void.kill", "monstrous_horn": "boss.monstrous.kill", "divine_soulshard": "boss.firelord"}
art.strip("st_cake", "Capstone ingredients", [("cataclysm:void_core", "Trophies"), ("ec_ad:raptor_talon", "Fossils"), ("irons_spellbooks:upgrade_orb", "Orb"),
          ("irons_spellbooks:energized_core", "Core"), ("createaddition:electrum_ingot", "Electrum"), ("aeronautics:levitite", "Levitite"), ("create:creative_blaze_cake", "Cake")])
qs = [Q("c.trophy." + t.split(":")[1], f"item:{t}", None, WIN[t.split(":")[1]] + " The Creative Blaze Cake needs one.", SLAYER.get(t.split(":")[1], "g.intro"), -3.6 + (i % 6) * 1.5, -3.5 + (i // 6) * 1.5, size=0.75, xp=60,
        sh="hexagon", hide=True) for i, t in enumerate(TROPHIES)]
qs += [
    Q("c.cake", "item:create:creative_blaze_cake", None, "The last big build. Set up 25 Mechanical Crafters, five by five, and bring one trophy from every boss.\nYou also need five fossil drops, an upgrade orb, an energized core, electrum, levitite, a gyroscopic mechanism, precision mechanisms, a wolfram block and a blaze cake. Tick them off below.\n@img:st_cake\n---\n@card:convergence:mechanical_crafting/creative_blaze_cake\nEach Creative item below consumes one cake.",
      ["c.trophy." + t.split(":")[1] for t in TROPHIES] + ["e.electrum", "k.levitite", "m.orb"], 0, 0.5, size=2.5, sub="Convergence", xp=3000, hide=True),
    Q("c.motor", "item:create:creative_motor", None, "Place it and set the speed. It turns forever and asks for nothing.\n"
      "@recipe:create:creative_motor", "c.cake", 3.5, -1.5, size=1.25, xp=600),
    Q("c.energy", "item:createaddition:creative_energy", None, "Endless power for everything electric. Put it next to a connector and forget about fuel.", "c.cake", 3.5, 1.5, size=1.25, xp=600),
    Q("c.tank", "item:create:creative_fluid_tank", None, "Click it with a full bucket. It gives that fluid forever.", "c.cake", -3.5, 2.5, size=1.25, xp=600),
    Q("c.crate", "item:create:creative_crate", None, "Put an item in its slot and it never runs out. Set it beside a Schematicannon and print your biggest plans.", "c.cake", -3.5, 4.5, size=1.25, xp=600),
    Q("c.done", "item:create:creative_motor+item:createaddition:creative_energy+item:create:creative_fluid_tank+item:create:creative_crate", "Convergence", "You did it. Machine, magic and monster now work as one, and nothing in this world can stop you.\n"
      "Build something big. The guides still have plenty of pages you skipped.",
      ["c.motor", "c.energy", "c.tank", "c.crate"], 3.5, 3.5, size=1.5, sh="gear", icon="create:creative_blaze_cake", xp=1000, sub="Pack complete"),
]
chapter("convergence", "&6VII · Convergence", "create:creative_blaze_cake", "main", "The capstone", qs, xp=300,
        accent=art.BRASS_L, icons=["create:creative_blaze_cake", "create:creative_motor"])
