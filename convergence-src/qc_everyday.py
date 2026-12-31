"""Everyday guides: the Nexus inventory, the handy recipes (gen/modules/97c and 97d) and the collections.
Facts about Nexus come from nexus/README.md, nexus/INTEGRATIONS.md and its lang file; recipes are live cards."""
from quest_engine import *  # noqa
KC, QOL = "kaleidoscope_cookery:", "convergence:qol/"
I, S, CA = "irons_spellbooks:", "minecraft:", "cataclysm:"


def items(*ids):
    return "+".join("item:" + i for i in ids)


# ================================================================== NEXUS
TEAL = (110, 190, 200)
chapter("nexus", "&bNexus Inventory", "minecraft:chest", "guide", "Your inventory key opens more than it used to", [
    Q("nx.start", "check", "Pockets Within Pockets", "Press your inventory key. The screen that opens is &6Nexus&r, this pack's own inventory. Armor, accessories, backpacks, healing, skills "
      "and travel each have a tab, so you stop hunting for the right key.\n"
      "---\nNexus stores nothing itself. Your things stay where their own mods keep them. The normal inventory is still there, behind a button at the side.",
      (), 0, 0, size=1.75, sh="gear", sub="One key, one screen", xp=10),
    Q("nx.craft", "item:minecraft:crafting_table", "Table for One", "Carry a Crafting Table. While it is on you, the small grid in Nexus grows to a full &63x3&r, and EMI can fill it for you.\n@recipe:minecraft:crafting_table",
      "nx.start", 2.5, -2, sub="No need to put it down", xp=15),
    Q("nx.lock", "check", "Hands Off My Pickaxe", "Hold &eLeft Alt&r and click a slot to lock it. A locked slot keeps its item when you sort, shift-click into a chest or press the drop key. Do the same again to unlock it.\n"
      "The key is in Controls, under Nexus Inventory.", "nx.start", 2.5, 0, icon="minecraft:iron_pickaxe", xp=10),
    Q("nx.trash", "check", "One Last Chance", "The trash slot is a kind one. It holds on to the last stack you threw in until you add another or close the screen, so a slip of the hand can be undone.",
      "nx.lock", 5, 0, icon="minecraft:lava_bucket", xp=10, opt=True),
    Q("nx.search", "check", "Where Did I Put It?", "The search box looks through what you carry. Type a &ename&r, a mod as &e@create&r or a tag as &e#ingots&r. Everything else goes dark.",
      "nx.start", 2.5, 2, icon="minecraft:spyglass", xp=10),
    Q("nx.curio", "item:" + I + "copper_spell_book", "Room for Jewellery", "Rings, charms, belts and spell books have slots of their own in the &6Accessories&r tab. Start with this book: worn there, it lets you cast without holding it.\n@recipe:" + I + "copper_spell_book",
      ["nx.start", "b.deployer"], -2.5, -2, sub="Accessories tab", xp=40),
    Q("nx.wardrobe", "item:minecraft:leather_chestplate", "Dressed for Dinner", "The &6Equipment&r tab has a second set of armor slots for looks. Wear the strong armor, show the pretty one. Here is something to try it with.",
      "nx.start", -5, -2, sub="Equipment tab", xp=15, opt=True),
    Q("nx.pack", "item:backpacked:backpack", "Bag Check", "Wear a Backpack and it becomes a page of Nexus, next to your own slots. Its extra space, name and augments are unlocked there too. Two backpacks make two pages.",
      ["nx.start", "p.pack"], -2.5, 0, sub="Backpacks tab", xp=40),
    Q("nx.heal", "item:legendarysurvivaloverhaul:bandage", "Patch Job", "Hurt your leg? The &6Survival&r tab shows each part of your body. Pick up a Bandage in Nexus and use it on the part that hurts. Thirst and temperature are on the same page.\n@recipe:legendarysurvivaloverhaul:bandage",
      ["nx.start", "l.bandage"], -2.5, 2, sub="Survival tab", xp=30),
    Q("nx.skill", "check", "Points Well Spent", "The &6Skills&r tab spends your skill points: buy, refund, switch off or bookmark a skill without leaving the screen.", "nx.heal", -5, 2, icon="minecraft:experience_bottle", xp=10, opt=True),
    Q("nx.travel", "check", "Been There", "The &6Travel&r tab lists the waystones you have found. It only shows them: to go there, use a Waystone or a warp item.", "nx.search", 5, 2, icon="waystones:waystone", xp=10, opt=True),
    Q("nx.style", "check", "Make It Yours", "The gear button changes the theme, the size, the order of the tabs and which of them you see. If the screen sits badly on your monitor, move it from there as well.",
      "nx.craft", 5, -2, icon="minecraft:painting", xp=10, opt=True),
], xp=15, accent=TEAL, icons=["minecraft:chest", "minecraft:crafting_table"])

