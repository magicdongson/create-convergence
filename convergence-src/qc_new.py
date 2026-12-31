"""Quest chapters for The Upfall, Enchantment Industry, the two magic cooking mods and Naturalist."""
from quest_engine import *  # noqa
U, E, A, F, N, S = "upfall:", "create_enchantment_industry:", "arsdelight:", "farmers_spell:", "naturalist:", "irons_spellbooks:"

art.strip("st_upfall", "Above netherite", [(U + "nimbusite_ingot", "Nimbusite"), (U + "levitite_ingot", "Sky Levitite"), (U + "kairite_gear", "Kairite")], (130, 205, 250))
chapter("upfall", "&bThe Upfall", U + "skyward_key", "world", "Where the sky falls upward", [
    Q("uf.compass", f"item:{U}updraft_compass", None, "Follow it to the nearest updraft, a column of mist. Walk in and it carries you up. A &6Gimbal Sensor&r sits in the middle.", ["uf.nimb", "k.gimbal"], 8, -3),
    Q("uf.flask", f"item:{U}nimbus_flask", None, "Falling? Use it. A small cloud appears under your feet. Always keep one in your hotbar.", "uf.enter", 4, -2),
    Q("uf.berry", f"item:{U}cloudberry", None, "Pick them from the bushes on the islands. They work in any recipe that takes berries.", "uf.enter", 4, 2),
    Q("uf.tart", f"item:{U}cloudberry_tart", None, "Three cloudberries, sugar, an egg and wheat.", "uf.berry", 4, 4, opt=True),
    Q("uf.graze", f"item:{U}cooked_skygrazer_meat", None, "Hunt a Skygrazer and cook the meat. Any recipe that takes beef takes this too.", "uf.berry", 2, 4, opt=True),
    Q("uf.hamlet", "adv:upfall:upfall/cloud_hamlet", "Cloud Hamlets", "Look for lights above the cloud sea. The Loftkin live there and like to trade. They may have the Nimbusite template you need.", "uf.enter", 2, 2, icon=U + "cloud_lantern", xp=60),
    Q("uf.nimb", f"item:{U}nimbusite_ingot", None, "Mine it with a &6netherite pickaxe&r. Crush the ore for more.\n"
      "@card:convergence:crushing/upfall_nimbusite_ore", "uf.enter", 6.5, 0, size=1.25, sh="hexagon", xp=150),
    Q("uf.ntemp", f"item:{U}nimbusite_upgrade_smithing_template", None, "Search Drifting Ruins and Pearl Aeries, or buy it from a Loftkin. Copy it with seven diamonds and a Pearlstone.", "uf.hamlet", 0, 3, xp=100),
    Q("uf.narmor", f"item:{U}nimbusite_chestplate", "Nimbusite Armor", "A netherite chestplate, the template and a Nimbusite Ingot at a Smithing Table. Your first step above netherite.", ["uf.nimb", "uf.ntemp"], 6.5, 5.5, size=1.25, sh="gear", xp=250),
    Q("uf.kairite", f"item:{U}kairite_gear", None, "Go to the Rustworks and watch the ore. Hit it &6at the moment it flares&r and it drops a whole gear. If you miss you get dust, and nine dust make a gear as well. The &dCreative Blaze Cake&r takes one gear, so keep it.", "uf.enter", 6, -5, xp=80),
    Q("uf.mask", f"item:{U}veil_mask", None, "Find the blueprint in a Stalled Engine. Join it with an iron helmet and a Kairite Gear at a Smithing Table. Now you can breathe in Veil Gas.", "uf.kairite", 8, -5, xp=80),
    Q("uf.watch", f"item:{U}phase_watch", None, "The same again with a clock. It shows what hour it is for the Chronospire, a tower that turns with the day.", "uf.kairite", 6, -7),
    Q("uf.glass", f"item:{U}rewinding_hourglass", None, "Solve the puzzles in a Chronospire and open its vault at the top.", "uf.watch", 8, -7, xp=150),
    Q("uf.shard", f"item:{U}levitite_shard", None, "Find the rare Gilded Ridge and bring a &6Nimbusite pickaxe&r. This is not the crystal from your airship, but a mixer can turn one into the other.\n"
      "@card:convergence:mixing/levitite_from_sky_shard",
      "uf.nimb", 9, 0, xp=150),
    Q("uf.lev", f"item:{U}levitite_ingot", None, "Four shards and four Nimbusite by hand. A superheated mixer needs only three of each.\n"
      "@card:convergence:mixing/sky_levitite", "uf.shard", 11, 0, size=1.25, sh="hexagon", xp=200),
    Q("uf.larmor", f"item:{U}levitite_chestplate", "Sky Levitite Armor", "Take your Nimbusite chestplate, an ingot and the template to a Smithing Table. The template hangs in an Inverted Observatory, under the Hanging Roots.", ["uf.lev", "uf.narmor"], 11, 5.5, size=1.5, sh="gear", xp=400),
    Q("uf.quantum", f"item:{U}quantum_pedestal", None, "Find the blueprint in a Shifting Vault. Join it with a Pedestal and a Quantum Stone, then use it to give your Sky Levitite gear new powers.", "uf.lev", 13, 0, xp=200),
    Q("uf.sceptre", f"item:{U}gravity_sceptre", None, "Search the keep of a Pearl Aerie. With this in your hand, the ceiling is a floor.", "uf.compass", 10, -3, xp=150),
    Q("uf.fold", f"item:{U}fold_shard*4", None, "Find a Tilted Reliquary. Small cubes float around it, and each has a chest with a shard. You need four.", "uf.lev", 11, -2.5, xp=150),
    Q("uf.warden", f"kill:{U}fold_warden", None, "Set your four shards in the sockets and the Warden wakes up. Bring your best armor and a way to stop a fall. It drops the &dFold Anchor&r.", "uf.fold", 13, -2.5, size=2.0, sh="gear", icon=U + "fold_anchor", xp=600),
    Q("uf.heart", f"item:{U}fold_heart", None, "Take it from the Warden when it falls. It is still turning.", "uf.warden", 15.5, -2.5, xp=300),
    Q("uf.source", f"item:{U}lumen_shard", None, "Break the crystal clusters in a Crystal Grotto. An Imbuement Chamber turns one into a &dSource Gem&r with half the usual Source.\n"
      "@card:convergence:imbuement/source_gem_from_lumen_shard", "uf.enter", 2, -2),
], xp=60, accent=(130, 205, 250), icons=[U + "skyward_key", U + "nimbusite_ingot"],
   links=[("uf.enter", 3.0, 1.5, {"shape": "gear", "size": 1.75})])

