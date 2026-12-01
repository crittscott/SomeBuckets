# Some Buckets platform notes

Facts recorded for this checkout, Minecraft 1.20.1. Evidence labels retain their original scope. Read platform-notes.md for the shared platform facts.

## For modkit

Additional platform and integration evidence retained by this mod; the owner may move general facts into modkit. These records do not override the active build files.

### Data and block entities

- 1.20.1: an empty block-entity update tag reaches the client as no tag, and the client then skips the load, so state that clears to "save nothing" must still put something in the update tag or clients keep the old state. [tested in game on Fabric: a sheared plain head kept its eyes; the packet's empty-to-null step is recalled]

### Commands

- 1.20.1: a distant command spawn can return true from `tryAddFreshEntityWithPassengers` while an immediate `getEntity(UUID)` does not return that entity. Treating this lookup as an insertion failure discards accepted distant spawns. [tested in game: fixed-distance cutoff in Minecraft and Animania authoring grids; diagnostic confirmed this branch]

### Forge

- 1.20.1: `FakePlayerFactory` supplies a fake player for automation, such as a dispenser acting on a block. [tested]

- 1.20.1: a GameTest support mod in its own source set is a separate JPMS module, so reading the production mod's resources through `Class.getResourceAsStream` must anchor to a production class. [tested]

### Fabric

- 1.20.1: Fabric API's GameTest run flag writes a JUnit-style report when given a report file. [tested]

### Architectury and Loom

- 1.20.1: common Mixins compile in `common/src/main/java` and need their own refmap, named by `loom.mixin.defaultRefmapName` in common; each loader module's refmap covers only Mixins compiled there. The common Mixin config names no `refmap` key, so development runs resolve it by Mojang names; Architectury's production transforms add the refmap to the config, and Forge's transform rewrites it to SRG names, which Forge runs on. A wrong refmap surfaces only at runtime, so check a production-jar launch after changing this. [tested]

- 1.20.1: Loom advertises a GameTest development mod during Forge data runs, so `runData` needs that source set compiled first. [tested]

### Forge development modules

- 1.20.1: Some Buckets' common and Forge implementations share packages such as `com.github.crittscott.somebuckets.fluid`. Loading common through `developmentForge` as a separate module fails native datagen with `ResolutionException` because both modules export that package. Its mod-owned Forge setup groups both main source sets in the same Loom mod and removes common from the separate development configuration. [tested: first modkit validation attempt failed module resolution; the second passed compilation, native runData, and production archive tasks with the one-module correction]
