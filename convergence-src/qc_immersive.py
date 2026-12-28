"""Quest chapter for Immersive Engineering: Create moves things and makes power, Immersive Engineering does heavy industry."""
from quest_engine import *  # noqa
I, C, CA = "immersiveengineering:", "create:", "createaddition:"
STEEL = (150, 156, 168)

art.strip("st_ammo", "One ammo line", [("irons_artifice:bullet", "Create"), (I + "bullet_casull", "Cartridge"), (I + "bullet_armor_piercing", "Piercing"), ("protection_pixel:steelcorecannonshell", "Cannon")], STEEL)

# buckets, belts and pumps whose models only the game can draw: use their flat textures in the pictures
art.ALIAS_TEX.update({f"{I}{f}_bucket": f"{I}item/fluid_containers_bucket_{f}" for f in ("creosote", "plantoil", "ethanol", "biodiesel")})
art.DEFAULT_TAGS.setdefault("c:bricks", "minecraft:brick")
art.ALIAS_TEX.update({I + "workbench": I + "block/wooden_device/craftingtable", I + "conveyor_basic": I + "block/conveyor/conveyor", I + "fluid_pump": I + "block/metal_device/fluid_pump_side_none"})


def card(rid, title, shaped=False):
    """A crafting picture with the item's real name. Returns the marker for a description."""
    name = "ie_" + rid
    art.card_recipe(f"{I}crafting/{rid}", name, title, rjson={**art.recipe(f"{I}crafting/{rid}"), "type": "minecraft:crafting_shaped"} if shaped else None)
    return "@img:" + name


art.strip("st_immersive", "One tech tree", [(C + "mechanical_press", "Create shapes"), (CA + "alternator", "Alternator powers"), (I + "hammer", "Hammer builds"),
          (I + "ingot_steel", "Steel")], STEEL)
art.strip("st_biodiesel", "From field to fuel", [("minecraft:wheat_seeds", "Seeds"), (I + "plantoil_bucket", "Plant Oil"), (I + "ethanol_bucket", "Ethanol"),
          (I + "biodiesel_bucket", "Biodiesel")], (215, 160, 60))
art.flow("fl_ie_steel", "Steel", "Blast Furnace", [("minecraft:iron_ingot", 1), (I + "coal_coke", 1)], I + "blastbrick", "Blast", [(I + "ingot_steel", 1), (I + "slag", 1)])
art.flow("fl_ie_crusher", "Three per ore", "Crusher", [("minecraft:iron_ore", 1)], I + "rs_engineering", "Crush", [(C + "crushed_raw_iron", 3)])
art.flow("fl_ie_arc", "Crushed ore to ingot", "Arc Furnace", [(C + "crushed_raw_iron", 1)], I + "graphite_electrode", "Smelt", [("minecraft:iron_ingot", 1), (I + "slag", 1)])
art.flow("fl_ie_electrode", "Graphite Electrode", "Bottling Machine", [(I + "mold_rod", 1), (I + "dust_hop_graphite", 4), (I + "creosote_bucket", 1)], I + "fluid_pump", "Fill",
         [(I + "graphite_electrode", 1), (I + "mold_rod", 1)])



def ours(rid, title):
    """The same for our own bulk recipes (gen/modules/87b_heavy_industry.py)."""
    art.card_recipe(f"convergence:{rid}", "ie_" + rid.replace("/", "_"), title)
    return "@img:ie_" + rid.replace("/", "_")


art.flow("fl_ie_andesite", "Andesite Alloy", "Alloy Kiln", [("minecraft:andesite", 8), ("minecraft:iron_ingot", 1)], I + "alloybrick", "Smelt", [(C + "andesite_alloy", 10)])
art.flow("fl_ie_precision", "Precision Mechanism", "Create Parts Blueprint", [(C + "golden_sheet", 1), (I + "component_steel", 1), (C + "cogwheel", 3), (C + "large_cogwheel", 2), ("subterrous:wolfram_nugget", 3)],
         I + "workbench", "Assemble", [(C + "precision_mechanism", 1)])
