# Claws, bleeding, Blood Gold Spear, Sporecaster, retired guns

`BRIEF-4.md` sections 5 (Sporecaster), 6, 7, 11, 14, 36, 37. Decisions: `decisions/v6-blades.md`. Test: `nexustest` area `Blades`, `--part look,spear,claws,swings,guns`.

## Claws and bleeding
Numbers: `CLAWS` in `classes/data.py`. "A second" was measured with the attack key held for ten seconds on a husk without armor; chance plays a part in it.

| Claw | Age | Damage | Bleeding chance | Lasts | Highest strength | More against a bleeding foe | Blows a second | Damage a second | Bleeding a second |
|---|---|---|---|---|---|---|---|---|---|
| Theri Claws, gold | I | 3 | 10% | 4 s | I | 8% | 1.30 | 3.1 | 0.4 |
| Theri Claws, copper | I | 4 | 12% | 4 s | I | 8% | 1.45 | 4.5 | 0.2 |
| Theri Claws, iron | I | 5 | 15% | 4 s | II | 10% | 1.45 | 5.8 | 0.4 |
| Theri Claws, diamond | II | 6 | 20% | 5 s | II | 12% | 1.45 | 7.0 | 0.3 |
| Theri Claws, netherite | III | 7 | 25% | 5 s | III | 15% | 1.45 | 8.4 | 0.7 |
| Tidal Claws | VI | 11 | 30% | 6 s | IV | 18% | 3.00 with its tentacles | 22.2 with its tentacles | 1.3 |

- Bleeding takes 0.5 health a second for each strength, through armor. Each new wound adds one strength up to the claw's limit and starts the time again.
- The chance is for a full blow; a weaker one wounds in proportion. The Theri Claws' second blow in a swing is such a one.
- The bonus is multiplied in once for each blow, before armor. The bleeding itself, tentacles, hook, thorns and other weapons get none.
- The kill counts for the player who caused the bleeding.
- Marrowmaw and Worldbreaker give Bleeding I for 6 seconds with their mark. The Possessed Paladin and the Golden Halbert gave it before, without effect; now it hurts.
- Cannot bleed, by their own rules: Wither, Ender Dragon, Possessed Paladin, Ender Golem, Ignis, Leviathan, Netherite Monstrosity.

## Blood Gold Spear
Hold use for half a second and let go: 13 damage, one wear, then it sticks or lies there until somebody picks it up. Loyalty brings it back. Stabbing is unchanged.

## Retired guns
Musket, Big Iron, Scattergun, and Musket Balls, Diamond Bullets, AP Rounds.

| Was in | Now |
|---|---|
| Bastion chests (`throwback:chests/bastion_additions`), Musket | Clockwork Rifle, same weight |
| Jungle chests (`throwback:chests/jungle_chest`), Scattergun | Blunderbuss, same weight |
| Wandering trader, Big Iron for 48 emeralds | Six Shooter, same price, once |
| Recipes of the three bullets, by hand and in the press | none; Iron's Artifice bullets have theirs |
| Creative tabs, EMI | hidden (`gen/hidden_items.json`) |
| Tag `classes:own_ranged`, choice of ammunition, the name "Bastion Musket" | removed |
| Players' and chests' old ones | stay; using one turns it into its successor, enchantments come back as a book |

No quest, no mob and no other recipe named them.

## How the combat mods meet
- **Better Combat** swings the claws' mod-own blows through `Player.attack`, so chance and bonus see each blow once.
- **Fight Club** throws; its flat-picture turns are corrected for the solid spear in `throwbackfit`.
- **Iron's Artifice, Create: Gunsmithing**: shots are no melee blows, so they neither wound nor get the bonus.
- **World Rules** (`Blame`) gives kills by bleeding to the player.
- `worldrules` needs TreeChop to start but does not say so in its `neoforge.mods.toml`. The pack has it.

## Open
- First person, aiming: the Blood Gold Spear points ahead now, seen in a picture next to the vanilla trident. The cause was not Punchy, as this list said before: Fight Club draws the throwing main hand itself (`punchy_special_poses = true` in its config) and turns every spear like a flat picture, while ours is a solid model. The offhand cannot aim it: Better Combat empties the offhand while a two-handed weapon is in either hand.
- The 28 recipe entries for merged Throwback things that `TbRules` found are 14 recipes, and all are gone (BLADES-010). `static_check --only loops,conflicts` passes; not yet seen in the game.
- Two players (`BladesTwo`, one game hosting and a second one joined): the spear is seen aimed and in flight, hits a monster and a player once for 13 in the thrower's name, and stays exactly one when both step on it at once or the thrower leaves. Loyalty brings it back to its thrower.
- Armor and accessories (`Blades`, part `gear`): with 12 of the 17 class armor sets the netherite Theri claw, the Tidal Claws and the Blood Gold Spear do exactly their damage times the set's bonus, once; fighter sets raise the stab and not the throw, ranger sets the throw and not the stab. The claws' bonus against a bleeding foe comes on top once. 381 items that fit an accessory slot, worn one at a time with the netherite Theri claw: none counts its attack damage twice.
- Not measured: the bronze, steel, constantan, brass and cloth sets (their mods were not in the small run), several accessories at once, accessories with the thrown spear, critical strikes from accessories.
- Not tested: a dedicated server, the whole pack with shaders.
- `mod_links.json` still lists `throwback:ap_rounds` and `throwback:diamond_bullets` as links to Create.
