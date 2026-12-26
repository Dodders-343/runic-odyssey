# Summon Guardians

A Tide spell that summons a group of Guardians through the summon framework in `spell/common/summon/`. This page covers how it differs from other summons, the numbers, and a manual test checklist.

## Why it is different

A Guardian runs on goals, like the Snow Golem, so the framework's follow, hunt and defend goals, and its events, apply to it as they are. The differences are small:

- **Targets:** a vanilla Guardian picks players, squid and axolotls by itself. `SummonedGuardian` removes every vanilla target goal in `registerGoals`, after calling `super` because the vanilla attack goal needs the fields it sets up. The framework's goals choose targets instead.
- **Beam:** the beam is vanilla's attack goal. Each beam ends by clearing the target, and the framework's hunt goal hands it back. Charge time comes from `getAttackDuration()`, which the client uses for the beam animation, so it is synced and saved (`AttackTicks`).
- **Damage:** a beam does 1 magic damage plus a normal attack that uses the attack damage attribute. Scaling that attribute scales the beam.
- **Thorns:** vanilla thorns stay. The framework cancels damage between a summon and its owner or other summons, so you can't hurt yourself on your own Guardians.
- **Spawning in water:** `SafeSpotUtil` treats water as open space for a mob that swims, so Guardians spawn and teleport to you underwater. Other mobs are unchanged.
- **Monster traits:** no Peaceful despawn, no loot or XP, and they don't stop players sleeping.
- **On land:** a Guardian flops about, its navigation only works in liquid, and so it follows you on land only by the framework's teleport when you are more than 20 blocks away. Its beam still works. It can't suffocate on land or drown in water.

## Rules

- A cast is a ray cast, like Summon Snow Golems: the Guardians appear halfway to what you aimed at, hostile to an aimed entity, passive when aimed at a block. Cost is 1 per power, cooldown 60 seconds, duration 800 + 200 per power ticks.
- The Guardians appear about 0.7 seconds after the cast, rising out of a helix of dolphin particles. The wait and the helix belong to the summon framework, not to this spell.
- Mobs hit by a summon start targeting it, and iron golems never target a summon. Both rules are in `SummonEvents`.
- Engraved with prismarine crystals. Tidal Wave uses prismarine shards.

## Numbers

Every stat is a fixed step per power, so none of it depends on the recipe's maximum power.

| Power | Guardians | Health | Damage | Beam charge (ticks) | Size | Duration (s) |
|---|---|---|---|---|---|---|
| 1 | 2 | 30 | 6.0 | 80 | 1.00 | 50 |
| 2 | 2 | 33 | 6.9 | 74 | 1.04 | 60 |
| 3 | 3 | 36 | 7.8 | 68 | 1.07 | 70 |
| 4 | 3 | 39 | 8.7 | 62 | 1.11 | 80 |
| 5 | 4 | 42 | 9.6 | 56 | 1.14 | 90 |
| 6 | 4 | 45 | 10.5 | 50 | 1.18 | 100 |
| 7 | 5 | 48 | 11.4 | 44 | 1.21 | 110 |
| 8 | 5 | 51 | 12.3 | 38 | 1.25 | 120 |

The tooltip shows Guardians, health, damage and duration. Beam charge and size are not shown. Power 1 is a vanilla Guardian.

## Code map

| What | Where |
|---|---|
| Spell, stats and numbers | `spell/tide_domain/SummonGuardiansSpell.java` |
| Entity, target goals, beam charge time | `spell/tide_domain/SummonedGuardian.java` |
| Spawning in water | `spell/common/SafeSpotUtil.java` |
| Registration | `ModSpellEntities`, `ModEntityAttributes`, `ModEntityRenderers`, `ModSpells` |

## Manual checklist

- A helix of dolphin particles rises at each spot first, and the Guardians appear at its top with the smoke puff. A second cast during the wait replaces the first. Logging out, dying or changing dimension during the wait leaves nothing behind.
- Cast at a mob: the Guardians fire beams at it until it dies, then follow you.
- Cast at a block: they follow you and only fight things that hurt you or them.
- They follow you underwater and teleport to you when you are 20+ blocks away.
- Their beams, thorns and follow-up hits never hurt you or your other summons, and they never target you.
- A mob that gets hurt by them turns on them, and a zombie next to them is still shot.
- Power 1 gives 2 vanilla-sized Guardians. Power 8 gives 5 larger ones with faster beams.
- On land they flop, can't path, and still teleport and fire.
- Peaceful, sleeping, logout, death, changing dimension and reloading the world all behave like the Snow Golems.
