<p align="center"><img src="docs/icon.png" width="96" alt="icon"></p>

# Custom Scoreboard

**Your own personal scoreboard on the HUD for Minecraft 26.4.** Name it, choose what it shows (XP, deaths, kills, health, hunger and 12 more stats) and change its colors, size and position, all from **Options → Scoreboard...**

![Custom Scoreboard in game](docs/screenshot.png)

- **Loaders:** Fabric, Quilt, Forge, NeoForge
- **Client-side only:** works in singleplayer and on any server
- **No dependencies:** Fabric API is not needed

📥 **Download:** [Modrinth](https://modrinth.com/mod/custom-scoreboard)
📖 **Wiki:** [How to use it](https://github.com/luciencard/custom-scoreboard/wiki)
🐞 **Bugs / ideas:** [Issues](https://github.com/luciencard/custom-scoreboard/issues)

## Features
- On/off button and custom name
- 17 lines: health, hunger, armor, XP level, total XP, deaths, mob kills, player kills, blocks mined, distance, jumps, time played, coordinates, biome, day, FPS, ping
- Colors for title, labels, values, background and accent (16 presets or any `#HEX`)
- Background and title opacity, text shadow, accent bar, bold or rainbow title, title alignment, line numbers
- Size 50–250 %, 6 screen positions, X/Y offset, padding, line spacing
- Live preview, option to hide the vanilla sidebar
- English and French

## Building
Requires **Java 25**.

```
cd fabric   && gradle build   # -> fabric/build/libs/custom-scoreboard-<ver>+fabric-26.4.jar
cd neoforge && gradle build   # -> neoforge/build/libs/custom-scoreboard-<ver>+neoforge-26.4.jar
cd forge && gradle build      # -> forge/build/libs/custom-scoreboard-<ver>+forge-26.4.jar
```

`common/` holds the shared code (HUD, settings screen, config, mixins). `fabric/`, `forge/` and `neoforge/` only contain the loader entry points and metadata.

## License
[MIT](LICENSE)
