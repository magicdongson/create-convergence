"""The Convergence armor (own mod supergear): every mod's best set, fused into one. Five stations, each from another big mod:
1. alloy     Create, superheated mixing: nine endgame metals, one batch per piece
2. core      Occultism, Marid Infusion circle: a Creative Blaze Cake (every Cataclysm trophy) and the other bosses' drops
3. frame     Create, 5x5 Mechanical Crafters: twelve metal sets
4. infusion  Thaumaturge: the frame takes in the mage sets. It stays the same item but glows, and step 5 asks for the glow
5. piece     Ars Nouveau, Enchanting Apparatus: a Protection Pixel -AS piece takes in the frame, the core and the boss sets.
             The apparatus copies the item's components, so enchantments, trims, coats and upgrade orbs stay on.
Alloy per piece: core 1 + frame 4 + infusion 2 + apparatus 1 = one batch of 8."""
REQUIRES = ["supergear", "create", "protection_pixel", "cataclysm", "legendary_monsters", "betterend", "betternether", "advancednetherite",
            "irons_spellbooks", "ars_nouveau", "thaumaturge", "occultism", "undead_revamp2", "upfall", "oreganized", "subterrous", "ec_ad",
            "alloyed", "alloygear", "immersiveengineering", "simulated"]
S = "supergear:"
ALLOY, CORE = S + "convergent_alloy", S + "convergence_core"
SLOTS = ["helmet", "chestplate", "leggings", "boots"]
# the foundation: any suit of the alloy tier. Boots have no -AS version; the socks are what a suit is worn with
SUITS = {"helmet": ["closed", "nightdemon", "plague", "hunter", "hammer", "lancer", "bloodprisoner"],
         "chestplate": ["breaker", "falconnest", "hellsnake", "magneticstorm", "pioneer", "typhoon", "wingsofprism", "workerhornet"],
         "leggings": ["slingshot", "anchorpoint", "buoyancy"]}


def row(*ids):
    return dict(zip(SLOTS, ids))


def same(pattern):
    return {s: pattern.format(s) for s in SLOTS}


# the twelve places around the edge of the frame
METAL = {"A": same("advancednetherite:netherite_diamond_{}"), "W": same("subterrous:wolfram_{}"), "E": same("oreganized:electrum_{}"),
         "T": same("betterend:aeternium_{}"), "R": same("betternether:flaming_ruby_{}"), "C": same("undead_revamp2:cloggerarmor_{}"),
         "L": same("ec_ad:lushsaur_{}"), "U": same("upfall:levitite_{}"), "S": same("alloyed:steel_{}"), "B": same("alloygear:brass_{}"),
         "F": same("immersiveengineering:armor_faraday_{}"),
         # Create has no leggings, so its place goes to the best mechanism
         "D": row("create:netherite_diving_helmet", "create:netherite_backtank", "simulated:gyroscopic_mechanism", "create:netherite_diving_boots")}
FRAME = ["KAWEK", "TPMPR", "CMHML", "UPMPS", "KBDFK"]
MAGE = [row("thaumaturge:void_robe_helm", "thaumaturge:void_robe_chest", "thaumaturge:void_robe_legs", "thaumaturge:void_boots"),
        row("thaumaturge:fortress_helm", "thaumaturge:fortress_chest", "thaumaturge:fortress_legs", "thaumaturge:traveller_boots"),
        same("irons_spellbooks:netherite_mage_{}")]
BOSS = [row("cataclysm:ignitium_helmet", "cataclysm:ignitium_elytra_chestplate", "cataclysm:ignitium_leggings", "cataclysm:ignitium_boots"),
        same("cataclysm:cursium_{}"), same("legendary_monsters:annihilator_{}"),
        row("ars_nouveau:battlemage_hood", "ars_nouveau:battlemage_robes", "ars_nouveau:battlemage_leggings", "ars_nouveau:battlemage_boots")]
METALS = ["cataclysm:ignitium_ingot", "cataclysm:cursium_ingot", "cataclysm:witherite_ingot", "betterend:aeternium_ingot", "occultism:iesnium_ingot",
          "thaumaturge:ingot_void", "advancednetherite:netherite_diamond_ingot", "upfall:levitite_ingot", "irons_spellbooks:arcane_ingot"]
TROPHIES = ["minecraft:nether_star", "irons_spellbooks:dragonskin", "legendary_monsters:portal_shard", "legendary_monsters:corrupted_soul",
            "legendary_monsters:withered_bone", "upfall:fold_heart", "thaumaturge:primordial_pearl", "ars_nouveau:wilden_tribute",
            "cataclysm:sandstorm_in_a_bottle", "occultism:marid_essence"]
