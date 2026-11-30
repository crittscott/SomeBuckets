# Some Buckets platform notes

Facts recorded for this checkout, Minecraft 1.21.8. Evidence labels retain their original scope. Read platform-notes.md for the shared platform facts.

## For modkit

Additional platform and integration evidence retained by this mod; the owner may move general facts into modkit. These records do not override the active build files.

### GameTests

- 1.21.8: GameTests are vanilla test instances and environments defined in data packs. Forge and NeoForge register test functions with the loader and load those definitions; their `gameTestServer` run uses `run/gametestserver/gametestworld`, not `run/world`. [tested]

### Rendering

- 1.21.8: an item can be read back from the GPU by rendering its GUI item render state into a `TextureTarget` and copying the color texture with `CommandEncoder.copyTextureToBuffer`, whose completion callback receives the mapped data; GPU work stays on the render thread, and rendering into the target changes output target, projection, model-view, fog, lighting, texture transform, and scissor state, which the caller must restore. [source: [Mojang's published 1.21.8 mapping metadata](https://piston-data.mojang.com/v1/objects/bdeb624c3aefba11d9d40f34bc96176350b549b6/client.txt) and [Fabric's published API documentation](https://maven.fabricmc.net/docs/yarn-1.21.8%2Bbuild.1/com/mojang/blaze3d/systems/CommandEncoder.html), signatures only; the state list is recalled]

- 1.21.8: `RenderSystem.queueFencedTask` runs a task once the GPU work submitted before it completes; with the client's `schedule` it can drive readbacks without a loader tick or render event. [source: same metadata, signatures only; the timing is recalled]

### Interaction and items

- 1.21.4: `MobBucketItem.playEmptySound(Player, LevelAccessor, BlockPos)` is protected; the access widener opens it. [compiled] 1.21.8: its first parameter is `LivingEntity`. [compiled]

### Data and block entities

- 1.21.x and later: the client ignores a block-entity data packet whose tag is empty (vanilla's handler and NeoForge's `onDataPacket` both check `isEmpty`), so state that clears to "save nothing" must still put something in the update tag or clients keep the old state. 1.20.1 behaves the same: an empty update tag reaches its client as no tag, which the client skips. [recalled; head-shearing fix tested in game on 1.21.1/1.21.4]

### Commands

- 1.20.1: a distant command spawn can return true from `tryAddFreshEntityWithPassengers` while an immediate `getEntity(UUID)` does not return that entity. Treating this lookup as an insertion failure discards accepted distant spawns. [tested in game: fixed-distance cutoff in Minecraft and Animania authoring grids; diagnostic confirmed this branch]

### Forge

- 1.21.4: Forge `ForgeHooks.onPlaceItemIntoWorld` and NeoForge `CommonHooks.onPlaceItemIntoWorld` arm block-snapshot capture around `useOn` for any item but `BucketItem`. After a consuming result they post place events for the captured snapshots; on refusal they restore only the blocks and the held stack, not inventory changes made meanwhile. A `useOn` that uses a block without building must suspend that capture. [recalled]

- Forge and NeoForge `FluidType` have a stack-aware `getSound(FluidStack, SoundAction)` beside `getSound(SoundAction)`. [recalled]

### Architectury and Loom

- With `loom.mixin.useLegacyMixinAp = false` in common and Fabric, common Mixins need no refmap: Loom remaps their targets in the Fabric production JAR, and Forge and NeoForge run on Mojang names. Forge registers a common Mixin config through `loom.forge.mixinConfig` and the production JAR's `MixinConfigs` manifest attribute; NeoForge through a `[[mixins]]` entry in `neoforge.mods.toml`. [setup copied from this project's 1.21.4 and 1.21.11, same Loom version; not yet run on 1.21.8]

- 1.21.8: Loom cannot convert the widener into a Forge jar that already contains an `accesstransformer.cfg`, so a Forge module that needs its own access-transformer entries must mirror the common widener's entries there instead. [tested]
