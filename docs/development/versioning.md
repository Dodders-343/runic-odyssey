# Versioning

Runic Odyssey uses [semantic versioning](https://semver.org/): `MAJOR.MINOR.PATCH`.

| Bump | When | Example |
|---|---|---|
| **PATCH** | Bug fixes and balance tweaks, with no new content | `0.1.0` → `0.1.1` |
| **MINOR** | New spells, domains or features that don't break existing worlds | `0.1.1` → `0.2.0` |
| **MAJOR** | Anything that breaks a save, a datapack or another mod | `1.4.2` → `2.0.0` |

- **Before 1.0.0:** the mod is still in beta, and a MINOR bump may contain breaking changes. Back up worlds between betas. `1.0.0` is the promise that ids and save formats are stable.
- **What counts as breaking:** removing or renaming a registry id (an item, block, entity, effect, menu or attachment), renaming a saved-data file or a key stored in NBT, or changing the Runic Engraving recipe JSON format. Treat every id as public API: a rename needs an alias for the old name.
- **One source of truth:** the version is `mod_version` in `gradle.properties`. It feeds `neoforge.mods.toml` and the jar name, so don't type it anywhere else. Update the README and release notes when it changes.
- **Not part of the version:** the Minecraft and NeoForge versions. They are in the jar name (`runic_odyssey-<minecraft>-<version>.jar`) and the dependency ranges in `src/main/templates/META-INF/neoforge.mods.toml`. Bump those ranges when the targets change, without bumping the mod version unless players are affected.
- **Pre-release labels:** `0.2.0-beta.1`, `-rc.1` and so on sort below the plain version, which is what an update checker needs. Without a label, mark a beta as Beta on the download site instead.
- **Never reuse a version.** A published jar is final, so fix a mistake with a new PATCH.
- **Release notes:** each release has its own file, `docs/release-notes/<version>.md`, with breaking changes listed first.
