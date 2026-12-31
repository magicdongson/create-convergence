"""Writes res/assets/finder/categories.json: what each category and word of the item search means. Run it after a change, then build the mod.

An item is in a group when one rule holds and no "not" rule does. A rule is conditions with " & " between them, "!" turns one round:
  #tag | class X | block X | anyblock | cube (fills its place) | machine (block with a block entity) | glows | has <component> | slot <slot> | id <regex> | tab <regex>
  combat <regex> (Better Combat's category/pose) | damage <least> | in <earlier group> | drop mob|boss|chest | made <regex> | used <regex> (EMI categories)
Prefer tags, classes and components. "id" is for what a mod marks in no other way; read the list the test writes after every change.
A datapack can add items with the tag convergence:finder/<group> and take them out with convergence:finder/not_<group>."""
import json, os

MC = "net.minecraft.world.item."
BL = "net.minecraft.world.level.block."
KB = "com.simibubi.create.content.kinetics.base."
G = []


def cat(id, name, words, rules, no=(), **more):
    G.append({"id": id, "name": name, "words": words.split(", ") if words else [], "rules": list(rules), "not": list(no), **more})


def word(id, words, rules, no=(), **more):
    G.append({"id": id, "words": words.split(", "), "rules": list(rules), "not": list(no), **more})


ARMOR = ["#c:armors", "#minecraft:trimmable_armor", f"class {MC}ArmorItem", "#minecraft:enchantable/armor"]
GUNS = ["#irons_artifice:guns", "#throwback:guns", "id create_radar:.*(gun|pistol|rifle).*"]
# ---------------------------------------------------------------- the 26 categories
cat("weapons", "Weapons", "weapon, arms", ["#c:tools/melee_weapon", "#c:tools/ranged_weapon", "#minecraft:swords", "#minecraft:enchantable/weapon", "#minecraft:enchantable/bow", "#minecraft:enchantable/crossbow",
    "#minecraft:enchantable/trident", "#minecraft:enchantable/mace", f"class {MC}SwordItem", f"class {MC}ProjectileWeaponItem", f"class {MC}TridentItem", f"class {MC}MaceItem", *GUNS,
    "combat .* & damage 3 & !class net.minecraft.world.item.DiggerItem", "#minecraft:axes", "#c:tools/shield", f"class {MC}ShieldItem",
    "#throwback:magic_weapon", "class com.github.L_Ender.cataclysm.items.Cataclysm_Weapon", "id cataclysm:(bulwark_of_the_flame|laser_gatling|wrath_of_the_desert|.*_shoulder_weapon)"], ["anyblock"], ingredients=True)
cat("armor", "Armor", "armour, armors, worn armor", ARMOR + ["#c:horse_armor", f"class {MC}AnimalArmorItem"], ["anyblock"], ingredients=True)
cat("tools", "Tools", "tool", ["#c:tools", f"class {MC}DiggerItem", "#minecraft:pickaxes", "#minecraft:axes", "#minecraft:shovels", "#minecraft:hoes", "#c:tools/wrench", f"class {MC}ShearsItem", f"class {MC}FlintAndSteelItem",
    f"class {MC}FishingRodItem", f"class {MC}BrushItem", f"class {MC}SpyglassItem", f"class {MC}CompassItem", "#farmersdelight:tools/knives", "#occultism:tools/knife", "id .*[:_](wrench|hammer|screwdriver|knife|sickle|chisel|paxel|saw|multitool|goggles)",
    "tab minecraft:tools_and_utilities & !class net.minecraft.world.item.SpawnEggItem & !#c:music_discs & !has minecraft:jukebox_playable", f"class {MC}BoatItem", f"class {MC}MinecartItem", f"class {MC}BucketItem"],
    ["anyblock", "#c:tools/shield", "in weapons & !#minecraft:axes & !#farmersdelight:tools/knives & !#c:tools/fishing_rod & !class net.minecraft.world.item.DiggerItem"], ingredients=True)
