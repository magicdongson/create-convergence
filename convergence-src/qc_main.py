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
      "---\n&6Tip:&r quests complete by themselves when the item is in your inventory. Click any item task to open its recipe in &aJEI&r.",
      x=0, y=0, size=2.0, sh="gear", xp=10, sub="Welcome, engineer"),
    Q("w.book", "check", "Using this Book", "&6Shapes&r tell you what a quest is:\n&7Gear&r: a milestone of a tier. &7Hexagon&r: raw materials and checkmarks. &7Octagon&r: a boss kill. "
      "&7Pentagon&r: a mob kill. &7Diamond&r: &boptional&r side quest. &7Rounded square&r: a normal craft.\n"
      "Greyed lines show what unlocks what. Some late quests stay hidden until their prerequisites are visible.\n"
      "Rewards are &aexperience&r (scaled by tier) and occasionally starter gear. Claim them with the chest icon.", sub="Reading the map", deps="w.start", x=-2.5, y=-2, icon="minecraft:writable_book", xp=10),
    Q("w.jei", "check", "JEI: your recipe book", "Press &aR&r over an item for how it is made, &aU&r for what it makes. Every recipe this pack changed is shown there, "
      "including mixing, crushing, sequenced assembly and mechanical-crafter grids. Click any task in this book to jump straight to it.", sub=None, deps="w.start", x=-2.5, y=2, icon="minecraft:book", xp=10),
    Q("w.gates", "check", "The Gates", "@img:st_gates\n&6Precision Mechanisms&r need &bWolfram Nuggets&r (Subterrous).\n&6Electric Motors and Alternators&r use &bWolfram Rods&r; the "
      "&6Tesla Coil&r needs an Iron's &dEnergized Core&r.\n&6Electrum&r is gold plus silver, or gold plus &dCrushed Mithril&r.\n"
      "---\n&dArcane Anvil, Scroll Forge, Alchemist Cauldron&r need Create parts. Ars Nouveau's Enchanting Apparatus needs a Precision Mechanism; "
      "its Imbuement Chamber and Arcane Core need brass.\n&6Gyroscopic Mechanisms&r need &dArcane Essence&r; &6Levitite&r needs &eamber&r.\n"
      "&eFossil armor&r upgrades wolfram armor. All &cCataclysm eyes&r are mechanical-crafted. &dSchool orbs&r each need a boss or beast trophy.", sub="What changed, at a glance", deps="w.start", x=2.5, y=-2, size=1.25, icon="create:precision_mechanism", xp=15),
    Q("w.blockxp", "check", "Block XP", "Breaking blocks gives &aexperience&r: ores most, stone least.\n"
      "&7/blockxp check&r shows the value of the block you are looking at. &7/blockxp reload&r re-reads the config.\n"
      "Edit values in game: &eMods > Block XP > Config&r, or &7config/blockxp-common.toml&r. XP feeds your level, the Tyz's Skills tree and enchanting.", sub="Mining pays", deps="w.start", x=2.5, y=2, icon="minecraft:experience_bottle", xp=10),
    Q("w.flavor", "check", "Flavor Buffs", "Foods give effects that suit them: fish help you breathe water, golden foods heal, and so on (17 rules).\n"
      "Hover any food: the buffs are listed in its tooltip. Tune them in &7config/flavorbuffs-common.toml&r or the in-game config screen; "
      "&7/flavorbuffs reload&r applies changes.\nThe whole Farmer's Delight family stacks with these: see the &aKitchen&r guide.", sub="Eat to be effective", deps="w.blockxp", x=5, y=2, icon="minecraft:cooked_cod", xp=10),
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
      "&dMagic&r: Ars Nouveau, Thaumaturge, Iron's Spells, Artifice.\n&aSurvival&r: Legendary Survival, Backpacks, Fossils, Cataclysm spoils, Underground, Wilds, Kitchen, Legendary Monsters, Kaleidoscope Kitchen, Lead and Silver.\n"
      "&bEngineering&r: Brass Terminal storage, Create extras, Home & decor, Skills, Cast and Forge, Gear Extras.", sub="Chapter index", deps="w.start", x=2.5, y=4.5,
      icon="minecraft:filled_map", xp=10),
], xp=10, accent=art.BRASS_L, icons=["create:creative_blaze_cake", "create:precision_mechanism"])

# ================================================================== I ANDESITE
art.strip("st_andesite", "Your first machines", [
    ("create:andesite_alloy", "Alloy"), ("create:shaft", "Shafts"), ("create:water_wheel", "Wheel"),
    ("create:mechanical_press", "Press"), ("create:crushing_wheel", "Crushing")])