# ================================================================== HANDY RECIPES
LEAF = (130, 190, 110)
art.strip("st_undo", "Four ways to undo a block", [(KC + "chopping_board", "Chop by hand"), (KC + "bamboo_tray", "Soak or dry"), ("create:encased_fan", "Wash in bulk"),
          ("create:mechanical_saw", "Saw")], LEAF)
chapter("handy", "&aHandy Recipes", KC + "chopping_board", "tech", "Small shortcuts, by hand and by machine", [
    Q("hd.start", "check", "Waste Not", "This pack adds many small recipes that save a trip or rescue a block you no longer want.\n@img:st_undo\n"
      "&eBy hand&r they cost what you would expect. &eBy machine&r they are faster, and some give a little more. None of them gives back more than you put in.",
      (), 0, 0, size=1.5, sh="gear", icon=KC + "chopping_board", xp=10),
    Q("hd.board", "item:" + KC + "chopping_board", "Chop Chop", "Put a block on the board and cut it with a kitchen knife. Not only for food: wool, saddles and honeycomb blocks come apart as well.\n@recipe:" + KC + "chopping_board",
      "hd.start", 2, -3, sub="By hand", xp=30),
    Q("hd.string", "item:minecraft:string*2", "Unravelling", "Any wool gives two String on the board. A Deployer with shears gets three.\n@card:" + QOL + "chopping_board/wool_to_string\n@card:" + QOL + "deploying/wool_to_string", "hd.board", 4, -4, xp=20),
    Q("hd.wart", "item:minecraft:nether_wart*5", "Take It Apart", "A Nether Wart Block gives five Nether Wart back. A Honeycomb Block gives all four combs.\n@card:" + QOL + "chopping_board/nether_wart_block", "hd.tray", 4, -2, xp=30, opt=True),
    Q("hd.tray", "item:" + KC + "bamboo_tray", "Out in the Rain", "A Bamboo Tray dries things, or soaks them when it is wet. Soaked long enough, dyed wool, carpet, glass and terracotta lose their colour.\n@recipe:" + KC + "bamboo_tray",
      "hd.start", 2, -1, sub="By hand, slowly", xp=30),
    Q("hd.wash", "item:minecraft:white_bed", "Laundry Day", "A fan blowing through water washes in bulk. It bleaches beds, carpets, candles and terracotta by the stack.\n@card:" + QOL + "splashing/bed", ["hd.tray", "a.fan"], 4, 0, xp=30),
    Q("hd.sticks", "item:minecraft:stick*16", "Straight to the Point", "Two logs, sixteen sticks. Eight logs in a ring make four chests. No planks in between.\n@card:" + QOL + "crafting/sticks_from_logs\n@card:" + QOL + "crafting/chests_from_logs",
      "hd.start", -2, -3, sub="Any wood", xp=10),
    Q("hd.wood", "item:minecraft:lectern", "Any Wood Will Do", "Lecterns, pistons, hoppers and the rest no longer care which wood you bring. Wood from the Nether, the End or The Upfall builds what oak builds.\n@recipe:minecraft:lectern",
      "hd.sticks", -4, -4, xp=25),
    Q("hd.slabs", "item:minecraft:stone_slab*2", "Two Halves Make a Whole", "Made too many slabs? Put two of the same kind in a crafting grid to get the block back. This works for wood, stone, copper and terrain slabs, from every mod.",
      "hd.soil", -4, -2, sub="Works for nearly every slab", xp=15),
    Q("hd.soil", items(S + "podzol", S + "mycelium"), "Good Soil", "Three dirt and a spruce sapling make podzol. Swap the sapling for a mushroom and you get mycelium.\n@card:" + QOL + "crafting/podzol\n@card:" + QOL + "crafting/mycelium",
      "hd.start", -2, -1, xp=20, opt=True),
    Q("hd.drip", "item:minecraft:pointed_dripstone*4", "Get to the Point", "A Stonecutter turns one Dripstone Block into four Pointed Dripstone.", "hd.soil", -4, 0, xp=15, opt=True),
    Q("hd.leather", "item:minecraft:leather", "Second Skin", "Zombies are good for something. Mix Rotten Flesh with Tree Bark and water, and it tans into Leather.\n@card:" + QOL + "mixing/tanned_leather",
      ["hd.start", "b.mixer"], -2, 1.5, sub="By machine", xp=40),
    Q("hd.saddle", "item:minecraft:saddle", "Back in the Saddle", "You no longer have to find one. Leather, String and two iron sheets make a Saddle.\n@card:" + QOL + "crafting/saddle", ["hd.leather", "a.sheet"], -4, 2, xp=50),
    Q("hd.horse", items(S + "iron_horse_armor", S + "golden_horse_armor"), "Horse Couture", "Bend five sheets around Leather Horse Armor. Iron or gold, whichever suits your horse.\n@card:" + QOL + "crafting/iron_horse_armor", "hd.saddle", -6, 1.5, xp=50),
    Q("hd.horsed", "item:minecraft:diamond_horse_armor", "Best in Show", "Mechanical Crafters can set diamonds on a golden one.\n@card:" + QOL + "mechanical_crafting/diamond_horse_armor", ["hd.horse", "b.crafter"], -8, 1.5, xp=80, opt=True),
    Q("hd.sticky", "item:minecraft:sticky_piston", "Honey, I Fixed the Piston", "No swamp nearby? Bees help. A Honeycomb on a Piston makes it sticky, and a Spout does the same with liquid honey.\n@card:" + QOL + "crafting/sticky_piston_from_honeycomb",
      ["hd.start", "b.spout"], 2, 1.5, sub="No slime needed", xp=40),
    Q("hd.web", "item:minecraft:cobweb", "World Wide Web", "String around a slime ball. For decoration, or for the end of a very long fall.\n@card:" + QOL + "crafting/cobweb", "hd.sticky", 4, 2.5, xp=20, opt=True),
    Q("hd.blast", "item:minecraft:iron_block", "Nine at Once", "Coming home with blocks of raw metal? A Blast Furnace smelts the whole block, in the time nine pieces take. Crushing still gives more metal, so do this when you are in a hurry.\n@card:" + QOL + "blasting/raw_iron_block",
      "hd.start", 0, 3, sub="Every metal", xp=40),
], xp=20, accent=LEAF, icons=[KC + "chopping_board", "create:mechanical_saw"])

