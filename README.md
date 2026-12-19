# Runic Odyssey

*Uncover ancient runes that hold incredible power.*

A NeoForge mod for Minecraft **1.21.1** about runic magic. Players awaken eight schools of magic, called **domains**, by meditating in places tied to the Overworld's elements. They then engrave runes to cast spells from those domains.

## Getting started

Everything begins with a **Meditation Rune**. You can find one:

- in **village chests**: every village temple chest has one, and other village chests have a one-in-three chance
- from **Cleric villagers**, who sell one for 5 emeralds as a novice trade

Cast it anywhere in the Overworld to awaken the **Sage** domain. From then on, Meditation unlocks a new domain whenever you cast it in the right place: a snowy peak, a thunderstorm, an Ocean Monument, and so on. When no unlock is available, it hints at the next domain to find. Once you know Sage, you can engrave more Meditation Runes yourself.

## How it plays

1. **Meditate** to unlock domains, as above.
2. **Craft blank runes** at a crafting table. There's one per domain, made from clay and a themed ingredient.
3. **Engrave spell runes** at the Runic Engraver (see below).
4. **Cast.** A spell rune is used up when cast and costs no XP.

## Engraving

The **Runic Engraver** is crafted from quartz, emeralds, copper and obsidian. Put a blank rune in its left slot and a catalyst in the middle, and the spell rune appears on the right. You can only engrave runes from domains you've unlocked.

- **Power:** most runes can be engraved at power 1-8. Use the arrows to choose it. Higher power needs more catalyst, so the catalyst you put in limits how high you can go. Hover the power bar to see how much the current power uses and what the next one needs.
- **XP cost:** engraving costs experience, shown in the bottom right as a rough number of levels (for example `∼3.5`). The cost is a fixed amount of XP, so it takes fewer levels the higher your level is.
- **Several runes at once:** put in several blank runes and enough catalyst, and the output holds as many runes as they can make. The cost shown is for all of them, and you need enough XP for the whole lot to take them. A few runes, such as Ender Pocket, make several for one lot of catalyst and XP.
- **Recipe panel:** the book button opens a list of every rune you can engrave, with its catalyst. Filter it by domain, and hover a recipe to see how power scales and what it costs.
- **Problems:** if something is wrong, a red ✕ appears over the arrow. Hover it to see why.

The [engraving guide](docs/engraving.md) covers costs, batches and the recipe panel in more detail.

## Domains and spells

| Domain | Spells                                        |
|---|-----------------------------------------------|
| **Sage** | Meditation, Plant Growth, Minimorph, Megamorph |
| **Stone** | Raise Wall, Tunnel Bore, Oregury              |
| **Frost** | Flash Freeze, Freezing Sphere, Summon Snow Golem                 |
| **Storm** | Call Lightning, Windwalk, Control Weather, Summon Breeze |
| **Tide** | Aquamorph, Water Bubble, Tidal Wave                       |
| **Flame** | Flash Ignite, Fireball, Lava Bubble           |
| **Void** | Nether Shift, Ender Pocket, Dragon's Breath, Dimension Door   |
| **Sculk** | Siphon Essence, Blindness, Sonic Boom         |

## Recipe viewers

Runic Odyssey supports [JEI](https://www.curseforge.com/minecraft/mc-mods/jei) as an **optional** dependency. When JEI is installed:

- every Runic Engraving recipe appears in its own **Runic Engraving** category, including domains the player hasn't unlocked yet (each recipe says which domain it needs)
- the Runic Engraver is registered as the station, so looking up its uses lists every engraving

The mod works normally without JEI.

## Installing

Put the jar in the `mods` folder of a Minecraft 1.21.1 instance running NeoForge 21.1.228 or newer. On a server, the jar goes in the server's `mods` folder too.

## Documentation

- [Engraving guide](docs/engraving.md)
- [Configuration](docs/configuration.md): server settings, such as the engraving XP multiplier
- [Release notes](docs/release-notes/)
- [AI usage](docs/ai-usage-extent.md): what an LLM was and wasn't used for during development

For developers:

- [Development setup](docs/development/setup.md): building, running and testing on a dedicated server
- [Project structure](docs/development/project-structure.md) and code conventions
- [Adding a spell rune](docs/development/adding-a-spell.md)
- [Debug commands](docs/development/commands.md)
- [Rune palettes](docs/development/rune-palettes.md)
- [Versioning](docs/development/versioning.md) and release notes

## Credits and licence

Created by Owain "Dodders" Przesmycki-Williams. **All Rights Reserved.** See [LICENSE](LICENSE) for what you may do with the mod, including playing it, using it on servers and including it in modpacks.

Built on the NeoForge MDK, whose template files are MIT licensed (see [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt)). Uses Mojang's official mappings with [Parchment](https://parchmentmc.org/). The mappings are covered by [Mojang's licence](https://github.com/NeoForged/NeoForm/blob/main/Mojang.md).

- [NeoForge documentation](https://docs.neoforged.net/)
- [NeoForged Discord](https://discord.neoforged.net/)
