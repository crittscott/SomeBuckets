package com.github.crittscott.somebuckets.interaction;

import com.github.crittscott.somebuckets.protection.ProtectionContext;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Powder snow cauldron entries not represented by Fabric's fluid Transfer API. */
public final class FabricCauldronInteractions {
    private FabricCauldronInteractions() {}

    /**
     * Register.
     *
     * @param big8 the big8
     * @param big64 the big64
     */
    public static void register(Item big8, Item big64) {
        register(big8);
        register(big64);
    }

    private static void register(Item item) {
        CauldronInteraction.EMPTY.map().put(item, FabricCauldronInteractions::placePowder);
        CauldronInteraction.POWDER_SNOW.map().put(item, FabricCauldronInteractions::takePowder);
    }

    private static ItemInteractionResult placePowder(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            ItemStack stack) {
        return PowderSnowCauldrons.place(
                        level, pos, Direction.UP, stack, ProtectionContext.player(player, hand))
                ? ItemInteractionResult.sidedSuccess(level.isClientSide())
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    private static ItemInteractionResult takePowder(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            ItemStack stack) {
        return HeldTransferSettlement.fillFromHand(
                        level,
                        player,
                        hand,
                        stack,
                        bucket ->
                                PowderSnowCauldrons.take(
                                        level,
                                        pos,
                                        Direction.UP,
                                        bucket,
                                        ProtectionContext.player(player, hand)))
                ? ItemInteractionResult.sidedSuccess(level.isClientSide())
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
}
