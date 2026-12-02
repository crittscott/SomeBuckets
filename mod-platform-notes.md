# Some Buckets platform notes

Facts recorded for this checkout, Minecraft 1.21.4. Evidence labels retain their original scope. Read platform-notes.md for the shared platform facts.

## For modkit

Additional platform and integration evidence retained by this mod; the owner may move general facts into modkit. These records do not override the active build files.

### Interaction and items

- 1.21.4: `MobBucketItem.playEmptySound(Player, LevelAccessor, BlockPos)` is protected; the access widener opens it. [compiled]

### Commands

- 1.20.1: a distant command spawn can return true from `tryAddFreshEntityWithPassengers` while an immediate `getEntity(UUID)` does not return that entity. Treating this lookup as an insertion failure discards accepted distant spawns. [tested in game: fixed-distance cutoff in Minecraft and Animania authoring grids; diagnostic confirmed this branch]

### Forge

- 1.21.4: Forge fires `PlayerDestroyItemEvent` from `hurtAndBreak` (the Forge `harvestBreakingShearsReportsThem` gametest counts one event with no report of our own), but not for a stack a use empties; `ForgeEventFactory.onPlayerDestroyItem(Player, ItemStack, InteractionHand)` reports that. [recalled]

- 1.21.4: Forge `ForgeHooks.onPlaceItemIntoWorld` and NeoForge `CommonHooks.onPlaceItemIntoWorld` arm block-snapshot capture around `useOn` for any item but `BucketItem`. After a consuming result they post place events for the captured snapshots; on refusal they restore only the blocks and the held stack, not inventory changes made meanwhile. A `useOn` that uses a block without building must suspend that capture. [recalled]

- Forge and NeoForge `FluidType` have a stack-aware `getSound(FluidStack, SoundAction)` beside `getSound(SoundAction)`. [recalled]

### Architectury and Loom

- 1.21.4: with `loom.mixin.useLegacyMixinAp = false` in common and Fabric, common Mixins need no refmap: Loom remaps their targets in the Fabric production JAR, and Forge and NeoForge run on Mojang names. Forge registers a common Mixin config through `loom.forge.mixinConfig` and the production JAR's `MixinConfigs` manifest attribute; NeoForge through a `[[mixins]]` entry in `neoforge.mods.toml`. [setup copied from this project's 1.21.11, same Loom version; not yet run on 1.21.4]

- 1.21.4: Loom cannot convert the widener into a Forge jar that already contains an `accesstransformer.cfg`, so a Forge module that needs its own access-transformer entries must mirror the common widener's entries there instead. [tested]

### Loom build DSL

- Loom 1.17 exposes the native-loader extension through its forge configuration closure; the Groovy property expression loom.forge can resolve the platform boolean instead. extraAccessWideners is a Gradle SetProperty and is emptied with set([]), not clear(). The mod-owned Forge AT mirrors the common widener, so this target disables the managed default conversion and empties remapJar atAccessWideners while preserving its development widener. [source: published Architectury Loom ForgeExtensionAPI; observed configuration failures for the property and collection method]
