package com.github.crittscott.somebuckets.platform;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.protection.ProtectionContext;
import com.github.crittscott.somebuckets.protection.Protections;
import com.github.crittscott.somebuckets.util.StoredFluid;
import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import javax.annotation.Nullable;

/**
 * Loader-specific primitives used by the shared {@code FluidTransactions} and {@code HeldTransfers}
 * orchestration and by shared bucket items directly. This interface is the whole server-side loader
 * surface: the dispenser's automation player, sided block fluid stores, arbitrary-fluid world
 * placement, per-fluid fill/empty sounds, fluid presentation, held-container fluid moves,
 * item-inventory detection, the item pickup and toss events, the player block-break check, checked
 * world placement, block interactions run from {@code useOn}, and the Forge {@code FillBucketEvent}
 * carve-out.
 *
 * <p>World-operation methods are called on both logical sides. Unless stated otherwise, a {@code
 * true} result means an accepted client prediction or a completed server operation; {@code false}
 * means the operation was rejected without changing bucket or world state. The server is
 * authoritative. Keep signatures in vanilla and {@link StoredFluid} terms; convert loader-native
 * fluid values at the loader boundary.
 */
public interface BucketOperations {
    /** Stable identity used by dispenser-owned actions on every loader. */
    GameProfile DISPENSER_PROFILE =
            new GameProfile(
                    UUID.nameUUIDFromBytes(
                            (SomeBuckets.MODID + ":dispenser").getBytes(StandardCharsets.UTF_8)),
                    "[SomeBuckets]");

    /**
     * A loader-native fluid store exposed by one block face, in millibuckets. A simulated call
     * changes nothing; an executed call commits at once. Common code owns the transaction around
     * it: preview, protection, the bucket side, and observability.
     */
    interface BlockFluidStore {
        /**
         * The fluids the store may yield, in the order it offers them. Only identity and variant
         * are meaningful; amounts are not. Empty when the store holds no fluid.
         *
         * @return the offered fluid identities and variants in offer order, or an empty list
         */
        List<StoredFluid> offered();

        /**
         * Removes up to {@code request.amount()} of exactly {@code request}'s variant.
         *
         * @param request the fluid variant and maximum amount to remove
         * @param simulate whether to simulate the drain rather than execute it
         * @return the fluid removed, or {@link StoredFluid#EMPTY}
         */
        StoredFluid drain(StoredFluid request, boolean simulate);

        /**
         * Inserts up to {@code offered.amount()} of {@code offered}.
         *
         * @param offered the fluid variant and maximum amount to insert
         * @param simulate whether to simulate the fill rather than execute it
         * @return the millibuckets accepted
         */
        int fill(StoredFluid offered, boolean simulate);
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
     * @param operations the loader implementation to install
     */
    static void install(BucketOperations operations) {
        Holder.instance = operations;
    }

    /**
     * Returns the installed loader implementation.
     *
     * @return the loader implementation installed by {@link #install}
     */
    static BucketOperations get() {
        return Holder.instance;
    }

    /**
     * Returns the level's stable fake player that dispensers act as. Server-only.
     *
     * @param level server level the automation acts in
     * @return the loader's automation player for that level
     */
    ServerPlayer automationPlayer(ServerLevel level);

    // ---- Held transfer ----

    /**
     * One held-container fluid move: the fluid moved and both containers as they stand afterward. A
     * Some Buckets container is edited in place and reported as the same stack; a foreign container
     * may be reported as a different stack, such as a filled bucket for an empty one.
     *
     * @param fluid the fluid and amount moved
     * @param from the source container after the move
     * @param to the destination container after the move
     */
    record HeldMove(StoredFluid fluid, ItemStack from, ItemStack to) {}

    /**
     * Moves as much fluid as the pair allows from one one-count container item to another through
     * the loader's item fluid storage. At least one side is a Big, Huge, or Source Bucket.
     *
     * @param unlimited whether {@code from} is an assigned, allowed Source Bucket, which fills
     *     {@code to} to capacity with its fluid without depleting
     * @param from the one-count source container
     * @param to the one-count destination container
     * @return the move, or {@code null} when nothing moved and neither stack changed
     */
    @Nullable
    HeldMove moveHeldFluid(ItemStack from, ItemStack to, boolean unlimited);

