"""Every Essence: one for each effect that a potion in the pack can hold (tools/potions.tsv, written by the test word `potions`).
Used by infusions.py (items, recipes, badges, names) and qc_brew.py (quests).

One netherite scrap makes AMOUNT. The rule for the power: one level above the strongest potion for as long as the long one; an effect
without levels lasts twice as long as the long potion. Exceptions stand next to the line."""
AMOUNT = 6
FOOD_LEVEL, FOOD_TIME = 2, 2   # what every Essence does to the food's own effects

MC, LSO, UR, ARS, WO = "minecraft:", "legendarysurvivaloverhaul:", "undead_revamp2:", "ars_nouveau:", "wildorchard:"
def both(p): return ["strong_" + p, "long_" + p]
def ars(p): return [f"{ARS}{p}_potion_strong", f"{ARS}{p}_potion_long"]

# infusion: (item is <this>_essence, its name, what it is made of, effects id:seconds:level from 0, colour, quest text)
# made of: ids of potions, or "=item" where the potion cannot be brewed in this pack.
ESSENCES = {
    # the first five
    "mighty": ("strength", "Strength", both("strength"), "strength:480:2", "d8483a", "Strength III for eight minutes."),
    "swift": ("swiftness", "Swiftness", both("swiftness"), "speed:480:2", "6ac8e8", "Speed III for eight minutes."),
    "renewing": ("regeneration", "Regeneration", both("regeneration"), "regeneration:90:2", "e87ab8", "Regeneration III for a minute and a half."),
    "fireproof": ("fire_resistance", "Fire Resistance", ["long_fire_resistance"], "fire_resistance:960", "f09a3a", "Sixteen minutes in which lava is only warm."),
    "nocturnal": ("night_vision", "Night Vision", ["long_night_vision"], "night_vision:960", "7a7af0", "Sixteen minutes without a torch."),
    # moving
    "leaping": ("leaping", "Leaping", both("leaping"), "jump_boost:480:2", "a8e05a", "Jump Boost III for eight minutes."),
    "feathered": ("slow_falling", "Slow Falling", ["long_slow_falling"], "slow_falling:480", "f3cfb9", "Eight minutes of soft landings."),
    "dashing": ("forest_dasher", "the Forest Dasher", ["naturalist:strong_forest_dasher", "naturalist:long_forest_dasher"], "speed:80:3,weakness:80:1", "4ab87a", "Speed IV, but your blows are weak while it lasts."),
    "drowned": ("water_breathing", "Water Breathing", ["long_water_breathing"], "water_breathing:960", "3a8ad8", "Sixteen minutes below the surface."),
    "unseen": ("invisibility", "Invisibility", ["long_invisibility"], "invisibility:960", "d8dce4", "Invisible for sixteen minutes. Your armor is not."),
    # body and luck
    "mending": ("healing", "Healing", ["strong_healing"], "instant_health:1:2", "f82423", "Instant Health III, on top of whatever the food does."),
    "shelled": ("turtle_master", "the Turtle Master", both("turtle_master"), "slowness:80:3,resistance:80:3", "8a9a5a", "Resistance IV. You will not get away, but you will not have to."),
    "lucky": ("luck", "Luck", ["=" + WO + "gildfruit_jam"], "luck:600:1", "59c106", "Luck cannot be brewed here, so this one takes a jar of &6Gildfruit Jam&r instead of a potion. Luck II for ten minutes."),
    "cleansing": ("antivenom", "Antivenom", ["naturalist:antivenom"], "naturalist:antivenom:1", "6fd6b2", "Cures poison at once, and any food can carry it."),
    "sighted": ("third_eye", "the Third Eye", ["occultism:long_third_eye_potion"], "occultism:third_eye:600:1", "e8d83a", "Ten minutes in which you see and harvest the blocks that Occultism hides."),
    "veiled": ("end_veil", "the End Veil", ["betterend:long_end_veil"], "betterend:end_veil:960", "2a9a84", "Endermen do not mind your stare for sixteen minutes."),
    # weather and water; ferns only make tea in this pack
    "sunned": ("cold_resistance", "Cold Resistance", ["=" + WO + "ice_fern_tea"], LSO + "cold_resistance:480:2", "62aaff", "Made of &bIce Fern Tea&r instead of a potion. Cold Resistance III for eight minutes."),
    "shaded": ("heat_resistance", "Heat Resistance", ["=" + WO + "sun_fern_tea"], LSO + "heat_resistance:480:2", "fa8e37", "Made of &6Sun Fern Tea&r instead of a potion. Heat Resistance III for eight minutes."),
    "frostproof": ("cold_immunity", "Cold Immunity", ["=" + WO + "golden_ice_tea"], LSO + "cold_immunity:480", "11ccee", "Made of &bGolden Ice Fern Tea&r. No cold reaches you for eight minutes."),
    "heatproof": ("heat_immunity", "Heat Immunity", ["=" + WO + "golden_sun_tea"], LSO + "heat_immunity:480", "f0401c", "Made of &6Golden Sun Fern Tea&r. No heat reaches you for eight minutes."),
    "tempered": ("temperature_immunity", "Temperature Immunity", ["=" + WO + "twin_fern_tea"], LSO + "temperature_immunity:480", "a05ae0", "Made of &dTwin Fern Tea&r. Every season is mild for eight minutes."),
    "quenched": ("hydration", "Hydration", ["=" + LSO + "purified_water_bottle"], LSO + "hydration_fill:480", "91f2ff", "Made of a &bbottle of clean water&r. Your thirst stays away for eight minutes."),
    # magic
    "flowing": ("mana_regen", "Mana Regeneration", ars("mana_regen"), ARS + "mana_regen:480:2", "7b4dff", "Mana Regeneration III for eight minutes."),
    "spellbound": ("spell_damage", "Spell Damage", ars("spell_damage"), ARS + "spell_damage:480:2", "1ec8c8", "Spell Damage III for eight minutes."),
    "recovering": ("recovery", "Recovery", ars("recovery"), ARS + "recovery:480:2", "20c848", "Recovery III for eight minutes. Every heal gives more."),
    "shielded": ("shielding", "Shielding", ars("shielding"), ARS + "shielding:480:2", "b030b0", "Shielding III for eight minutes."),
    "brimming": ("instant_mana", "Mana", ["irons_spellbooks:instant_mana_four"], "irons_spellbooks:instant_mana:1:4", "00b7ec", "Instant Mana V for Iron's spells. Made of the strongest mana potion, level IV."),
    # harmful ones: for whoever is brave, or for a guest who did not ask
    "sluggish": ("slowness", "Slowness", both("slowness"), "slowness:240:4", "8bafe0", "Slowness V for four minutes."),
    "feeble": ("weakness", "Weakness", ["long_weakness"], "weakness:240:1", "7a807a", "Weakness II for four minutes."),
    "venomous": ("poison", "Poison", both("poison"), "poison:90:2", "87a363", "Poison III for a minute and a half. It leaves you half a heart."),
    "harmful": ("harming", "Harming", ["strong_harming"], "instant_damage:1:1", "a9454a", "&cSix hearts of damage in one bite.&r Not on an empty health bar."),  # level III would kill at full health
    "gusty": ("wind_charging", "Wind Charging", ["wind_charged"], "wind_charged:360", "bdc9ff", "Whoever dies of this goes off in a burst of wind."),
    "webbed": ("weaving", "Weaving", ["weaving"], "weaving:360", "a8947e", "Cobwebs hardly slow you, and stay behind where you fall."),
    "slimy": ("oozing", "Oozing", ["oozing"], "oozing:360", "7ae084", "Whoever dies of this leaves two slimes."),
    "infested": ("infestation", "Infestation", ["infested"], "infested:360", "8c9b8c", "Every hit you take may shake silverfish out of you."),
    "blasted": ("blasting", "Blasting", ars("blasting"), ARS + "blasting:20:1", "fa3a1a", "&cYou explode when it ends.&r Twenty seconds. Blocks are safe."),  # it hurts whoever eats it too
    "chilled": ("freezing", "Freezing", ars("freezing"), ARS + "freezing:90:2", "3a5afa", "Freezing III for a minute and a half. &cThe cold can kill you.&r Keep milk ready."),
    "parched": ("thirst", "Thirst", ["=" + MC + "dried_kelp_block"], LSO + "thirst:480:1", "c8b44a", "Made of a &2Dried Kelp Block&r. Thirst II for eight minutes. Bring water."),
    "accursed": ("mysterious_poison", "Mysterious Poison", ["kaleidoscope_nether:mysterious_poison"], "kaleidoscope_nether:mysterious_poison:90", "8a2be2", "&cHalf a heart every second, and unlike poison it kills.&r Keep milk ready."),
    "dazed": ("stunning", "Stunning", ["oreganized:long_stunning"], "oreganized:stunning:360", "7e74b8", "Brain Damage for six minutes: the less health you have, the slower you get."),
    "drowsy": ("sleepwalking", "Sleepwalking", ["=" + UR + "the_somnolenceextract"], UR + "sleepwalking:60", "4a4a9a", "Made of &9Somnolence Extract&r. For a minute you walk as if asleep, and mobs lose their way."),
    "sticky": ("stinky_honey", "Stinky Honey", ["=" + UR + "beespheromones"], UR + "honeysplat:360", "d8780e", "Made of &6Bee Secreted Fluid&r. Honey on your eyes, and every bee nearby comes for you."),
    "scented": ("minos", "Minos", ["=" + UR + "arapholia"], UR + "moonflowersscent:360", "6a4a8a", "Made of an &5Arapholia&r. The undead leave you alone for six minutes. Moonflowers do not."),
}

