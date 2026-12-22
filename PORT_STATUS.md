# HappyVisual Legacy — Fabric 1.16.5

## What this repository is

A clean implementation of client-side interface and visual utilities for Minecraft 1.16.5 + Fabric. It is not a binary conversion of HappyVisual 2.2.2. The supplied 2.2.2 JAR targets Minecraft 1.21.11 and contains compiled bytecode rather than source files; this project is being implemented independently against the older Fabric/Yarn APIs.

## Current working implementation

- Fabric Loader project for Minecraft 1.16.5.
- Right Shift settings screen.
- JSON config save/load in the Minecraft config directory.
- HUD master switch.
- FPS and server ping.
- Player coordinates.
- Self status (health, food and experience level).
- Totem counter.
- World clock.
- Keystrokes.
- Armor durability panel.
- Potion effect list and durations.
- Item-use elapsed timer.
- Four accent themes.
- HUD scale selector.
- HUD panel opacity selector.

## Further visual/interface work

The following can be implemented independently, but are not yet present in the current build:
- Searchable category menu and a proper module registry.
- Config profiles/import/export.
- HUD drag-and-drop editor and per-element scaling/position persistence.
- Chat timestamps and visual chat options.
- Gamma/ambience options.
- Cosmetic-only particles, emotes and non-combat model customizations.
- Smooth menu/chat/container transitions.
- Resource-pack helpers and local config management.

## Not included in this visual-only scope

No automated combat, attack assistance, weapon-use automation, target tracking, ESP/tracers, hitbox manipulation, or combat-focused item switching is included.

## Porting limitations

- The original JAR includes 1,803 compiled class files, 204 mixin classes, 336 UI classes, bundled libraries and many shaders/resources.
- The 1.21.11 rendering and GUI APIs differ substantially from 1.16.5.
- JCEF/Discord IPC, media capture, native Windows capture, online social integrations and race integrations require additional external dependencies/services and are not represented by the current implementation.
- Original proprietary code and resources are not copied into this clean implementation.

## Build

GitHub Actions compiles the Fabric 1.16.5 JAR and uploads it as an artifact when the build workflow succeeds.
