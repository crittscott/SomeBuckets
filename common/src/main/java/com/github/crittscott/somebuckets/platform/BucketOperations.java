package com.github.crittscott.somebuckets.platform;

import com.github.crittscott.somebuckets.protection.ProtectionAction;
import com.github.crittscott.somebuckets.protection.ProtectionContext;
import com.github.crittscott.somebuckets.util.StoredFluid;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;

import java.util.function.BooleanSupplier;

import javax.annotation.Nullable;

/**
 * Loader-specific fluid primitives used by the shared {@code BBFluidLogic} / {@code SBFluidLogic}
 * orchestration and by shared bucket items directly. This interface is the whole loader surface of
 * the fluid subsystem: a sided block-storage probe and one-unit move, vanilla water/lava cauldron
 * transitions, arbitrary-fluid world placement, per-fluid fill/empty sounds, native powder-snow
 * placement finalization, fluid presentation, the milk cure, the aquatic Mob Bucket water pair,
 * held-container transfer, and the Forge {@code FillBucketEvent} carve-out.
 *
 * <p>World-operation methods are called on both logical sides. Unless stated otherwise, a {@code
 * true} result means an accepted client prediction or a completed server operation; {@code false}
 * means the operation was rejected without changing bucket or world state. The server is
 * authoritative. Keep signatures in vanilla and {@link StoredFluid} terms; convert loader-native
 * fluid values at the loader boundary.
 */
public interface BucketOperations {
    /** Read-only classification of the exact block targeted by an assigned Source Bucket. */
    enum SourceTarget {
        /** One bucket-volume of the assigned fluid can be removed from the target. */
        MATCHING_FLUID,
        /** Fluid is present, but it is different or cannot be collected as one bucket-volume. */
        BLOCKING_FLUID,
        /** The target contains no fluid, so normal Source Bucket placement may be attempted. */
        NO_FLUID
    }

    /**
     * Outcome of dispatching a fluid operation to a sided block fluid store. A present store owns
     * the interaction even when it refuses, so common code falls back to world handling only for
     * {@link #NO_STORE}.
     */
    enum BlockFluidOutcome {
        /** The clicked face exposes no fluid store; world fallback is permitted. */
        NO_STORE,
        /** A fluid store exists but cannot complete the requested operation. */
        REFUSED,
        /** The store accepted the preview or completed the server transaction. */
        SUCCESS;

        /** Whether a block store, rather than world fallback, owns this operation.
         *
         * @return whether a block store handled the operation
         */
        public boolean handled() {
            return this != NO_STORE;
        }

        /** Whether the block store accepted the operation.
         *
         * @return whether the operation succeeded
         */
        public boolean succeeded() {
            return this == SUCCESS;
        }
    }

    /** Checks the native player break hook before a direct world removal.
     *
     * @param level the world
     * @param player the player
     * @param pos the block position
     * @return whether the block break is permitted
     */
    boolean permitsBlockBreak(ServerLevel level, ServerPlayer player, BlockPos pos);

    /** Checks the native player pickup hook where the loader exposes one.
     *
     * @param item the item
     * @param player the player
     * @return whether item pickup is permitted
     */
    boolean allowsItemPickup(ItemEntity item, ServerPlayer player);

    /** Runs a fluid placement, with rollback on loaders that offer a native place veto.
     *
     * @param context the protection context
     * @param face the targeted face
     * @param fluid the fluid
     * @param level the world
     * @param place the place
     * @param pos the block position
     * @return whether placement succeeded
     */
    default boolean placeFluidChecked(
            Level level,
            ProtectionContext context,
            BlockPos pos,
            Direction face,
            Fluid fluid,
            BooleanSupplier place) {
        return place.getAsBoolean();
    }

    /** Holds the loader-installed implementation without forcing eager platform initialization. */
    final class Holder {
        // The loader installs the implementation during mod bootstrap before common item
        // operations.
        @SuppressWarnings("NullAway.Init")
        private static BucketOperations instance;

