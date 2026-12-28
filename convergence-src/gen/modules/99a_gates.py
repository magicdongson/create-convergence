"""Gates of the ages: ways that reached an age without playing the one before it. What they gave stays, one age later.
Runs after the modules that rewrite loot tables, and starts from what they wrote."""
import json, os, zipfile
REQUIRES = ["create", "immersiveengineering", "ars_nouveau", "occultism", "betterend", "create_ultimate_factory", "aeronautics", "thaumaturge",
            "create_thaumaturgy", "ec_ad", "irons_spellbooks"]
UF = "create_ultimate_factory:"


def table(g, rid, kind="loot_table"):
    """A loot table (or other data file) as it stands now: ours if an earlier module wrote it, else the mod's own."""
    ns, path = rid.split(":", 1)
    rel = f"data/{ns}/{kind}/{path}.json"
    ours = os.path.join(g.out, rel)
    if os.path.exists(ours):
        return rel, json.load(open(ours, encoding="utf-8"))
    for jar in sorted(os.listdir(g.mods_dir)):
        if jar.endswith(".jar") and not jar.startswith("convergence"):
            with zipfile.ZipFile(os.path.join(g.mods_dir, jar)) as z:
                if rel in z.namelist():
                    return rel, json.loads(z.read(rel).decode("utf-8-sig"))
    raise SystemExit(f"{kind} missing: {rid}")


def entries(t, item, count):
    """The entries of a loot table that give an item. Stops the build when there are not as many as expected."""
    found = [(p["entries"], e) for p in t["pools"] for e in p["entries"] if e.get("name") == item]
    if len(found) != count:
        raise SystemExit(f"{item}: {len(found)} loot entries, expected {count}")
    return found


def build(g):
    # ---- brass takes heat: no more copper and zinc in the brick kiln
    g.disable("immersiveengineering:alloysmelter/brass")
    # ---- end stone comes from the End, or from the breath of its dragon
    g.disable("ars_nouveau:conjuration_essence_to_end_stone")
    g.disable("occultism:miner/basic_resources/end_stone")
    rel, t = table(g, "occultism:entities/possessed_endermite")
    entries(t, "minecraft:end_stone", 1)[0][1]["name"] = "minecraft:ender_pearl"
    for item in ("minecraft:end_stone_bricks", "minecraft:ender_eye"):  # an eye would open the End without the Nether
        pool, e = entries(t, item, 1)[0]
        pool.remove(e)
    g.file(rel, t)
    # purple chalk draws the foliot and djinni circles, so without this all of spirit storage would wait for the End
    r = g.orig("occultism:crafting/chalk_purple_impure")
    at = r["ingredients"].index({"tag": "c:dusts/end_stone"})
    r["ingredients"][at] = g.I("#c:dusts/ender_pearl")
    g.write("occultism:crafting/chalk_purple_impure", r)

    # ---- one crusher recipe for end stone: Aeronautics' own won over Ultimate Factory's by name, so it takes the pearl.
    # Half the stone comes back, so 4% a run is Ultimate Factory's 8% for each stone used up.
    r = g.orig("aeronautics:crushing/end_stone_powder")
    assert r["ingredients"] == [g.I("minecraft:end_stone")] and len(r["results"]) == 2, r
    r["processing_time"] = 450
    r["results"].append(g.res("minecraft:ender_pearl", 1, .04))
    g.write("aeronautics:crushing/end_stone_powder", r)
    g.disable(UF + "compat/aeronautics_crushing_endstone")
    g.disable(UF + "haunting_apple")  # the ending fan makes the same fruit, once the dragon gave its breath

    # ---- the Wither is won: no skulls out of blackstone, no star and no Primordial Pearl out of loot bags, urns and crates.
    # The rewards of the labyrinth keep the pearl, which belongs to the Outer Lands, and lose the star
    g.disable(UF + "crushing_blackstone")
    for box in ("gameplay/loot_bag", "blocks/loot_urn", "blocks/loot_crate"):
        for rarity, stars, pearls in (("common", 0, 1), ("uncommon", 0, 2), ("rare", 1, 3)):
            rel, t = table(g, f"thaumaturge:{box}_{rarity}")
            for item, count in (("minecraft:nether_star", stars), ("thaumaturge:primordial_pearl", pearls)):
                for pool, e in entries(t, item, count):
                    pool.remove(e)
            g.file(rel, t)
    for boss in ("warden", "golem", "hierophant", "taint_swarm", "crimson_portal"):
        rel, t = table(g, "thaumaturge:labyrinth/reward/" + boss)
        pool, e = entries(t, "minecraft:nether_star", 1)[0]
        pool.remove(e)
        g.file(rel, t)
    # ---- a pech sells no key: blaze rods and eyes open the End, dragon's breath the ending fan, the eldritch eye the Outer Lands
    for pech, swaps in (("forager", {"minecraft:blaze_rod": "create:cinder_flour", "minecraft:dragon_breath": "thaumaturge:quicksilver"}),
                        ("stalker", {"thaumaturge:eldritch_eye": "minecraft:ender_pearl"})):
        rel, t = table(g, "thaumaturge:pech_trade/" + pech, "thaumaturge")
        for old, new in swaps.items():
            g.need(new)
            found = [x["result"] for x in t["trades"] if x["result"]["id"] == old]
            assert len(found) == 1, (pech, old)
            found[0]["id"] = new
        g.file(rel, t)
    # the eye asks for something of the Arcane Age: an arcane ingot would not do, it can be made in the first one
    r = g.orig("thaumaturge:infusion/eldritch_eye")
    at = r["components"].index({"tag": "c:ingots/gold"})
    r["components"][at] = g.I("irons_spellbooks:mithril_ingot")
    g.write("thaumaturge:infusion/eldritch_eye", r)

    # ---- blaze powder and netherite start in the Nether
    for rid, n in (("thaumaturge:blaze_powder_from_cinderpearl", 1), ("create_thaumaturgy:milling/cinderpearl", 2), (UF + "crushing_scoria", 1)):
        r = g.orig(rid)
        out = r["results"] if "results" in r else [r["result"]]
        assert [o["id"] for o in out] == ["minecraft:blaze_powder"] * n, r
        for o in out:
            o["id"] = "create:cinder_flour"
        g.write(rid, r)
    g.need("create:cinder_flour", "create:golden_sheet")
    rel, t = table(g, "irons_spellbooks:chests/pyromancer_tower/pyromancer_supplies")  # an Overworld tower, about four rods a chest
    entries(t, "minecraft:blaze_rod", 1)[0][1]["name"] = "create:cinder_flour"
    g.file(rel, t)
    rel, t = table(g, "ec_ad:entities/sculksaur")
    entries(t, "minecraft:netherite_scrap", 1)[0][1]["name"] = "minecraft:echo_shard"
    g.file(rel, t)

    # ---- a chest of Create: Thaumaturgy helps with a Precision Mechanism, it does not hold a finished one. The Brass Colossus still pays one.
    # No wolfram here: nothing but the ore gives the first nugget, and 99b_renewables.py counts on that
    for vault in ("engineers_vault", "foundry_vault", "foundry_hall", "silent_engine"):
        rel, t = table(g, "create_thaumaturgy:chests/" + vault)
        e = entries(t, "create:precision_mechanism", 1)[0][1]
        e["name"] = "create:golden_sheet"
        e["functions"] = [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 4}}]
        g.file(rel, t)
