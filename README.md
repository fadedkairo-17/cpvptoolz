<p align="center"><img src="docs/logo.png" width="200" alt="A totem of undying in front of a charged respawn anchor"></p>

# CPvPToolz

Crystal PvP quality-of-life modules for Minecraft 1.21.11 on Fabric. Everything is client-side and only changes what you see.

![The CPvPToolz menu](docs/menu.png)

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) and the CPvPToolz jar from the Releases page in your `mods` folder.
3. Press **Right Shift** in game to open the menu. With [Mod Menu](https://modrinth.com/mod/modmenu) installed, you can open it from there too.

Every module can have its own toggle key. Set it at the bottom of the module's settings.

## Modules

| Module | What it does | Default |
|---|---|---|
| One-Handed Crossbow | Holds the crossbow in one hand and keeps your totem in view | On |
| Arrow Hitboxes | Boxes around arrows, colored by the potion on the tip | On |
| Shield Statuses | Shields are green when they can block and red while stunned by an axe | On |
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

The jar ends up in `build/libs`. `./gradlew runReleaseGameTest` runs the in-game checks against that jar.

---

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft. The logo uses Minecraft's own totem and respawn anchor textures.