art.flow("fl_ie_links", "Storage Links", "Create Parts Blueprint", [(C + "brass_sheet", 4), (C + "andesite_casing", 1), (I + "circuit_board", 1)], I + "workbench", "Assemble", [("brassterminal:storage_link", 8)])
art.strip("st_ie_plastic", "From alcohol to plastic", [(I + "ethanol_bucket", "Ethanol"), (I + "plate_silver", "Silver catalyst"), (I + "creosote_bucket", "Creosote"), (I + "mold_plate", "Plate mold"),
          (I + "plate_duroplast", "Duroplast")], (150, 90, 60))
art.strip("st_ie_veins", "Veins of other worlds", [("betternether:cincinnasite_ore", "Nether"), ("betternether:nether_ruby_ore", "Nether, rare"), ("betterend:thallasium_ore", "End"), ("betterend:ender_ore", "End")], STEEL, arrows=False)

chapter("immersive", "&7Immersive Engineering", I + "hammer", "tech", "Heavy industry, built on Create", [
    Q("ie.intro", f"item:{I}manual", None, "Create moves your goods and makes your power. Immersive Engineering does the heavy work: steel, big ore machines and high voltage. Each needs the other.\n@img:st_immersive\n"
      "The manual is a book and a lever. It shows how to build every big machine, block by block.", "a.press", -1, -2, size=1.5, sh="gear", xp=40),
    Q("ie.hammer", f"item:{I}hammer", None, "Big machines are built from plain blocks. Hit the right block with this hammer and they become one machine.\n---\n"
      "Plates come from Create's &6Mechanical Press&r. Wires and rods come from the &6Rolling Mill&r.\n" + card("hammer", "Engineer's Hammer"), "ie.intro", 1, 0),
    Q("ie.coke", f"item:{I}coal_coke", None, "Stack 27 &6Coke Bricks&r in a 3x3x3 cube and hit the middle of one side with the hammer. It bakes coal into coke, or logs into charcoal, and leaves &6Creosote Oil&r. It is slow, so build a few.\n"
      + card("cokebrick", "Coke Brick"), "ie.hammer", 3, 0, sub="Coke Oven", xp=60),
    Q("ie.treated", f"item:{I}treated_wood_horizontal*8", "Treated Wood", "Eight planks around a bucket of creosote. A Create &6Spout&r does it too, one plank at a time.",
      "ie.coke", 4, 3),
    Q("ie.kiln", f"item:{I}alloybrick*8", "Alloy Kiln", "Eight &6Kiln Bricks&r in a 2x2x2 cube, then hit one with the hammer. It melts two things into one with nothing but coal.\n"
      "It makes electrum without a Blaze Burner, and more &6Andesite Alloy&r than a mixer does. Brass is too much for it: that takes a mixer over real heat.\n@img:fl_ie_andesite\n" + card("alloybrick", "Kiln Brick"), "ie.hammer", 1, 3, xp=60),
    Q("ie.hemp", f"item:{I}hemp_fabric*4", "Hemp Fabric", "Hemp seeds hide in tall grass. The stalks give fibre, and nine fibres make fabric. It is good for sails, balloons and belts.\n"
      + ours("industry/envelope", "Hot Air Envelopes"), "ie.intro", -3, -2.5, opt=True),
    Q("ie.blast", f"item:{I}blastbrick*27", "Blast Furnace", "27 &6Blast Bricks&r in a 3x3x3 cube. Hit the middle of one side with the hammer. The bricks need brick, nether brick and magma blocks.\n"
      + card("blastbrick", "Blast Brick"), "ie.coke", 5, 0, xp=60),
    Q("ie.steel", f"item:{I}ingot_steel", None, "Iron and coal coke in the Blast Furnace. Charcoal burns too, but you need four times as much. Take out the &6slag&r or the furnace stops.\n@img:fl_ie_steel\n---\n"
      "Steel goes back into Create: the &6Steam Engine&r, the &6Modular Accumulator&r, the &6Clockwork Rifle&r and &6Protection Pixel&r armor all need it.",
      "ie.blast", 7, 0, size=1.75, sh="gear", sub="The metal both sides need", xp=150),
    Q("ie.ores", f"item:{I}raw_aluminum+item:{I}raw_lead+item:{I}raw_nickel+item:{I}raw_silver", "Four New Ores", "Bauxite, lead, nickel and silver. Bauxite takes a stone pickaxe, the others an &6iron pickaxe&r. Bauxite smelts into aluminium.\n---\n"
      "Silver and gold make electrum in a heated mixer.\n@card:createaddition:mixing/electrum", "ie.intro", -1, -4, sh="hexagon", xp=60),
    Q("ie.bench", f"item:{I}workbench", None, "Put an &6Engineer's Blueprint&r in the left slot and the parts in the middle. It makes molds, parts and bullets. You also change your drill and guns here.\n---\n"
      "The first blueprint to draw is for components. It saves half the plates.\n" + card("blueprint_components", "Components Blueprint"), "ie.treated", 6, 4, xp=60),
    Q("ie.create", "check", "Create Parts Blueprint", "Your workbench can make Create's parts too, with no belts, no Deployers and no failed tries. Put this in an &6Automated Workbench&r and it works alone.\n"
      "It knows electron tubes, precision mechanisms, factory gauges and storage links.\n@img:fl_ie_precision\n" + ours("blueprint_create_parts", "Create Parts Blueprint"),
      ["ie.bench", "ie.steel", "b.brass"], 8, 6, size=1.5, sh="gear", icon=I + "blueprint", xp=120),
    Q("ie.bulk", f"item:{C}track*12", "Tracks by the Dozen", "Steel rods on treated wood make twelve tracks at a time. Steel also makes three &6Item Vaults&r from one barrel.\n"
      + ours("industry/track", "Train Tracks") + "\n" + ours("industry/item_vault", "Item Vaults"), ["ie.treated", "ie.steel"], 4, 6, opt=True, xp=80),
    Q("ie.parts", f"item:{I}component_iron", None, "Iron sheets around a Create &6Cogwheel&r.\n" + card("component_iron", "Iron Component"), ["ie.intro", "a.cog", "a.sheet"], 2, -2),
    Q("ie.light", f"item:{I}light_engineering+item:{I}rs_engineering", "Engineering Blocks", "Machine frames. The light block starts from an &6Andesite Casing&r, the redstone block from a Create &6Electron Tube&r. Both need iron sheetmetal.\n"
      + card("light_engineering", "Light Engineering") + "\n" + card("rs_engineering", "Redstone Engineering", True), ["ie.parts", "a.casing"], 5, -2.5, xp=60),
    Q("ie.heavy", f"item:{I}heavy_engineering", None, "The frame of the biggest machines. It needs electrum, steel sheetmetal and steel components.\n" + card("heavy_engineering", "Heavy Engineering") + "\n---\n"
      "A steel component is steel plates around a &6Brass Ingot&r.\n" + card("component_steel", "Steel Component"), ["ie.steel", "b.brass", "e.electrum"], 13, 0, size=1.25, sh="hexagon", xp=100),
    Q("ie.wires", f"item:{I}wirecoil_copper+item:{I}connector_lv*2", "Low Voltage", "These carry power from your &6Alternator&r to the big machines. Put a connector at each end, then click one and the other with a wire coil. Wires need a clear path.\n"
      "A connector is copper and terracotta.\n" + card("wirecoil_copper", "LV Wire Coil"), ["ie.intro", "e.wire", "e.alt"], 2, -4.5, xp=60),
    Q("ie.cap", f"item:{I}capacitor_lv", None, "Stores power. Use the hammer to set each side: blue takes power in, orange lets it out. It needs lead plates and &6Redstone Acid&r, which is four redstone in a water bucket.",
      ["ie.wires", "ie.ores"], 2, -7, opt=True),
    Q("ie.trans", f"item:{I}transformer", None, "Links low and medium voltage. Each voltage has its own wires and connectors: copper is low, electrum is medium, steel and aluminium are high. Its electronic component comes from the components blueprint.",
      ["ie.wires", "e.electrumwire"], 4, -6, opt=True, xp=80),
    Q("ie.mold", f"item:{I}mold_plate", "Metal Press Molds", "Draw the mold blueprint, then cut molds from steel plates at the workbench. The Wire Cutters wear down a little each time.\n" + card("blueprint_molds", "Molds Blueprint"),
      ["ie.bench", "ie.steel"], 9, 4, xp=60),
    Q("ie.press", "adv:immersiveengineering:multiblocks/mb_metalpress", "Metal Press", "A &6Piston&r over two conveyors, on steel scaffolding, with a heavy and a redstone engineering block. Hit the piston with the hammer, then click the machine with a mold.\n"
      "It presses plates, rods and wires with no shafts at all.\n" + card("conveyor_basic", "Conveyor Belt"), ["ie.mold", "ie.heavy"], 13, 2, size=1.25, icon=I + "conveyor_basic", xp=120),
    Q("ie.crusher", "adv:immersiveengineering:multiblocks/mb_crusher", "Crusher", "Built from light engineering blocks, steel scaffolding, steel fences and nine &6Hoppers&r. Hit the middle fence on the long side that has the redstone block.\n@img:fl_ie_crusher\n---\n"
      "It gives &a3 crushed ore&r per ore, against 1.75 from Crushing Wheels. It is Create's own crushed ore, so a fan can still wash it. &cDo not fall in.",
      ["ie.light", "ie.steel", "ie.wires"], 7, -4.5, size=1.5, sh="gear", icon=I + "steel_fence", xp=150),
    Q("ie.saw", f"item:{I}sawblade", "Sawmill", "Cuts a log into &a6 planks&r and some sawdust. Build it from heavy and light blocks, conveyors, scaffolding and iron sheetmetal, then hit the middle sheetmetal block. Click the slot on the back with a sawblade.\n"
      + card("sawblade", "Sawblade"), "ie.heavy", 15, -1, opt=True, xp=60),
    Q("ie.squeezer", f"item:{I}plantoil_bucket", "Squeezer", "Presses seeds into &6Plant Oil&r. Hemp seeds give more than wheat seeds, and you find them in tall grass. Build it around four &6Wooden Barrels&r and a piston, then hit the middle barrel on the redstone side.",
      "ie.crusher", 16, -7.5, xp=80),
    Q("ie.ferment", f"item:{I}ethanol_bucket", "Fermenter", "Turns potatoes, sugar cane, apples and berries into &6Ethanol&r. Build it around four &6Cauldrons&r, then hit the middle cauldron on the redstone side.",
      "ie.crusher", 12, -4.5, xp=80),
    Q("ie.refinery", f"item:{I}biodiesel_bucket", "Refinery", "Mixes plant oil and ethanol into &6Biodiesel&r. Hit the heavy engineering block on its middle layer.\n@img:st_biodiesel\n"
      "It also wants &6Nitrate Dust&r as a catalyst. The dust is never used up. Crush sandstone to get some.", ["ie.squeezer", "ie.ferment", "ie.heavy"], 14, -3.5, size=1.25, sh="hexagon", xp=120),
    Q("ie.diesel", f"item:{I}generator*4", "Diesel Generator", "Burns biodiesel for a great deal of high voltage power. Four &6Generator Blocks&r sit at one end, each made from an &6Alternator&r. Hit the middle one.\n"
      + card("generator", "Generator Block") + "\n---\nThe nine radiators need &6Constantan&r plates. Mix copper and nickel in a basin.\n@card:createaddition:compat/immersiveengineering/constantan",
      ["ie.refinery", "e.alt"], 14, -5.5, size=1.5, sh="gear", xp=250),
    Q("ie.hot", f"item:{I}high_power_biodiesel_bucket", None, "Biodiesel with a little liquid &6Strength Potion&r, mixed in the Refinery. The generator runs longer on it.\n---\n"
      "Feed it to a &6Blaze Burner&r through a straw and the flame turns blue. That is &6Superheated&r without a single Blaze Cake.", ["ie.refinery", "b.burner"], 17, -10, opt=True, xp=120),
    Q("ie.plastic", f"item:{I}plate_duroplast*2", "Duroplast", "Plastic, made from what you ferment. The Refinery turns ethanol into acetaldehyde over a &6Silver Plate&r, then mixes that with creosote into resin. The Bottling Machine casts it in a plate mold.\n@img:st_ie_plastic\n---\n"
      "One plate and two hemp fabric make six &6Mechanical Belts&r.\n" + ours("industry/belt_connector", "Mechanical Belts"), ["ie.refinery", "ie.mold"], 18, -5.5, size=1.25, sh="hexagon", xp=150),
    Q("ie.board", f"item:{I}circuit_board", "Circuit Boards", "Duroplast and a copper sheet, made at the workbench. Boards carry your logic circuits, and one board makes eight &6Storage Links&r for your terminal.\n@img:fl_ie_links",
      ["ie.plastic", "ie.create", "t.link"], 20.5, -5.5, xp=120),
    Q("ie.graphite", f"item:{I}graphite_electrode", None, "Squeeze &6Coke Dust&r into graphite dust, eight for one. Then a &6Bottling Machine&r soaks it in creosote and bakes it in a rod mold. You get the mold back.\n@img:fl_ie_electrode\n"
      "To form the Bottling Machine, hit its middle conveyor.", ["ie.squeezer", "ie.mold"], 18, 2.5, xp=100),
    Q("ie.arc", "adv:immersiveengineering:multiblocks/mb_arcfurnace", "Arc Furnace", "Smelts many crushed ores at once and makes steel from iron and coke dust. The blast bricks need a steel plate each. Hit the &6Cauldron&r to form it, then put in three electrodes. They wear out.\n@img:fl_ie_arc",
      ["ie.graphite", "ie.heavy"], 15, 1.5, size=1.75, sh="gear", icon=I + "graphite_electrode", xp=300),
    Q("ie.sample", f"item:{I}sample_drill", None, "Shows what lies deep under your feet. Give it power, click it, wait, and take out the &6Core Sample&r. Click a placed sample with a map to mark the vein.",
      "ie.crusher", 9, -2.5, xp=80),
    Q("ie.excavator", "adv:immersiveengineering:multiblocks/mb_excavator", "Excavator", "A giant bucket wheel that digs ore from a mineral vein below it. Form the wheel from steel blocks and scaffolding, then hit the heavy engineering block at the middle of the back. A vein does run out.\n---\n"
      "Two veins exist only in this pack: &6Fossil Amber&r, with amber and coal, and &dDeep Mithril&r, with mithril, gold and iron.", ["ie.sample", "ie.heavy"], 12, -2, size=1.75, sh="gear",
      icon=I + "storage_steel", xp=350),
    Q("ie.veins", "check", "Mines of Other Worlds", "An Excavator works in the Nether and the End as well. The Nether has &6Cincinnasite&r, with redstone, lapis and ruby. The End has &6Thallasium&r, with ender ore and amber.\n@img:st_ie_veins\n"
      "At home, look for a &dCrystal Seam&r with Thaumaturge's quartz and cinnabar, or a &7Wolfram Lode&r.", "ie.excavator", 10.5, -6.5, opt=True, icon=I + "coresample", xp=200),
    Q("ie.drill", f"item:{I}drill+item:{I}drillhead_iron", "Mining Drill", "A hand drill that grew out of Create's &6Mechanical Drill&r. Add a drill head at the Engineer's Workbench and fill it with biodiesel at the Refinery. Sneak to dig one block at a time.",
      ["ie.refinery", "a.drill"], 16, -3.5, size=1.25, xp=150),
    Q("ie.revolver", f"item:{I}revolver", None, "Sneak and use it to load. Draw the bullet blueprint to load your own cartridges at the workbench. &cIt is loud, and mobs will hear it.",
      ["ie.steel", "b.brass"], 9, 1.5, opt=True, xp=80),
    Q("ie.casull", f"item:{I}bullet_casull*4", "Loaded Cartridges", "Your bullets go further here. Put four &6Iron's Artifice Bullets&r, pressed in Create, into four empty casings with a bit of lead. The powder is already in the bullet.\n@img:st_ammo",
      ["ie.revolver", "ia.bullet"], 10.5, 1.5, sh="hexagon", xp=80),
    Q("ie.ap", f"item:{I}bullet_armor_piercing*4", "Better Rounds", "Every better round starts from a loaded cartridge. Steel and constantan make it pierce armor, silver hurts the undead and TNT explodes. A &cHunter Eye&r, dropped by the Hunter, makes it follow its target.",
      "ie.casull", 11.9, 1.2, opt=True, xp=100),
    Q("ie.railgun", f"item:{I}railgun", None, "Fires metal rods at great speed. Its heart is an &dEnergized Core&r from Iron's Spells. It also needs a high voltage accumulator, which takes a graphite plate from the Bottling Machine.",
      ["ie.graphite", "m.core", "e.electrumwire"], 20, 2.5, size=1.5, sh="gear", xp=300),
    Q("ie.armor", "item:alloyed:steel_chestplate", "Steel Armor", "Eight steel ingots in the &6Alloy Forge&r or the Mechanical Crafter. The steel armor of Immersive Engineering is gone, so this is the only one. Every &6Protection Pixel&r suit starts from it.", "ie.steel", 7, 2, opt=True, xp=60),
], xp=50, accent=STEEL, icons=[I + "hammer", I + "ingot_steel"])
