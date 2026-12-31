"""What every quest gives, and why any quest can be done at any time. Called by quest_engine.write_all.

A reward is experience plus things: part of the materials the quest itself used, or food that suits the chapter. In order:
 1. HAND: picked by hand for one quest.
 2. checkmarks: a snack and little experience. They cost nothing, and since no quest waits for another anybody can tick them on day one.
 3. kills: a warm meal and supplies. A big quest (size 1.25 and up) is a boss: a feast, golden apples, and diamonds late in the game.
 4. items: materials from the quest's own recipe (REFUND); when the recipe has nothing cheap enough, goods that suit the chapter.
    Milestones (size 1.25 and up) and every third small quest add food.
A new quest gets a reward from these rules. A new chapter needs a line in CHAPTER, or it counts as THEME "start", stage 0.

STAGE keeps rewards from running ahead of the player: an item may only be given by a quest of that stage or later. GATED items (what
the tiers are about, boss drops, trophies, templates) are never given. problems() checks both; tools/quest_flow.py checks that every
reward can be had in the world. Rewards are claimed once by each player, and no quest repeats, so nothing here can be farmed.

NO REWARD MAY FINISH A QUEST. An item quest is done as soon as the thing is in the inventory, however it got there. So whatever any
quest asks for is swapped for the thing in INSTEAD, wherever a table below or a recipe names it. problems() stops the build when a
reward is still something another quest asks for, or something that brings an advancement a quest asks for. A new quest that asks for a
common reward therefore needs a line in INSTEAD, not a change of the tables."""
import glob, hashlib, io, json, os, re, zipfile

NS = {"c": "create", "ca": "createaddition", "wo": "wildorchard", "fd": "farmersdelight", "kc": "kaleidoscope_cookery", "kn": "kaleidoscope_nether",
      "cf": "kaleidoscope_chinesefood", "ad": "arsdelight", "an": "ars_nouveau", "fs": "farmers_spell", "mnd": "mynethersdelight",
      "ed": "ends_delight", "od": "oceansdelight", "lso": "legendarysurvivaloverhaul", "nat": "naturalist", "be": "betterend", "bn": "betternether",
      "uf": "upfall", "ie": "immersiveengineering", "iss": "irons_spellbooks", "ia": "irons_artifice", "tm": "thaumaturge", "oc": "occultism",
      "ns": "natures_spirit", "sub": "subterrous", "wt": "create_wt", "fb": "framedblocks", "cw": "aeronauticswinds", "wab": "wan_ancient_beasts", "ur": "undead_revamp2"}


def things(text):
    """"iron_ingot*3 fd:beef_stew" -> [("minecraft:iron_ingot", 3), ("farmersdelight:beef_stew", 1)]"""
    out = []
    for w in text.split():
        w, _, n = w.partition("*")
        ns, _, p = w.rpartition(":")
        out.append((f"{NS.get(ns, ns) or 'minecraft'}:{p}", int(n or 1)))
    return out


# theme: snacks | feasts | goods (materials for quests whose own recipe has nothing to give back)
THEME = {k: [[t for t in things(part)] for part in v.split("|")] for k, v in {
    "start": "bread*4 cookie*8 baked_potato*4 wo:apple_jam_toast*2 wo:pear*4 apple*4 wo:cherries*8 pumpkin_pie*2 | fd:beef_stew fd:chicken_soup fd:barbecue_stick*3 wo:honey_glazed_carrots*2"
             "| torch*16 oak_planks*32 coal*8 string*6 leather*3 iron_nugget*9 paper*6 glass_bottle*4",
    "shop": "fd:bacon_sandwich*2 fd:chicken_sandwich*2 wo:plum_jam_toast*2 c:sweet_roll*2 wo:orange*4 fd:honey_cookie*6 | fd:hamburger*2 fd:pasta_with_meatballs fd:steak_and_potatoes"
            "| c:andesite_alloy*8 iron_ingot*4 copper_ingot*6 c:shaft*8 c:cogwheel*4 redstone*6 oak_log*16",
    "heat": "c:bar_of_chocolate*2 c:chocolate_glazed_berries*3 c:builders_tea*2 wo:coffee fd:egg_sandwich*2 wo:chocolate_coffee_beans*4 | fd:hamburger*2 fd:shepherds_pie fd:roasted_mutton_chops"
            "| c:iron_sheet*6 c:copper_sheet*4 redstone*8 copper_ingot*8 iron_ingot*6 coal*12 c:fluid_pipe*4",
    "spell": "fs:goodberry_muffin*2 fs:butter_potato*2 fs:thunder_cotton_candy*2 fs:pumpkin_juice fs:goodberry*6 | fs:salmon_burger*2 fs:wine_beef_stew fs:goodberry_pie_slice*3"
             "| lapis_lazuli*8 paper*8 book*2 amethyst_shard*4 gold_nugget*12 glass_bottle*6",
    "source": "ad:source_berry_cookie*6 ad:source_berry_cupcake*2 an:source_berry_roll*2 ad:source_berry_tea ad:mendosteen_tea | an:source_berry_pie ad:mendosteen_chicken ad:source_berry_pie_slice*3"
              "| an:sourceberry_bush*6 lapis_lazuli*8 amethyst_shard*4 gold_nugget*12 book*2 feather*8",
    "arcana": "pumpkin_pie*2 honey_bottle*2 wo:plum*4 fd:glow_berry_custard kc:flower_tea wo:cherry_jam | fd:mushroom_rice fd:stuffed_potato*2 rabbit_stew"
              "| glass*8 paper*8 book*2 gold_nugget*12 amethyst_shard*4 lapis_lazuli*6 leather*4",
    "ritual": "kc:oolong wo:black_apple_jam fd:hot_cocoa fd:sweet_berry_cookie*6 wo:dried_plum*6 | fd:pumpkin_soup fd:mushroom_rice kc:meat_pie*2"
              "| candle*4 bone*8 gold_nugget*12 paper*8 book*2 oc:datura_seeds*4 string*8",
    "wild": "lso:apple_juice wo:dried_apple*6 wo:dried_pear*6 nat:cooked_venison*3 fd:kelp_roll wo:pear_juice nat:cooked_bass*3 | fd:fish_stew fd:baked_cod_stew fd:grilled_salmon"
            "| lso:purified_water_bottle*2 lso:bandage*3 torch*24 leather*4 string*8 arrow*16 bone_meal*12",
    "cook": "kc:baozi*2 kc:mantou*3 kc:candied_apple_skewer*2 kc:sticky_rice_cake*2 fd:honey_cookie*6 wo:lemonade wo:tiramisu kc:samsa*2 | kc:beef_noodle kc:shengjian_mantou*2 cf:yangzhou_fried_rice fd:ratatouille"
            "| kc:oil*3 kc:rice*12 kc:tomato*6 fd:onion*6 sugar*8 wheat*16 kc:lettuce*4 egg*6 cocoa_beans*6 wo:lemon*4",
    "fight": "cooked_beef*4 fd:bacon_sandwich*2 lso:carrot_juice fd:mutton_wrap*2 golden_carrot*3 wo:dried_cherries*8 | fd:steak_and_potatoes fd:honey_glazed_ham kc:braised_beef fd:bone_broth*2"
             "| arrow*24 gunpowder*6 lso:bandage*4 iron_ingot*4 leather*4 lso:healing_herbs*3",
    "nether": "mnd:scotch_eggs*2 mnd:boiled_egg*4 kn:cooked_strider_meat*3 kn:crimson_fruit*6 mnd:hot_wings*2 | mnd:spicy_noodle_soup mnd:nether_burger*2 kn:blaze_soup kn:golden_kabob*2"
              "| nether_wart*6 quartz*8 glowstone_dust*8 nether_brick*16 magma_cream*3 gold_nugget*18",
    "end": "ed:chorus_cookie*6 ed:bubble_tea be:blossom_berry*6 be:shadow_berry_cooked*4 ed:chorus_fruit_popsicle*2 | ed:ender_noodle ed:ender_congee ed:chorus_flower_pie*2"
           "| ender_pearl*3 chorus_fruit*8 end_stone*32 be:ender_dust*4 obsidian*4",
    "cloud": "uf:cloudberry*6 uf:cloudberry_jelly*2 uf:cloudberry_tart*2 uf:cooked_skygrazer_meat*3 | golden_carrot*8 fd:steak_and_potatoes fd:shepherds_pie"
             "| uf:dense_cloud*16 ender_pearl*3 glowstone_dust*12 uf:cloudberry_seeds*4 iron_ingot*8",
    "sail": "wo:dried_orange*6 wo:iced_coffee wo:lemonade fd:kelp_roll wo:coconut_water wo:dried_coconut*6 | fd:roast_chicken fd:fish_stew fd:shepherds_pie"
            "| white_wool*12 string*12 c:andesite_alloy*12 slime_ball*4 leather*6 c:iron_sheet*6",
}.items()}
# chapter -> theme, stage: 0 first days, 1 andesite, 2 brass and the Nether, 3 electricity and magic, 4 the sky, 5 bosses and the End, 6 the Upfall and the cake
CHAPTER = {k: (v.split()[0], int(v.split()[1])) for k, v in {
    "welcome": "start 0", "first": "start 0", "nexus": "start 0", "web": "start 0", "goals": "start 0", "flow": "start 0", "skills": "start 0", "tiers": "start 0", "handy": "start 0", "gearx": "start 0",
    "andesite": "shop 1", "storage": "shop 2", "extras": "shop 2", "home": "shop 1", "castforge": "shop 2", "metals": "shop 2", "collect": "start 1",
    "brass": "heat 2", "electric": "heat 3", "immersive": "heat 3", "xpworks": "heat 3", "pixel": "heat 3", "guns": "fight 3",
    "arcane": "spell 3", "spells": "spell 3", "wizardry": "spell 3", "mcook": "spell 3", "artifice": "fight 3", "ars": "source 2", "thaum": "arcana 2", "occult": "ritual 3",
    "lso": "wild 1", "packs": "wild 1", "wilds": "wild 0", "animals": "wild 0", "under": "wild 1", "fossils": "wild 2", "beasts": "wild 2",
    "kitchen": "cook 0", "kaleido": "cook 0", "brew": "cook 1", "undead": "fight 1", "gauntlet": "fight 5", "spoils": "fight 5", "legends": "fight 4",
    "nether": "nether 3", "theend": "end 5", "upfall": "cloud 5", "sky": "sail 4", "convergence": "cook 6"}.items()}