chapter("andesite", "&7I · Andesite Age", "create:andesite_alloy", "main", "Rotation, presses and ore doubling", [
    Q("a.alloy", "item:create:andesite_alloy", None, "Andesite plus an iron or zinc nugget. Everything in this tier is built from it.\n@img:st_andesite",
      x=0, y=0, size=1.5, sub="The first metal of Create"),
    Q("a.tiny", "item:create_wt:tiny_iron_pickaxe", None, "Metal tools are cast from molten metal in this pack. This one is the stopgap: three iron nuggets on a Handle (a stick and string). "
      "It mines like an iron pickaxe but wears out fast. Build a &6Firebox&r and you can cast real ones.\n@card:create_wt:weapons/tiny_pickaxe/iron", "a.alloy", -2, 3, sh="hexagon", sub="Your first iron pickaxe", xp=40),
    Q("a.wrench", "item:create:wrench", None, "Rotate and pick up kinetic blocks instantly. Right-click to rotate, sneak and click to dismantle.", "a.cog", -2, -1.5),
    Q("a.goggles", "item:create:goggles", "Engineer's Goggles", "Shows stress, speed and fluid contents. Wear them always.", "a.alloy", -2, 1.5),
    Q("a.cog", "item:create:cogwheel", None, "Shafts and cogwheels carry rotation. Neighbouring cogs reverse each other; large cogs change speed.\n@recipe:create:cogwheel",
      "a.alloy", 2, 0),
    Q("a.wheel", "item:create:water_wheel", None, "Free, steady stress. Put it beside flowing water. Later: windmills, steam engines and electric motors.", ["a.cog", "a.casing"], 4, 0, sub="First power", xp=40),
    Q("a.windmill", "item:create:windmill_bearing", None, "Sails on a bearing: stress that depends on the number of sails. Needs open sky.", "a.wheel", 4, -2, opt=True),
    Q("a.crank", "item:create:hand_crank", None, "Instant manual rotation while you hold use. A good emergency starter.", "a.cog", 2, -2.5, opt=True),
    Q("a.press", "item:create:mechanical_press", None, "Presses ingots into &6sheets&r: required for almost every recipe ahead.", "a.wheel", 6, -2),
    Q("a.sheet", "item:create:iron_sheet", None, "Backpacks now take iron sheets, so your first backpack runs through a press.", "a.press", 8, -2),
    Q("a.mill", "item:create:millstone", None, "Grinds ores, flowers and grain.", "a.wheel", 6, 2),
    Q("a.crush", "item:create:crushing_wheel", "Crushing Wheels", "Ore doubling: crushed ores wash into nuggets for roughly &a1.75x&r yield. &bWolfram&r ore crushes too.\n"
      "@card:convergence:crushing/raw_wolfram", "a.mill", 8, 2, size=1.25, xp=60),
    Q("a.fan", "item:create:encased_fan", None, "Bulk processing. Through water: washing. Through fire or lava: smelting. Through soul fire: haunting.", "a.wheel", 6, 0),
    Q("a.drill", "item:create:mechanical_drill", None, "Mines blocks automatically in front of it. Feed it with belts or chutes.", "a.wheel", 4, 2.5),
    Q("a.saw", "item:create:mechanical_saw", None, "Cuts logs into planks, stone into cut variants, and fells trees.", "a.drill", 2, 2.5, opt=True),
    Q("a.depot", "item:create:depot", None, "A table for machines to work on. The mechanical press and deployer both love depots.", "a.fan", 8, 0),
    Q("a.belt", "item:create:belt_connector", "Mechanical Belt", "Moves items and entities. Needs two shafts and some leather or dried kelp.", "a.depot", 10, -1),
    Q("a.chute", "item:create:chute", None, "Vertical item transport; fits under a drill or fan.", "a.depot", 10, 1),
    Q("a.casing", "item:create:andesite_casing", None, "Stripped log + andesite alloy. Dress up shafts and make Brass tier machines later.", "a.alloy", 0, 2.5, opt=True),
    Q("a.zinc", "item:create:zinc_ingot", None, "Zinc ore: pair it with copper for brass. Crush it for extra nuggets.", "a.crush", 10, 3.5, sh="hexagon"),
    Q("a.wolfram", "item:subterrous:wolfram_ingot", "Wolfram", "Mine &bWolfram Ore&r underground (Subterrous). Its &bnuggets&r are the pins inside every &6Precision Mechanism&r.\n"
      "---\nCrush &braw wolfram&r for 12 to 18 nuggets instead of smelting it. The Underground guide covers the cave layers.",
      ["a.crush", "a.chute"], 12, 1, size=1.5, sh="hexagon", sub="Gate to the Brass Age", xp=90),
], xp=25, accent=art.ANDES, icons=["create:andesite_alloy", "create:water_wheel"])

