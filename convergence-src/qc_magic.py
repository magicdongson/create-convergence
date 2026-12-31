"""Magic group: Ars Nouveau, Thaumaturge, Iron's Spells, Create: Wizardry, Iron's Artifice."""
from quest_engine import *

PUR = (170, 110, 220)

# ================================================================== ARS NOUVEAU
art.strip("st_ars", "Ars Nouveau path", [
    ("ars_nouveau:source_gem", "Source gem"), ("ars_nouveau:source_jar", "Source jar"), ("ars_nouveau:scribes_table", "Scribe"),
    ("ars_nouveau:enchanting_apparatus", "Apparatus"), ("ars_nouveau:archmage_spell_book", "Archmage")], PUR)
art.strip("st_familiars", "Helper creatures", [
    ("ars_nouveau:starbuncle_charm", "Starbuncle"), ("ars_nouveau:whirlisprig_charm", "Whirlisprig"), ("ars_nouveau:drygmy_charm", "Drygmy"),
    ("ars_nouveau:wixie_charm", "Wixie"), ("ars_nouveau:bookwyrm_charm", "Bookwyrm")], PUR)
chapter("ars", "&dArs Nouveau", "ars_nouveau:archmage_spell_book", "magic", "Source magic, glyphs, familiars (+ Ars Creo, Ars 'n Spells)", [
    Q("ar.gem", "item:ars_nouveau:source_gem", None, "Crush an &bAmethyst Block&r in Create: part of it turns into Source Gems. Later an Imbuement Chamber makes them from amethyst shards or lapis.\n"
      "@card:convergence:crushing/amethyst_block_source\n"
      "@img:st_ars", "a.crush", 0, 0, size=1.25, sh="hexagon", sub="Crystallised mana", xp=30),
    Q("ar.notebook", "item:ars_nouveau:worn_notebook", None, "A book and lapis. Use it to look up any spell part, ritual or creature. Open it whenever a quest here leaves you curious.", "ar.gem", 0, -2.5),
    Q("ar.jar", "item:ars_nouveau:source_jar", None, "Holds &dSource&r, the fuel of every Ars machine. Place it within five blocks of where Source is made and it fills by itself. Machines nearby drink from it.", "ar.gem", 2, 1.5),
    Q("ar.volcanic", "item:ars_nouveau:volcanic_sourcelink", None, "The easiest way to make Source. Drop coal or logs beside it and it burns them. Archwood gives the most. It gets hot and melts the stone around it, so keep it off your nice floor.", "ar.jar", 4, 1.5),
    Q("ar.agro", "item:ars_nouveau:agronomic_sourcelink", None, "Makes Source while crops and trees grow within 15 blocks. Put it in the middle of your farm. Bonemeal does not count.", "ar.volcanic", 4, 3.2, opt=True),
    Q("ar.vitalic", "item:ars_nouveau:vitalic_sourcelink", None, "Makes Source when animals are bred or mobs die nearby. Put it in your barn or beside your mob farm.", "ar.volcanic", 6, 3.2, opt=True),
    Q("ar.mycelial", "item:ars_nouveau:mycelial_sourcelink", None, "Drop food next to it and it turns the meal into Source. Rich dishes give more, and Source Berry food gives the most.", "ar.agro", 8, 3.2, opt=True),
    Q("ar.alch", "item:ars_nouveau:alchemical_sourcelink", None, "Drinks from Potion Jars next to it. Long, strong potions give more Source.", "ar.vitalic", 10, 3.2, opt=True),
    Q("ar.auric", "item:auric:auric_sourcelink", None, "Turns the vis of an energized aura node into Source, about one gem's worth every 20 seconds. Put it within eight blocks of a &dVis Relay&r and within five blocks of a Source Jar. The Thaumonomicon teaches it under &dConvergence Arcana&r.\n"
      "---\nRight-click it with an empty hand to pick the aspect it draws. &bOrdo&r is slow and saves vis, &cIgnis&r is fast and hungry, &5Perditio&r is fastest and leaks a little flux. Redstone turns it off. It slowly uses up the vis of the chunk, so look at your Thaumometer now and then.", ["ar.volcanic", "th.vis"], 2, 3.2, opt=True),
    Q("ar.book", "item:ars_nouveau:novice_spell_book", None, "Press &eC&r to open it and put spell parts in a row: a form first, such as Projectile, then an effect such as Break. Press &eC&r to change it and &eX&r for the next spell, then right-click to cast.", "ar.gem", 2, -1.5),
    Q("ar.table", "item:ars_nouveau:scribes_table", None, "Use your spell book on the table to see every glyph. Choose one, press select, and throw the items it asks for onto the table. Now your book knows it.", "ar.book", 4, -1.5),
    Q("ar.pedestal", "item:ars_nouveau:arcane_pedestal", None, "Place a few within three blocks of where your Enchanting Apparatus will stand. Each one holds one ingredient. Four are enough to begin.", "ar.table", 6, -2.5),
    Q("ar.imbue", "item:ars_nouveau:imbuement_chamber", None, "Put an item in and wait. It gathers Source from the air, and much faster from a jar within two blocks. Start with amethyst shards for Source Gems.\n"
      "@recipe:ars_nouveau:imbuement_chamber",
      ["ar.jar", "b.brass"], 6, 2, size=1.25, xp=80),
    Q("ar.core", "item:ars_nouveau:arcane_core", None, "Place the Enchanting Apparatus on top of this block. Without it, the apparatus does nothing.\n"
      "@recipe:ars_nouveau:arcane_core", ["ar.apparatus", "b.brass"], 8, -2.5),
    Q("ar.relay", "item:ars_nouveau:relay", None, "Moves Source over longer distances. Use a &dDominion Wand&r on the jar, then on the relay, then on the relay and the next jar. One jump reaches 30 blocks.", ["ar.core", "ar.jar"], 8, 0.5),
    Q("ar.sorcerer", "item:ars_nouveau:sorcerer_robes", None, "Put a golden chestplate in the apparatus with four Magebloom Fiber around it. These robes bring back your mana faster and have the best slots for Threads. Keep armor for days without magic.", "ar.apparatus", 8, -4.2, opt=True),
    Q("ar.apprentice", "item:ars_nouveau:apprentice_spell_book", None, "Craft your Novice book with obsidian, three diamonds, two quartz blocks and two blaze rods. It opens the second tier of glyphs and keeps the spells you know.", "ar.apparatus", 10, -1.5),
    Q("ar.archmage", "item:ars_nouveau:archmage_spell_book", None, "The last book opens the third tier. Bring your Apprentice book, three ender pearls, two emeralds, a Totem of Undying, a Nether Star and a &dWilden Tribute&r from the Chimera.", ["ar.apprentice", "ar.chimera", "ar.wither"], 12, -1.5, size=1.5, sh="hexagon", xp=150),
    Q("ar.chimera", "kill:ars_nouveau:wilden_boss", "Wilden Chimera", "Craft a &dSummon Wilden&r ritual and use it on a lit Ritual Brazier with a Wilden Spike, Horn and Wing added. The Chimera has 1000 health and shrugs off cold, so bring other spells.\n"
      "Its &dWilden Tribute&r goes into the Archmage book.",
      "ar.apprentice", 3, -7.5, size=1.25, xp=300),
    Q("ar.thread", "item:ars_nouveau:thread_spellpower", "Spell power thread", "A Thread gives your robes a bonus. This one makes spells stronger. Seven essences and a Magebloom go around a Blank Thread in the apparatus, then the Alteration Table fits it.",
      "ar.imbue", 8, 2, opt=True),
    Q("ar.alter", "item:ars_nouveau:alteration_table", None, "Put your robes on the stand and click a slot on the table with a Thread. Bigger slots make the Thread stronger. Take the armor off again to finish.", ["ar.thread", "ar.table"], 10, 2, opt=True),
    Q("ar.starby", "item:ars_nouveau:starbuncle_charm", None, "In a forest, hold out a gold nugget and let a wild Starbuncle take it. It leaves a token, which you craft into this charm. Use the charm on the ground to get your own helper.\n"
      "It picks up what lies around. With the &dDominion Wand&r, click the Starbuncle and then a chest to tell it where to put things.\n"
      "@img:st_familiars",
      "ar.apparatus", 10, 0.5),
    Q("ar.whirli", "item:ars_nouveau:whirlisprig_charm", None, "Grow a tree near a wild Whirlisprig to win its token. Use the charm on a flower and put a chest beside it. It brings wood, seeds and flowers that grow around its home, so plant many kinds.", "ar.starby", 12, 0.5, opt=True),
    Q("ar.drygmy", "item:ars_nouveau:drygmy_charm", None, "Throw a &dWilden Horn&r near a wild Drygmy for its token, then use the charm on Mossy Cobblestone. It brings what the animals and monsters nearby would drop, without hurting them. Give it a chest and Source.", "ar.starby", 12, 2, opt=True),
    Q("ar.wixie", "item:ars_nouveau:wixie_charm", None, "Hurt a witch to half health and cast &dDispel&r on her. Use the charm on a Cauldron, then click the cauldron with the item you want. She takes ingredients from the chests around her.", "ar.starby", 14, 0.5, opt=True),
    Q("ar.bookwyrm", "item:ars_nouveau:bookwyrm_charm", None, "Craft the charm and use it on a Storage Lectern. Each little dragon lets the lectern reach more chests. The lectern itself needs a &6Storage Link&r from the Brass Terminal.", "ar.starby", 14, 2, opt=True),
    Q("ar.dominion", "item:ars_nouveau:dominion_wand", None, "Your remote control. Click where something comes from, then where it should go. It works for relays, Starbuncles and chests.", "ar.starby", 14, -1.5),
    Q("ar.ritual", "item:ars_nouveau:ritual_brazier", None, "Use a ritual tablet on it and throw in the extras it wants, then right-click to begin. Your notebook lists every ritual. Redstone stops one that is running.\n---\n&6Familiars:&r run the &dRitual of Binding&r near a Starbuncle, Whirlisprig, Drygmy, Wixie, Bookwyrm or Amethyst Golem and it turns into a Bound Script. Use the script, then call the familiar from your spell book.\n&eStarbuncle&r: speed. &eWhirlisprig&r: cheaper Earth glyphs, food fills more. &eDrygmy&r: stronger Earth spells, more loot. &eWixie&r: longer potions. &eBookwyrm&r: picks up items. &eAmethyst Golem&r: less knockback.\nThe &dRitual of Awakening&r turns Budding Amethyst into an Amethyst Golem, and a big Archwood tree into a Weald Walker that guards your home.", "ar.apparatus", 10, -3.2),
    Q("ar.flight", "item:ars_nouveau:ritual_flight", "Ritual of Flight", "Put it in a Ritual Brazier and you can fly near it for a while. Handy when you build something tall.", "ar.ritual", 12, -3.2, opt=True),
    Q("ar.turret", "item:ars_nouveau:basic_spell_turret", None, "Write a spell on parchment and use it on the turret. Each redstone pulse casts the spell. Add a pressure plate for a trap.", "ar.table", 4, -3.2, opt=True),
    Q("ar.creo", "item:ars_creo:starbuncle_wheel", "Starbuncle wheel (Ars Creo)", "Turn a Starbuncle Charm and a Water Wheel into this. Your little friend runs, and the shaft turns. No river needed.", ["ar.starby", "a.wheel"], 14, 3.5, sh="hexagon", xp=60),
    Q("ar.fiber", "item:ars_nouveau:blank_parchment", "Machine-made parchment", "Run Magebloom through a &6Millstone&r: it gives more fiber than your hands. Then let a Deployer put fiber on paper and press it. After four rounds you have a sheet for half the fiber.\n"
      "@card:convergence:sequenced_assembly/blank_parchment", ["ar.apparatus", "b.deployer"], 8, -5.7, sh="gear", xp=50),
    Q("ar.arm", "item:create:mechanical_arm", "Arms at the apparatus", "Point a &6Mechanical Arm&r at your chests and the &dArcane Pedestals&r. It lays out the ingredients, and a second one takes the result. Your apparatus now runs by itself.",
      ["ar.apparatus", "b.arm"], 10, -5.7, opt=True),
    Q("ar.press", "item:ars_n_spells:glyph_press", None, "&dArs 'n Spells&r lets your two kinds of magic work together. This press turns Ars glyphs into things Iron's Spells can use, and back.", ["ar.table", "m.table"], 2, -4, sh="diamond", opt=True),
    Q("ar.loom", "item:ars_n_spells:spell_loom", None, "Puts an Ars spell on an Iron's scroll, so it fits in your other spell book.", "ar.press", 0, -4, opt=True),
    Q("ar.well", "item:ars_n_spells:mana_well", None, "Place it where you cast most. It gives back mana for both kinds of magic. You make it in the Enchanting Apparatus with 2000 Source.", "ar.press", 0, -5.5, opt=True),
    Q("ar.transcribe", "item:ars_n_spells:spell_transcription", None, "Writes an Ars spell into a scroll. You make it in the Enchanting Apparatus from both kinds of spell book.", "ar.loom", -2, -4, opt=True),
], xp=30, accent=PUR, icons=["ars_nouveau:archmage_spell_book", "ars_nouveau:enchanting_apparatus"],
   links=[("ar.apparatus", 9, -5.5, {"shape": "gear", "size": 1.5})])

