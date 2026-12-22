# HappyVisual Legacy — Fabric 1.16.5

## Nature of the project

Independent compatibility implementation for Minecraft 1.16.5 + Fabric. It is not a binary conversion of HappyVisual 2.2.2. The supplied 2.2.2 JAR targets Minecraft 1.21.11 and contains compiled bytecode rather than source. This repository implements compatible behaviour independently without copying proprietary bytecode or assets.

## Implemented and build-tested in previous CI runs

- Fabric 1.16.5 client mod setup.
- Right Shift settings screen.
- JSON config save/load.
- Three local configuration profiles.
- Draggable HUD editor with saved panel positions.
- HUD master switch.
- FPS and server ping.
- Player coordinates, direction and horizontal movement speed.
- Self status (health, food and experience).
- Held-item name and durability.
- Totem counter.
- World clock.
- Keystrokes panel.
- Armor durability panel.
- Potion effect list and durations.
- Item-use elapsed timer.
- Four accent themes.
- HUD scale and panel opacity.
- Decorative menu particles.
- Fullbright option via the 1.16.5 GameOptions gamma field with restoration of the previous value.

## Safe visual/interface work still possible

- Richer module registry, categories and search.
- Per-widget text sizes and color controls.
- HUD preview/background and grid snapping.
- Chat timestamps and visual chat formatting.
- Additional ambience options.
- Cosmetic-only particles, emotes and non-combat model customizations.
- Smooth menu/chat/container transitions.
- Resource-pack helpers and local config management.

## Excluded from this build

No automated combat, attack assistance, aiming assistance, weapon-use automation, target tracking, ESP/tracers, hitbox manipulation, or combat-focused item switching.

## Porting limitations

- The original JAR includes 1,803 compiled class files, 204 mixin classes and 336 UI classes.
- The 1.21.11 rendering and GUI APIs differ substantially from 1.16.5.
- JCEF/Discord IPC, media capture, native Windows capture, online social integrations and race integrations require additional external dependencies/services and are not represented by this build.
- The original proprietary code and resources are not copied.

## Build

GitHub Actions compiles the Fabric 1.16.5 JAR and uploads it as an artifact when the build workflow succeeds.
