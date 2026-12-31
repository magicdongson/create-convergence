# Mobs: map, messages, fire, bears, lantern

Part "mobs" of `BRIEF-4.md`, sections 26, 27, 29, 30, 31, 36, 37. Decisions: MOBS-001 to 012 in `decisions/v6-mobs.md`.

## Who owns what
| What | Owner |
|---|---|
| The map and the dots on it | Diorama |
| Frames for bosses and minibosses, faces for mobs without one, the message | `heralds` (ours) |
| Who counts | tags `heralds:bosses`, `heralds:minibosses`, `heralds:off_the_map`, and the elites of World Tiers |
| Mob fire, light of a lantern on the belt | `worldrules` (ours) |
| The lantern on the belt and how it hangs | Immersive Lanterns with TxniLib, unchanged, not in this repository |
| Bear armor | `beararmor` (ours) |

## Map (26)
428 mobs were looked at. 332 had an icon or a face already. Of the 96 bare dots, 86 now have a portrait.
These keep a dot because their drawing shows nothing when they stand still: Thaumaturge's wisp, taint swarm and both cultist portals, Iron's firefly swarm, Undead Revamp's axestrom, crackleball, coppertar, propball_1 and invisilehcery.
A portrait costs about 5 ms on average, once for each kind in a session; the longest took 50 ms, for loading a texture.

## Messages (27)
| | Boss | Miniboss |
|---|---|---|
| Told of within | 192 blocks | 128 blocks |
| One that waits in a ruin | 40 blocks | 28 blocks |
| On the screen | 8 s, wide plate | 6 s, small plate |

Server: `config/heralds-common.toml` (`moreBosses`, `moreMinibosses`, `never`, ranges). Client: `config/heralds-client.toml`.
Silent: ordinary mobs, commands, spawn eggs, summons, other dimensions, a second telling.

## Mob fire (29)
`mob_fire.mobsIgniteBlocks = false` in `worldrules-common.toml`. A mob, or what it shot or made, cannot place a fire block. The mob rule for griefing is not touched.
Unchanged: burning creatures, fire damage, flint and steel, dispensers, lightning, lava, spread.

## Bear armor (30)
| Tier | Armor | Toughness | Knockback resistance | Durability | Made from | Mended with |
|---|---|---|---|---|---|---|
| Hide | 4 | 0 | 0 | 160 | 2 bear fur, 4 leather | leather, fur |
| Iron | 7 | 0 | 0 | 320 | 5 iron plates around Hide | iron plate |
| Steel | 10 | 1 | 0 | 560 | 4 steel ingots around Iron, at the forge | steel plate |
| Netherite | 13 | 3 | 0.1 | 900 | smithing: upgrade template, Steel, netherite ingot | netherite ingot |

For the bear and the black bear of Naturalist, tamed, grown and one's own. A blow wears it by a quarter of its damage.
Right click: put on or swap (the old one comes back). Material on the bear: mends a quarter. Shears: takes it off. Death: it drops.

## Lantern (31)
Goes into the belt slot the pack already has; there is still one. It shares that slot with belts, so light costs a belt.
The light is drawn on the client only. The server's light stays 0, so monsters spawn as before and torches keep their use.
