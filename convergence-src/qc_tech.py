"""Tech group: Brass Terminal storage, Create extras, home & decor, skills."""
from quest_engine import *

BT = "brassterminal:"
art.strip("st_net", "Storage network", [
    ("create:item_vault", "Vaults / chests"), (BT + "storage_link", "Storage links"), (BT + "storage_terminal", "Terminal"),
    (BT + "crafting_terminal", "Crafting terminal")], (120, 180, 200))
art.strip("st_terminal", "Terminal recipe parts", [
    ("minecraft:diamond", "Diamonds"), ("create:precision_mechanism", "Precision"), ("create:item_vault", "Vault"),
    ("create:electron_tube", "Electron tube"), ("create:brass_casing", "Brass casing"), (BT + "storage_terminal", "Terminal")], (120, 180, 200))
chapter("storage", "&bBrass Terminal Storage", BT + "storage_terminal", "tech", "One screen for every chest (this pack's own mod)", [
    Q("t.intro", "check", "A better storage system", "Brass Terminal links vaults, chests, barrels and other containers into one network with a search screen, so you never dig through chests again.\n@img:st_net",
      "b.vault", 0, 0, size=1.5, sh="gear", icon=BT + "storage_terminal", xp=60),
    Q("t.link", "item:" + BT + "storage_link", None, "Connects containers into a network: 4 per craft from brass sheets and andesite casing. Place a link touching a container; links chain to each other like cables.\n@recipe:brassterminal:storage_link",
      ["t.intro", "b.sheet"], 2, -1.5, xp=60),
    Q("t.terminal", "item:" + BT + "storage_terminal", None, "The main screen. Search items by name, or type &7@mod&r to filter by mod. Sort by amount, name or mod; scroll; shift-click to store; a button stores everything from your inventory.\n"
      "@recipe:brassterminal:storage_terminal\n@img:st_terminal", ["t.link", "b.precision"], 4, -1.5, size=1.5, sh="gear", sub="Diamond tier", xp=200),
    Q("t.crafting", "item:" + BT + "crafting_terminal", None, "A terminal with a crafting grid: ingredients refill from the network. Needs a crafting table, mechanical crafter and diamonds as well.\n@recipe:brassterminal:crafting_terminal",
      ["t.terminal", "b.crafter"], 6, -1.5, size=1.25, xp=150),
    Q("t.tip1", "check", "What counts as storage", "The network reads any item-handler block that is not in the tag &7brassterminal:excluded&r (machines are excluded). Vaults and double chests are counted once.",
      "t.link", 2, 1.5, icon="minecraft:chest", xp=30),
    Q("t.tip2", "check", "Backpacks & the network", "Backpacks are not part of the network; use Store All to dump a full bag into the terminal when you return home.", "t.tip1", 4, 1.5, icon="backpacked:backpack", xp=10, opt=True),
    Q("t.chest", "item:minecraft:barrel", None, "A cheap tank-like storage: a perfect start for a network.", "t.link", 2, -3.2, opt=True),
    Q("t.vault", "item:create:item_vault", None, "Vaults are big and fast.", "t.link", 4, -3.2, opt=True),
    Q("t.pack", "item:create:packager", None, "Create's packages: send items to a frogport and track with a stock ticker. A great addition to terminal farms.", "t.terminal", 6, 0.5, opt=True),
    Q("t.frog", "item:create:package_frogport", None, "A frog that eats and sends packages.", "t.pack", 8, 0.5, opt=True),
    Q("t.ticker", "item:create:stock_ticker", None, "See and order the contents of an inventory.", "t.frog", 10, 0.5, opt=True),
], xp=40, accent=(120, 180, 200), icons=[BT + "storage_terminal", BT + "crafting_terminal"])

