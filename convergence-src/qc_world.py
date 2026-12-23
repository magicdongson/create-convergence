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
    Q("l.canteen", "item:" + LSO + "canteen", None, "A reusable bottle: right-click water to fill. Purify it with a Water Purifier or boil it.", "l.intro", 2, -2),
    Q("l.large", "item:" + LSO + "large_canteen", None, "Holds more sips. Great for long expeditions.", "l.canteen", 4, -2, opt=True),
    Q("l.purifier", "item:" + LSO + "water_purifier", None, "Cleans water: right-click a source with a purifier built in.", "l.canteen", 4, -3.5),
    Q("l.purified", "item:" + LSO + "purified_water_bottle", None, "In Create, three bottles and 750 mB of water in a heated basin give purified water.\n@card:convergence:mixing/purified_water_bottle\n@img:st_water",
      ["l.purifier", "b.basin"], 6, -3.5, size=1.25, sh="hexagon", xp=40),
    Q("l.juice", "item:" + LSO + "apple_juice", None, "Create's press and mixer make juices (apple, carrot, beetroot, melon, berries, pumpkin). Each hydrates and is a fun buff.", "l.purified", 8, -3.5, opt=True),
    Q("l.thermo", "item:" + LSO + "thermometer", None, "Shows your temperature and the world's. Read it before you choose armour. Machines count: lit engines, blaze burners, stoves and nitor warm the air, soul braziers cool it, and robes and fossil armor insulate you.", "l.intro", 2, 0),
    Q("l.snow", "item:" + LSO + "snow_chestplate", "Snow gear", "Insulated clothing for the cold. Parts: helmet, chestplate, leggings, boots.", "l.thermo", 4, 0),
    Q("l.desert", "item:" + LSO + "desert_chestplate", "Desert gear", "Light clothing for the heat.", "l.thermo", 4, 1.5),
    Q("l.sew", "item:" + LSO + "sewing_table", None, "Add coats to your armour: cooling, heating and thermal.", ["l.snow", "l.desert"], 6, 0.7, size=1.25, xp=40),
    Q("l.coat", "item:" + LSO + "thermal_coat_1", None, "Thermal coats protect against both extremes; a coat goes on at the Sewing Table.", "l.sew", 8, 0.7),
    Q("l.heater", "item:" + LSO + "heater", None, "A block that warms the air around it (&6Create can power it&r by feeding fuel).", "l.thermo", 2, 2),
    Q("l.cooler", "item:" + LSO + "cooler", None, "Cools a room; useful for deserts and the Nether.", "l.heater", 4, 3),
    Q("l.ring", "item:" + LSO + "thermal_resistance_ring", None, "A ring that resists both heat and cold. Curios slot.", ["l.coat", "l.string"], 10, 0.7, opt=True),
    Q("l.string", "item:" + LSO + "warm_string", None, "Crafting string for coats: warm or cold.", "l.sew", 8, 2.2, opt=True),
    Q("l.aid", "item:" + LSO + "first_aid_supplies", None, "The first of the injury items: plasters, bandages, tonics, medkits and morphine.", "l.intro", 0, -2.5),
    Q("l.bandage", "item:" + LSO + "bandage", None, "Stops bleeding from wounds on your limbs.", "l.herbs", 0, -4),
    Q("l.medkit", "item:" + LSO + "medkit", None, "Mends severe injuries.", "l.bandage", 0, -5.5, opt=True),
    Q("l.herbs", "item:" + LSO + "healing_herbs", None, "A plant for healing, found in meadows.", "l.aid", -2, -2.5),
    Q("l.heart", "item:" + LSO + "heart_container", None, "Increases your max health.", "l.medkit", -2, -5.5, size=1.25, sh="hexagon", xp=80),
    Q("l.sun", "item:" + LSO + "sun_fern_seeds", None, "Sun ferns grow in hot places and ice ferns in the cold; both make potions.", "l.herbs", -4, -2.5, opt=True),
    Q("l.cal", "item:sereneseasons:calendar", "Season calendar", "Shows the date and the season. Crops slow down or stop out of season, unless you keep them warm in a glass greenhouse with a Greenhouse Radiator. The cold is hard on you too.", "l.intro", -2, 0, size=1.25, xp=30),
    Q("l.sensor", "item:sereneseasons:season_sensor", None, "Redstone output by season: automate greenhouses and heaters.", "l.cal", -4, 0, opt=True),
    Q("l.cal2", "item:" + LSO + "seasonal_calendar", None, "A calendar item for your bag.", "l.cal", -4, 1.5, opt=True),
    Q("l.chalice", "item:" + LSO + "nether_chalice", None, "Collects steam and heat from the Nether: needed in the Nether.", "l.coat", 10, -1.5, opt=True),
], xp=30, accent=GRN, icons=[LSO + "canteen", LSO + "thermometer"])

