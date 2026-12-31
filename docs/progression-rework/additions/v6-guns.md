# Combined guns: modifiers, recoil, voices, and rockets that go off (brief 4, sections 5, 8, 9, 10, 14, 36, 37)

Choices and reasons: `decisions/v6-guns.md`. Test: `nexustest` class `Guns`, parts `views`, `rockets`, `numbers`, `fit`, `effects`, `carry`, `recoil`, and `dedicated` beside a server.

## Pyre Sovereign
Model `combine:item/pyre_sovereign`: 414 faces, none with a missing picture; no pack in the resource pack folder replaces anything of `combine`. Seen in first and third person, dropped, in a frame, in the inventory and with its waves and meteors: nothing is missing. There was nothing to repair.

## Rockets
The weapon is `cgs:launcher` (Create: Gunsmithing) on the library `ntgl`. The library tells clients about a blast with `KEEP`, because the server breaks the blocks. Its `finalizeExplosion` takes `KEEP` for "too weak for the big explosion", so a rocket of radius 4 showed one `EXPLOSION` particle. Players further than 64 blocks away were told nothing. `NtglBlastMixin` goes by the radius (from 2 on) and adds flames, embers and smoke; `NtglBlastRangeMixin` tells players within 192 blocks. It also covers every grenade of that library.
The launcher's item model names a particle picture `launcher` that does not exist (one line in every log). `assets/minecraft/atlases/blocks.json` in `combine` points that name at the picture of the Auto Launcher.
Frames with explosion pictures for three rockets at a stone wall 7 blocks away: 32 before, 1827 after, both with the short mod list (runs base and guns1). The first whole-pack run (gunsall) gave 0, because no rocket left the launcher; the reason follows. After that fix the whole pack with Eclipse, Iris, Voxy and Roxy (run rocketall2) gives 1697 there and 629 to 1850 at all walls and distances up to 90 blocks.

### No rocket in the whole pack
The library writes its ordered lists (fire modes, ammunition, fuel) as tags with the keys 0, 1, 2 and reads them back in the order of the tag's map. Lithium replaces that map, and the order turns around. A new launcher then starts in `ntgl:multi` instead of `ntgl:semi` and fires its whole magazine at once; with an empty magazine in creative it fires min(4, 0) = nothing, which is what the test saw. Nothing cancels the shot. `NtglOrderMixin` reads the keys in number order. Guns whose mode a player has already switched keep it.

## Modifiers
Press the modifier key of Iron's Artifice (`key.irons_artifice.open_modifier_menu`, Alt + X in this pack) with the gun in hand. The gun's text and the text of every modifier say what works.
Numbers are worked out by `tools/gun_table.py` for one foe, with every shot a hit: damage a second while firing / with the cooling pause.

| Gun | Slots | Bare: firing / with cooling | Strongest set | firing / with cooling |
|---|---|---|---|---|
| Fusillade | 3 | 25.7 / 16.5 | overcharged_powder, enchanted_bullet, shotgun_spread_barrel | 34.6 / 23.3 |
| Doomspeaker | 4 | 36.9 / 26.9 | overcharged_powder, hair_trigger, gatling_drum, gun_oil | 47.0 / 37.5 |
| Horizon | 5 | 49.3 / 39.5 | overcharged_powder, hair_trigger, gatling_drum, gun_oil | 62.5 / 53.5 |

