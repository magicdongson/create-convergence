package dev.convergence.flavorbuffs;

import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.List;

/** In-game editable config (Mods > Flavor Buffs > Config, or config/flavorbuffs-common.toml). */
final class Spec {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue ENABLED, TOOLTIPS, SCALE, DEPTH, SOURCE, OVEREATING;
    static final ModConfigSpec.DoubleValue MAX_SCALE;
    static final ModConfigSpec.IntValue MAX_EFFECTS;
    static final ModConfigSpec.ConfigValue<List<? extends String>> EXCLUDE, EXCLUDE_KEYWORDS, RULES;

    static {
        var b = new ModConfigSpec.Builder();
        b.comment("Flavor Buffs: foods give potion effects that fit their ingredients.").push("general");
        ENABLED = b.comment("Master switch.").define("enabled", true);
        TOOLTIPS = b.comment("Show the effects in food tooltips.").define("showTooltips", true);
        MAX_EFFECTS = b.comment("Most effects one food can give.").defineInRange("maxEffectsPerFood", 2, 1, 8);
        SCALE = b.comment("Bigger meals last longer (0.5x for a snack, up to maxDurationScale).").define("scaleWithNutrition", true);
        MAX_SCALE = b.defineInRange("maxDurationScale", 2.0, 0.5, 10.0);
        DEPTH = b.comment("Scale effects by processing depth (every different thing made on the way: slicing, milling, cooking, mixing): raw x0.75 time; 1 step base;",
                "2-3 steps longer OR stronger (fixed per food); 4+ steps both.").define("depthScaling", true);
        SOURCE = b.comment("Scale meat foods by the mob they come from (spawn rarity, health; bosses on top):",
                "uncommon x1.25 time, rare beast x1.5 and +1 level, boss x2 and +2 levels.").define("sourceScaling", true);
        OVEREATING = b.comment("Eat with a full hunger bar too. You are then 10% slower and nauseous for 5 seconds per drumstick over the limit.").define("overeating", true);
        b.pop().push("rules");
        EXCLUDE = b.comment("Foods that never get flavor effects.").defineListAllowEmpty("exclude", List.of(
                    "minecraft:pufferfish",
                    "minecraft:rotten_flesh",
                    "minecraft:spider_eye",
                    "minecraft:poisonous_potato",
                    "minecraft:golden_apple",
                    "minecraft:enchanted_golden_apple",
                    // these keep the effects of the apple itself
                    "wildorchard:golden_apple_slice",
                    "wildorchard:golden_apple_jam",
                    "wildorchard:dried_golden_apple",
                    "wildorchard:enchanted_golden_apple_slice",
                    "wildorchard:enchanted_golden_apple_jam",
                    "wildorchard:enchanted_golden_apple_juice",
                    "wildorchard:dried_enchanted_golden_apple",
                    "wildorchard:golden_fruit_salad",
                    "minecraft:suspicious_stew",
                    "minecraft:ominous_bottle"
        ), () -> "minecraft:apple", o -> o instanceof String);
        EXCLUDE_KEYWORDS = b.comment("Foods whose id contains one of these words are skipped.").defineListAllowEmpty("excludeKeywords", List.of(
                    "rotten",
                    "poisonous",
                    "spoiled",
                    "rotting",
                    "moldy",
                    "toxic",
                    "dog"
        ), () -> "rotten", o -> o instanceof String);
        RULES = b.comment(
                "One rule per line: 'Name | keywords=a,b | tags=c:foods/x | require=a,b | items=mod:id | effects=effect:seconds[:amplifier[:chance]]'.",
                "Checked top to bottom; a food collects effects from every rule it matches up to maxEffectsPerFood.",
                "keywords match words in the item id (4+ letter keywords also match the start/end of a word: 'fish' -> catfish).",
                "require = at least one of these words must also be present. items = exact ids; these replace all other rules for that item.",
                "when=none: only for foods no rule above has an effect for. keywords=* fits every food.",
                "Effects without a namespace are minecraft: (water_breathing:40 = Water Breathing I for 40 s).")
                .defineListAllowEmpty("rules", List.of(
                    "Seafood | keywords=fish,salmon,cod,tuna,sushi,maki,nigiri,sashimi,seafood,shrimp,prawn,crab,lobster,squid,calamari,octopus,tentacle,clam,oyster,mussel,scallop,eel,caviar,roe,urchin,seaweed,kelp,guardian,elder,ray,shark,fishsticks | tags=c:foods/raw_fish,c:foods/cooked_fish | effects=water_breathing:40",
                    "Cooked seafood | keywords=fish,salmon,cod,tuna,shrimp,prawn,crab,lobster,squid,calamari,octopus,tentacle,clam,oyster,mussel,scallop,eel,seafood,guardian | tags=c:foods/cooked_fish | require=cooked,grilled,fried,baked,roasted,soup,stew,roll,sushi,chowder,bisque,platter,rice | effects=dolphins_grace:15",
                    "Spicy & fiery | keywords=pepper,chili,chilli,spicy,hot,curry,jalapeno,habanero,salsa,blaze,magma,ember,ignitium,fire,flame,infernal,lava,cinder,inferno,scorch | effects=fire_resistance:30",
                    "Cold treats | keywords=ice,icecream,frozen,snow,frost,mint,cold,chilled,popsicle,sorbet,gelato,frosty | effects=fire_resistance:20,resistance:10",
                    "Ender | keywords=chorus,ender,void,purpur,shulker,popped | effects=slow_falling:20",
                    "Glowing | keywords=glow,glowing,lumi,luminous,shine,glistering,carrot,carrots | effects=night_vision:30",
                    "Drinks | keywords=tea,coffee,cocoa,espresso,latte,matcha,cider,lemonade,juice,smoothie,milkshake | effects=speed:30,haste:30",
                    "Sweets | keywords=honey,sugar,candy,cake,cookie,sweet,chocolate,pie,tart,muffin,donut,doughnut,pudding,jam,jelly,syrup,caramel,toffee,fudge,brownie,cupcake,pastry,cinnamon,waffle,pancake,crepe,sundae,cheesecake,macaron,eclair | tags=c:foods/candy,c:foods/cookie,c:foods/pie | effects=haste:30",
                    "Fruit | keywords=berry,berries,apple,cherry,peach,plum,pear,grape,melon,citrus,orange,lemon,lime,banana,mango,pineapple,fruit,kiwi,coconut,fig,apricot,pomegranate,persimmon,passionfruit,yucca,cactus | tags=c:foods/fruit,c:foods/berry | effects=speed:20",
                    "Hearty meat | keywords=beef,steak,burger,hamburger,cheeseburger,mutton,lamb,venison,dino,saur,rib,ribs,meatball,meatballs,roast,jerky,brisket,barbecue,bbq,kebab,hoglin | effects=strength:20",
                    "Pork & eggs | keywords=pork,porkchop,bacon,ham,sausage,egg,eggs,omelette,omelet,quiche,frittata | effects=resistance:20",
                    "Poultry | keywords=chicken,poultry,turkey,duck,wing,wings,drumstick | effects=slow_falling:15,jump_boost:15",
                    "Warm meals | keywords=soup,stew,broth,porridge,chowder,bisque,ramen,noodle,noodles,risotto,goulash,congee,gumbo,casserole | tags=c:foods/soup | effects=regeneration:8",
                    "Garden | keywords=salad,cabbage,lettuce,tomato,onion,beetroot,veggie,veggies,vegetable,greens,spinach,kale,leek,corn,pea,peas,bean,beans,potato,cucumber,eggplant,squash,pumpkin,radish,garlic,ginger,celery,broccoli,asparagus,mushroom,truffle,shroom,fungus | tags=c:foods/vegetable | effects=health_boost:60",
                    "Breads & grains | keywords=bread,sandwich,wrap,toast,bagel,bun,pizza,pasta,dumpling,rice,oat,oats,cereal,biscuit,cracker,pretzel,taco,burrito,tortilla,quesadilla,pita,loaf,baguette,croissant | tags=c:foods/bread | effects=absorption:30",
                    "Dairy | keywords=cheese,milk,yogurt,butter,cream,custard,curd | effects=resistance:15",
                    "Golden | keywords=golden,gilded | tags=c:foods/golden | effects=luck:60,absorption:30",
                    "Coffee | items=wildorchard:coffee | effects=speed:90,haste:90,flavorbuffs:quick_hands:90",
                    "Espresso | items=wildorchard:espresso | effects=speed:60:1,haste:60:1,flavorbuffs:quick_hands:60:1",
                    "Latte | items=wildorchard:latte | effects=speed:150,haste:150,flavorbuffs:quick_hands:150",
                    "Mocha | items=wildorchard:mocha | effects=speed:90,haste:90,flavorbuffs:quick_hands:90,absorption:60",
                    "Iced coffee | items=wildorchard:iced_coffee | effects=speed:90,haste:90,flavorbuffs:quick_hands:90,legendarysurvivaloverhaul:heat_resistance:90",
                    "Coffee sweets | items=wildorchard:chocolate_coffee_beans,wildorchard:tiramisu | effects=speed:60,haste:60,flavorbuffs:quick_hands:60",
                    "Golden apple juice | items=legendarysurvivaloverhaul:golden_apple_juice | effects=absorption:120,regeneration:10:1",
                    "Golden carrot juice | items=legendarysurvivaloverhaul:golden_carrot_juice | effects=night_vision:180,luck:60",
                    "Glistering melon juice | items=legendarysurvivaloverhaul:glistering_melon_juice | effects=regeneration:15,luck:60",
                    "Glow berry juice | items=legendarysurvivaloverhaul:glow_berries_juice | effects=night_vision:60,haste:30",
                    "Chorus juice | items=legendarysurvivaloverhaul:chorus_fruit_juice | effects=slow_falling:45,speed:30",
                    "Cactus juice | items=legendarysurvivaloverhaul:cactus_juice | effects=fire_resistance:45,speed:30",
                    "Rabbit | when=none | keywords=rabbit | effects=jump_boost:30",
                    "More seafood | when=none | keywords=fugu,croaker,hippocamtus,pickle,takoyaki,coral | effects=water_breathing:30",
                    "More meat | when=none | keywords=meat,meats,morsel,offal,loin,strider,dragon,nugget,kabob,ribs,cloggger,hotdog,ghasta,monstrosity,berserker,koboleton,sucker,friedsucker,skewer,piglin | effects=strength:15",
                    "More greens | when=none | keywords=olives,turnip,sauerkraut,wart,root | effects=health_boost:45",
                    "More buns | when=none | keywords=mantou,qingtuan | effects=absorption:30",
                    "Anything else | when=none | keywords=* | effects=regeneration:5"
        ), () -> "New rule | keywords=example | effects=speed:20", o -> o instanceof String s && s.contains("effects="));
        b.pop();
        SPEC = b.build();
    }
}