# ================================================================== BACKPACKS
art.strip("st_pack", "Backpack family", [
    ("backpacked:backpack", "Backpack"), ("backpacked:oak_backpack_shelf", "Shelf"), ("backpacked:unlock_token", "Skins"),
    ("create:iron_sheet", "Iron sheet")], (190, 130, 70))
chapter("packs", "&6Backpacks", "backpacked:backpack", "world", "Backpacked + Augmented, Shells, World of Color, Wet Backpacks", [
    Q("p.pack", "item:backpacked:backpack", None, "Your portable storage. In this pack it is built from &6iron sheets&r, so it needs a Mechanical Press.\n@recipe:backpacked:backpack\n@img:st_pack",
      "a.sheet", 0, 0, size=1.5, sh="gear", xp=50),
    Q("p.shelf", "item:backpacked:oak_backpack_shelf", None, "Display a backpack on a shelf. Any wood.", "p.pack", 2, -1.5),
    Q("p.dock", "item:backpacked:backpack_dock", None, "Plug a backpack into a block to access it with hoppers or machines.", "p.shelf", 4, -1.5, opt=True),
    Q("p.token", "item:backpacked:unlock_token", None, "Opens one more slot in a backpack without spending levels. Found as treasure, not crafted.", "p.pack", 2, 1.5, sh="hexagon"),
    Q("p.skins", "check", "Challenges", "Each skin (Classic, Standard, Vintage, Bamboo Basket, Cardboard Box, Cogwheel, Honey Jar, Mini Chest, Rocket, Sheep Plush, Turtle Shell and more) is unlocked by a challenge, not a token: "
      "walk far, travel, craft, mine. Check the Customise tab of the backpack screen.", "p.token", 4, 1.5, icon="backpacked:unlock_token", xp=30),
    Q("p.augment", "check", "Augmented Backpacks", "Augment slots add abilities to your pack: crafting from stored items, auto-feed and more. See &7config/backpacked.augments.toml&r. "
      "A crafting augment lets you craft from items in the bag directly.", "p.pack", 0, 2, icon="minecraft:crafting_table", xp=30),
    Q("p.woc", "check", "World of Color", "Colourful skins for every dye. Unlock them in the usual way. Tip: the &7null&r skin is a plain white base.", "p.skins", 6, 1.5, icon="minecraft:red_dye", opt=True),
    Q("p.shells", "check", "Backpacked Shells", "Add-on skins: Nautilus and Snail. They need extra challenges, like sea travel or exploring.", "p.skins", 6, 3, icon="minecraft:nautilus_shell", opt=True),
    Q("p.wet", "check", "Wet Backpacks", "Fisherman, Explorer and Pirate King packs. The Explorer unlock needs 300,000 blocks of walking (fixed in this pack).", "p.skins", 4, 3, icon="minecraft:fishing_rod", opt=True),
    Q("p.vault", "item:create:item_vault", None, "Backpacks are for carrying; a vault and Brass Terminal are for storing.", "p.pack", -2, 0, opt=True),
    Q("p.tip", "check", "Pickpockets", "Other players can steal from your pack unless you lock it. Configure pickpocketing in &7backpacked.pickpocketing.toml&r. "
      "A wandering trader sells rare skins too.", "p.pack", -2, 2, icon="minecraft:emerald", opt=True),
], xp=30, accent=(190, 130, 70), icons=["backpacked:backpack", "backpacked:oak_backpack_shelf"])

# ================================================================== FOSSILS & BEASTS
art.strip("st_fossil", "Fossil drops", [
    ("ec_ad:amber", "Amber"), ("ec_ad:mossy_claw", "Mossy claw"), ("ec_ad:coral_rib", "Coral rib"), ("ec_ad:obsidian_horn", "Obsidian horn"),
    ("ec_ad:raptor_talon", "Raptor talon"), ("ec_ad:chorus_fossil", "Chorus fossil")], (200, 160, 90))
art.strip("st_armor", "Fossil armor", [
    ("subterrous:wolfram_chestplate", "Wolfram piece"), ("ec_ad:lush_core", "8 drops"), ("ec_ad:lushsaur_chestplate", "Fossil piece")], (200, 160, 90))