ASPECTS = {"praemunio": 200, "metallum": 150, "praecantatio": 150, "alienis": 100, "vacuos": 100, "potentia": 100}
GLOW = {"minecraft:enchantment_glint_override": True}


def frame(slot):
    return f"{S}convergence_{slot}_frame"


def build(g):
    g.need(ALLOY, CORE)
    names = {}

    # ---- 1. alloy: nine metals fill the basin's nine slots
    g.need(*METALS)
    g.write("convergence:supergear/convergent_alloy", {"type": "create:mixing", "heat_requirement": "superheated",
            "ingredients": [g.I(m) for m in METALS], "results": [g.res(ALLOY, 8)]})

    # ---- 2. core
    cake = "create:creative_blaze_cake"
    g.need(*TROPHIES, cake)
    g.write("convergence:ritual/convergence_core", {"type": "occultism:ritual", "ritual_type": "occultism:craft", "pentacle_id": "occultism:craft_marid",
            "activation_item": g.I(cake), "ingredients": [g.I(t) for t in TROPHIES] + [g.I(ALLOY)], "duration": 300,
            "ritual_dummy": {"count": 1, "id": CORE}, "result": {"count": 1, "id": CORE}})
    ritual = "Convergence Core"
    names.update({"ritual.convergence.convergence_core.conditions": "Not all requirements for this ritual are met.",
                  "ritual.convergence.convergence_core.started": f"Starting the ritual: {ritual}.",
                  "ritual.convergence.convergence_core.finished": f"Ritual completed successfully: {ritual}.",
                  "ritual.convergence.convergence_core.interrupted": f"Interruption in the ritual: {ritual}."})

    for a in ASPECTS:
        assert "thaumaturge:" + a in g.aspects, a
    for slot in SLOTS:
        piece = f"{S}convergence_{slot}"
        g.need(piece, frame(slot))

        # ---- 3. frame
        key = {k: v[slot] for k, v in METAL.items()}
        key |= {"K": ALLOY, "P": "protection_pixel:alloyarmorplate", "M": "create:precision_mechanism", "H": "protection_pixel:heatoverlockingmechanism"}
        g.need(*key.values())
        g.write(f"convergence:supergear/{slot}_frame", g.mech(FRAME, key, frame(slot)))

        # ---- 4. infusion: catalyst_patch changes the frame in place
        parts = [m[slot] for m in MAGE] + ["thaumaturge:eldritch_eye", "occultism:spirit_attuned_crystal", "irons_spellbooks:energized_core", ALLOY, ALLOY]
        g.need(*parts)
        name = f"item.convergence.infused_{slot}_frame"
        names[name] = f"Infused Convergence {slot.title()} Frame"
        g.write(f"convergence:infusion/{slot}_frame", {"type": "thaumaturge:infusion", "aspects": [{"amount": n, "aspect": "thaumaturge:" + a} for a, n in ASPECTS.items()],
                "catalyst": g.I(frame(slot)), "catalyst_patch": {**GLOW, "minecraft:item_name": '{"translate":"%s"}' % name},
                "components": [g.I(p) for p in parts], "instability": 10, "research": {"entry": "thaumaturge:void_robe_armor"}})

        # ---- 5. the piece
        if slot in SUITS:
            suits = [f"protection_pixel:{n}as_{slot}" for n in SUITS[slot]]
            g.need(*suits)
            tag = f"alloy_tier_{slot}{'' if slot == 'leggings' else 's'}"
            g.tag("item", "convergence:" + tag, suits)
            names["tag.item.convergence." + tag] = f"Any -AS {slot}"
            base = "#convergence:" + tag
        else:
            base = "protection_pixel:socks_boots"
            g.need(base)
        boss = [b[slot] for b in BOSS] + [CORE, ALLOY, "ars_nouveau:source_gem_block"]
        g.need(*boss)
        infused = {"type": "neoforge:components", "items": frame(slot), "components": GLOW, "strict": False}
        g.write(f"convergence:apparatus/{piece.split(':')[1]}", {"type": "ars_nouveau:enchanting_apparatus", "keepNbtOfReagent": True,
                "reagent": g.I(base), "pedestalItems": [infused] + [g.I(b) for b in boss], "sourceCost": 10000, "result": {"count": 1, "id": piece}})
    g.lang("convergence", names)