cat("accessories", "Accessories", "accessory, trinket, trinkets, curio, curios, bauble, baubles, jewelry", ["#curios:accessory", "#curios:ring", "#curios:necklace", "#curios:belt", "#curios:charm", "#curios:head", "#curios:hands", "#curios:back", "#curios:body",
    "#curios:feet", "#curios:goggles", "#curios:talisman", "#curios:sheath", "#curios:an_focus", "#curios:waist", "#accessories:hat", "#accessories:face", "#accessories:eyes", "#accessories:head"], ["anyblock"], ingredients=True)
cat("food", "Food", "foods, edible, eat, meal, meals, dish, dishes, snack, drink, drinks", ["has minecraft:food", "#c:foods", "#c:drinks", "block vectorwing.farmersdelight.common.block.PieBlock", "block vectorwing.farmersdelight.common.block.FeastBlock", "tab kaleidoscope_cookery:cookery_food"], ["#c:potions", "id minecraft:.*potion"], ingredients=True)
cat("cooking_ingredients", "Cooking ingredients", "cooking ingredient, ingredient, cooking, spice, spices", ["#c:flours", "#c:flour", "#c:dough", "#c:foods/dough", "#c:salt", "#c:eggs", "#c:milk", "#c:mushrooms", "#c:crops", "#c:vegetables", "#c:fruits", "#c:hot_spices",
    "#c:foods/raw_meat", "#c:foods/raw_fish", "#c:foods/vegetable", "#c:foods/fruit", "#c:pasta", "#c:foods/pasta", "#c:tallow", "#c:buckets/milk",
    "used (farmersdelight:cooking|kaleidoscope_cookery:.*|bakeries:.*|create_bic_bit:.*|brewinandchewin:.*) & !anyblock"], ["in weapons", "in tools", "in armor"])
cat("consumables", "Potions and consumables", "potion, potions, consumable, consumables, elixir, elixirs, brew, flask, medicine", ["#c:potions", "has minecraft:potion_contents", f"class {MC}PotionItem", "id .*[:_](potion|elixir|tincture|bandage|medkit|first_aid_kit|salve|flask|vial|scroll|philter|splint|syringe)(_.*)?",
    f"class {MC}ExperienceBottleItem", "id minecraft:(ender_pearl|totem_of_undying|firework_rocket|milk_bucket|.*golden_apple)", "#waystones:scrolls"], ["anyblock"])
cat("magic", "Magic equipment", "magic, magical, magic item, arcane, spellcasting, mana", ["id (irons_spellbooks|ars_nouveau|thaumaturge|create_thaumaturgy|ars_n_spells|farmers_spell|occultism|create_wizardry):.* & in weapons", "id (irons_spellbooks|ars_nouveau|thaumaturge|create_thaumaturgy|ars_n_spells|occultism|farmers_spell|create_wizardry):.* & in armor",
    "id (irons_spellbooks|ars_nouveau|thaumaturge|create_thaumaturgy|ars_n_spells|occultism|farmers_spell|create_wizardry):.* & in accessories", "#irons_spellbooks:staff", "#thaumaturge:wands", "#curios:spellbook", "#curios:an_focus",
    "id ars_nouveau:(.*spell_book|wand|dowsing_rod|spell_bow|spell_crossbow|enchanters_.*|.*_charm|.*_focus)", "id irons_spellbooks:(scroll|.*_spell_book|.*staff.*)", "id thaumaturge:(focus_.*|.*thaumometer.*|.*gauntlet.*|.*wand.*|.*staff.*)", "id occultism:(divination_rod|soul_gem|book_of_.*)",
    "class com.hollingsworth.arsnouveau.common.items.Glyph", "class com.hollingsworth.arsnouveau.common.items.RitualTablet", "class com.hollingsworth.arsnouveau.common.items.PerkItem", "class com.hollingsworth.arsnouveau.common.items.FamiliarScript",
    "class com.klikli_dev.occultism.common.item.tool.ChalkItem", "class com.klikli_dev.occultism.common.item.spirit.MinerSpiritItem", "class io.redspace.ironsspellbooks.item.UpgradeOrbItem", "#irons_spellbooks:inscribed_rune", "#irons_spellbooks:school_focus", "#throwback:magic_weapon", "id (irons_spellbooks|ars_nouveau|thaumaturge|create_thaumaturgy|ars_n_spells|occultism|farmers_spell|create_wizardry):.* & machine & !tab .*spawn.*"], ["id .*ritual_dummy.*"], ingredients=True)
