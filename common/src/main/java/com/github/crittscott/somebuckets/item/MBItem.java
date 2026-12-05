package com.github.crittscott.somebuckets.item;

import com.github.crittscott.somebuckets.SomeBuckets;
import com.github.crittscott.somebuckets.fluid.FluidTransactions;
import com.github.crittscott.somebuckets.interaction.HeldTransfers;
import com.github.crittscott.somebuckets.protection.ProtectionContext;
import com.github.crittscott.somebuckets.protection.Protections;
import com.github.crittscott.somebuckets.util.BucketState;

import io.netty.buffer.Unpooled;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Bucketable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;
import java.util.function.Consumer;

import javax.annotation.Nullable;

/**
 * FIFO storage for full mob snapshots, limited to one exact entity type per bucket. Capture appends
 * an eligible live mob only after authorization; release recreates the oldest snapshot and removes
 * it from storage only after the entity enters the world.
 */
public class MBItem extends SomeBucketItem {
    /**
     * Largest network encoding of one captured mob, in bytes. Keeps a full bucket, and a shulker
     * box of full buckets, well below the client's per-tag NBT limit, and so also stops a mob
     * carrying a filled Mob Bucket from nesting buckets without bound.
     */
    public static final int MAX_SNAPSHOT_BYTES = 8 * 1024;

    /**
     * Creates a Mob Bucket.
     *
     * @param properties base item properties
     */
    public MBItem(Properties properties) {
        super(properties.rarity(Rarity.RARE));
    }

    /**
     * Reports whether an entity may be stored in a Mob Bucket at all, independent of what the
     * bucket already holds.
     *
     * @param entity candidate entity
     * @return {@code false} for players and other non-{@link Mob} living entities, types that
     *     cannot be serialized, blacklisted types, and entities involved in a ride or a leash (the
     *     other half of the pair is not part of the snapshot), and small or primed sulfur cubes
     */
    public static boolean canCapture(Entity entity) {
        if (!(entity instanceof Mob mob)) return false;
        if (mob.isRemoved()) return false;
        if (!mob.getType().canSerialize()) return false;
        if (BuiltInRegistries.ENTITY_TYPE
                .wrapAsHolder(mob.getType())
                .is(BucketDefinitions.MB_BLACKLIST)) return false;
        if (mob instanceof SulfurCube cube && (cube.isBaby() || cube.isPrimed())) return false;
        return !mob.isPassenger() && !mob.isVehicle() && !mob.isLeashed();
    }

    /**
     * Reports whether {@code actor} may take {@code mob} away from its owner. An owned mob, such as
     * a tamed pet or horse, may be captured only by its owning player; automation captures no owned
     * mob.
     *
     * @param mob candidate mob
     * @param actor acting real player, or {@code null} for automation
     * @return {@code true} when the mob has no owner or {@code actor} is its owner
     */
    public static boolean mayCaptureAs(Mob mob, @Nullable Player actor) {
        if (!(mob instanceof OwnableEntity ownable)) return true;
        EntityReference<?> owner = ownable.getOwnerReference();
        return owner == null || (actor != null && owner.getUUID().equals(actor.getUUID()));
    }

    /**
     * Reports whether the bucket has room for another snapshot of the exact stored entity type.
     *
     * @param stack bucket stack to inspect
     * @param entityType type the caller wants to add
     * @return {@code true} when the bucket is below {@link
     *     BucketDefinitions#MOB_BUCKET_CAPACITY_MOBS} and either empty or already holding {@code
     *     entityType}
     */
    public static boolean canAccept(ItemStack stack, EntityType<?> entityType) {
        int count = BucketState.getEntityCount(stack);
        if (count >= BucketDefinitions.MOB_BUCKET_CAPACITY_MOBS) return false;
        return count == 0 || BucketState.getCurrentEntityType(stack) == entityType;
    }