# ================================================================== II BRASS
art.strip("st_brass", "Brass in five steps", [
    ("create:blaze_burner", "Burner"), ("create:mechanical_mixer", "Mixer"), ("create:basin", "Basin"),
    ("create:copper_ingot" if False else "minecraft:copper_ingot", "Copper"), ("create:brass_ingot", "Brass")])
art.strip("st_firebox", "Heat before the Nether", [
    ("create:encased_fan", "Fan"), ("firebox:firebox", "Firebox"), ("create:basin", "Basin"),
    ("create:mechanical_mixer", "Mixer"), ("create:spout", "Spout")])
chapter("brass", "&6II · Brass Age", "create:precision_mechanism", "main", "Heat, brass and automation", [
    Q("b.basin", "item:create:basin", None, "Mixers and presses work on a basin. Hoppers and pipes can fill and drain it.", "a.press", -12, 0),
    Q("b.firebox", "item:firebox:firebox", None, "Heat without a blaze. Load it with coal, charcoal or coal coke and aim an &6Encased Fan&r at its side, at 64 RPM or more. "
      "After half a minute of steady air it is hot enough to melt &6copper, zinc, iron, gold, silver and bronze&r in the Basin above.\n@img:st_firebox\n@recipe:firebox:firebox\n"
      "---\nFuel burns only while air blows, and the heat drops fast when it stops. The fan can stand up to four blocks away. Goggles show the heat, the fuel and whether air reaches it.\n"
      "It is too cool for brass, steel and everything else marked &6Heated&r.",
      ["b.basin", "a.fan"], -10, 1, size=1.5, sh="gear", sub="Your first real heat", xp=80),
    Q("b.mixer", "item:create:mechanical_mixer", None, "Mixer + basin + heat = molten metal, and later alloys.", "b.basin", -10, -2),
    Q("b.tank", "item:create:fluid_tank", None, "Holds your molten metal. Also the heart of Iron's &dAlchemist Cauldron&r.", "b.basin", -12, 3),
    Q("b.pump", "item:create:mechanical_pump", None, "Moves fluid through pipes. Pair with tanks, spouts and drains.", "b.tank", -10, 3.5),
    Q("b.spout", "item:create:spout", None, "Fills items with fluids from above: head patterns, bottles, buckets, bread with honey.", "b.pump", -8, 3.5),
    Q("b.drain", "item:create:item_drain", None, "Empties fluid out of items into a pipe or tank.", "b.spout", -6, 4, opt=True),
    Q("b.tool", "item:minecraft:iron_pickaxe", "Cast an Iron Pickaxe", "Melt three iron ingots over the Firebox, pump the metal to a Spout and fill a &6Pickaxe Head Pattern&r. Head plus Handle makes the pickaxe. "
      "Swords, axes and the rest work the same way, in copper, gold, silver and bronze too.\n@img:st_cast\n---\n&6Cast and Forge&r covers the patterns.",
      ["b.firebox", "b.mixer", "b.spout"], -7.5, 0, size=1.25, sh="hexagon", xp=100),
    Q("b.diamond", "item:minecraft:diamond_pickaxe", "Set in Diamond", "Diamond does not melt. Put a cast &6Iron Pickaxe Head&r and three diamonds in a Basin and let the &6Mechanical Press&r set them, then add a Handle.\n"
      "@card:convergence:compacting/diamond_pickaxe_head", "b.tool", -5.5, 2, sh="hexagon", sub="For the obsidian", xp=60),
    Q("b.portal", "dim:minecraft:the_nether", "Into the Nether", "Ten obsidian and a &6Flint and Steel&r make a portal. No diamonds yet? Pour water over lava in the shape of the frame.\n"
      "---\nCast a sword before you go, and bring a shield. Find a &cfortress&r: that is where the blazes are.", "b.tool", -5, 0,
      size=1.25, icon="minecraft:flint_and_steel", xp=60),
    Q("b.empty", "item:create:empty_blaze_burner", None, "Iron sheets around netherrack. Make a few, and right-click a &6Blaze&r with one to catch it.\n@recipe:create:empty_blaze_burner",
      "b.portal", -2.5, 0),
    Q("b.burner", "item:create:blaze_burner", None, "A blaze caught in an Empty Blaze Burner. It is hotter than a Firebox and needs no fan. Heated mixing makes brass and melts steel; superheated needs a Blaze Cake.",
      ["a.wolfram", "b.empty"], 0, 0, size=1.25, xp=60),
    Q("b.cake", "item:create:blaze_cake", None, "Feed the burner a Blaze Cake to superheat it for the hottest recipes (and later, the Creative Blaze Cake).", "b.burner", 0, 2, opt=True),
    Q("b.brass", "item:create:brass_ingot", None, "Copper and zinc in a heated mixer. Mix in bulk and press into sheets.\n@img:st_brass", "b.burner", 4, -1.5, size=1.25, xp=60),
    Q("b.sheet", "item:create:brass_sheet", None, "Pressed brass: the plate of the next tiers.", "b.brass", 4, -3.5),
    Q("b.casing", "item:create:brass_casing", None, "The frame of every advanced machine, of Iron's &dScroll Forge&r and of Ars Nouveau's Imbuement Chamber.", "b.brass", 6, -1.5),
    Q("b.deployer", "item:create:deployer", None, "A robot hand: places and uses items. Required for sequenced assembly.", "b.brass", 4, 1.5, xp=60),
    Q("b.precision", "item:create:precision_mechanism", None, "Sequenced assembly on a gold sheet: cogwheel, large cogwheel, &bwolfram nugget&r, five loops.\n"
      "@card:create:sequenced_assembly/precision_mechanism\n---\nThis single part unlocks mechanical crafting, Iron's &dArcane Anvil&r, Ars Nouveau's Enchanting Apparatus and most boss eyes.\n"
      "Failed rolls give back useful scraps, so a loop is never wasted.", ["b.deployer", "b.casing"], 7.5, 0, size=1.75, sh="gear", sub="Now with tungsten", xp=200),
    Q("b.crafter", "item:create:mechanical_crafter", None, "Chains of crafters make grids up to 9x9. Every &cCataclysm eye&r and the &6Creative Blaze Cake&r are crafted here.\n"
      "@recipe:create:mechanical_crafter", "b.precision", 10, -1.5, size=1.25, sub="Big recipes", xp=100),
    Q("b.arm", "item:create:mechanical_arm", None, "A programmable robotic arm: moves items between machines. The heart of compact factories.", "b.precision", 10, 1.5, xp=100),
    Q("b.vault", "item:create:item_vault", None, "Bulk storage; the Creative Crate and Brass Terminal need them.", "b.casing", 8, -3.5),
    Q("b.funnel", "item:create:brass_funnel", None, "Filtered insertion and extraction on any inventory. Brass funnels let you set item filters.", "b.casing", 8, -1.5, opt=True),
    Q("b.sturdy", "item:create:sturdy_sheet", None, "Refined obsidian. Needed for Create's late kit (trains, sturdy blocks).", "b.precision", 12, 0, opt=True),
], xp=40, accent=art.BRASS, icons=["create:brass_ingot", "create:precision_mechanism"])