cat("spellbooks", "Spellbooks and tomes", "spellbook, spellbooks, spell book, spell books, tome, tomes, grimoire, codex, book, books", ["#curios:spellbook", "#ars_n_spells:irons_spell_books", "class io.redspace.ironsspellbooks.item.SpellBook", "class com.hollingsworth.arsnouveau.common.items.SpellBook",
    "id tomes:.*", "id .*[:_](tome|grimoire|codex|thaumonomicon|manual|guide|guide_book|necronomicon|spell_book|spellbook|worn_notebook|dictionary_of_spirits)(_.*)?", "id occultism:book_of_.*", "#c:manuals", "id minecraft:(enchanted_book|book|writable_book|written_book)"], ["anyblock"], ingredients=True)
cat("wands_staffs", "Wands and staffs", "wand, wands, staff, staffs, staves, scepter, rod of", ["#irons_spellbooks:staff", "#thaumaturge:wands", "class io.redspace.ironsspellbooks.item.weapons.StaffItem", "id .*[:_](wand|staff|scepter|sceptre|battlestaff)(_[a-z]+)?"], ["anyblock", "id .*(wand_cap|wand_rod|_core|_head|template).*", "#thaumaturge:wand_caps", "#thaumaturge:wand_rods"], ingredients=True)
cat("ores_raw", "Ores and raw materials", "ore, ores, raw material, raw materials, raw metal, raw", ["#c:ores", "#c:raw_materials", "#c:storage_blocks & id .*raw_.*", "#c:clusters", "#c:buds", "#c:coal", "#c:clay", "id create:crushed_.*", "#create:crushed_raw_materials", "#minecraft:coals"], [])
cat("metals", "Ingots and metals", "ingot, ingots, metal, metals, nugget, nuggets, plate, plates, alloy, alloys, sheet", ["id .*[a-z]_(ingot|nugget|scrap)", "id throwback:.*_bar", "#c:ingots", "#c:nuggets", "#c:plates", "#c:dusts & id .*(iron|gold|copper|zinc|brass|steel|nickel|silver|lead|aluminum|uranium|constantan|electrum).*", "#c:rods & !id .*(wooden|stick|blaze|breeze).*", "#c:wires", "#c:gears",
    "#c:storage_blocks & id .*(iron|gold|copper|zinc|brass|steel|nickel|silver|lead|aluminum|uranium|constantan|electrum|netherite|thaumium|andesite_alloy).*"], [])
cat("gems", "Gems and crystals", "gem, gems, crystal, crystals, gemstone, shard, shards", ["#c:gems", "#c:clusters", "#c:buds", "id .*[:_](crystal|gem|geode|shard|quartz|gemstone)", "id minecraft:(diamond|emerald|amethyst_shard|echo_shard|prismarine_crystals|quartz|lapis_lazuli)"], ["in weapons", "in tools"])
cat("building_blocks", "Building blocks", "building block, building, block, blocks, construction", ["anyblock & tab minecraft:building_blocks", "anyblock & #c:stones", "#minecraft:planks", "#minecraft:logs", "#minecraft:stairs", "#minecraft:slabs", "#minecraft:walls", "#c:glass_blocks", "#c:concrete", "#c:bricks & anyblock", "#c:cobblestones", "#minecraft:wool",
    "#minecraft:terracotta", "#c:glazed_terracottas", "#c:sandstone_blocks", "#c:sheetmetals", "#c:glass_panes", "#minecraft:fences", "#minecraft:fence_gates", "#minecraft:doors", "#minecraft:trapdoors", "#minecraft:dirt",
    f"block {BL}StairBlock", f"block {BL}SlabBlock", f"block {BL}WallBlock", f"block {BL}RotatedPillarBlock & !machine", "anyblock & id .*(_bricks|_tiles|_planks|_pillar|polished_.*|chiseled_.*|cut_.*|smooth_.*)",
    "#minecraft:buttons", "#minecraft:pressure_plates", "#minecraft:climbable", "id .*_ladder", f"block {BL}IronBarsBlock", f"block {BL}ScaffoldingBlock", "cube & !machine & !#c:ores & !#c:storage_blocks & !#minecraft:leaves"], [])