        private Holder() {}
    }

    /**
     * Installs the loader implementation used by common item code, replacing any previous instance.
     * Called once during single-threaded mod bootstrap.
      *
      * @param operations the operations
     */
    static void install(BucketOperations operations) {
        Holder.instance = operations;
    }

    /** Returns the installed loader implementation.
     *
     * @return the result of get
     */
    static BucketOperations get() {
        return Holder.instance;
    }

    // ---- Held transfer ----

    /**
     * Transfers compatible content between the two held stacks, trying {@code bucket} to {@code
     * other} before the reverse direction.
     *
     * @return {@code true} if at least one content transfer was accepted
      *
      * @param bucket the bucket
      * @param bucketHand the bucket hand
      * @param level the world
      * @param other the other
      * @param otherHand the other hand
      * @param player the player
     */
    boolean tryHeldTransfer(
            Level level,
            Player player,
            InteractionHand bucketHand,
            ItemStack bucket,
            InteractionHand otherHand,
            ItemStack other);

    // ---- Block storage and container discovery ----

    /**
     * Tests whether the specified block face exposes loader fluid storage.
     *
     * @return {@code true} when storage exists, whether or not it can accept the current operation
      *
      * @param face the targeted face
      * @param level the world
      * @param pos the block position
     */
    boolean hasBlockStorage(Level level, BlockPos pos, Direction face);

    /**
     * Tests whether the stack exposes a loader-native item-inventory handler (backpacks, pouches,
     * crates). Junk and Trash Bucket intake consults this so a modded portable container is refused
     * even when it leaves {@link net.minecraft.world.item.Item#canFitInsideContainerItems()} set.
     *
     * @return {@code true} when the stack carries a loader-native item inventory
      *
      * @param stack the item stack
     */
    boolean carriesItemContainer(ItemStack stack);

    // ---- Forge FillBucketEvent carve-out ----

    /**
     * Whether this loader fires a world bucket-use event, so shared item code should pre-resolve
     * the affected block and call {@link #beforeWorldBucketUse}. Only Forge does; NeoForge and
     * Fabric return {@code false}.
      *
      * @return whether the loader fires the world bucket event
     */
    boolean firesWorldBucketEvent();

    /**
     * Forge-only pre-dispatch hook firing {@code FillBucketEvent}. NeoForge and Fabric return
     * {@code null}. Common code treats {@code null} as "continue normal bucket processing".
     *
     * @return the final interaction result when a Forge listener claimed the interaction, or {@code
     *     null} to continue
      *
      * @param hit the block hit result
      * @param level the world
      * @param player the player
      * @param stack the item stack
     */
    @Nullable
    InteractionResultHolder<ItemStack> beforeWorldBucketUse(
            Player player, Level level, ItemStack stack, BlockHitResult hit);

    // ---- Effects ----

    /** Removes the effects drinking a vanilla milk bucket removes on this loader. Server-only.
     *
     * @param entity the entity
     */
    void cureAsMilk(LivingEntity entity);

    // ---- Fluid presentation ----

    /** The loader-native display name for the stored fluid and its variant payload.
     *
     * @param fluid the fluid
     * @return the result of fluid display name
     */
    Component fluidDisplayName(StoredFluid fluid);

    /**
     * Resolves the loader-native RGB tint for a stored fluid.
     *
     * @param fallback color returned when the loader has no tint for the fluid
     * @return the loader tint, or {@code fallback}
      *
      * @param fluid the fluid
     */
    int fluidColor(StoredFluid fluid, int fallback);

    /** The loader-resolved bucket fill sound for {@code fluid}.
     *
     * @param fluid the fluid
     * @return the result of fill sound
     */
    SoundEvent fillSound(StoredFluid fluid);

    /** The loader-resolved bucket empty sound for {@code fluid}.
     *
     * @param fluid the fluid
     * @return the result of empty sound
     */
    SoundEvent emptySound(StoredFluid fluid);