# ================================================================== THAUMATURGE
art.strip("st_thaum", "Thaumaturge route", [
    ("thaumaturge:thaumonomicon", "Thaumonomicon"), ("thaumaturge:crucible", "Crucible"), ("thaumaturge:arcane_workbench", "Arcane bench"),
    ("thaumaturge:ingot_thaumium", "Thaumium"), ("thaumaturge:infusion_matrix", "Infusion")], (110, 190, 220))
art.strip("st_thaumcreate", "Thaumaturgy bridge", [
    ("create_thaumaturgy:thaumium_plating", "Plating"), ("create_thaumaturgy:arcane_assembler", "Assembler"),
    ("create_thaumaturgy:thaumic_turbine", "Turbine"), ("create_thaumaturgy:difference_engine", "Engine")], (110, 190, 220))
chapter("thaum", "&bThaumaturge", "thaumaturge:thaumonomicon", "magic", "Aspects, research, golems, + Create: Thaumaturgy", [
    Q("th.book", "item:thaumaturge:thaumonomicon", None, "Look for glowing crystals in caves and pick three of &edifferent colours&r. Craft them with redstone, a bowl and flint into &bSalis Mundus&r.\n"
      "Now use the dust on a bookshelf. It turns into this book, and the book tells you what to study next.\n"
      "@img:st_thaum",
      "a.mill", 0, 0, size=1.5, sh="gear", sub="Start here", xp=50),
    Q("th.scribe", "item:thaumaturge:scribing_tools", None, "A glass bottle, black dye and a feather. You write research with it. When the ink runs out, craft it with more black dye.", "th.book", 2, -1.5),
    Q("th.goggles", "item:thaumaturge:goggles_revealing", None, "Wear them to see what others cannot: nodes in the air, and what is inside jars. They also make arcane crafting cheaper.", "th.meter", 4, 3),
    Q("th.meter", "item:thaumaturge:thaumometer", None, "Four gold ingots and a glass pane at the Arcane Workbench. Hold it and look at blocks, animals and items to learn their &daspects&r. Scan everything: each new thing helps your research.\n"
      "The bar shows how much magic is in the air. A dark bar means &cflux&r, and that is trouble.", "th.workbench", 4, 1.5),
    Q("th.ore", "item:thaumaturge:ore_cinnabar", "Cinnabar and Amber ores", "&bCrush these ores in Create&r. Cinnabar, Amber and Quartz give more that way, with experience nuggets on top. Native clusters wash into nuggets.\n"
      "@card:create_thaumaturgy:crushing/ore_cinnabar", "a.crush", 0, 3, sh="hexagon", xp=40),
    Q("th.quick", "item:thaumaturge:quicksilver", None, "Heat two raw cinnabar in a Basin. You need this liquid metal for tubes and many tools. Smelting the ore works too.\n"
      "@card:convergence:mixing/quicksilver", ["th.ore", "b.basin"], 2, 3, xp=40),
    Q("th.amber", "item:thaumaturge:amber", None, "Crush the ore for more. Any amber will do in this pack, so it also makes Levitite and the Desert Eye.", "th.ore", 2, 4.5, opt=True),
    Q("th.table", "item:thaumaturge:table_wood*2", "Research Table", "Place two &eTables&r side by side and click one with your &eScribing Tools&r. Add paper. Here you combine aspects to solve research notes, and each one you finish opens new pages in your book.", "th.scribe", 4, -1.5),
    Q("th.workbench", "item:thaumaturge:arcane_workbench", None, "Sprinkle &bSalis Mundus&r on a crafting table. The new table can make magic items: put &bvis crystals&r in the slots around the grid and it takes the rest from the air.", "th.book", 2, 1.5, xp=50),
    Q("th.crucible", "item:thaumaturge:crucible", None, "Sprinkle &bSalis Mundus&r on a cauldron. Put it over fire and add water. When it boils, throw in items with the aspects your recipe needs, then the last item to finish it.\n"
      "Too much of anything turns into flux, so go slowly.", "th.meter", 6, 1.5, size=1.25),
    Q("th.brass", "item:create:brass_ingot", "Alchemical Brass", "Copper in the &6Crucible&r with some Instrumentum turns into brass. It is the same brass that Create mixes from copper and zinc, so every machine takes it.", "th.crucible", 8, 3),
    Q("th.thaumium", "item:thaumaturge:ingot_thaumium", None, "Study &eMetallurgy&r in your book. Then boil the right aspects in the crucible and throw in an iron ingot. It is harder than iron and loves enchantments.", "th.crucible", 8, 1.5, size=1.25, sh="hexagon", xp=70),
    Q("th.void", "item:thaumaturge:ingot_void", None, "The metal mends itself, but it comes from a bad place and it &cwarps&r your mind. The &5Void Eye&r takes two ingots.\n"
      "---\nThe crucible makes &cno ingot&r before your Thaumonomicon knows how. The way there: read the book the Crimson cultists carry, learn &eDiscovering Auromancy&r and &eAlchemical Metallurgy&r, and look at a Void Seed through your &eThaumometer&r. That opens &5Delving into the Eldritch&r and then &5Void Seeds&r.\n"
      "Now boil 10 Metallum and 5 Vitium and throw in the seed.", "th.thaumium", 10, 1.5, sh="hexagon"),
    Q("th.armor", "item:thaumaturge:thaumium_chest", "Thaumium armor", "Eight thaumium in the Mechanical Crafter. Better than iron, and it takes strong enchantments well.", "th.thaumium", 10, 3),
    Q("th.tube", "item:thaumaturge:tube", None, "Lay these between alembics and jars. They carry aspects as pipes carry water.", "th.crucible", 8, 0, opt=True),
    Q("th.jar", "item:thaumaturge:jar_normal", None, "Keeps one kind of aspect. Put a label on it so nothing else gets in.", "th.tube", 10, -0.5, opt=True),
    Q("th.alembic", "item:thaumaturge:alembic", None, "Put it on top of an &eEssentia Smelter&r. The smelter burns items down to aspects and the alembic collects them. Stack several to keep the kinds apart.", "th.tube", 10, -2),
    Q("th.vis", "item:thaumaturge:vis_relay", None, "Passes the power of an energized node through your base. Machines near a relay can use it.", "th.workbench", 8, -1.5),
    Q("th.matrix", "item:thaumaturge:infusion_matrix", None, "Build an altar: the matrix on top, a pedestal below it and more pedestals around. Your book shows the shape. &bSalis Mundus&r wakes it up.\n"
      "The main item goes in the middle, the others around it, and jars nearby give the aspects. Keep both sides the same, or things start to fly.", ["th.workbench", "th.thaumium"], 10, -3.5, size=1.25, xp=90),
    Q("th.golem", "item:thaumaturge:golem_builder", None, "Build the press as your book shows and use &bSalis Mundus&r on it. Choose what the golem is made of, its head, arms and legs. Then place it like any other item.", "th.matrix", 12, -3.5),
    Q("th.seal", "item:thaumaturge:seal_pickup", None, "Click a chest or a block with a seal to give your golems a job. This one makes them pick up what lies around.", "th.golem", 14, -3.5, opt=True),
    Q("th.grapple", "item:thaumaturge:grapple_gun", None, "Fires a hook on a rope that sticks to any block and pulls you there. Good for cliffs, and for getting out of holes.", "th.workbench", 4, -3.5, opt=True),
    Q("th.focus", "item:thaumaturge:focus_pouch", None, "Keeps the foci for your wand in one place, and you can wear it on your belt. Foci you swap out go back in by themselves.", "th.workbench", 6, -3.5, opt=True),
    Q("th.eldritch", "kill:thaumaturge:eldritch_guardian", "Eldritch Guardian", "You may meet one near a dark obelisk. It attacks from far away, so use cover and strike when it comes close. It drops strange things from another place.", "th.matrix", 12, -1.5, size=1.25, opt=True),
    Q("th.praetor", "kill:thaumaturge:cultist_leader", None, "Leads the Crimson cultists at their camps. Alone it is weak. Clear its guards first and it falls quickly.", "th.eldritch", 16, 1, opt=True),
    Q("th.ewarden", "kill:thaumaturge:eldritch_warden", None, "It waits in the last hall of one maze in four. Keep food ready, and mark the way back to the portal.", "th.hierophant", 16, -1, size=1.25, xp=200, opt=True),
    Q("th.egolem", "kill:thaumaturge:eldritch_golem", None, "A big stone guard, in the last hall of one maze in four. It is slow. Hit it, step back, and never let it corner you.", "th.hierophant", 18, -1, size=1.25, xp=200, opt=True),
    Q("th.hierophant", "item:thaumaturge:primordial_pearl", "The Heart of the Maze", "Infuse four &5Eldritch Eyes&r: each takes a mithril ingot. Set them in the altar of a dark obelisk, open the way with a caster that holds 100 vis, and step through. Find the key room, then the last hall, and beat what waits there. Everyone who fought gets a &5Primordial Pearl&r from the reliquary. Keep it: the last armor of the pack asks for one. Nothing before that needs the maze, so take your time.\n"
      "---\nEach maze has one master, and you never know which: a Warden, a Golem, a Crimson Portal, a nest of Taintacles or, in one maze of eight, the &5Eldritch Hierophant&r. "
      "He has 480 health. Up close he swipes at you, and from far away he throws spells. At half health he wakes up with a big blast, and from then on his swipes come in pairs.\n"
      "A beaten maze grows back after a while, with a new master.",
      ["th.eldritch", "th.matrix", "m.mithril"], 20, -1, size=1.5, sh="hexagon", xp=400),
    Q("th.taint", "kill:thaumaturge:taint_crawler", None, "Too much flux tears a hole in the world, and purple taint creeps out. Kill the crawlers and clean the ground. Watch the dark bar on your Thaumometer so it does not come back.", "th.thaumium", 12, 3, opt=True),
    # ---- Create: Thaumaturgy
    Q("tc.plating", "item:create_thaumaturgy:thaumium_plating", None, "Cut a thaumium ingot in a Stonecutter. A strong, dark metal for factories that run on magic.\n"
      "@img:st_thaumcreate",
      ["th.thaumium", "b.casing"], 0, 5.5, sh="hexagon", xp=60),
    Q("tc.casing", "item:create_thaumaturgy:arcane_casing", None, "Use a thaumium ingot on a greatwood log. A Deployer can do it too. All of the machines below start from this.", "tc.plating", 2, 5.5),
    Q("tc.assembler", "item:create_thaumaturgy:arcane_assembler", None, "An arcane workbench that works by itself. Give it rotation, vis and the recipe, and it keeps crafting.", "tc.casing", 4, 5.5, size=1.25),
    Q("tc.turbine", "item:create_thaumaturgy:thaumic_turbine", None, "Pipe &dPotentia&r into it and it turns a shaft at 32 RPM with 2048 SU. One point lasts two seconds, so keep a jar beside it.", "tc.casing", 4, 7),
    Q("tc.engine", "item:create_thaumaturgy:difference_engine", None, "Put it on top of your research table and spin it. Some of the aspects you use then cost nothing. Faster is better.", "tc.assembler", 6, 5.5, size=1.25, xp=90),
    Q("tc.ignis", "item:create_thaumaturgy:ignis_burner", None, "Infuse an Empty Blaze Burner to get this. It gives the great heat you need for netherite and other stubborn metals.", "tc.turbine", 6, 7, opt=True),
    Q("tc.crusher", "item:create_thaumaturgy:infernal_crusher", None, "Place two with one block between them and turn them towards each other, like Crushing Wheels. Near a relay with power it also smelts what it crushes.", "tc.engine", 8, 5.5, opt=True),
    Q("tc.drill", "item:create_thaumaturgy:thaumium_drill", None, "Works like a Mechanical Drill, but half again as fast. Put a few on your digging machine.", "tc.engine", 8, 7, opt=True),
    Q("th.exchange", "item:thaumaturge:salis_mundus", "The arcane exchange", "Make more of the dust that started it all. It is also the coin that your three kinds of magic trade in:\n"
      "In an Imbuement Chamber, &bSalis Mundus&r becomes &darcane essence&r, and arcane essence becomes a &5source gem&r.\n"
      "The &bcrucible&r makes a source gem from amethyst, or arcane essence from lapis.",
      ["th.crucible", "ar.imbue"], 6, 3, sh="hexagon", xp=80),
    Q("th.trophies", "check", "Trophies have aspects", "Hold up your &bThaumometer&r to boss drops, fossils and monster parts: they all teach you something. Melt the spares in the crucible. A &cvoid core&r is full of Vacuos, &6ignitium&r of Ignis.",
      "th.meter", 4, 4.2, icon="cataclysm:void_core", opt=True),
    # ---- Convergence Arcana (gen/modules/76b) and the parts Deployer API and Trading Floor switch on
    Q("th.arcana", "item:ars_nouveau:fire_essence", "Convergence Arcana", "Scan an Ars Nouveau or Iron's Spells table with your &bThaumometer&r. A new tab opens in your book.\n"
      "Its first page teaches this: throw a &dsource gem&r into a crucible with the right aspects and it becomes a fire, water, air or earth essence.", ["th.exchange", "th.meter"], 8, 4.5, sh="hexagon", xp=80),
    Q("th.cloth", "item:irons_spellbooks:magic_cloth", "Infused cloth", "Infuse Thaumaturge's &benchanted fabric&r with arcane essence. It takes half as much essence as the crafting table does.",
      ["th.arcana", "th.matrix"], 10, 4.5, opt=True),
    Q("tc.packager", "item:create_thaumaturgy:essentia_packager", None, "Puts essentia into Create packages, so your jars join the &6stock network&r. Add an Essentia Gauge and it orders more when a jar runs low.",
      ["tc.engine", "t.ticker"], 10, 5.5, sh="gear", xp=90),
    Q("tc.pech", "item:create_thaumaturgy:pech_trading_depot", None, "Set it where Pechs walk by. A belt brings what they like and another carries off what they give.", "tc.casing", 2, 7, opt=True),
], xp=40, accent=(110, 190, 220), icons=["thaumaturge:thaumonomicon", "create_thaumaturgy:thaumic_turbine"])

