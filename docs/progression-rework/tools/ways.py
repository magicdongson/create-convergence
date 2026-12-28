"""Turns every live recipe, loot table and trade into "ways": what goes in, on which machine, what comes out.

A way is (id, kind, needs, outs): needs is a list of sets of alternatives, outs a set of ids. Fluids are "fluid:<id>".
Sources (loot, worldgen, structures, trades) are ways without needs, with the place they come from as their id.
"""
import collections, json, re
from packdata import expand
from ages import ACCESS, CODE, RITUAL, WAKE, place

IDT = re.compile(r"^[a-z0-9_.\-]+:[a-z0-9_/.\-]+$")
HEAT = {"create:blaze_burner", "createaddition:liquid_blaze_burner", "create_thaumaturgy:ignis_burner"}

# recipe type -> what a player must own to run it. Each entry is a list of sets (any of the set is enough).
MACHINE = {
    "create:mechanical_crafting": [{"create:mechanical_crafter"}], "create:mixing": [{"create:mechanical_mixer"}, {"create:basin"}],
    "create:compacting": [{"create:mechanical_press"}, {"create:basin"}], "create:pressing": [{"create:mechanical_press"}],
    "create:deploying": [{"create:deployer"}], "create:filling": [{"create:spout"}], "create:emptying": [{"create:item_drain"}],
    "create:crushing": [{"create:crushing_wheel"}], "create:milling": [{"create:millstone", "create:crushing_wheel"}],
    "create:cutting": [{"create:mechanical_saw"}], "create:splashing": [{"create:encased_fan"}], "create:haunting": [{"create:encased_fan"}, {"minecraft:soul_campfire", "minecraft:soul_sand", "minecraft:soul_soil"}],
    "create_dragons_plus:ending": [{"create:encased_fan"}, {"fluid:create_dragons_plus:dragon_breath"}],
    "create_dragons_plus:freezing": [{"create:encased_fan"}], "create:sequenced_assembly": [],
    "createaddition:rolling": [{"createaddition:rolling_mill"}], "createaddition:charging": [{"createaddition:tesla_coil"}],
    "create_enchantment_industry:grinding": [{"create_enchantment_industry:mechanical_grindstone"}],
    "create_thaumaturgy:purifying": [{"create:encased_fan"}],
    "minecraft:smithing_transform": [{"minecraft:smithing_table"}], "minecraft:stonecutting": [{"minecraft:stonecutter"}],
    "minecraft:blasting": [{"minecraft:blast_furnace"}], "minecraft:smoking": [{"minecraft:smoker"}],
    "thaumaturge:arcane_workbench_shaped": [{"thaumaturge:arcane_workbench"}], "thaumaturge:arcane_workbench_shapeless": [{"thaumaturge:arcane_workbench"}],
    "thaumaturge:crucible": [{"thaumaturge:crucible"}], "thaumaturge:infusion": [{"thaumaturge:infusion_matrix"}],
    "thaumaturge:dust_trigger_multiblock": [{"thaumaturge:salis_mundus"}], "thaumaturge:dust_trigger_tag": [{"thaumaturge:salis_mundus"}],
    "ars_nouveau:enchanting_apparatus": [{"ars_nouveau:enchanting_apparatus"}, {"ars_nouveau:arcane_core"}],
    "ars_nouveau:imbuement": [{"ars_nouveau:imbuement_chamber"}], "ars_nouveau:glyph": [{"ars_nouveau:scribes_table"}],
    "ars_nouveau:crush": [{"ars_nouveau:novice_spell_book"}],
    "occultism:ritual": [{"occultism:golden_sacrificial_bowl"}, {"occultism:chalk_white"}], "occultism:spirit_fire": [{"occultism:datura", "occultism:demons_dream_fruit"}, {"minecraft:flint_and_steel"}],
    "occultism:crushing": [{"occultism:book_of_binding_foliot"}, {"occultism:chalk_white"}, {"occultism:golden_sacrificial_bowl"}], "occultism:crystallize": [{"occultism:dimensional_mineshaft"}],
    "occultism:miner": [{"occultism:dimensional_mineshaft"}], "occultism:spirit_trade": [{"occultism:book_of_binding_foliot"}, {"occultism:chalk_white"}, {"occultism:golden_sacrificial_bowl"}],
    "immersiveengineering:alloy": [{"immersiveengineering:alloybrick"}], "immersiveengineering:arc_furnace": [{"immersiveengineering:heavy_engineering"}, {"immersiveengineering:steel_scaffolding_standard"}],
    "immersiveengineering:crusher": [{"immersiveengineering:light_engineering"}, {"immersiveengineering:steel_scaffolding_standard"}],
    "immersiveengineering:metal_press": [{"immersiveengineering:heavy_engineering"}], "immersiveengineering:blueprint": [{"immersiveengineering:workbench"}],
    "immersiveengineering:blast_furnace": [{"immersiveengineering:blastbrick"}], "immersiveengineering:coke_oven": [{"immersiveengineering:cokebrick"}],
    "immersiveengineering:sawmill": [{"immersiveengineering:light_engineering"}], "immersiveengineering:squeezer": [{"immersiveengineering:light_engineering"}],
    "immersiveengineering:fermenter": [{"immersiveengineering:light_engineering"}], "immersiveengineering:refinery": [{"immersiveengineering:heavy_engineering"}],
    "immersiveengineering:mixer": [{"immersiveengineering:light_engineering"}], "immersiveengineering:bottling_machine": [{"immersiveengineering:light_engineering"}],
    "immersiveengineering:mineral_mix": [{"immersiveengineering:heavy_engineering"}, {"immersiveengineering:sample_drill"}],
    "immersiveengineering:hammer_crushing": [{"immersiveengineering:hammer"}],
    "bclib:alloying": [{"betterend:end_stone_smelter"}], "bclib:smithing": [], "betterend:infusion": [{"betterend:infusion_pedestal"}],
    "alloyed:forging": [{"alloyed:forge"}],
    "cataclysm:weapon_fusion": [{"cataclysm:mechanical_fusion_anvil"}], "irons_spellbooks:alchemist_cauldron_brew": [{"irons_spellbooks:alchemist_cauldron"}],
    "kaleidoscope_cookery:pot": [{"kaleidoscope_cookery:pot"}], "kaleidoscope_cookery:stockpot": [{"kaleidoscope_cookery:stockpot"}],
    "kaleidoscope_cookery:chopping_board": [{"kaleidoscope_cookery:chopping_board"}],
}
SKIPTYPE = re.compile(r"crafting_special|smithing_trim|liquid_burning|scry_ritual|dispel_entity|generator_fuel|blast_furnace_fuel|fertilizer|thermoelectric|rgb|armor_upgrade|ars_nouveau:(enchantment|caster_tome|dye|reactive)|soil|cladding|framedblocks|infusion_enchantment|infusing$|arsdelight:empty|oreganized:scribe|quantum_incantation|generated_list|naturalist:net")
NOINPUT = {"type", "category", "group", "neoforge:conditions", "fabric:load_conditions", "show_notification", "pattern", "conditions", "experience", "processing_time", "processingTime",
           "heat_requirement", "transitional_item", "pentacle_id", "ritual_type", "ritual_dummy", "entity_to_sacrifice", "entity_to_summon", "secondaries", "secondaryOutputs", "strippingSecondaries",
           "stripped", "slag", "allowedTools", "anvilLevel", "model_id", "cooking_texture", "finished_texture", "result", "results", "output", "outputs", "requirement", "research", "aspects",
           "catalyst_patch", "display_catalyst", "sort", "sound", "spell", "color", "name", "blueprint", "target_tag", "fluidOutput", "byproduct", "spirit_job_type", "command", "tea_fluid", "biome_predicates",
           "sample_background", "dimensions", "trader_id", "generatorID", "remaining_item", "bookmark", "infusion", "cookingtime", "required_school", "machines"}


