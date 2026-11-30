# Some Buckets platform notes

Facts recorded for this checkout, Minecraft 1.21.11. Evidence labels retain their original scope. Read platform-notes.md for the shared platform facts.

## For modkit

Additional platform and integration evidence retained by this mod; the owner may move general facts into modkit. These records do not override the active build files.

### Rendering

- 1.21.11: item and feature rendering submits nodes to a `SubmitNodeCollector`, and a `FeatureRenderDispatcher` draws them later; rendering an item outside the normal frame needs its own submit-node storage and feature dispatcher, followed by a flush of the item buffers. [source: [NeoForge rendering migration reference](https://docs.neoforged.net/docs/1.21.11/rendering/feature/) and published API documentation; signatures only, client behavior not verified on this target]

- 1.21.11: copying a GPU texture into a buffer for CPU readback completes asynchronously through a callback; `RenderSystem.queueFencedTask` callbacks run between frames, and `Minecraft.schedule` always enqueues, unlike `execute` called on the render thread. [recalled]

### Interaction and items

- 1.21.4: `MobBucketItem.playEmptySound(Player, LevelAccessor, BlockPos)` is protected; the access widener opens it. [compiled] 1.21.8: its first parameter is `LivingEntity`. [compiled]

### Data and block entities

- 1.21.x and later: the client ignores a block-entity data packet whose tag is empty (vanilla's handler and NeoForge's `onDataPacket` both check `isEmpty`), so state that clears to "save nothing" must still put something in the update tag or clients keep the old state. 1.20.1 behaves the same: an empty update tag reaches its client as no tag, which the client skips. [recalled; a fix depending on it tested in game on 1.21.1/1.21.4]

### Commands

- 1.20.1: a distant command spawn can return true from `tryAddFreshEntityWithPassengers` while an immediate `getEntity(UUID)` does not return that entity. Treating this lookup as an insertion failure discards accepted distant spawns. [tested in game: fixed-distance cutoff in Minecraft and Animania authoring grids; diagnostic confirmed this branch]

### Forge

- 1.21.4: Forge `ForgeHooks.onPlaceItemIntoWorld` and NeoForge `CommonHooks.onPlaceItemIntoWorld` arm block-snapshot capture around `useOn` for any item but `BucketItem`. After a consuming result they post place events for the captured snapshots; on refusal they restore only the blocks and the held stack, not inventory changes made meanwhile. A `useOn` that uses a block without building must suspend that capture. [recalled]

- Forge and NeoForge `FluidType` have a stack-aware `getSound(FluidStack, SoundAction)` beside `getSound(SoundAction)`. [recalled]

- 1.21.11: Forge fires `onPlayerDestroyItem` from `hurtAndBreak`, so a tool worn out by mod code needs no separate report, while a stack emptied by `ItemStack.consume` does; report that one through `ForgeEventFactory.onPlayerDestroyItem(Player, ItemStack, InteractionHand)`. [recalled; Forge gametests in a sibling mod depend on it]

### Fabric

- 1.21.11: Fabric API's GameTest run flag `fabric-api.gametest.report-file` writes a JUnit-style report to the named file. [tested]

### Architectury and Loom

- 1.21.11: with the legacy Mixin annotation processor, common Mixins compile in `common/src/main/java` and need their own refmap, named by `loom.mixin.defaultRefmapName` in common and by the `refmap` key in the common Mixin config: Fabric resolves them against intermediary names, and the Fabric module's refmap covers only Mixins compiled there. Forge and NeoForge run on Mojang names, so their jars exclude that refmap and their dev runs set `mixin.env.disableRefMap`. With `loom.mixin.useLegacyMixinAp = false`, no refmap is generated and Loom remaps Mixin targets in place when it remaps the jar. Either way a mistake surfaces only at runtime, so check a production-jar launch after changing this. [recalled; builds on both setups compile, production-jar launch not checked here]

- Forge and NeoForge receive the Fabric access widener converted to an access transformer at remap time; one file serves every loader. [tested] Loom's `forge { convertAccessWideners = true; extraAccessWideners.add <widener name> }` does the conversion by filling `remapJar`'s `atAccessWideners`; NeoForge sets `atAccessWideners` directly because whether its extension has the same switches is unknown. [recalled] Loom cannot convert into a jar that already contains an access transformer, so a Forge module with its own transformer entries mirrors the widener's entries by hand instead. [recalled]
