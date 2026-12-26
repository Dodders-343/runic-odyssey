# Adding a spell rune

1. Create the spell class in `spell/<domain>_domain/`, implementing `Spell`.
2. Register it in `spell/registry/ModSpells.java`, for example `register("my_spell", new MySpell())`.
3. Register its rune in `item/ModItems.java` with `registerRune("my_spell_rune")`.
4. Add its engraving recipe to `datagen/RunicEngravingRecipeProvider.java` (see [Engraving recipes](#engraving-recipes) below). If you forget, datagen fails and names the rune.
5. Add translations to `assets/runic_odyssey/lang/en_us.json`: `spell.runic_odyssey.my_spell_spell` and `item.runic_odyssey.my_spell_rune`.
6. Add the item model and texture under `assets/runic_odyssey/models/item/` and `textures/item/`. Colour palettes for each domain are in [`rune-palettes.md`](rune-palettes.md).
7. Run `./gradlew runData` and commit the generated JSON.

The new rune then appears in the engraver's recipe panel and in JEI without any further changes.

## Engraving recipes

Each recipe is one `runicEngraving(output, name, domain, catalyst, rune, curve)` line, in its domain's block. The curve sets the power range, the catalyst per power and the XP cost:

| Helper | Use |
|---|---|
| `scaling(baseCost, powerScaling, catalystPerPower)` | The player chooses power 1-8 and uses `catalystPerPower` catalyst per power |
| `scaling(baseCost, powerScaling, catalystPerPower, maxPower)` | The same, with a different top power (Minimorph and Megamorph use 9) |
| `fixed(baseCost, power)` | Always engraves at `power`, using one catalyst |

- **Base cost:** use the tier for the catalyst's rarity and the spell's strength: `COMMON` (1.0), `UNCOMMON` (1.5) or `RARE` (2.0).
- **Power scaling:** how steeply the cost climbs with power. `1.0` is linear in levels; strong spells use `1.15`-`1.25`.
- **Batches:** to make several runes per craft for one lot of catalyst and XP, pass the count before the curve, for example `runicEngraving(output, "ender_pocket_rune", SpellDomain.VOID, Items.ENDER_EYE, ModItems.ENDER_POCKET_RUNE, 4, fixed(RARE, 1))`. Each rune in the batch still uses its own blank rune.

### How the cost is worked out

1. **Levels:** `ceil(baseCost × power ^ powerScaling)`, counted from level 0.
2. **Points:** the XP it takes to climb from level 0 to that level, using vanilla's level curve.
3. **Server multiplier:** the points are multiplied by `engravingXpMultiplier` (see [Configuration](../configuration.md)), with a minimum of 1.

The player pays the points, so a recipe costs the same XP whatever their level. For example:

| Recipe | Levels | Points |
|---|---|---|
| Plant Growth, power 1 (`COMMON`, `1.0`) | 1 | 7 |
| Plant Growth, power 8 | 8 | 112 |
| Ender Pocket, batch of 4 (`RARE`, fixed power 1) | 2 | 16 |
| Call Lightning, power 8 (`RARE`, `1.15`) | 22 | 679 |

## Spells with a sneak cast or a pre-cast check

- **A sneak variant:** override `getShiftCastMode()` to give the sneak cast a different targeting mode. When both variants use the same mode, read `SpellCastState.isSecondary(player)` instead. It is captured when the cast starts, so it stays right through a casting time even if the player lets go of sneak. Use it in `castAtTarget` and in the pre-cast check.
- **Refusing a cast before it costs anything:** override `getCastBlockedReason(caster, target, point)` and return the message to show. `point` is what a ray-targeted spell aimed at (with the block face that was hit), and is null for other spells. The check runs when the cast starts and again when it finishes, and a refused cast uses up no rune or XP. Spells that don't need the point can override the shorter `getCastBlockedReason(caster, target)` instead.
- **Stats that can be unlimited:** a `SpellStat` may return `Double.POSITIVE_INFINITY`, which the tooltip shows as "Unlimited".

See [Dimension Door](spells/dimension-door.md) for a spell that uses all three.

See [Summon Breeze](spells/summon-breeze.md) for a summon that runs on a brain instead of goals, and [Summon Guardians](spells/summon-guardians.md) for one that works with the framework as it is.
