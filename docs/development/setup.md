# Development setup

You'll need **Java 21**. The Gradle wrapper handles everything else.

| Command | Purpose |
|---|---|
| `./gradlew runClient` | Launch a development client |
| `./gradlew runServer` | Launch a development dedicated server (in `run-server/`) |
| `./gradlew runData` | Regenerate recipes into `src/generated/resources` |
| `./gradlew build` | Build the mod jar into `build/libs/` |

The generated resources in `src/generated/` **are committed**. After changing a recipe provider, run `runData` and commit the output. If your IDE is missing libraries, run `./gradlew --refresh-dependencies`.

**JEI in development:** JEI runs in the dev client automatically (the `localRuntime` dependency in `build.gradle`), but it isn't published as a dependency. To check the mod still works without JEI, comment out that `localRuntime` line and run the client.

## Building the jar

```bash
./gradlew clean build
```

The jar is written to `build/libs/runic_odyssey-1.21.1-<version>.jar`, for example `runic_odyssey-1.21.1-0.1.0.jar`. The version comes from `mod_version` in `gradle.properties`. It runs on Minecraft 1.21.1 with NeoForge 21.1.228 or newer, so drop it in the `mods` folder of a matching instance or server.

## Testing on a dedicated server

The server runs in its own `run-server/` folder, separate from the client's `run/`, so worlds, config and logs don't collide.

1. Run `./gradlew runServer` once, so it creates `run-server/server.properties`. The EULA is accepted automatically in development.
2. Set `online-mode=false` in that file, since the dev client uses an offline account, then start the server again.
3. In the server window, run `op Dev` so the debug commands work.
4. Run `./gradlew runClient` in a second terminal, then join **Multiplayer -> Direct Connection -> `127.0.0.1`**. Use `127.0.0.1` rather than `localhost`, which can resolve to an IPv6 address that fails.