BOUND = {f"occultism:book_of_binding_bound_{s}": [f"occultism:book_of_binding_{s}", "occultism:chalk_white"] for s in ("foliot", "djinni", "afrit", "marid")}
BOUND |= {"fluid:create_wizardry:mana": ["create_wizardry:mana_siphon"], "fluid:irons_spellbooks:potion": ["irons_spellbooks:alchemist_cauldron"], "fluid:minecraft:milk": ["minecraft:bucket"], "create:chromatic_compound": ["minecraft:barrier"], "thaumaturge:void_seed": ["thaumaturge:infusion_matrix"], "thaumaturge:rare_earth": ["thaumaturge:infernal_furnace_core"]}
GIVEN = ["fluid:minecraft:water", "fluid:minecraft:lava", "minecraft:lava", "minecraft:milk", "minecraft:water", "occultism:datura", "occultism:demons_dream_fruit", "minecraft:armadillo_scute",
         "ec_ad:chorusoatl_egg", "ec_ad:obsidiceratops_egg", "ars_nouveau:starbuncle_shards", "ars_nouveau:whirlisprig_shards", "ars_nouveau:drygmy_shard", "ars_nouveau:wixie_shards", "ars_nouveau:alakarkinos_token",
         "legendary_monsters:primal_ice_shard", "legendary_monsters:withered_horn", "the_ravenous:screecher_echolocation_organ", "farmers_spell:goodberry", "natures_spirit:olives",
         "betternether:rubeus_log", "betterend:dragon_tree_log", "betterend:helix_tree_log", "betternether:nether_reed_stem", "betternether:agave_leaf", "ars_nouveau:sourceberry_bush", "ars_nouveau:frostaya_pod",
         "ars_nouveau:bombegranate_pod", "ars_nouveau:mendosteen_pod", "ars_nouveau:bastion_pod", "upfall:gildroot_log", "upfall:ironbark_log", "upfall:skyreach_log", "upfall:lattice_stone", "upfall:chronostone",
         *(f"ars_nouveau:{c}_archwood_{k}" for c in ("blue", "red", "green", "purple") for k in ("log", "leaves"))]


