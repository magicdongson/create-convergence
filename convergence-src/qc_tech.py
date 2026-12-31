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
    Q("t.intro", "check", "A better storage system", "Tired of looking through chests? Connect them all and search for things by name on one screen.\n"
      "@img:st_net",
      "b.vault", 0, 0, size=1.5, sh="gear", icon=BT + "storage_terminal", xp=60),
    Q("t.link", "item:" + BT + "storage_link", None, "Four brass sheets and an Andesite Casing give you four. Place one against each chest or vault. Links that touch pass the connection on, like a cable.\n"
      "@recipe:brassterminal:storage_link",
      ["t.intro", "b.sheet"], 2, -1.5, xp=60),
    Q("t.terminal", "item:" + BT + "storage_terminal", None, "Place it against a link. Type a name to find an item, or &7@create&r for everything from Create. Shift-click puts things away, and one button stores your whole bag.\n"
      "@recipe:brassterminal:storage_terminal\n"
      "@img:st_terminal", ["t.link", "b.precision"], 4, -1.5, size=1.5, sh="gear", sub="Diamond tier", xp=200),
    Q("t.crafting", "item:" + BT + "crafting_terminal", None, "Turn your terminal into one with a crafting grid. One click makes one and fills the grid again from your chests. &eShift-click&r makes everything the grid holds and takes nothing more out of storage, so lay out as much as you want to use.\n"
      "@recipe:brassterminal:crafting_terminal",
      ["t.terminal", "b.crafter"], 6, -1.5, size=1.25, xp=150),
    Q("t.pipe", "item:" + BT + "storage_pipe", None, "Carries the network where you do not want a row of boxes. Pipes join by themselves. Use a Wrench on a side to shut it, so two lines can run side by side.\n"
      "@recipe:brassterminal:storage_pipe", "t.link", 0, -3.2, opt=True, xp=30),
    Q("t.tip1", "check", "What counts as storage", "Almost everything that holds items works: chests, barrels and vaults. Machines are left out, so nobody takes the ore out of your furnace by mistake.",
      "t.link", 2, 1.5, icon="minecraft:chest", xp=30),
    Q("t.tip2", "check", "Backpacks & the network", "Your backpack is not part of the network. When you come home, press Store All and it is empty.", "t.tip1", 4, 1.5, icon="backpacked:backpack", xp=10, opt=True),
    Q("t.chest", "item:minecraft:barrel", None, "Cheap and it opens anywhere. A row of barrels with links is a fine start.", "t.link", 2, -3.2, opt=True),
    Q("t.pack", "item:create:packager", None, "Puts items into cardboard boxes and sends them along belts or through Frogports. Use it when your base grows too big for one room.", "t.terminal", 6, 0.5, opt=True),
    Q("t.frog", "item:create:package_frogport", None, "It catches packages with its tongue and sends them down the chain. You will want more than one, and not only for the packages.", "t.pack", 8, 0.5, opt=True),
    Q("t.ticker", "item:create:stock_ticker", None, "Click it to see what is in stock and order what you need. The boxes come to you.", "t.frog", 10, 0.5, opt=True),
], xp=40, accent=(120, 180, 200), icons=[BT + "storage_terminal", BT + "crafting_terminal"], links=[("b.vault", 4, -3.2)])