# quests that belong to another stage than their chapter
AT = {f"wt.{n}": min(n, 5) for n in range(1, 7)} | {"b.portal": 2, "b.empty": 2, "b.burner": 2, "b.firebox": 2, "m.core": 3, "co.metal2": 2, "co.metal3": 5, "co.power": 3, "co.orbs": 3, "co.eyes": 5, "co.worlds": 5, "co.fly": 5, "co.books": 3, "gx.waystone": 2, "gx.shrine": 1,
      "hd.blast": 1} | {k: 2 for k in ("kn.intro", "kn.parts", "kn.pepper", "kn.fruit", "kn.caterpillar", "kn.rice", "kn.star", "kn.pendant")}

# the Mod Map shows every mod: the snack of the quest is from that mod's corner of the kitchen
MAP = {"web." + k: t for t, ks in {"shop": "create addons storage castforge metals framed", "heat": "electric immersive pixel xp", "fight": "guns artifice cataclysm undead legends throwback fightclub",
       "sail": "sky weather", "spell": "irons wizardry spellfood", "source": "ars arsfood", "ritual": "occult", "arcana": "thaum thaumcreate", "nether": "nether", "end": "farend",
       "cloud": "upfall", "wild": "subterrous fossils beasts lso animals wilds horses packs", "cook": "kitchen farming kaleido brew", "start": "quiet"}.items() for k in ks.split()}

# Materials a quest gives back when its own recipe uses them, the most special first: (how many, from which stage)
REFUND = {i: (n, int(s)) for s, row in {
    5: "uf:dense_cloud*8 uf:mist_gel*2 be:terminite_ingot be:thallasium_nugget*6 be:ender_dust*4 be:blossom_berry*4 be:azure_jadestone*16 be:dragon_tree_stripped_log*8",
    3: "iss:arcane_essence*3 iss:cinder_essence iss:mithril_scrap ia:blackpowder*6 bn:cincinnasite_ingot*3 ie:component_steel ie:ingot_steel*2 ie:plate_steel*2 ie:component_iron "
       "ca:copper_spool ca:copper_wire*4 ie:coal_coke*4 oc:otherstone_slab*8",
    2: "diamond an:source_gem*3 an:magebloom_fiber*2 tm:nugget_thaumium*3 c:brass_ingot*2 c:brass_sheet*2 c:brass_casing*2 c:electron_tube*2 c:fluid_tank*2 c:copper_casing*2 ender_pearl*2 "
       "obsidian*3 ie:ingot_silver*2 ie:ingot_lead*3 an:sourcestone*8 an:archwood_planks*8 cw:cotton*4 quartz*8 glowstone_dust*8 nether_brick*8 blaze_rod*2 blaze_powder*3 magma_block*4",
    1: "gold_ingot*2 c:golden_sheet*2 wt:handle*2 c:propeller c:large_cogwheel*2 c:belt_connector*2 c:chute*2 c:fluid_pipe*4 c:andesite_casing*2 c:copper_sheet*4 c:iron_sheet*4 c:cogwheel*4 "
       "c:shaft*8 c:andesite_alloy*8 fb:framed_cube*8 ie:treated_wood_horizontal*8 slime_ball*3 amethyst_shard*4 lapis_lazuli*6 redstone*8 chain*4 gunpowder*6 iron_bars*8 c:zinc_nugget*9",
    0: "nat:hide*2 lso:healing_herbs*3 lso:plaster*2 fd:canvas*2 wo:coffee_beans*4 wo:roasted_coffee_beans*4 wo:ground_coffee*3 kc:oil*2 kc:rice*8 kc:cooked_rice*2 kc:straw_block*2 "
       "compass book*2 iron_ingot*3 gold_nugget*9 copper_ingot*6 leather*3 honeycomb*4 white_wool*4 string*6 feather*6 paper*6 glass*8 glass_bottle*4 iron_nugget*9 sugar*8 cocoa_beans*4 egg*4 "
       "apple*4 wheat*12 bread*3 bamboo*12 dried_kelp*12 hay_block*2 clay*8 brick*12 coal*8 charcoal*8 stone*32 cobblestone*32 oak_log*8 oak_planks*16 oak_slab*16 stick*16",
}.items() for i, n in things(row) if n}

BULK = {i for i, n in things("stone cobblestone oak_log oak_planks oak_slab stick clay brick")}  # no reward for somebody who has machines

# never a reward: what the tiers are about, boss drops, trophies, templates, creative items
GATED = re.compile(r"kairite_gear|cataclysm:|cataclysm_weaponery:|legendary_monsters:|ec_ad:|creative|_eye$|smithing_template|spawn_egg|netherite|nether_star|elytra|totem|upgrade_orb|"
                   r"create:(precision_mechanism|blaze_burner|mechanical_crafter)$|createaddition:electrum|irons_spellbooks:(mithril_ingot|energized_core|arcane_anvil|divine|.*_rune$)|"
                   r"levitite|gyroscopic|aeternium|nimbusite|enchanted_golden|fold_|(ingot|nugget)_void|wolfram_ingot|dragon_egg|beacon|shulker_shell")
# hand picks that must not come early either; REFUND and THEME goods carry their own stage
STAGE = {i: s for i, (n, s) in REFUND.items()} | {"subterrous:wolfram_nugget": 1, "minecraft:golden_apple": 1, "minecraft:experience_bottle": 2, "minecraft:emerald": 1,
         "minecraft:nether_wart": 2, "minecraft:magma_cream": 2, "minecraft:chorus_fruit": 5, "minecraft:end_stone": 5, "upfall:cloudberry_seeds": 5}
FOOD = {i for snacks, feasts, goods in THEME.values() for i, n in snacks + feasts}

