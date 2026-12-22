"""Create: Gunsmithing on the pack's own metals and ammo. Its lead, steel, sulfur and saltpeter were copies of Immersive
Engineering's, so those go. Its rounds are loaded with the bullets Create presses for Iron's Artifice, and each gun takes
parts from the mod one step before it: Artifice mechanisms, then Immersive Engineering steel."""
import json
REQUIRES = ["cgs", "ntgl", "create", "immersiveengineering", "irons_artifice", "irons_spellbooks"]
C, IE, IA, CR = "cgs:", "immersiveengineering:", "irons_artifice:", "create:"

SAME = {"lead_ingot": "ingot_lead", "lead_nugget": "nugget_lead", "lead_block": "storage_lead", "raw_lead": "raw_lead", "raw_lead_block": "raw_block_lead",
        "steel_ingot": "ingot_steel", "steel_nugget": "nugget_steel", "steel_block": "storage_steel", "steel_sheet": "plate_steel",
        "sulfur": "dust_sulfur", "niter": "dust_saltpeter"}
TAGS = {"ingots/lead": "lead_ingot", "nuggets/lead": "lead_nugget", "raw_materials/lead": "raw_lead", "storage_blocks/raw_lead": "raw_lead_block",
        "ores/lead": "lead_ore deepslate_lead_ore", "ingots/steel": "steel_ingot", "nuggets/steel": "steel_nugget", "plates/steel": "steel_sheet",
        "storage_blocks/steel": "steel_block", "dusts/sulfur": "sulfur", "dusts/saltpeter": "niter", "dusts/niter": "niter", "dusts/charcoal_dust": "charcoal_dust"}

SWAPS = [  # (recipe, old ingredient, new ingredient)
    # powder: mixed in Create for Iron's Artifice
    ("sequenced_assembly/revolver_round_blank", "#c:gunpowders", IA + "blackpowder"),
    ("sequenced_assembly/gatling_round_blank", "#c:gunpowders", IA + "blackpowder"),
    ("sequenced_assembly/shotgun_round_blank", "#c:gunpowders", IA + "blackpowder"),
    ("sequenced_assembly/paper_cartridge", "#c:gunpowders", IA + "blackpowder"),
    ("sequenced_assembly/paper_shot", "#c:gunpowders", IA + "blackpowder"),
    ("paper_cartridge", "#c:gunpowders", IA + "blackpowder"),
    ("paper_shot", "#c:gunpowders", IA + "blackpowder"),
    ("frag_grenade", "minecraft:gunpowder", IA + "blackpowder"),
    # rounds: a blank takes a finished Artifice bullet, and piercing rounds start from a normal one
    ("sequenced_assembly/revolver_round", "#c:nuggets/lead", IA + "bullet"),
    ("sequenced_assembly/round_gatling", "#c:nuggets/lead", IA + "bullet"),
    ("sequenced_assembly/rocket", "#c:plates/brass", "#c:plates/steel"),
    ("press_form_revolver", "minecraft:iron_ingot", "#c:plates/steel"),
    ("press_form_gatling", "minecraft:iron_ingot", "#c:plates/steel"),
    ("press_form_shotgun", "minecraft:iron_ingot", "#c:plates/steel"),
    # guns
    ("flintlock", CR + "andesite_alloy", IA + "simple_mechanical_components"),
    ("mechanical_crafting/revolver", "#c:ingots/steel", IA + "mechanical_components"),
    ("mechanical_crafting/shotgun", CR + "andesite_alloy", IA + "mechanical_components"),
    ("mechanical_crafting/nailgun", CR + "andesite_alloy", IE + "component_iron"),
    ("mechanical_crafting/gatling", "#c:ingots/steel", IE + "component_steel"),
    ("mechanical_crafting/launcher", "#c:plates/steel", IE + "component_steel"),
    ("mechanical_crafting/blazegun", CR + "andesite_alloy", "irons_spellbooks:cinder_essence"),
    ("stock", "#c:stripped_logs", "#immersiveengineering:treated_wood"),
]