art.strip("st_xp", "Liquid experience", [(E + "experience_bucket", "Experience"), (E + "enchanting_template", "Template"), (E + "experience_cake", "Enchanting Cake")], (150, 225, 70))
chapter("xpworks", "&aEnchantment Industry", E + "blaze_enchanter", "tech", "Liquid experience and enchanting Blazes", [
    Q("ei.grind", f"item:{E}mechanical_grindstone", None, "Turn it with a shaft and drop experience nuggets on top. They become a liquid. It also takes enchantments off gear and polishes like sandpaper.", "b.brass", 0, 0, size=1.25, sh="hexagon"),
    Q("ei.xp", f"item:{E}experience_bucket", None, "Your crushers already give you experience nuggets. Send them to the grindstone, then pipe the liquid into a tank.\n"
      "@img:st_xp", ["ei.grind", "b.tank"], 2, 0, size=1.5, sh="gear", xp=60),
    Q("ei.hatch", f"item:{E}experience_hatch", None, "Put it on a tank and click it. Your levels go in, and you can take them out again. Fill it before you do something dangerous.", "ei.xp", 2, 2),
    Q("ei.lantern", f"item:{E}experience_lantern", None, "Hang it in your mob farm. It drinks the experience on the ground. Do not stand too close, because it drinks yours as well.", "ei.hatch", 4, 2),
    Q("ei.template", f"item:{E}enchanting_template", None, "Press a block of experience flat. Enchant this instead of your sword, then put it on the sword when you like the result.", "ei.xp", 4, 0),
    Q("ei.upgrade", "item:create_dragons_plus:blaze_upgrade_smithing_template", None, "Seven blaze rods, a Sturdy Sheet and netherrack in the Mechanical Crafter. After the first, you can copy it by hand.\n"
      "@card:convergence:mechanical_crafting/blaze_upgrade", ["b.burner", "b.crafter", "b.sturdy"], 4, -2, sub="Create: Dragons Plus"),
    Q("ei.enchanter", f"item:{E}blaze_enchanter", None, "Upgrade a Blaze Burner with the template and an Enchanting Table. Feed it liquid experience and it enchants what the belt brings.", ["ei.template", "ei.upgrade"], 6, 0, size=1.5, sh="gear", xp=120),
    Q("ei.forger", f"item:{E}blaze_forger", None, "Upgrade a Blaze Burner with the template and an &dArcane Anvil&r. It joins and repairs gear, and the price never goes up.", ["ei.enchanter", "m.anvil"], 8, 0, size=1.25, sh="hexagon", xp=150),
    Q("ei.printer", f"item:{E}printer", None, "A Spout, a brass sheet and an &dInscription Table&r. Give it a book to copy and liquid experience for ink. It also copies enchanted books, name tags and train schedules.\n"
      "@card:create_enchantment_industry:crafting/printer", ["ei.xp", "m.table", "b.spout"], 0, 2, xp=80),
    Q("ei.cake", f"item:{E}experience_cake", None, "Pour a bucket of liquid experience over the cake. Feed it to a Blaze Forger and it can go past the usual limits. &cPut a Lightning Rod nearby.", "ei.forger", 10, 0, size=1.25, sh="gear", xp=200),
], xp=50, accent=(150, 225, 70), icons=[E + "experience_cake", E + "experience_bucket"])