class Ways:
    def __init__(self, p):
        self.p, self.all, self.by = p, [], collections.defaultdict(list)
        self._tag = {}

    def tag(self, t, kind="item"):
        k = (kind, t)
        if k not in self._tag:
            s = expand(self.p, t, kind)
            self._tag[k] = frozenset("fluid:" + x for x in s if "flowing" not in x) if kind == "fluid" else frozenset(s)
        return self._tag[k]

    def alts(self, x, out=False):
        """Everything that satisfies this ingredient."""
        if isinstance(x, str):
            return self.tag(x[1:]) if x.startswith("#") else ({x} if IDT.match(x) else set())
        if isinstance(x, list): return set().union(*(self.alts(y, out) for y in x))
        if not isinstance(x, dict): return set()
        t = x.get("type", "")
        if t == "neoforge:difference": return set(self.alts(x["base"])) - set(self.alts(x["subtracted"]))
        if t in ("neoforge:compound", "minecraft:compound") and "children" in x: return self.alts(x["children"])
        if t == "occultism:tag" or (out and "tag" in x): return set(self.tag(x["tag"]))
        if "fluid_tag" in x: return set(self.tag(x["fluid_tag"], "fluid"))
        if "fluid" in x and "item" not in x:
            f = x["fluid"]
            if isinstance(f, str): return self.tag(f[1:], "fluid") if f.startswith("#") else {"fluid:" + f}
            return self.alts({**f, "amount": 1})
        if "amount" in x:
            if "tag" in x: return set(self.tag(x["tag"], "fluid"))
            if "id" in x: return {"fluid:" + x["id"]}
        if isinstance(x.get("tag"), str): return set(self.tag(x["tag"].lstrip("#")))
        for k in ("item", "id", "items", "ingredient", "ingredients", "base", "basePredicate", "stack", "children", "output", "target"):
            if k in x and x[k]: return self.alts(x[k], out)
        return set()

    def outs(self, d):
        got = set()
        for k in ("result", "results", "output", "outputs", "secondaries", "secondaryOutputs", "slag", "byproduct"):
            v = d.get(k)
            if v is None: continue
            for x in v if isinstance(v, list) else [v]: got |= set(self.alts(x, True))
        if d.get("type") in ("immersiveengineering:squeezer", "immersiveengineering:fermenter") and "fluid" in d: got |= set(self.alts({**d["fluid"]}))
        if d.get("type") == "immersiveengineering:coke_oven": got.add("fluid:immersiveengineering:creosote")
        if d.get("type") == "immersiveengineering:mineral_mix":
            for o in d.get("ores", []) + d.get("spoils", []): got |= set(self.alts(o, True))
        if d.get("entity_to_summon"): got.add("mob:" + d["entity_to_summon"])
        return got

    def ins(self, d):
        got = []
        for k, v in d.items():
            if k in NOINPUT: continue
            if k == "sequence":
                for s in v: got += [self.alts(x) for x in s.get("ingredients", [])[1:]]
            elif k == "key" and isinstance(v, dict): got += [self.alts(x) for x in v.values()]
            elif k == "fluid" and d["type"] in ("immersiveengineering:squeezer", "immersiveengineering:fermenter"): continue
            elif k in ("fluid", "base_fluid") and isinstance(v, dict): got.append(self.alts({**v, "amount": 1}))
            elif k == "ores" or k == "spoils": continue
            elif k == "catalysts" and isinstance(v, dict): got += [self.alts(x["item"]) if isinstance(x, dict) and "item" in x else self.alts(x) for x in v.values()]
            elif k == "crystals": continue
            elif isinstance(v, list) and k != "ingredient": got += [self.alts(x) for x in v]
            elif isinstance(v, (dict, str)) or k == "ingredient": got.append(self.alts(v))
        return got

    def machines(self, d):
        t = d["type"]
        got = list(MACHINE.get(t, []))
        for s in d.get("sequence", []): got += self.machines(s)
        if t == "immersiveengineering:mineral_mix":      # a vein only lies in the biomes it names
            b = json.dumps(d.get("biome_predicates", ""))
            for word, dim in (("is_nether", "dim:nether"), ("is_end", "dim:end")):
                if word in b and "is_overworld" not in b: got.append({dim})
        h = d.get("heat_requirement")
        if h in ("heated", "superheated"): got.append(HEAT)
        if h == "superheated": got.append({"create:blaze_cake", "fluid:immersiveengineering:high_power_biodiesel"})
        return got

    def add(self, rid, kind, needs, outs):
        needs = [frozenset(n) for n in {frozenset(n) for n in needs}]
        w = (rid, kind, needs, frozenset(outs))
        i = len(self.all); self.all.append(w)
        for o in outs: self.by[o].append(i)


