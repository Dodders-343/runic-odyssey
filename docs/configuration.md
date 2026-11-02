# Configuration

Runic Odyssey has one server config file. Each world has its own copy, at `<world>/serverconfig/runic_odyssey-server.toml`. It's created the first time the world is loaded with the mod.

On a dedicated server, the world folder is the one named by `level-name` in `server.properties`. In single player, it's the world's folder in `saves/`. Players get the server's values when they join, so the engraver and JEI show the costs the server will charge.

To make every new world start with your settings, copy the file into the instance's `defaultconfigs/` folder.

## Settings

| Setting | Default | Range | What it does |
|---|---|---|---|
| `engravingXpMultiplier` | `1.0` | `0.1`-`10.0` | Multiplies the XP cost of every Runic Engraving recipe. `0.5` halves it and `2.0` doubles it. |

Change settings while the world or server is stopped, then start it again.
