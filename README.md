# Doddercraft

*Uncover ancient runes that hold incredible power.*

A NeoForge mod for Minecraft **1.21.1** about runic magic. Players awaken eight schools of magic, called **domains**, by meditating in places tied to the Overworld's elements. They then engrave runes to cast spells from those domains.

## How it plays

1. **Meditate.** Cast the **Meditation Rune** in the right place to unlock a domain: a snowy peak, a thunderstorm, an Ocean Monument, and so on. When no unlock is available, Meditation hints at the next domain to find.
2. **Craft blank runes** at a crafting table. There's one per domain, made from clay and a themed ingredient.
3. **Engrave at the Runic Engraver.** Combine a blank rune with a catalyst to make a spell rune. You choose the power (usually 1-8), and higher power costs more catalyst and XP. You can only engrave runes from domains you've unlocked.
4. **Cast.** A spell rune is used up when cast and costs no XP.
5. **Imbue a wand.** Combine a **Wand** with a spell rune in an anvil to get a reusable caster. Wands pay each spell's XP cost every time they cast.

## Domains and spells

| Domain | Spells |
|---|---|
| **Sage** | Meditation, Plant Growth |
| **Flame** | Fireball, Lava Bubble |
| **Frost** | Flash Freeze, Freezing Sphere |
| **Storm** | Call Lightning, Windwalk |
| **Void** | Nether Shift, Ender Pocket |
| **Tide** | Aquamorph, Water Bubble |
| **Stone** | Raise Wall, Tunnel Bore |
| **Sculk** | Siphon Essence, Blindness |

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
  <name>_domain/          One folder per domain (sage, flame, frost, storm, tide, stone, sculk, void),
                          holding its spells, effects, entities, trackers and helpers
  sage_domain/unlocks/    Meditation's domain unlocks: one DomainUnlock class per domain
item/                     Wand, runes, blank runes, ModItems, default item components
block/                    Runic Engraver and Spell Air blocks
menu/  client/            Runic Engraver menu, screen and client renderers
recipe/                   Runic Engraving recipe type, serializer, cache, anvil wand imbuing
advancements/             Domain unlock advancement triggers
particle/                 Particle shapes and ticking particle effects
command/                  Operator debug commands
util/                     General (non-spell) helpers
```

### Conventions

- **Where code goes:** code used by only one domain lives in that domain's folder. It moves to `spell/common/` once more than one domain uses it.
- **Event class names:**
  - `…Events` classes only react to events.
  - `…Tracker` classes hold ongoing state and update it every tick (for example `FrozenTracker`).
  - `…Scheduler` classes queue one-off actions to run after a delay (for example `TunnelBoreScheduler`).
- **Runes match their spells:** the item `doddercraft:<spell>_rune` casts the spell `doddercraft:<spell>`. The game refuses to start if a rune has no matching spell.
- **Display names are automatic:** spells get theirs from the translation key `spell.doddercraft.<spell>_spell`.
- **Domain IDs:** `SpellDomain.getId()` (`"frost"`) is used in registry names and translation keys. `getSerializedName()` (`"FROST"`) is the value used in recipe JSON.

## Adding a spell rune

1. Create the spell class in `spell/<domain>_domain/`, implementing `Spell`.
2. Register it in `spell/registry/ModSpells.java`, for example `register("my_spell", new MySpell())`.
3. Register its rune in `item/ModItems.java` with `registerRune("my_spell_rune")`.
4. Add its engraving recipe to `datagen/RunicEngravingRecipeProvider.java`. If you forget, datagen fails and names the rune.
5. Add translations to `assets/doddercraft/lang/en_us.json`: `spell.doddercraft.my_spell_spell` and `item.doddercraft.my_spell_rune`.
6. Add the item model and texture under `assets/doddercraft/models/item/` and `textures/item/`. Colour palettes for each domain are in [`docs/rune_palettes.md`](docs/rune_palettes.md).
7. Run `./gradlew runData` and commit the generated JSON.

## Development

You'll need **Java 21**. The Gradle wrapper handles everything else.

| Command | Purpose |
|---|---|
| `./gradlew runClient` | Launch a development client |
| `./gradlew runServer` | Launch a development server |
| `./gradlew runData` | Regenerate recipes into `src/generated/resources` |
| `./gradlew build` | Build the mod jar into `build/libs/` |

The generated resources in `src/generated/` **are committed**. After changing a recipe provider, run `runData` and commit the output. If your IDE is missing libraries, run `./gradlew --refresh-dependencies`.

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