    /**
     * Whether {@code stack} exposes item fluid storage that currently holds fluid.
     *
     * @param stack the item stack whose fluid storage is checked
     * @return whether the stack exposes item fluid storage that currently holds fluid
     */
    boolean holdsFluid(ItemStack stack);

    /**
     * The loader's shared milk fluid when another mod has enabled it, or {@code null}. Buckets hold
     * milk in their own milk mode and exchange it with fluid storage as this fluid.
     *
     * @return the enabled loader milk fluid, or {@code null} if none is enabled
     */
    @Nullable
    Fluid milkFluid();

    // ---- Block fluid storage and container discovery ----

    /**
     * Returns the loader fluid store the block at {@code pos} exposes on {@code face}. Vanilla
     * cauldrons never report one, since {@code Cauldrons} owns them on every loader. A present
     * store owns the interaction even when it refuses.
     *
     * @param level the level containing the block
     * @param pos the block position
     * @param face the block face on which to query storage
     * @return the store, or {@code null} when the face exposes none
     */
    @Nullable
    BlockFluidStore blockFluidStore(Level level, BlockPos pos, Direction face);

    /**
     * Tests whether the stack exposes a loader-native item-inventory handler (backpacks, pouches,
     * crates). Junk and Trash Bucket intake consults this so a modded portable container is refused
     * even when it leaves {@link net.minecraft.world.item.Item#canFitInsideContainerItems()} set.
     *
     * @param stack the item stack to inspect for an item-inventory handler
     * @return {@code true} when the stack exposes an item-inventory handler
     */
    boolean carriesItemContainer(ItemStack stack);

    /**
     * Posts the loader's player item-pickup event, which item filters and claim mods use to veto a
     * player collecting a dropped item. Junk and Trash Bucket intake by a real player consults this
     * before taking from {@code entity}.
     *
     * @param entity the dropped item entity being collected
     * @param player the player collecting the item
     * @return {@code false} when a listener denies the pickup
     */
    boolean allowsItemPickup(ItemEntity entity, Player player);

    /**
     * Posts the loader's post-pickup event after a real player's Junk or Trash Bucket intake has
     * shrunk {@code entity}'s stack, as vanilla pickup does before the entity is discarded. Fabric
     * has no such event.
     *
     * @param original copy of the entity's stack before intake
     * @param count number of items collected
     * @param player real player collecting the items
     * @param entity item entity whose stack was collected
     */
    void afterItemPickup(Player player, ItemEntity entity, ItemStack original, int count);

    /**
     * Throws {@code stack} from {@code player} the way the drop-item key does, posting the loader's
     * toss event where one exists.
     *
     * @param player player throwing the stack
     * @param stack stack to throw
     * @return {@code true} when the stack entered the world; {@code false} when nothing was thrown,
     *     including a cancelled toss
     */
    boolean tossFromPlayer(Player player, ItemStack stack);

    // ---- Protection events ----

    /**
     * Posts the loader's block-break check for a real player removing the fluid or block at {@code
     * pos}, the event claim and protection mods observe. Server-only.
     *
     * @param level server level containing the target
     * @param player real player attempting removal
     * @param pos position of the fluid or block to remove
     * @return {@code false} when a listener denies the removal
     */
    boolean permitsBlockBreak(ServerLevel level, ServerPlayer player, BlockPos pos);

    /**
     * Runs {@code place}, one world placement at {@code pos} against {@code face}, under the
     * loader's block-place check for a real player on the server, so claim and protection mods
     * judge the block actually placed. A refused placement leaves the world unchanged. Automation
     * and client prediction run {@code place} unchecked, as vanilla dispensers post no check.
     * Callers debit the bucket only after success.
     *
     * @param place performs the placement, returning {@code false} when it did not happen
     * @param level level in which to place
     * @param context actor and hand used for the placement
     * @param pos placement position
     * @param face face against which placement is attempted
     * @return {@code true} when the placement happened and stands
     */
    boolean placeChecked(
            Level level,
            ProtectionContext context,
            BlockPos pos,
            Direction face,
            BooleanSupplier place);

    /**
     * Runs {@code action}, a block interaction from {@code useOn} that vanilla dispatch already
     * authorized as block use, so the loader does not treat its block changes as an item placement.
     * Forge and NeoForge suspend, on the server, the block-snapshot recording they arm around
     * {@code useOn}; Fabric has no such recording and just runs the action.
     *
     * @param level level in which the interaction occurs
     * @param action authorized block interaction to run
     * @return what {@code action} returns
     */
    boolean asBlockInteraction(Level level, BooleanSupplier action);