cat("decoration", "Decorative blocks", "decorative block, decorative, decoration, decorations, decor, deco", ["#minecraft:banners", "#minecraft:candles", "#minecraft:wool_carpets", "#minecraft:beds", "#minecraft:signs", "#minecraft:hanging_signs", "#minecraft:flowers", "#c:skulls", "#c:glazed_terracottas", "#c:chains", "id minecraft:(painting|item_frame|glow_item_frame|armor_stand|flower_pot|decorated_pot|lantern|soul_lantern|bell|end_rod|lightning_rod)",
    "id (handcrafted|supplementaries|suppsquared|amendments|another_furniture|diorama|copycats|createdeco|decorative_.*|refurbished_furniture|chipped|interiors|fairylights|dndecor|bits_n_bobs|trailandtales.*|create_dd):.* & anyblock", "glows & anyblock & !machine", "#c:dyes", "#c:bookshelves", "#minecraft:bookshelf_books", f"class {MC}BannerPatternItem", f"class {MC}HangingSignItem", f"class {MC}BannerItem",
    "anyblock & !cube & !machine & !in building_blocks & !in food & !#c:seeds & !#minecraft:saplings & !block net.minecraft.world.level.block.BushBlock & !block net.minecraft.world.level.block.GrowingPlantBlock", f"block {BL}LanternBlock", f"block {BL}TorchBlock", f"block {BL}CarpetBlock"], [])
cat("storage", "Storage components", "storage, container, containers, chest, chests, barrel, crate, storage component, inventory", ["#c:chests", "#c:barrels", "#c:shulker_boxes", "#minecraft:shulker_boxes", "has minecraft:container & !in weapons & !in tools", "id .*[:_](chest|barrel|crate|vault|drawer|drawers|cabinet|backpack|bundle|satchel|pouch|sack|toolbox|depot|tank|terminal|locker|bookcase|shelf|trunk|silo|storage_controller|item_hatch|packager|stock_link|stock_ticker)(_.*)?",
    "id (brassterminal|nexus|backpacked|packagedstorage|create_mobile_packages):.*"], ["in weapons", "id .*chestplate.*", "#minecraft:chest_boats", "id .*(bookshelf_wreath).*"])
cat("machinery", "Machinery", "machine, machines, machinery, automation, contraption, workstation, processing", [f"block {KB}KineticBlock & machine", "block com.simibubi.create.foundation.block.IBE", "id (immersiveengineering|createaddition|create_new_age|createdieselgenerators|create_enchantment_industry):.* & machine", "#c:villager_job_sites", f"block {BL}AbstractFurnaceBlock", f"block {BL}DispenserBlock", f"block {BL}HopperBlock", "id minecraft:(crafter|crafting_table|piston|sticky_piston|beacon|conduit|enchanting_table|anvil)"],
    ["in storage & !id create:.*"], ingredients=True)