# asked for by a quest -> what is given in its place, for how many. Several: the first the quest does not give already.
INSTEAD = {k.strip(): v.split() for k, v in (ln.split("|") for ln in """
iron_ingot | raw_iron*1 iron_nugget*9
gold_ingot | raw_gold*1 gold_nugget*9
copper_ingot | raw_copper*1 c:copper_sheet*1
c:zinc_ingot | c:zinc_nugget*9
ie:ingot_silver | ie:nugget_silver*9
ie:ingot_lead | ie:nugget_lead*9
ie:ingot_steel | ie:plate_steel*1 ie:component_steel*0.5
c:brass_ingot | c:brass_nugget*9 c:electron_tube*1
c:brass_sheet | c:brass_nugget*9 c:electron_tube*1
c:iron_sheet | c:copper_sheet*1 c:golden_sheet*0.5 raw_iron*1
bn:cincinnasite_ingot | quartz*4 gold_nugget*6
be:terminite_ingot | be:thallasium_nugget*9
iron_block | raw_iron*9
c:andesite_alloy | c:shaft*2 c:large_cogwheel*0.5 c:fluid_pipe*0.5
c:andesite_casing | c:large_cogwheel*2 c:gearbox*0.5 c:shaft*4
c:cogwheel | c:large_cogwheel*0.5 c:shaft*2
c:belt_connector | dried_kelp*8
c:depot | c:shaft*8
c:super_glue | slime_ball*2
c:brass_casing | c:copper_casing*1 c:electron_tube*1
c:fluid_tank | c:fluid_pipe*2 c:copper_sheet*2
c:item_vault | c:copper_casing*1
c:blaze_cake | c:blaze_cake_base*1
ca:copper_spool | c:copper_sheet*2 raw_copper*3
ca:copper_wire | raw_copper*0.5 c:copper_sheet*0.5
ie:coal_coke | coal*2 charcoal*2
ie:component_iron | ie:component_steel*1
ie:treated_wood_horizontal | spruce_planks*1
fb:framed_cube | oak_planks*1
crafting_table | oak_planks*4
oak_log | oak_planks*4 charcoal*1
stick | bamboo*1 oak_planks*0.5
torch | jack_o_lantern*0.25 coal*0.25
string | white_wool*0.25 feather*1
leather | rabbit_hide*3 feather*2
nat:hide | rabbit_hide*3
wt:handle | rabbit_hide*3 raw_iron*2
nether_wart | glowstone_dust*1 quartz*1
iss:arcane_essence | iss:common_ink*0.34 lapis_lazuli*2
an:source_gem | amethyst_shard*2 lapis_lazuli*2
an:sourcestone | an:archwood_planks*1
tm:quicksilver | amethyst_shard*2 gold_nugget*6
oc:otherstone | oc:otherstone_slab*2
be:ender_dust | ender_pearl*0.5 be:thallasium_nugget*2
ia:blackpowder | gunpowder*1 copper_nugget*6
lso:bandage | lso:plaster*1 honey_bottle*0.5
lso:healing_herbs | lso:plaster*1 honey_bottle*0.5
lso:medkit | lso:plaster*6
lso:purified_water_bottle | lso:cactus_juice*1
lso:apple_juice | lso:beetroot_juice*1
kc:oil | kc:flour*2 egg*2
kc:tomato | kc:red_chili*1 carrot*1
kc:raw_dough | kc:flour*2
cf:salt | sugar*1 kc:flour*1
wo:coffee_beans | cocoa_beans*1
wo:ground_coffee | sugar*2 cocoa_beans*1
wo:chocolate_coffee_beans | c:bar_of_chocolate*0.5
wo:coffee | fd:hot_cocoa*1 kc:flower_tea*1
wo:espresso | fd:hot_cocoa*1
wo:iced_coffee | wo:lemonade*1
wo:tiramisu | wo:coconut_macaroon*1
c:builders_tea | kc:barley_tea*1
od:guardian_soup | od:kelp_encrusted_cod*1
fd:beef_stew | fd:chicken_soup*1 fd:bone_broth*1
ad:arch_soup | ad:mendosteen_chicken*1
nat:cooked_venison | cooked_mutton*1
kn:crimson_fruit | kn:warped_fruit*1
mnd:bullet_pepper | mnd:hot_wings*0.5
mnd:hoglin_loin | mnd:hoglin_sausage*1
uf:cloudberry | uf:cloudberry_jelly*0.5
uf:cloudberry_tart | uf:cloudberry_jelly*1
uf:cooked_skygrazer_meat | golden_carrot*1 cooked_beef*1
""".strip().splitlines())}
INSTEAD = {things(k)[0][0]: [(things(w.partition("*")[0])[0][0], float(w.partition("*")[2])) for w in v] for k, v in INSTEAD.items()}
# the last present of the book: the armor that asks for it took four of the same cakes to make
MAY_FINISH = {("s2.set", "create:creative_blaze_cake")}

HAND = {}


def hand(rows):
    for ln in rows.strip().splitlines():
        k, _, v = ln.partition("|")
        HAND[k.strip()] = things(v)