# ================================================================== III ELECTRIC
chapter("electric", "&bIII · Electric Age", "createaddition:electric_motor", "main", "Create Crafts & Additions", [
    Q("e.rolling", "item:createaddition:rolling_mill", None, "Rolls ingots into rods and wire. Roll &bwolfram ingots&r into 2 &bwolfram rods&r.", "b.precision", 0, 0, size=1.25, xp=70),
    Q("e.wire", "item:createaddition:copper_wire", None, "Copper rolled into wire.", "e.rolling", 2, -1.5),
    Q("e.spool", "item:createaddition:copper_spool", None, "Wire on a spool: the windings of every motor.", "e.wire", 4, -1.5, xp=40),
    Q("e.cap", "item:createaddition:capacitor", None, "Stores a little energy. Also a part of the &cMech Eye&r (The Harbinger).", "e.rolling", 2, 1.5),
    Q("e.rod", "item:subterrous:wolfram_rod", None, "Motors and alternators wind copper around a &bwolfram rod&r instead of iron.", "e.rolling", 2, -3.5, sub="Tungsten cores"),
    Q("e.alt", "item:createaddition:alternator", None, "Turns stress into FE.\n@card:createaddition:mechanical_crafting/alternator", "e.spool", 6, -2.5, size=1.25, sub="Rotation to energy", xp=100),
    Q("e.motor", "item:createaddition:electric_motor", None, "Turns FE into adjustable rotation.\n@card:createaddition:mechanical_crafting/electric_motor", ["e.spool", "e.rod", "e.cap"], 6, -0.5, size=1.25, sub="Energy to rotation", xp=100),
    Q("e.connector", "item:createaddition:connector", None, "Wires link energy blocks. Right-click two connectors with each other.", "e.alt", 8, -2.5),
    Q("e.accum", "item:createaddition:modular_accumulator", None, "A big buffer for FE. Place several together to form one larger block.", ["e.connector", "e.electrumwire"], 10, -2.5),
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
    Q("m.essence", "item:irons_spellbooks:arcane_essence", None, "Dropped by mages and found in loot. Create: Wizardry automates it, see the Wizardry guide.", "b.brass", 0, 0, size=1.25, sub="Magic's raw material", xp=60),
    Q("m.table", "item:irons_spellbooks:inscription_table", None, "Write scrolls into spell books.", "m.essence", 2, -2),
    Q("m.book", "item:irons_spellbooks:iron_spell_book", "First Spell Book", "Holds the spells you have learned. Equip it and open the spell wheel.", "m.table", 4, -2),
    Q("m.forge", "item:irons_spellbooks:scroll_forge", None, "Forge scrolls from ink and paper. Its frame is a &6Brass Casing&r.\n@recipe:irons_spellbooks:scroll_forge",
      ["m.essence", "b.casing"], 2, 0, sub="Brass-framed", xp=60),
    Q("m.cauldron", "item:irons_spellbooks:alchemist_cauldron", None, "Brews inks and potions. Built around a &6Fluid Tank&r. Create: Wizardry can fill and drain it with pipes.\n"
      "@recipe:irons_spellbooks:alchemist_cauldron", ["m.essence", "b.tank"], 2, 2, sub="Tank-built", xp=60),
    Q("m.mithril", "item:irons_spellbooks:mithril_ingot", None, "Deep underground. Crush it with Create for &aCrushed Mithril&r: more metal, and it can replace silver in electrum.",
      "m.essence", 4, 0, size=1.25, sh="hexagon", sub="Deep ore", xp=90),
    Q("m.anvil", "item:irons_spellbooks:arcane_anvil", None, "Upgrade and imbue gear.\n@recipe:irons_spellbooks:arcane_anvil", ["m.mithril", "b.precision"], 6, 0, size=1.25, sub="Precision-forged", xp=100),
    Q("m.rune", "item:irons_spellbooks:blank_rune", None, "Runes take 8 focus items. Many drops now count:\n&cFire&r: Dying Ember, Burning Ashes. &bIce&r: Pointed Icicle. &eLightning&r: Sparkgel.\n"
      "&aNature&r: Lush Core, Mossy Claw. &5Ender&r: Chorus Fossil, Void Shard. &4Blood&r: Raptor Talon.\n&6Evocation&r: Koboleton Bone. &3Eldritch&r: Sculk Toxin. &fHoly&r: Blessed Crab Meat.",
      "m.anvil", 8, -1.5, xp=70),
    Q("m.orb", "item:irons_spellbooks:upgrade_orb", None, "Arcane ingots, cinder essence and mithril. Turn it into a &dschool orb&r in the Spellcraft guide.", "m.anvil", 8, 1.5, size=1.25, sub="The base of spell power", xp=120),
    Q("m.core", "item:irons_spellbooks:energized_core", None, "8 lightning focus around a copper block. Needed for the &6Tesla Coil&r and the &cStorm Eye&r.", "m.essence", 0, -3, xp=60, sub="Eight sparks"),
    Q("m.arcaneingot", "item:irons_spellbooks:arcane_ingot", None, "Forged from arcane salvage. A staple of armor and orbs.", "m.anvil", 10, 0),
    Q("m.armor", "item:irons_spellbooks:wizard_chestplate", "Wizard armor", "Cloth robes that add max mana and spell power. Cheaper than school sets.", "m.book", 6, -3.5, opt=True),
    Q("m.mana", "item:irons_spellbooks:mana_ring", None, "A starter accessory: more mana. Equip in a Curios slot.", ["m.armor", "m.arcaneingot"], 8, -3.5, opt=True),
    Q("m.compass", "item:irons_spellbooks:wayward_compass", None, "Points to the nearest dungeon with a boss and its arcane salvage.", "m.rune", 10, -1.5, opt=True),
], xp=80, accent=(170, 110, 220), icons=["irons_spellbooks:arcane_anvil", "irons_spellbooks:upgrade_orb"])

