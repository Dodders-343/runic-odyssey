# Trailblaze

A Flame spell that grants Trailblazing: great speed, a fiery trail, a short Jet Jump and, at higher levels, running on water.

## Rules

- **Cast** for yourself, or **sneak-cast** to give it to another creature you are looking at within 16 blocks, such as your mount.
- Cost is 1 per power, casting time 1 second, cooldown half a second. Engraved with magma cream.
- **Speed:** always on, stacking with Speed potions. A sprint adds a further boost on top.
- **Step:** climbs a full block without jumping.
- **Trail:** while sprinting on the ground, flames hang behind for about 3 seconds and a few appear ahead. The lingering flames are only visual.
- **Burning:** what the runner passes through burns for 5 seconds, including pets and summons. Your mount is spared, and players burn only where PvP lets you harm them.
- **Melting:** snow layers within a block go at once. Ice, frosted ice and spell ice go half a second later, once the runner is clear. Packed and blue ice stay. It respects where the player may build.
- **Hunger:** drains a little faster for players.
- **Mounts:** while riding, your own Trailblazing does nothing. A ridden mount that has it gets the sprint percentage in place of the speed one (+50%, +75% or +100%), and trails, burns and melts whenever it moves.

## Jet Jump

Double-tap jump mid-sprint to take off.

- It is a slow, steerable flight that ends when its time runs out or you stop sprinting. **You take full fall damage.**
- It recharges 5 seconds after you land, reach water or mount.
- It can't be started from a fall, while riding or while Megamorphed.
- With Windwalking, there is no Jet Jump. Windwalk flight is a little faster while sprinting instead.

## Water running

From level II, a sprinting player can run on still water.

- The surface only holds from above. Stop sprinting and you sink.
- A mount holds while its rider is pressing a movement key. Other creatures hold while they move.
- Flowing water and lava don't hold.
- Steam rises from the trail and footsteps splash.
- It costs extra hunger: about a point every 4 seconds at level II, and every 10 at level III.
- Landing on water from a height while sprinting does full fall damage.

## Numbers

| Power | Level | Speed | Extra sprint boost | Duration | Jet Jump |
|---|---|---|---|---|---|
| 1 | I | +30% | +50% | 2 min | 1 s |
| 2 | I | +30% | +50% | 4 min | 1.5 s |
| 3 | I | +30% | +50% | 6 min | 2 s |
| 4 | II | +40% | +75% | 8 min | 2.5 s |
| 5 | II | +40% | +75% | 10 min | 3 s |
| 6 | II | +40% | +75% | 12 min | 3.5 s |
| 7 | III | +50% | +100% | 14 min | 4 s |
| 8 | III | +50% | +100% | 16 min | 4.5 s |

The two speed bonuses multiply: at level III a sprint moves at 1.5 × 2 = 3 times the normal sprint speed.

## Code map

| What | Where |
|---|---|
| Casting | `spell/flame_domain/TrailblazeSpell.java` |
| Speed, Jet Jump, water rules, burning and melting | `spell/flame_domain/TrailblazingEffect.java` |
| Per-tick sprint boost, sounds and hunger | `spell/flame_domain/TrailblazingEvents.java` |
| Trail, steam, splashes and delayed ice melting | `spell/flame_domain/TrailblazingTracker.java` |
| Making water solid | `mixin/LiquidBlockMixin.java` |

## Manual checklist

- Sprinting is much faster, climbs single blocks and leaves a trail that fades after about 3 seconds.
- Mobs run through catch fire. Snow melts, and ice goes just behind you.
- The Jet Jump lasts longer at higher power, then needs 5 seconds after landing.
- Level I sinks in water. Levels II and III run across it and sink on stopping.
- A sneak-cast horse is faster and crosses water while you steer it forward.
- On a dedicated server, running on water doesn't rubber-band.