hand("""
w.start | bread*6 torch*8
w.book | book paper*3
w.jei | crafting_table cookie*8
w.gates | wo:pear_jam_toast*2
w.blockxp | baked_potato*4
w.flavor | wo:lemonade cooked_cod*2
w.jade | glow_berries*8
w.configured | cookie*8
w.qol | chest
w.world | wo:dried_apple*6 map
w.seasons | lso:purified_water_bottle*2
w.archie | book
w.map | map wo:pear*4
fs.wood | apple*4
fs.table | oak_planks*16
fs.pick | cobblestone*16
fs.stone | bread*4 torch*8
fs.sword | leather*4
fs.furnace | coal*8
fs.torch | stick*16 coal*4
fs.fire | cooked_mutton*4 coal*4
fs.water | glass_bottle*3 lso:apple_juice
fs.bed | cookie*8 white_wool*3
fs.bag | wo:dried_pear*6 string*4
fs.iron | iron_ingot*3 bread*4
fs.shield | arrow*16
fs.lantern | coal*8 bread*4
fs.canteen | leather*3 lso:carrot_juice
fs.andesite | iron_nugget*18 andesite*16
fs.death | baked_potato*4
fs.now | fd:beef_stew*2 wo:cherry_jam_toast*2
a.alloy | c:andesite_alloy*8 fd:bacon_sandwich*2
a.pick | c:iron_sheet*4 fd:hamburger*2
a.wrench | c:shaft*8 c:cogwheel*2
a.goggles | wo:orange_jam_toast*3
a.cog | c:shaft*8 c:large_cogwheel*2
a.wheel | c:shaft*8 c:gearbox*2 fd:chicken_sandwich*2
a.windmill | white_wool*8 c:super_glue
a.crank | c:shaft*8
a.press | iron_ingot*6
a.sheet | c:iron_sheet*4 leather*3
a.mill | wheat*16
a.fan | c:depot lava_bucket
a.drill | c:andesite_alloy*8
a.saw | oak_log*16
a.depot | c:andesite_alloy*4
a.belt | dried_kelp*12 c:shaft*6
a.chute | c:iron_sheet*4
a.casing | c:andesite_alloy*8 oak_log*4
a.zinc | c:zinc_nugget*18 copper_ingot*6
a.wolfram | sub:wolfram_nugget*4 fd:steak_and_potatoes*2
b.basin | c:andesite_alloy*8
b.firebox | coal*16 wo:coffee*2
b.mixer | c:cogwheel*4 c:andesite_alloy*8
b.tank | c:fluid_pipe*4 copper_ingot*6
b.pump | c:fluid_pipe*6
b.spout | c:copper_sheet*4 glass_bottle*6
b.drain | c:fluid_pipe*4
b.tool | wt:handle*2 fd:hamburger*2
b.diamond | diamond obsidian*4
b.portal | lso:purified_water_bottle*3 golden_carrot*4 gold_ingot*4
b.empty | c:iron_sheet*4 mnd:hot_wings*2
b.burner | blaze_rod*2 coal*16
b.cake | sugar*12 egg*8 wheat*16
b.brass | copper_ingot*8 c:zinc_ingot*4 c:builders_tea*2
b.sheet | c:brass_sheet*2
b.casing | c:brass_ingot*2 oak_log*8
b.deployer | c:brass_sheet*2 c:bar_of_chocolate*2
b.precision | c:golden_sheet*4 c:cogwheel*8 c:shaft*8 fd:shepherds_pie
b.crafter | c:electron_tube*2 c:brass_casing*2
a.crush | c:andesite_alloy*12 raw_iron*12
b.arm | c:brass_sheet*3 c:chocolate_glazed_berries*4
b.vault | c:iron_sheet*6
b.funnel | c:brass_ingot dried_kelp*8
b.sturdy | obsidian*4
e.rolling | c:shaft*8 c:iron_sheet*4 wo:coffee
e.wire | copper_ingot*8
e.spool | ca:copper_wire*6
e.cap | c:copper_sheet*4 redstone*8
e.rod | sub:wolfram_nugget*4
e.alt | ca:copper_spool*2 fd:hamburger*2
e.motor | ca:copper_spool*2 c:bar_of_chocolate*3
e.connector | ca:copper_wire*8
e.electrum | gold_ingot*4 ie:ingot_silver*4 c:builders_tea*2
e.electrumwire | gold_nugget*18
e.bottle | glass_bottle*8 fs:thunder_cotton_candy*2
k.gimbal | compass c:brass_sheet*4
e.component | c:electron_tube*2 redstone*8
b.fac.wolfram | c:brass_sheet*2 c:builders_tea*2
e.fac.silver | ie:ingot_lead*3 c:builders_tea*2
e.fac.scrap | gold_nugget*18 kn:crimson_fruit*6
m.fac.mithril | an:source_gem*4 an:source_berry_pie
k.fac.amber | honeycomb*8 wo:iced_coffee*2
e.netherite | gold_ingot*4 mnd:nether_burger*2
e.npick | diamond mnd:hot_wings*2
e.tesla | ca:copper_spool*2 redstone*16 lightning_rod
e.biomass | ca:cake_base_baked bone_meal*16
e.lbb | c:builders_tea*2
e.barbed | iron_ingot*6
m.essence | iss:arcane_essence*3 fs:goodberry_muffin*2
m.table | iss:common_ink*2 paper*8
m.book | iss:arcane_essence*3 leather*4
m.forge | paper*12 iss:common_ink*2
m.cauldron | glass_bottle*8 nether_wart*4
m.mithril | iss:mithril_scrap fs:butter_potato*3
m.anvil | iss:arcane_essence*4 fs:salmon_burger*2
m.rune | iss:arcane_essence*4
m.orb | iss:arcane_essence*6 gold_ingot*4 fs:wine_beef_stew
m.core | amethyst_shard*8 lapis_lazuli*12
m.arcaneingot | iss:arcane_essence*2 iron_ingot*4
m.compass | ender_pearl*2
k.assembler | c:andesite_alloy*12 slime_ball*4 wo:dried_orange*8
k.gyro | c:brass_ingot*3 iss:arcane_essence*2 fd:roast_chicken
k.levitite | glass*16 slime_ball*4 fd:fish_stew*2
k.envelope | white_wool*16 string*8
k.burner | blaze_powder*4 coal*16
k.sail | white_wool*12 stick*16
k.rope | string*16
k.cannon | potato*32
g.intro | fd:steak_and_potatoes
boss.mech.eye | golden_carrot*8 lso:medkit
boss.abyss.eye | od:guardian_soup golden_carrot*8
boss.flame.eye | kn:blaze_soup golden_carrot*8
boss.cursed.eye | fd:honey_glazed_ham golden_carrot*8
boss.storm.eye | od:kelp_encrusted_cod*3 golden_carrot*8
boss.void.eye | ed:ender_noodle ender_pearl*4
boss.desert.eye | lso:cactus_juice*3 golden_carrot*8
boss.monstrous.eye | mnd:spicy_noodle_soup golden_carrot*8
boss.mech.kill | golden_apple*2 diamond*4 iron_block*2 kc:braised_beef
boss.abyss.kill | golden_apple*2 diamond*4 prismarine_crystals*16 od:guardian_soup*2
boss.flame.kill | golden_apple*2 diamond*4 blaze_rod*8 kn:blazing_kabob*3
boss.cursed.kill | golden_apple*2 diamond*4 gold_ingot*12 fd:honey_glazed_ham
boss.storm.kill | golden_apple*2 diamond*4 lapis_lazuli*24 fd:baked_cod_stew*2
boss.void.kill | golden_apple*2 diamond*4 ender_pearl*8 ed:ender_congee*2
boss.desert.kill | golden_apple*2 diamond*4 gold_ingot*12 lso:cactus_juice*4
boss.monstrous.kill | golden_apple*2 diamond*4 obsidian*16 mnd:nether_burger*3
boss.deadking | golden_apple*2 iss:arcane_essence*8 emerald*8 fs:wine_beef_stew
boss.firelord | golden_apple*2 iss:cinder_essence*3 blaze_rod*6 fs:cinderous_hotpot
boss.necro | iss:arcane_essence*3 bone*16
boss.cryo | iss:arcane_essence*3 blue_ice*8
c.cake | cake golden_apple*8 diamond_block fs:red_velvet_cake
c.motor | c:brass_casing*16 c:sweet_roll*4
c.energy | ca:copper_spool*8 wo:coffee*4
c.tank | c:fluid_tank*8 c:bar_of_chocolate*6
c.crate | c:item_vault*4 kc:sticky_rice_cake*4
c.done | cake*3 firework_rocket*64 golden_apple*4
ar.gem | an:sourceberry_bush*6 lapis_lazuli*8
ar.notebook | ad:source_berry_cookie*6
ar.jar | an:archwood_planks*8 glass*8
ar.volcanic | coal*16 an:source_gem*2
ar.agro | bone_meal*16 oak_sapling*4
ar.vitalic | wheat*24
ar.mycelial | ad:source_berry_cupcake*3
ar.alch | nether_wart*4 glass_bottle*6
ar.book | an:source_gem*3 paper*6
ar.apparatus | an:sourcestone*16 an:source_gem*4 an:source_berry_pie
ar.imbue | an:source_gem*4 lapis_lazuli*12 ad:source_berry_tea
ar.core | an:source_gem*3
ar.sorcerer | an:magebloom_fiber*4
ar.apprentice | an:source_gem*6 ad:source_berry_cupcake*3
ar.archmage | an:source_gem_block*2 diamond*2 ad:arch_soup*2
ar.chimera | golden_apple*2 an:source_gem_block*3 ad:grilled_wilden_meat*4
ar.wither | golden_apple*2 diamond*3 soul_sand*16 fd:steak_and_potatoes*2
ar.thread | an:magebloom_fiber*4
ar.starby | gold_nugget*24 an:sourceberry_bush*8
ar.whirli | an:archwood_planks*16 bone_meal*16
ar.drygmy | wheat*24 ad:mendosteen_tea*2
ar.wixie | glass_bottle*8 nether_wart*4
ar.bookwyrm | book*3 feather*8
ar.dominion | an:source_gem*2 gold_ingot*2
ar.well | an:source_gem*3 lso:purified_water_bottle*2
ar.transcribe | paper*12 ad:source_berry_cookie*6
th.book | book*2 pumpkin_pie*2
th.scribe | feather*8 ink_sac*4
th.goggles | glass*8 leather*3
th.meter | gold_ingot*3
th.ore | lso:bandage*3 torch*16
th.quick | gold_nugget*18
th.workbench | paper*8 oak_planks*32
th.crucible | tm:quicksilver*3 fd:mushroom_rice
th.thaumium | iron_ingot*8 tm:quicksilver*3 fd:stuffed_potato*2
th.void | ender_pearl*3
th.tube | glass*8 gold_nugget*9
th.jar | glass*16
th.alembic | c:brass_sheet*2 wo:cherry_jam
th.vis | amethyst_shard*6 gold_ingot*2
th.matrix | tm:stone_arcane*16 amethyst_shard*8 rabbit_stew*2
th.golem | clay_ball*16 iron_ingot*6
th.seal | clay_ball*8 paper*6
th.grapple | string*12 slime_ball*4
th.focus | leather*4 gold_ingot*2
th.eldritch | golden_apple ender_pearl*3 rabbit_stew
th.praetor | gold_ingot*4 fd:stuffed_potato*2
th.ewarden | golden_apple*2 diamond*2 fd:mushroom_rice*2
th.egolem | golden_apple*2 diamond*2 iron_ingot*16
th.hierophant | golden_apple*4 diamond*4 emerald*8 fd:stuffed_pumpkin
th.taint | lso:bandage*4 honey_bottle*2
tc.plating | tm:nugget_thaumium*6
tc.casing | tm:nugget_thaumium*6 oak_log*8
tc.assembler | c:brass_sheet*3 tm:nugget_thaumium*6
tc.turbine | c:shaft*8 c:propeller*2
tc.engine | c:cogwheel*6 c:brass_sheet*2 honey_bottle*3
tc.ignis | blaze_powder*2 coal*16
tc.crusher | raw_iron*16
tc.drill | tm:nugget_thaumium*4 c:andesite_alloy*8
th.exchange | redstone*12 glowstone_dust*8
th.arcana | an:source_gem*3
tc.packager | glass*12 c:cardboard*8
tc.pech | gold_nugget*24 pumpkin_pie*3
s.book | iss:uncommon_ink iss:arcane_essence*4 fs:goodberry_muffin*3
s.scroll | paper*8 iss:common_ink*2
s.ink | glass_bottle*6 fs:pumpkin_juice
s.staff | iss:arcane_essence*3
s.ice | blue_ice*4 packed_ice*16
s.blood | fd:bone_broth*2 iss:arcane_essence*4
s.elixir | glass_bottle*6 nether_wart*4
s.netherite | iss:arcane_essence*6 gold_ingot*4
s.orbs | fs:goodberry_muffin*2
s.orb.fire | blaze_powder*6 iss:arcane_essence*4
s.orb.ice | blue_ice*6 iss:arcane_essence*4
s.orb.lightning | copper_ingot*16 iss:arcane_essence*4
s.orb.holy | gold_ingot*4 iss:arcane_essence*4
s.orb.ender | ender_pearl*4 iss:arcane_essence*4
s.orb.blood | fd:bone_broth*2 iss:arcane_essence*4
s.orb.evocation | emerald*4 iss:arcane_essence*4
s.orb.nature | bone_meal*32 iss:arcane_essence*4
s.orb.cooldown | lapis_lazuli*16 iss:arcane_essence*4
s.orb.protection | iron_ingot*12 iss:arcane_essence*4
s.apoth | fs:butter_potato*3 nether_wart*4
s.pyromancer | blaze_powder*4 fs:salmon_burger
wz.bucket | c:fluid_pipe*4
wz.scone | sugar*8 wheat*12
wz.mithril | iss:mithril_scrap
ia.bullet | ia:blackpowder*6
ia.gunslinger | ia:blackpowder*6 cooked_beef*4
ia.rifle | ie:ingot_steel*2 fd:honey_glazed_ham
ia.illificer | golden_apple ia:blackpowder*12 fd:steak_and_potatoes
l.intro | lso:purified_water_bottle
l.purifier | charcoal*8 lso:apple_juice*2
l.thermo | snowball*16 lso:purified_water_bottle
l.string | string*12
l.aid | lso:healing_herbs*4 lso:bandage*2
l.bandage | lso:healing_herbs*4 string*6
l.medkit | lso:bandage*4
l.heart | golden_apple lso:glow_berries_juice*2
l.sun | bone_meal*12
l.cal | wheat_seeds*8 beetroot_seeds*8 carrot*8
l.chalice | lso:sweet_berries_juice*2
p.pack | leather*4 wo:dried_apple*8
p.token | emerald*2 lso:apple_juice*2
f.amber | emerald*2 fd:fish_stew
f.claw | emerald*2 bone_meal*12
f.core | emerald*2 moss_block*8
f.coral | emerald*2 nat:cooked_bass*4
f.horn | emerald*3 obsidian*3
f.talon | emerald*3 arrow*24
f.toxin | emerald*2 honey_bottle*2
f.chorus | emerald*4 ender_pearl*2
f.archie | bone*12 cooked_beef*4
f.toxl | nat:cooked_catfish*4 lso:bandage*3
f.crusher | bone*12 golden_carrot*4
f.meat | coal*16
f.shield | iron_ingot*6
wb.trader | brick*12 bread*4
wb.skulls | wo:dried_pear*6 amethyst_shard*4
wb.breed | fd:roast_chicken wheat*24
wb.quicksand | arrow*16
wb.eateregg | torch*16 lso:bandage*2
wb.tooth | cooked_beef*4 leather*3
wb.club | golden_carrot*3
wb.fear | lso:bandage*4 golden_carrot*4
wb.goat | cooked_mutton*4 string*6
wb.crusheregg | torch*16 lso:purified_water_bottle*2
wb.spike | flint*8 lso:bandage*3
wb.glideregg | torch*16 bamboo*12
wb.dance | salmon*4 feather*6
wb.surferegg | torch*16 fd:kelp_roll
wb.surfer | nat:cooked_bass*4 leather*4
wb.surferarmor | dried_kelp*12
wb.reef | fd:fish_stew bone_meal*12
wb.walkeregg | torch*16 cooked_beef*3
wb.walker | leather*6 wo:dried_apple*6
wb.soareregg | torch*16 cooked_mutton*3
wb.soarer | fd:grilled_salmon feather*8 leather*4
wb.stew | kc:tomato*4 brown_mushroom*4
x.intro | fd:honey_glazed_ham
x.forge | obsidian*8 blaze_powder*8 fd:steak_and_potatoes
x.helm | golden_apple*2 blaze_rod*4 fd:honey_glazed_ham
x.elytra | firework_rocket*32
x.cursed | gold_ingot*8 kc:braised_beef
x.gauntlet | ender_pearl*6 golden_carrot*6
x.tidal | prismarine_crystals*8 od:honey_fried_kelp*4
x.crab | amethyst_shard*8 cooked_cod*4
x.golem | ender_pearl*4 fd:steak_and_potatoes
x.kobo | bone*8 cooked_beef*4
x.coral | prismarine_shard*8 cooked_salmon*4
u.raw | torch*24 sub:wolfram_nugget*3
u.tools | sub:wolfram_nugget*3 stick*16
u.spark | glow_berries*8
u.sparkslime | slime_ball*4 nat:cooked_bass*3
u.citrine | amethyst_shard*4 torch*16
u.miasmer | lso:bandage*4 honey_bottle*2
u.warden | golden_apple*2 sculk*16 fd:fish_stew*2
n.intro | wo:dried_apple*6 compass
n.coconut | wo:coconut_water wo:coconut_macaroon*3
n.cattail | nat:cooked_catfish*3
n.fern | bone_meal*8
n.hibiscus | wo:orange_juice
n.cheese | bread*4 apple*4
n.horse | hay_block*4 golden_carrot*2
n.elder | prismarine_shard*16 sponge*2 od:guardian_soup
x.board | carrot*6 potato*6 apple*4
x.knife | beef*4 chicken*4
x.stove | kc:oil*3 coal*8
x.skillet | kc:oil*4 egg*6
x.pot | bowl*8 carrot*8 potato*8
x.rice | kc:rice*8 bowl*4
x.tomato | kc:tomato_seed*4 kc:lettuce_seed*4
x.rich | brown_mushroom*8 red_mushroom*8 bone_meal*16
x.stew | beef*4 carrot*6 bowl*4
x.soup | beetroot*6 potato*6 bowl*4
x.tea | sugar*8 honey_bottle
x.pie | apple*8 sugar*8 wheat*12
x.fert | bone_meal*32
x.ocean | fd:onion*6 kc:tomato*6 bowl*4
x.squid | kc:oil*2 od:tentacle_on_a_stick*3
x.fugu | kc:rice*8 dried_kelp*12
x.nether | crimson_fungus*4 mnd:bullet_pepper*4
x.hoglin | mnd:hot_wings*3 mnd:bullet_pepper*4
x.end | sugar*12 glass_bottle*6
x.dragon | kc:oil*4 golden_carrot*8
x.shulker | kc:oil*4 fd:onion*6
x.roost | wheat_seeds*16 egg*8
x.net | nat:cooked_bass*4 string*12
x.lender | kc:oil*4 fd:onion*8 bowl*8
x.leviathan | wo:lemon*8 golden_carrot*8
x.maled | sweet_berries*24 golden_carrot*8
z.intro | torch*8 cooked_beef*2
z.dungeon | cooked_beef*4 lso:bandage*4
wt.intro | torch*8 cookie*8
wt.1 | torch*24 fd:beef_stew
wt.2 | arrow*24 mnd:hot_wings*2
wt.3 | golden_carrot*4 jack_o_lantern*2
wt.4 | golden_apple fd:steak_and_potatoes
wt.5 | golden_apple*2 fd:steak_and_potatoes*2
wt.6 | golden_apple*3 fd:honey_glazed_ham
z.eye | arrow*24
z.acid | glass_bottle*6
z.tooth | bone_meal*16
z.ore | torch*24 lso:bandage*3
z.ingot | iron_ingot*8 fd:steak_and_potatoes
z.carmor | iron_ingot*8
z.immortal | golden_apple*2 emerald*6 fd:honey_glazed_ham
z.somno | golden_apple*2 wo:coffee*4 emerald*6
z.horrors | golden_apple*2 emerald*6 kc:braised_beef
z.extract | wo:espresso*2 honey_bottle*2
z.prim | leather*8 golden_apple
z.parts | bone_meal*8
z.moon | bone_meal*24 golden_carrot*4
z.wolf | bone*8 cooked_mutton*4
z.bear | honey_bottle*3 cooked_salmon*4
t.link | c:brass_sheet*2 c:sweet_roll*2
t.terminal | c:electron_tube*2 c:brass_casing*2 fd:pasta_with_meatballs
t.crafting | c:brass_sheet*3 fd:bacon_sandwich*3
t.chest | oak_planks*32
v.track | c:andesite_alloy*8 iron_nugget*18
v.schem | paper*12 c:andesite_alloy*8 gunpowder*8
v.cannon | potato*32
v.trade | emerald*4
v.fanc | white_dye*8 blue_dye*8
v.cotton | cw:cotton*4 bone_meal*8
d.saw | fb:framed_cube*16 c:sweet_roll*2
d.copycat | c:zinc_ingot*2
d.board | c:zinc_ingot*2
d.beam | c:zinc_ingot*2
d.chime | bamboo*16
k.roll | cookie*8
bn.intro | mnd:boiled_egg*4
bn.cinc | gold_nugget*18 mnd:hot_wings*2
bn.ruby | golden_carrot*4 quartz*12 kn:golden_kabob*2
bn.diamond | diamond
bn.template | gold_ingot*6
bn.flame | golden_apple*2 blaze_rod*4 mnd:nether_burger*3
bn.apple | wo:black_apple_juice*2
bn.agave | glass_bottle*6 bn:agave_leaf*4
bn.naga | golden_carrot*4 magma_cream*3
bn.jelly | gunpowder*8 mnd:scotch_eggs*2
bn.pig | leather*6 mnd:boiled_egg*4
bn.skel | bone*12 arrow*24
be.dragon | golden_apple*4 diamond*4 firework_rocket*16 dragon_breath*4 ed:dragon_meat_stew
be.dust | ender_pearl*3
be.crystal | amethyst_shard*8 ed:chorus_fruit_popsicle*2
be.anvil | ed:ender_noodle ender_pearl*4
be.sword | diamond*2 ed:chorus_flower_pie*2
be.aarmor | golden_apple*2 diamond*2 ed:ender_noodle
be.aet | be:terminite_ingot*2 ender_pearl*4 ed:ender_congee
be.cryst | amethyst_shard*16 diamond
be.elytra | firework_rocket*48 ed:ender_noodle
be.eternal | ender_pearl*6 glass*16
be.moth | string*12 be:blossom_berry*6
be.silk | string*16
be.slime | slime_ball*6 ed:chorus_cookie*6
be.walker | bone*12 ed:bubble_tea*2
be.fish | wo:lemon*4 kc:rice*8
k.eyes | blaze_powder*4 fd:steak_and_potatoes*2
uf.frame | glowstone_dust*12
uf.key | glass*16 uf:cloudberry*4
uf.enter | golden_apple*2 firework_rocket*32 uf:cloudberry_tart*3
uf.berry | uf:cloudberry_seeds*4 sugar*8
uf.graze | uf:cloudberry_jelly*2 coal*8
uf.hamlet | emerald*8 uf:cloudberry_tart*2
uf.narmor | golden_apple*2 diamond*2 uf:cooked_skygrazer_meat*4
uf.mask | uf:mist_gel*4 lso:bandage*4
uf.watch | redstone*16 gold_ingot*4
uf.glass | glass*32 uf:cloudberry_jelly*3
uf.larmor | golden_apple*4 diamond*4 fd:shepherds_pie*2
uf.quantum | ender_pearl*8 quartz*24
uf.sceptre | ender_pearl*6 uf:cloudberry_tart*3
uf.fold | golden_carrot*12 ender_pearl*4
uf.warden | golden_apple*6 diamond*8 emerald*16 fd:steak_and_potatoes*3
uf.heart | diamond_block golden_apple*2 uf:cloudberry_tart*4
uf.source | glowstone_dust*16
ei.xp | experience_bottle*8 c:bar_of_chocolate*3
ei.hatch | experience_bottle*4
ei.enchanter | lapis_lazuli*32 book*6 fd:shepherds_pie
ei.forger | iron_ingot*16 lapis_lazuli*16 fd:hamburger*2
ei.cake | experience_bottle*12 sugar*12 egg*8
ek.bark | an:archwood_planks*16
ek.jam | sugar*8 glass_bottle*4
ek.jelly | ad:source_berry_cookie*6 slime_ball*3
ek.soup | an:sourceberry_bush*8 bowl*4
ek.wilden | fd:onion*6 bowl*4
ek.stew | ad:source_berry_tea*2 kc:tomato*6
ek.chimera | honey_bottle*4 kc:rice*8
ek.honey | golden_apple*2 honey_bottle*4 ad:mendosteen_chicken
ek.eknife | gold_ingot*4 an:source_gem*6
ek.pot | iss:arcane_essence*3 fs:goodberry*8 bowl*4
ek.season | milk_bucket fs:goodberry*6
ek.cheese | milk_bucket bread*4
ek.pizza | wheat*24 kc:tomato*8
an.net | string*8 nat:cooked_bass*2
an.fly | dandelion*6 poppy*6
an.goop | glow_berries*8 glass_bottle*3
an.hide | leather*4
an.fur | leather*4 nat:cooked_venison*4
an.antler | bone_meal*12 apple*4
an.venison | potato*6 coal*8
an.mammoth | coal*16 leather*6
an.fat | string*8 torch*16
an.gland | lso:bandage*4 honey_bottle*2
an.tooth | arrow*24
ie.press | ie:ingot_steel*3 c:iron_sheet*8 fd:hamburger*2
ie.crusher | ie:ingot_steel*4 raw_iron*24 fd:shepherds_pie
ie.arc | ie:ingot_steel*8 ie:coal_coke*16 fd:hamburger*4
ie.excavator | ie:ingot_steel*8 torch*32 fd:roasted_mutton_chops*2
ie.coke | coal*24
ie.steel | ie:ingot_steel*2 ie:coal_coke*8 fd:shepherds_pie
ie.mold | ie:ingot_steel*2
ie.squeezer | wheat_seeds*32 bread*4
ie.ferment | sugar_cane*16 potato*16
ie.refinery | redstone*16 c:fluid_pipe*8 wo:coffee*2
ie.graphite | ie:coal_coke*8
ie.revolver | gunpowder*8 copper_ingot*8
ie.casull | gunpowder*8 copper_ingot*8
ie.ap | gunpowder*12 ie:ingot_steel*2
oc.intro | book*2 oc:datura_seeds*4 kc:oolong
oc.dream | oc:datura_seeds*6
oc.fire | oc:otherstone*8 fd:hot_cocoa
oc.wood | oak_sapling*6 bone_meal*12
oc.chalk | bone_meal*16 candle*4
oc.crusher | gold_ingot*3 ie:ingot_silver*3 raw_iron*16
oc.colour | candle*6 glowstone_dust*8 fd:hot_cocoa*2
oc.gem | lapis_lazuli*12
oc.pick | ie:ingot_silver*4 gold_nugget*18
oc.iesnium | iron_ingot*12 candle*8 fd:pumpkin_soup*2
oc.matrix | quartz*16 ender_pearl*2
oc.stab | copper_ingot*16 blaze_powder*4
oc.remote | ender_pearl*3 redstone*12
oc.mine | iron_ingot*12 oc:otherstone*16 kc:meat_pie*3
oc.miner | iron_ingot*12 torch*32
oc.soul | gold_ingot*3 soul_sand*16
oc.familiar | gold_ingot*4 bone*16 wo:black_apple_jam*2
oc.afrit | blaze_rod*4 candle*12 fd:pumpkin_soup*2
oc.marid | prismarine_crystals*16 diamond*3 kc:meat_pie*4
oc.cruelty | rabbit_stew*2 bone*16
cg.intro | cooked_beef*2
cg.form | ie:plate_steel*2
cg.pierce | gunpowder*8 copper_ingot*8
cg.tank | c:fluid_pipe*4
cw.shape | iron_ingot*4
cw.molten | iron_ingot*8 lso:purified_water_bottle*2
cw.ingot | iron_ingot*4
cw.head | wt:handle*3 iron_ingot*4
an.iron | iron_ingot*16 fd:bacon_sandwich*2
an.armor | golden_apple*2 diamond*2 fd:steak_and_potatoes*2
cy.pick | golden_carrot*8 obsidian*8
og.molten | ie:ingot_lead*4
og.electrum | gold_ingot*6 ie:ingot_silver*6 fd:steak_and_potatoes
al.casing | copper_ingot*8 oak_log*8
al.forge | brick*16 coal*16 fd:honey_cookie*6
al.bear | leather*6 cooked_salmon*8
al.bearnether | gold_ingot*4 cooked_salmon*12
lm.eyes | golden_carrot*6 compass
lm.frost | golden_apple*2 diamond*2 blue_ice*8 fd:honey_glazed_ham
lm.moss | golden_apple*2 emerald*6 moss_block*16 fd:steak_and_potatoes
lm.cloud | golden_apple*2 emerald*6 feather*16 kc:braised_beef
lm.guardian | golden_apple*2 prismarine_crystals*12 od:guardian_soup
lm.paladin | golden_apple*2 gold_ingot*8 fd:steak_and_potatoes
lm.sentinel | golden_apple*2 gold_ingot*8 lso:cactus_juice*3
lm.skeleto | golden_apple*2 bone_block*8 quartz*24 mnd:nether_burger*2
lm.fungus | golden_apple*2 warped_fungus*8 nether_wart*12 mnd:spicy_noodle_soup
lm.lava | golden_apple*2 magma_cream*8 obsidian*8 kn:blaze_soup
lm.wither | golden_apple*2 soul_sand*16 diamond*2 kn:golden_kabob*3
lm.chorusent | golden_apple*2 ender_pearl*6 ed:chorus_flower_pie*2
lm.mimic | golden_apple*2 ender_pearl*4 diamond*2 ed:ender_congee
lm.obliterator | golden_apple*4 diamond*6 emerald*12 fd:honey_glazed_ham*2
lm.annihilator | golden_apple*2 diamond*2 kc:braised_beef*2
kc.rice | egg*6 kc:rice*8
kc.borscht | beetroot*8 kc:tomato*6 bowl*4
kc.oil | kc:oil*4 potato*8
kc.dough | wheat*16 kc:mantou*2
kc.steamer | kc:raw_dough*4 kc:baozi*2
kc.teapot | kc:tea_seed*4 kc:oolong
kn.intro | mnd:bullet_pepper*4 mnd:hot_wings*2
kn.parts | mnd:hoglin_loin*2 kn:golden_kabob
kn.pepper | bowl*4 soul_sand*8
kn.fruit | sugar*8 kn:crimson_salad
kn.caterpillar | nether_wart*4 stick*8
kn.rice | kc:rice*8 kc:oil*2
kn.star | kn:blaze_soup kc:tomato*6
kn.pendant | gold_ingot*3
kf.salt | cf:salt*4 cf:salted_egg*2
kf.jar | kc:lettuce*8 cf:salt*4
kf.egg | egg*8
kf.eggplant | cf:eggplant_seed*4 kc:oil*2
kf.fish | wo:lemon*4 cf:salt*2
kf.tea | milk_bucket sugar*8
gx.shrine | glow_berries*8 iron_ingot*3
gx.waystone | ender_pearl pumpkin_pie*2
gx.scrap | paper*8 lso:bandage*2
nx.curio | paper*6 cookie*8
hd.drip | glass_bottle*2
hd.string | string*4 white_wool*2
hd.saddle | hay_block*2 apple*4
hd.leather | leather*3
hd.blast | gunpowder*4 bread*4
co.metal1 | raw_iron*16 raw_copper*24 raw_gold*8 fd:beef_stew
co.metal2 | c:brass_ingot*3 iron_ingot*12 fd:hamburger*2
co.metal3 | diamond*2 golden_apple mnd:nether_burger*2
co.wood1 | oak_sapling*4 cherry_sapling*4 bone_meal*16 wo:cherry_pie_slice*3
co.wood2 | bone_meal*32 wo:pear_pie_slice*3 honey_bottle*3
co.books | book*6 ink_sac*8 fs:goodberry_muffin*3
co.power | c:shaft*32 ca:copper_spool*2 wo:espresso*2
co.fly | firework_rocket*48 wo:iced_coffee*2
co.orbs | iss:arcane_essence*16 diamond*3 fs:wine_beef_stew*2
co.eyes | golden_apple*4 diamond*4 fd:honey_glazed_ham*2
co.worlds | golden_apple*3 emerald*16 cake
cb.intro | wo:lemon_jam_toast
cb.cherry | wo:coffee_beans*4 bone_meal*8
cb.bean | wo:coffee_beans*4 charcoal*4
cb.roast | wo:roasted_coffee_beans*4
cb.ground | wo:ground_coffee*3 glass_bottle*3
cb.coffee | wo:ground_coffee*3 sugar*8 wo:tiramisu
cb.espresso | wo:ground_coffee*4 wo:orange_pie_slice*2
cb.latte | milk_bucket sugar*6
cb.mocha | cocoa_beans*8 sugar*6
cb.iced | snowball*16 wo:ground_coffee*3
cb.sweets | cocoa_beans*8 egg*4
cb.lasting | redstone*8
cb.potent | glow_berries*8 wo:lemonade
cb.gilded | gold_nugget*18
cb.frosted | snowball*16 wo:orange_juice
cb.fiery | coal*12 cooked_beef*3
cb.vital | lso:healing_herbs*3 apple*4
cb.arcane | lapis_lazuli*6 kc:sticky_rice_cake*2
cb.caffeinated | wo:ground_coffee*4 cookie*8
cb.energized | redstone*8 copper_ingot*8
cb.over | golden_apple redstone*16 wo:espresso*2
cb.phased | honey_bottle*2 wo:dried_cherries*8
cb.hushed | white_wool*8 honey_bottle*2
cb.withered | bone*8 milk_bucket
cb.volatile | gunpowder*8 lso:bandage*3
cb.washed | redstone*8 wo:lemonade
c.trophy.essence_of_the_storm | milk_bucket cooked_salmon*4
c.trophy.monstrous_horn | milk_bucket golden_carrot*8
c.trophy.void_core | wheat*24 ender_pearl*3
c.trophy.divine_soulshard | honey_bottle*4 sweet_berries*16
ar.creo | c:shaft*8 an:sourceberry_bush*4
th.amber | honey_bottle*2
th.armor | tm:nugget_thaumium*4 wo:plum*4
th.cloth | iss:common_ink*2 white_wool*4
m.armor | leather*4 iss:common_ink*2
l.coat | leather*3
l.ring | lso:apple_juice snowball*8
f.wolfarmor | sub:wolfram_nugget*4 leather*4
f.armor | emerald*4 leather*6 fd:fish_stew
f.coralarmor | emerald*3 nat:cooked_bass*4
f.obsarmor | emerald*3 obsidian*3
f.sculkarmor | emerald*3 honey_bottle*2
f.chorusarmor | emerald*3 ender_pearl*2
f.therimossarmor | emerald*3 lso:healing_herbs*3
f.lushmace | emerald*2 nat:cooked_venison*3
f.ribbow | arrow*32 string*6
f.totem | emerald*2 lso:bandage*4
f.glider | leather*4 wo:dried_apple*8
x.ancient | gold_ingot*4 lso:cactus_juice*2
x.black | iron_ingot*8 cooked_beef*4
x.witherite | redstone*16 fd:bacon_sandwich*2
x.cursium | gold_ingot*4 golden_carrot*4
x.ignitium | blaze_rod*4 kn:golden_kabob*2
x.bulwark | blaze_rod*3 golden_carrot*4
x.annihilator | iron_ingot*8 kc:braised_beef
x.incinerator | blaze_rod*3 cooked_beef*4
u.torch | glow_berries*6 torch*16
u.bulwark | sub:wolfram_nugget*2 cooked_beef*3
n.lantern | glow_berries*6 paper*6
x.slicer | kc:tomato*6 fd:onion*6 kc:mantou*3
x.sprinkler | wheat_seeds*16 carrot*8
x.pepper | mnd:hot_wings*2
x.vacuum | wheat*24 bone_meal*16 kc:sticky_rice_cake*2
z.mace | lso:bandage*4 cooked_beef*4
z.smokebomb | gunpowder*6
z.dagger | bone*8 cooked_beef*4
z.sword | wt:handle*2 lso:bandage*3
z.set | iron_ingot*8 fd:mutton_wrap*2
z.chain | c:iron_sheet*6
v.cart | rail*32 c:andesite_alloy*4
v.steam | c:copper_sheet*4 coal*16
v.controller | redstone*12
v.tank | c:copper_sheet*4 bread*4
d.window | glass*16
d.lantern | candle*4 iron_nugget*9
bn.ingot | coal*8 kn:crimson_fruit*6
bn.forge | coal*24 mnd:hot_wings*2
bn.pick | bn:cincinnasite_ingot*3 wt:handle*2
bn.rubyarmor | gold_ingot*4 golden_carrot*4
bn.herbal | nether_wart*4 glass_bottle*6
bn.bowl | mnd:spicy_noodle_soup
be.term | be:ender_dust*4 be:thallasium_nugget*9 ed:chorus_cookie*6
be.tarmor | ender_pearl*4 ed:ender_noodle
uf.compass | uf:dense_cloud*8 firework_rocket*8
uf.nimb | diamond*2 iron_ingot*8 uf:cloudberry_tart*2
uf.ntemp | diamond emerald*6
uf.shard | glass*16 uf:cloudberry_jelly*2
uf.lev | diamond*2 uf:cooked_skygrazer_meat*4
ek.mknife | iss:mithril_scrap fs:salmon_burger*2
ek.rune | iss:arcane_essence*3 fs:thunder_cotton_candy*2
ek.orb | iss:arcane_essence*6 fs:wine_beef_stew
ek.beet | fs:amethyst_beetroot_seeds*2 bone_meal*8
ek.egg | snowball*16 fs:goodberry_muffin*2
an.sack | leather*3 wo:dried_pear*6
an.whistle | bone*6 cooked_beef*2
an.pets | beef*12 bread*6
an.bear | salmon*8 honeycomb*4
an.bearhide | leather*4 cooked_salmon*4
ie.intro | book ie:treated_wood_horizontal*16 fd:hamburger
ie.blast | coal*24 brick*24
ie.ores | iron_ingot*6 torch*24
ie.diesel | redstone*16 c:fluid_pipe*8 fd:shepherds_pie*2
ie.drill | ie:ingot_steel*2 torch*32 c:builders_tea*2
ie.railgun | ie:ingot_steel*4 ca:copper_spool*2 fd:shepherds_pie
oc.foliot | book*2 candle*4
oc.storage | ender_pearl*3 quartz*16 fd:pumpkin_soup*2
oc.djinni | book*3 candle*8 fd:pumpkin_soup
pp.intro | c:bar_of_chocolate
pp.overlock | c:copper_sheet*8 coal*24 wo:coffee*2
pp.alloy | ie:plate_steel*4 c:brass_ingot*3 fd:shepherds_pie
pp.tosaki | ie:plate_steel*4 c:fluid_tank*2 fd:hamburger*2
cg.sulfur | gunpowder*12
cg.engine | c:copper_sheet*6 coal*16 fd:mutton_wrap*2
cw.handle | leather*3 string*6
cw.broken | iron_nugget*9
mix.fit | gunpowder*16 cooked_beef*8
mix.fitall | golden_apple*2 cake
s2.goal | cookie*16
s2.alloy | c:blaze_cake*8 golden_apple*2
s2.core | diamond*8 ender_pearl*8
s2.helmet | c:blaze_cake*4 golden_apple*4
s2.chestplate | c:blaze_cake*4 cake*2
s2.leggings | c:blaze_cake*4 wo:tiramisu*4
s2.boots | c:blaze_cake*4 fd:hamburger*4
l.tea | sugar*8 glass_bottle*6
l.goldtea | honey_bottle*3 bone_meal*16
ie.kiln | coal*16 sand*16
ie.hemp | string*8 bone_meal*8
ie.create | copper_ingot*4 iron_nugget*9
ie.hot | c:fluid_pipe*8 fd:shepherds_pie
ie.plastic | ie:treated_wood_horizontal*16 wo:coffee*2
ie.board | redstone*16 copper_ingot*8
ie.veins | torch*32
cb.chai | sugar*12 glass_bottle*4
cb.essence | glass_bottle*6
cb.mighty | glass_bottle*4 cooked_beef*4
cb.swift | sugar*12 wo:lemonade
cb.renewing | glass_bottle*4 golden_apple
cb.fireproof | glass_bottle*4 cooked_porkchop*4
cb.nocturnal | glass_bottle*4 golden_carrot*4
cy.sword | golden_apple cooked_beef*6
cy.shovel | golden_carrot*6
cy.hoe | wheat_seeds*16 golden_carrot*4
cy.axe | oak_log*32 golden_carrot*4
an.diamond | diamond iron_ingot*12 fd:hamburger*2
an.emerald | emerald*2
al.bronze | copper_ingot*8 fd:honey_cookie*6
al.bell | copper_ingot*6
lm.greatfrost | blue_ice*4 golden_carrot*4
lm.totem | bone_meal*16 golden_carrot*4
lm.boots | leather*4 feather*12
lm.anchor | iron_ingot*8 cooked_cod*4
lm.knight | iron_ingot*8 fd:mutton_wrap*2
lm.raptor | bone*12 cooked_beef*6
lm.scythe | bone*12 golden_carrot*4
lm.blade | ender_pearl*3 golden_carrot*4
lm.enderitium | ender_pearl*6 golden_carrot*6
kc.shovel | kc:oil*2 egg*4
kc.millstone | wheat*24
hd.wart | glass_bottle*3 baked_potato*4
hd.soil | brown_mushroom*4 red_mushroom*4
hd.horse | wheat*12 apple*4
hd.horsed | golden_carrot*6 hay_block*2
""")