# ================================================================== COLLECTIONS
GOLD = (235, 195, 95)
MODWOOD = ["natures_spirit:redwood_log", "natures_spirit:maple_log", "natures_spirit:wisteria_log", "ars_nouveau:blue_archwood_log", "subterrous:rootwood_log",
           "betternether:rubeus_log", "betternether:willow_log", "betterend:dragon_tree_log", "betterend:helix_tree_log", "upfall:ironbark_log"]
chapter("collect", "&eThe Collection", "minecraft:bookshelf", "guide", "For those who need one of everything", [
    Q("co.start", "check", "Gotta Start Somewhere", "Each quest here is a shelf to fill, with pieces from many mods. Nothing is taken from you, and you do not need to hold everything at once: a piece counts as soon as you have carried it.\n"
      "Click a piece to see where it comes from. There is no rush. Most shelves fill up while you play.", (), 0, 0, size=1.75, sh="gear", icon="minecraft:bookshelf", xp=10),
    Q("co.metal1", items(S + "iron_ingot", S + "copper_ingot", S + "gold_ingot", "create:zinc_ingot", "immersiveengineering:ingot_lead", "immersiveengineering:ingot_silver",
                         "immersiveengineering:ingot_nickel", "immersiveengineering:ingot_aluminum", "immersiveengineering:ingot_uranium", "subterrous:wolfram_ingot"),
      "Heavy Metal", "Every metal you can dig up at home, one ingot of each.", "co.start", -3, -2, size=1.25, sh="hexagon", sub="Ten metals of the Overworld", xp=150),
    Q("co.metal2", items("create:brass_ingot", "alloyed:bronze_ingot", "createaddition:electrum_ingot", "immersiveengineering:ingot_steel", "immersiveengineering:ingot_constantan",
                         "thaumaturge:ingot_thaumium", I + "arcane_ingot", S + "netherite_ingot"),
      "Mixed Feelings", "Alloys take two metals, or one metal and a little magic.", "co.metal1", -5.5, -2, size=1.25, sh="hexagon", sub="Eight alloys", xp=300),
    Q("co.metal3", items("betternether:cincinnasite_ingot", "betterend:thallasium_ingot", "betterend:terminite_ingot", "betterend:aeternium_ingot", "upfall:nimbusite_ingot",
                         "upfall:levitite_ingot", "thaumaturge:ingot_void", CA + "ignitium_ingot", CA + "cursium_ingot"),
      "Out of This World", "The metals of the Nether, the End, The Upfall, the void and two very angry bosses.", "co.metal2", -8, -2, size=1.5, sh="gear", sub="Nine metals from elsewhere", xp=800),
    Q("co.wood1", items(*(S + w for w in ("oak_log", "spruce_log", "birch_log", "jungle_log", "acacia_log", "dark_oak_log", "mangrove_log", "cherry_log", "crimson_stem", "warped_stem"))),
      "Branching Out", "Ten kinds of wood. Two of them grow somewhere hot.", "co.start", 3, -2, size=1.25, sh="hexagon", sub="The vanilla woods", xp=150),
    Q("co.wood2", items(*MODWOOD), "Can't See the Wood", "Redwoods, glowing archwood, roots from deep caves and trees that grow above the clouds. Bring a good axe and a map.", "co.wood1", 5.5, -2, size=1.5, sh="gear",
      sub="Ten stranger woods", xp=500),
    Q("co.books", items("ars_nouveau:worn_notebook", "ars_nouveau:novice_spell_book", I + "copper_spell_book", "thaumaturge:thaumonomicon", "occultism:dictionary_of_spirits", "ec_ad:guidebook"),
      "Required Reading", "Every school of magic starts with a book. So does palaeontology.", "co.start", 3, 0, size=1.25, sh="hexagon", sub="Six books", xp=150),
    Q("co.power", items("create:water_wheel", "create:windmill_bearing", "create:steam_engine", "createaddition:electric_motor", "createaddition:alternator", "create:hand_crank",
                        "immersiveengineering:thermoelectric_generator", "ars_creo:starbuncle_wheel", "thaumaturge:vis_generator"),
      "Power Trip", "Water, wind, steam, electricity there and back, heat, vis, your own arm, and one tireless Starbuncle.", "co.start", -3, 0, size=1.25, sh="hexagon", sub="Nine ways to turn a shaft or light a lamp", xp=400),
    Q("co.fly", items("upfall:dusk_glider", "wan_ancient_beasts:hang_glider", S + "elytra", "betterend:elytra_armored", "betterend:elytra_crystalite", CA + "ignitium_elytra_chestplate"),
      "Frequent Flyer", "From a few feathers to burning wings. Six ways not to hit the ground.", "co.start", 3, 2, size=1.25, sh="hexagon", sub="Six pairs of wings", xp=500),
    Q("co.orbs", items(*(I + s + "_upgrade_orb" for s in "fire ice lightning holy ender blood evocation nature mana cooldown protection".split())),
      "Orbital", "One orb for each school of Iron's Spells, and three for the mage behind them. A trophy from a boss or beast saves you runes.", "co.start", -3, 2, size=1.5, sh="gear", sub="Eleven upgrade orbs", xp=800),
    Q("co.eyes", items(*(CA + e + "_eye" for e in "desert flame mech void monstrous abyss storm cursed".split())),
      "All Eyes on You", "Each eye points the way to a boss of Cataclysm. Eight eyes, eight very bad days.", "co.orbs", -5.5, 2, size=1.5, sh="gear", sub="Eight eyes", xp=800),
    Q("co.worlds", "dim:minecraft:the_nether+dim:minecraft:the_end+dim:upfall:the_upfall", "Stamps in the Passport", "Set foot in the Nether, the End and The Upfall.", "co.start", 0, 3, size=1.5, sh="gear", icon="minecraft:filled_map",
      sub="Three other worlds", xp=400),
], xp=100, accent=GOLD, icons=["minecraft:bookshelf", "minecraft:nether_star"])
