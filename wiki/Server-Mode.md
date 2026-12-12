# Server Mode

With the server mode, **the server decides what the scoreboard looks like** and every player who has the mod sees the same board. Operators control everything and can let chosen players edit it too.

> Available on **every supported version**: Fabric/Quilt 1.16.2 – 26.4 (the server needs Fabric API), NeoForge 1.20.6 – 26.4 and Forge 1.21.3 – 26.4. Players without the mod can still join: they just don't see the board.

## Setup
1. Install Custom Scoreboard on the **server** (Fabric servers also need **Fabric API**).
2. Players install Custom Scoreboard on their game as usual.
3. As an operator, type `/csb server on`.

## Commands
`/csb` is short for `/customscoreboard`.

| Command | Who | What it does |
|---|---|---|
| `/csb` | operators, editors | Shows the current state |
| `/csb server on` / `off` | operators | Turns the server scoreboard on or off for everyone |
| `/csb allow <player>` | operators | Lets a player edit the server scoreboard |
| `/csb disallow <player>` | operators | Takes that right back |
| `/csb editors` | operators, editors | Lists the players allowed to edit |
| `/csb set <option> <value>` | operators, editors | Changes one setting, for example `/csb set title My Server` or `/csb set borderColor #FF5555` |
| `/csb get <option>` | operators, editors | Shows one setting |
| `/csb reset` | operators, editors | Puts the server scoreboard back to defaults |
| `/csb playershide on` / `off` | operators | Lets players hide the server scoreboard for themselves (on by default) |
| `/csb reload` | operators | Reads `config/customscoreboard-server.json` again |

Operators and editors can also simply open **Options → Scoreboard...** while connected: the screen edits the server scoreboard and the changes are sent when they click **Done**.

## Options for `/csb set`
Every setting of the [[Settings]] screen has a name. Press **Tab** after `/csb set ` to see them all. Examples:

| Option | Example values |
|---|---|
| `enabled` | `true`, `false` |
| `title` | `My Server` |
| `showDeaths`, `showMobKills`, `showCoords`... | `true`, `false` |
| `titleColor`, `labelColor`, `valueColor`, `backgroundColor`, `accentColor`, `borderColor` | `#FFD54F` |
| `backgroundOpacity`, `titleBarOpacity`, `borderOpacity` | `0`–`100` |
| `showBorder`, `rainbowBorder` | `true`, `false` |
| `borderThickness` | `1`–`4` |
| `borderStyle` | `SQUARE`, `ROUNDED` |
| `anchor` | `TOP_LEFT`, `TOP_RIGHT`, `MIDDLE_LEFT`, `MIDDLE_RIGHT`, `BOTTOM_LEFT`, `BOTTOM_RIGHT` |
| `scale` | `50`–`250` |

## Files
- `config/customscoreboard-server.json` – the server scoreboard, the editors list and the on/off switches
- Players keep their own `config/customscoreboard.json`: it comes back when they leave the server