| Modifier | Group | Fusillade | Doomspeaker | Horizon | What it does there |
|---|---|---|---|---|---|
| irons_artifice:overcharged_powder_modifier | powder | 19.0 | 30.9 | 45.4 | +15% damage, faster shots, more recoil |
| irons_artifice:seeking_powder_modifier | powder | 16.5 | 26.9 |  | shots turn after foes |
| irons_artifice:blackpowder_charge_modifier | powder |  | 26.9 | 39.5 | every fifth shot explodes and hurts foes around it |
| irons_artifice:steel_core_modifier | core | 16.5 | 26.9 | 39.5 | shots pass through one more foe |
| irons_artifice:lead_core_modifier | core | 16.5 | 26.9 | 39.5 | every fourth shot pushes the foe back |
| irons_artifice:voltaic_core_modifier | core | 16.5 | 26.9 | 39.5 | every fifth shot jumps to two more foes for half its damage |
| irons_artifice:singularity_charge_modifier | core |  | 26.9 | 39.5 | every eighth shot pulls the foes within 4 blocks together |
| irons_artifice:incendiary_tip_modifier | tip | 16.5 | 26.9 | 39.5 | every fourth shot sets the foe on fire |
| irons_artifice:frozen_jacket_modifier | tip | 16.5 | 26.9 | 39.5 | every sixth shot chills and slows the foe |
| irons_artifice:venom_capsule_modifier | tip | 16.5 | 26.9 | 39.5 | every sixth shot poisons the foe |
| irons_artifice:trick_bullet_modifier | tip | 16.5 | 26.9 |  | shots bounce off walls once |
| irons_artifice:hair_trigger_modifier | trigger | 18.4 | 30.5 | 45.4 | 20% faster fire |
| irons_artifice:mechanical_accelerator_modifier | trigger | 17.8 | 30.2 | 46.0 | fires faster the longer you hold, up to 30% after 5 seconds |
| cgs:launcher_auto | trigger |  | 27.5 |  | a rocket every seventh shot instead of every tenth |
| irons_artifice:gas_vent_modifier | feed | 18.3 | 27.6 | 39.5 | 20% more shots before it is hot, less recoil |
| cgs:shotgun_drum | feed | 18.5 |  |  | 40% more shots before it is hot |
| cgs:gatling_drum | feed |  | 28.7 | 40.9 | 40% more shots before it is hot |
| irons_artifice:gun_oil_modifier | oil | 17.8 | 28.4 | 41.1 | cools 20% faster when it was too hot |
| irons_artifice:enchanted_bullet_modifier | oil | 18.2 | 27.3 | 39.5 | every eighth shot makes no heat |
| irons_artifice:buffer_spring_modifier | stock | 16.5 | 26.9 | 39.5 | 60% less recoil |
| cgs:stock | stock | 16.5 | 26.9 | 39.5 | 40% less recoil, straighter shots |
| irons_artifice:scope_attachment_modifier | sight | 16.5 | 26.9 | 39.5 | sneak to look through the scope |
| cgs:scope | sight | 16.5 | 26.9 | 39.5 | sneak to look through the scope |
| irons_artifice:suppressor_attachment_modifier | muzzle | 16.5 | 26.9 | 39.5 | quiet shots without a flash |
| cgs:shotgun_spread_barrel | muzzle | 17.9 |  |  | two more pellets in every scatter blast |

no fitted gun reaches the next one

Limits for the whole gun: 30% faster, 30% more damage a second while firing, 50% more shots before the heat, 20% shorter pause, 4 degrees of recoil.

## Recoil
| Gun | up | aside | roll | keeps each tick | in the hand |
|---|---|---|---|---|---|
| Fusillade | 0.60 | 0.42 | 0.35 | 62% | 0.80 |
| Doomspeaker | 0.95 | 0.22 | 0.80 | 74% | 1.25 |
| Horizon | 0.45 | 0.05 | 0.10 | 84% | 0.55 |

Degrees for one shot. Scatter blasts, rockets and rays add more. Client and server work out the moments of the shots from the same formula (`Mods.Stats.fires`), so recoil needs no message for a plain shot.

## Combat check
Everything the guns send out goes through `Harm.hurt` with the damage type `combine:strike` and the player as its cause.
- Kill credit: one death each, killer and credited entity are the player, the statistic goes up by one, for all three guns. A rocket of `cgs:launcher` counts for its shooter too.
- Better Combat has no attack data for the three guns, so it does not swing them. Punchy only works on punches; its code was not looked at (licence).
- Bleeding: the guns neither start nor feed it.
- Iron's Artifice and Create: Gunsmithing keep their own guns, menus and rules. Only their items get a second meaning, and only inside our guns.
- `combine:strike` is not in the tag `classes:ranged`, so class and gear bonuses for ranged damage do not count for these guns. That was so before and stays: they are paid for with parts, not with stacked bonuses.
- Dedicated server: opening the menu, fitting, firing and staying connected work with a real client for all three guns.

## Enchantments, upgrades and repairs
- The three guns take the enchantments of the tags `enchantable/weapon`, `sharp_weapon` and `vanishing`; Fusillade, the only one that wears out, also `durability`. Sharpness V adds 0.9 to a plain shot (0.3 of what a sword gains) and is counted once, with or without modifiers.
- Enchantments and modifiers are separate components of the item. Fitting, dropping and joining guns keeps both.
- Fire Aspect and other effects of a melee hit do not work with shots; the fitted tips do that.
- Repairing a gun with a second gun (anvil, grindstone, crafting grid) would have destroyed what is fitted in the second one. That is refused now until it is taken out. Repairing with the material, and with an empty gun, works.
