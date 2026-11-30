# Some Buckets platform notes

Facts recorded for this checkout, Minecraft 1.21.1. Evidence labels retain their original scope. Read platform-notes.md for the shared platform facts.

## For modkit

Additional platform and integration evidence retained by this mod; the owner may move general facts into modkit. These records do not override the active build files.

### Rendering

- 1.21.1 Forge and NeoForge: a model that implements `BakedModel` directly, rather than extending the loader's `BakedModelWrapper`, gets the loader's interface defaults: `getRenderPasses` returns the model itself, `applyTransform` applies `getTransforms()` and returns the model, and the `ModelData`/`RenderType` `getQuads` falls back to the three-argument one. The shared Junk Bucket foreground model relies on this. [recalled]

- 1.21.1: `FastColor.ARGB32` and `FastColor.ABGR32` provide channel getters, and `ARGB32` provides `color(a, r, g, b)` and per-channel `multiply`; `NativeImage.getPixelRGBA` returns ABGR. `SpriteSource.TEXTURE_ID_CONVERTER.idToFile` maps a sprite id to its `textures/<path>.png` file. `Mth.lerp(delta, start, end)` takes the fraction first. [recalled]

### Interaction and items

- 1.21.1: `ItemUtils.createFilledResult(empty, player, filled)` takes one item from the empty stack and adds the filled one to the inventory, dropping it when nothing fits, and returns the filled one only when the empty stack ran out; for a creative player it leaves the empty stack alone and adds the filled one unless an identical stack is already in the inventory. [recalled]

- 1.21.1: `Player.interactOn` hands a creative player's `interactLivingEntity` a copy of the held stack, so a change to that stack reaches the hand only when written back. [recalled]

- 1.21.1: a cauldron interaction that returns `PASS_TO_DEFAULT_BLOCK_INTERACTION` lets dispatch continue to the held item's `useOn` and then `use`, and the whole block step, interaction map included, is skipped when `isSecondaryUseActive()` and either hand holds an item. [recalled]

### Data and block entities

- 1.21.1: `ByteBufCodecs.COMPOUND_TAG` reads each tag under its own NBT size accounter (about 2 MiB), so one oversized compound inside an item component disconnects the receiving client. [recalled]

- 1.21.1: `Resource.sourcePackId()` names the pack a resource came from. [recalled]

### Commands

- 1.20.1: a distant command spawn can return true from `tryAddFreshEntityWithPassengers` while an immediate `getEntity(UUID)` does not return that entity. Treating this lookup as an insertion failure discards accepted distant spawns. [tested in game: fixed-distance cutoff in Minecraft and Animania authoring grids; diagnostic confirmed this branch]

### Forge

- 1.21.1: Forge fires `PlayerDestroyItemEvent` from `hurtAndBreak` itself, but not from `ItemStack.consume`, so a mod path that uses up a stack calls `ForgeEventFactory.onPlayerDestroyItem(Player, ItemStack, InteractionHand)`. [the first half is tested by a Forge gametest; the method signature is recalled]

- 1.21.1 Forge and NeoForge: an item fluid capability edits the stack it was obtained from in place, so a fill on a multi-item stack applies to every item; the loaders' own bucket handlers fill only a one-item stack. [recalled]

- 1.21.1 Forge: `ModList.get().getModContainerById(id)` gives the container whose `getModInfo().getVersion()` is the mod version; NeoForge passes the `ModContainer` to the mod constructor. [recalled]

- 1.21.1 Forge: `LivingEntity.curePotionEffects(ItemStack)` and curative items do not exist (compile failure); milk removes every effect as in vanilla. [compiled]

- 1.21.1: container block items such as `Items.CHEST` carry an empty `DataComponents.CONTAINER` by default, and Fabric exposes `ItemStorage.ITEM` for them, so a presence test treats every chest as a filled container. [inferred from a gametest failure]

- A living entity's look ray (`pick`, `getViewVector`) follows `yHeadRot`, not `getYRot()`; aiming a synthetic player needs both. [inferred from a gametest failure]

- 1.21.1 NeoForge: the milk bucket cures through `LivingEntity.removeEffectsCuredBy(EffectCures.MILK)`; `MobEffectInstance.getCures()` is the instance's mutable cure set. [recalled]

- 1.21.1 Forge and NeoForge: `FluidType.getSound(FluidStack, SoundAction)` is the stack-aware sound lookup beside `getSound(SoundAction)`. Forge's `IForgeItem.getBurnTime(ItemStack, RecipeType)` returns -1 for "use the vanilla fuel map"; NeoForge's must not be negative. [recalled]

- 1.21.1 NeoForge exposes vanilla empty, water, and lava cauldrons through `Capabilities.FluidHandler.BLOCK`; Forge exposes no cauldron capability. [recalled]

### Fabric

- Fabric API's GameTest run flag writes a JUnit-style report when given a report file. [tested on 1.20.1]

- 1.21.1: Fabric Transfer API exposes vanilla empty, water, and lava cauldrons as `FluidStorage.SIDED` storage, but not powder snow cauldrons. [recalled]

### Architectury and Loom

- 1.21.1: Loom writes every Forge userdev template into one launch-injector config, and the unused `dataClient` template produces a `dataclient` section the bundled injector cannot parse, so a build that never runs it removes that template before the config is written. [tested]

- 1.21.1: Loom advertises every declared development mod during data runs, including a GameTest support mod, so `runData` needs that source set's classes and metadata built first. [tested]