cat("create_components", "Create components", "create component, create part, create parts", ["id create:.* & !anyblock & !in tools & !in food & !in armor & !in weapons", "id create:.* & machine", "id (createaddition|create_.*|create[a-z]+):.* & !anyblock & !in tools & !in food & !in armor & !in weapons & !in storage", "#c:plates/brass", "#c:ingots/brass", "#c:ingots/andesite_alloy"], ["id create:(chocolate|honeyed|builders_tea|sweet_roll|bar_of).*"])
cat("mechanical_components", "Mechanical components", "mechanical component, mechanical part, mechanical parts, mechanism, mechanisms, component, components, part, parts", [f"block {KB}KineticBlock", "id .*[:_](mechanism|cogwheel|shaft|gearbox|gearshift|clutch|gear|motor|engine|propeller|whisk|sawblade|electron_tube|belt_connector|piston|spring|circuit.*|component_.*|coil.*|capacitor.*|rotor|bearing|sail)(_.*)?", "#c:gears", "#create:cogwheels"], ["in weapons", "in armor", "in food"])
cat("ammunition", "Ammunition", "ammo, ammunitions, arrow, arrows, bullet, bullets, projectile, cartridge", ["#minecraft:arrows", "#throwback:arrows", "#throwback:rocks", "#irons_artifice:ammo", "#throwback:bullets", "#c:ammo", f"class {MC}ArrowItem", "id .*[:_](bullet|bullets|cartridge|shell|ammo|rocket_ammo|cannonball|musket_ball|bolt|dart|round|rounds)(_.*)?"], ["anyblock & !id .*shell", "id .*(shulker_shell|nautilus_shell|crab_shell|turtle.*|egg_shell|sea_shell).*", "in food"], ingredients=True)
cat("mob_drops", "Mob drops", "mob drop, mob loot, monster drops, monster loot", ["drop mob"])
cat("boss_drops", "Boss drops", "boss drop, boss loot, miniboss drops, boss, bosses, miniboss", ["drop boss"])
cat("farming", "Farming materials", "farming, farm, fertilizer, agriculture, farming material", ["#c:seeds", "#c:fertilizers", "#c:crops", "#minecraft:hoes", "#c:tools/watering_can", "id minecraft:(bone_meal|farmland|hay_block|composter|wheat|egg|lead|name_tag|water_bucket)", "id .*[:_](compost|rich_soil|fertilizer|sprinkler|trellis|scarecrow|rope|harvester|plough|seeder|botany_pot|planter|organic_compost)(_.*)?", "#minecraft:villager_plantable_seeds"], ["in weapons & !#minecraft:hoes"])
cat("plants", "Plants and crops", "plant, plants", ["#c:seeds", "#c:crops", "#minecraft:saplings", "#minecraft:flowers", "#minecraft:leaves", "#c:mushrooms", "#c:berries", "#c:fruits", "#c:vegetables", "#c:foods/fruit", "#c:foods/vegetable", "#c:foods/berry", f"block {BL}BushBlock", f"block {BL}VineBlock", f"block {BL}CropBlock", f"block {BL}GrowingPlantBlock", f"block {BL}SugarCaneBlock", f"block {BL}CactusBlock", f"block {BL}HugeMushroomBlock", f"block {BL}BaseCoralPlantTypeBlock", f"block {BL}MultifaceBlock", "#minecraft:villager_plantable_seeds"], ["in weapons"])
cat("quest_items", "Quest items", "quest item, quest, quests", [], quests=True)
cat("misc", "Miscellaneous", "misc, other, various", [], rest=True)