    // ---- Mob Bucket aquatic water ----

    /**
     * Removes one source-water block for aquatic mob capture through the loader's native world
     * pickup contract, including its sound and fluid-pickup game event.
     *
     * @return {@code true} when the block gave up its water or the client predicted it
      *
      * @param expected the expected
      * @param level the world
      * @param player the player
      * @param pos the block position
     */
    boolean takeAquaticSourceWater(
            Level level, BlockPos pos, StoredFluid expected, @Nullable Player player);

    /**
     * Places one water source at {@code pos} for a released aquatic Mob Bucket mob through the
     * loader's native fluid-placement contract, checking {@link ProtectionAction#FLUID_EDIT}
     * authorization itself and including the applicable sound and fluid-place game event.
     *
     * @return {@code true} when the water was placed or evaporated in an ultra-warm dimension
      *
      * @param context the protection context
      * @param face the targeted face
      * @param level the world
      * @param pos the block position
      * @param stack the item stack
     */
    boolean placeAquaticSourceWater(
            Level level, BlockPos pos, ItemStack stack, ProtectionContext context, Direction face);

    // ---- Sided block fluid storage ----

    /**
     * Read-only preview of whether a finite bucket could take one bucket-volume from a sided block
     * store at the hit. Protection is not evaluated and no state changes.
      *
      * @param hit the block hit result
      * @param level the world
      * @param stack the item stack
      * @return the result of preview block take
     */
    BlockFluidOutcome previewBlockTake(Level level, BlockHitResult hit, ItemStack stack);

    /**
     * Attempts to take one bucket-volume from a sided block store into the bucket, checking {@link
     * ProtectionAction#BLOCK_INTERACT} and, on server success, crediting the bucket (a finite
     * bucket) or assigning it (an empty Source Bucket). A present store owns dispatch even when it
     * refuses.
     *
     * @param asSource whether the acting bucket is a Source Bucket
      *
      * @param context the protection context
      * @param hit the block hit result
      * @param level the world
      * @param stack the item stack
      * @return the result of block take
     */
    BlockFluidOutcome blockTake(
            Level level,
            BlockHitResult hit,
            ItemStack stack,
            ProtectionContext context,
            boolean asSource);

    /**
     * Attempts to place one bucket-volume from the bucket into a sided block store, checking {@link
     * ProtectionAction#BLOCK_INTERACT} and, on server success, debiting a finite bucket while
     * leaving a Source Bucket unchanged. A present store owns dispatch even when it refuses.
     *
     * @param asSource whether the acting bucket is a Source Bucket
      *
      * @param context the protection context
      * @param hit the block hit result
      * @param level the world
      * @param stack the item stack
      * @return the result of block place
     */
    BlockFluidOutcome blockPlace(
            Level level,
            BlockHitResult hit,
            ItemStack stack,
            ProtectionContext context,
            boolean asSource);

    /**
     * Classifies a present sided block store for an assigned Source Bucket without checking
     * protection or mutating either side.
     *
     * @return the classification, or {@code null} when no sided store is present
      *
      * @param hit the block hit result
      * @param level the world
      * @param stack the item stack
     */
    @Nullable
    SourceTarget classifyBlockTarget(Level level, BlockHitResult hit, ItemStack stack);

    // ---- Vanilla water/lava cauldron transitions ----

    /**
     * Drains one bucket-volume of {@code fluid} (water or lava) from a full cauldron at {@code pos}
     * into the bucket, emptying the cauldron. Checks {@link ProtectionAction#BLOCK_INTERACT}, plays
     * the fill sound, and on server success credits a finite bucket while leaving a Source Bucket
     * unchanged. Loaders that expose vanilla cauldrons as sided fluid storage return {@code false}
     * here and rely on {@link #blockTake}.
     *
     * @return {@code true} when the transition happened
      *
      * @param context the protection context
      * @param face the targeted face
      * @param fluid the fluid
      * @param level the world
      * @param pos the block position
      * @param stack the item stack
     */
    boolean cauldronTake(
            Level level,
            BlockPos pos,
            Direction face,
            ItemStack stack,
            Fluid fluid,
            ProtectionContext context);

