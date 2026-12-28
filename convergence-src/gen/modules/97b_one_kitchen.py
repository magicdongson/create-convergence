"""One kitchen: Kaleidoscope Cookery. Farmer's Delight and its add-ons stay installed (they hold the dishes, crops and
mobs drops many mods use), but their stations retire and their recipes move onto Kaleidoscope's:
  cooking pot  -> Kaleidoscope stockpot (soups, stews, drinks) or wok (`kaleidoscope_cookery:pot`, everything else)
  cutting board, knife -> Kaleidoscope chopping board; axe stripping -> Create saw (log -> stripped log + tree bark)
  skillet, stoves -> gone (campfire recipes still cook on a campfire; the Kaleidoscope stove heats the wok)
Crops and ingredients that both kitchens have are one item, Kaleidoscope's: every recipe, loot table and loot modifier
that named the other item names Kaleidoscope's, the loser is hidden from EMI, and Farmer's Delight's wild tomatoes,
rice and cabbages no longer generate (the straw hat finds Kaleidoscope's seeds in grass). Runs after every module that
writes recipes, before 98_dedupe. Prints what it converted and any dish that lost its last recipe."""
import io, json, os, re, sys, zipfile

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))
import pack_paths  # noqa: E402
import board_models  # noqa: E402

REQUIRES = ["kaleidoscope_cookery", "farmersdelight", "create"]
KC, KN, FD, MND = "kaleidoscope_cookery:", "kaleidoscope_nether:", "farmersdelight:", "mynethersdelight:"

# loser -> winner (Kaleidoscope's item where it has one)
CANON = {FD + "tomato": KC + "tomato", FD + "tomato_seeds": KC + "tomato_seed",
         FD + "cabbage": KC + "lettuce", FD + "cabbage_leaf": KC + "lettuce", FD + "cabbage_seeds": KC + "lettuce_seed",
         FD + "rice": KC + "rice", FD + "rice_panicle": KC + "rice_panicle", FD + "wild_rice": KC + "wild_rice",
         FD + "rice_bale": KC + "straw_block",  # both are nine panicles
         FD + "cooked_rice": KC + "cooked_rice", FD + "fried_egg": KC + "fried_egg",
         FD + "wheat_dough": KC + "raw_dough", FD + "raw_pasta": KC + "raw_noodles",
         FD + "ham": KN + "ham", FD + "smoked_ham": KN + "roasted_ham", MND + "hoglin_hide": KN + "hoglin_hide",
         FD + "bacon": KC + "raw_pork_belly", FD + "cooked_bacon": KC + "cooked_pork_belly",
         FD + "mutton_chops": KC + "raw_lamb_chops", FD + "cooked_mutton_chops": KC + "cooked_lamb_chops",
         FD + "chicken_cuts": KC + "raw_cut_small_meats", FD + "cooked_chicken_cuts": KC + "cooked_cut_small_meats",
         FD + "iron_knife": KC + "iron_kitchen_knife", FD + "golden_knife": KC + "gold_kitchen_knife",
         FD + "diamond_knife": KC + "diamond_kitchen_knife", FD + "netherite_knife": KC + "netherite_kitchen_knife"}
# retired stations -> the Kaleidoscope block that does their job (for recipes that use them as a part)
STATIONS = {FD + "cooking_pot": KC + "stockpot", FD + "skillet": KC + "pot", FD + "cutting_board": KC + "chopping_board",
            FD + "stove": KC + "stove", MND + "blackstone_cooking_pot": KC + "stockpot", MND + "nether_bricks_stove": KC + "stove",
            MND + "nether_bricks_soul_stove": KC + "stove", "ends_delight:end_stove": KC + "stove",
            "farmers_spell:cinderous_stove": KC + "stove"}