    /**
     * Captures one eligible, type-compatible mob after authorizing the supplied interaction face.
     *
     * <p>A water-dwelling mob also takes the water source block it occupies, so a release followed
     * by a recapture cannot generate a free-standing water block. A mob whose saved data would
     * exceed {@link #MAX_SNAPSHOT_BYTES} is refused, and an acting player is told on the action
     * bar.
     *
     * @param stack bucket stack to mutate in place
     * @param mob live mob to capture; discarded on success
     * @param context authorization identity
     * @param face interaction face to authorize against
     * @return {@code true} only after the snapshot is appended and the live mob is discarded;
     *     {@code false} leaves the mob, bucket, and world unchanged
     */
    public static boolean capture(
            ItemStack stack, Mob mob, ProtectionContext context, Direction face) {
        if (!canCapture(mob) || !canAccept(stack, mob.getType())) return false;
        if (!mayCaptureAs(mob, context.player())) return false;
        Level level = mob.level();
        BlockPos pos = mob.blockPosition();
        if (!Protections.mayInteractWithEntity(level, pos)) {
            return false;
        }
        CompoundTag entityTag;
        try (var problems =
                new ProblemReporter.ScopedCollector(mob.problemPath(), SomeBuckets.LOGGER)) {
            TagValueOutput output =
                    TagValueOutput.createWithContext(problems, level.registryAccess());
            mob.saveWithoutId(output);
            if (!problems.isEmpty()) return false;
            entityTag = output.buildResult();
        }
        if (encodedSize(entityTag) > MAX_SNAPSHOT_BYTES) {
            if (context.player() != null) {
                context.player()
                        .sendOverlayMessage(
                                Component.translatable("message.somebuckets.mob_bucket.too_large"));
            }
            return false;
        }
        if (needsWater(mob) && !removeSourceWaterAt(level, pos, stack, context, face)) return false;

        SoundEvent captureSound = pickupSound(mob);
        Identifier entityTypeId = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());

