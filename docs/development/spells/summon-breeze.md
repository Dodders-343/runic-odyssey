# Summon Breeze

A Storm spell that summons one Breeze through the summon framework in `spell/common/summon/`. This page covers how it differs from other summons, the numbers, and a manual test checklist.

## Why it is different

A vanilla Breeze runs on a brain (sensors, memories, behaviours), not goals, and the framework's goals only know how to set a target and follow. So `SummonedBreeze` bridges the two:

- **Targets:** the framework's goals call `setTarget`, which writes the target into the brain's `ATTACK_TARGET` memory. The brain sets targets without the target-change event the framework uses to stop summons attacking their own side, so `canAttack` and `customServerAiStep` enforce it. A summoned Breeze may attack anything except its owner and their other summons.
- **Brain:** `SummonedBreezeAi` keeps vanilla's fight behaviours but has no attack sensor, so it never picks a target or wanders. Its target is kept up to 32 blocks away, the same as the framework's hunt goal, and vanilla's "tired of reaching the target" rule is off.
- **Following:** the framework's follow goal moves it. While it has a target, `HoldWhileFightingGoal` holds the movement flags so the follow goal can't pull it away. While it follows, it gets the sliding pose so the slide animation plays.
- **Monster traits:** it doesn't despawn on Peaceful, drops no loot or XP, and doesn't stop players sleeping.
- **Entity tags:** the files in `data/minecraft/tags/entity_type/` give it a Breeze's fall damage immunity, wind-charge behaviour and projectile deflection, which vanilla keys on the Breeze type.

## Rules

- A cast is a ray cast, like Summon Snow Golems: the Breeze appears halfway to what you aimed at, hostile to an aimed entity, passive when aimed at a block. Cost is 1 per power, cooldown 60 seconds.
- The Breeze appears about 0.7 seconds after the cast, rising out of a helix of small gusts. The wait and the helix belong to the summon framework, not to this spell.
- Mobs that are hit by a summon start targeting it, and iron golems never target a summon. Both rules are in `SummonEvents`.
- With 2 or more enemies within 3 blocks it doesn't shoot, which lets vanilla's jump run. After 3 seconds without a line of sight it drops the target and ignores it for 5 seconds.
- Wind charges are `SummonedBreezeWindCharge`: vanilla's type, with the damage from the spell.

## Numbers

| Power | Health | Damage | Shots | Charge-up (ticks) | Size | Duration (s) |
|---|---|---|---|---|---|---|
| 1 | 20 | 1.0 | 1 | 15 | 1.00 | 50 |
| 2 | 23 | 1.3 | 1 | 15 | 1.07 | 60 |
| 3 | 26 | 1.6 | 2 | 13 | 1.14 | 70 |
| 4 | 29 | 1.9 | 2 | 12 | 1.21 | 80 |
| 5 | 32 | 2.2 | 2 | 11 | 1.28 | 90 |
| 6 | 35 | 2.5 | 3 | 10 | 1.35 | 100 |
| 7 | 38 | 2.8 | 3 | 9 | 1.42 | 110 |
| 8 | 41 | 3.1 | 3 | 8 | 1.49 | 120 |

The tooltip shows health, damage, shots and duration. Charge-up and size are not shown.

## Code map

| What | Where |
|---|---|
| Spell, stats and numbers | `spell/storm_domain/SummonBreezeSpell.java` |
| Entity, target rules, follow slide | `spell/storm_domain/SummonedBreeze.java` |
| Brain and the volley shot | `spell/storm_domain/SummonedBreezeAi.java` |
| Wind charge with set damage | `spell/storm_domain/SummonedBreezeWindCharge.java` |
| Registration | `ModSpellEntities`, `ModEntityAttributes`, `ModEntityRenderers`, `ModSpells` |

## Manual checklist

- The helix of gusts rises first, and the Breeze appears at its top with the smoke puff. A second cast during the wait replaces the first.
- Cast at a mob: the Breeze attacks it and stops when it dies, then follows you.
- Cast at a block: it follows you and only fights things that hurt you or it.
- It slides while following and teleports to you when you are far away.
- Its charges push you but never damage you or your other summons, and it never targets you.
- Powers 1, 3 and 6 fire 1, 2 and 3 charges in a fan. Power 8 charges visibly faster and is bigger.
- Two zombies at its feet make it jump away. A target behind a wall is dropped after about 3 seconds.
- Peaceful, sleeping, logout, death and changing dimension all behave like the Snow Golems.