chapter("fossils", "&eFossils & Beasts", "ec_ad:amber", "world", "Archie's Dinosaurs + Ancient Beasts", [
    Q("f.amber", "item:ec_ad:amber", None, "Amber ore generates in badlands and near desert ruined portals. Used in &6Levitite&r, the &cDesert Eye&r and all fossil totems.\n@img:st_fossil",
      "w.archie", 0, 0, size=1.25, sh="hexagon", sub="Fossil resin", xp=50),
    Q("f.claw", "item:ec_ad:mossy_claw", None, "Jungle: Therimoss. A nature focus; Theri-claw weapons.", "f.amber", 2, -4.5),
    Q("f.core", "item:ec_ad:lush_core", None, "Lush Caves: Lushsaur. Nature focus and the &aNature orb&r trophy.", "f.amber", 2, -3),
    Q("f.coral", "item:ec_ad:coral_rib", None, "Warm Ocean: Coralosaur. Abyss and Storm Eyes.", "f.amber", 2, -1.5),
    Q("f.horn", "item:ec_ad:obsidian_horn", None, "Nether: Obsidiceratops. Flame and Monstrous Eyes.", "f.amber", 2, 0, xp=60),
    Q("f.talon", "item:ec_ad:raptor_talon", None, "Deep Dark: Sculkraptor. Blood focus; the Cursed Eye.", "f.amber", 2, 1.5, xp=60),
    Q("f.toxin", "item:ec_ad:sculk_toxin", None, "Deep Dark: Sculksaur. Eldritch focus.", "f.talon", 4, 1.5),
    Q("f.chorus", "item:ec_ad:chorus_fossil", None, "The End: Chorusoatl. Ender focus; the Void Eye.", "f.amber", 2, 3, xp=80),
    Q("f.guidebook", "item:ec_ad:guidebook", "Dinosaur Guidebook", "Archie trades it for a book: all species, drops and habitats.", "f.amber", 0, 2),
    Q("f.wolfarmor", "item:subterrous:wolfram_chestplate", "Wolfram Armor", "As strong as netherite, and each piece takes Precision Mechanisms. Every fossil armor piece is crafted around the matching &bwolfram&r piece.\n@img:st_armor", ["a.wolfram", "b.precision"], 4, -1.5),
    Q("f.armor", "item:ec_ad:lushsaur_chestplate", "Fossil Armor", "Ring a wolfram piece with the dinosaur's drop. Each set has its own ability.\n@recipe:ec_ad:lushsaur_chestplate",
      ["f.wolfarmor", "f.core"], 6, -1.5, size=1.25, sub="Wolfram, upgraded", xp=100),
    Q("f.coralarmor", "item:ec_ad:coralosaur_chestplate", None, "Breathe underwater and swim fast.", ["f.wolfarmor", "f.coral"], 6, 0, opt=True),
    Q("f.obsarmor", "item:ec_ad:obsidiceratops_chestplate", None, "Fire immunity for the Nether.", ["f.wolfarmor", "f.horn"], 6, 1.5, opt=True),
    Q("f.sculkarmor", "item:ec_ad:sculksaur_chestplate", None, "Silent steps and sculk sense.", ["f.wolfarmor", "f.toxin"], 6, 3, opt=True),
    Q("f.chorusarmor", "item:ec_ad:chorusoatl_chestplate", None, "Ender-light armour for aerial chases.", ["f.wolfarmor", "f.chorus"], 6, 4.5, opt=True),
    Q("f.therimossarmor", "item:ec_ad:therimoss_chestplate", None, "Jungle-hardened armour.", ["f.wolfarmor", "f.claw"], 6, -3, opt=True),
    Q("f.lushmace", "item:ec_ad:lush_mace", None, "A lushsaur weapon.", "f.core", 4, -3, opt=True),
    Q("f.ribbow", "item:ec_ad:rib_bow", None, "A bow of coral.", ["f.coral", "f.talon"], 4, -0.2, opt=True),
    Q("f.totem", "item:ec_ad:lush_totem", None, "Totems mark habitat and summon a dino egg: use the guidebook.", "f.core", -2, 0, opt=True),
    Q("f.archie", "kill:ec_ad:lushsaur", None, "Lushsaur: tough but yields good cores.", "f.core", 0, -3, opt=True),
    Q("f.glider", "item:wan_ancient_beasts:hang_glider", None, "Ancient Beasts: early flight before airships.", "f.amber", -2, 2),
    Q("f.toxl", "kill:wan_ancient_beasts:toxlacanth", "Toxlacanth", "An ancient fish of rivers and caves. Cooks into food.", "f.amber", -2, -2),
    Q("f.crusher", "kill:wan_ancient_beasts:crusher", None, "Armored tank of the ancient beasts. Drops spikes.", "f.glider", -4, 2, opt=True),
    Q("f.meat", "item:wan_ancient_beasts:cooked_ancient_meat", None, "Cook raw ancient meat: a hearty meal.", "f.crusher", -6, 2, opt=True),
    Q("f.shield", "item:wan_ancient_beasts:reinforced_shield", None, "A reinforced shield.", "f.crusher", -4, 3.5, opt=True),
], xp=40, accent=(200, 160, 90), icons=["ec_ad:amber", "ec_ad:lush_core"])