# ================================================================== IRON'S SPELLS
SCH = [("fire", "cataclysm:ignitium_ingot", "&6Fire"), ("ice", "cataclysm:black_steel_ingot", "&bIce"), ("lightning", "cataclysm:essence_of_the_storm", "&eLightning"),
       ("holy", "cataclysm:lacrima", "&fHoly"), ("ender", "cataclysm:void_core", "&5Ender"), ("blood", "cataclysm:cursium_ingot", "&4Blood"),
       ("evocation", "cataclysm:witherite_ingot", "&6Evocation"), ("nature", "ec_ad:lush_core", "&aNature"),
       ("cooldown", "cataclysm:sandstorm_in_a_bottle", "&3Cooldown"), ("protection", "cataclysm:ancient_metal_ingot", "&9Protection")]
# a Legendary Monsters drop does the same job (gen/modules/92b_boss_links.py)
ALT = {"ice": "Frozen Rune", "nature": "Nature Crystal", "cooldown": "Crystal of Sandstorm", "ender": "Portal Shard"}
art.strip("st_orbs", "Orb recipe", [("irons_spellbooks:upgrade_orb", "Base orb"), ("irons_spellbooks:fire_rune", "4 to 8 runes"), ("cataclysm:ignitium_ingot", "Trophy"),
          ("irons_spellbooks:fire_upgrade_orb", "School orb")], PUR)