art.strip("st_mcook", "Cook with magic", [(F + "alchemist_pot", "Arcane Pot"), (A + "wilden_meat", "Wilden"), (F + "dragon_pizza", "Dragon Pizza")], (235, 130, 200))
chapter("mcook", "&dThe Enchanted Kitchen", F + "alchemist_pot", "magic", "Magic mods meet Farmer's Delight", [
    Q("ek.intro", "check", "Two Kinds of Magic Food", "Your two schools of magic both have a kitchen. Go right for &dArs Nouveau&r: pods, bark and Wilden meat. Go down for &5Iron's Spells&r: an arcane pot that cooks with scrolls.\n"
      "@img:st_mcook",
      "x.pot", 0, 0, size=1.5, sh="gear", icon=F + "alchemist_pot", xp=40),
    Q("ek.bark", f"item:{A}flourishing_bark", None, "Put a green archwood log on the board and use an &6axe&r on it. Each colour of tree gives its own bark.", ["ek.intro", "ar.gem"], 2, 0),
    Q("ek.jam", f"item:{A}activated_mendosteen_jam", None, "Two Mendosteen pods, cascading bark and sugar in the stockpot. Have a glass bottle ready.", "ek.bark", 4, 0),
    Q("ek.jelly", f"item:{A}mendosteen_jelly", None, "Place it where people fall. They bounce.", "ek.jam", 6, 0, opt=True),
    Q("ek.soup", f"item:{A}arch_soup", None, "One bark of each of the four colours in the stockpot. It tastes of everything at once.", "ek.bark", 2, -2),
    Q("ek.wilden", f"item:{A}wilden_meat", None, "Kill a &6Wilden Hunter&r with a knife in your hand. They come out at night near their dens.", "ek.bark", 4, -2, xp=60),
    Q("ek.stew", f"item:{A}wilden_stew", None, "Wilden meat, tomato, onion, cabbage and horn powder in the stockpot. You get more mana, faster mana and stronger spells. A Millstone gives twice as much powder.\n"
      "@card:convergence:milling/wilden_horn", "ek.wilden", 6, -2, xp=80),
    Q("ek.chimera", f"item:{A}chimera_meat", None, "Strike the last blow on the &cWilden Chimera&r with a knife. An axe gets you its horn instead.", ["ek.wilden", "ar.ritual"], 4, -4, xp=120),
    Q("ek.honey", f"item:{A}honey_glazed_chimera", None, "Chimera, rice, Arch Sauce, honey and berries in the wok. One pot feeds a whole party of mages.", "ek.chimera", 6, -4, size=1.25, sh="gear", xp=200),
    Q("ek.eknife", f"item:{A}enchanters_knife", None, "Put a diamond kitchen knife in the Enchanting Apparatus with a diamond, a gold block and a Source Gem block. Then set a spell on it at the Scribe's Table: every hit casts it.", ["ek.bark", "ar.apparatus"], 0, -2, xp=100),
    Q("ek.pot", f"item:{F}alchemist_pot", None, "Arcane ingots and hogskin around a stockpot. When it cooks, its steam calls &dFoodgeists&r. Be nice to them.", ["ek.intro", "m.arcaneingot"], 0, 2, size=1.25, sh="hexagon", xp=80),
    Q("ek.season", f"item:{F}foodgeist_seasoning", None, "Give a Foodgeist something good to eat. It thanks you with this.", "ek.pot", 2, 2, xp=80),
    Q("ek.cheese", f"item:{F}foodgeist_cheese", None, "Seasoning and milk in the Alchemist Pot.", "ek.season", 4, 2),
    Q("ek.mithril", f"item:{F}mithril_cheese", None, "Wrap the cheese in four scraps of mithril. It sounds silly until you see the knives.", ["ek.cheese", "m.mithril"], 6, 2, xp=80),
    Q("ek.scrap", f"item:{F}decrepit_scrap", None, "Beat the Citadel Keepers. They drop it.", "ek.pot", 4, 4, xp=80),
    Q("ek.mknife", f"item:{F}mithril_knife", None, "Mithril Cheese and a Decrepit Scrap. Four elemental knives start from this one.", ["ek.mithril", "ek.scrap"], 8, 2, size=1.25, sh="hexagon", xp=120),
    Q("ek.pizza", f"item:{F}dragon_pizza", None, "Dragon's breath, Foodgeist Cheese and dough in the Alchemist Pot, served on dragonskin.", "ek.cheese", 4, 0.75, opt=True, xp=100),
    Q("ek.rune", f"item:{F}glutton_rune", None, "Eight seasonings around a Blank Rune.", ["ek.season", "m.rune"], 2, 4, xp=100),
    Q("ek.ring", f"item:{F}foodgeist_ring", None, "You eat twice as fast, and good food fills your mana. Press &eG&r to put it on.", "ek.rune", 2, 6, xp=120),
    Q("ek.orb", f"item:{F}upgrade_orb_gluttony", None, "Eight Glutton Runes around an Upgrade Orb. Eating is a school of magic now.", ["ek.rune", "m.orb"], 0, 6, size=1.25, sh="gear", xp=200),
    Q("ek.beet", f"item:{F}amethyst_beetroot", None, "Let a Deployer use an Amethyst Shard on beetroot seeds. Plant them on amethyst or calcite.\n"
      "@card:convergence:deploying/amethyst_beetroot_seeds", "ek.pot", -2, 2),
    Q("ek.burger", f"item:{F}amethyst_burger", None, "Bread, Amethyst Beetroot, a golden carrot and holy butter. For the butter, put a scroll with a &eHoly&r spell in the pot.", "ek.beet", -2, 4, opt=True),
    Q("ek.egg", f"item:{F}icy_egg", None, "Ice Spiders and Strays drop it. Keep it cold.", "ek.pot", 0, 4),
], xp=40, accent=(235, 130, 200), icons=[F + "alchemist_pot", A + "wilden_meat"])