chapter("extras", "&3Create Extras", "create_connected:brass_gearbox", "tech", "Create: Connected, trains, packages, contraptions", [
    Q("v.intro", "check", "More ways to build", "Now make things move. Pick what you want to try: a digging machine, an elevator or a train.", "b.casing", 0, 0, size=1.25,
      icon="create:schematicannon", xp=30),
    Q("v.cart", "item:create:cart_assembler", None, "Put it on a rail, glue your machine to it and power the rail. A minecart now carries the whole thing: a farm, a drill or a mob trap.", "v.intro", 2, -2),
    Q("v.bearing", "item:create:mechanical_bearing", None, "Place it, glue blocks to its front and give it rotation. It turns the whole build. Good for windmills, doors and big drills.", "v.intro", 2, 0),
    Q("v.piston", "item:create:mechanical_piston", None, "Put poles behind it and rotation into it. It pushes everything in front of it, and pulls it back when you reverse.", "v.bearing", 4, 0),
    Q("v.pulley", "item:create:rope_pulley", None, "Hangs a build on a rope and moves it up and down. Your first elevator.", "v.piston", 6, 0),
    Q("v.hose", "item:create:hose_pulley", None, "Lower its hose into a big lake or a sea of lava. If the pool is large enough, it never runs dry.", "v.pulley", 8, 0, opt=True),
    Q("v.glue", "item:create:super_glue", None, "Click two corners of a box. All the blocks in it now stick together and move as one.", "v.intro", 2, 2),
    Q("v.schem", "item:create:schematicannon", None, "Load a schematic, put chests with blocks beside it and add gunpowder. It shoots your building into place, block by block.", "v.glue", 4, 2, size=1.25, xp=80),
    Q("v.track", "item:create:track", None, "Lay two pieces and let the game draw the curve between them. Then add a station, build a train and give it a schedule. For a long line, make them from &7steel&r and treated wood, twelve at a time.", "b.sturdy", 4, -3.5, hvis=True),
    Q("v.steam", "item:create:steam_engine", None, "Put it on a tank with water, and heat the tank from below. More tanks and more fire give more power. The engine itself needs &7steel&r.", ["v.intro", "ie.steel"], 0, -2),
    Q("v.display", "item:create:display_link", None, "Click a machine or a chest with it, then place it behind a sign or a board. The board now shows what is going on there.", "v.intro", 0, 2, opt=True),
    Q("v.link", "item:create:redstone_link", None, "Two of these with the same pair of items talk to each other through walls. No more redstone dust across the floor.", "v.intro", -2, 0),
    Q("v.controller", "item:create:linked_controller", None, "Click a Redstone Link with it to teach it a button. Now you can steer machines from your chair.", "v.link", -4, 0, opt=True),
    Q("v.cannon", "item:create:potato_cannon", None, "Load it with potatoes and fire. Then try other food.", "v.intro", -2, 2, opt=True),
    Q("v.grip", "item:create:extendo_grip", None, "Reach blocks three steps farther away. You will not want to build without it.", "v.cannon", -4, 2, opt=True),
    Q("v.tank", "item:create:copper_backtank", None, "Turn it with a shaft to fill it with air, then wear it. With a diving helmet you can breathe on the sea floor.", "v.link", -2, -2, opt=True),
    Q("v.clutch", "item:create_connected:centrifugal_clutch", "Create: Connected", "&6Create: Connected&r adds the parts you always missed. This clutch only passes power on when the shaft is fast enough. You set how fast.", "v.piston", 4, -2),
    Q("v.trade", "item:trading_floor:trading_depot", "Create: Trading Floor", "Put it next to a villager and pick a trade. A belt brings the payment and another takes the goods. The villager still has to rest when the stock runs out.", ["v.clutch", "b.brass"], 10, -2, opt=True),
    Q("v.gearbox", "item:create_connected:brass_gearbox", None, "Four sides, and you choose which way each one turns. Click a side with a wrench to change it.", "v.clutch", 6, -2, opt=True),
    Q("v.brake", "item:create_connected:brake", None, "Give it redstone and the whole line slows down and stops.", "v.clutch", 6, -3.5, opt=True),
    Q("v.crank", "item:create_connected:crank_wheel", None, "Hold right-click to turn it by hand. A strong push when nothing else runs.", "v.clutch", 8, -3.5, opt=True),
    Q("v.fanc", "item:create_connected:blue_fan_dyeing_catalyst", None, "Fill an empty catalyst with dye and put it in front of a fan. Whatever passes gets that colour.", "v.clutch", 8, -2, opt=True),
    Q("v.sail", "item:aeronauticswinds:cotton_sail", "Create Atmospherics", "Now there is wind in the world, and it pushes sails. This one is made with cotton instead of wool. Rig it like the &6Canvas Sail&r: a mast, a yard, and the sail on the yard.",
      "v.intro", 6, 2.2, xp=40),
    Q("v.cotton", "item:aeronauticswinds:cotton_seeds", None, "Plant them and pick the white tufts. You need cotton for sails and cloth.", "v.sail", 8, 2.2, opt=True),
    Q("v.green", "item:aeronauticswinds:greenhouse_radiator", None, "Put it in a glass house and give it heat. Crops keep growing when it snows.", "v.sail", 10, 2.2, opt=True),
    Q("v.growl", "item:aeronauticswinds:grow_light", None, "Hang it over your plants and give it a redstone signal. They grow day and night, even deep underground.", "v.green", 12, 2.2, opt=True),
    Q("v.anem", "item:aeronauticswinds:anemometer", None, "Put it out in the open. It turns faster in strong wind, and with Engineer's Goggles you can read the exact speed.", "v.sail", 8, 3.7, opt=True),
    Q("v.anchor", "item:aeronauticswinds:anchor_winch", None, "Right-click it with chains to load it, up to 128 blocks. Right-click to pull the anchor up and sneak to let it down. A redstone signal holds the brake.", "v.sail", 10, 3.7, opt=True),
    Q("v.hatch", "item:create_dragons_plus:fluid_hatch", None, "Put it on the side of a tank. Click it with a bucket or bottle to fill or empty the tank without a pipe.", "v.intro", 0, 4, sub="Create: Dragons Plus"),
    Q("v.fragile", "item:create_dragons_plus:fragile_fluid_tank", None, "Throw or drop it and it breaks. Lava burns, milk takes away effects, and a potion reaches everyone near.", "v.hatch", 2, 4, opt=True),
    Q("v.freeze", "check", "Bulk freezing", "Blow a fan through &bpowder snow&r. Ice becomes blue ice, blaze rods become breeze rods, bones become &bfrozen bones&r and string can become &bcold string&r.",
      ["v.intro", "a.fan"], -2, 4, icon="minecraft:powder_snow_bucket", xp=40),
    Q("v.ending", "check", "Bulk ending", "Blow a fan through a &ddragon head&r or &ddragon's breath&r. Cobblestone becomes end stone, apples become chorus fruit, leather becomes phantom membrane and obsidian becomes &dvoid stone&r.",
      "v.freeze", -4, 4, icon="minecraft:dragon_head", xp=60),
], xp=30, accent=(100, 180, 200), icons=["create:schematicannon", "create_connected:brass_gearbox"])

