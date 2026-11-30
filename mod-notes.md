# Some Buckets notes

## Working rules

The owner runs all Gradle, Git, and GitHub tasks. Do not compile, build, run GameTests, invoke the staged validation runner, or change Git state unless the owner explicitly asks. This mod-specific instruction overrides the generic automatic-validation authorization in CLAUDE.md, code-review-decisions.md, and change-workflow.md.

## Release documents

`docs/curseforge-description.md` describes only this checkout's Minecraft version and links absolutely to its branch. `docs/curseforge-description.html` is its HTML rendering; change them together. README.md covers all releases and stays identical across release checkouts.

## Ownership

The "Where decisions live" table in orientation-code.md names the owning methods. Preserve loader-native storage and protection boundaries; common owns bucket state and transaction rules. Mod-specific Gradle additions live in the root and module mod.gradle files. Modkit owns the managed build and platform pins.