def pick(key, choices, salt=""):
    """Always the same choice for a quest, whatever comes before it in the book."""
    return choices[int(hashlib.sha1((key + salt).encode()).hexdigest(), 16) % len(choices)]


def ingredients(item):
    """Item ids in the best recipe that makes this item, as the recipe cards show it."""
    import quest_art as art
    r = art.best_recipe(item)
    if not r:
        return []
    if r.get("type") == "create:sequenced_assembly":
        parts = [r["ingredient"]] + [i for s in r["sequence"] for i in s.get("ingredients", [])[1:]]
    else:
        parts = list(r["key"].values()) if "key" in r else r.get("ingredients") or [r.get("ingredient")]
    return list(dict.fromkeys(art.ing(p)[0] for p in parts if p))


def effortless(q):
    """Only a box to tick."""
    return all(t.startswith("check") for t in q["task"].split("+"))


def stage(c, q):
    return 0 if effortless(q) else AT.get(q["key"], CHAPTER.get(c["key"], ("start", 0))[1])


def xp(c, q):
    n = q["xp"] if q["xp"] is not None else c["xp"] * (3 if q["size"] >= 1.5 else 1)
    return min(n, 10 if c["key"] in ("web", "goals") else 30) if effortless(q) else n


def planned(c, q):
    """What the tables give, before INSTEAD."""
    if q["rw"]:
        return list(q["rw"])
    if q["key"] in HAND:
        return list(HAND[q["key"]])
    theme, at = CHAPTER.get(c["key"], ("start", 0))[0], stage(c, q)
    snacks, feasts, goods = THEME[MAP.get(q["key"], theme)]
    snack, feast = pick(q["key"], snacks), pick(q["key"], feasts)
    big = q["size"] >= 1.25
    if effortless(q):
        return [snack]
    if q["task"].startswith("kill"):
        if big:
            return [feast, ("minecraft:golden_apple", 2)] + [("minecraft:diamond", 2)] * (at >= 4)
        return [snack, pick(q["key"], goods, "goods")]
    asked = {t.split(":", 1)[-1].split("*")[0] for t in q["task"].split("+")}
    own = [i for t in q["task"].split("+") if t.startswith("item:") for i in ingredients(t[5:].split("*")[0])]
    own = [i for i in REFUND if i in own and i not in asked and REFUND[i][1] <= at and (at < 1 or i not in BULK)]  # in REFUND's order
    out = [(i, REFUND[i][0]) for i in own[:2 if big else 1]] or [pick(q["key"], goods, "goods")]
    if big or pick(q["key"], (0, 1, 2), "food") == 0:
        out.append(feast if q["size"] >= 1.5 else pick(q["key"], [f for f in snacks if f[0] not in dict(out)]))
    return out


