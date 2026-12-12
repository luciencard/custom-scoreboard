# Installation

## Which file?
Every file name says the loader and the Minecraft version:

`custom-scoreboard-1.1.0+<loader>-<Minecraft version>.jar`

For example `custom-scoreboard-1.1.0+fabric-1.20.1.jar` is for **Fabric (or Quilt) on Minecraft 1.20.1**. Quilt uses the Fabric file.

## Supported versions
| Minecraft | Fabric / Quilt | NeoForge | Forge |
|---|---|---|---|
| 26.1 – 26.4 | ✅ | ✅ | ✅ |
| 1.20.5 – 1.21.11 | ✅ | ✅ | ✅ (not 1.20.5, 1.21.2) |
| 1.20 – 1.20.4 | ✅ | – | coming later |
| 1.16.2 – 1.19.4 | ✅ | – | coming later |
| older than 1.16.2 | – | – | – |

Java: the official launcher picks the right Java by itself (Java 8 for 1.16, 16/17 for 1.17–1.20.4, 21 for 1.20.5–1.21.11, 25 for 26.x).

## Fabric / Quilt
1. Install **Fabric Loader** (https://fabricmc.net/use/) or **Quilt Loader** for your Minecraft version.
2. Download the `+fabric-<your version>` file from Modrinth.
3. Put it in your `.minecraft/mods` folder.
4. Start the game with the Fabric (or Quilt) profile.

Fabric API is **not** needed in your game.

## NeoForge
1. Install **NeoForge** for your Minecraft version (https://neoforged.net).
2. Download the `+neoforge-<your version>` file.
3. Put it in your `.minecraft/mods` folder and start the NeoForge profile.

## Forge
1. Install **Forge** for your Minecraft version (https://files.minecraftforge.net).
2. Download the `+forge-<your version>` file.
3. Put it in your `.minecraft/mods` folder and start the Forge profile.

## Servers
- **Nothing to install on the server** if every player just wants their own scoreboard. It works on any server.
- **To give everyone the same scoreboard**, install the mod on the server too and use the [[Server Mode]] (Minecraft 26.4). A Fabric server also needs **Fabric API**.
