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
    Q("ar.gem", "item:ars_nouveau:source_gem", None, "Source is the mana of Ars Nouveau. Crushing an &bAmethyst Block&r in Create turns part of it into Source Gems; you also find them in amethyst geodes.\n"
      "@card:convergence:crushing/amethyst_block_source\n@img:st_ars", "a.crush", 0, 0, size=1.25, sh="hexagon", sub="Crystallised mana", xp=30),
    Q("ar.notebook", "item:ars_nouveau:worn_notebook", None, "Ars' in-game guidebook. Keep it handy: every glyph and ritual is described in it.", "ar.gem", 0, -2.5),
    Q("ar.jar", "item:ars_nouveau:source_jar", None, "Stores Source. Place a jar next to sources and links and your machines will draw from it.", "ar.gem", 2, 1.5),
    Q("ar.volcanic", "item:ars_nouveau:volcanic_sourcelink", None, "A Sourcelink that eats burning fuel and gives Source. Place a jar nearby.", "ar.jar", 4, 1.5),
    Q("ar.agro", "item:ars_nouveau:agronomic_sourcelink", None, "Feeds on crops. Fits nicely beside a Farmer's Delight farm.", "ar.volcanic", 4, 3.2, opt=True),
    Q("ar.vitalic", "item:ars_nouveau:vitalic_sourcelink", None, "Draws Source from dying creatures.", "ar.volcanic", 6, 3.2, opt=True),
    Q("ar.mycelial", "item:ars_nouveau:mycelial_sourcelink", None, "Eats food. Put your spare Delight dishes to use.", "ar.agro", 8, 3.2, opt=True),
    Q("ar.alch", "item:ars_nouveau:alchemical_sourcelink", None, "Turns unwanted potions into Source.", "ar.vitalic", 10, 3.2, opt=True),
    Q("ar.book", "item:ars_nouveau:novice_spell_book", None, "Holds your glyph spells. Cast with the mana bar; recharge from Source.", "ar.gem", 2, -1.5),
    Q("ar.table", "item:ars_nouveau:scribes_table", None, "Combine glyphs into a spell. Learn new glyphs from the Enchanting Apparatus.", "ar.book", 4, -1.5),
    Q("ar.pedestal", "item:ars_nouveau:arcane_pedestal", None, "Holds items for the Enchanting Apparatus. Place 3 or more in a ring.", "ar.table", 6, -2.5),
    Q("ar.apparatus", "item:ars_nouveau:enchanting_apparatus", None, "The ritual table: glyphs, enchantments, familiars. In this pack it needs a &6Precision Mechanism&r.\n@recipe:ars_nouveau:enchanting_apparatus",
      ["ar.pedestal", "b.precision"], 6, -0.5, size=1.5, sh="gear", sub="Create-gated", xp=120),
    Q("ar.imbue", "item:ars_nouveau:imbuement_chamber", None, "Imbue items with Source into spell parchment and thread. It needs &6brass&r here.\n@recipe:ars_nouveau:imbuement_chamber",
      ["ar.jar", "b.brass"], 6, 2, size=1.25, xp=80),
    Q("ar.core", "item:ars_nouveau:arcane_core", None, "Brass-bound heart of Ars machinery: relays, sourcelinks and the Arcane Platform.\n@recipe:ars_nouveau:arcane_core", ["ar.apparatus", "b.brass"], 8, -2.5),
    Q("ar.relay", "item:ars_nouveau:relay", None, "Moves Source between jars and machines. Splitters and deposits fine-tune.", ["ar.core", "ar.jar"], 8, 0.5),
    Q("ar.sorcerer", "item:ars_nouveau:sorcerer_robes", None, "Sorcerer robes: more mana and regen. Enchant the threads at the apparatus.", "ar.apparatus", 8, -4.2, opt=True),
    Q("ar.apprentice", "item:ars_nouveau:apprentice_spell_book", None, "More glyph slots. Craft with Source gems and gold.", "ar.apparatus", 10, -1.5),
    Q("ar.archmage", "item:ars_nouveau:archmage_spell_book", None, "The pinnacle book, built with a dragon-grade apparatus ritual. It needs the Chimera's tribute and a Nether Star.", ["ar.apprentice", "ar.chimera", "ar.wither"], 12, -1.5, size=1.5, sh="hexagon", xp=150),
    Q("ar.chimera", "kill:ars_nouveau:wilden_boss", "Wilden Chimera", "A 1000-health boss. Augment a &dSummon Wilden&r ritual with a Wilden Spike, Horn and Wing to call it. It resists cold. Drops the &dWilden Tribute&r for the Archmage book.",
      ["ar.apprentice", "boss.mech.kill"], 3, -7.5, size=1.25, xp=300),
    Q("ar.wither", "kill:minecraft:wither", "The Wither", "Soul sand and three wither skeleton skulls. Fight it underground or far from home. Its &bNether Star&r goes into the Archmage book.",
      "ar.apprentice", 7, -7.5, size=1.25, xp=200),
    Q("ar.thread", "item:ars_nouveau:thread_spellpower", "Spell power thread", "Slot threads in armour with the Alteration Table to get perks: spell power, mana capacity, undying and more.",
      "ar.imbue", 8, 2, opt=True),
    Q("ar.alter", "item:ars_nouveau:alteration_table", None, "Swap threads onto armour here.", ["ar.thread", "ar.table"], 10, 2, opt=True),
    Q("ar.starby", "item:ars_nouveau:starbuncle_charm", None, "Summon a Starbuncle with a charm. Gives it an item to carry; bonds to chests and jars. Hold a Dominion Wand to command.\n@img:st_familiars",
      "ar.apparatus", 10, 0.5),
    Q("ar.whirli", "item:ars_nouveau:whirlisprig_charm", None, "Tends and bonemeals crops, and makes Sourceberry fields.", "ar.starby", 12, 0.5, opt=True),
    Q("ar.drygmy", "item:ars_nouveau:drygmy_charm", None, "Produces Source gems when fed by a Drygmy stone and nearby mobs.", "ar.starby", 12, 2, opt=True),
    Q("ar.wixie", "item:ars_nouveau:wixie_charm", None, "Crafts potions and items from a Wixie Cauldron.", "ar.starby", 14, 0.5, opt=True),
    Q("ar.bookwyrm", "item:ars_nouveau:bookwyrm_charm", None, "Looks after a Storage Lectern: a magic way to sort and fetch items. The lectern needs a Storage Link from the Brass Terminal.", "ar.starby", 14, 2, opt=True),
    Q("ar.dominion", "item:ars_nouveau:dominion_wand", None, "Bind and command your familiars and storage.", "ar.starby", 14, -1.5),
    Q("ar.ritual", "item:ars_nouveau:ritual_brazier", None, "Rituals alter weather, summon creatures, give flight. Check the notebook for ingredients.", "ar.apparatus", 10, -3.2),
    Q("ar.flight", "item:ars_nouveau:ritual_flight", None, "A ritual for gliding over the world without an airship. Lasts a while.", "ar.ritual", 12, -3.2, opt=True),
    Q("ar.turret", "item:ars_nouveau:basic_spell_turret", None, "Automated spell casting. Pair with Sensors for traps.", "ar.table", 4, -3.2, opt=True),
    Q("ar.creo", "item:ars_creo:starbuncle_wheel", "Starbuncle wheel (Ars Creo)", "A Create-style wheel turned by a Starbuncle: stress from friendly magic.\n"
      "Link Ars Creo's kinetic glyphs to Create power as well.", ["ar.starby", "a.wheel"], 14, 3.5, sh="hexagon", xp=60),
    Q("ar.fiber", "item:ars_nouveau:blank_parchment", "Machine-made parchment", "A &6Millstone&r pulls more fiber from Magebloom than your hands do. Then deploy fiber onto paper and press it: four rounds make a sheet with half the fiber.\n"
      "@card:convergence:sequenced_assembly/blank_parchment", ["ar.apparatus", "b.deployer"], 8, -5.7, sh="gear", xp=50),
    Q("ar.arm", "item:create:mechanical_arm", "Arms at the apparatus", "A &6Mechanical Arm&r can place items on &dArcane Pedestals&r and take them off, so an Enchanting Apparatus can run by itself.",
      ["ar.apparatus", "b.arm"], 10, -5.7, opt=True),
    Q("ar.press", "item:ars_n_spells:glyph_press", None, "Ars 'n Spells: turns Ars Nouveau glyphs and Iron's Spells into each other's currency.", ["ar.table", "m.table"], 2, -4, sh="diamond", opt=True),
    Q("ar.loom", "item:ars_n_spells:spell_loom", None, "Weave Ars spells onto Iron's scrolls.", "ar.press", 0, -4, opt=True),
    Q("ar.well", "item:ars_n_spells:mana_well", None, "Mana source for Ars 'n Spells.", "ar.press", 0, -5.5, opt=True),
    Q("ar.transcribe", "item:ars_n_spells:spell_transcription", None, "Write an Ars spell into a scroll.", "ar.loom", -2, -4, opt=True),
], xp=30, accent=PUR, icons=["ars_nouveau:archmage_spell_book", "ars_nouveau:enchanting_apparatus"])