qs = [
    Q("s.book", "item:irons_spellbooks:gold_spell_book", "Spell book tiers", "Bigger books hold more spells. Put your scrolls into this one at the Inscription Table.\n"
      "Better ones follow, in diamond and netherite, and some of the best are only found or won: the Necronomicon, Druidic, Blaze and Dragonskin books.", "m.book", 0, 0, size=1.5, sh="gear", xp=100),
    Q("s.scroll", "item:irons_spellbooks:scroll", None, "Find one, or write one at the Scroll Forge. Right-click casts it once. Put it in a book and you can cast it forever.", "s.book", 2, -2),
    Q("s.ink", "item:irons_spellbooks:rare_ink", None, "Better ink makes stronger scrolls. Mix uncommon ink with iron, arcane essence and an experience nugget, or take it from the mages who already have some.", "s.scroll", 4, -2),
    Q("s.focus", "check", "A focus for every school", "The focus decides the school of a scroll. You never have to wait for a lucky drop, because every school has one you can make: a &4Blood Vial&r from pressed raw meat, a &fDivine Pearl&r from gold and amethyst, a &bFrozen Bone&r, a &eLightning Bottle&r from the Tesla Coil.\n"
      "An Ars &dessence&r works as well: fire, water for ice, air for lightning, earth for nature, abjuration for holy, manipulation for ender and conjuration for evocation.\n"
      "@recipe:irons_spellbooks:divine_pearl", "s.scroll", 3, 2, icon="irons_spellbooks:blood_vial", opt=True),
    Q("s.unforged", "check", "Spells the forge can't write", "The Scroll Forge refuses three spells: &4Raise Hell&r, &6Fang Swirl&r and &aGoodberry&r. Write them at the &dEnchanting Apparatus&r with paper in the middle, or win the first from the Citadel's vault and the second from an ominous Dead King.\n"
      "&5Eldritch&r spells have to be learned first. Eight Ancient Knowledge Fragments and an echo shard make a manuscript, and each one teaches a spell. Fragments lie in old libraries, or Thaumaturge infuses them.", "s.focus", 1.5, 2, icon="irons_spellbooks:eldritch_manuscript", opt=True),
    Q("s.cooldown", "item:irons_spellbooks:cooldown_ring", None, "Four copper ingots and a scrap of mithril. You can cast the same spell again sooner.", "s.book", -2, -2),
    Q("s.staff", "item:irons_spellbooks:graybeard_staff", None, "Hold it and cast from the staff itself, with no book in your hand. Add nuggets to a stick and pour mana over it.", "s.book", -2, 0),
    Q("s.ice", "item:irons_spellbooks:ice_staff", None, "Search the captain's room of the Impaled Icebreaker, a ship stuck in the ice, for a Permafrost Shard. With a Frosted Helve it becomes a staff that makes ice spells stronger.", "s.staff", -4, 0, opt=True),
    Q("s.blood", "item:irons_spellbooks:blood_staff", None, "Dropped by the Dead King. It makes blood spells much stronger.", "s.staff", -4, -1.5, opt=True),
    Q("s.elixir", "item:irons_spellbooks:oakskin_elixir", None, "Mix oak logs into a drink in a Basin. Take it just before a fight and you can take more hits.", "s.book", 4, 2, opt=True),
    Q("s.pyro", "item:irons_spellbooks:pyromancer_chestplate", "Pyromancer set", "Craft a wizard robe with a fire rune. Every school has its own set: pyromancer, cryomancer, electromancer, priest, cultist, shadowwalker, plagued and archevoker. Choose the one whose spells you cast most.",
      "s.book", 0, 2, opt=True),
    Q("s.netherite", "item:irons_spellbooks:netherite_mage_chestplate", None, "Let a Deployer put netherite on your wizard robe, or use a Smithing Table. It protects like netherite and still helps your spells.", "s.pyro", -2, 2, opt=True),
    Q("s.rapier", "item:irons_spellbooks:amethyst_rapier", None, "A light blade that hits fast. Chain and amethyst go onto weapon parts on an assembly line.", "s.pyro", -2, 3.5, opt=True),
    Q("s.orbs", "check", "School orbs", "Every school has an &dUpgrade Orb&r that makes its spells stronger. There are two ways: an Upgrade Orb with &eeight runes&r of that school, or fewer runes and one trophy from a boss or beast.\n"
      "With a trophy it takes seven runes by hand. &6A Mechanical Mixer needs only four&r.\nPut the finished orb on your armor or book at the Arcane Anvil.\n"
      "@img:st_orbs\n"
      "@card:irons_spellbooks:fire_upgrade_orb\n---\nWithout a trophy:\n@card:convergence:irons_original/fire_upgrade_orb", ["m.orb", "m.rune"], 6, 0, size=1.5, sh="hexagon", icon="irons_spellbooks:upgrade_orb", xp=100),
]
for i, (sch, trophy, nm) in enumerate(SCH):
    qs.append(Q(f"s.orb.{sch}", f"item:irons_spellbooks:{sch}_upgrade_orb", f"{nm} orb".replace("&", "&"), f"Craft or mix an Upgrade Orb with {sch.title()} Runes and &6{trophy.split(':')[1].replace('_', ' ')}&r{', or a &6' + ALT[sch] + '&r from Legendary Monsters' if sch in ALT else ''}.\n"
                + (f"@card:irons_spellbooks:{sch}_upgrade_orb" if i < 3 else ""), "s.orbs", 8.5 + (i % 5) * 1.8, -2 + (i // 5) * 2.6, xp=120))
qs += [
    Q("s.catacombs", "kill:irons_spellbooks:catacombs_zombie", None, "They come in groups in the Catacombs. Fight in the doorway and keep something with fire ready.", "s.orb.blood", 14, -4.2, opt=True),
    Q("s.apoth", "kill:irons_spellbooks:apothecarist", None, "It throws potions at you. Get close quickly, and take the brews and ink it leaves behind.", "s.ink", 6, -3.8, opt=True),
    Q("s.pyromancer", "kill:irons_spellbooks:pyromancer", None, "A mage who throws fire. Drink Fire Resistance first and it can hardly hurt you. It may drop its robes.", "s.pyro", -2, 5, opt=True),
]
chapter("spells", "&5Spellcraft: Iron's Spells", "irons_spellbooks:upgrade_orb", "magic", "Books, schools, orbs, accessories", qs, xp=40, accent=PUR,
        icons=["irons_spellbooks:iron_spell_book", "irons_spellbooks:upgrade_orb"], links=[("m.arcaneingot", 3, -1), ("m.mana", -1, -3.7)])

# ================================================================== CREATE: WIZARDRY
chapter("wizardry", "&dCreate: Wizardry", "create_wizardry:arcane_casing", "magic", "Mana pipes, mithril, casters", [
    Q("wz.casing", "item:create_wizardry:arcane_casing", "Wizardry Casing", "Use an Arcane Ingot on a &6Brass Casing&r, or let a Deployer do it. This frame starts every machine in this chapter.", ["m.essence", "b.casing"], 0, 0, size=1.25, xp=50),
    Q("wz.pipe", "item:create_wizardry:arcane_pipe", None, "These carry liquid mana. Cover long lines with Arcane Sheets: bare pipes lose mana on the way, and a long leak can end badly.", "wz.casing", 2, -1.5),
    Q("wz.pump", "item:create_wizardry:arcane_pump", None, "Put it between two pipes and turn it. The arrow shows where the mana goes.", "wz.pipe", 4, -1.5),
    Q("wz.siphon", "item:create_wizardry:mana_siphon", None, "Stand right next to it and it draws mana out of you and into a tank, from everyone there at once. A wrench widens its reach to 3 blocks, and faster rotation draws faster, up to 160 RPM. If you run dry, it leaves you alone for 15 seconds. It pulls from spellcasting mobs too. Mana Crystals grow on it, and they give cheap arcane essence.", ["wz.pump", "wz.sheet"], 6, -1.5),
    Q("wz.condenser", "item:auric:mana_condenser", None, "Turns Source into liquid mana, one for one: 1,000 Source fill a bucket. Put it within five blocks of a Source Jar. It fills a tank right below it, or pull the mana out with Arcane Pipes.\n"
      "It handles 50 Source per second, about what two &dAuric Sourcelinks&r make. Redstone turns it off, and mana never turns back into Source.\n@recipe:auric:mana_condenser", ["wz.sheet", "ar.jar"], 6, 3, opt=True),
    Q("wz.bucket", "item:create_wizardry:mana_bucket", None, "Take it from your siphon's tank. Mana makes runes, staffs and arcane ingots under a Spout.", "wz.pipe", 4, 0, opt=True),
    Q("wz.mithril", "item:create_wizardry:crushed_mithril", None, "Crush raw mithril for more metal. Smelt it for scraps, or wash it into nuggets: the &dEnchanting Apparatus&r needs four.", "wz.casing", 2, 1.5, sh="hexagon"),
    Q("wz.nugget", "item:create_wizardry:mithril_nugget", None, "Wash Crushed Mithril with a fan. You get nuggets, and with luck a bit of arcane essence.", "wz.mithril", 4, 1.5, opt=True),
    Q("wz.sheet", "item:create_wizardry:arcane_sheet", None, "Press an Arcane Ingot flat. You need these for pipes, pumps and the siphon.", "wz.mithril", 4, 3),
    Q("wz.caster", "item:create_wizardry:blaze_caster", None, "A Blaze that has learned to cast. Give it a scroll and fill it with mana. It can stand guard by itself or wait for your signal.", "wz.sheet", 6, 3, size=1.25, xp=70),
    Q("wz.channeler", "item:create_wizardry:channeler", None, "Lightning has to strike it, and it catches the bolt as a liquid. A charged creeper nearby works too. One bucket turns a copper block into an &eEnergized Core&r.\nA &eLightning Bottle&r goes into it.", ["wz.sheet", "e.bottle"], 6, 1.5),
    Q("wz.scone", "item:create_wizardry:casters_scone", None, "Food for wizards: it fills you and gives back mana.", "wz.bucket", 6, 0, opt=True),
    Q("wz.block", "item:create_wizardry:arcane_block", None, "Nine ingots in one block. Good for storage, and it looks grand in a tower.", "wz.casing", 0, 2, opt=True),
], xp=40, accent=PUR, icons=["create_wizardry:arcane_casing", "create_wizardry:blaze_caster"])

# ================================================================== IRON'S ARTIFICE
art.strip("st_guns", "Gun parts", [
    ("irons_artifice:simple_mechanical_components", "Parts"), ("irons_artifice:flintlock", "Flintlock"), ("irons_artifice:blackpowder", "Blackpowder"),
    ("irons_artifice:bullet", "Bullet"), ("irons_artifice:clockwork_rifle", "Rifle")], (200, 150, 90))
chapter("artifice", "&6Iron's Artifice", "irons_artifice:mechanical_components", "magic", "Magi-tech firearms and modifiers", [
    Q("ia.parts", "item:irons_artifice:simple_mechanical_components", None, "Eight copper sheets around some blackpowder, in the Mechanical Crafter. The first guns are built from this.\n"
      "@img:st_guns", "ia.powder", 0, 0, size=1.25, xp=40),
    Q("ia.powder", "item:irons_artifice:blackpowder", None, "Mix gunpowder, two charcoal and redstone in a Basin. Make plenty: every gun and bullet needs it.", "b.sheet", -2, 0),
    Q("ia.bullet", "item:irons_artifice:bullet", None, "Let a Deployer put blackpowder into an iron, copper or brass sheet. You cannot make them by hand. They also fill Immersive Engineering cartridges.", "ia.parts", 4, -1.5),
    Q("ia.box", "item:irons_artifice:bullet_box", None, "Carries your bullets, so your bag stays free. Guns load from it.", "ia.bullet", 6, -1.5, opt=True),
    Q("ia.flint", "item:irons_artifice:flintlock", None, "Your first gun. Load it with &eX&r, aim and fire. One shot, then a long reload, so make it count.", "ia.parts", 2, 1.5),
    Q("ia.musket", "item:irons_artifice:musket", None, "Slower than the pistol but it reaches much farther. Shoot, step back, reload.", "ia.flint", 4, 1.5),
    Q("ia.six", "item:irons_artifice:six_shooter", None, "Six quick shots before you reload. It is best up close.", "ia.mech", 4, 3),
    Q("ia.blunder", "item:irons_artifice:blunderbuss", None, "Fires a cloud of shot. Let them come near, then pull the trigger.", "ia.musket", 6, 1.5, opt=True),
    Q("ia.mech", "item:irons_artifice:mechanical_components", None, "A block of iron, chains and redstone around your first parts. The fast guns need this.", "ia.flint", 6, 3, size=1.25),
    Q("ia.rifle", "item:irons_artifice:clockwork_rifle", None, "Netherite, steel and Clockwork Components in the Mechanical Crafter. It fires again and again, far and hard: the best gun of this chapter.", ["ia.mech", "e.cap", "ie.steel"], 8, 3, size=1.5, sh="gear", xp=100),
    Q("ia.lead", "item:irons_artifice:lead_core_modifier", None, "Hold a gun and press &eAlt + X&r to fit it. Lead hits harder. There are more to find and make: steel core, voltaic core, soulfire coin and fairy dust.", "ia.bullet", 6, -3, opt=True),
    Q("ia.hat", "item:irons_artifice:cowboy_hat", None, "Two bullets on a leather cap. There is a tricorne as well. Yee.", "ia.bullet", 0, 3, opt=True),
    # not the Gunslinger: that creature is in the mod, but nothing ever brings it into a world
    Q("ia.gunslinger", "kill:minecraft:drowned~{DeathLootTable:'irons_artifice:entities/drowned_pirate'}", "Drowned Pirates", "Some treasure is still guarded. Open a chest of &6buried treasure&r, the treasure chest of a &6shipwreck&r or the chest of a big &6ocean ruin&r, and one time in four its dead crew comes back for it, guns in hand.\n"
      "Take cover, wait until they reload and strike then. They carry powder, emeralds, gold and now and then a diamond.", "ia.musket", 8, 0, opt=True, icon="irons_artifice:tricorne"),
    Q("ia.illificer", "kill:irons_artifice:illificer", None, "An illager with a gun and no patience. He leads about every second &6illager patrol&r and comes along on raids. Bring a shield and get close fast.", "ia.gunslinger", 10, 0, size=1.25, hvis=True),
], xp=40, accent=(200, 150, 90), icons=["irons_artifice:clockwork_rifle", "irons_artifice:flintlock"])
