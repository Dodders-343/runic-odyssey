# Doddercraft

*Uncover ancient runes that hold incredible power.*

A NeoForge mod for Minecraft **1.21.1** about runic magic. Players awaken eight schools of magic, called **domains**, by meditating in places tied to the Overworld's elements. They then engrave runes to cast spells from those domains.

## How it plays

1. **Meditate.** Cast the **Meditation Rune** in the right place to unlock a domain: a snowy peak, a thunderstorm, an Ocean Monument, and so on. When no unlock is available, Meditation hints at the next domain to find.
2. **Craft blank runes** at a crafting table. There's one per domain, made from clay and a themed ingredient.
3. **Engrave at the Runic Engraver.** Combine a blank rune with a catalyst to make a spell rune. You choose the power (usually 1-8), and higher power costs more catalyst and XP. You can only engrave runes from domains you've unlocked.
   - **Recipe panel:** once you know a domain, the book button on the engraver opens a panel listing every rune you can engrave, with its catalyst. Filter the list by domain, and hover a recipe to see its minimum catalyst, how power scales and its maximum power.
4. **Cast.** A spell rune is used up when cast and costs no XP.
5. **Imbue a wand.** Combine a **Wand** with a spell rune in an anvil to get a reusable caster. Wands pay each spell's XP cost every time they cast.

## Domains and spells

| Domain | Spells                                        |
|---|-----------------------------------------------|
| **Sage** | Meditation, Plant Growth, Minimorph, Megamorph |
| **Stone** | Raise Wall, Tunnel Bore, Oregury              |
| **Frost** | Flash Freeze, Freezing Sphere, Summon Snow Golem                 |
| **Storm** | Call Lightning, Windwalk, Control Weather     |
| **Tide** | Aquamorph, Water Bubble, Tidal Wave                       |
| **Flame** | Flash Ignite, Fireball, Lava Bubble           |
| **Void** | Nether Shift, Ender Pocket, Dragon's Breath   |
| **Sculk** | Siphon Essence, Blindness, Sonic Boom         |

## Recipe viewers

Doddercraft supports [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) as an **optional** dependency. When JEI is installed:

- every Runic Engraving recipe appears in its own **Runic Engraving** category, including domains the player hasn't unlocked yet (each recipe says which domain it needs)
- the Runic Engraver is registered as the station, so looking up its uses lists every engraving
- clicking the arrow between the engraver's catalyst and output slots opens the category

The mod works normally without JEI.

## Project structure

All code lives under `src/main/java/com/dodsleystudio/doddercraft/`.

```
Doddercraft.java          Mod entry point: registers everything and fills the creative tabs
registry/                 Mod-wide registries: data components, sounds
datagen/                  Data generation: crafting and Runic Engraving recipe providers
spell/
  core/                   The spell system: Spell interface, SpellCasting, SpellDomain, cast state
  registry/               Spell registries: ModSpells, effects, entities, attachments
  common/                 Spell helpers shared by several domains (targeting, AoE, bubbles…)
  <name>_domain/          One folder per domain (sage, stone, frost, storm, tide, flame, void, sculk),
                          holding its spells, effects, entities, trackers and helpers
  sage_domain/unlocks/    Meditation's domain unlocks: one DomainUnlock class per domain
  sage_domain/size/       Minimorph and Megamorph's size system: per-tier numbers (SizeProfile), attribute
                          modifiers, eased transitions, and the events that react to being big or small
item/                     Wand, runes, blank runes, ModItems, default item components
block/                    Runic Engraver and Spell Air blocks
menu/                     Runic Engraver menu and engraving plan (costs for the chosen power)
client/                   Client setup, entity renderers, client-side recipe cache updates
  engraver/               Runic Engraver screen, recipe panel, domain filter buttons, shared recipe text
compat/jei/               Optional JEI plugin and Runic Engraving category (only loaded by JEI)
recipe/                   Runic Engraving recipe type, serializer, cache, anvil wand imbuing
advancements/             Domain unlock advancement triggers
particle/                 Particle shapes and ticking particle effects
command/                  Operator debug commands
util/                     General (non-spell) helpers
```

### Conventions

- **Where code goes:** code used by only one domain lives in that domain's folder. It moves to `spell/common/` once more than one domain uses it.
- **Event class names:** classes are named after the effect or spell they serve (or the concept, when several effects share one, like `BubbleTracker`).
  - `…Events` classes only react to events and hold no state (for example `WindwalkingEvents`).
  - `…Tracker` classes hold ongoing state and update it every tick (for example `FrozenTracker`). They also hold the event handlers that feed that state.
  - `…Scheduler` classes queue one-off actions to run after a delay (for example `TunnelBoreScheduler`).
  - `…Util` classes are static helpers with no state of their own, and data holders are named for what they hold (`SphereState`, `EssenceData`).
