# Fangs

A Stone spell that casts the Evoker's fang attack: a line ahead on a normal cast, rings around the caster on a sneak cast. It uses vanilla's `EvokerFangs` entity, so it has no entity, renderer or animation of its own. This page covers the rules, the numbers and a manual test checklist.

## Rules

- A self cast. The shape depends on whether the caster was sneaking when the cast **began** (`SpellCastState.isSecondary`).
- Cost is 1 per power, casting time 1 second, cooldown 3 seconds. Engraved with pointed dripstone.
- **Grounded only:** the cast is refused unless the caster is on the ground, or their mount is while riding. It is checked at the start and the end of the cast, so jumping or swimming stops it too. A refused cast costs nothing.
- **Line:** fangs 1.25 blocks apart, each rising a tick after the one before.
- **Circle:** 5 fangs at 1.5 blocks and 8 at 2.5, like an Evoker. Each further ring has 3 more fangs, is 1 block further out and rises 3 ticks later.
- **Ground:** each fang looks up to a block above and two below a starting height, and is skipped if there is no ground there. A line starts each search from the previous fang's height, so it follows hills. A circle searches from the caster's feet, or the mount's.

## Damage

Vanilla fangs do a fixed 6 damage, and a subclass can't change it. So the spell stores a damage value in each fang's persistent data, and `FangsEvents` applies it when the fang hits. Fangs without the value, such as an Evoker's, are left alone.

Who is hit is left to vanilla, which spares the caster and the caster's scoreboard team. The caster's own pets and summons **are** hurt, on purpose. The one addition is that the mount the caster is riding is spared, checked when each fang snaps.

The damage is magic, so it ignores armour.

## Numbers

| Power | Damage | Line fangs | Line length (blocks) | Rings | Circle fangs | Circle radius (blocks) |
|---|---|---|---|---|---|---|
| 1 | 6 | 16 | 20.0 | 2 | 13 | 2.5 |
| 2 | 7 | 17 | 21.25 | 2 | 13 | 2.5 |
| 3 | 8 | 18 | 22.5 | 2 | 13 | 2.5 |
| 4 | 9 | 19 | 23.75 | 3 | 24 | 3.5 |
| 5 | 10 | 20 | 25.0 | 3 | 24 | 3.5 |
| 6 | 11 | 21 | 26.25 | 3 | 24 | 3.5 |
| 7 | 12 | 22 | 27.5 | 4 | 38 | 4.5 |
| 8 | 13 | 23 | 28.75 | 4 | 38 | 4.5 |

The tooltip shows damage, length and radius.

## Code map

| What | Where |
|---|---|
| Spell, shapes, ground search, stats | `spell/stone_domain/FangsSpell.java` |
| Damage and sparing the mount | `spell/stone_domain/FangsEvents.java` |
| Registration | `ModSpells`, `ModItems` |
| Engraving recipe | `datagen/RunicEngravingRecipeProvider.java` |

## Manual checklist

- A cast makes a line the way you face, and looking up or down doesn't change it.
- A sneak cast makes rings. Releasing sneak partway keeps the circle.
- Power 4 adds a third ring and power 7 a fourth. Damage goes from 6 to 13, through armour.
- The line climbs single steps, drops down ledges and leaves a gap at a tall wall.
- You take no damage. A tamed wolf and a Snow Golem in the circle do.
- On a horse, the fangs come up on the ground and the horse isn't hurt.
- Casting while flying or jumping shows "Your feet must be touching the ground" and costs nothing.
