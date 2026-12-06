package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.SomeBuckets;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.Objects;

/** GameTests for state. */
@GameTestHolder(SomeBuckets.MODID)
@PrefixGameTestTemplate(false)
public final class StateGameTests {
    private StateGameTests() {}

    /**
     * No in-game form: guards the bucket-sound choice: a fluid's registered fill or empty sound
     * wins, and a fluid without one falls back to vanilla's water or lava bucket sound.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void fluid_sound_resolution_prefers_registered_sound_then_fallback(
            GameTestHelper helper) {
        StateScenarios.fluid_sound_resolution_prefers_registered_sound_then_fallback(helper);
    }

    /**
     * No in-game form: guards that reading a bucket that has never held anything reports it empty
     * without adding a component, so it keeps stacking with other new buckets.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void pristine_bucket_reads_do_not_attach_nbt(GameTestHelper helper) {
        StateScenarios.pristine_bucket_reads_do_not_attach_nbt(helper);
    }

    /**
     * No in-game form: guards that emptying a bucket removes every bucket-state component and keeps
     * unrelated custom data, such as another mod's tag.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void clear_removes_all_content_and_preserves_unrelated_nbt(
            GameTestHelper helper) {
        StateScenarios.clear_removes_all_content_and_preserves_unrelated_nbt(helper);
    }

    /**
     * No in-game form: guards that setting zero milk, zero powder snow, or no fluid leaves a bucket
     * with no bucket-state component, so it stacks with new empty buckets.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void zero_content_mutators_leave_canonical_empty_state(GameTestHelper helper) {
        StateScenarios.zero_content_mutators_leave_canonical_empty_state(helper);
    }

    /**
     * No in-game form: guards that a Junk Bucket's stored stacks keep their order, counts and
     * custom data, and that empty entries are dropped.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void stored_items_round_trip_with_order_counts_and_tags(GameTestHelper helper) {
        StateScenarios.stored_items_round_trip_with_order_counts_and_tags(helper);
    }

    /**
     * No in-game form: guards that changing a read copy of a Junk Bucket's contents does not change
     * the bucket, and that emptying it keeps unrelated custom data and leaves no stored-item
     * component.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void stored_item_reads_are_detached_and_empty_writes_clean_tags(
            GameTestHelper helper) {
        StateScenarios.stored_item_reads_are_detached_and_empty_writes_clean_tags(helper);
    }

    /**
     * In game: hover over a Big Bucket of water, a Junk Bucket and a Mob Bucket holding a pig with
     * the game language changed; each tooltip, including the pig's name, appears in that language.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void bucket_tooltips_preserve_translatable_components(GameTestHelper helper) {
        StateScenarios.bucket_tooltips_preserve_translatable_components(helper);
    }

    /**
     * No in-game form: guards that a Mob Bucket releases its stored mobs oldest first and that
     * removing the last one leaves an empty bucket with unrelated custom data kept.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void entity_snapshots_are_fifo_and_final_removal_is_canonical(
            GameTestHelper helper) {
        StateScenarios.entity_snapshots_are_fifo_and_final_removal_is_canonical(helper);
    }

    /**
     * Entity snapshot network sync preserves payloads.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void entity_snapshot_network_sync_preserves_payloads(GameTestHelper helper) {
        StateScenarios.entity_snapshot_network_sync_preserves_payloads(helper);
    }

    /**
     * No in-game form: guards the crafting remainder a modded recipe that consumes a filled Big
     * Bucket would receive: the same bucket with one unit of water, milk, or powder snow less.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void finite_crafting_remainders_consume_one_unit(GameTestHelper helper) {
        StateScenarios.finite_crafting_remainders_consume_one_unit(helper);
    }

    /**
     * No in-game form: guards that the crafting remainder of a Big Bucket holding its last unit of
     * water, milk, or powder snow is an empty Big Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void final_finite_crafting_remainder_is_empty(GameTestHelper helper) {
        StateScenarios.final_finite_crafting_remainder_is_empty(helper);
    }

    /**
     * No in-game form: guards that an empty Big Bucket or Source Bucket consumed by a modded recipe
     * leaves nothing behind.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void empty_finite_and_source_buckets_have_no_crafting_remainder(
            GameTestHelper helper) {
        StateScenarios.empty_finite_and_source_buckets_have_no_crafting_remainder(helper);
    }

    /**
     * No in-game form: guards that a simulated fill through the item fluid handler reports the
     * accepted amount without changing the Big Bucket, as a pipe or tank mod's preview expects.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void big_bucket_capability_simulation_does_not_mutate(GameTestHelper helper) {
        ItemStack stack = GameTestSupport.big8();
        IFluidHandlerItem handler = fluidHandler(stack);

        int filled =
                handler.fill(
                        new FluidStack(Fluids.WATER, 3000), IFluidHandler.FluidAction.SIMULATE);

        GameTestSupport.check(
                filled == 3000, "Simulated fill reported " + filled + " instead of 3000");
        GameTestSupport.assertEmpty(stack);
        helper.succeed();
    }

    /**
     * No in-game form: guards that a simulated partial drain through the item fluid handler changes
     * nothing, and an executed one removes exactly the amount drained and keeps custom data the mod
     * does not own.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void big_bucket_capability_partial_drain_and_simulation_preserve_state(
            GameTestHelper helper) {
        ItemStack stack = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 2500);
        GameTestSupport.updateCustomData(stack, tag -> tag.putString("Unrelated", "preserve-me"));
        ItemStack beforeSimulation = stack.copy();
        IFluidHandlerItem handler = fluidHandler(stack);

        FluidStack simulated = handler.drain(750, IFluidHandler.FluidAction.SIMULATE);

        GameTestSupport.check(
                simulated.getFluid() == Fluids.WATER && simulated.getAmount() == 750,
                "Simulated partial drain returned " + simulated);
        GameTestSupport.assertSameStack(
                beforeSimulation, stack, "Simulated drain mutated Big Bucket");

        FluidStack executed = handler.drain(750, IFluidHandler.FluidAction.EXECUTE);

        GameTestSupport.check(
                executed.getFluid() == Fluids.WATER && executed.getAmount() == 750,
                "Executed partial drain returned " + executed);
        GameTestSupport.assertFluid(stack, Fluids.WATER, 1750);
        GameTestSupport.check(
                "preserve-me"
                        .equals(
                                Objects.requireNonNull(
                                                GameTestSupport.copyCustomData(stack),
                                                "Required custom-data fixture is absent")
                                        .getString("Unrelated")),
                "Partial drain removed unrelated NBT");
        helper.succeed();
    }

    /**
     * No in-game form: guards that filling a Big Bucket through the item fluid handler stops at
     * eight units, and draining all of it leaves an empty bucket that keeps custom data the mod
     * does not own.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void big_bucket_capability_honors_capacity_and_clears_on_final_drain(
            GameTestHelper helper) {
        ItemStack stack = GameTestSupport.big8();
        GameTestSupport.updateCustomData(stack, tag -> tag.putString("Unrelated", "preserve-me"));
        IFluidHandlerItem handler = fluidHandler(stack);

        int filled =
                handler.fill(new FluidStack(Fluids.WATER, 9000), IFluidHandler.FluidAction.EXECUTE);
        FluidStack drained = handler.drain(8000, IFluidHandler.FluidAction.EXECUTE);

        GameTestSupport.check(filled == 8000, "8-unit bucket accepted " + filled + " mB");
        GameTestSupport.check(
                drained.getFluid() == Fluids.WATER && drained.getAmount() == 8000,
                "Final drain returned " + drained);
        GameTestSupport.assertEmpty(stack);
        GameTestSupport.check(
                "preserve-me"
                        .equals(
                                Objects.requireNonNull(
                                                GameTestSupport.copyCustomData(stack),
                                                "Required custom-data fixture is absent")
                                        .getString("Unrelated")),
                "Final drain removed unrelated NBT");
        helper.succeed();
    }

    /**
     * Draining part of a Big Bucket's milk leaves the rest, and draining the remainder leaves a
     * canonical empty bucket that keeps unrelated data. No in-game form: it calls the finite-drain
     * state operation that drinking, pouring, and dispensing share.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void finite_content_drain_handles_partial_and_final_milk(GameTestHelper helper) {
        StateScenarios.finite_content_drain_handles_partial_and_final_milk(helper);
    }

    /**
     * No in-game form: guards that the item fluid handler refuses lava into a Big Bucket holding
     * water and leaves the bucket unchanged.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void big_bucket_capability_rejects_incompatible_fluid(GameTestHelper helper) {
        ItemStack stack = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 1000);
        ItemStack before = stack.copy();
        IFluidHandlerItem handler = fluidHandler(stack);

        int filled =
                handler.fill(new FluidStack(Fluids.LAVA, 1000), IFluidHandler.FluidAction.EXECUTE);

        GameTestSupport.check(filled == 0, "Incompatible fluid fill reported " + filled);
        GameTestSupport.assertSameStack(before, stack, "Incompatible fill mutated Big Bucket");
        helper.succeed();
    }

    /**
     * No in-game form: guards that a Big Bucket of milk or powder snow shows no fluid through the
     * item fluid handler, so pipes and tanks cannot drain either as a fluid.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void nonfluid_modes_are_hidden_from_fluid_capability(GameTestHelper helper) {
        ItemStack milk = GameTestSupport.milk(GameTestSupport.big8(), 1000);
        ItemStack powder = GameTestSupport.powder(GameTestSupport.big8(), 1);

        GameTestSupport.check(
                fluidHandler(milk).getFluidInTank(0).isEmpty(),
                "Milk appeared as a NeoForge fluid");
        GameTestSupport.check(
                fluidHandler(powder).getFluidInTank(0).isEmpty(),
                "Powder snow appeared as a NeoForge fluid");
        helper.succeed();
    }

    /**
     * No in-game form: guards that an empty Source Bucket filled through the item fluid handler is
     * assigned from a partial amount, then accepts and supplies one unit per call without changing
     * its assignment.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void source_capability_is_an_infinite_source_and_sink(GameTestHelper helper) {
        ItemStack stack = GameTestSupport.source();
        IFluidHandlerItem handler = fluidHandler(stack);

        int assigned =
                handler.fill(new FluidStack(Fluids.WATER, 500), IFluidHandler.FluidAction.EXECUTE);
        int accepted =
                handler.fill(new FluidStack(Fluids.WATER, 4000), IFluidHandler.FluidAction.EXECUTE);
        FluidStack drained = handler.drain(1000, IFluidHandler.FluidAction.EXECUTE);

        GameTestSupport.check(assigned == 500, "Initial Source fill reported " + assigned);
        GameTestSupport.check(accepted == 1000, "Assigned Source accepted " + accepted + " mB");
        GameTestSupport.check(
                drained.getFluid() == Fluids.WATER && drained.getAmount() == 1000,
                "Source drain returned " + drained);
        GameTestSupport.assertFluid(stack, Fluids.WATER, 1000);
        helper.succeed();
    }

    /**
     * In game: sixteen empty buckets of each kind fit in one slot, while a bucket holding anything
     * stacks alone; picking up a second Big Bucket of water puts it in its own slot even when both
     * hold the same amount.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public static void variable_stack_size_tracks_fill_state(GameTestHelper helper) {
        StateScenarios.variable_stack_size_tracks_fill_state(helper);
    }

    private static IFluidHandlerItem fluidHandler(ItemStack stack) {
        IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null)
            throw new GameTestAssertException("Bucket exposed no fluid capability");
        return handler;
    }
}
