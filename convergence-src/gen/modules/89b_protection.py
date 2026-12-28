"""Protection counts half, so that armor and not a book decides how much a player survives (EQUIPMENT-008).
Four pieces with Protection IV take 32% of a hit away instead of 64%. Fire, Blast and Projectile Protection keep their
values. Only together with ignoreEnchantmentCompatibility = false in create_enchantment_industry-server.toml: otherwise
all four kinds fit on one piece."""
REQUIRES = []
PER_LEVEL = 0.5  # the game's own value is 1.0; each point takes 4% off a hit


def build(g):
    g.file("data/minecraft/enchantment/protection.json", {
        "description": {"translate": "enchantment.minecraft.protection"}, "exclusive_set": "#minecraft:exclusive_set/armor",
        "supported_items": "#minecraft:enchantable/armor", "slots": ["armor"], "weight": 10, "max_level": 4, "anvil_cost": 1,
        "min_cost": {"base": 1, "per_level_above_first": 11}, "max_cost": {"base": 12, "per_level_above_first": 11},
        "effects": {"minecraft:damage_protection": [{
            "effect": {"type": "minecraft:add", "value": {"type": "minecraft:linear", "base": PER_LEVEL, "per_level_above_first": PER_LEVEL}},
            "requirements": {"condition": "minecraft:damage_source_properties", "predicate": {"tags": [{"id": "minecraft:bypasses_invulnerability", "expected": False}]}}}]}})