art.strip("st_animals", "Wild things", [(N + "antler", "Antler"), (N + "fur", "Fur"), (N + "butterfly", "Butterfly")], (150, 200, 90))
chapter("animals", "&2Naturalist", N + "antler", "world", "47 animals: what they give, and what it is for", [
    Q("an.intro", "check", "Wild Neighbours", "You are not alone out here. Deer walk in the woods, lions in the savanna and whales in the sea. Most of them leave you in peace. Keep away from grown bears, tigers and hippos: only their babies can become your friends.\n"
      "@img:st_animals",
      "w.start", 0, 0, size=1.5, sh="gear", icon=N + "butterfly", xp=30),
    Q("an.net", f"item:{N}capture_net", None, "Bamboo and string. Right-click a butterfly, a bird or another small animal to catch it.", "an.intro", 2, 0),
    Q("an.fly", f"item:{N}butterfly", None, "Catch one with your net and let it go in your garden.", "an.net", 4, 0, opt=True),
    Q("an.goop", f"item:{N}glow_goop", None, "Catch fireflies at night, or bake glow berries. Mix it with ink to make glow ink.\n"
      "@card:convergence:mixing/glow_ink", "an.net", 4, 2),
    Q("an.hide", f"item:{N}hide", None, "Boars, elephants and rhinos drop it. Wash it with a fan and you have leather, without a cow.\n"
      "@card:convergence:splashing/hide", "an.intro", 0, 2),
    Q("an.sack", f"item:{N}knapsack", None, "Three hides. Use it on a small animal, walk home and let it out there.", "an.hide", 2, 2),
    Q("an.fur", f"item:{N}fur", None, "Bears, lions and mammoths have it. Make &bSnow Gear&r from it and you need no wool.\n"
      "@card:convergence:snow_chestplate_from_fur", "an.hide", 0, 4, size=1.25, sh="hexagon", xp=40),
    Q("an.antler", f"item:{N}antler", None, "Deer drop them. A Millstone makes bone meal from them.\n"
      "@card:convergence:milling/antler", "an.intro", -2, 0),
    Q("an.venison", f"item:{N}cooked_venison", None, "Cook deer meat. It works in every recipe that takes beef.", "an.antler", -4, 0),
    Q("an.stew", "item:farmersdelight:beef_stew", "Hunter's Stew", "Make a beef stew without beef. Venison, bushmeat and mammoth all work.", ["an.venison", "x.pot"], -4, 2, sub="Farmer's Delight"),
    Q("an.mammoth", f"item:{N}cooked_mammoth_meat", None, "Go where it snows and bring friends. One mammoth feeds you all.", "an.venison", -4, -2, xp=60),
    Q("an.fat", f"item:{N}fat", None, "From boars, mammoths and whales. Heat it with string in a Basin and you have candles.\n"
      "@card:convergence:mixing/fat_candle", "an.intro", -2, 2),
    Q("an.gland", f"item:{N}scorpion_poison_gland", None, "Kill a scorpion in the desert or the jungle. The sting is a focus for the &2Nature Rune&r.", "an.intro", 0, -2, xp=40),
    Q("an.tooth", f"item:{N}tooth", None, "Lions, sharks and alligators have plenty. Getting one is the hard part.", "an.gland", 2, -2, opt=True),
    Q("an.pets", "adv:minecraft:husbandry/tame_an_animal", "Best Friends", "Hold out the right food and right-click. Smoke means no, hearts mean yes, so bring a stack. What you tamed never despawns and follows you; right-click it with an empty hand to make it sit.\n"
      "&eWolf&r: bones, 1 in 3. It fights beside you.\n&eCat&r: raw cod or salmon, 1 in 3. Stand still. It keeps creepers and phantoms away.\n&eParrot&r: seeds, 1 in 10. It rides on your shoulder. Never give it a cookie.\n"
      "---\n&eHorse, donkey, mule, llama, zebra&r: climb on with an empty hand until it stops throwing you off. Food makes that quicker. A zebra is wild at heart and takes the longest. Better Horses in The Wilds tells you more.\n"
      "&eFox&r: breed two wild ones with sweet berries. The kit trusts you and bites what hurts you.\n&eOcelot&r: raw fish makes it trust you, but it does not follow.\n"
      "&eAllay&r: give it an item, and it brings you more of the same.\n---\nOther creatures are explained where you meet them: dinosaurs in Fossils & Beasts, the great beasts in Ancient Beasts, pets of the bosses with their bosses, spirits in Occultism, helpers in Ars Nouveau. "
      "A &cGhost&r of a cemetery is yours after three glowstone dust.\nNothing from Undead Revamped, Nature's Spirit or the Upfall can be tamed.",
      "an.intro", 4, -2, size=1.25, sub="How taming works", icon="minecraft:bone", xp=40),
    Q("an.whistle", f"item:{N}whistle", None, "Copper and string. Use it on a pet of Naturalist: it follows you, or roams on its own.\n---\n&6Tame them grown:&r\n"
      "&eCapybara&r: melon slices, 2 in 3.\n&eRat&r: bread, 7 in 10. Catch your rat with a Capture Net and let it out on a chest: it harvests the crops around and fills the chest.\n"
      "&eHedgehog&r: sweet or glow berries, 1 in 2.\n&eTortoise&r: dandelions, bamboo, cactus or brown mushrooms, 1 in 3.\n&eLizard&r: spider eyes, 1 in 3.\n"
      "&eCrab&r: tropical fish, 1 in 3. It fights for you.\n&eSnake&r: rabbit or spider eyes, 1 in 2. It fights for you.\n&eBird&r: throw seeds on the ground near it, 1 in 10. It sits on your head and slows your fall.\n"
      "---\n&6Tame them as babies.&r A grown one never listens, and its parents attack, so get the baby alone.\n"
      "&eBear&r: salmon, venison, honeycomb or sweet berries, 1 in 3. It guards you.\n&eLion, tiger&r: any meat, 1 in 3. They guard you.\n&eHippo&r: a whole melon, always works. It guards you.\n"
      "&eDuck&r: raw fish, 1 in 3.\n&eOstrich&r: seeds, always works. Saddle it when it is grown.\n&eGiraffe&r: apples or hay, 1 in 3. Ride it without a saddle.\n"
      "&eElephant, mammoth&r: five cakes. Grown up, it takes a saddle and a chest with 25 slots.\n"
      "---\nThe same food heals a pet. A dye changes the colour of your bear, bird, duck, capybara, hedgehog, lizard or ostrich.\n&eAnts&r: set down a &6Queen Ant&r and the hill she builds is yours. Its workers defend you nearby.",
      "an.pets", 6, -2, opt=True),
    Q("an.bear", "adv:convergence:bear_friend", "Bear With Me", "Tame a Bear or a Black Bear. Only a baby listens, and its parents attack, so get it alone. Feed it salmon, venison, honeycomb or sweet berries: each has a 1 in 3 chance. Grown up, it guards you.",
      "an.pets", 6, 0, sub="Only as a baby", icon=N + "fur", xp=40),
    Q("an.bearhide", "item:beararmor:hide_bear_armor", None, "Two bear furs and four leather. Right-click your own grown bear to put it on. It gives 4 armor and holds 160 points of damage; each blow wears it by a quarter of its damage.\n"
      "Leather or fur on the bear mends a quarter. Shears take the armor off. If the bear dies, the armor drops.\n@recipe:beararmor:hide_bear_armor\n"
      "---\nFive iron plates around it make &6Iron Bear Armor&r: 7 armor, 320 points. Steel and Netherite follow in Lead, Silver and Alloys.\n@recipe:beararmor:iron_bear_armor",
      ["an.bear", "an.fur"], 6, 4, xp=40, nxt="al.bear"),
], xp=25, accent=(150, 200, 90), icons=[N + "antler", N + "butterfly"])