# ================================================================== CATACLYSM SPOILS
chapter("spoils", "&cCataclysm Spoils", "cataclysm:ignitium_ingot", "world", "What the bosses leave behind", [
    Q("x.intro", "check", "Boss loot", "The Gauntlet gives you the eyes; this chapter is the gear. Ignitium, Cursium, Witherite and more: all meaningful upgrades. Many ingots are also Creative Blaze Cake trophies.",
      "g.intro", 0, 0, size=1.25, icon="cataclysm:ignitium_ingot", xp=30),
    Q("x.ancient", "item:cataclysm:ancient_metal_ingot", None, "From the Ancient Remnant. Gives the Cooldown orb path.", "boss.desert.kill", 2, -2),
    Q("x.black", "item:cataclysm:black_steel_ingot", None, "Draugr in the Frosted Prison. Ice orb, unless you bring a Frozen Rune.", "x.intro", 2, 0),
    Q("x.witherite", "item:cataclysm:witherite_ingot", None, "Dropped by the Harbinger.", "boss.mech.kill", 2, 2),
    Q("x.cursium", "item:cataclysm:cursium_ingot", None, "From Maledictus.", "boss.cursed.kill", 4, -2),
    Q("x.ignitium", "item:cataclysm:ignitium_ingot", None, "From Ignis.", "boss.flame.kill", 4, 0),
    Q("x.forge", "item:cataclysm:infernal_forge", None, "Upgrade gear with boss materials: the end of the Netherite Monstrosity.", "boss.monstrous.kill", 4, 2),
    Q("x.helm", "item:cataclysm:ignitium_chestplate", "Ignitium armor", "Fireproof and fierce. An elytra variant exists, made from the chestplate.", "x.ignitium", 6, 0, size=1.25, xp=70),
    Q("x.elytra", "item:cataclysm:ignitium_elytra_chestplate", None, "A chestplate with gliding wings.", "x.helm", 8, 0, opt=True),
    Q("x.cursed", "item:cataclysm:cursium_chestplate", "Cursium armor", "Blood-themed, heavy.", "x.cursium", 6, -2, opt=True),
    Q("x.bulwark", "item:cataclysm:bulwark_of_the_flame", None, "A shield from Ignis.", "x.ignitium", 8, -2, opt=True),
    Q("x.gauntlet", "item:cataclysm:gauntlet_of_guard", None, "From the Ender Guardian: a grip that lets you launch enemies.", "boss.void.kill", 6, 2),
    Q("x.annihilator", "item:cataclysm:the_annihilator", None, "A cannon weapon.", "x.witherite", 6, 4, opt=True),
    Q("x.incinerator", "item:cataclysm:the_incinerator", None, "A flame spear from Ignis.", "x.ignitium", 8, 2, opt=True),
    Q("x.tidal", "item:cataclysm:abyssal_egg", None, "Leviathan loot.", "boss.abyss.kill", 2, -4, sh="hexagon"),
    Q("x.crab", "kill:cataclysm:amethyst_crab", None, "Guards amethyst shelves. Meat for Lender's Delight.", "x.intro", -2, 0, opt=True),
    Q("x.golem", "kill:cataclysm:ender_golem", None, "Ruined Citadel guardians. Drop the Void Core.", "boss.void.kill", 8, 4, opt=True),
    Q("x.kobo", "kill:cataclysm:koboleton", None, "Bone skeletons in the desert: Evocation focus.", "x.intro", -2, 2, opt=True),
    Q("x.coral", "kill:cataclysm:coral_golem", None, "Sunken ruins: a heavy crystal golem.", "x.intro", -2, -2, opt=True),
], xp=40, accent=(220, 80, 60), icons=["cataclysm:ignitium_ingot", "cataclysm:cursium_ingot"])

# ================================================================== UNDERGROUND
chapter("under", "&bThe Underground", "subterrous:wolfram_ingot", "world", "Subterrous: caves, wolfram, citrine", [
    Q("u.raw", "item:subterrous:raw_wolfram", None, "Crushing Wheels turn 1 raw wolfram into &a12 to 18 nuggets&r (about 1.67 ingots). Ores crush into extra raw wolfram.\n@card:convergence:crushing/raw_wolfram",
      "a.wolfram", 0, 0, size=1.25, sh="hexagon", xp=30),
    Q("u.nugget", "item:subterrous:wolfram_nugget", None, "Precision Mechanism pins.", "u.raw", 2, -1.5),
    Q("u.tools", "item:subterrous:wolfram_pickaxe", "Wolfram Tools", "As strong as netherite. Made in a Mechanical Crafter, with a Precision Mechanism in each.", ["u.raw", "b.precision"], 2, 1.5),
    Q("u.rod", "item:subterrous:wolfram_rod", None, "Rolled in the Rolling Mill: Alternator and Motor cores.\n@card:convergence:rolling/wolfram_rod", "u.nugget", 4, -1.5),
    Q("u.spark", "item:subterrous:sparkgel", None, "Counts as a &elightning focus&r: Energized Cores and lightning runes.", "u.raw", 0, 3, sub="Sparkslime"),
    Q("u.sparkslime", "kill:subterrous:sparkslime", None, "Glowing slimes in the deeps.", "u.spark", 0, 5, opt=True),
    Q("u.citrine", "item:subterrous:citrine_shard", None, "Glowing crystal for torches and lenses.", "u.raw", 0, -3),
    Q("u.torch", "item:subterrous:citrine_torch", None, "A warm lantern light.", "u.citrine", 2, -3, opt=True),
    Q("u.arkose", "item:subterrous:arkose", None, "New rock layers decorate the caves: arkose, gabbro, dacite and marlstone.", "u.raw", 4, 1.5, opt=True),
    Q("u.bulwark", "kill:subterrous:bulwark", None, "A guard of the deep ruins.", "u.arkose", 6, 1.5, opt=True),
    Q("u.miasmer", "kill:subterrous:miasmer", None, "A gas-hurling cave monster.", "u.arkose", 6, 3, opt=True),
    Q("u.warden", "kill:minecraft:warden", None, "Sleeps under the Deep Dark's ancient cities. It hits for 30: sneak past, or bring your best armor.", "u.raw", -2, 1.5, opt=True, xp=150),
    Q("u.node", "item:subterrous:gray_inventory_node", None, "Subterrous inventory nodes: colourful pass-through storage.", "u.arkose", 4, 3, opt=True),
], xp=25, accent=art.ANDES, icons=["subterrous:wolfram_ingot", "subterrous:sparkgel"])