# ================================================================== V SKYWARD
art.strip("st_sky", "Getting airborne", [
    ("simulated:physics_assembler", "Assembler"), ("simulated:gyroscopic_mechanism", "Gyro mech"), ("aeronautics:propeller_bearing", "Propeller"),
    ("aeronautics:levitite", "Levitite"), ("aeronautics:white_envelope", "Envelope")])
chapter("sky", "&3V · Skyward", "aeronautics:propeller_bearing", "main", "Create Aeronautics, Simulated, Offroad, Winds", [
    Q("k.assembler", "item:simulated:physics_assembler", None, "Turns a built structure into a physics-driven vehicle. Place it, press, and the blocks around it become a ship.\n@img:st_sky",
      "b.brass", 0, 0, size=1.25, sub="Contraptions with real physics", xp=100),
    Q("k.gyro", "item:simulated:gyroscopic_mechanism", None, "Sequenced assembly on an iron sheet; the last step deploys &dArcane Essence&r instead of brass.\n@card:simulated:sequenced_assembly/gyroscopic_mechanism",
      ["k.assembler", "m.essence"], 2, 0, size=1.5, sh="gear", sub="Arcane-stabilised", xp=250),
    Q("k.bearing", "item:aeronautics:propeller_bearing", None, "Spin a propeller for thrust.", "k.assembler", 2, -2),
    Q("k.prop", "item:aeronautics:andesite_propeller", None, "The cheap blade set. Upgrade to brass for more lift.", "k.bearing", 4, -3),
    Q("k.smart", "item:aeronautics:smart_propeller", None, "Self-orienting thrust.", "k.gyro", 4, -1, xp=100),
    Q("k.gbearing", "item:aeronautics:gyroscopic_propeller_bearing", None, "Keeps your craft level.", "k.gyro", 4, 1, xp=100),
    Q("k.levitite", "item:aeronautics:levitite", None, "Mix &eamber&r + 4 end stone powder + 2 zinc nuggets + water, heated. Amber comes from fossil ore or Archie.\n@card:aeronautics:mixing/levitite_blend\nThen &epress a bucket's worth of blend in a heated basin&r to cast a block you can carry. Blend poured out in the world hardens near heat too, but that Levitite cannot be picked up again.\n@card:convergence:compacting/levitite\n"
      "---\nAlso part of the &5Void Eye&r.", ["k.gyro", "f.amber"], 6, 0, size=1.5, sh="hexagon", sub="Stone that floats", xp=250),
    Q("k.envelope", "item:aeronautics:white_envelope", None, "Lift for airships. Dye them in any colour.", ["k.bearing", "k.levitite"], 6, -3),
    Q("k.burner", "item:aeronautics:adjustable_burner", None, "Hot air for envelopes. Adjust the burn for altitude.", "k.envelope", 8, -3),
    Q("k.wheel", "item:offroad:wheel_mount", None, "Springs + casing: Offroad's car chassis.", "k.assembler", 2, 2),
    Q("k.tire", "item:offroad:large_tire", None, "Bigger tires climb rougher terrain.", "k.wheel", 4, 2.5, opt=True),
    Q("k.rock", "item:offroad:rockcutting_wheel", None, "A mining wheel for drilling vehicles.", "k.tire", 6, 2.5, opt=True),
    Q("k.sail", "item:aeronauticswinds:canvas_sail", None, "Sail ships and wind-driven craft.", "k.assembler", 0, 2, sub="Wind power"),
    Q("k.steer", "item:simulated:steering_wheel", None, "A cab wheel: a joystick for vehicles you built.", "k.assembler", -2, 0),
    Q("k.rope", "item:simulated:rope_winch", None, "Winch up cargo, anchor ships, lower yourself.", "k.steer", -2, -2, opt=True),
    Q("k.goggles", "item:aeronautics:aviators_goggles", None, "Aviator style, for the captain.", "k.steer", -2, 2, opt=True),
    Q("k.cannon", "item:aeronautics:mounted_potato_cannon", None, "A vehicle-mounted spud gun. Defend your airship.", "k.levitite", 8, 0, opt=True),
], xp=100, accent=(90, 190, 220), icons=["aeronautics:propeller_bearing", "aeronautics:levitite"])