# ================================================================== THAUMATURGE
art.strip("st_thaum", "Thaumaturge route", [
    ("thaumaturge:thaumonomicon", "Thaumonomicon"), ("thaumaturge:crucible", "Crucible"), ("thaumaturge:arcane_workbench", "Arcane bench"),
    ("thaumaturge:ingot_thaumium", "Thaumium"), ("thaumaturge:infusion_matrix", "Infusion")], (110, 190, 220))
art.strip("st_thaumcreate", "Thaumaturgy bridge", [
    ("create_thaumaturgy:thaumium_plating", "Plating"), ("create_thaumaturgy:arcane_assembler", "Assembler"),
    ("create_thaumaturgy:thaumic_turbine", "Turbine"), ("create_thaumaturgy:difference_engine", "Engine")], (110, 190, 220))
chapter("thaum", "&bThaumaturge", "thaumaturge:thaumonomicon", "magic", "Aspects, research, golems, + Create: Thaumaturgy", [
    Q("th.book", "item:thaumaturge:thaumonomicon", None, "The research encyclopedia. Open it to start and follow its pages. Most progress is research notes you earn by observing things and solving puzzles.\n@img:st_thaum",
      "a.crush", 0, 0, size=1.5, sh="gear", sub="Start here", xp=50),
    Q("th.scribe", "item:thaumaturge:scribing_tools", None, "Writes research notes; keep ink and paper in reserve.", "th.book", 2, -1.5),
    Q("th.goggles", "item:thaumaturge:goggles_revealing", None, "Reveals aura and nodes at a glance.", "th.meter", 4, 3),
    Q("th.meter", "item:thaumaturge:thaumometer", None, "Scan blocks and creatures to learn their aspects.", "th.book", 2, 1.5),
    Q("th.ore", "item:thaumaturge:ore_cinnabar", "Cinnabar and Amber ores", "Thaumaturge's ores &bcrush in Create&r: Cinnabar, Amber and Quartz give extra drops plus experience nuggets. Native clusters wash into nuggets.\n"
      "@card:create_thaumaturgy:crushing/ore_cinnabar", "a.crush", 0, 3, sh="hexagon", xp=40),
    Q("th.quick", "item:thaumaturge:quicksilver", None, "Two raw cinnabar in a heated basin make quicksilver.\n@card:convergence:mixing/quicksilver", ["th.ore", "b.basin"], 2, 3, xp=40),
    Q("th.amber", "item:thaumaturge:amber", None, "Also usable for Levitite and the Desert Eye. Unified with Archie's amber.", "th.ore", 2, 4.5, opt=True),
    Q("th.table", "item:thaumaturge:table_wood*2", "Research Table", "Place two Thaumaturge &eTables&r side by side and use &eScribing Tools&r on one. Combine aspects into theories here; it needs ink and paper.", "th.scribe", 4, -1.5),
    Q("th.workbench", "item:thaumaturge:arcane_workbench", None, "Crafts with vis: a charge from the aura. The recipe gate for wands and foci.", "th.table", 6, -1.5, xp=50),
    Q("th.crucible", "item:thaumaturge:crucible", None, "Cook items into aspect forms: the alchemical core.", "th.meter", 6, 1.5, size=1.25),
    Q("th.brass", "item:thaumaturge:ingot_brass", None, "Alloy of copper and zinc, thaumaturge flavour: Create's own brass is interchangeable in most recipes.", "th.crucible", 8, 3),
    Q("th.thaumium", "item:thaumaturge:ingot_thaumium", None, "Magical iron. Tools, armour and the heart of arcane machinery.", "th.crucible", 8, 1.5, size=1.25, sh="hexagon", xp=70),
    Q("th.void", "item:thaumaturge:ingot_void", None, "A malignant metal from the void: regenerates but is dangerous to touch.", "th.thaumium", 10, 1.5, sh="hexagon", opt=True),
    Q("th.armor", "item:thaumaturge:thaumium_chest", "Thaumium armor", "Sturdy, enchantable armour with vis discount tweaks.", "th.thaumium", 10, 3),
    Q("th.tube", "item:thaumaturge:tube", None, "Pipes essentia (aspect gas) between jars and machines.", "th.crucible", 8, 0, opt=True),
    Q("th.jar", "item:thaumaturge:jar_normal", None, "Stores aspects in a jar. Label it.", "th.tube", 10, -0.5, opt=True),
    Q("th.alembic", "item:thaumaturge:alembic", None, "Distils items into essentia.", "th.tube", 10, -2),
    Q("th.vis", "item:thaumaturge:vis_relay", None, "Move vis (aura) around your base.", "th.workbench", 8, -1.5),
    Q("th.matrix", "item:thaumaturge:infusion_matrix", None, "Advanced crafting by surrounding pedestals. Instability needs stabilisers.", ["th.workbench", "th.thaumium"], 10, -3.5, size=1.25, xp=90),
    Q("th.golem", "item:thaumaturge:golem_builder", None, "Build helper golems. Seals tell them what to do.", "th.matrix", 12, -3.5),
    Q("th.seal", "item:thaumaturge:seal_pickup", None, "Seals let golems fetch, sort and harvest for you.", "th.golem", 14, -3.5, opt=True),
    Q("th.grapple", "item:thaumaturge:grapple_gun", None, "A swinging hook for exploring: perfect for cliffs and caverns.", "th.workbench", 4, -3.5, opt=True),
    Q("th.focus", "item:thaumaturge:focus_pouch", None, "Foci store spell-like effects for your wand or staff.", "th.workbench", 6, -3.5, opt=True),
    Q("th.eldritch", "kill:thaumaturge:eldritch_guardian", "Eldritch Guardian", "Found in eldritch obelisks. Drops alien curios, &cdangerous&r but good XP.", "th.matrix", 12, -1.5, size=1.25, opt=True),
    Q("th.praetor", "kill:thaumaturge:cultist_leader", None, "Leads the Crimson cultists at their obelisk camps. Weak alone, but never alone.", "th.eldritch", 16, 1, opt=True),
    Q("th.ewarden", "kill:thaumaturge:eldritch_warden", None, "The first guard of the Outer Lands labyrinth.", "th.eldritch", 16, -1, size=1.25, xp=200),
    Q("th.egolem", "kill:thaumaturge:eldritch_golem", None, "A stone construct deeper in the labyrinth. Slow, and hits hard.", "th.ewarden", 18, -1, size=1.25, xp=200),
    Q("th.hierophant", "kill:thaumaturge:eldritch_hierophant", None, "The master of the labyrinth, and Thaumaturge's last boss. Its spells hit far harder than its staff. Come after Scylla.",
      ["th.egolem", "boss.storm.kill"], 20, -1, size=1.5, sh="hexagon", xp=400),
    Q("th.taint", "kill:thaumaturge:taint_crawler", None, "Taint spreads when a flux rift opens. Clear it with purifying tools and fight crawlers.", "th.thaumium", 12, 3, opt=True),
    # ---- Create: Thaumaturgy
    Q("tc.plating", "item:create_thaumaturgy:thaumium_plating", None, "Create meets Thaumcraft: architectural thaumium blocks for your factory.\n@img:st_thaumcreate",
      ["th.thaumium", "b.casing"], 0, 5.5, sh="hexagon", xp=60),
    Q("tc.casing", "item:create_thaumaturgy:arcane_casing", None, "The new casing for arcane contraptions.", "tc.plating", 2, 5.5),
    Q("tc.assembler", "item:create_thaumaturgy:arcane_assembler", None, "Assembles recipes from a formula ledger, powered by vis and rotation.", "tc.casing", 4, 5.5, size=1.25),
    Q("tc.turbine", "item:create_thaumaturgy:thaumic_turbine", None, "Turns vis flow into rotation.", "tc.casing", 4, 7),
    Q("tc.engine", "item:create_thaumaturgy:difference_engine", None, "Engine of calculation: advanced Thaumaturge crafts at scale.", "tc.assembler", 6, 5.5, size=1.25, xp=90),
    Q("tc.ignis", "item:create_thaumaturgy:ignis_burner", None, "A burner fed with magic fire for superheated work.", "tc.turbine", 6, 7, opt=True),
    Q("tc.crusher", "item:create_thaumaturgy:infernal_crusher", None, "Crushes with thaumic force. Ore multiplier on a budget.", "tc.engine", 8, 5.5, opt=True),
    Q("tc.drill", "item:create_thaumaturgy:thaumium_drill", None, "A mechanical drill made of thaumium.", "tc.engine", 8, 7, opt=True),
    Q("th.exchange", "item:thaumaturge:salis_mundus", "The arcane exchange", "The three schools of magic trade with each other:\n&bSalis Mundus&r becomes Iron's &darcane essence&r in an Ars Imbuement Chamber.\n&dArcane essence&r becomes a &5source gem&r in the same chamber.\nThe &bcrucible&r makes a source gem from amethyst, or arcane essence from lapis.",
      ["th.crucible", "ar.imbue"], 6, 3, sh="hexagon", xp=80),
    Q("th.trophies", "check", "Trophies have aspects", "Boss drops, fossils and monster parts now hold aspects. Scan them for research, or melt spares in the crucible: a &cvoid core&r is full of Vacuos, &6ignitium&r of Ignis.",
      "th.meter", 4, 4.2, icon="cataclysm:void_core", opt=True),
    # ---- Convergence Arcana (gen/modules/76b) and the parts Deployer API and Trading Floor switch on
    Q("th.arcana", "item:ars_nouveau:fire_essence", "Convergence Arcana", "Scan an Ars Nouveau or Iron's Spells table with your &bThaumometer&r and a new tab opens in the Thaumonomicon.\n"
      "Its first find: a &dsource gem&r in a crucible with the right aspect becomes a fire, water, air or earth essence.", ["th.exchange", "th.meter"], 8, 4.5, sh="hexagon", xp=80),
    Q("th.cloth", "item:irons_spellbooks:magic_cloth", "Infused cloth", "Infuse Thaumaturge's &benchanted fabric&r with arcane essence. It takes half the essence of the crafting table recipe, which still works.",
      ["th.arcana", "th.matrix"], 10, 4.5, opt=True),
    Q("tc.packager", "item:create_thaumaturgy:essentia_packager", None, "Packs essentia into Create packages, so jars join your &6stock network&r. The Essentia Gauge orders more when a jar runs low.",
      ["tc.engine", "t.ticker"], 10, 5.5, sh="gear", xp=90),
    Q("tc.pech", "item:create_thaumaturgy:pech_trading_depot", None, "A Trading Depot for Pechs. Belts bring what they value and carry away what they give.", "tc.casing", 2, 7, opt=True),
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
    Q("s.book", "item:irons_spellbooks:gold_spell_book", "Spell book tiers", "Spell books hold more spell slots as they advance: iron, gold, diamond, netherite. Copper is the cheapest. Rare drops: Necronomicon, Druidic, Blaze, Dragonskin.\n"
      "Cast with the spell wheel; learn spells via scrolls on an Inscription Table.", "m.book", 0, 0, size=1.5, sh="gear", xp=100),
    Q("s.scroll", "item:irons_spellbooks:scroll", None, "Scrolls cast a single spell once. The Scroll Forge makes them with ink.", "s.book", 2, -2),
    Q("s.ink", "item:irons_spellbooks:rare_ink", None, "Higher ink makes stronger scrolls. Brew in the Alchemist Cauldron.", "s.scroll", 4, -2),
    Q("s.salvage", "item:irons_spellbooks:arcane_ingot", None, "The metal of spell gear: surround a base ingot with arcane essence, or fill an ingot with mana using a Spout.", "s.book", 2, 2),
    Q("s.mana", "item:irons_spellbooks:mana_ring", "Mana ring", "More mana, from a Curios slot. Pair with cooldown and cast-time rings.", "s.book", 0, -2),
    Q("s.cooldown", "item:irons_spellbooks:cooldown_ring", None, "Cuts spell cooldowns. A good first accessory.", "s.mana", -2, -2),
    Q("s.staff", "item:irons_spellbooks:graybeard_staff", None, "A wizard's staff: cast in place of a book while you hold it.", "s.book", -2, 0),
    Q("s.ice", "item:irons_spellbooks:ice_staff", None, "Focused on frost.", "s.staff", -4, 0, opt=True),
    Q("s.blood", "item:irons_spellbooks:blood_staff", None, "Drains your own health to cast.", "s.staff", -4, -1.5, opt=True),
    Q("s.elixir", "item:irons_spellbooks:oakskin_elixir", None, "Short-term defence. Brew in the cauldron with Create's help.", "s.salvage", 4, 2, opt=True),
    Q("s.pyro", "item:irons_spellbooks:pyromancer_chestplate", "Pyromancer set", "Armour sets give a school bonus: pyromancer, cryomancer, electromancer, priest, cultist, shadowwalker, plagued, archevoker.",
      "s.book", 0, 2, opt=True),
    Q("s.netherite", "item:irons_spellbooks:netherite_mage_chestplate", None, "A top-tier mage armour. Upgrade at the Arcane Anvil.", "s.pyro", -2, 2, opt=True),
    Q("s.rapier", "item:irons_spellbooks:amethyst_rapier", None, "Spell-sword: a blade that mixes with your spells.", "s.pyro", -2, 3.5, opt=True),
    Q("s.orbs", "check", "School orbs", "@img:st_orbs\nEvery school has an &dUpgrade Orb&r that raises spell power. Each recipe asks for the base orb, several of the matching rune, and one trophy from a boss or beast. "
      "In the Arcane Anvil or Create mixer both routes exist.\n@recipe:irons_spellbooks:fire_upgrade_orb", ["m.orb", "g.intro"], 6, 0, size=1.5, sh="hexagon", icon="irons_spellbooks:upgrade_orb", xp=100),
]
for i, (sch, trophy, nm) in enumerate(SCH):
    qs.append(Q(f"s.orb.{sch}", f"item:irons_spellbooks:{sch}_upgrade_orb", f"{nm} orb".replace("&", "&"), f"Needs 1 &d{sch.title()} Rune&r stack, an upgrade orb and &6{trophy.split(':')[1].replace('_', ' ')}&r{' or a &6' + ALT[sch] + '&r from Legendary Monsters' if sch in ALT else ''}.\n"
                + (f"@recipe:irons_spellbooks:{sch}_upgrade_orb" if i < 3 else ""), "s.orbs", 8.5 + (i % 5) * 1.8, -2 + (i // 5) * 2.6, xp=120))
qs += [
    Q("s.catacombs", "kill:irons_spellbooks:catacombs_zombie", None, "Undead patrol the Catacombs. Good for blood and bone focus.", "s.orb.blood", 14, -4.2, opt=True),
    Q("s.apoth", "kill:irons_spellbooks:apothecarist", None, "Wandering potion makers carry brews and ink.", "s.ink", 6, -3.8, opt=True),
    Q("s.pyromancer", "kill:irons_spellbooks:pyromancer", None, "A fire mage. Drops their armour.", "s.pyro", -2, 5, opt=True),
]
chapter("spells", "&5Spellcraft: Iron's Spells", "irons_spellbooks:upgrade_orb", "magic", "Books, schools, orbs, accessories", qs, xp=40, accent=PUR,
        icons=["irons_spellbooks:iron_spell_book", "irons_spellbooks:upgrade_orb"])

# ================================================================== CREATE: WIZARDRY
chapter("wizardry", "&dCreate: Wizardry", "create_wizardry:arcane_casing", "magic", "Mana pipes, mithril, casters", [
    Q("wz.casing", "item:create_wizardry:arcane_casing", "Wizardry Casing", "The casing of Create: Wizardry: a lapis block with an Arcane Ingot pressed into it, by hand or with a Deployer.", ["m.essence", "b.casing"], 0, 0, size=1.25, xp=50),
    Q("wz.pipe", "item:create_wizardry:arcane_pipe", None, "Mana pipes: a pipe system for mana potions, bottles and buckets.", "wz.casing", 2, -1.5),
    Q("wz.pump", "item:create_wizardry:arcane_pump", None, "Pumps mana through pipes.", "wz.pipe", 4, -1.5),
    Q("wz.siphon", "item:create_wizardry:mana_siphon", None, "Draws mana from nearby sources into your factory.", ["wz.pump", "wz.sheet"], 6, -1.5),
    Q("wz.bucket", "item:create_wizardry:mana_bucket", None, "Mana as a fluid. Fuels casters and burners.", "wz.pipe", 4, 0, opt=True),
    Q("wz.mithril", "item:create_wizardry:crushed_mithril", None, "Crush raw mithril in Create: also the electrum ingredient.", "wz.casing", 2, 1.5, sh="hexagon"),
    Q("wz.nugget", "item:create_wizardry:mithril_nugget", None, "Nuggets for fine work.", "wz.mithril", 4, 1.5, opt=True),
    Q("wz.sheet", "item:create_wizardry:arcane_sheet", None, "Pressed arcane metal: casters, channelers and casings.", "wz.mithril", 4, 3),
    Q("wz.caster", "item:create_wizardry:blaze_caster", None, "A magical blaze burner: casts fire spells into the basin.", "wz.sheet", 6, 3, size=1.25, xp=70),
    Q("wz.channeler", "item:create_wizardry:channeler", None, "Channels spell schools into items.", "wz.sheet", 6, 1.5),
    Q("wz.scone", "item:create_wizardry:casters_scone", None, "A scone, and a spare bottle of mana.", "wz.bucket", 6, 0, opt=True),
    Q("wz.block", "item:create_wizardry:arcane_block", None, "Decorative arcane block.", "wz.casing", 0, 2, opt=True),
], xp=40, accent=PUR, icons=["create_wizardry:arcane_casing", "create_wizardry:blaze_caster"])

# ================================================================== IRON'S ARTIFICE
art.strip("st_guns", "Gun parts", [
    ("irons_artifice:simple_mechanical_components", "Parts"), ("irons_artifice:flintlock", "Flintlock"), ("irons_artifice:blackpowder", "Blackpowder"),
    ("irons_artifice:bullet", "Bullet"), ("irons_artifice:clockwork_rifle", "Rifle")], (200, 150, 90))
chapter("artifice", "&6Iron's Artifice", "irons_artifice:mechanical_components", "magic", "Magi-tech firearms and modifiers", [
    Q("ia.parts", "item:irons_artifice:simple_mechanical_components", None, "The base part for every gun. Press and assemble metal parts.\n@img:st_guns", "ia.powder", 0, 0, size=1.25, xp=40),
    Q("ia.powder", "item:irons_artifice:blackpowder", None, "Powder for bullets and charges.", "b.sheet", -2, 0),
    Q("ia.bullet", "item:irons_artifice:bullet", None, "Pressed in Create, not made by hand. They also go into Immersive Engineering cartridges.", "ia.parts", 4, -1.5),
    Q("ia.box", "item:irons_artifice:bullet_box", None, "Holds bullets and reloads for you.", "ia.bullet", 6, -1.5, opt=True),
    Q("ia.flint", "item:irons_artifice:flintlock", None, "A single-shot pistol. Slow but accurate.", "ia.parts", 2, 1.5),
    Q("ia.musket", "item:irons_artifice:musket", None, "A long gun with an iron sight.", "ia.flint", 4, 1.5),
    Q("ia.six", "item:irons_artifice:six_shooter", None, "Six rounds at the cost of range.", "ia.mech", 4, 3),
    Q("ia.blunder", "item:irons_artifice:blunderbuss", None, "Shotgun for close range. Great with Scattershot.", "ia.musket", 6, 1.5, opt=True),
    Q("ia.mech", "item:irons_artifice:mechanical_components", None, "A tier above simple parts: for revolvers and rifles.", "ia.flint", 6, 3, size=1.25),
    Q("ia.rifle", "item:irons_artifice:clockwork_rifle", None, "A repeater powered by wound springs. The best of Artifice.", ["ia.mech", "e.cap"], 8, 3, size=1.5, sh="gear", xp=100),
    Q("ia.lead", "item:irons_artifice:lead_core_modifier", None, "Modifiers change ammo behaviour: lead core and steel core (made of real lead and steel), voltaic core, soulfire coin, fairy dust and more.", "ia.bullet", 6, -3, opt=True),
    Q("ia.hat", "item:irons_artifice:cowboy_hat", None, "Yee. Also the tricorne.", "ia.bullet", 0, 3, opt=True),
    Q("ia.gunslinger", "kill:irons_artifice:gunslinger", None, "Hunting gunslinger parties drop modifiers and powder.", "ia.musket", 8, 0, opt=True),
    Q("ia.illificer", "kill:irons_artifice:illificer", None, "An illager who has taken up arms. Boss-style fight.", "ia.gunslinger", 10, 0, size=1.25, hvis=True),
], xp=40, accent=(200, 150, 90), icons=["irons_artifice:clockwork_rifle", "irons_artifice:flintlock"])
