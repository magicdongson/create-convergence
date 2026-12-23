"""Occultism: spirits as another way to do a job, never a free one. One silver, and its tools use the pack's machines."""
import json, re
REQUIRES = ["create", "occultism", "immersiveengineering", "brassterminal", "irons_spellbooks", "ars_nouveau"]
O, IE = "occultism:", "immersiveengineering:"


def build(g):
    # ---- Immersive Engineering's silver is the only one
    for ore in ("add_ore_silver", "add_ore_silver_deepslate"):
        g.file(f"data/occultism/neoforge/biome_modifier/{ore}.json", {"type": "neoforge:none"})
    twins = {"ores/silver": ["silver_ore", "silver_ore_deepslate"], "raw_materials/silver": ["raw_silver"], "ingots/silver": ["silver_ingot"], "nuggets/silver": ["silver_nugget"],
             "storage_blocks/silver": ["silver_block"], "storage_blocks/raw_silver": ["raw_silver_block"], "dusts/silver": ["silver_dust"],
             "dusts/iron": ["iron_dust"], "dusts/gold": ["gold_dust"], "dusts/copper": ["copper_dust"], "dusts/obsidian": ["obsidian_dust"]}
    for tag, items in twins.items():
        g.need(*[O + i for i in items])
        g.untag("item", "c:" + tag, [O + i for i in items])
        g.tag("item", "c:hidden_from_recipe_viewers", [O + i for i in items])
    for rid in sorted(g.orig_index):
        if re.fullmatch(O + r"(blasting|smelting)/silver_ingot_from_\w+|occultism:crafting/(silver_block|silver_nugget|silver_ingot_from_\w+|raw_silver_ingot_from_block|raw_silver_block)", rid):
            g.disable(rid)
    for rid, new in (("miner/deeps/deepslate_silver_ore", IE + "deepslate_ore_silver"), ("spirit_trade/gambler_silver", IE + "nugget_silver")):
        r = g.orig(O + rid)
        r["result"]["stack"]["id"] = new
        g.need(new)
        g.write(O + rid, r)

    # ---- crusher spirits doubled every raw metal before their own bonus; ore still doubles
    for rid in sorted(g.orig_index):
        if rid.startswith(O + "crushing/") and "_from_raw" in rid:
            if not re.search(r"/(iron|copper|gold|silver|lead|nickel|aluminum|uranium|iesnium)_dust", rid):
                continue  # metals this pack does not have
            r = g.orig(rid)
            r["result"]["count"] = 9 if rid.endswith("_block") else 1
            g.write(rid, r)

    for gem in ("diamond", "emerald"):  # the crystallizer turns each dust back into a gem
        r = g.orig(f"{O}crushing/{gem}_dust_from_ore")
        r["result"]["count"] = 2
        g.write(f"{O}crushing/{gem}_dust_from_ore", r)
    # crushing obsidian already hands most of the block back, so growing its powder into a whole one again made more each round
    g.disable(O + "crystallize/obsidian")
    # mithril and rubies are worth a trip of your own
    g.disable(O + "miner/ores/mithril_ore")
    g.disable(O + "miner/ores/ruby_ore")
    # a boss in a gem could be fought for its trophy again and again
    bosses = ["upfall:fold_warden", "thaumaturge:eldritch_warden", "cataclysm:ender_golem", "cataclysm:kobolediator", "cataclysm:wadjet", "cataclysm:aptrgangr"]
    g.tag("entity_type", "c:capturing_not_supported", bosses)
    g.tag("entity_type", "occultism:trinity_gem_deny_list", ["#c:bosses", *bosses])
    g.tag("item", "c:hidden_from_recipe_viewers", [O + i for i in ("debug_wand debug_djinni_manage_machine debug_djinni_test debug_foliot_cleaner debug_foliot_farmer "
          "debug_foliot_lumberjack debug_foliot_trader debug_foliot_transport_items miner_debug_unspecialized").split()])

    # ---- the storage network, mine and remote are built on the pack's own machines
    def ritual(name, old, *new):
        r = g.orig(f"{O}ritual/{name}")
        for n in new:
            at = [i for i, x in enumerate(r["ingredients"]) if x.get("tag") == old]
            assert at, name
            g.need(*([] if n.startswith("#") else [n]))
            r["ingredients"][at[0]] = g.I(n)
        g.write(f"{O}ritual/{name}", r)
    ritual("craft_storage_controller_base", "c:ingots/copper", "brassterminal:storage_link", "brassterminal:storage_link")
    ritual("craft_storage_controller_base_dark", "c:ingots/copper", "brassterminal:storage_link", "brassterminal:storage_link")
    ritual("craft_storage_remote", "c:gems/quartz", "create:transmitter")
    ritual("craft_dimensional_mineshaft", "c:ingots/gold", "create:precision_mechanism")

    # ---- Create helps the ritualist: soul fire in a fan, wheels for Iesnium
    def proc(kind, name, inp, *out, **more):
        g.need(*[i for i in inp if not i.startswith("#")], *[o[0] for o in out])
        g.write(f"convergence:{kind}/{name}", {"type": f"create:{kind}", **more, "ingredients": [g.I(i) for i in inp], "results": [g.res(*o) for o in out]})
    proc("haunting", "otherstone", ["minecraft:polished_andesite"], (O + "otherstone",))
    proc("crushing", "iesnium_ore", [O + "iesnium_ore"], (O + "raw_iesnium",), (O + "raw_iesnium", 1, 0.75), ("create:experience_nugget", 1, 0.75), processing_time=400)
    proc("crushing", "raw_iesnium", [O + "raw_iesnium"], (O + "iesnium_dust",), (O + "iesnium_dust", 1, 0.25), processing_time=400)
    # diamonds can also be attuned with Ars Nouveau's source
    g.need(O + "spirit_attuned_gem")
    g.write("convergence:imbuement/spirit_attuned_gem", {"type": "ars_nouveau:imbuement", "input": g.I("#c:gems/diamond"),
            "output": {"count": 1, "id": O + "spirit_attuned_gem"}, "pedestalItems": [], "source": 2000})
    # the building stone and the ritual chalk shared every colour name
    g.lang("occultism", {"block.occultism.tallow_block": "Block of Butcher's Tallow"})
    # spirit essences focus Iron's spells
    g.need(O + "afrit_essence", O + "cruelty_essence")
    g.tag("item", "irons_spellbooks:fire_focus", [O + "afrit_essence"])
    g.tag("item", "irons_spellbooks:blood_focus", [O + "cruelty_essence"])
