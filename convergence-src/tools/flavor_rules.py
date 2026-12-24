#!/usr/bin/env python3
"""The rules of Flavor Buffs: which food gives what. The one table for both places that hold them, the defaults in the mod
(flavorbuffs/res/flavorbuffs_rules.json, read by Spec.java) and the pack's config. Change it and run: python3 tools/flavor_rules.py

Read from top to bottom; a food takes effects until it has two. So a food's own character stands at the top, broad groups come
last and only count when nothing else did (none=True). FORMS add no effect: they say how a kind of food carries the flavor of
what is in it. That keeps the kitchen fair: a jam always holds the flavor of its fruit longer than the cheaper juice."""
import json, os, re

SRC = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
KC, KN, FD, LSO, ARS = "kaleidoscope_cookery:", "kaleidoscope_nether:", "farmersdelight:", "legendarysurvivaloverhaul:", "ars_nouveau:"
RULES = []


def r(name, words="", gives="", need="", tags="", items="", none=False, how="", time=0):
    parts = [name]
    for key, v in (("when", "none" if none else ""), ("keywords", words), ("tags", tags), ("require", need), ("items", items), ("effects", gives), ("how", how), ("time", f"{time:g}" if time else "")):
        if v: parts.append(key + "=" + ",".join(v.split()))
    RULES.append(" | ".join(parts))


# ---- exact foods
r("Golden apple juice", items=LSO + "golden_apple_juice", gives="absorption:60 regeneration:4:1", how="fixed")
r("Coffee", items="wildorchard:coffee", gives="speed:90 haste:90 flavorbuffs:quick_hands:90")
r("Espresso", items="wildorchard:espresso", gives="speed:60:1 haste:60:1 flavorbuffs:quick_hands:60:1")
r("Latte", items="wildorchard:latte", gives="speed:150 haste:150 flavorbuffs:quick_hands:150")
r("Mocha", items="wildorchard:mocha", gives="speed:90 haste:90 flavorbuffs:quick_hands:90 absorption:60")
r("Iced coffee", items="wildorchard:iced_coffee", gives=f"speed:90 haste:90 flavorbuffs:quick_hands:90 {LSO}heat_resistance:90")
for tea, kind, secs in (("sun_fern", "heat_resistance", "180:1"), ("ice_fern", "cold_resistance", "180:1"), ("golden_sun", "heat_immunity", "240"), ("golden_ice", "cold_immunity", "240"), ("twin_fern", "temperature_immunity", "180")):
    r(tea.replace("_", " ").capitalize() + " tea", items=f"wildorchard:{tea}_tea", gives=f"{LSO}{kind}:{secs}", how="fixed")
r("Arabic chai", items="wildorchard:iraqi_chai", gives=FD + "comfort:120 haste:60", how="fixed")
r("Coffee sweets", items="wildorchard:chocolate_coffee_beans wildorchard:tiramisu", gives="speed:60 haste:60 flavorbuffs:quick_hands:60")
r("Ender pearl candy", items=KC + "sweet_and_sour_ender_pearls", gives="slow_falling:20 speed:30")

# ---- forms: how a kind of food carries its flavor
r("Juice", "juice lemonade cider", how="longer")
r("Jam", "jam jelly marmalade", how="longer", time=1.5)
r("Pie", "pie tart", how="longer", time=1.25)
r("Dried", "dried", how="longer", time=1.25)

