# Agent instructions for HoldFish

## Project identity

- Repository: https://github.com/kolpak220/holdfish
- Mod ID: `holdfish`
- Minecraft: `26.3`
- Loader: Fabric
- Java toolchain/release: 25
- This is a client-focused mod. Keep client-only Minecraft classes in `src/client`.

## Working rules

1. Read `README.md`, `gradle.properties`, `build.gradle`, and the relevant source files before making changes.
2. Treat the configured Minecraft version and its generated Loom sources/mappings as authoritative. Do not assume method names, signatures, packages, or rendering behavior from another Minecraft version.
3. Keep changes scoped to the requested feature. Do not perform unrelated template cleanup, dependency upgrades, formatting sweeps, or architecture rewrites.
4. Preserve working behavior: the floating 3D main-hand item and its name/count label above the local player's and other players' heads.
5. The current label mixin targets the avatar name-display pass. The tested injection target is `submitNameDisplay`; do not replace it with a guessed method such as `submit`.
6. The current renderer uses the player's extracted main-hand item render state. Prefer existing synchronized equipment/render state over introducing custom packets unless a future feature genuinely requires networking.
7. Do not claim a change compiles or works in-game unless the relevant build/test was actually run. State clearly what was verified and what still needs the user's in-game test.
8. Avoid changing Minecraft, Fabric Loader, Fabric API, Loom, or Java versions unless the user explicitly asks or a compatibility issue requires it.

## Build and test

Windows:

```powershell
.\gradlew.bat clean build
.\gradlew.bat runClient
```

Linux/macOS:

```bash
./gradlew clean build
./gradlew runClient
```

The distributable remapped JAR is expected under `build/libs/`. Do not use the sources JAR as the installed mod.

## Current feature contract

- Display the local player's main-hand item above their head.
- Display other players' main-hand items above their heads when their equipment is available to the client.
- Display the item's readable name and stack count.
- Keep the display within the current approximately 32-block range.
- The feature is client-rendered. Each client that wants to see the visuals needs the mod installed; the current feature does not require a server-side component.

## Known scope boundaries

Not implemented yet:

- Webfishing-style fish-holding arm/body pose.
- Fish-specific presentation or animation.
- Offhand display.
- Webfishing-style fish-holding arm/body pose and animation.
- Functional debug geometry and render diagnostics.
- Custom networking or server-side gameplay logic.

Do not describe planned items as existing features.

## Configuration

- Client configuration is stored in `config/holdfish.json` by `HoldFishConfig`.
- `HoldFishConfigScreen` builds the Cloth Config screen; `HoldFishModMenu` exposes it through Mod Menu.
- Keep item and fish transforms independent. The fish transform is reserved for the future fish model.
- Do not expose settings in the menu until they actually affect behavior; clearly label planned settings.

## Rendering/API investigation checklist

Before adding or changing a render hook:

1. Inspect the exact Minecraft 26.3 class in Loom's generated sources or mapped Minecraft source.
2. Confirm whether the method is declared on the target class or inherited, and confirm its full descriptor/parameters.
3. Check the relevant Fabric API callback/layer signature from the resolved dependency.
4. Prefer the existing render-layer registration path for additional player-attached geometry.
5. Keep PoseStack push/pop balanced, respect invisible state and distance checks, and use the extracted render state rather than reaching into live entities during submission where possible.
6. Build after the change. A successful build does not replace an in-game render test.

## Repository hygiene

- Do not commit `.gradle/`, `build/`, `run/`, IDE state, crash dumps, or local runtime data.
- Keep generated artifacts out of source control unless the user explicitly requests a release artifact to be committed.
- Keep documentation aligned with the actual implementation and configured versions.