# ================================================================== VI GAUNTLET
# Easiest to hardest: each eye quest depends on the kill before it.
BOSS = [
    ("mech", "cataclysm:mech_eye", "cataclysm:the_harbinger", "The Harbinger", "&8Witherite&r: the Evocation orb, the Mechanical Fusion Anvil, the Monstrous Eye.", ["e.cap"], -1, -2),
    ("abyss", "cataclysm:abyss_eye", "cataclysm:the_leviathan", "The Leviathan", "Abyssal Egg and Tidal Claws. Lacrima from ocean mobs powers the Holy orb.", ["boss.mech.kill", "b.crafter", "f.coral"], 3, -2),
    ("flame", "cataclysm:flame_eye", "cataclysm:ignis", "Ignis", "&6Ignitium&r: the Fire orb and Ignitium gear.", ["boss.abyss.kill", "f.horn", "m.rune"], 7, -4),
    ("cursed", "cataclysm:cursed_eye", "cataclysm:maledictus", "Maledictus", "&4Cursium&r: the Blood orb. Draugr in the Frosted Prison drop Black Steel (Ice orb).", ["boss.abyss.kill", "f.talon", "m.essence"], 7, 0),
    ("storm", "cataclysm:storm_eye", "cataclysm:scylla", "Scylla", "&eEssence of the Storm&r: the Lightning orb.", ["boss.flame.kill", "boss.cursed.kill", "m.core", "f.coral"], 11, -2),
    ("void", "cataclysm:void_eye", "cataclysm:ender_guardian", "Ender Guardian", "Gauntlet of Guard. Ender Golems in the Ruined Citadel drop the &5Void Core&r (Ender orb).", ["boss.storm.kill", "k.levitite", "f.chorus"], 13, 2.5),
    ("desert", "cataclysm:desert_eye", "cataclysm:ancient_remnant", "Ancient Remnant", "Ancient Metal and the &eSandstorm in a Bottle&r (Cooldown orb).", ["boss.void.kill", "b.crafter", "f.amber"], 9, 2.5),
    ("monstrous", "cataclysm:monstrous_eye", "cataclysm:netherite_monstrosity", "Netherite Monstrosity", "Monstrous Horn and the Infernal Forge. The hardest of them all.", ["boss.desert.kill", "f.horn"], 5, 2.5),
]
art.strip("st_eyes", "Eight eyes", [(b[1], b[3].replace("The ", "")) for b in BOSS[:7]])
qs = [Q("g.intro", "check", "The Gauntlet", "@img:st_eyes\nEach &cCataclysm&r eye points to its boss structure and is built in a &6Mechanical Crafter&r from fossil, arcane and electric parts.\n"
        "The bosses come from easiest to hardest: each eye quest opens after the boss before it. JEI shows every pattern. Bring food, a spare bed, and a backpack.",
        "b.crafter", -3, 0, size=1.5, sh="octagon", icon="cataclysm:flame_eye", sub="Eight eyes, eight bosses", xp=60)]
