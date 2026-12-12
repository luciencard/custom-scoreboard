# Changelog

## 1.1.0
- **Many more Minecraft versions:** from 1.16.2 up to 26.4 (see `versions.txt` for the loaders of each version)
- **Border:** draw an outline around the scoreboard – color or rainbow, 1–4 px, opacity, square or rounded corners (new *Border* tab)
- **Server mode** (Minecraft 26.4, Fabric with Fabric API and NeoForge): install the mod on the server and operators choose one scoreboard for every player
  - `/customscoreboard` (or `/csb`): `server on|off`, `allow <player>`, `disallow <player>`, `editors`, `set <option> <value>`, `get <option>`, `reset`, `playershide on|off`, `reload`
  - Operators and allowed players can also edit it from **Options → Scoreboard...**
  - Players can still hide it for themselves (operators can turn that off)
  - Players without the mod can still join
- On Minecraft 1.20.4 and older the **Scoreboard...** button is in the top-left corner of the Options screen

## 1.0.0 — First release
- New **Scoreboard...** button in the Options menu
- Turn the scoreboard on/off and give it any name
- 17 lines to choose from: health, hunger, armor, XP level, total XP, deaths, mob kills, player kills, blocks mined, distance, jumps, time played, coordinates, biome, day, FPS, ping
- Colors (16 presets or #HEX), opacity, text shadow, accent bar, bold/rainbow title, title alignment
- Size 50–250%, 6 screen positions, X/Y offset, padding, line spacing
- Live preview in the settings screen
- Option to hide the vanilla sidebar scoreboard
- English and French translations
