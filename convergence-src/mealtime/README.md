# Mealtime

First person eating animations for every food and drink. Client only, off by default.

**Switch:** Options > Accessibility > Eating Animations, or Mods > Mealtime > Config, or a key (Controls > Miscellaneous, no key set). It is kept in `config/mealtime-client.toml`. While it is off nothing is drawn and no event is changed.

**Where it comes from:** the idea, and the animations of 25 Kaleidoscope dishes, are from [Kaleidoscope: ImmersiveEating](https://github.com/MemoryToame/ImmersiveEating) by XianYue and the Immersive_Eating Team. The code here is GPL-3.0-only (`res/LICENSE`). The art under `res/assets/food` is CC BY-NC-ND 4.0 (`res/LICENSE-ASSETS`): keep it unchanged, name the authors, no commercial use. `res/NOTICE` says which files come from where.

**How a food gets its animation** (`Kind.java`): from its use animation, what is left over (bowl, bottle, stick), the words in its id, how much of its picture is filled, and how fast it is eaten. A new food needs no entry.

| Kind | Looks like |
|---|---|
| BITE | held in one or two hands, bites disappear from it |
| NIBBLE | small things, one after the other |
| SKEWER | eaten along the stick |
| SPOON, FORK, CHOPSTICKS | the dish in one hand, the tool in the other |
| SIP, GULP | a cup or bowl in both hands, a bottle in one |

**Files:** `Mealtime` switch and events, `Meal` poses, `Kind` rules, `Food` the picture as small blocks with bites taken out, `DishRenderer` and `DishArms` the authors' animations (GeckoLib, optional), `Station` stays out of the way while a Hands-On Delight station is open.

**Other mods:** the game alone decides when a meal is eaten, so eating takes as long as before. Punchy leaves the hands alone while a meal is on screen (its own API). Dishes placed as blocks are not animated.

**Test:** `run.py NAME QuestsMeals --jar convergence-src/mealtime/mealtime.jar`.