def build(g):
    # ---- one lead, one steel, one sulfur, one saltpeter
    for tag, items in TAGS.items():
        g.untag("item", "c:" + tag, [C + i for i in items.split()])
    g.need(*(IE + i for i in SAME.values()))
    copies = {C + i for i in SAME} | {C + "charcoal_dust"}
    for rid in sorted(g.orig_index):
        if rid.startswith(C) and g.orig(rid).get("result", {}).get("id") in copies:
            g.disable(rid)
    for rid in ("mixing/steel_ingot", "pressing/steel_ingot"):  # steel comes out of the blast furnace
        g.disable(C + rid)
    for rid in ("create:crushing/charcoal", "minecraft:gunpowder", "minecraft:pistol10mm"):  # gunpowder: Immersive Engineering's own recipe
        g.disable(rid)

    def ours(o):
        s = json.dumps(o)
        for old, new in SAME.items():
            s = s.replace(f'"{C}{old}"', f'"{IE}{new}"')
        return json.loads(s)
    for rid in (C + "mixing/niter_guano", C + "mixing/niter_rot", C + "sequenced_assembly/steel_nail", "create:crushing/magma_block"):
        g.write(rid, ours(g.orig(rid)))
    g.file("data/cgs/neoforge/biome_modifier/add_lead_ore.json", {"type": "neoforge:none"})
    explode = {"function": "minecraft:explosion_decay"}
    silk = {"condition": "minecraft:match_tool", "predicate": {"predicates": {"minecraft:enchantments": [{"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}}
    g.file("data/cgs/loot_table/blocks/sulfur_ore.json", {"type": "minecraft:block", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:alternatives", "children": [
        {"type": "minecraft:item", "conditions": [silk], "name": C + "sulfur_ore"},
        {"type": "minecraft:item", "name": IE + "dust_sulfur", "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 5}},
            {"function": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"}, explode]}]}]}]})
    # the library ships sample guns, ammo and power armor that nothing makes
    g.tag("item", "c:hidden_from_recipe_viewers", sorted(copies | {C + "lead_ore", C + "deepslate_lead_ore"} | {i for i in g.items if i.startswith("ntgl:")}))

    # unfinished attachments with no recipe
    g.tag("item", "c:hidden_from_recipe_viewers", [i for i in (C + x for x in "potion_tank flintlock_mortar_barrel launcher_hook grappling_hook item_launcher iron_sight silencer flintlock_axe rocket_container barrel barrel_sturdy".split()) if i in g.items])

    # ---- parts and ammo from the other mods
    def swap(o, old, new):
        if isinstance(o, dict):
            if o.get("item") == old or "#" + str(o.get("tag")) == old:
                hits.append(1)
                return g.I(new)
            return {k: v if k in ("result", "results", "transitional_item") else swap(v, old, new) for k, v in o.items()}
        return [swap(v, old, new) for v in o] if isinstance(o, list) else o
    for rid, old, new in SWAPS:
        if not new.startswith("#"):
            g.need(new)
        hits = []
        r = swap(g.orig(C + rid), old, new)
        if not hits:
            raise SystemExit(f"{rid}: no {old}")
        g.write(C + rid, r)
    for gun, plain in (("revolver_round_piercing", "round_revolver"), ("round_gatling_piercing", "round_gatling")):
        g.write(f"{C}sequenced_assembly/{gun}", {"type": "create:deploying", "ingredients": [g.I(C + plain), g.I("#c:nuggets/steel")], "results": [g.res(C + plain + "_piercing")]})

    # two other mods already have a gun by these names
    g.lang("cgs", {"item.cgs.flintlock": "Gunsmith's Flintlock", "item.cgs.revolver": "Gunsmith's Revolver", "item.cgs.shotgun": "Gunsmith's Shotgun",
                   "item.cgs.gatling": "Gatling Gun", "item.cgs.launcher": "Rocket Launcher",
                   "item.cgs.steam_engine": "Weapon Steam Engine", "item.cgs.bayonet": "Gun Bayonet"})