# the kill sits beside its eye, on the side the chain runs: right on the top rows, left on the bottom row
for i, (key, eye, ent, name, trophy, extra, x, y) in enumerate(BOSS):
    qs.append(Q(f"boss.{key}.eye", f"item:{eye}", f"{name}: the Eye", "Craft in a Mechanical Crafter, then throw it to find the structure.\n" + f"@card:{eye}",
                (["g.intro"] if i == 0 else []) + extra, x, y, xp=150))
    qs.append(Q(f"boss.{key}.kill", f"kill:{ent}", f"Defeat {name}", trophy, f"boss.{key}.eye", x + (2 if y < 1 else -2), y, size=1.25, xp=500))
qs.append(Q("boss.deadking", "kill:irons_spellbooks:dead_king", "Defeat the Dead King", "Guardian of the Catacombs, with 1000 health. Come after Scylla. Drops the Blood Staff and Necronomicon.",
            ["m.book", "boss.storm.kill"], 15, -4, size=1.25, sub="Iron's Spells", xp=450))
qs.append(Q("boss.firelord", "kill:irons_spellbooks:fire_boss", "Defeat the Tyros Fire Lord", "A spell-casting fire boss with 1000 health. Come after Ignis and Scylla; Ignitium armor helps. Drops the &6Divine Soulshard&r needed for Convergence.",
            ["m.anvil", "boss.storm.kill"], 15, 0, size=1.25, sub="Iron's Spells", xp=450))
