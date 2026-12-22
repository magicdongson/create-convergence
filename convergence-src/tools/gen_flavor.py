import json,sys
E=lambda i,s,a=0,c=None: {k:v for k,v in {"id":"minecraft:"+i,"seconds":s,"amplifier":a,"chance":c}.items() if v is not None and not (k=="amplifier" and v==0)}
rules=[
 {"name":"Seafood","tags":["c:foods/raw_fish","c:foods/cooked_fish"],"keywords":["fish","salmon","cod","tuna","sushi","maki","nigiri","sashimi","seafood","shrimp","prawn","crab","lobster","squid","calamari","octopus","tentacle","clam","oyster","mussel","scallop","eel","caviar","roe","urchin","seaweed","kelp","guardian","elder","ray","shark","fishsticks"],"effects":[E("water_breathing",40)]},
 {"name":"Cooked seafood","requireKeywords":["cooked","grilled","fried","baked","roasted","soup","stew","roll","sushi","chowder","bisque","platter","rice"],"keywords":["fish","salmon","cod","tuna","shrimp","prawn","crab","lobster","squid","calamari","octopus","tentacle","clam","oyster","mussel","scallop","eel","seafood","guardian"],"tags":["c:foods/cooked_fish"],"effects":[E("dolphins_grace",15)]},
 {"name":"Spicy & fiery","keywords":["pepper","chili","chilli","spicy","hot","curry","jalapeno","habanero","salsa","blaze","magma","ember","ignitium","fire","flame","infernal","lava","cinder","inferno","scorch"],"effects":[E("fire_resistance",30)]},
 {"name":"Cold treats","keywords":["ice","icecream","frozen","snow","frost","mint","cold","chilled","popsicle","sorbet","gelato","frosty"],"effects":[E("fire_resistance",20),E("resistance",10)]},
 {"name":"Ender","keywords":["chorus","ender","void","purpur","shulker","popped"],"effects":[E("slow_falling",20)]},
 {"name":"Glowing","keywords":["glow","glowing","lumi","luminous","shine","glistering","carrot","carrots"],"effects":[E("night_vision",30)]},
 {"name":"Drinks","keywords":["tea","coffee","cocoa","espresso","latte","matcha","cider","lemonade","juice","smoothie","milkshake"],"effects":[E("speed",30),E("haste",30)]},
 {"name":"Sweets","tags":["c:foods/candy","c:foods/cookie","c:foods/pie"],"keywords":["honey","sugar","candy","cake","cookie","sweet","chocolate","pie","tart","muffin","donut","doughnut","pudding","jam","jelly","syrup","caramel","toffee","fudge","brownie","cupcake","pastry","cinnamon","waffle","pancake","crepe","sundae","cheesecake","macaron","eclair"],"effects":[E("haste",30)]},
 {"name":"Fruit","tags":["c:foods/fruit","c:foods/berry"],"keywords":["berry","berries","apple","cherry","peach","plum","pear","grape","melon","citrus","orange","lemon","lime","banana","mango","pineapple","fruit","kiwi","coconut","fig","apricot","pomegranate","persimmon","passionfruit","yucca","cactus"],"effects":[E("speed",20)]},
 {"name":"Hearty meat","keywords":["beef","steak","burger","hamburger","cheeseburger","mutton","lamb","venison","dino","saur","rib","ribs","meatball","meatballs","roast","jerky","brisket","barbecue","bbq","kebab","hoglin"],"effects":[E("strength",20)]},
 {"name":"Pork & eggs","keywords":["pork","porkchop","bacon","ham","sausage","egg","eggs","omelette","omelet","quiche","frittata"],"effects":[E("resistance",20)]},
 {"name":"Poultry","keywords":["chicken","poultry","turkey","duck","wing","wings","drumstick"],"effects":[E("slow_falling",15),E("jump_boost",15)]},
 {"name":"Warm meals","tags":["c:foods/soup"],"keywords":["soup","stew","broth","porridge","chowder","bisque","ramen","noodle","noodles","risotto","goulash","congee","gumbo","casserole"],"effects":[E("regeneration",8)]},
 {"name":"Garden","tags":["c:foods/vegetable"],"keywords":["salad","cabbage","lettuce","tomato","onion","beetroot","veggie","veggies","vegetable","greens","spinach","kale","leek","corn","pea","peas","bean","beans","potato","cucumber","eggplant","squash","pumpkin","radish","garlic","ginger","celery","broccoli","asparagus","mushroom","truffle","shroom","fungus"],"effects":[E("health_boost",60)]},
 {"name":"Breads & grains","tags":["c:foods/bread"],"keywords":["bread","sandwich","wrap","toast","bagel","bun","pizza","pasta","dumpling","rice","oat","oats","cereal","biscuit","cracker","pretzel","taco","burrito","tortilla","quesadilla","pita","loaf","baguette","croissant"],"effects":[E("absorption",30)]},
 {"name":"Dairy","keywords":["cheese","milk","yogurt","butter","cream","custard","curd"],"effects":[E("resistance",15)]},
 {"name":"Golden","tags":["c:foods/golden"],"keywords":["golden","gilded"],"effects":[E("luck",60),E("absorption",30)]},
]
cfg={"_help":["Flavor Buffs: foods give potion effects that fit their ingredients. Reload with /flavorbuffs reload.",
 "Rules are checked top to bottom; a food collects effects from every rule it matches until maxEffectsPerFood.",
 "A rule matches by 'items' (exact ids, which replace all other rules for that item), 'tags', or 'keywords' found in the item id",
 "(split at underscores; keywords of 4+ letters also match the start/end of a word, so 'fish' matches catfish). 'requireKeywords' must also be present.",
 "effects: id, seconds, amplifier (0 = level I), chance (0-1). scaleWithNutrition: bigger meals last longer (0.5x to maxDurationScale)."],
 "enabled":True,"showTooltips":True,"maxEffectsPerFood":2,"scaleWithNutrition":True,"maxDurationScale":2.0,
 "exclude":["minecraft:pufferfish","minecraft:rotten_flesh","minecraft:spider_eye","minecraft:poisonous_potato","minecraft:golden_apple","minecraft:enchanted_golden_apple","minecraft:suspicious_stew","minecraft:honey_bottle","minecraft:ominous_bottle"],
 "excludeKeywords":["rotten","poisonous","spoiled","rotting","moldy","toxic"],
 "rules":rules}
s=json.dumps(cfg,indent=2,ensure_ascii=False)
assert '"""' not in s and '\\' not in s
open(sys.argv[1],'w').write('package dev.convergence.flavorbuffs;\n\nfinal class Defaults {\n    static final String JSON = """\n'+s+'\n""";\n}\n')
json.dump(cfg,open(sys.argv[2],'w'))
print(len(rules),'rules')