- **Runes match their spells:** the item `doddercraft:<spell>_rune` casts the spell `doddercraft:<spell>`. The game refuses to start if a rune has no matching spell.
- **Display names are automatic:** spells get theirs from the translation key `spell.doddercraft.<spell>_spell`.
- **Domain order:** `SpellDomain`'s declaration order (Sage, Stone, Frost, Storm, Tide, Flame, Void, Sculk) is the standard order everywhere: menus, registries, recipe providers, translations and the Meditation hint order. Meditation tries Sculk just before Stone if both could unlock at once, and always hints Sculk last. Keep new entries in this order.
- **Summons:** summoning spells go through `SummonUtil.summon` in `spell/common/summon/`. It dismisses the owner's previous summons, binds the new ones to their owner with a duration, and gives them follow, defend and hunt goals. An attack on a summon counts as an attack on its owner. The spell only supplies the entity, the count and the stats.
- **Domain IDs:** `SpellDomain.getId()` (`"frost"`) is used in registry names and translation keys. `getSerializedName()` (`"FROST"`) is the value used in recipe JSON.
- **One source for recipe text:** the recipe panel's tooltips and the JEI category both build their cost lines with `EngravingRecipeText`, so they always show the same numbers.
- **Recipes on both sides:** `RunicRecipeCache` is rebuilt on the server when datapacks load or `/reload` runs, and on the client whenever recipes are sent to it. That keeps the engraver and the recipe panel correct on dedicated servers too.
- **Size tuning lives in one place:** every number that changes with Minimorph's or Megamorph's amplifier (scale, speed, reach, sounds, mining radius, perks) is a row in `SizeProfile`. Change a tier there rather than in the event classes. Megamorph's `hardnessPool` is also a `SizeProfile` column: it is how much wall hardness that tier can push through while growing. More than that and the player is crushed instead of breaking anything (`GrowthClearanceUtil`, `GrowthClearanceTracker`).
- **Access transformer:** private Minecraft members the mod needs are exposed in `src/main/resources/META-INF/accesstransformer.cfg` (currently `ServerPlayerGameMode`'s mining state, used by Megamorph's area mining). The file is applied when Gradle sets up the project, so after editing it, refresh the Gradle project in your IDE.
- **Optional mods stay isolated:** code for optional mods lives under `compat/`, and nothing outside that folder refers to it.

## Adding a spell rune

1. Create the spell class in `spell/<domain>_domain/`, implementing `Spell`.
2. Register it in `spell/registry/ModSpells.java`, for example `register("my_spell", new MySpell())`.
3. Register its rune in `item/ModItems.java` with `registerRune("my_spell_rune")`.
4. Add its engraving recipe to `datagen/RunicEngravingRecipeProvider.java`. If you forget, datagen fails and names the rune. Runes cap at power 8 by default; `scaling(powerScaling, catalystPerPower, maxPower)` sets a different cap (Minimorph and Megamorph use 9).
5. Add translations to `assets/doddercraft/lang/en_us.json`: `spell.doddercraft.my_spell_spell` and `item.doddercraft.my_spell_rune`.
6. Add the item model and texture under `assets/doddercraft/models/item/` and `textures/item/`. Colour palettes for each domain are in [`docs/rune_palettes.md`](docs/rune_palettes.md).
7. Run `./gradlew runData` and commit the generated JSON.

The new rune then appears in the engraver's recipe panel and in JEI without any further changes.

## Development

You'll need **Java 21**. The Gradle wrapper handles everything else.

| Command | Purpose |
|---|---|
| `./gradlew runClient` | Launch a development client |
| `./gradlew runServer` | Launch a development dedicated server (in `run-server/`) |
| `./gradlew runData` | Regenerate recipes into `src/generated/resources` |
| `./gradlew build` | Build the mod jar into `build/libs/` |

The generated resources in `src/generated/` **are committed**. After changing a recipe provider, run `runData` and commit the output. If your IDE is missing libraries, run `./gradlew --refresh-dependencies`.

**JEI in development:** JEI runs in the dev client automatically (the `localRuntime` dependency in `build.gradle`), but it isn't published as a dependency. To check the mod still works without JEI, comment out that `localRuntime` line and run the client.

### Building the jar

```bash
./gradlew clean build
```

The jar is written to `build/libs/doddercraft-<version>.jar`, for example `doddercraft-0.1.0.jar`. The version comes from `mod_version` in `gradle.properties`. It runs on Minecraft 1.21.1 with NeoForge 21.1.228 or newer, so drop it in the `mods` folder of a matching instance or server.

### Testing on a dedicated server

The server runs in its own `run-server/` folder, separate from the client's `run/`, so worlds, config and logs don't collide.

1. Run `./gradlew runServer` once, so it creates `run-server/server.properties`. The EULA is accepted automatically in development.
2. Set `online-mode=false` in that file, since the dev client uses an offline account, then start the server again.
3. In the server window, run `op Dev` so the debug commands work.
4. Run `./gradlew runClient` in a second terminal, then join **Multiplayer → Direct Connection → `127.0.0.1`**. Use `127.0.0.1` rather than `localhost`, which can resolve to an IPv6 address that fails.

### Debug commands

These require operator permissions (level 2):

- `/domain list | add | remove | reset`: view and change a player's unlocked domains
- `/spirit …`: view and change Enlightenment and Corruption (see [`docs/commands.md`](docs/commands.md))
- `/encase`: encase yourself in Spell Ice (for testing Frozen)

## Credits and licence

Created by Owain "Dodders" Przesmycki-Williams. **All Rights Reserved.**

Built on the NeoForge MDK. Uses Mojang's official mappings with [Parchment](https://parchmentmc.org/). The mappings are covered by [Mojang's licence](https://github.com/NeoForged/NeoForm/blob/main/Mojang.md).

- [NeoForge documentation](https://docs.neoforged.net/)
- [NeoForged Discord](https://discord.neoforged.net/)
