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

### Loom build configuration

- 26.2, Loom 1.17.493: Groovy property access `loom.forge` resolves to a Boolean, so it cannot receive `mixinConfig`. Register the common Mixin through the `loom { forge { mixinConfig ... } }` configuration DSL. [source: managed Forge build DSL and the matching 26.1 mod-owned registration; direct property access rejected during 26.2 Gradle configuration]

- 26.2, Fabric API 0.161.0+26.2: the server interaction hook constructs a non-null `EntityHitResult` from the packet location and target position before invoking `UseEntityCallback`. The ordinary entity-interaction fixture supplies the same non-null hit shape at zero local offset. [published Fabric API source: https://raw.githubusercontent.com/FabricMC/fabric/0.161.0%2B26.2/fabric-events-interaction-v0/src/main/java/net/fabricmc/fabric/mixin/event/interaction/ServerGamePacketListenerImplMixin.java]

### Native development mod membership

- 26.2: Forge and NeoForge native data launchers require the common Mixin resource in the declaring main mod. A loader-only `loom.mods.main` composite failed on both loaders despite the common resources being processed. This mod has no Architectury imports or `@ExpectPlatform` stubs; development runs register common main with the loader main source set and remove the separate development-common inheritance, retaining compilation and production bundling. [source: common Java sources and mod-owned build scripts; runtime failure: `.validation/runs/20261203T140109974Z-59cb21/data.log`; the matching 26.1 configuration is supporting evidence; current 26.2 validation outcomes belong to the pilot record]