HIDE_ALSO = [FD + "wild_tomatoes", FD + "skillet_cooking", FD + "rotten_tomato"]
WILD_OFF = ["wild_tomatoes", "wild_rice"]  # farmersdelight biome modifiers (worldgen)
# loot modifiers that would now double a Kaleidoscope Nether drop on hoglins (it adds its own hide and ham)
LOOT_OFF = ["mynethersdelight:scavenging_hoglin_hide", "farmersdelight:scavenging_ham_from_hoglin",
            "farmersdelight:scavenging_smoked_ham_from_hoglin"]
# Kaleidoscope add-on recipes that only repeat the original once the items are one
DROP = ["farmersdelight:honey_glazed_ham_block_from_kaleidoscope", "mynethersdelight:crafting/hoglin_trophy_from_kaleidoscope",
        "mynethersdelight:crafting/raw_stuffed_hoglin_from_kaleidoscope", "mynethersdelight:crafting/skoglin_trophy_from_kaleidoscope",
        "farmersdelight:wheat_dough_from_water",  # coded dough recipe: Kaleidoscope's dough comes from flour
        "create:crafting/appliances/dough",  # by hand it is the same flour + water as Kaleidoscope's dough; Create's own comes from the mixer
        "farmersdelight:cutting/tag_dough",  # Kaleidoscope's board already cuts dough into noodles
        "farmersdelight:chopping_board/ham_slice",
        "farmersdelight:cutting/gravel", "farmersdelight:cutting/clay"]  # gravel came back with flint (a free loop); Create mills clay  # Kaleidoscope Nether cuts ham into three slices, this into two

TOOL_HELD = {"pickaxe_dig": {"tag": "minecraft:pickaxes"}, "shovel_dig": {"tag": "minecraft:shovels"},
             "hoe_dig": {"tag": "minecraft:hoes"}, "shears_dig": {"tag": "c:tools/shear"},
             "axe_wax_off": {"tag": "minecraft:axes"}, "oreganized:scribe": {"item": "oreganized:scribe"}}
COOK = {"minecraft:smelting", "minecraft:smoking", "minecraft:blasting", "minecraft:campfire_cooking"}
SOUPY = re.compile(r"soup|stew|broth|tea$|_tea|cider|cocoa|wine|jam$|jelly|hornbeer|cocktail|congee|custard|milk|cream|"
                   r"blood$|chowder|curry|stroganoff")
BOWLY = re.compile(r"stew|soup|broth|rice|pasta|noodle|ratatouille|curry|stroganoff|sauce|dog_food|chop|ghasta|potatoes|"
                   r"salad|congee|fungus|stir_fried|kelp_encrusted|wings")
KNIFE_MODS = {"farmersdelight", "arsdelight", "ends_delight", "lendersdelight", "farmers_spell", "mynethersdelight", "oceansdelight"}
NOT_OUT = ("result", "results", "output")


def _json(b):
    return json.loads(b.decode("utf-8-sig"))


def norm_res(x):
    """Farmer's Delight cutting result -> {"id", "count", "chance"} (it has two shapes)."""
    it = x.get("item")
    o = dict(it) if isinstance(it, dict) else {"id": it, "count": x.get("count", 1)}
    o.setdefault("count", 1)
    if "chance" in x:
        o["chance"] = x["chance"]
    return o


def scan_jars(mods_dir):
    """Loot tables, loot modifiers, biome modifiers and item/block models from every jar (first jar wins, like core)."""
    found = {}

    def scan(z):
        for n in z.namelist():
            if n.endswith(".jar"):
                try:
                    scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
                except Exception:
                    pass
            elif re.match(r"data/[^/]+/(loot_table|loot_modifiers)/.+\.json$", n) or \
                    re.match(r"assets/[^/]+/models/(item|block|custom)/.+\.json$", n):
                found.setdefault(n, z.read(n))
    for f in sorted(os.listdir(mods_dir)):
        if f.endswith(".jar") and not f.startswith("convergence"):
            scan(zipfile.ZipFile(os.path.join(mods_dir, f)))
    with zipfile.ZipFile(pack_paths.need_vanilla()) as z:  # flowers, pumpkins and so on show a block texture
        for n in z.namelist():
            if re.match(r"assets/minecraft/models/(item|block)/.+\.json$", n):
                found.setdefault(n, z.read(n))
    return found