# ---- fruit: every one has a character of its own (fruit_sets() checks that no two are alike)
FRUIT = {
    "golden carrot": ("carrot", "golden", "night_vision:60 luck:45"),
    "golden root fruit": ("root", "golden", "luck:60 resistance:30"),
    "root fruit": ("root", "fruit", "resistance:20 night_vision:30"),
    "gildfruit": ("gildfruit", "", "luck:45 slow_falling:20"),
    "golden apple": ("golden", "apple", "absorption:45 regeneration:6"),
    "honeyed apple": ("honeyed", "apple", "regeneration:6 health_boost:45"),
    "black apple": ("black stalagnate", "apple", "fire_resistance:30 strength:20"),
    "eden apple": ("eden", "apple", "regeneration:6 resistance:20"),
    "apple": ("apple", "", "regeneration:7"),
    "pear": ("pear", "", KC + "vigor:60"),
    "plum": ("plum", "", "health_boost:60"),
    "cherry": ("cherry cherries", "", "speed:40"),
    "orange": ("orange", "", "absorption:45"),
    "lemon": ("lemon citrus", "", LSO + "heat_resistance:40"),
    "coconut": ("coconut", "", "water_breathing:40"),
    "olive": ("olive olives", "", FD + "comfort:60"),
    "glistering melon": ("glistering", "", "regeneration:7 luck:45"),
    "melon": ("melon", "", "haste:30"),
    "chorus": ("chorus", "", "slow_falling:30"),
    "cactus": ("cactus", "", "fire_resistance:35"),
    "sweet berries": ("sweet", "berry berries", "jump_boost:40"),
    "glow berries": ("glow", "berry berries", f"night_vision:45 {KN}glowing_buff:30"),
    "shadow berry": ("shadow", "berry berries", "invisibility:12"),
    "blossom berry": ("blossom", "berry berries", "luck:60"),
    "cloudberry": ("cloudberry", "", "slow_falling:20 jump_boost:20"),
    "goodberry": ("goodberry", "", "regeneration:6 speed:30"),
    "source berry": ("source sourceberry", "", ARS + "magic_find:45"),
    "mendosteen": ("mendosteen", "", f"regeneration:5 {KC}vigor:40"),
    "bastion": ("bastion", "", "resistance:20 absorption:30"),
    "bombegranate": ("bombegrante bombegranate", "", "strength:15 speed:20"),
    "frostaya": ("frostaya", "", KC + "tundra_strider:60"),
    "crimson fruit": ("crimson", "fruit", "strength:20"),
    "warped fruit": ("warped", "fruit", "resistance:25"),
}
for name, (words, need, gives) in FRUIT.items(): r(name.capitalize(), words, gives, need)

# ---- water
r("Salmon", "salmon", "water_breathing:30 jump_boost:20")
r("Shellfish", "crab lobster clam oyster oysters mussel scallop shrimp prawn", "water_breathing:30 resistance:20")
r("Many arms", "squid calamari octopus tentacle tentacles", "water_breathing:30 haste:15")
r("Guardian", "guardian leviathan", "water_breathing:40 strength:15")
r("Hunters of the sea", "shark piranha lionfish eel", "water_breathing:30 strength:15")
r("Anglerfish", "anglerfish", "water_breathing:30 night_vision:30")
r("Seafood", "fish cod tuna sushi maki nigiri sashimi seafood caviar roe urchin seaweed kelp seagrass elder ray fishsticks", "water_breathing:40", tags="c:foods/raw_fish c:foods/cooked_fish")
r("Cooked seafood", "fish cod tuna seafood", "dolphins_grace:15", need="cooked grilled fried baked roasted soup stew roll sushi chowder bisque platter rice", tags="c:foods/cooked_fish")

# ---- heat, cold, magic
r("Spicy & fiery", "pepper peppers chili chilli spicy hot curry jalapeno habanero salsa blaze magma ember ignitium fire flame infernal lava cinder inferno scorch", "fire_resistance:30")
r("Cold treats", "ice icecream frozen snow snowy frost frosted mint cold chilled popsicle sorbet gelato frosty", LSO + "heat_resistance:40")
r("Shulker", "shulker", "slow_falling:15 resistance:15")
r("Ender", "ender void purpur popped", "slow_falling:20")
r("Glowing", "glow glowing lumi luminous shine carrot carrots", "night_vision:40")

# ---- meat
r("Hoglin", "hoglin", "strength:20 fire_resistance:20")
r("Strider", "strider striderloaf", "fire_resistance:40")
r("Dragon", "dragon dragonskin", "strength:25 fire_resistance:25")
r("Giants of old", "dino saur mammoth", "strength:15 resistance:20")
r("Ghast", "ghast ghasta", "slow_falling:20 strength:12")
r("Sheep", "mutton lamb", LSO + "cold_resistance:40 strength:12")
r("Game", "venison bushmeat", "speed:30 strength:12")
r("Beef", "beef steak burger hamburger cheeseburger meatball meatballs", "strength:25")
r("Ribs & barbecue", "rib ribs roast jerky brisket barbecue bbq kebab kabob", "strength:20")
r("Pork", "pork porkchop bacon ham sausage", "resistance:25")
r("Duck", "duck", "slow_falling:12 water_breathing:20")
r("Wings", "wing wings drumstick", "jump_boost:30")
r("Poultry", "chicken poultry turkey", "slow_falling:20")
r("Eggs", "egg eggs omelette omelet quiche frittata", "absorption:25")
r("Rabbit", "rabbit", "jump_boost:40")