art.strip("st_deco", "Build looks", [("framedblocks:framing_saw", "Framing saw"), ("create:copycat_panel", "Copycat"), ("create_thaumaturgy:thaumium_window", "Windows"),
          ("framedblocks:phantom_paste", "Paste")], (200, 170, 120))
chapter("home", "&eHome & Decor", "framedblocks:framing_saw", "tech", "FramedBlocks, copycats, slabs, dioramas", [
    Q("d.saw", "item:framedblocks:framing_saw", None, "Put Framed Cubes in and choose a shape: slopes, panels, doors and many more. Place it, then click it with any block to make it look like that block.\n"
      "@img:st_deco",
      "d.cube", 0, 0, size=1.25, xp=30),
    Q("d.power", "item:framedblocks:powered_framing_saw", None, "Give it energy and it cuts the shapes for you. Good when you need hundreds.", "d.saw", 2, -1.5, opt=True),
    Q("d.paste", "item:framedblocks:phantom_paste", None, "Use it on a frame and you can walk right through. Every base needs one secret door.", "d.saw", 2, 1.5, opt=True),
    Q("d.cube", "item:framedblocks:framed_cube", None, "Four planks and four sticks. Place it and click it with a block: it now looks like that block. You also need these for the Framing Saw.", "a.casing", 0, -2),
    Q("d.copycat", "item:create:copycat_panel", None, "Cut a zinc ingot in a Stonecutter. Place the thin panel and click it with any block to copy its look. It saves a lot of blocks.", "d.saw", 0, 2),
    Q("d.board", "item:create_connected:copycat_board", None, "More thin shapes from the Stonecutter. Use them for trims, shelves and floors.", "d.copycat", 2, 3),
    Q("d.beam", "item:create_connected:copycat_beam", None, "Run beams along the ceiling of your hall. They take the look of any wood.", "d.board", 4, 3, opt=True),
    Q("d.window", "item:create_thaumaturgy:thaumium_window", None, "Three thaumium plating and glass. For towers where people should stay out.", "d.copycat", 4, 1.5, opt=True),
    Q("d.lantern", "item:create_thaumaturgy:arcane_lantern", None, "Eight thaumium nuggets around a crystal. A calm light for a library.", "d.window", 6, 1.5, opt=True),
    Q("d.slabs", "check", "Slabs & terrain", "Place a slab of grass or sand on a slope and hills turn smooth. Break half of a double slab and the other half stays.",
      "d.saw", -2, 0, icon="minecraft:stone_slab", opt=True),
    Q("d.diorama", "check", "Diorama", "Build a small world and put it in a frame. Show your base inside your base.", "d.slabs", -4, 0, icon="minecraft:item_frame", opt=True),
    Q("d.furnish", "item:handcrafted:oak_chair", "Furnish a Room", "Any wood will do: chairs, tables, couches, beds and shelves. Cupboards, drawers and counters hold as much as a chest, and the &6Storage Terminal&r finds what is in them.\n"
      "@recipe:handcrafted:oak_chair", "d.slabs", -4, 2, opt=True),
    Q("d.rug", "item:farmersdelight:canvas_rug", None, "Craft canvas from straw and lay it on the floor.", "d.slabs", -2, 2, opt=True),
    Q("d.chime", "item:windchimes:bamboo_chime", "Wind Chimes", "Hang it under a block and listen. It moves in the wind, and on a ship it swings with every turn. The copper and iron ones need rods from a &6Rolling Mill&r.\n"
      "@recipe:windchimes:copper_chime",
      "d.slabs", -4, -1.5, opt=True),
    Q("d.tatami", "item:farmersdelight:tatami", None, "Two canvas and two straw. Good for a quiet room without shoes.", "d.rug", -4, 2, opt=True),
], xp=25, accent=(200, 170, 120), icons=["framedblocks:framing_saw", "create:copycat_panel"])

