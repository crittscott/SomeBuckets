# Some Buckets platform notes

Facts recorded for this checkout, Minecraft 26.1. Evidence labels retain their original scope. Read platform-notes.md for the shared platform facts.

## For modkit

Additional platform and integration evidence retained by this mod; the owner may move general facts into modkit. These records do not override the active build files.

### Rendering

- 26.1: item and feature rendering submits nodes to a `SubmitNodeCollector`, and a `FeatureRenderDispatcher` draws them later; rendering an item outside the normal frame needs its own submit-node storage and feature dispatcher, followed by a flush of the item buffers. [source: [NeoForge porting primer](https://docs.neoforged.net/primer/docs/26.2/) and published API documentation; signatures only, client behavior not verified on this target]

- 26.1: copying a GPU texture into a buffer for CPU readback completes asynchronously through a callback; `RenderSystem.queueFencedTask` callbacks run between frames, and `Minecraft.schedule` always enqueues, unlike `execute` called on the render thread. [recalled]

### Interaction and items

- 1.21.4: `MobBucketItem.playEmptySound(Player, LevelAccessor, BlockPos)` is protected; the access widener opens it. [compiled] 1.21.8: its first parameter is `LivingEntity`. [compiled]

### Data and block entities

- 1.21.x and later: the client ignores a block-entity data packet whose tag is empty (vanilla's handler and NeoForge's `onDataPacket` both check `isEmpty`), so state that clears to "save nothing" must still put something in the update tag or clients keep the old state. 1.20.1 behaves the same: an empty update tag reaches its client as no tag, which the client skips. [recalled; a fix depending on it tested in game on 1.21.1/1.21.4]

### Commands

- 1.20.1: a distant command spawn can return true from `tryAddFreshEntityWithPassengers` while an immediate `getEntity(UUID)` does not return that entity. Treating this lookup as an insertion failure discards accepted distant spawns. [tested in game: fixed-distance cutoff in Minecraft and Animania authoring grids; diagnostic confirmed this branch]

### Forge

- 1.21.4: Forge `ForgeHooks.onPlaceItemIntoWorld` and NeoForge `CommonHooks.onPlaceItemIntoWorld` arm block-snapshot capture around `useOn` for any item but `BucketItem`. After a consuming result they post place events for the captured snapshots; on refusal they restore only the blocks and the held stack, not inventory changes made meanwhile. A `useOn` that uses a block without building must suspend that capture. [recalled]

- Forge and NeoForge `FluidType` have a stack-aware `getSound(FluidStack, SoundAction)` beside `getSound(SoundAction)`. [recalled]

### Fabric

- Fabric API's GameTest run flag `fabric-api.gametest.report-file` writes a JUnit-style report to the named file. [tested on 1.20.1 and 1.21.11]

### Architectury and Loom

- 26.1: the no-remap build has no `remapJar` task and uses one common access widener. Fabric injects it into `shadowJar` with `loom.injectAccessWidener`; Forge and NeoForge can convert it on their Shadow tasks through `loom.getForge().convertAccessWideners` and `loom.getNeoForge().convertAccessWideners`. [source: active loader build scripts; owner reports successful builds, production rules not independently inspected]

- Loom cannot convert an access widener into a jar that already contains an access transformer, so a Forge module with its own transformer entries mirrors the widener's entries by hand instead. [recalled on 1.21.11]

- 26.1: no-remap Loom scans compile-only dependencies for Fabric installer metadata and installs its development libraries into the project runtime. Declaring Fabric Loader directly in a native module therefore introduces Fabric MixinExtras alongside the loader’s own MixinExtras and Forge fails module resolution. Common still compiles its client annotations against Fabric Loader; native sources do not import them and declare no Fabric Loader dependency. [source: published Loom `LoomDependencyManager.handleNonRemapDependencies`, `DebofInstallerData.findAndApply`, and `InstallerData.applyToProject`; observed: initial Analyze failed `forge:runData` with duplicate MixinExtras packages]