        BucketState.addEntitySnapshot(stack, entityTypeId.toString(), entityTag);
        mob.discard();
        level.playSound(null, pos, captureSound, SoundSource.NEUTRAL, 1.0F, 1.0F);
        if (context.player() instanceof ServerPlayer serverPlayer) {
            CriteriaTriggers.FILLED_BUCKET.trigger(serverPlayer, stack);
        }
        return true;
    }

    /* The size of tag as item packets send it, the measure the client's NBT limit applies to. */
    private static int encodedSize(CompoundTag tag) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buf.writeNbt(tag);
            return buf.readableBytes();
        } finally {
            buf.release();
        }
    }

    /**
     * Selects the capture sound for {@code mob}: a {@link Bucketable} mob reports its own pickup
     * sound, every other mob uses the generic capture sound.
     *
     * @param mob mob about to be captured
     * @return the sound to play on a successful capture
     */
    private static SoundEvent pickupSound(Mob mob) {
        return mob instanceof Bucketable bucketable
                ? bucketable.getPickupSound()
                : SoundEvents.SLIME_ATTACK;
    }

    /**
     * Reports whether a released copy of the entity requires water at its destination.
     *
     * @param entity entity to test
     * @return {@code true} for aquatic entity types and for bucketable mobs other than sulfur cubes
     */
    public static boolean needsWater(Entity entity) {
        if (entity instanceof SulfurCube) return false;
        if (entity instanceof Bucketable) return true;
        return BuiltInRegistries.ENTITY_TYPE
                .wrapAsHolder(entity.getType())
                .is(EntityTypeTags.AQUATIC);
    }

    /* Gives a water-dwelling mob the exact-target water placement used by a vanilla bucket of fish. */
    private static boolean placeWaterFor(
            Level level, BlockPos pos, ItemStack stack, ProtectionContext context, Direction face) {
        if (level.getFluidState(pos).is(FluidTags.WATER)) return true;
        return FluidTransactions.emptyFluid(
                level, context, stack, pos, face, false, FluidTransactions.WATER_UNIT, () -> true);
    }

    /*
     * Removes the water source block at pos, the block the captured mob occupies, through the
     * loader's native pickup contract, authorized for context against face. A non-source or
     * non-water block at pos is left alone. Returns true when there was nothing to remove or removal
     * was authorized and applied; false only when removal was required but denied.
     */
    private static boolean removeSourceWaterAt(
            Level level, BlockPos pos, ItemStack stack, ProtectionContext context, Direction face) {
        if (!level.getFluidState(pos).is(FluidTags.WATER) || !level.getFluidState(pos).isSource())
            return true;
        if (!Protections.mayRemove(level, context, pos, face, stack)) return false;
        return FluidTransactions.takeWorldFluid(
                level, pos, FluidTransactions.WATER_UNIT, context.player());
    }

    /*
     * Plays the release sound at pos: the empty sound of the entity's own mob bucket, so a modded
     * Bucketable mob sounds as its bucket does, or the generic release sound for every other mob. A
     * sulfur cube is released on dry land, so it takes the generic sound, not a water bucket's.
     */
    private static void playReleaseSound(ServerLevel level, BlockPos pos, Entity entity) {
        if (entity instanceof Bucketable bucketable
                && !(entity instanceof SulfurCube)
                && bucketable.getBucketItemStack().getItem() instanceof MobBucketItem bucket) {
            bucket.playEmptySound(null, level, pos);
        } else {
            level.playSound(null, pos, SoundEvents.SLIME_JUMP, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }
    }

    private static boolean isUuidInUse(ServerLevel level, UUID uuid) {
        for (ServerLevel serverLevel : level.getServer().getAllLevels()) {
            Entity existing = serverLevel.getEntity(uuid);
            if (existing != null && !existing.isRemoved()) return true;
        }
        return false;
    }

    /**
     * Attempts to recreate and release the oldest stored mob at {@code pos}.
     *
     * <p>A stored entity-type header that no longer resolves to a registered {@link EntityType}
     * (for example after the mob's mod is removed) is a no-op that preserves the entry. A recreated
     * entity that no longer passes {@link #canCapture(Entity)}, for example because its type was
     * added to the blacklist after capture, is likewise refused and preserved.
     *
     * <p>The recreated entity retains its saved UUID unless that UUID belongs to another loaded
     * entity in any server level, in which case a fresh UUID is chosen. Collision failure and
     * entity-release or required-fluid protection denial preserve the stored entry and destination.
     * The entry is removed only after {@link ServerLevel#addFreshEntity(Entity)} succeeds. Required
     * water is committed before that final insertion; if another mod rejects insertion afterward,
     * the snapshot remains stored but the water is not rolled back. A released mob is marked as
     * moved by the player, as from a vanilla mob bucket, so it does not despawn. A successful
     * release plays the empty sound of the mob's own mob bucket at {@code pos}, or a generic
     * release sound for a mob that has none.
     *
     * @param level server level to release into
     * @param pos destination block
     * @param stack bucket stack to mutate in place
     * @param context authorization identity
     * @param face release direction to authorize against
     * @return {@code true} only after the entity enters the world and the oldest snapshot is
     *     removed
     */
    public static boolean releaseOldest(
            ServerLevel level,
            BlockPos pos,
            ItemStack stack,
            ProtectionContext context,
            Direction face) {
        CompoundTag storedTag = BucketState.copyFirstEntitySnapshot(stack);
        if (storedTag.isEmpty()) return false;

        EntityType<?> entityType = BucketState.getCurrentEntityType(stack);
        if (entityType == null) return false;
        Entity entity = entityType.create(level, EntitySpawnReason.BUCKET);
        if (entity == null) return false;

        try (var problems =
                new ProblemReporter.ScopedCollector(entity.problemPath(), SomeBuckets.LOGGER)) {
            entity.load(TagValueInput.create(problems, level.registryAccess(), storedTag));
            if (!problems.isEmpty()) return false;
        }
        if (!canCapture(entity)) return false;
        // Mark the mob as moved by the player, as vanilla marks one emptied from a mob bucket, so
        // it does not despawn: a Bucketable mob as from a bucket, any other mob as persistent.
        if (entity instanceof Bucketable bucketable) {
            bucketable.setFromBucket(true);
        } else {
            ((Mob) entity).setPersistenceRequired();
        }
        if (isUuidInUse(level, entity.getUUID())) {
            entity.setUUID(UUID.randomUUID());
        }
        Vec3 spawnVec = Vec3.atCenterOf(pos);
        entity.setPos(spawnVec.x, spawnVec.y, spawnVec.z);

        if (!level.noCollision(entity)) return false;
        if (!Protections.mayModify(level, context, pos, face, stack)) {
            return false;
        }
        if (needsWater(entity) && !placeWaterFor(level, pos, stack, context, face)) return false;
        if (!level.addFreshEntity(entity)) return false;
        level.gameEvent(context.player(), GameEvent.ENTITY_PLACE, pos);
        playReleaseSound(level, pos, entity);

        BucketState.removeFirstEntitySnapshot(stack);
        return true;
    }

    @Override
    // The 26.2 item tooltip override and its fixture use this target tooltip signature.
    @SuppressWarnings("deprecation")
    public void appendHoverText(
            ItemStack stack,
            Item.TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltip,
            TooltipFlag flag) {
        int count = BucketState.getEntityCount(stack);
        if (count > 0) {
            EntityType<?> type = BucketState.getCurrentEntityType(stack);
            if (type != null) {
                tooltip.accept(
                        Component.translatable(
                                "tooltip.somebuckets.mob_bucket.contents",
                                Component.translatable(type.getDescriptionId()),
                                count,
                                BucketDefinitions.MOB_BUCKET_CAPACITY_MOBS));
            }
        }
    }

    /**
     * Captures the target mob into the bucket with its full state, after the first capture
     * accepting only the same entity type. The client reports predicted success; the server runs
     * the authorized capture and writes the updated stack back to the hand.
     */
    @Override
    public InteractionResult interactLivingEntity(
            ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Mob mob) || !canCapture(mob) || !mayCaptureAs(mob, player)) {
            return InteractionResult.PASS;
        }

        if (!canAccept(stack, mob.getType())) {
            return InteractionResult.PASS;
        }

        Level level = player.level();
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        ProtectionContext context = ProtectionContext.player(player, hand);
        if (!HeldTransfers.fillFromHand(
                level,
                player,
                hand,
                stack,
                bucket -> capture(bucket, mob, context, Direction.UP))) {
            return InteractionResult.PASS;
        }

        return InteractionResult.SUCCESS_SERVER;
    }

    /**
     * Lets a held Mob Bucket capture before the target's own right-click reaction, such as a
     * villager opening trades or a tamed pet toggling sitting, which would otherwise consume the
     * click. Each loader calls this from its entity-interaction event after listeners that refuse
     * the interaction, such as claim mods, have run. A spectator cannot interact with entities, and
     * Fabric's callback fires before vanilla's spectator check, so a spectator passes.
     *
     * @param player the clicking player
     * @param hand the hand holding the item
     * @param target the clicked entity
     * @return the capture result when it consumed the action, otherwise {@code PASS}
     */
    public static InteractionResult preemptInteraction(
            Player player, InteractionHand hand, Entity target) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSpectator()
                || !(stack.getItem() instanceof MBItem bucket)
                || !(target instanceof LivingEntity living)) {
            return InteractionResult.PASS;
        }
        InteractionResult result = bucket.interactLivingEntity(stack, player, living, hand);
        return result.consumesAction() ? result : InteractionResult.PASS;
    }

    /* ------------------------- UI bar ------------------------- */

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return BucketState.getEntityCount(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return barWidth(
                BucketState.getEntityCount(stack), BucketDefinitions.MOB_BUCKET_CAPACITY_MOBS);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return DEFAULT_BUCKET_BAR_COLOR;
    }

    /**
     * On a sneak-use against a block, releases the oldest stored mob into the space adjacent to the
     * clicked face. A non-sneaking use or an empty bucket passes. Client-side play is prediction;
     * the server authorizes the release and recreates the entity.
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();

        if (BucketState.getEntityCount(stack) <= 0) {
            return InteractionResult.PASS;
        }

        if (!player.isShiftKeyDown()) return InteractionResult.PASS;

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockPos spawnPos = context.getClickedPos().relative(context.getClickedFace());
        ProtectionContext protectionContext = ProtectionContext.player(player, context.getHand());
        if (!releaseOldest(
                (ServerLevel) level,
                spawnPos,
                stack,
                protectionContext,
                context.getClickedFace())) {
            return InteractionResult.PASS;
        }
        return InteractionResult.SUCCESS_SERVER;
    }
}
