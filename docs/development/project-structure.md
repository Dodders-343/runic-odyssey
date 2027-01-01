# Project structure

All code lives under `src/main/java/com/dodsleystudio/runicodyssey/`.

```
RunicOdyssey.java         Mod entry point: registers everything and fills the creative tabs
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
  sage_domain/plant_growth/  Plant Growth's lingering sphere: its state and tracker, plus the helpers that
                          act on the blocks and animals inside it
item/                     Wand, runes, blank runes, ModItems, default item components
block/                    Runic Engraver, Spell Air and Dimension Door blocks, and their block entities (block/entity/)
menu/                     Runic Engraver menu and engraving plan (costs for the chosen power)
client/                   Client setup, entity renderers, client-side recipe cache updates
  engraver/               Runic Engraver screen, recipe panel, domain filter buttons, shared recipe text
compat/jei/               Optional JEI plugin and Runic Engraving category (only loaded by JEI)
recipe/                   Runic Engraving recipe type, serializer, cache, anvil wand imbuing
advancements/             Domain unlock advancement triggers
mixin/                    Mixins: changes to Minecraft's own classes (see Conventions)
particle/                 Particle shapes and ticking particle effects
command/                  Operator debug commands
util/                     General (non-spell) helpers
```

## Conventions

- **Where code goes:** code used by only one domain lives in that domain's folder. It moves to `spell/common/` once more than one domain uses it.
- **Event class names:** classes are named after the effect or spell they serve (or the concept, when several effects share one, like `BubbleTracker`).
  - `…Events` classes only react to events and hold no state (for example `WindwalkingEvents`).
  - `…Tracker` classes hold ongoing state and update it every tick (for example `FrozenTracker`). They also hold the event handlers that feed that state.
  - `…Scheduler` classes queue one-off actions to run after a delay (for example `TunnelBoreScheduler`).
  - `…Util` classes are static helpers with no state of their own, and data holders are named for what they hold (`SphereState`, `EssenceData`).
- **Runes match their spells:** the item `runic_odyssey:<spell>_rune` casts the spell `runic_odyssey:<spell>`. The game refuses to start if a rune has no matching spell.
- **Display names are automatic:** spells get theirs from the translation key `spell.runic_odyssey.<spell>_spell`.
- **Domain order:** `SpellDomain`'s declaration order (Sage, Stone, Frost, Storm, Tide, Flame, Void, Sculk) is the standard order everywhere: menus, registries, recipe providers, translations and the Meditation hint order. Meditation tries Sculk just before Stone if both could unlock at once, and always hints Sculk last. Keep new entries in this order.
- **Summons:** summoning spells go through `SummonUtil.summon` in `spell/common/summon/`. It dismisses the owner's previous summons, binds the new ones to their owner with a duration, and gives them follow, defend and hunt goals. An attack on a summon counts as an attack on its owner. The spell only supplies the entity, the count and the stats. A summon that runs on a brain instead of goals, like the Breeze, hands targets from the framework's goals to its brain in `setTarget` and enforces the ally rule itself, because brains set targets without the target-change event. Its entity-type tags (fall damage, wind charges, deflection) are in `data/minecraft/tags/entity_type/`. `SafeSpotUtil` treats water as open space for a mob that swims (a water path cost of 0), so aquatic summons can spawn and teleport underwater. A summon doesn't appear the moment it is cast: `SummonUtil.summon` prepares the group, and `SummonSpawnTracker` holds it for 14 ticks while a helix of the spell's particle rises at each spot, then spawns it. A new cast replaces a waiting group, and a group is dropped if its owner logs out, dies or leaves the level.
- **Domain IDs:** `SpellDomain.getId()` (`"frost"`) is used in registry names and translation keys. `getSerializedName()` (`"FROST"`) is the value used in recipe JSON.
- **One source for recipe text:** the recipe panel's tooltips and the JEI category both build their cost lines with `EngravingRecipeText`, so they always show the same numbers.
- **Recipes on both sides:** `RunicRecipeCache` is rebuilt on the server when datapacks load or `/reload` runs, and on the client whenever recipes are sent to it. That keeps the engraver and the recipe panel correct on dedicated servers too.
- **Size tuning lives in one place:** every number that changes with Minimorph's or Megamorph's amplifier (scale, speed, reach, sounds, mining radius, perks) is a row in `SizeProfile`. Change a tier there rather than in the event classes. Megamorph's `hardnessPool` is also a `SizeProfile` column: it is how much wall hardness that tier can push through while growing. More than that and the player is crushed instead of breaking anything (`GrowthClearanceUtil`, `GrowthClearanceTracker`).
- **Access transformer:** private Minecraft members the mod needs are exposed in `src/main/resources/META-INF/accesstransformer.cfg` (currently `ServerPlayerGameMode`'s mining state, used by Megamorph's area mining). The file is applied when Gradle sets up the project, so after editing it, refresh the Gradle project in your IDE.
- **Mixins are a last resort:** use one only where NeoForge has no event or hook for the job. They live in `mixin/`, are listed in `src/main/resources/runic_odyssey.mixins.json` and are loaded by the `[[mixins]]` block in `src/main/templates/META-INF/neoforge.mods.toml`. A new mixin has to be added to that JSON file or it does nothing. Keep them thin, with the logic in the spell's own classes.
- **Optional mods stay isolated:** code for optional mods lives under `compat/`, and nothing outside that folder refers to it.