    /**
     * Fills an empty cauldron at {@code pos} to a full {@code fluid} (water or lava) cauldron from
     * the bucket. Checks {@link ProtectionAction#BLOCK_INTERACT}, plays the empty sound, and on
     * server success debits a finite bucket while leaving a Source Bucket unchanged. Loaders that
     * expose vanilla cauldrons as sided fluid storage return {@code false} here and rely on {@link
     * #blockPlace}.
     *
     * @return {@code true} when the transition happened
      *
      * @param context the protection context
      * @param face the targeted face
      * @param fluid the fluid
      * @param level the world
      * @param pos the block position
      * @param stack the item stack
     */
    boolean cauldronPlace(
            Level level,
            BlockPos pos,
            Direction face,
            ItemStack stack,
            Fluid fluid,
            ProtectionContext context);

    // ---- Arbitrary fluid world placement ----

    /**
     * Places one bucket-volume of {@code stored} into the world honoring the loader's vaporization,
     * block-state, and empty-sound rules. Checks {@link ProtectionAction#FLUID_EDIT} (and {@link
     * ProtectionAction#BLOCK_EDIT} when a replaceable block would be destroyed), emits the
     * fluid-place game event, and on server success debits a finite bucket while leaving a Source
     * Bucket unchanged.
     *
     * @param asSource whether the acting bucket is a Source Bucket
     * @param allowFaceOffset whether an unusable clicked position may resolve to the neighbor
     * @return {@code true} for an accepted client prediction or a completed server placement
      *
      * @param context the protection context
      * @param hit the block hit result
      * @param level the world
      * @param stack the item stack
      * @param stored the stored
     */
    boolean placeArbitraryFluid(
            Level level,
            BlockHitResult hit,
            ItemStack stack,
            ProtectionContext context,
            StoredFluid stored,
            boolean asSource,
            boolean allowFaceOffset);

    /**
     * Resolves the position an arbitrary-fluid placement would target without checking protection
     * or changing state.
     *
     * @param allowFaceOffset whether placement may target the neighbor along the clicked face
     * @return the candidate target; placement is not guaranteed to succeed there
      *
      * @param hand the hand
      * @param hit the block hit result
      * @param level the world
      * @param player the player
      * @param stack the item stack
      * @param stored the stored
     */
    BlockPos resolveArbitraryPlaceTarget(
            Level level,
            BlockHitResult hit,
            ItemStack stack,
            @Nullable Player player,
            InteractionHand hand,
            StoredFluid stored,
            boolean allowFaceOffset);

    // ---- Powder snow ----

    /**
     * Places one stored powder-snow block. The loader builds the {@code BlockPlaceContext} (whose
     * constructor is not accessible to common), honors {@code allowFaceOffset}, checks {@link
     * ProtectionAction#BLOCK_EDIT} at the resolved position, runs {@link
     * net.minecraft.world.item.BlockItem#place} on {@link
     * net.minecraft.world.item.Items#POWDER_SNOW_BUCKET} with its own block-place-event and
     * rollback behavior, and on server success debits one unit. The caller has already guarded mode
     * and a positive unit count.
     *
     * @param allowFaceOffset whether an unusable clicked position may resolve to the neighbor
     * @return {@code true} for an accepted client prediction or a committed server placement
      *
      * @param context the protection context
      * @param hit the block hit result
      * @param level the world
      * @param stack the item stack
     */
    boolean placeStoredPowder(
            Level level,
            BlockHitResult hit,
            ItemStack stack,
            ProtectionContext context,
            boolean allowFaceOffset);
}
