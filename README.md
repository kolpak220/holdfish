# HoldFish

A client-side Fabric mod for Minecraft **26.3** that makes the item a player is holding visible above their head.

The mod renders a small 3D copy of the player's main-hand item and displays its information above the player. It works for the local player and other players whose equipment is visible to the client.

## Current features

- Renders the player's **main-hand item** using configurable no-pose, front-hold, or above-head presentation modes.
- Hides vanilla third-person hand-item rendering while the overhead item display is active, avoiding duplicate item visuals.
- Includes vanilla arm poses for front one-hand, front two-hand, and above-head two-hand holding; the existing Minecraft item renderer is reused.
- Holding poses are restricted to a configurable item-ID pool. By default, the pool is `*` (all recognized fish) and `CustomFishing` metadata is required, so ordinary items without fish metadata do not trigger the pose.
- Displays item names and stack counts.
- Recognizes fishing items using `minecraft:custom_data.CustomFishing` and displays fish name, size, quality, and price.
- Scales recognized fish according to their `CustomFishing.size` component, with a toggle and configurable scale modifier.
- Stacks information text upward to keep larger labels clear of the held item and ground.
- Includes the local player as well as other players.
- Uses equipment state synchronized by Minecraft; no custom networking is currently needed.
- Configurable render distance, separate above-head/front item transforms, rotation, scale, and information layout.
- Custom information has a master toggle, configurable position, and an Always / Only while sneaking visibility setting.
- In-game settings screen through Mod Menu and Cloth Config.
- Settings persist in `config/holdfish.json` and are applied by the renderer without restarting.
- A central utility menu on **K** for settings, item-pool editing, test-fish generation, full configuration export/import, and held-item component copying/printing.
- A searchable registry browser to add/remove animation item IDs; **Reset pool: all fish** restores the default `*` pool.
- A test-fish generator with editable or randomized CustomFishing ID, size, price, and quality. Giving the item uses the server's normal `/give` command and therefore requires OP or cheats.

### Animation item pool

The default pool is `*`, meaning all recognized fish are included automatically, regardless of their Minecraft base item. With **Require fish metadata** enabled, an item must contain `CustomFishing` data to trigger an arm pose. Open **K → Animation item pool** to search the item registry and add/remove IDs. Use **Reset pool: all fish** to restore the default.

### Fish size scaling

The neutral reference size is 5 cm. The default modifier is 0.05 per centimeter:
- 3 cm fish: 0.9x
- 5 cm fish: 1.0x
- 7 cm fish: 1.1x

The result is clamped between 0.5x and 2.5x. Disable or tune it in the **Fish** settings category.

### Multiplayer visibility

Every player who wants to see these visuals needs HoldFish installed on their own client. The mod does not need to be installed on the server for the current feature: each client renders the held-item display locally using the equipment data it receives from Minecraft.

## Requirements

| Component | Version |
|---|---:|
| Minecraft | 26.3 |
| Java | 25 |
| Fabric Loader | 0.20.1 or newer |
| Fabric API | 0.169.4+26.3 |
| Fabric Loom | 1.20-SNAPSHOT |

Use a Java 25 JDK for both Gradle and the Minecraft development client.

## Build from source

```powershell
git clone https://github.com/kolpak220/holdfish.git
cd holdfish
.\gradlew.bat clean build
```

The distributable, remapped mod JAR is written to `build/libs/`. Do not distribute the `-sources.jar` artifact as the playable mod.

Launch the development client with `.gradlew.bat runClient`.

## Install

1. Build the project, or download a release JAR when one is published.
2. Put the regular `holdfish-<version>.jar` file in your Minecraft instance's `mods` folder.
3. Make sure that instance uses Minecraft 26.3, Fabric Loader, Fabric API, and Cloth Config. Install Mod Menu to access the Mods screen.
4. Launch the game with Java 25.

## Project layout

- `src/main`: common mod entrypoint and metadata.
- `src/client`: client config, keybinds, fish metadata parsing, render layer, and avatar name-display mixin.

## Development notes

- The project uses split Fabric Loom source sets: common code lives in `src/main`, client-only code in `src/client`.
- Keep rendering and Minecraft client references in the client source set.
- The held-item display currently uses the main hand only.
- After changing Java or mixin code, run `.gradlew.bat clean build` on Windows and test with `.gradlew.bat runClient`.

## License

This repository currently contains a CC0-1.0 license. See [LICENSE](LICENSE).