    /**
     * Forge-only lazy pre-dispatch hook firing {@code FillBucketEvent}. NeoForge and Fabric return
     * {@code null} without resolving {@code hit}. Common code treats {@code null} as "continue
     * normal bucket processing". Only cancellation is honored; a listener cannot substitute a
     * filled bucket for a Some Buckets item. The supplier may return {@code null} when no block
     * operation should be announced.
     *
     * @param player player using the bucket
     * @param level level of the bucket use
     * @param stack bucket stack being used
     * @param hit supplier of the block hit; may return {@code null} when no block operation should
     *     be announced
     * @return {@link InteractionResult#FAIL} when a Forge listener cancelled the use, or {@code
     *     null} to continue
     */
    @Nullable
    InteractionResult beforeWorldBucketUse(
            Player player, Level level, ItemStack stack, Supplier<BlockHitResult> hit);

    // ---- Saved-data migration ----

    /**
     * Whether this loader's 1.21.1 release saved a stored fluid's variant as the loader's native
     * raw tag rather than an encoded component patch. Only Forge does, because its fluid stack
     * carried a free-form tag; NeoForge and Fabric return {@code false}.
     *
     * @return whether the released fluid variant used a loader-native raw tag
     */
    boolean releasedFluidVariantIsRawTag();

    // ---- Fluid presentation ----

    /**
     * The loader-native display name for the stored fluid and its variant payload.
     *
     * @param fluid stored fluid and variant to name
     * @return the loader-native display name
     */
    Component fluidDisplayName(StoredFluid fluid);

    /**
     * The bucket fill sound the loader declares for {@code fluid}, or empty when it declares none.
     *
     * @param fluid stored fluid whose fill sound is requested
     * @return the declared fill sound, or an empty optional
     */
    Optional<SoundEvent> fillSound(StoredFluid fluid);

    /**
     * The pickup sound {@code pickup} declares for {@code state}, through the loader's state-aware
     * lookup where one exists.
     *
     * @param pickup block pickup whose sound is requested
     * @param state block state used for the lookup
     * @return the pickup sound, if declared
     */
    Optional<SoundEvent> pickupSound(BucketPickup pickup, BlockState state);

    /**
     * The bucket empty sound the loader declares for {@code fluid}, or empty when it declares none.
     *
     * @param fluid stored fluid whose empty sound is requested
     * @return the declared empty sound, or an empty optional
     */
    Optional<SoundEvent> emptySound(StoredFluid fluid);

    // ---- Arbitrary fluid world placement ----

    /**
     * Places one bucket-volume of {@code stored} into the world honoring the loader's vaporization,
     * block-state, and empty-sound rules. Checks {@link Protections#mayModify}, places through
     * {@link #placeChecked}, emits the fluid-place game event, and on server success debits a
     * finite bucket while leaving a Source Bucket unchanged.
     *
     * @param allowFaceOffset whether an unusable clicked position may resolve to the neighbor
     * @param level level in which to place the fluid
     * @param hit block hit used to resolve the placement target
     * @param stack bucket stack supplying the fluid
     * @param context actor and hand used for protection checks
     * @param stored stored fluid and variant to place
     * @return {@code true} for an accepted client prediction or a completed server placement
     */
    boolean placeArbitraryFluid(
            Level level,
            BlockHitResult hit,
            ItemStack stack,
            ProtectionContext context,
            StoredFluid stored,
            boolean allowFaceOffset);

    /**
     * Resolves the position an arbitrary-fluid placement would target without checking protection
     * or changing state.
     *
     * @param allowFaceOffset whether placement may target the neighbor along the clicked face
     * @param level level in which placement would occur
     * @param hit block hit used to resolve the target
     * @param stack bucket stack used for placement
     * @param player player associated with the placement
     * @param hand hand used for the placement
     * @param stored stored fluid and variant to place
     * @return the candidate target; placement is not guaranteed to succeed there
     */
    BlockPos resolveArbitraryPlaceTarget(
            Level level,
            BlockHitResult hit,
            ItemStack stack,
            Player player,
            InteractionHand hand,
            StoredFluid stored,
            boolean allowFaceOffset);
}