def asked_items(q):
    return {t[5:].split("*")[0] for t in q["task"].split("+") if t.startswith("item:")}


def rewards(c, q):
    """[(item, count)], with nothing in it that a quest asks for."""
    got = planned(c, q)
    out, taken = {}, {i for i, n in got if i not in INSTEAD} | asked_items(q)
    for i, n in got:
        if i in INSTEAD and (q["key"], i) not in MAY_FINISH:
            free = [w for w in INSTEAD[i] if w[0] not in taken]
            i, times = (free or INSTEAD[i])[0]
            n = max(1, round(n * times))
            taken.add(i)
        out[i] = min(64, out.get(i, 0) + n)
    return list(out.items())


def tagged(tag, seen=()):
    """Every item of an item tag."""
    import quest_art as art
    art.tag_item(tag)  # loads the index
    out = set()
    for v in art._INV.get("item" + tag, []):
        if isinstance(v, str) and ":" in v:
            out |= ({v} if not v.startswith("#") else tagged(v, (*seen, v)) if v not in seen else set())
    return out


def advancement_items(wanted):
    """Advancement -> the items that bring it: having, eating or using one is enough for it."""
    from pack_paths import MODS
    here = os.path.join(os.path.dirname(os.path.abspath(__file__)), "build-data", "data")
    paths = {f"data/{a.split(':')[0]}/advancement/{a.split(':')[1]}.json": a for a in wanted}
    found = {}

    def scan(z):
        for n in z.namelist():
            if n in paths:
                found[paths[n]] = json.loads(z.read(n).decode("utf-8-sig"))
            elif n.endswith(".jar"):
                scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
    for f in glob.glob(os.path.join(glob.escape(MODS), "*.jar")):
        with zipfile.ZipFile(f) as z:
            scan(z)
    for p, a in paths.items():
        if os.path.exists(os.path.join(here, p[5:])):
            found[a] = json.load(open(os.path.join(here, p[5:]), encoding="utf-8"))
    out = {}
    for a, d in found.items():
        for crit in d.get("criteria", {}).values():
            text = json.dumps(crit.get("conditions", {}))
            if re.search("inventory_changed|consume_item|using_item|item_used", crit["trigger"]):
                for i in re.findall(r'"(#?[a-z0-9_.-]+:[a-z0-9_./-]+)"', text):
                    out.setdefault(a, set()).update(tagged(i) if i.startswith("#") else {i})
    return out


