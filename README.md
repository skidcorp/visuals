# Skid Visuals

Client-side visual effects for Minecraft 1.8.9 (Ornithe), configured through OneConfig.

The features are inspired by [Soup Visuals](https://github.com/Pa-dej/soup-visuals-beta-3.2.0). Its license allows neither copying nor derived works, so this mod contains none of its code or assets: everything is written from scratch and the sprites are drawn by formulas at startup.

## Installation

You need Java 25, Fabric Loader 0.20.1, [OSL](https://modrinth.com/mod/osl) 0.22.2 and [OneConfig](https://modrinth.com/mod/oneconfig) 1.9.0, or newer. Put `skidvisuals-<version>-1.8.9_ornithe.jar` in the `mods` folder.

## Features

Open the settings from OneConfig, Mod Menu or with `/skidvisuals`. Features marked * are on by default.

| Page | Features |
| --- | --- |
| Theme | One to four colors that all effects share |
| Visuals | Jump Circles*, Trails, Cone Hat, Target Effect*, Hitboxes, Block Highlight |
| Particles | Hit Particles*, Hit Bubbles, Kill Effect*, Ambient Particles |
| World | Custom Time, Fog, Brightness, Light Color |
| View | Hand Shader, Crosshair, Aspect Ratio, Low Fire |

The **Target HUD** is added through **Edit HUD** in OneConfig.

## Compatibility

- Hitboxes, Crosshair and Custom Time stay off when PolyHitbox, PolyCrosshair or PolyTime is installed.
- The hand shader steps aside while another shader is active.
- Everything that changes how the vanilla game looks is off by default.
- Effects are never visible through walls and never reveal invisible players. Nothing is sent to the server.

## Building

```sh
./gradlew build      # JAR in build/libs, runs the unit tests
./gradlew runSmoke   # starts the game, shows every effect, saves screenshots in build/smoke-run
```

`runSmoke` needs `build/smoke-run/config/fabric_loader_dependencies.json`, which Gradle writes, because OSL has no umbrella mod in development.
