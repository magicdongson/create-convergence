#!/usr/bin/env python3
"""The combine mod's language file and tags, from combine/res/combine_fusions.json. usage: python tools/combine_data.py   (from convergence-src)"""
import json, os
ROOT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "combine/res")
D = json.load(open(ROOT + "/combine_fusions.json", encoding="utf-8"))


def save(path, obj):
    path = f"{ROOT}/{path}.json"
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, "w", encoding="utf-8", newline="\n"), indent=1)


lang = {"itemGroup.combine": "Combinations", "combine.made_from": "Made from: %s", "combine.made_from.or": "Made from: %s, or others like them",
        "combine.no_stack": "Cannot be worn together with its own parts.", "combine.blood": "Drops of blood: %s", "combine.bolt": " %s Shot Damage",
        "combine.no_blood": "No blood collected yet", "combine.no_foe": "No foe near", "combine.phoenix": "The Phoenix Heart burns, and you stand up again.",
        "death.attack.combine.strike": "%1$s was struck down by %2$s", "death.attack.combine.strike.item": "%1$s was struck down by %2$s using %3$s",
        "death.attack.combine.strike.player": "%1$s was struck down by %2$s",
        "entity.combine.strike": "Strike", "entity.combine.field": "Strike", "combine.configuration.title": "Combinations",
        "combine.configuration.section.combine.server.toml": "Server rules", "combine.configuration.section.combine.server.toml.title": "Combinations: server rules",
        "combine.configuration.weaponDamage": "Weapon damage", "combine.configuration.effectDamage": "Effect damage", "combine.configuration.abilityCooldown": "Ability cooldown",
        "combine.configuration.lifeSteal": "Life steal", "combine.configuration.maxTargets": "Most targets per burst", "combine.configuration.phoenixCooldown": "Phoenix Heart cooldown",
        "combine.configuration.abilities": "Abilities", "combine.configuration.hurtPlayers": "Effects hurt players", "combine.configuration.teleport": "Teleports"}
for w in D["weapons"]:
    i = f"item.combine.{w['id']}"
    use = w["use"]
    if "ability" in w: use += f" ({w['ability']['cooldown']} s)"
    lang |= {i: w["name"], i + ".line1": w["hit"], i + ".line2": ("Right click. " if "ability" in w else "") + use}
for c in D["curios"]:
    i = f"item.combine.{c['id']}"
    lang |= {i: c["name"]} | {f"{i}.line{n}": t for n, t in enumerate(c["text"], 1)}
G = json.load(open(ROOT + "/gun_modifiers.json", encoding="utf-8"))
lang |= {"combine.modifiers": "%s of %s modifiers fitted (open: %s)", "combine.modifier.in": "In the %s:"}
lang |= {"combine.modifier." + m["id"].split(":")[1]: m["text"][0].upper() + m["text"][1:] for m in G["modifiers"]}
lang |= {"combine.configuration.section.combine.client.toml": "Your view", "combine.configuration.section.combine.client.toml.title": "Combinations: your view",
         "combine.configuration.recoil": "Recoil", "combine.configuration.recoilThirdPerson": "Recoil in third person"}
assert not any("\u2014" in v for v in lang.values())
old = json.load(open(os.path.join(ROOT, "assets/combine/lang/en_us.json"), encoding="utf-8"))
lang |= {k: v for k, v in old.items() if k.startswith("subtitles.")}  # from combine/tools/attacks.py
save("assets/combine/lang/en_us", lang)

ids = lambda *kinds: ["combine:" + w["id"] for w in D["weapons"] if w["kind"] in kinds]
melee, bows, guns = ids("sword", "axe", "hammer", "spear", "scythe", "anchor"), ids("bow"), ids("gun")
worn = {"combine:" + w["id"] for w in D["weapons"] if w["durability"]}
tag = lambda t, v: save(f"data/{t.split(':')[0]}/tags/{t.split(':')[1]}", {"replace": False, "values": list(v)})
tag("minecraft:item/swords", melee)
tag("c:item/tools/melee_weapon", melee)
tag("c:item/tools/bow", bows)
tag("c:item/tools/ranged_weapon", bows + guns)
tag("minecraft:item/enchantable/bow", bows)
tag("minecraft:item/enchantable/sharp_weapon", guns)
tag("minecraft:item/enchantable/weapon", guns)
tag("minecraft:item/enchantable/durability", [i for i in bows + guns if i in worn])
tag("minecraft:item/enchantable/vanishing", guns)
tag("combine:item/weapons", melee + bows + guns)
tag("combine:item/accessories", ["combine:" + c["id"] for c in D["curios"]])
for s in sorted({c["slot"] for c in D["curios"]}): tag(f"curios:item/{s}", ["combine:" + c["id"] for c in D["curios"] if c["slot"] == s])
tag("minecraft:damage_type/no_knockback", ["combine:strike"])
print(len(lang), "names")