# ---------------------------------------------------------------- weapon types
W = dict(within="weapons", ingredients=True)
word("sword", "sword, swords, blade, blades", ["#minecraft:swords & !combat .*(dagger|spear|scythe|hammer|mace|staff|axe|claw|halberd|glaive|knife).*", "combat .*(sword|claymore|katana|rapier|cutlass|sabre).*"], ["id .*(dagger|spear|scythe|hammer|halbert|halberd|staff|claws?|knife|mace|gauntlet.*|club|shredder|sickle|wand.*)"], **W)
word("longsword", "longsword, long sword, greatsword, great sword, claymore, two handed sword, heavy sword", ["combat .*(claymore|heavy_sword|greatsword|longsword).*", "id .*(longsword|greatsword|great_sword|claymore|zweihander).*"], **W)
word("katana", "katana, katanas", ["combat .*katana.*", "id .*katana.*"], **W)
word("dagger", "dagger, daggers, knife, short blade", ["#fight_club:enchantable/dagger", "combat .*(dagger|knife|sickle).*", "id .*dagger.*"], **W)
word("axe", "battleaxe, battle axe, war axe, axe, axes", ["#minecraft:axes", "combat .*axe.*", "id .*(battle|war|great)_?axe.*"], ["id .*pickaxe.*"], **W)
word("mace", "mace, maces, hammer, hammers, war hammer, warhammer, club, blunt weapon", ["combat .*(mace|hammer|anchor|club).*", f"class {MC}MaceItem", "id .*[:_](mace|warhammer|war_hammer|great_hammer|club)"], **W)
word("spear", "spear, spears, lance, halberd, polearm, glaive, trident, pike", ["#minecraft:spears", "combat .*(spear|halberd|trident|glaive|lance|pike).*", f"class {MC}TridentItem", "id .*(spear|halberd|glaive|trident|lance).*"], **W)
word("scythe", "scythe, scythes, sickle", ["combat .*(scythe|sickle).*", "id .*(scythe|sickle).*"], **W)
word("claw", "claw, claws, fist weapon, gauntlet, gauntlets", ["#ec_ad:claw", "combat .*(claw|fist).*", "id .*(claws?|gauntlet.*)"], **W)
word("bow", "bow, bows, crossbow, crossbows, longbow", ["#minecraft:enchantable/bow", "#minecraft:enchantable/crossbow", f"class {MC}BowItem", f"class {MC}CrossbowItem", "#throwback:bows"], **W)
word("crossbow", "crossbow, crossbows", ["#minecraft:enchantable/crossbow", f"class {MC}CrossbowItem"], **W)
word("gun", "gun, guns, firearm, firearms, rifle, pistol, shotgun, cannon", GUNS, **W)
word("ranged", "ranged, ranged weapon, ranged weapons", ["in bow", "in gun", f"class {MC}ProjectileWeaponItem", f"class {MC}TridentItem"], **W)
word("melee", "melee, melee weapon, melee weapons", ["damage 2 & !in ranged"], ["#c:tools/shield"], **W)
word("shield", "shield, shields, block attacks", ["#c:tools/shield", f"class {MC}ShieldItem", "#fight_club:enchantable/shield"], **W)
# ---------------------------------------------------------------- equipment types
A = dict(within="armor", ingredients=True)
word("helmet", "helmet, helmets, hat, hood, head armor, headgear", ["slot head"], **A)
word("chestplate", "chestplate, chestplates, tunic, robe, robes, chest armor, body armor", ["slot chest"], **A)
word("leggings", "leggings, pants, trousers, leg armor", ["slot legs"], **A)
word("boots", "boots, shoes, foot armor", ["slot feet"], **A)
word("ring", "ring, rings", ["#curios:ring"])
word("necklace", "necklace, necklaces, amulet, amulets, pendant", ["#curios:necklace"])
word("belt", "belt, belts, sash", ["#curios:belt", "#curios:waist", "id create:belt_connector"])
word("backpack", "backpack, backpacks, bag, bags, rucksack, satchel", ["id .*[:_](backpack|satchel|pouch|bundle|sack)(_.*)?", "id backpacked:.*"], ["id .*shelf.*"])
word("horse_armor", "horse armor, animal armor, pet armor, mount armor", ["#c:horse_armor", f"class {MC}AnimalArmorItem"], ingredients=True)
word("pickaxe", "pickaxe, pickaxes, pick, mining tool, drill", ["#minecraft:pickaxes", "id .*[:_](drill|mining_drill)"], ingredients=True)
word("shovel", "shovel, shovels, spade", ["#minecraft:shovels"], ingredients=True)
word("hoe", "hoe, hoes", ["#minecraft:hoes"], ingredients=True)
word("knives", "knife, knives, kitchen knife", ["#farmersdelight:tools/knives", "#occultism:tools/knife", "#c:tools/knife", "#kaleidoscope_cookery:kitchen_knife"], ingredients=True)
word("wrench", "wrench, wrenches", ["#c:tools/wrench", "id .*wrench.*"], ["anyblock"])
word("fishing", "fishing, fishing rod, fishing gear, bait", ["#c:tools/fishing_rod", f"class {MC}FishingRodItem", "id .*(fishing|bait|bobber|tackle).*", "#minecraft:fishes"])
# ---------------------------------------------------------------- purposes
word("meat", "meat, meats", ["#c:foods/meat", "#c:meat", "#c:raw_meats", "#c:cooked_meats", "#c:foods/raw_meat", "#c:foods/cooked_meat", "#minecraft:meat"], ingredients=False)
word("raw_meat", "raw meat, raw meats", ["#c:foods/raw_meat", "#c:foods/meat/raw", "#c:raw_meats"])
word("fish", "fish, seafood", ["#c:foods/raw_fish", "#c:foods/cooked_fish", "#minecraft:fishes", "#c:raw_fishes"])
word("vegetable", "vegetable, vegetables, veggie, veggies", ["#c:foods/vegetable", "#c:vegetables"])
word("fruit", "fruit, fruits, berry, berries", ["#c:foods/fruit", "#c:fruits", "#c:foods/berry", "#c:berries"])
word("light", "light, light source, lighting, lamp, lamps, torch", ["glows"])
word("fuel", "fuel, fuels, furnace fuel", ["#c:fuels", "#minecraft:coals", "#c:coal_coke", "#c:charcoal", "id minecraft:(lava_bucket|blaze_rod|dried_kelp_block|coal_block|charcoal)", "#create:blaze_burner_fuel/regular", "#create:blaze_burner_fuel/special"])
word("dye", "dye, dyes, colour, color, pigment", ["#c:dyes"])
word("music", "music, music disc, music discs, record, instrument, instruments", ["#c:music_discs", "has minecraft:jukebox_playable", f"class {MC}InstrumentItem", "#c:musical_instruments"])
word("transport", "transport, travel, vehicle, vehicles, train, teleport, boat, minecart", [f"class {MC}BoatItem", f"class {MC}MinecartItem", "#minecraft:boats", "#c:minecarts", "#minecraft:rails", "id create:(track|controls|train_door|train_trapdoor|station|minecart_coupling|.*contraption)", "#waystones:scrolls", "id waystones:.*", "id minecraft:(elytra|saddle|ender_pearl)"])
word("explosive", "explosive, explosives, bomb, bombs, tnt", ["id .*[:_](tnt|bomb|dynamite|grenade|blasting_powder|gunpowder|end_crystal)(_.*)?"])
word("redstone", "redstone, logic", ["tab minecraft:redstone_blocks", "#c:dusts/redstone"])
word("seed", "seed, seeds", ["#c:seeds", "id .*[:_]seeds?"])
word("crop", "crop, crops", ["#c:crops"])
word("sapling", "sapling, saplings, tree", ["#minecraft:saplings"])
word("flower", "flower, flowers", ["#minecraft:flowers"])
word("furniture", "furniture, chair, table, seat", ["#minecraft:beds", "id .*[:_](chair|table|couch|sofa|bench|stool|desk|cabinet|cupboard|drawer|shelf|counter|nightstand|seat|bed|lamp)(_[a-z_]*)?", "id handcrafted:.*"], ["!anyblock", "#c:stripped_logs", "id .*(crafting_table|bedrock|enchanting_table|smithing_table|fletching_table|cartography_table).*"])
word("trim", "armor trim, trim template, smithing template, trim", ["#minecraft:trim_templates", f"class {MC}SmithingTemplateItem"])
word("spawn_egg", "spawn egg, spawn eggs", [f"class {MC}SpawnEggItem"])
# ---------------------------------------------------------------- mechanics. The tags come from the pack's data: gen/modules/99zzz_find.py
word("bleeding", "bleeding, bleed, bleeds, blood loss, wound", ["#convergence:mechanic/bleeding"])
# ---------------------------------------------------------------- what the lists of the whole pack showed in "misc", by the mods' own names
MORE = {
    "decoration": ["#c:music_discs", "has minecraft:jukebox_playable", "#handcrafted:sheets", "id handcrafted:fancy_painting", "#comforts:hammocks", "#comforts:sleeping_bags", "id comforts:(hammock|sleeping_bag)_.*",
        "id kaleidoscope_cookery:(chair|table)_.*", "id kaleidoscope_cookery:(tea_banner|kitchenware_racks|fruit_basket|trash_can)", "id kaleidoscope_chinesefood:(couplet|horizontal_scroll|firecracker)", "id betterend:.*_pedestal",
        "id yagm:.*grave_tier.*", "id livingwind:.*", "id windchimes:.*", "#minecraft:decorated_pot_sherds", "id .*_pottery_sherd", "id wan_ancient_beasts:.*_skull", "id irons_lib:player_statue"],
    "building_blocks": ["id framedblocks:framed_.*", "id alloyed:.*bronze_block"],
    "magic": ["id flavorbuffs:.*_essence", "id ars_nouveau:(.*_essence|.*_shards|magebloom_fiber|void_jar|spell_parchment|runic_chalk|source_gem_block)", "id irons_spellbooks:(.*_rune|.*_upgrade|divine_pearl|shriving_stone|eldritch_manuscript|.*_soulcaller|dead_king_phylactery)",
        "id legendary_monsters:(eye_of_.*|.*_summoner)", "id occultism:(lenses|infused_lenses|lens_frame|.*_paste|purified_ink|awakened_feather|chalk_.*|knowledge_tablet|magic_lamp.*|soul_.*|book_of_.*|.*spirit.*)", "id thaumaturge:(vis_resonator|primal_charm|research_note|celestial_notes|runed_tablet|seal_.*|golem.*|module_.*|turret_.*|phial|filter|fabric|jar_brace|label|curio_.*|bath_salts|alumentum|arcane_key_.*)",
        "id waystones:.*(waystone|portstone|sharestone|warp_plate)", "id ec_ad:.*_totem", "id throwback:(magic_bell|pretty_mirror|sporecaster)", "id ars_n_spells:blank_glyph_plate"],
    "metals": ["id (occultism|thaumaturge|immersiveengineering|upfall):(.*_dust|dust_.*|cluster_.*)", "id legendary_monsters:molten_metal_ingot", "id betterend:.*_forged_plate"],
    "ores_raw": ["id occultism:crushed_.*", "id thaumaturge:cluster_.*", "id betterend:(raw_amber|crystalline_sulphur)"],
    "tools": ["id wan_ancient_beasts:.*_hang_glider", "id immersiveengineering:(wirecutter|voltmeter|drillhead_.*|buzzsaw|rockcutter|grindingdisk|survey_tools|jerrycan|skyhook|maintenance_kit|minecart_.*)", "id thaumaturge:grapple_gun.*",
        "#minecraft:trim_templates", f"class {MC}SmithingTemplateItem", "id .*_smithing_template"],
    "weapons": ["id throwback:(thunder_zapper|the_looter|the_seer|bomb)", "id immersiveengineering:chemthrower"],
    "ammunition": ["id cgs:(paper_shot|nail_steel|rocket_small|lead_balls)", "id immersiveengineering:empty_casing"],
    "armor": ["id icys-better-horses:(cowboy_hat|sombrero|poncho|chaps|cowboy_boots)", "id supergear:convergence_.*_frame", "id legendarysurvivaloverhaul:(cooling|heating|thermal)_coat_.*", "id protection_pixel:(ironarmorplate|reinforcedfiber|heatresistantceramicsheet|evasionwing|steamectoskeleton|steambooster)"],
    "food": ["class sfiomn.legendarysurvivaloverhaul.common.items.drink.DrinkItem", "id legendarysurvivaloverhaul:.*_juice", "id irons_spellbooks:fire_ale"],
    "consumables": ["id legendarysurvivaloverhaul:(morphine|plaster|tonic)", "id throwback:.*_sachel", "id throwback:treasure_bag.*"],
    "mechanical_components": ["id immersiveengineering:(wirecoil_.*|mold_.*|light_bulb|fluorescent_tube|wooden_grip|toolupgrade_.*|speedloader|stick_.*)", "id alloygear:.*_(head|handle)", "id betterend:.*_(head|sword_blade|sword_handle)",
        "class io.redspace.irons_artifice.modifier.ModifierItem", "id cgs:(scope|stock|bayonet|big_bayonet|flintlock_.*|shotgun_.*|nailgun_.*|launcher_.*|hammer_.*|axe_.*|spear|ballistazooka)", "id offroad:.*tire", "id icys-better-horses:wheel", "id aeronauticswinds:(mast_ring|.*anchor|.*keel)"],
    "machinery": ["id upfall:.*_blueprint", "id immersiveengineering:blueprint", "id createaddition:.*pellet_block"],
    "storage": ["id farmersdelight:(wooden_basket|rice_bag)", "id kaleidoscope_chinesefood:freezer_.*", "id legendarysurvivaloverhaul:water_plant_bag"],
}
for g in G:
    g["rules"] += MORE.pop(g["id"], []) if "name" in g else []
assert not MORE, MORE
for g in G:
    g["rules"] = list(dict.fromkeys(g["rules"]))
out = os.path.join(os.path.dirname(os.path.abspath(__file__)), "res", "assets", "finder", "categories.json")
with open(out, "w", encoding="utf-8", newline="\n") as f:
    f.write('{"groups": [\n' + ",\n".join(json.dumps(g) for g in G) + "\n]}\n")
print(len(G), "groups,", sum("name" in g for g in G), "categories")