chapter("extras", "&3Create Extras", "create_connected:brass_gearbox", "tech", "Create: Connected, trains, packages, contraptions", [
    Q("v.intro", "check", "More ways to build", "Create gets many more parts through add-ons. Pick what helps you: trains for travel, contraptions for farms, packages for logistics.", "b.casing", 0, 0, size=1.25,
      icon="create:schematicannon", xp=30),
    Q("v.cart", "item:create:cart_assembler", None, "Moving contraptions on rails: farms, mining and mobs.", "v.intro", 2, -2),
    Q("v.bearing", "item:create:mechanical_bearing", None, "Rotate a structure: windmills, drills, crushers.", "v.intro", 2, 0),
    Q("v.piston", "item:create:mechanical_piston", None, "Slide a structure: elevators and gantries.", "v.bearing", 4, 0),
    Q("v.pulley", "item:create:rope_pulley", None, "Lower and raise structures on a rope.", "v.piston", 6, 0),
    Q("v.hose", "item:create:hose_pulley", None, "Infinite fluids from a pond or lava lake.", "v.pulley", 8, 0, opt=True),
    Q("v.glue", "item:create:super_glue", None, "Sticks blocks into contraptions.", "v.intro", 2, 2),
    Q("v.schem", "item:create:schematicannon", None, "Build from schematics. Needs gunpowder and a lot of materials, or a creative crate.", "v.glue", 4, 2, size=1.25, xp=80),
    Q("v.track", "item:create:track", None, "Trains! Build stations, signals and a train that rides your world.", "b.sturdy", 4, -3.5, hvis=True),
    Q("v.steam", "item:create:steam_engine", None, "Stress from a boiler of fluid tanks: hot, steady, compact. A boiler under pressure needs steel.", ["v.intro", "ie.steel"], 0, -2),
    Q("v.display", "item:create:display_link", None, "Shows text from machines, storages and calendars on a nixie board.", "v.intro", 0, 2, opt=True),
    Q("v.link", "item:create:redstone_link", None, "Wireless redstone. Plug in a linked controller for hand control.", "v.intro", -2, 0),
    Q("v.controller", "item:create:linked_controller", None, "A game pad for your machines: use buttons to drive contraptions.", "v.link", -4, 0, opt=True),
    Q("v.cannon", "item:create:potato_cannon", None, "Fires potatoes. And other things.", "v.intro", -2, 2, opt=True),
    Q("v.grip", "item:create:extendo_grip", None, "Reach farther: a fun mining aid.", "v.cannon", -4, 2, opt=True),
    Q("v.tank", "item:create:copper_backtank", None, "Air for diving gear and sprayers.", "v.link", -2, -2, opt=True),
    Q("v.clutch", "item:create_connected:centrifugal_clutch", "Create: Connected", "Add-on parts: centrifugal clutch, brake, crank wheel, cross connectors, brass gearbox, brass chute and copycats.", "v.piston", 4, -2),
    Q("v.trade", "item:trading_floor:trading_depot", "Create: Trading Floor", "Put it next to a villager and pick a trade. Belts bring the payment and carry off the goods. The villager still runs out of stock and has to rest.", ["v.clutch", "b.brass"], 10, -2, opt=True),
    Q("v.gearbox", "item:create_connected:brass_gearbox", None, "A brass gearbox with 3-way splits.", "v.clutch", 6, -2, opt=True),
    Q("v.brake", "item:create_connected:brake", None, "Slows the shaft to a stop when powered.", "v.clutch", 6, -3.5, opt=True),
    Q("v.crank", "item:create_connected:crank_wheel", None, "Hand-powered wheel with big torque.", "v.clutch", 8, -3.5, opt=True),
    Q("v.fanc", "item:create_connected:blue_fan_dyeing_catalyst", None, "Fans can dye items with a catalyst in the airstream.", "v.clutch", 8, -2, opt=True),
    Q("v.sail", "item:aeronauticswinds:cotton_sail", "Create Atmospherics", "Weather and wind for Create: sails, anemometers, climate sensors, greenhouses with grow lights. A new way to farm.",
      "v.intro", 6, 2.2, xp=40),
    Q("v.cotton", "item:aeronauticswinds:cotton_seeds", None, "Grow cotton for sails and cloth.", "v.sail", 8, 2.2, opt=True),
    Q("v.green", "item:aeronauticswinds:greenhouse_radiator", None, "Heat a greenhouse to defeat the winter.", "v.sail", 10, 2.2, opt=True),
    Q("v.growl", "item:aeronauticswinds:grow_light", None, "Grow crops in the dark.", "v.green", 12, 2.2, opt=True),
    Q("v.anem", "item:aeronauticswinds:anemometer", None, "Reads wind speed: key for sails and propellers.", "v.sail", 8, 3.7, opt=True),
    Q("v.anchor", "item:aeronauticswinds:anchor_winch", None, "Moor your ship: the winch lowers its anchor on a chain.", "v.sail", 10, 3.7, opt=True),
    Q("v.hatch", "item:create_dragons_plus:fluid_hatch", None, "Put it on a tank: right-click with a bucket or bottle to fill or empty it.", "v.intro", 0, 4, sub="Create: Dragons Plus"),
    Q("v.fragile", "item:create_dragons_plus:fragile_fluid_tank", None, "Breaks on impact and splashes its fluid: lava burns, milk clears effects, potions apply to everyone near.", "v.hatch", 2, 4, opt=True),
    Q("v.freeze", "check", "Bulk freezing", "Blow a fan through &bpowder snow&r. Ice packs down to blue ice, blaze rods become breeze rods, bones become &bfrozen bones&r for Iron's, and string can become &bcold string&r for insulated clothes.",
      ["v.intro", "a.fan"], -2, 4, icon="minecraft:powder_snow_bucket", xp=40),
    Q("v.ending", "check", "Bulk ending", "Blow a fan through a &ddragon head&r or &ddragon's breath&r. Cobblestone turns to end stone, apples to chorus fruit, leather to phantom membrane and obsidian to &dvoid stone&r.",
      "v.freeze", -4, 4, icon="minecraft:dragon_head", xp=60),
], xp=30, accent=(100, 180, 200), icons=["create:schematicannon", "create_connected:brass_gearbox"])

art.strip("st_deco", "Build looks", [("framedblocks:framing_saw", "Framing saw"), ("create:copycat_panel", "Copycat"), ("create_thaumaturgy:thaumium_window", "Windows"),
          ("framedblocks:phantom_paste", "Paste")], (200, 170, 120))