# ================================================================== WILDS
chapter("wilds", "&2The Wilds", "natures_spirit:coconut", "world", "Nature's Spirit, Tectonic terrain, horses, titles", [
    Q("n.intro", "check", "Exploring", "Terrain is shaped by &aTectonic&r: bigger oceans, continents and mountains. Nature's Spirit adds many biomes and plants. Travelers Titles pops up the biome name; "
      "Voxy and Voxy World Gen let you see far. Pack a canteen and a calendar.", "w.world", 0, 0, size=1.5, sh="gear", icon="minecraft:compass", xp=30),
    Q("n.coconut", "item:natures_spirit:coconut", None, "Tropical food and decoration. A coconut tree grows on warm beaches. Halves and &2olives&r can be pressed for oil, in a basin or in the Industrial Squeezer.", "n.intro", 2, -1.5),
    Q("n.cattail", "item:natures_spirit:cattail", None, "Grows near water; food and thatch.", "n.intro", 2, 0),
    Q("n.fern", "item:natures_spirit:flaxen_fern", None, "One of many ferns and flowers; collect them for colourful gardens.", "n.intro", 2, 1.5),
    Q("n.hibiscus", "item:natures_spirit:hibiscus", None, "A tropical bloom. Compost, dye or decorate.", "n.fern", 4, 1.5, opt=True),
    Q("n.lantern", "item:natures_spirit:blue_paper_lantern", None, "Paper lanterns in every colour. Light up a village path.", "n.hibiscus", 6, 1.5, opt=True),
    Q("n.chert", "item:natures_spirit:chert", None, "New stone and clay types: chert, kaolin, travertine.", "n.cattail", 4, 0),
    Q("n.thatch", "item:natures_spirit:coconut_thatch", None, "Thatch roofs; a warm, rustic style.", "n.chert", 6, 0, opt=True),
    Q("n.cheese", "item:natures_spirit:cheese_bucket", "Cheese", "Ferment milk into cheese in a cauldron, then scoop it out with a bucket.", "n.coconut", 4, -1.5, opt=True),
    Q("n.horse", "item:icys-better-horses:upgraded_saddle", "Better Horses", "Upgrade your mount: saddle, hooves, medkit, stabiliser, cart gear. Fast, but they do need food and care. The tack uses rolled &7steel&r and copper.", "n.intro", 0, 3, xp=30),
    Q("n.hearth", "check", "Hearthlight", "A horse lantern for night riding.", "n.horse", 2, 3, icon="minecraft:lantern", opt=True),
    Q("n.cart", "item:icys-better-horses:horse_cart_gear", None, "Pull a cart behind your horse. The frame and the wheels are &6treated wood&r from Immersive Engineering.", "n.horse", 2, 4.5, opt=True),
    Q("n.elder", "kill:minecraft:elder_guardian", None, "Three guard each ocean monument. They tire you with Mining Fatigue: bring milk.", "n.intro", -2, 2, opt=True, xp=100),
    Q("n.tree", "item:minecraft:iron_axe", "TreeChop", "Chop a log and the whole tree falls (sneak to chop one log). Great for big redwoods.", "n.intro", -2, 0, opt=True),
    Q("n.titles", "check", "Biome titles", "A title appears when you enter a new biome. Collect them all; the start of an exploration list.", "n.intro", -2, -2, icon="minecraft:map", opt=True),
], xp=25, accent=(90, 170, 90), icons=["natures_spirit:coconut", "minecraft:compass"])