def finishers(chapters):
    """Item -> the quests it could finish, or help to finish, as soon as somebody has it."""
    out = {}
    advs = {}
    for c in chapters:
        for q in c["quests"]:
            for i in asked_items(q):
                out.setdefault(i, []).append(q["key"])
            for t in q["task"].split("+"):
                if t.startswith("adv:"):
                    advs.setdefault(t[4:], []).append(q["key"])
    for a, items in advancement_items(advs).items():
        for i in items:
            out.setdefault(i, []).extend(advs[a])
    return out


def problems(chapters):
    """Rewards that break the rules above."""
    out, keys = [], set()
    asks = finishers(chapters)
    for c in chapters:
        if c["quests"] and c["key"] not in CHAPTER:
            out.append(f"chapter {c['key']} has no line in quest_rewards.CHAPTER")
        for q in c["quests"]:
            keys.add(q["key"])
            got = rewards(c, q)
            if not got:
                out.append(f"{q['key']}: no reward")
            if len({i for i, n in got}) < len(got):
                out.append(f"{q['key']}: the same reward twice")
            for i, n in got:
                others = [k for k in asks.get(i, ()) if k != q["key"]]
                if others and (q["key"], i) not in MAY_FINISH:
                    out.append(f"{q['key']}: its reward {i} could finish {', '.join(others)}. Add a line for it to quest_rewards.INSTEAD")
            if q["rw"]:
                continue  # chosen in the quest itself
            for i, n in got:
                if GATED.search(i):
                    out.append(f"{q['key']}: {i} is never a reward")
                elif STAGE.get(i, 0) > stage(c, q) and i not in FOOD:
                    out.append(f"{q['key']}: {i} comes too early (stage {STAGE[i]}, the quest is stage {stage(c, q)})")
    out += [f"INSTEAD swaps {i}, which no quest asks for any more: take the line out" for i in INSTEAD if i not in asks]
    return out + [f"HAND names a quest that does not exist: {k}" for k in HAND if k not in keys]