def build(p):
    w = Ways(p)
    w.unread = collections.Counter()
    for r, d in p.recipes.items():
        t = d.get("type")
        if not t or SKIPTYPE.search(t): continue
        o = w.outs(d)
        i = w.ins(d)
        if any(not a for a in i): continue            # an empty tag: this recipe can never be made
        o -= {"minecraft:barrier", "minecraft:air"}
        if not o: w.unread[t] += 1; continue
        w.add(r, t, i + w.machines(d), o)
    # buckets and their fluids
    for i in list(p.items):
        if i.endswith("_bucket"):
            f = "fluid:" + i[:-7]
            w.add("bucket:" + i, "bucket", [{i}], {f}); w.add("bucket:" + i, "bucket", [{f}, {"minecraft:bucket"}], {i})
    # which blocks need which tier of pickaxe
    tier = {}
    for t, lvl in (("minecraft:needs_stone_tool", "stone"), ("minecraft:needs_iron_tool", "iron"), ("minecraft:needs_diamond_tool", "diamond"), ("neoforge:needs_netherite_tool", "netherite"), ("upfall:needs_nimbusite_tool", "nimbusite")):
        for b in expand(p, t, "block"): tier[b] = "tier:" + lvl

    def at(src):
        pl = place(src)
        n = [] if pl == "overworld" else [{"dim:" + pl}]
        e = src.split("entities/")[-1]
        if m := RITUAL.match(src): return [{"mob:occultism:" + m[1]}]
        if src.startswith("loot:occultism:battlefield/"): return [{"occultism:dimensional_battlefield"}]
        return n + ([{WAKE[e]}] if "entities/" in src and e in WAKE else [])
    for tok, ws in ACCESS.items():
        for k, n in enumerate(ws): w.add(f"access:{tok}" + (f"/{k}" if k else ""), "access", n, {tok})
    for i, n in CODE.items(): w.add("code:" + i, "code", [set(x) for x in n], {i})
    # finds
    names = re.compile(r'"(?:name|item|id|addition|value|drop)"\s*:\s*"([a-z0-9_\-]+:[a-z0-9_/]+)"')
    chest = collections.defaultdict(set)
    self_only = {}
    for t, text in p.loot.items():
        ids = set(names.findall(text)) | {x for y in re.findall(r'"type":\s*"minecraft:tag",[^}]*?"name":\s*"([^"]+)"', text) for x in w.tag(y)}
        path = t.split(":")[1]
        if path.startswith("blocks/"): self_only[t] = ids
        else: chest[t] |= ids
    for t, text in p.loot_mods.items():
        where = re.findall(r'"loot_table_id"\s*:\s*"([^"]+)"', text) or [t]
        for tb in where:
            if ":blocks/" in tb: self_only.setdefault(tb, set()).update(names.findall(text))
            else: chest[tb] |= set(names.findall(text))
            for ref in re.findall(r'"table"\s*:\s*"([^"]+)"', text): chest[tb] |= chest.get(ref, set())
    # tables that point at other tables
    for _ in range(3):
        for t, text in p.loot.items():
            if t in chest:
                for ref in re.findall(r'"value"\s*:\s*"([^"]+)"', text):
                    if ref in chest: chest[t] |= chest[ref]
    for t, ids in chest.items():
        where = re.sub(r"^\w+:integration/(\w+)/.*", r"\1", t).split(":")[0]
        if where in p.mods and ids: w.add("loot:" + t, "loot", at("loot:" + t), ids)
    for b in set(p.worldgen) | set(p.structures):
        st = p.structures.get(b, set())
        if b not in p.worldgen and all(re.search(r"multiblocks/|test", x) for x in st): continue   # building plans, not places
        ns, path = b.split(":", 1)
        drops = self_only.get(f"{ns}:blocks/{path}")
        if drops is None: continue
        natural = b in p.worldgen
        src = ("world:" if natural else "structure:") + b
        if drops: w.add(src, "world" if natural else "structure", at(src) + ([{tier[b]}] if b in tier else []), drops)     # b itself only if its table names it, by hand or with Silk Touch
    for t, text in p.trades.items():
        if not re.search(r"pech_trade", t): continue     # the rest are advancements, tags and vanilla's switched-off experiment
        ids = set(re.findall(r'"(?:id|item|name)"\s*:\s*"([a-z0-9_\-]+:[a-z0-9_/]+)"', text))
        if ids: w.add("trade:" + t, "trade", at("trade:" + t), ids)
    # given by code, so no file shows it: what quest_hints.py lists, books bound to a spirit, trees grown by code
    for i, frm in BOUND.items(): w.add("code:" + i, "code", [{x} for x in frm], {i})
    for i in GIVEN: w.add("code:" + i, "code", at("code:" + i), {i})
    # a block placed by the player gives its other drops (crops, ores set down again)
    w.blocks = self_only
    for t, ids in self_only.items():
        b = t.replace(":blocks/", ":", 1)
        if ids - {b}: w.add("break:" + b, "break", [{b}], ids - {b})
    return w


