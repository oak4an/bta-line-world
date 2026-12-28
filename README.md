# Line World

A mod for **Better than Adventure! 8.0.1**. The world generates normally, with terrain, trees, ores, water and lava, and is then cut down to a line **three blocks wide** that runs forever along the X axis.

## Features

- Works in all three dimensions: **Overworld, Nether and Drift**.
- Only `z = -1`, `0` and `1` are kept.
- Two world types:
  - **Line World**: open sides, with the void next to you.
  - **Line World (Walled)**: invisible, unbreakable barriers at `z = -2` and `z = 2`, from the bottom of the world to the top.
- The spawn point is on the line.
- Portals created by the game on arrival are built along the line, with room to step out.
- Water and lava do not flow off the sides.
- Animals and items outside the line are removed during generation, to avoid lag.
- Blocks you place after an area has generated are not cut away.

## Requirements

| Component | Version |
|---|---|
| Better than Adventure! | 8.0.1 |
| Fabric Loader (BTA fork) | 0.18.4-bta.11 |
| [HalpLibe](https://github.com/Turnip-Labs/bta-halplibe) | 6.2.0 or newer |
| Java | 17 or newer |

## Installation

1. Install BTA with Fabric Loader (for example with a Prism Launcher instance).
2. Put HalpLibe and `line-world-1.0.0+8.0.1.jar` in the `mods` folder.
3. Create a **new world** and choose **Line World** or **Line World (Walled)**.

## Known limitations

- Tested in singleplayer only.
- Noclip passes through the barriers.
- The cursor ignores the barriers, so they cannot be removed, even in creative.
- Arrows and other projectiles may pass through the barriers.
- Some trees lose their trunk in the cut, leaving floating leaves.
- The barrier uses block ID 262, the ID of the barrier in BTA's nightly builds. Compatibility with a future official release is not guaranteed, so back up your worlds before updating.

## Building from source

Clone or download this repository and open a terminal in its folder.

### With Gradle

You need JDK 21 to run Gradle (the Java 17 toolchain is used for compiling) and an internet connection.

```bash
chmod +x gradlew        # Linux and macOS
./gradlew build         # Windows: gradlew.bat build
```

The jar is written to `build/libs/`.

### Without Gradle (Linux)

You need JDK 17 or newer, plus three jar files: the BTA 8.0.1 client, the [BTA Fabric Loader](https://github.com/Turnip-Labs/fabric-loader/releases) and [HalpLibe](https://github.com/Turnip-Labs/bta-halplibe/releases).

```bash
sh build-tools/build.sh path/to/bta-client.jar path/to/fabric-loader.jar path/to/halplibe.jar
```

The jar is written to `build/`.

## How it works

| File | Role |
|---|---|
| `LineCutter` | Removes everything outside the line once an area has finished generating, and adds the walls |
| `LineWorldTypes` | Registers the world types |
| `LineOverworldType` | Finds a spawn point on the line |
| `LinePortals` | Builds arrival portals along the line |
| `LineBarrier` | The invisible barrier block |
| `mixin/` | Hooks into generation, portals, liquids and block registration |

## Credits and license

Made by **oak4an**. Released under the [MIT License](LICENSE).

The barrier's behavior and ID follow the barrier in BTA's nightly builds; the code here is a separate implementation, and no game files are included.

This is an unofficial mod, not affiliated with Mojang, Microsoft or the Better than Adventure! team.
