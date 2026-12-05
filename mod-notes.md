# Some Buckets notes

## Working rules

Follow modkit's CLAUDE.md and change-workflow.md for implementation and validation. Agents are authorized to run the prescribed Gradle tasks through change.ps1, including formatting, compilation, analysis, GameTests, documentation generation, and jar collection, without separate permission. These mod-owned notes do not override modkit's workflow authorization. The owner handles Git, GitHub, and manual in-game testing.

## Release documents

`docs/curseforge-description.md` describes only this checkout's Minecraft version and links absolutely to its branch. `docs/curseforge-description.html` is its HTML rendering; change them together. README.md covers all releases and stays identical across release checkouts.

## Ownership

The "Where decisions live" table in orientation-code.md names the owning methods. Preserve loader-native storage and protection boundaries; common owns bucket state and transaction rules. Mod-specific Gradle additions live in the root and module mod.gradle files. Modkit owns the managed build and platform pins.
