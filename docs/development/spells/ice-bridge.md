# Ice Bridge

A Frost spell that lays a walkable bridge of spell ice towards where the caster looks.

## Rules

- A self cast that traces its own ray, because the framework's ray targeting fails on open air. The bridge ends at the block hit, or at the end of the ray.
- Cost is 1 per power, casting time half a second, cooldown 2 seconds. Engraved with ice, 4 runes at a time.
- **Walkable:** the deck changes height by at most 1 block per column, and columns share a face. It stops where there isn't headroom to walk or jump.
- **Terrain:** only air and water become ice. Solid terrain in the path serves as the deck.
- **Breaking:** blocks with no collision that a piston would destroy are broken and drop. Block entities are kept.
- **Water:** if the caster's eyes are above water, the deck stays on the surface. If not, it follows the aim.
- **Lava:** no position within 3 blocks of lava is used. When that stops the middle of the bridge, the caster is told "The ice sizzles with the heat" once the ice has grown that far.
- **Creatures:** anything that can freeze, where the ice forms, is frozen into it without a casing. Others are left a gap. The caster and their mount are never frozen.

## Growth

The whole deck is planned when the cast finishes, and `IceBridgeTracker` places one step of it per tick. Each step is checked again before it is placed. A bridge still growing is lost if the server stops.

## Numbers

| Power | Length | Width | Extra thaw points |
|---|---|---|---|
| 1 | 8 | 1 | 0 |
| 2 | 11 | 1 | 40 |
| 3 | 14 | 1 | 80 |
| 4 | 17 | 3 | 120 |
| 5 | 20 | 3 | 160 |
| 6 | 23 | 3 | 200 |
| 7 | 26 | 3 | 240 |
| 8 | 29 | 3 | 280 |

## Melting

A block of spell ice melts after 300 thaw points. Each second it gains `3 + 6 × exposed faces`, times the rates below. A bridge block starts with its extra points owing.

| Surroundings | Rate |
|---|---|
| Biome temperature 1.5 or more, or an ultrawarm dimension | ×2 |
| Biome temperature below 0.3 | ×0.5 |
| Fire, lava, magma or a lit campfire within 3 blocks | ×2 again |

These rates apply to all spell ice except Freezing Sphere's, which runs on its own timer.

## Code map

| What | Where |
|---|---|
| Spell, planning and placing | `spell/frost_domain/IceBridgeSpell.java` |
| Growth over ticks | `spell/frost_domain/IceBridgeTracker.java` |
| Melting | `spell/frost_domain/SpellIceTracker.java` |
| Holding creatures frozen | `FrostDomainUtil.holdFrozen` and `FrozenTracker` |

## Manual checklist

- Level, up, down and diagonal casts can all be walked there and back.
- Over deep water from a bank and while floating, it lies on the surface. Submerged, it follows the aim.
- Near lava it stops short and leaves no hole.
- It breaks flowers and torches in its path.
- Mobs in the way are frozen and can be walked past. You and your mount are not.
- Power 4 is 3 wide.
- The same bridge lasts longest in a snowy biome and shortest in a desert beside a campfire.
