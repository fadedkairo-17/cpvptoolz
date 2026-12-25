![CPvPToolz](docs/banner.png)

# CPvPToolz

Crystal PvP quality-of-life modules for Minecraft on Fabric. Everything is client-side and only changes what you see. [What each one does, in full](docs/DESCRIPTION.md).

![The CPvPToolz menu](docs/menu.png)

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for your Minecraft version.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the CPvPToolz jar for that same version in your `mods` folder. The jars are on the [Releases page](https://github.com/fadedkairo-17/cpvptoolz/releases/latest).
3. Press **Right Shift** in game to open the menu. With [Mod Menu](https://modrinth.com/mod/modmenu) installed, you can open it from there too.

| Minecraft | Jar ends in | Java |
|---|---|---|
| 1.21.4 | `+mc1.21.4.jar` | 21 |
| 1.21.11 | `+mc1.21.11.jar` | 21 |
| 26.1.2 | `+mc26.1.2.jar` | 25 |
| 26.2 | `+mc26.2.jar` | 25 |
| 26.3 | `+mc26.3.jar` | 25 |
| 26.4.1 | `+mc26.4.1.jar` | 25 |

Every module can have its own toggle key. Set it at the bottom of the module's settings.

## Modules

| Module | What it does | Default |
|---|---|---|
| One-Handed Crossbow | Holds the crossbow in one hand and keeps your totem in view | On |
| Arrow Hitboxes | Boxes around arrows, colored by the potion on the tip | On |
| Shield Statuses | A green layer over shields that can block, red while they're stunned by an axe | On |
| Crystal & Anchor Glow | Glowing outline on crystals and anchors you can see | On |
| Clear View | Lower fire, a smaller totem pop and lighter explosions | Off |
| Steady Crystals | Crystals stop bobbing and spinning | Off |
| Crystal Spot | Shows if the obsidian you're aiming at can take a crystal | Off |
| Totem Alert | Big warning when you aren't holding a totem | Off |
| Pop Counter | Counts totem pops for you and players nearby | Off |
| Supply HUD | Counts totems, crystals, obsidian, anchors and more | Off |
| Cooldown Timer | Seconds left on pearls, shields and other cooldowns | Off |
| Armor Alert | Shows armor pieces that are close to breaking | Off |

Use **Move HUD...** in the menu to drag and resize the HUD modules.

Servers have their own rules about client mods. Check them before you use this one.

## Build

```
./gradlew build
```

That builds every version, and the jars end up in `build/libs`. Add `-Ponly=26.3` (or a list, `-Ponly=1.21.4,26.3`) to work on fewer. You need JDK 25.

`./gradlew runReleaseGameTest` starts the real game with each finished jar and runs the in-game checks. Every run opens a full client, so add `--max-workers=2` if memory is tight.

Shared code is in `src`. A folder in `versions` holds only what's different in that Minecraft version: files that replace a shared one, and `renames.txt` for things the game renamed.

---

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft. The logo uses Minecraft's own totem and respawn anchor textures.
