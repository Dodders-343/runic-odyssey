# Dimension Door

A Void spell that opens linked doorways against walls. This page covers how the rules work, where the code lives, and a manual test checklist.

## Rules

Each player has at most three doorways: an optional **home** and up to two **away** doorways. Every doorway has a partner or none, and one with none leads nowhere.

- **Primary cast** makes an away doorway. **Sneak cast** makes a home. Every cast uses up a rune, like any other spell.
- A doorway stands flush against the wall you aim at: it needs two free cells (the doorway is two blocks tall), and a solid wall behind both. Aiming up the wall still stands it on the floor, up to 3 blocks down. Only the sides of blocks work, not floors or ceilings.
- **Link range** is how far apart two doorways can be: 50 blocks at power 1, doubling each power, and unlimited at power 8. Only power 8 can link across dimensions. Range never refuses a cast; being out of reach only changes what a doorway links to.
- Doorways are permanent. They go when someone breaks one (a hold of about 1.5 seconds with a bare hand, the same for everyone, tools make no difference), when a new cast replaces them, or when the wall behind them goes. Breaking one half breaks both. They can't be removed by explosions, pistons or fluids.
- Anything that walks into a doorway is sent through, keeping its facing and velocity (players keep their facing but not their momentum). The other end's chunk is loaded when needed, but the doorway there must still exist and have room for the entity, or nothing happens.

### Who links to whom

Decided when a doorway is placed, using the rune's link range. "Reach" means within link range of each other.

| New doorway | What happens |
|---|---|
| Away, within reach of home | Links to home. Every other away doorway of yours is destroyed. |
| Away, home out of reach or absent, and you have no away doorway | Placed with no partner. |
| Away, home out of reach or absent, and you have one away doorway | If within reach of it, they link to each other (dropping its old link, home included). If not, it is destroyed and the new one stands alone. |
| Away, home out of reach or absent, and you have two away doorways | The oldest is destroyed, then the row above applies to the remaining one. |
| Home | Replaces the old home. If any away doorway is within reach, the newest of those links to it and your other away doorway, if any, is destroyed. If none is within reach, the away doorways are left alone and the home has no partner. |

Punching a doorway destroys it and leaves its partner with no partner. Nothing relinks until the next cast.

A doorway with no partner shows that it "doesn't lead anywhere" to a player who walks into it.

## Where the code is

| What | Where |
|---|---|
| The spell: placement, power and range | `spell/void_domain/DimensionDoorSpell` |
| Who links to whom, and saving it | `spell/void_domain/DimensionDoorData` (world `SavedData`, keyed by owner) |
| Placing a doorway and taking replaced ones down | `spell/void_domain/DimensionDoorUtil` |
| Sending an entity through | `TeleportUtil.teleportThrough` |
| The doorway block and block entity | `block/blocks/DimensionDoorBlock`, `block/entity/DimensionDoorBlockEntity` |
| Visuals | `client/renderers/DimensionDoorRenderer`, plus the edge particles in the block entity's client tick |

## How it works

- **Data is per owner, in the world.** It is stored with the world rather than on the player so punching a doorway can update its owner's record even when they are offline. Each doorway stores its owner, and the record stores each doorway's partner.
- **Teleports and removals are queued.** The destination chunk may be unloaded or in another dimension, and loading a chunk during an entity tick can freeze the server. So `teleportThrough` and the removal of a replaced doorway wait until the tick finishes, then load the chunk. The cooldown is applied straight away so an entity can't queue two trips.
- **The doorway is two blocks, the block entity is one.** Only the lower half has a block entity. The upper half is a plain block that forwards to the lower one.
- **Removal is handled in one place.** However a doorway goes (a punch, a replacement, a command, its wall going), the block's removal hook updates the owner's record, plays the shatter sounds and leaves the partner unlinked.
- **Sneak variant:** a spell can tell a sneak cast from a normal one with `SpellCastState.isSecondary(player)`, which is captured when the cast starts. See [Adding a spell rune](adding-a-spell.md#spells-with-a-sneak-cast-or-a-pre-cast-check).
- **Visuals:** the doorway is drawn with the end portal's render type, with purple dust particles around its edge. Replace the renderer when it gets its own texture.

## Manual test checklist

Get a rune with `/give @s runic_odyssey:dimension_door_rune[runic_odyssey:power=1]`, changing the power from 1 to 8. A stack of runes is useful, since every cast uses one up.

**Placing**
- [x] Aiming at the side of a wall opens a doorway flush against it, standing on the floor, with the purple outline around its edge.
- [x] Aiming at a floor or ceiling, or empty space, fails with "A door needs a wall to open against" and uses nothing up.
- [x] A spot with no room (a block in the way, or a 1-block-high gap) fails with "There is no room for a door there" and uses nothing up.
- [x] The tooltip shows Link Range (50 blocks at power 1, "Unlimited" at power 8) and the notes.

**Linking**
- [x] With no home, two casts in range link to each other, and walking into either one takes you to the other, facing out of it.
- [x] A third cast replaces the oldest one.
- [x] Sneak cast places a home. A new away doorway in range of it links to home and destroys your other away doorways.
- [x] With a home, an away cast out of its range (use power 1 and walk 100 blocks away) is placed with no partner. Walking into it shows "This portal doesn't lead anywhere".
- [x] A second out-of-range cast within range of the first links to it, and home idles.
- [x] An out-of-range cast that is also out of range of the first destroys the first and stands alone.
- [x] A new home placed with two away doorways in range keeps the newer, destroys the older, and links to the newer.
- [x] Power 8 links across dimensions (try Overworld to Nether). Power 7 does not.

**Breaking**
- [x] Holding attack on either half for about 1.5 seconds breaks both, with the glass and enderman teleport sounds and the shatter particles, and drops nothing.
- [x] Its partner then shows the "doesn't lead anywhere" message.
- [x] Mining the wall behind a doorway breaks it. A doorway on a wall of sand or gravel breaks when the wall falls.
- [x] Explosions, pistons, water and lava don't remove one.

**Passing through**
- [x] The enderman teleport sound plays at both ends, with portal particles.
- [x] Walking, running, and falling into a doorway all work. There is no bounce straight back.
- [x] Mobs, items, boats and minecarts go through. A rider goes with its mount.
- [x] Something too big to fit (a Megamorphed player, a ravager) is refused with the message instead of being stuck in the wall.
- [x] Block the space in front of the destination doorway and walk through: nothing bad happens.

**Saving**
- [x] Quit and reload the world: doorways, links and home all survive, and still work.
- [ ] Log out, and have another player punch your doorway. Your record updates when you return.
- [ ] A replaced doorway in a distant, unloaded area is removed when you cast (check by flying there afterwards).
- [ ] On a dedicated server, the same cases behave the same.