# ---- garden: a named vegetable before the bowl it is in
r("Beetroot", "beetroot", ARS + "recovery:45")
r("Pumpkin", "pumpkin squash", LSO + "cold_resistance:40")
r("Mushrooms", "mushroom truffle shroom fungus", "regeneration:6")
r("Potato", "potato potatoes", "resistance:20")
r("Tomato", "tomato tomatoes", "speed:25")
r("Onion & garlic", "onion garlic leek", KC + "sulfur:120")
r("Corn", "corn", KC + "vigor:45")
r("Beans", "bean beans pea peas", FD + "comfort:45")
r("Cucumber", "cucumber celery", LSO + "heat_resistance:30")
r("Radish", "radish turnip ginger", "haste:20")
r("Tofu", "tofu douzhi", FD + "comfort:45")
r("Hearts", "heart hearts brain", "health_boost:45")
r("Creepers & crawlers", "caterpillar lizard snake", "speed:20 jump_boost:20")
r("Wine", "wine tequila", "strength:15 resistance:15")
r("Warm meals", "soup stew broth porridge chowder bisque ramen risotto goulash congee gumbo casserole", "regeneration:8", tags="c:foods/soup")
r("Garden", "salad cabbage lettuce veggie veggies vegetable vegetables greens spinach kale eggplant broccoli asparagus", "health_boost:60", tags="c:foods/vegetable")

# ---- grain, dairy, sweets
r("Rice", "rice", KC + "vigor:40")
r("Noodles", "noodle noodles pasta spaghetti lasagna", FD + "comfort:45")
r("Breads", "bread sandwich wrap toast toasts bagel bun pizza dumpling dumplings oat oats cereal biscuit cracker pretzel taco burrito tortilla quesadilla pita loaf baguette croissant", "absorption:30", tags="c:foods/bread")
r("Honey", "honey", "regeneration:5 speed:15")
r("Chocolate", "chocolate cocoa brownie", "speed:30 health_boost:30")
r("Dairy", "cheese cheesecake milk milkshake yogurt butter cream custard curd", "resistance:15")
r("Golden", "golden gilded", "luck:60 absorption:30", tags="c:foods/golden")

# ---- only for what has no character yet
r("Sugar rush", "candy sugar caramel toffee fudge syrup sweet", "speed:20 jump_boost:20", none=True, tags="c:foods/candy")
r("Bakery", "cake cookie pie tart muffin donut doughnut pudding cinnamon waffle pancake crepe sundae macaron eclair mooncake cupcake pastry jam jelly", "haste:25", none=True, tags="c:foods/cookie c:foods/pie")
r("Tea & drinks", "tea coffee matcha smoothie juice cider beer", "haste:30", none=True)
r("Mixed fruit", "berry berries fruit grape peach lime banana mango pineapple kiwi fig apricot pomegranate persimmon passionfruit yucca", "speed:30 health_boost:30", none=True, tags="c:foods/fruit c:foods/berry")
r("More seafood", "fugu croaker hippocamtus pickle takoyaki coral", "water_breathing:30", none=True)
r("More meat", "meat meats morsel offal loin nugget cloggger hotdog monstrosity berserker koboleton sucker friedsucker skewer piglin", "strength:15", none=True)
r("More greens", "sauerkraut wart root", "health_boost:45", none=True)
r("More buns", "mantou qingtuan baozi samsa mozhao paofu roujiamo zongzi wonton", "absorption:30", none=True)
r("Anything else", "*", "regeneration:5", none=True)


def fruit_sets():
    seen = {}
    for name, (_, _, gives) in FRUIT.items():
        s = frozenset(g.rsplit(":", 1)[0] for g in gives.split())
        assert s not in seen, f"{name} is like {seen[s]}: {set(s)}"
        seen[s] = name


def main():
    fruit_sets()
    json.dump(RULES, open(os.path.join(SRC, "flavorbuffs", "res", "flavorbuffs_rules.json"), "w", newline="\n"), indent=1)
    toml = os.path.join(os.path.dirname(SRC), "minecraft", "config", "flavorbuffs-common.toml")
    old = open(toml, encoding="utf-8", newline="").read()
    line = "\trules = [" + ", ".join(json.dumps(x) for x in RULES) + "]"
    new, n = re.subn(r"(?m)^\trules = \[.*\]", lambda _: line, old)
    assert n == 1, "no rules line in " + toml
    open(toml, "w", encoding="utf-8", newline="").write(new)
    print(len(RULES), "rules")


if __name__ == "__main__": main()