qs.append(Q("boss.necro", "kill:irons_spellbooks:necromancer", "Necromancer", "Roams near the Dead King's lands. Drops arcane salvage.", "boss.deadking", 17, -4, opt=True))
qs.append(Q("boss.cryo", "kill:irons_spellbooks:cryomancer", "Cryomancer", "A frost mage in snowy fortresses; good for Ice focus.", "boss.firelord", 17, 0, opt=True))
chapter("gauntlet", "&cVI · The Boss Gauntlet", "cataclysm:flame_eye", "main", "L_Ender's Cataclysm + Iron's bosses", qs, xp=150,
        accent=(220, 80, 60), icons=["cataclysm:flame_eye", "cataclysm:void_eye"])

# ================================================================== VII CONVERGENCE
TROPHIES = ["cataclysm:ancient_metal_ingot", "cataclysm:ignitium_ingot", "cataclysm:witherite_ingot", "cataclysm:cursium_ingot",
            "cataclysm:black_steel_ingot", "cataclysm:essence_of_the_storm", "cataclysm:abyssal_egg", "cataclysm:gauntlet_of_guard",
            "cataclysm:monstrous_horn", "cataclysm:void_core", "irons_spellbooks:divine_soulshard"]
# who drops it; Black Steel (Draugr) and the Void Core (Ender Golems) come from ordinary mobs
SLAYER = {"ancient_metal_ingot": "boss.desert.kill", "ignitium_ingot": "boss.flame.kill", "witherite_ingot": "boss.mech.kill",
          "cursium_ingot": "boss.cursed.kill", "essence_of_the_storm": "boss.storm.kill", "abyssal_egg": "boss.abyss.kill",
          "gauntlet_of_guard": "boss.void.kill", "monstrous_horn": "boss.monstrous.kill", "divine_soulshard": "boss.firelord"}
art.strip("st_cake", "Capstone ingredients", [("cataclysm:void_core", "Trophies"), ("ec_ad:raptor_talon", "Fossils"), ("irons_spellbooks:upgrade_orb", "Orb"),
          ("irons_spellbooks:energized_core", "Core"), ("createaddition:electrum_ingot", "Electrum"), ("aeronautics:levitite", "Levitite"), ("create:creative_blaze_cake", "Cake")])
qs = [Q("c.trophy." + t.split(":")[1], f"item:{t}", None, "One of the Creative Blaze Cake's trophies.", SLAYER.get(t.split(":")[1], "g.intro"), -3.6 + (i % 6) * 1.5, -3.5 + (i // 6) * 1.5, size=0.75, xp=60,
        sh="hexagon", hide=True) for i, t in enumerate(TROPHIES)]
qs += [
    Q("c.cake", "item:create:creative_blaze_cake", None, "The pack's capstone, built in a 5x5 Mechanical Crafter grid from every boss trophy, five fossil drops, an upgrade orb, an energized core, electrum, levitite, "
      "a gyroscopic mechanism, precision mechanisms, a wolfram block and a blaze cake.\n@img:st_cake\n---\n@card:convergence:mechanical_crafting/creative_blaze_cake\nEach Creative item below consumes one cake.",
      ["c.trophy." + t.split(":")[1] for t in TROPHIES] + ["e.electrum", "k.levitite", "m.orb"], 0, 0.5, size=2.5, sub="Convergence", xp=3000, hide=True),
    Q("c.motor", "item:create:creative_motor", None, "Infinite rotation.\n@recipe:create:creative_motor", "c.cake", 3.5, -1.5, size=1.25, xp=600),
    Q("c.energy", "item:createaddition:creative_energy", None, "Infinite FE.", "c.cake", 3.5, 1.5, size=1.25, xp=600),
    Q("c.tank", "item:create:creative_fluid_tank", None, "Infinite fluid of your choice.", "c.cake", -3.5, 2.5, size=1.25, xp=600),
    Q("c.crate", "item:create:creative_crate", None, "Infinite items for schematicannons.", "c.cake", -3.5, 4.5, size=1.25, xp=600),
    Q("c.done", "check", "Convergence", "You have unified machine, magic and monster. The world is yours to build in; keep exploring the guides for everything you skipped.",
      ["c.motor", "c.energy", "c.tank", "c.crate"], 3.5, 3.5, size=1.5, sh="gear", icon="create:creative_blaze_cake", xp=1000, sub="Pack complete"),
]
chapter("convergence", "&6VII · Convergence", "create:creative_blaze_cake", "main", "The capstone", qs, xp=300,
        accent=art.BRASS_L, icons=["create:creative_blaze_cake", "create:creative_motor"])