# 7x7: 0 outline, 1 dark, 2 colour, 3 light
ART = {k: v.replace("/", "\n") for k, v in {
    "leaping": "...0.../..030../.03220./0322210/0002000/..020../..000..",
    "feathered": "....00./...0330/..03320/.03220./.0210../.010.../00.....",
    "dashing": "00.00../030330./.030330/..03022/.030220/030220./00.00..",
    "drowned": "..00.../.0330.0/.030.02/..00.00/.000.../02330../.000...",
    "unseen": "......./.00.00./0330330/0.000.0/.02020./..0.0../.......",
    "mending": "..000../..030../0003000/0333330/0002000/..020../..000..",
    "shelled": "......./..000../.03230./0322230/0212120/.00000./.0...0.",
    "lucky": ".00.00./0330330/0320230/.00000./0320230/0220220/.00100.",
    "cleansing": "...0.../..030../.03220./.0320.0/.020030/..00300/...000.",
    "sighted": "......./..000../.03330./0301030/.03330./..000../.......",
    "veiled": "0000000/0333330/0303030/0222220/0220220/020.020/00...00",
    "sunned": "0..0..0/.00300./.03330./0333330/.02220./.00200./0..0..0",
    "shaded": "...0.../.00300./0332220/0322210/0000000/...0.../..00...",
    "frostproof": "0000000/0323230/0232320/0323230/.02320./..030../...0...",
    "heatproof": "0000000/0330220/0300020/0230320/.02020./..020../...0...",
    "tempered": "...00../..0330./..0300./..0320./.03222./.02220./..000..",
    "quenched": "...0.../..030../..020../.03220./0322210/.02210./..000..",
    "flowing": "......./.00..0./0330030/0022200/0300330/.0..00./.......",
    "spellbound": "0..0.../.0030../..03330/.032300/0333.../..0300./...0..0",
    "recovering": ".00000./0322230/0200020/020.000/0200320/.022210/..0000.",
    "shielded": "0000000/0332220/0332220/0322210/.02210./..010../...0...",
    "brimming": "..000../.0...0./.03330./0333330/0222220/.02220./..000..",
    "sluggish": "......./..000../.03230./0212120/0222220/0222222/0000000",
    "feeble": "00...../030..../.0200../..0320./...0020/..0.010/.....00",
    "venomous": "..000../.03330./0303030/0222220/.02020./..222../..000..",
    "harmful": ".00.00./0330320/0320220/0202210/.03210./..010../...0...",
    "gusty": "..000../.0..030/0000030/0333320/0000000/03320../.000...",
    "webbed": "0..0..0/.03230./.20302./0332330/.20302./.03230./0..0..0",
    "slimy": "......./.00000./0333220/0303020/0222220/0220210/.00.00.",
    "infested": "0.0.0.0/.00000./0333230/0322220/.00000./0.0.0.0/.......",
    "blasted": "0..0..0/.0303.0/..0330./0333330/.03330./0.0303./0..0..0",
    "chilled": "0000000/0323230/0220220/020.020/.0..020/....020/.....0.",
    "parched": "0000000/0320230/0202220/0020020/0222200/0201020/0000000",
    "accursed": "..000../.03230./.00.020/...020./...00../...020./...000.",
    "dazed": ".00000./0333330/0300030/0302030/0302330/0300000/.0333..",
    "drowsy": "00000../03330../.0300../03330../0000000/...0330/...0033",
    "sticky": "..000../.03330./0323230/.02020./0220220/.00.020/.....0.",
    "scented": "..000../.03030./0332330/0021200/0220220/.00100./...0...",
}.items()}