chapter("home", "&eHome & Decor", "framedblocks:framing_saw", "tech", "FramedBlocks, copycats, slabs, dioramas", [
    Q("d.saw", "item:framedblocks:framing_saw", None, "Cut shapes of framed blocks: slabs, stairs, panels, doors and many more. Put any block inside the frame to copy its look.\n@img:st_deco",
      "d.cube", 0, 0, size=1.25, xp=30),
    Q("d.power", "item:framedblocks:powered_framing_saw", None, "Faster and powered: an upgrade for many crafts.", "d.saw", 2, -1.5, opt=True),
    Q("d.paste", "item:framedblocks:phantom_paste", None, "Make frames phantom so you can walk through.", "d.saw", 2, 1.5, opt=True),
    Q("d.cube", "item:framedblocks:framed_cube", None, "Craft the first ones by hand from planks and sticks. The Framing Saw is made from them, then cuts every other shape.", "a.casing", 0, -2),
    Q("d.copycat", "item:create:copycat_panel", None, "Create's own copycats: panels and steps that take another block's look.", "d.saw", 0, 2),
    Q("d.board", "item:create_connected:copycat_board", None, "More copycat shapes from Create: Connected.", "d.copycat", 2, 3),
    Q("d.beam", "item:create_connected:copycat_beam", None, "Beams: the structure of a wooden hall.", "d.board", 4, 3, opt=True),
    Q("d.window", "item:create_thaumaturgy:thaumium_window", None, "Elegant windows, with warded glass options.", "d.copycat", 4, 1.5, opt=True),
    Q("d.lantern", "item:create_thaumaturgy:arcane_lantern", None, "Arcane lamps for study and vault.", "d.window", 6, 1.5, opt=True),
    Q("d.slabs", "check", "Slabs & terrain", "Terrain Slabs adds slab versions of natural terrain, and Klee Slabs make slab stacking easy: you can combine two slabs into a full block. Great for gentle hills and shorelines.",
      "d.saw", -2, 0, icon="minecraft:stone_slab", opt=True),
    Q("d.diorama", "check", "Diorama", "Diorama and its Framed addon create tiny worlds in a frame. A showcase or map for your base.", "d.slabs", -4, 0, icon="minecraft:item_frame", opt=True),
    Q("d.rug", "item:farmersdelight:canvas_rug", None, "Cosy floors from Farmer's Delight.", "d.slabs", -2, 2, opt=True),
    Q("d.chime", "item:windchimes:bamboo_chime", "Wind Chimes", "Hang one under a block and it sways and rings by itself. On a flying ship it swings with every turn. The copper and iron ones need rods from a &6Rolling Mill&r.\n@recipe:windchimes:copper_chime",
      "d.slabs", -4, -1.5, opt=True),
    Q("d.tatami", "item:farmersdelight:tatami", None, "Tatami mats for a calm room.", "d.rug", -4, 2, opt=True),
], xp=25, accent=(200, 170, 120), icons=["framedblocks:framing_saw", "create:copycat_panel"])

chapter("skills", "&5Skills & Combat", "minecraft:experience_bottle", "tech", "Tyz's Skills, Combat Roll, quality of fight", [
    Q("k.intro", "check", "Skill points", "&dTyz's Skills&r lets you spend Skill Points (SP) on passive abilities. Magic comes from Iron's, Ars and Thaumaturge, so this pack turns the mod's own spells off and halves its bonuses. Open the Skill Menu from the key (Controls: Tyz's Skills) or the inventory button.\n"
      "You earn XP from play and from Block XP; levels give points.", "w.blockxp", 0, 0, size=1.5, sh="gear", icon="minecraft:experience_bottle", xp=30),
    Q("k.menu", "check", "The Skill Menu", "Tabs: All, Abilities, Combat, Misc and Bookmarks. Hold Shift to see requirements and properties. You can search by name or ID. Some skills lock each other out: check incompatibilities.",
      "k.intro", 2, -1.5, icon="minecraft:book", xp=20),
    Q("k.stats", "check", "Statistics", "See session XP, total XP, SP earned and spent, skills unlocked.", "k.menu", 2, -3.2, icon="minecraft:paper", xp=10, opt=True),
    Q("k.sp", "check", "Spend wisely", "Skills can be unassigned and respec'd; permanent ones cannot. Start with mining and survival, then take combat.", "k.intro", 2, 1.5, icon="minecraft:diamond", xp=20),
    Q("k.roll", "check", "Combat Roll", "Roll to dodge attacks. It costs stamina-like cooldown: time it just before a hit. Keybind is in Controls.", "k.intro", 0, 3, icon="minecraft:leather_boots", xp=20, opt=True),
    Q("k.trade", "check", "Immersive overlays", "Immersive Overlays and Jade show extra info: furnace progress, brewing and more, in world.", "k.intro", -2, 0, icon="minecraft:furnace", opt=True),
], xp=20, accent=(170, 110, 220), icons=["minecraft:experience_bottle", "minecraft:enchanted_book"])
