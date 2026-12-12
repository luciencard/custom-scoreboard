<p align="center"><img src="docs/icon.png" width="96" alt="icon"></p>

# Custom Scoreboard

**Your own personal scoreboard on the HUD, for Minecraft 1.16.2 up to 26.4.** Name it, choose what it shows (XP, deaths, kills, health, hunger and 12 more stats) and change its colors, size and position, all from **Options → Scoreboard...**

![Custom Scoreboard in game](docs/screenshot.png)

- **Loaders:** Fabric and Quilt (1.16.2 – 26.4), NeoForge (1.20.6 – 26.4), Forge (1.21.3 – 26.4)
- **Works everywhere:** singleplayer and any server, nothing needed on the server
- **Server mode (every version):** install it on the server too, and operators choose one scoreboard for everyone, and who may edit it
- **No dependencies on the client:** Fabric API is not needed (only a Fabric *server* using the server mode needs it)

📥 **Download:** [Modrinth](https://modrinth.com/mod/custom-scoreboard)
📖 **Wiki:** [How to use it](https://github.com/luciencard/custom-scoreboard/wiki)
🐞 **Bugs / ideas:** [Issues](https://github.com/luciencard/custom-scoreboard/issues)

## Features
- On/off button and custom name
- 17 lines: health, hunger, armor, XP level, total XP, deaths, mob kills, player kills, blocks mined, distance, jumps, time played, coordinates, biome, day, FPS, ping
- Colors for title, labels, values, background and accent (16 presets or any `#HEX`)
- Background and title opacity, text shadow, accent bar, bold or rainbow title, title alignment, line numbers
- Size 50–250 %, 6 screen positions, X/Y offset, padding, line spacing
- Border: on/off, color or rainbow, 1–4 px thickness, opacity, square or rounded corners
- Live preview, option to hide the vanilla sidebar
- Server mode: `/csb` command, operators control the board and can allow players to edit it
- English and French

## Building
Requires a **JDK 25 or newer** to run Gradle (older JDKs are picked automatically for old Minecraft versions).

Every Minecraft version the mod supports is listed in [`versions.txt`](versions.txt). Build one loader for one version with `-Pmc`:

```
./gradlew -p fabric   build -Pmc=1.20.1   # -> fabric/build/libs/custom-scoreboard-<ver>+fabric-1.20.1.jar
./gradlew -p neoforge build -Pmc=1.21.1
./gradlew -p forge    build -Pmc=26.4
```

Without `-Pmc` the newest version is built. `./build-all.sh` builds every line of `versions.txt` and puts the jars in `dist/`.

### Layout
- `shared/` – code and resources that never change between Minecraft versions (settings, translations, icon)
- `eras/<era>/` – code that depends on the Minecraft version (HUD, settings screen, mixins). One folder covers several Minecraft versions; `versions.txt` says which era each version uses
- `fabric/`, `forge/`, `neoforge/` – loader entry points (`src/<era>/`) and metadata (`src/main/`)

## License
[MIT](LICENSE)
