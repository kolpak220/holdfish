---
name: holdfish-development
description: Develop and maintain the HoldFish Fabric client mod for Minecraft 26.3. Use when changing player rendering, held-item displays, mixins, Fabric setup, or project documentation.
---

# HoldFish development skill

## Read first

Read the repository-root `AGENTS.md` and `README.md`, then inspect the relevant implementation and build configuration. The project is configured for Minecraft 26.3, Fabric Loader 0.20.1, Fabric API 0.169.4+26.3, Fabric Loom 1.20-SNAPSHOT, and Java 25. Verify current values in `gradle.properties` rather than relying on this note if configuration has changed.

## Existing implementation

- `src/client/java/holdfish/modid/client/HoldFishClient.java` registers `HeldItemDisplayLayer` for player avatar renderers.
- `src/client/java/holdfish/modid/client/render/HeldItemDisplayLayer.java` renders the extracted main-hand item state above the player's head.
- `src/client/java/holdfish/modid/client/mixin/AvatarRendererMixin.java` submits the held item's display name and stack count through the name-tag submission API during the avatar name-display pass.
- `src/main/resources/fabric.mod.json` declares the common/client entrypoints and client mixin config.

This behavior has been confirmed by the project owner in-game: the icon, item name, and count are visible. Preserve it when extending the mod.

## Important Minecraft 26.3 detail

The tested label injection point is `AvatarRenderer.submitNameDisplay`. A previous attempt to inject into a guessed `submit` method caused a fatal Mixin target failure. Inspect the exact 26.3 sources and descriptors before touching this hook; never infer a method from a different game version.

## Feature direction

The current milestone is the floating item icon + name + count above every visible player's head, including the local player. The broader design direction is a Webfishing-inspired fish-holding pose/animation, but that is future work and must not be represented as implemented.

## Implementation approach

- Keep this mod client-side unless a concrete requirement proves server code or networking is necessary.
- Reuse vanilla synchronized player equipment and extracted render states for held-item data.
- Use the existing Fabric player render-layer registration for attached 3D visuals.
- Keep client-only classes under `src/client`.
- Avoid unnecessary packets, mixins, dependencies, or direct live-entity access from rendering submission.
- Client settings live in `client/config/HoldFishConfig`; the Cloth Config screen is exposed through `HoldFishModMenu`.
- Keep item and fish transforms independent. Fish transform is reserved for future work.
- Keep transformations balanced with PoseStack push/pop.
- Preserve visibility and distance guards, and test local-player rendering separately from remote-player rendering.

## Validation

On Windows run:

```powershell
.\gradlew.bat clean build
.\gradlew.bat runClient
```

On Linux/macOS run:

```bash
./gradlew clean build
./gradlew runClient
```

Report build results separately from runtime verification. For render changes, request/perform an in-game check for both the local player and another player. Never state that a build or test passed unless it was actually executed.