# ================================================================== KITCHEN
art.strip("st_kitchen", "Kitchen family", [
    ("kaleidoscope_cookery:stockpot", "Kaleidoscope"), ("oceansdelight:guardian_soup", "Ocean's"), ("mynethersdelight:nether_stove", "My Nether's"),
    ("ends_delight:chorus_fruit_milk_tea", "End's"), ("lendersdelight:ignitium_knife", "Lender's")], (230, 150, 70))
chapter("kitchen", "&6Kitchen & Farm", "kaleidoscope_cookery:stockpot", "world", "One kitchen: Kaleidoscope + the Delight dishes", [
    Q("x.board", "item:kaleidoscope_cookery:chopping_board", None, "This pack has &6one kitchen&r: Kaleidoscope Cookery. Farmer's Delight and its add-ons keep their dishes, "
      "but their cutting board, pot, skillet and stoves are retired. Their knife recipes run on this &6Chopping Board&r.\n@img:st_kitchen", "w.flavor", 0, 0, xp=25),
    Q("x.knife", "item:kaleidoscope_cookery:iron_kitchen_knife", None, "Cuts on the Chopping Board. Flint, wolfram and the add-on knives work on the board too.", "x.board", 2, -1.5),
    Q("x.stove", "item:kaleidoscope_cookery:stove", None, "Heats the wok, stockpot, steamer and teapot. A campfire or a Blaze Burner under them works too.", "x.board", 2, 1.5),
    Q("x.skillet", "item:kaleidoscope_cookery:pot", "Wok Meals", "Farmer's Delight's fried and plated pot meals (fried rice, pasta, ratatouille...) now cook in the &6wok&r. "
      "Hover over a dish in EMI to see its recipe.", "x.stove", 4, 3),
    Q("x.pot", "item:kaleidoscope_cookery:stockpot", None, "Hearty meals with long-lasting buffs: every soup, stew and drink of Farmer's Delight and its add-ons cooks in the "
      "&6Stockpot&r. Fill it with water, add the ingredients, put the lid on.", "x.stove", 4, 1.5, size=1.25, xp=30),
    Q("x.rice", "item:kaleidoscope_cookery:rice_panicle", None, "One crop of each kind, Kaleidoscope's: rice, lettuce (Farmer's cabbage), tomato and chili. "
      "Wear a straw hat while breaking grass to find the seeds. Onions stay Farmer's Delight's.", "x.board", 0, -2),
    Q("x.tomato", "item:kaleidoscope_cookery:tomato", None, "One tomato for every recipe of every kitchen.", "x.rice", 0, -3.5),
    Q("x.rich", "item:farmersdelight:rich_soil", None, "Lets crops grow better. Made of organic compost.", "x.rice", -2, -2),
    Q("x.basket", "item:farmersdelight:bamboo_basket", None, "Collect harvested items. Hang from a belt line.", "x.rich", -2, -3.5, opt=True),
    Q("x.stew", "item:farmersdelight:beef_stew", None, "A classic meal: beef, carrot and potato in the stockpot.", "x.pot", 6, 0.5),
    Q("x.soup", "item:farmersdelight:vegetable_soup", None, "Hydrates a little in LSO: soups count as a drink.", "x.pot", 6, 2.5),
    Q("x.tea", "item:create:builders_tea", None, "Create's tea: a strong drink in LSO.", "x.pot", 6, 4, opt=True),
    Q("x.pie", "item:farmersdelight:apple_pie", None, "A baked dessert. Place it and cut slices with a knife.", "x.stew", 8, 0.5, opt=True),
    Q("x.slicer", "item:sliceanddice:slicer", None, "The Slicer ran Farmer's Delight's board recipes, which have moved to Kaleidoscope's board, so it has little left to cut. "
      "Its Sprinkler is still the way to water a Create farm.", ["x.board", "a.wheel"], 2, -3.5, xp=40, sub="Slice & Dice"),
    Q("x.sprinkler", "item:sliceanddice:sprinkler", None, "Sprays fertiliser: grow a farm with Create.", "x.slicer", 4, -3.5),
    Q("x.fert", "item:sliceanddice:fertilizer_bucket", None, "Feed the sprinkler.", "x.sprinkler", 6, -3.5, opt=True),
    Q("x.ocean", "item:oceansdelight:guardian_soup", None, "Seafood from the deep: guardians, fugu and squid.", ["x.pot", "x.tomato"], 8, 2.5, sub="Ocean's Delight"),
    Q("x.squid", "item:oceansdelight:squid_rings", None, "A fine fried snack.", "x.ocean", 10, 2.5, opt=True),
    Q("x.fugu", "item:oceansdelight:fugu_roll", None, "Fugu: prepare carefully.", "x.ocean", 10, 4, opt=True),
    Q("x.nether", "item:mynethersdelight:hoglin_loin", None, "Nether recipes: hoglin, strider, ghast, glow berries. They cook in the stockpot and wok like the rest.", "x.pot", 8, 4.5, sub="My Nether's Delight"),
    Q("x.pepper", "item:mynethersdelight:bullet_pepper", None, "A spicy crop for Nether stews.", "x.nether", 10, 5.5, opt=True),
    Q("x.hoglin", "item:mynethersdelight:roast_stuffed_hoglin", None, "A feast dish.", "x.nether", 12, 4.5, opt=True),
    Q("x.end", "item:ends_delight:chorus_fruit_milk_tea", None, "Chorus tea; a hydrating end-game drink.", "x.pot", 8, -1.5, sub="End's Delight"),
    Q("x.dragon", "item:ends_delight:dragon_leg", None, "A prize cut from the dragon.", "x.end", 10, -1.5, opt=True),
    Q("x.shulker", "item:ends_delight:shulker_meat", None, "Cook shulker slices.", "x.end", 10, 0, opt=True),
    Q("x.arm", "item:create:mechanical_arm", "Kitchens on Contraptions", "&6Kaleidoscope Contraption&r keeps the wok, stockpot, steamer, stove, chopping board, "
      "tables and seats working on moving Create contraptions: cook on a train. A Blaze Burner heats Kaleidoscope's cooking blocks.",
      ["x.slicer", "x.pot"], 2, -5, size=1.25, xp=80, sub="Kaleidoscope Contraption"),
    Q("x.saw", "item:create:mechanical_saw", "Saw and Deployer cutting", "A Mechanical Saw strips logs and gives &6Tree Bark&r. A Deployer holding a knife makes the "
      "Farmer's Delight cuts the board gives to Kaleidoscope: minced beef, cod and salmon slices.", "x.arm", 4, -5, opt=True),
    Q("x.roost", "item:create_integrated_farming:roost", None, "Right-click a chicken with an empty roost to catch it. It lays eggs on its own, and faster when fed: use seeds, or pipe &6plant oil&r in with a Spout. Funnels and arms work on it.",
      "x.board", -2, -3.5, xp=40, sub="Create: Integrated Farming"),
    Q("x.net", "item:create_integrated_farming:fishing_net", None, "Fasten nets to a moving contraption and drag them through water. They fish as they go: try one under a boat or on a slow bearing.",
      ["x.roost", "a.casing"], -4, -3.5, xp=50),
    Q("x.vacuum", "item:create_integrated_farming:vacuum_harvester", None, "Charges with rotation, then harvests every crop around it in one go. Faster shafts charge it faster, and it also works on contraptions.",
      ["x.roost", "b.casing"], -4, -5, size=1.25, xp=80),
    Q("x.lender", "item:lendersdelight:ignitium_knife", None, "Cataclysm boss meats become feasts.", ["x.pot", "boss.flame.kill"], 8, -3, sub="Lender's Delight", xp=100),
    Q("x.leviathan", "item:lendersdelight:cooked_leviathan", None, "A cooked boss fillet.", ["x.lender", "boss.abyss.kill"], 10, -3, opt=True),
    Q("x.maled", "item:lendersdelight:ender_blood_glazed_maledictus_heart", None, "A strange dish.", ["x.lender", "boss.cursed.kill"], 12, -3, opt=True),
], xp=25, accent=(230, 150, 70), icons=["kaleidoscope_cookery:stockpot", "sliceanddice:slicer"])

