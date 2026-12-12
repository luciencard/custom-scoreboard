# Changelog

## 1.2.1
- Fixed: Minecraft 26.4 servers crashed at start with 1.2.0 (26.4 has new rules for commands)
- Fixed: on the settings screen, the "ask an operator" message covered the "Show the server scoreboard" button
- Tested on a Fabric 26.4 server: `/csb` commands, live updates, editing from the settings screen, locked view and hiding for players

## 1.2.0
- **Server mode on every version:** Fabric/Quilt 1.16.2 – 26.4, NeoForge 1.20.6 – 26.4, Forge 1.21.3 – 26.4 (it was 26.4 only)
- Operators control the server scoreboard with `/csb` and can allow chosen players to edit it, on every version
- The settings screen shows when the server sets the scoreboard, and locks it for players who may not edit it

## 1.1.0
- **Many more Minecraft versions:** Fabric/Quilt 1.16.2 – 26.4, NeoForge 1.20.6 – 26.4, Forge 1.21.3 – 26.4
- **Border:** draw an outline around the scoreboard – color or rainbow, 1–4 px, opacity, square or rounded corners (new *Border* tab)
- **Server mode** (Minecraft 26.4, Fabric with Fabric API, NeoForge and Forge): install the mod on the server and operators choose one scoreboard for every player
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