chapter("skills", "&5Skills & Combat", "minecraft:experience_bottle", "tech", "Tyz's Skills, Combat Roll, quality of fight", [
    Q("k.intro", "check", "Skill points", "You earn points as you gain experience, and breaking blocks counts too. Spend them on small lasting bonuses.\n"
      "Press &eI&r to open the Skill Menu.", "w.blockxp", 0, 0, size=1.5, sh="gear", icon="minecraft:experience_bottle", xp=30),
    Q("k.menu", "check", "The Skill Menu", "Press &eI&r and look through the tabs. Hold Shift over a skill to see what it needs. Some skills shut out others, so read before you click.",
      "k.intro", 2, -1.5, icon="minecraft:book", xp=20),
    Q("k.stats", "check", "Statistics", "One page shows all you have earned, spent and unlocked. See how far you have come.", "k.menu", 2, -3.2, icon="minecraft:paper", xp=10, opt=True),
    Q("k.sp", "check", "Spend wisely", "Take mining and survival first: they help you every day. Combat can wait. Most skills can be given back if you change your mind, but the permanent ones cannot.", "k.intro", 2, 1.5, icon="minecraft:diamond", xp=20),
    Q("k.roll", "check", "Combat Roll", "Press &eR&r while you move to roll. Do it just before a hit lands. Then you have to wait a moment for the next one.", "k.intro", 0, 3, icon="minecraft:leather_boots", xp=20, opt=True),
    Q("k.trade", "check", "Immersive overlays", "Look at a furnace or a brewing stand. You can see how far along it is without opening it.", "k.intro", -2, 0, icon="minecraft:furnace", opt=True),
], xp=20, accent=(170, 110, 220), icons=["minecraft:experience_bottle", "minecraft:enchanted_book"])