# ================================================================== UNDEAD
U = "undead_revamp2:"
art.strip("st_undead", "Undead tiers", [
    (U + "bostroxingot", "Bostrox"), (U + "bostroxsword", "Sword"), (U + "cloggerarmor_chestplate", "Clogger armor"),
    (U + "primodialarmour_chestplate", "Primordial")], (170, 190, 150))
chapter("undead", "&2The Undead", U + "bostroxingot", "world", "The Undead Revamped: new zombies and horrors", [
    Q("z.intro", "check", "A worse night", "The Undead Revamped replaces the plain zombie with many dangerous types: hunters, spitters, heavies, lurkers and larger horrors. Fight in a lit, closed base or on a bridge.\n@img:st_undead",
      "w.start", 0, 0, size=1.5, sh="gear", icon=U + "bostroxingot", xp=30),
    Q("z.hunter", "kill:undead_revamp2:thehunter", None, "A fast stalker that tracks you. Drops its eye.", "z.intro", 2, -2),
    Q("z.eye", "item:undead_revamp2:huntereye", None, "A trophy of the Hunter. Wash it with a fan for a spider eye and sometimes an ender pearl, or use it as an eldritch focus in Iron's.", "z.hunter", 4, -2, sh="hexagon"),
    Q("z.spitter", "kill:undead_revamp2:thespitter", None, "Spits acid: use a shield or stay back.", "z.intro", 2, 0),
    Q("z.acid", "item:undead_revamp2:acidsack", None, "An acid sack: ammo for bombs and brews. Fan-wash it into slime balls, or use it as a nature focus in Iron's.", "z.spitter", 4, 0, opt=True),
    Q("z.heavy", "kill:undead_revamp2:theheavy", None, "Armored brute that hits hard.", "z.intro", 2, 2),
    Q("z.tooth", "item:undead_revamp2:heavytooth", None, "Crafting material for the Tooth Mace.", "z.heavy", 4, 2, sh="hexagon"),
    Q("z.mace", "item:undead_revamp2:toothmace", None, "A heavy melee weapon.", "z.tooth", 6, 2),
    Q("z.lurker", "kill:undead_revamp2:thelurker", None, "Waits in the dark. Carry torches.", "z.intro", 0, 2.5),
    Q("z.smoker", "kill:undead_revamp2:thesmoker", None, "Clouds you in smoke. A bow is safer.", "z.intro", 0, -2.5),
    Q("z.smokebomb", "item:undead_revamp2:sleepingsmokebomb", None, "Throwable sleeping smoke.", ["z.smoker", "z.extract"], 0, -4, opt=True),
    Q("z.swarmer", "kill:undead_revamp2:theswarmer", None, "Spawns a swarm: fight in a corridor.", "z.hunter", 4, -3.5, opt=True),
    Q("z.pregnant", "kill:undead_revamp2:thepregnant", None, "Releases smaller horrors when it dies.", "z.spitter", 6, 0, opt=True),
    Q("z.dagger", "item:undead_revamp2:bonedagger", None, "A bone blade; the first weapon of the set.", "z.tooth", -2, 0),
    Q("z.ore", "item:undead_revamp2:rawbostrox", "Bostrox ore", "A new ore with its own metal, Bostrox: found in the deeps. Mining it drops &eRaw Bostrox&r.", "z.dagger", -4, 0, sh="hexagon"),
    Q("z.ingot", "item:undead_revamp2:bostroxingot", None, "Smelt raw Bostrox, or crush it in Create for a chance at a second ingot.\n@card:convergence:crushing/raw_bostrox", "z.ore", -4, -1.5, size=1.25),
    Q("z.sword", "item:undead_revamp2:bostroxsword", None, "A strong sword of Bostrox.", "z.ingot", -6, -1.5),
    Q("z.set", "item:undead_revamp2:bostroxset_chestplate", "Bostrox armor", "Heavy armor, but brittle: it wears out fast. Made in a Mechanical Crafter with a Precision Mechanism.", ["z.ingot", "b.precision"], -6, -3),
    Q("z.clogger", "kill:undead_revamp2:clogger", None, "Smaller armored undead.", "z.intro", -2, 2.5, opt=True),
    Q("z.carmor", "item:undead_revamp2:cloggerarmor_chestplate", None, "Upgrade netherite armor with a clogger template and a diamond.", "z.clogger", -4, 2.5, opt=True),
    Q("z.immortal", "kill:undead_revamp2:theimmortal", None, "A near-unkillable foe. Come prepared.", ["z.heavy", "z.hunter"], 6, 4, size=1.25, hvis=True, xp=250),
    Q("z.somno", "kill:undead_revamp2:thesomnolence", None, "A sleeping giant. Do not wake it unprepared.", "z.immortal", 8, 4, size=1.25, hvis=True, xp=250),
    Q("z.extract", "item:undead_revamp2:the_somnolenceextract", None, "A rare extract.", "z.somno", 10, 4, sh="hexagon"),
    Q("z.horrors", "kill:undead_revamp2:thehorrors", None, "A nightmare of many arms.", "z.somno", 8, 5.5, size=1.25, hvis=True, xp=250),
    Q("z.prim", "item:undead_revamp2:primodialarmour_chestplate", "Primordial armor", "The strongest set from the mod.", "z.horrors", 10, 5.5, size=1.25, sh="gear", xp=150),
    Q("z.chain", "item:undead_revamp2:chainsword", None, "A roaring weapon.", ["z.horrors", "z.tooth"], 8, 7, opt=True),
    Q("z.moon", "kill:undead_revamp2:the_moonflower", None, "A flower of the night.", "z.intro", 2, -4, opt=True),
    Q("z.wolf", "kill:undead_revamp2:thewolf", None, "A pack hunter.", "z.moon", 4, -4.7, opt=True),
    Q("z.bear", "kill:undead_revamp2:thebeartamer", None, "A tamer: and its bear.", "z.wolf", 6, -4.7, opt=True),
    Q("z.parts", "check", "Nothing is wasted", "Crush &7heavy teeth&r and &7clogger ribs&r into bone meal; sucker membranes wash into leather. Skulls, sacs and extracts also hold Thaumaturge aspects: scan them.\n@card:convergence:crushing/heavytooth",
      ["z.tooth", "a.crush"], 4, 5.5, icon="undead_revamp2:heavytooth", xp=40),
], xp=30, accent=(170, 190, 150), icons=[U + "bostroxingot", U + "bostroxsword"])