# item tags where the retired item's place means nothing for the other one
TAG_SKIP = re.compile(r"hidden_from_recipe_viewers|enchantable/|food_poisoning|tall_flowers")


def tag_lists(mods_dir):
    """item tag -> every item any jar (or a data pack inside a jar) lists in it."""
    got = {}

    def scan(z):
        for n in z.namelist():
            if n.endswith(".jar"):
                try:
                    scan(zipfile.ZipFile(io.BytesIO(z.read(n))))
                except Exception:
                    pass
                continue
            m = re.match(r"data/([^/]+)/tags/item/(.+)\.json$", n)
            if m:
                try:
                    vals = _json(z.read(n)).get("values", [])
                except Exception:
                    continue
                got.setdefault(f"{m.group(1)}:{m.group(2)}", set()).update(v if isinstance(v, str) else v["id"] for v in vals)
    for f in sorted(os.listdir(mods_dir)):
        if f.endswith(".jar") and not f.startswith("convergence"):
            scan(zipfile.ZipFile(os.path.join(mods_dir, f)))
    return got

# whole blocks on the chopping board: another mod's model and its number of cuts, or side and end texture for ours
BOARD_MODEL = {"minecraft:melon": ("kaleidoscope_compat:minecraft/melon", 4), "minecraft:cake": ("kaleidoscope_compat:farmersdelight/cake", 2),
               "minecraft:pumpkin": ("kaleidoscope_compat:farmersdelight/pumpkin", 4), "minecraft:carved_pumpkin": ("kaleidoscope_compat:farmersdelight/pumpkin", 4),
               **{f"farmersdelight:{n}": (f"kaleidoscope_compat:farmersdelight/{n}", 2) for n in ("apple_pie", "chocolate_pie", "sweet_berry_cheesecake", "kelp_roll")}}
# pies, cakes and loaves: the block's own model, its inside, how many parts (along x, z) after every cut
QUARTERS = ((1, 1), (2, 1), (2, 2))
BOARD_CAKES = {**{f"arsdelight:{n}_pie": (f"arsdelight:block/{n}_pie", "#inner", QUARTERS) for n in ("bastion", "bombegrante", "frostaya", "mendosteen")},
               "minecraft:pumpkin_pie": ("farmersdelight:block/pumpkin_pie", "farmersdelight:block/pumpkin_pie_inner", QUARTERS),
               "ends_delight:chorus_fruit_pie": ("ends_delight:block/chorus_fruit_pie", "ends_delight:block/chorus_fruit_pie_inner", QUARTERS),
               "farmers_spell:goodberry_pie": ("farmers_spell:block/goodberry_pie", "farmers_spell:block/goodberry_pie_inner", QUARTERS),
               "farmers_spell:eden_apple_tart": ("farmers_spell:block/eden_apple_tart", None, QUARTERS),
               "farmers_spell:red_velvet_cake": ("farmers_spell:block/red_velvet_cake", None, QUARTERS),
               "lendersdelight:crystallized_coral_pie": ("lendersdelight:block/crystallized_coral_pie", "#3", QUARTERS),
               "mynethersdelight:magma_cake_block": ("mynethersdelight:block/double_cake/magma_cake_full", "#2", QUARTERS),
               "mynethersdelight:bread_loaf": ("mynethersdelight:block/bread_loaf_stage0", None, ((1, 1), (1, 2), (1, 3), (1, 4)))}
