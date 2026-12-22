# Port status — Fabric 1.16.5

## Inspection
- The GitHub repository was empty when work started.
- The uploaded HappyVisual 2.2.2 JAR identifies itself as Fabric for Minecraft 1.21.11 and Java 21+.
- The JAR contains 1,803 compiled class files plus bundled libraries and resources; it does not contain Java source files.
- This branch is a clean 1.16.5 compatibility implementation, not a byte-for-byte conversion of the upstream client.

## First implementation slice
- Fabric 1.16.5 project setup with Yarn mappings and Java 8 bytecode target.
- Right Shift settings screen.
- HUD toggles and JSON config persistence.
- FPS, ping, coordinates, keystrokes, armor information, and potion effects.

## Deliberately excluded from this first slice\nCombat-oriented target tracking, ESP/tracers, hitbox changes, weapon/attack effects, and other features that provide an in-game combat advantage are not included.\n\n## Not ported yet
The 1.21.11 client contains many additional systems, mixins, render pipelines, shaders, cosmetic models, menus, recording/media features, resource-pack systems, integrations, and UI components. Those require individual compatibility work against 1.16.5. They are not considered ported in this initial slice.

## Build validation
GitHub Actions runs a Gradle build for this branch. A successful CI artifact is required before treating the first slice as installable.