def reach(w, ok=lambda way: True, start=(), ban=()):
    """What can be had, given which ways are allowed. Returns {id: index of the way that gave it first}."""
    ban = set(ban)
    have = {x: -1 for x in start if x not in ban}
    need, wait, todo = {}, collections.defaultdict(list), list(have)
    ready = []
    for i, way in enumerate(w.all):
        if not ok(way): continue
        need[i] = len(way[2])
        for n in way[2]:
            for x in n: wait[x].append((i, n))
        if not way[2]: ready.append(i)
    done = set()

    def give(i):
        for o in w.all[i][3]:
            if o not in have and o not in ban: have[o] = i; todo.append(o)
    for i in ready: give(i)
    while todo:
        x = todo.pop(0)
        for i, n in wait.get(x, ()):
            if (i, n) in done: continue
            done.add((i, n)); need[i] -= 1
            if need[i] == 0: give(i)
    return have


def trace(w, have, x, seen=None, depth=0, maxd=12):
    """The way that was found first, as indented text."""
    seen = set() if seen is None else seen
    i = have.get(x)
    if i is None: return [f"{'  ' * depth}{x}: NOT FOUND"]
    if i == -1: return [f"{'  ' * depth}{x}: given"]
    rid, kind, needs, _ = w.all[i]
    out = [f"{'  ' * depth}{x} <- {rid} [{kind}]"]
    if x in seen or depth > maxd: return out
    seen.add(x)
    for n in needs:
        a = [y for y in n if y in have]
        if a:
            y = min(a, key=lambda z: (z not in seen, have[z] if have[z] >= 0 else 0, z))
            if y not in seen: out += trace(w, have, y, seen, depth + 1, maxd)
    return out