# items whose model does not name the picture they are seen with
BOARD_PICTURES = {"farmers_spell:wheat_book": "farmers_spell:item/wheat_book", "cataclysm:coral_chunk": "cataclysm:item/coral_chunk_red"}
BOARD_BLOCKS = {"minecraft:melon": ("minecraft:block/melon_side", "minecraft:block/melon_top"), "minecraft:pumpkin": ("minecraft:block/pumpkin_side", "minecraft:block/pumpkin_top"),
                "minecraft:carved_pumpkin": ("minecraft:block/pumpkin_side", "minecraft:block/pumpkin_top")}


def build(g):
    canon = {k: v for k, v in CANON.items() if k in g.items or k.split(":")[0] in g.loaded}
    canon = {k: v for k, v in canon.items() if v.split(":")[0] in g.loaded}
    stations = {k: v for k, v in STATIONS.items() if k.split(":")[0] in g.loaded}
    allmap = {**canon, **stations}
    g.need(*set(canon.values()) | set(stations.values()))
    pat = re.compile('"(' + "|".join(re.escape(k) for k in allmap) + ')"')

    def remap(obj):
        return json.loads(pat.sub(lambda m: '"' + allmap[m.group(1)] + '"', json.dumps(obj)))

    def cur(rid):
        if rid in g.written:
            return g.written[rid]
        return g.orig(rid)

    touched_ids = set()

    def put(rid, obj):
        touched_ids.add(rid)
        if rid in g.written:  # rewrite a recipe an earlier module wrote (keeps its conditions)
            g.written[rid] = obj
            ns, path = rid.split(":", 1)
            g.file(f"data/{ns}/recipe/{path}.json", obj)
        else:
            g.write(rid, obj)

    def kill(rid):
        if rid in g.written and g.written[rid] is None:
            return
        if rid in g.written:
            g.written[rid] = None
            ns, path = rid.split(":", 1)
            g.file(f"data/{ns}/recipe/{path}.json", {"neoforge:conditions": [{"type": "neoforge:false"}],
                   "type": "minecraft:crafting_shapeless", "ingredients": [{"item": "minecraft:barrier"}],
                   "result": {"id": "minecraft:barrier"}})
        else:
            g.disable(rid)

    def outputs(r):
        s = json.dumps({k: v for k, v in r.items() if k in NOT_OUT})
        return set(re.findall(r'"(?:id|item)": "([a-z0-9_.-]+:[a-z0-9_/.-]+)"', s))

    def inputs(r):
        s = json.dumps({k: v for k, v in r.items() if k not in NOT_OUT and k != "neoforge:conditions"})
        return set(re.findall(r'"(?:id|item)": "([a-z0-9_.-]+:[a-z0-9_/.-]+)"', s))

    ids = sorted(set(g.orig_index) | set(g.written))
    before_out = {}  # item -> recipe count before, for the "lost its last recipe" check
    for rid in ids:
        r = cur(rid)
        if r:
            for o in outputs(r):
                before_out[o] = before_out.get(o, 0) + 1

    # outputs made by recipes that never named a loser, per type: "Kaleidoscope already makes it, keep one route"
    kc_made = set()
    for rid in ids:
        r = cur(rid)
        if r and not pat.search(json.dumps(r)):
            for o in outputs(r):
                kc_made.add((r.get("type"), o))
                if rid.split(":")[0].startswith("kaleidoscope") or o.startswith("kaleidoscope"):
                    kc_made.add(("*kc", o))

    # chopping-board inputs Kaleidoscope already handles (one recipe per input on the board)
    board_inputs = {}
    for rid in ids:
        r = cur(rid)
        if r and r.get("type") == KC + "chopping_board":
            board_inputs[json.dumps(r["ingredient"], sort_keys=True)] = outputs(r)

    jar = scan_jars(g.mods_dir)
    models_needed = {}
    log = {"pot": 0, "stockpot": 0, "board": 0, "saw": 0, "deploy": 0, "gone": [], "remap": 0, "kept_kc": 0}
    saw_bark = {}  # input json -> (results)

    for drop in DROP:
        if g.exists(drop):
            kill(drop)
    for rid in ids:
        r = cur(rid)
        if not r or rid in DROP:
            continue
        if any(c.get("type") == "neoforge:mod_loaded" and c.get("modid") not in g.loaded for c in r.get("neoforge:conditions", [])):
            continue  # never loads in this pack
        if r.get("type") == "immersiveengineering:squeezer" and pat.search(json.dumps(r)):
            kill(rid)  # IE squeezes any #c:seeds already
            continue
        t = r.get("type", "")
        outs = outputs(r)
        if outs & set(stations):
            kill(rid)  # station recipes
            continue
        raw = json.dumps(r)
        touched = pat.search(raw) is not None
        new = remap(r) if touched else r

        if t == FD + "cooking":
            res = new["result"]
            name = res["id"].split(":")[1]
            cont = new.get("container")
            if isinstance(cont, dict):
                cont = {"item": cont.get("item") or cont.get("id")} if (cont.get("item") or cont.get("id")) else cont
            if not cont:
                if new.get("recipe_book_tab") == "drinks" or "custard" in name:
                    cont = {"item": "minecraft:glass_bottle"}
                elif BOWLY.search(name):
                    cont = {"item": "minecraft:bowl"}
            if ("*kc", res["id"]) in kc_made:
                kill(rid)
                log["kept_kc"] += 1
                continue
            if SOUPY.search(name) and cont:
                kr = {"type": KC + "stockpot", "ingredients": new["ingredients"], "result": res, "carrier": cont}
                log["stockpot"] += 1
            else:
                kr = {"type": KC + "pot", "ingredients": new["ingredients"], "result": res}
                if cont:
                    kr["carrier"] = cont
                log["pot"] += 1
            if "neoforge:conditions" in r:
                kr["neoforge:conditions"] = r["neoforge:conditions"]
            put(rid, kr)
            continue

        if t == FD + "cutting":
            tool = json.dumps(new.get("tool"))
            res = [norm_res(x) for x in new.get("result", [])]
            ing = new["ingredients"][0]
            if "knife" in tool:
                main = next((x for x in res if "chance" not in x), res[0] if res else None)
                if not main:
                    kill(rid)
                    continue
                if main["id"] in json.dumps(ing):  # cabbage -> leaves is now lettuce -> lettuce
                    kill(rid)
                    log["gone"].append(rid + " (self-loop after unify)")
                    continue
                key = json.dumps(ing, sort_keys=True)
                conds = {"neoforge:conditions": r["neoforge:conditions"]} if "neoforge:conditions" in r else {}
                if key in board_inputs and main["id"] in board_inputs[key]:
                    kill(rid)  # the board already cuts it into the same thing
                    log["kept_kc"] += 1
                    continue
                if key in board_inputs:
                    # the board already cuts this into something else: a Deployer with a knife does this one
                    put(rid, {"type": "create:deploying", "ingredients": [ing, {"tag": "c:tools/knife"}],
                              "keep_held_item": True, "results": [{k: v for k, v in x.items()} for x in res]} | conds)
                    log["deploy"] += 1
                    continue
                board_inputs[key] = {main["id"]}
                mid = re.sub(r"[^a-z0-9_]", "_", rid.split(":", 1)[1].split("/")[-1])
                mid = f"{rid.split(':')[0]}_{mid}"
                model, cuts = BOARD_MODEL.get(ing.get("item") if isinstance(ing, dict) else None, (None, 3))
                if model and model.split(":")[0] in g.loaded:
                    models_needed.pop(mid, None)
                else:
                    model, cuts = "convergence:" + mid, 3
                    if (c := BOARD_CAKES.get(ing.get("item") if isinstance(ing, dict) else None)): cuts = len(c[2]) - 1
                    models_needed[mid] = (ing, main["id"], main.get("count", 1))
                put(rid, {"type": KC + "chopping_board", "cut_count": cuts, "ingredient": ing, "model_id": model,
                          "result": [{"id": x["id"], "count": x.get("count", 1)} for x in res if "chance" not in x]} | conds)
                log["board"] += 1
                continue
            if "axe_strip" in tool:
                saw_bark[json.dumps(ing, sort_keys=True)] = (ing, res, r.get("neoforge:conditions"))
                kill(rid)
                continue
            if "salvaging/" in rid or '"action": "axe_dig"' in tool:
                kill(rid)  # salvaging: doors, boats, furniture and armor back into planks and leather
                log["gone"].append(rid)
                continue
            # other tools (pickaxe, shovel, brush, scribe, nether star...): a Deployer holding that tool
            held = TOOL_HELD.get(next((a for a in TOOL_HELD if a in tool), ""), None)
            if held is None:
                tl = new.get("tool")
                held = tl[-1] if isinstance(tl, list) else tl
                held = {k: v for k, v in held.items() if k in ("item", "tag")} or None
            if not held:
                kill(rid)
                log["gone"].append(rid)
                continue
            conds = {"neoforge:conditions": r["neoforge:conditions"]} if "neoforge:conditions" in r else {}
            put(rid, {"type": "create:deploying", "ingredients": [ing, held], "keep_held_item": True, "results": res} | conds)
            log["deploy"] += 1
            continue

        if t == FD + "dough":
            kill(rid)
            continue

        if touched:
            # outputs that Kaleidoscope already makes with the same kind of recipe: keep Kaleidoscope's
            if (outs - inputs(r)) and all(o in canon for o in outs) and any((new.get("type"), canon[o]) in kc_made for o in outs):
                kill(rid)
                log["kept_kc"] += 1
                continue
            ins = inputs(new)
            if outputs(new) & ins and t not in COOK:
                kill(rid)  # e.g. cabbage <-> leaves crafting
                log["gone"].append(rid + " (self-loop after unify)")
                continue
            put(rid, new)
            log["remap"] += 1

    # axe stripping on the board -> Create saw: add the bark to Create's own log recipe, or make one
    saw_by_input = {}
    for rid in ids:
        r = cur(rid)
        if r and r.get("type") == "create:cutting":
            saw_by_input.setdefault(json.dumps(r["ingredients"][0], sort_keys=True), rid)
    for key, (ing, res, conds) in sorted(saw_bark.items()):
        extra = [x for x in res if "bark" in x["id"]]
        if key in saw_by_input:
            rid = saw_by_input[key]
            r = json.loads(json.dumps(cur(rid)))
            have = {x.get("id") for x in r["results"]}
            add = [x for x in extra if x["id"] not in have]
            if add:
                r["results"] += add
                put(rid, r)
                log["saw"] += 1
        else:
            name = re.sub(r"[^a-z0-9_/]", "_", (ing.get("item") or ing.get("tag", "x")).replace(":", "/"))
            out = {"type": "create:cutting", "ingredients": [ing], "processing_time": 50, "results": res}
            if conds:
                out["neoforge:conditions"] = conds
            g.write(f"convergence:cutting/bark/{name}", out)
            log["saw"] += 1

    # one recipe per identical job: exact duplicates left after the unify (Kaleidoscope's copy wins)
    seen = {}
    for rid in sorted(set(g.orig_index) | set(g.written), key=lambda x: (not x.startswith("kaleidoscope"), x)):
        r = cur(rid)
        if not r:
            continue
        sig = {k: v for k, v in r.items() if k not in ("category", "group", "neoforge:conditions", "show_notification",
                                                       "recipe_book_tab", "experience", "cookingtime", "sound")}
        if isinstance(sig.get("ingredients"), list):
            sig["ingredients"] = sorted(json.dumps(i, sort_keys=True) for i in sig["ingredients"])
        k = json.dumps(sig, sort_keys=True)
        if k in seen and (rid in touched_ids or seen[k] in touched_ids):
            kill(rid)
            log["gone"].append(rid + " (duplicate of " + seen[k] + ")")
        else:
            seen.setdefault(k, rid)

    # chopping board models: the input lies on the board, the last stage shows the result
    def texture(item):
        ns, path = item.split(":", 1)
        for kind in ("item", "block"):
            n = f"assets/{ns}/models/{kind}/{path}.json"
            for _ in range(6):
                if n not in jar:
                    break
                m = _json(jar[n])
                tx = m.get("textures", {})
                for key in ("layer0", "all", "top", "side", "texture", "particle", "end", "cross", "0"):
                    v = tx.get(key)
                    if isinstance(v, str) and not v.startswith("#"):
                        return v if ":" in v else "minecraft:" + v
                par = m.get("parent", "")
                if not par or par.startswith("builtin"):
                    break
                pns, ppath = (par.split(":", 1) if ":" in par else ("minecraft", par))
                n = f"assets/{pns}/models/{ppath}.json"
        if ns == "minecraft":
            return f"minecraft:item/{path}"
        return None

    def first_item(ing):
        if isinstance(ing, list):
            ing = ing[0]
        if "item" in ing:
            return ing["item"]
        tag = ing.get("tag", "")
        return {"c:foods/dough": KC + "raw_dough", "c:doughs": KC + "raw_dough", "c:hides/hoglin": "mynethersdelight:hoglin_hide"}.get(tag, "minecraft:paper")

    def whole(rid, depth=0):
        """A block model with its parents' parts and textures."""
        ns, path = rid.split(":", 1) if ":" in rid else ("minecraft", rid)
        n = f"assets/{ns}/models/{path}.json"
        if n not in jar or depth > 6:
            return {"textures": {}, "elements": []}
        m = _json(jar[n])
        up = whole(m["parent"], depth + 1) if m.get("parent") else {"textures": {}, "elements": []}
        return {**up, **m, "textures": {**up["textures"], **m.get("textures", {})}}

    for mid, (ing, out, count) in sorted(models_needed.items()):
        cake = BOARD_CAKES.get(first_item(ing))
        if cake and whole(cake[0])["elements"]:
            m, inner = whole(cake[0]), cake[1]
            if inner and not inner.startswith("#"):
                m["textures"], inner = {**m["textures"], "inside": inner}, "#inside"
            board_models.write(g, mid, board_models.cake(m, cake[2], inner, gap=1.3 if cake[2][-1][0] == 1 else 0.7))
            continue
        a = BOARD_PICTURES.get(first_item(ing)) or texture(first_item(ing)) or "minecraft:item/paper"
        b = texture(out) or a
        if first_item(ing) in BOARD_BLOCKS:  # a whole block, no flat picture
            board_models.write(g, mid, board_models.block(3, *BOARD_BLOCKS[first_item(ing)], b))
            continue
        board_models.write(g, mid, board_models.flat(3, a, b, count))

    # loot: the loser item never drops; the doubled hoglin drops stop
    # (a block condition keeps its block: the table of Farmer's Delight's wild rice still belongs to that block)
    lpat = re.compile('(?<!"block": )(?<!"blocks": )"(' + "|".join(re.escape(k) for k in canon) + ')"')
    nloot = 0
    for n, b in sorted(jar.items()):
        if not n.startswith("data/"):
            continue
        txt = b.decode("utf-8-sig", "replace")
        m = re.match(r"data/([^/]+)/loot_modifiers/(.+)\.json$", n)
        if m and f"{m.group(1)}:{m.group(2)}" in LOOT_OFF:
            o = json.loads(txt)
            o["conditions"] = list(o.get("conditions", [])) + [{"condition": "minecraft:random_chance", "chance": 0.0}]
            g.file(n, o)
            nloot += 1
            continue
        if not pat.search(txt):
            continue
        txt = json.dumps(json.loads(txt))
        if lpat.search(txt):
            g.file(n, json.loads(lpat.sub(lambda mm: '"' + canon[mm.group(1)] + '"', txt)))
            nloot += 1

    # worldgen: Farmer's Delight's wild crops that Kaleidoscope covers
    for w in WILD_OFF:
        g.file(f"data/farmersdelight/neoforge/biome_modifier/{w}.json", {"type": "neoforge:none"})
    # wild cabbages stay: they drop Kaleidoscope's lettuce seeds. Farmer's Delight puts them on beaches only, so meadows get them too
    def patch(block, ground):
        return {"feature": {"type": "minecraft:simple_block", "config": {"to_place": {"type": "minecraft:simple_state_provider", "state": {"Name": block}}}},
                "placement": [{"type": "minecraft:block_predicate_filter", "predicate": {"type": "minecraft:all_of", "predicates": [
                    {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"},
                    {"type": "minecraft:matching_block_tag", "offset": [0, -1, 0], "tag": ground}]}}]}
    g.file("data/convergence/worldgen/configured_feature/wild_cabbages_inland.json", {"type": "farmersdelight:wild_crop", "config": {
        "primary_feature": patch(FD + "wild_cabbages", "minecraft:dirt"), "secondary_feature": patch("minecraft:short_grass", "minecraft:dirt"),
        "tries": 64, "xz_spread": 6, "y_spread": 3}})
    g.file("data/convergence/worldgen/placed_feature/wild_cabbages_inland.json", {"feature": "convergence:wild_cabbages_inland", "placement": [
        {"type": "minecraft:rarity_filter", "chance": 80}, {"type": "minecraft:in_square"},
        {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"}, {"type": "minecraft:biome"}]})
    g.file("data/convergence/neoforge/biome_modifier/wild_cabbages_inland.json", {"type": "farmersdelight:add_features_by_filter",
        "allowed_biomes": "#minecraft:is_overworld", "denied_biomes": ["minecraft:lush_caves", "minecraft:mushroom_fields"],
        "features": "convergence:wild_cabbages_inland", "min_temperature": 0.3, "max_temperature": 0.9, "step": "vegetal_decoration"})

    # tags: the loser counts wherever the winner does, knives of every kitchen work on the board, Create heats the wok
    g.tag("item", "c:hidden_from_recipe_viewers", sorted(set(canon) | set(stations) | {h for h in HIDE_ALSO if h in g.items}))
    g.tag("item", "kaleidoscope_cookery:kitchen_knife", sorted(i for i in g.items if i.endswith("_knife") and i not in canon
                                                               and i.split(":")[0] in KNIFE_MODS))
    # a tag that lists a retired item takes its replacement too: without this c:foods/cooked_bacon or c:foods/cabbage held nothing you can get
    for tid, vals in sorted(tag_lists(g.mods_dir).items()):
        add = sorted({w for l, w in canon.items() if l in vals and w not in vals})
        if add and not TAG_SKIP.search(tid):
            g.tag("item", tid, add)
    g.tag("block", "kaleidoscope_cookery:heat_source_blocks_without_lit", ["create:blaze_burner"])

    # anything that had recipes before and now has none (should be empty)
    after = {}
    for rid in set(g.orig_index) | set(g.written):
        r = cur(rid)
        if r:
            for o in outputs(r):
                after[o] = after.get(o, 0) + 1
    lost = sorted(o for o in before_out if o not in after and o not in canon and o not in stations
                  and o.split(":")[0] in g.loaded and not o.startswith("minecraft:barrier"))
    print(f"  one kitchen: {log['pot']} -> wok, {log['stockpot']} -> stockpot, {log['board']} -> chopping board, "
          f"{log['deploy']} -> deployer, {log['saw']} saw bark, {log['remap']} remapped, {log['kept_kc']} left to Kaleidoscope, "
          f"{len(log['gone'])} removed, {nloot} loot files")
    if os.environ.get("ONE_KITCHEN_VERBOSE"):
        for x in log["gone"]:
            print("   gone", x)
    if lost:
        print("  LOST (no recipe left):", ", ".join(lost))
