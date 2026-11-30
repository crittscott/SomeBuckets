# Some Buckets platform notes

Facts recorded for this checkout, Minecraft 26.2. Evidence labels retain their original scope. Read platform-notes.md for the shared platform facts.

## For modkit

Additional platform and integration evidence retained by this mod; the owner may move general facts into modkit. These records do not override the active build files.

### Interaction and items

- 1.21.4: `MobBucketItem.playEmptySound(Player, LevelAccessor, BlockPos)` is protected; the access widener opens it. [compiled] 1.21.8: its first parameter is `LivingEntity`. [compiled] 26.2: assumed unchanged. [recalled]

### Data and block entities

- 1.21.x and later: the client ignores a block-entity data packet whose tag is empty (vanilla's handler and NeoForge's `onDataPacket` both check `isEmpty`), so state that clears to "save nothing" must still put something in the update tag or clients keep the old state. 1.20.1 behaves the same: an empty update tag reaches its client as no tag, which the client skips. [recalled; head-shearing fix tested in game on 1.21.1/1.21.4]

### Commands

- 1.20.1: a distant command spawn can return true from `tryAddFreshEntityWithPassengers` while an immediate `getEntity(UUID)` does not return that entity. Treating this lookup as an insertion failure discards accepted distant spawns. [tested in game: fixed-distance cutoff in Minecraft and Animania authoring grids; diagnostic confirmed this branch]

### Forge

- 26.2: Forge fires `PlayerDestroyItemEvent` from `hurtAndBreak` but not when a stack is used up; a use that empties a stack calls `ForgeEventFactory.onPlayerDestroyItem(Player, ItemStack, InteractionHand)` itself. [recalled; the gametests `harvestBreakingShearsReportsThem` and `usingTheLastSlimyEyeReportsIt` settle it]

- 1.21.4: Forge `ForgeHooks.onPlaceItemIntoWorld` and NeoForge `CommonHooks.onPlaceItemIntoWorld` arm block-snapshot capture around `useOn` for any item but `BucketItem`. After a consuming result they post place events for the captured snapshots; on refusal they restore only the blocks and the held stack, not inventory changes made meanwhile. A `useOn` that uses a block without building must suspend that capture. [recalled]

- Forge and NeoForge `FluidType` have a stack-aware `getSound(FluidStack, SoundAction)` beside `getSound(SoundAction)`. [recalled]

### Fabric

- `UseEntityCallback` fires for both the positioned and the plain interaction packet. [source]

- 26.2: Fabric API's GameTest server writes a JUnit-style XML report when the `fabric-api.gametest.report-file` property names a file. [tested]

### Architectury and Loom

- 26.2: the no-remap build uses one common access widener. Fabric injects it into `shadowJar` with `loom.injectAccessWidener`; `loom.getForge().convertAccessWideners` and `loom.getNeoForge().convertAccessWideners` convert it to an access transformer on a Shadow task. There is no `remapJar` task. [source: active loader build scripts; owner reports successful builds, production rules not independently inspected]
