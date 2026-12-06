package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.fluid.NeoForgeFluidStacks;
import com.github.crittscott.somebuckets.util.StoredFluid;

import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/** NeoForge bucket-state GameTests, including shared scenarios and capability coverage. */
public final class StateGameTests {
    private StateGameTests() {}

    /**
     * See {@link StateScenarios#vanilla_fluids_report_their_bucket_sounds}.
     *
     * @param helper the GameTest helper
     */
    public static void vanilla_fluids_report_their_bucket_sounds(GameTestHelper helper) {
        StateScenarios.vanilla_fluids_report_their_bucket_sounds(helper);
    }

    /**
     * See {@link StateScenarios#pristine_bucket_reads_do_not_attach_components}.
     *
     * @param helper the GameTest helper
     */
    public static void pristine_bucket_reads_do_not_attach_components(GameTestHelper helper) {
        StateScenarios.pristine_bucket_reads_do_not_attach_components(helper);
    }

    /**
     * See {@link StateScenarios#clear_removes_all_content_and_preserves_unrelated_components}.
     *
     * @param helper the GameTest helper
     */
    public static void clear_removes_all_content_and_preserves_unrelated_components(
            GameTestHelper helper) {
        StateScenarios.clear_removes_all_content_and_preserves_unrelated_components(helper);
    }

    /**
     * No in-game form: guards that setting zero milk, zero powder snow, or no fluid leaves a bucket
     * with no bucket-state component, so it stacks with new empty buckets.
     *
     * @param helper the GameTest helper
     */
    public static void zero_content_mutators_leave_canonical_empty_state(GameTestHelper helper) {
        StateScenarios.zero_content_mutators_leave_canonical_empty_state(helper);
    }

    /**
     * No in-game form: guards that a Junk Bucket's stored stacks keep their order, counts and
     * custom data, and that empty entries are dropped.
     *
     * @param helper the GameTest helper
     */
    public static void stored_items_round_trip_with_order_counts_and_tags(GameTestHelper helper) {
        StateScenarios.stored_items_round_trip_with_order_counts_and_tags(helper);
    }

    /**
     * See {@link StateScenarios#partial_bucket_refuses_different_fluid_variant}.
     *
     * @param helper the GameTest helper
     */
    public static void partial_bucket_refuses_different_fluid_variant(GameTestHelper helper) {
        StateScenarios.partial_bucket_refuses_different_fluid_variant(helper);
    }

    /**
     * See {@link StateScenarios#stored_item_reads_are_detached_and_empty_writes_clean_components}.
     *
     * @param helper the GameTest helper
     */
    public static void stored_item_reads_are_detached_and_empty_writes_clean_components(
            GameTestHelper helper) {
        StateScenarios.stored_item_reads_are_detached_and_empty_writes_clean_components(helper);
    }

    /**
     * See {@link StateScenarios#full_buckets_report_no_room}.
     *
     * @param helper the GameTest helper
     */
    public static void full_buckets_report_no_room(GameTestHelper helper) {
        StateScenarios.full_buckets_report_no_room(helper);
    }

    /**
     * See {@link StateScenarios#load_time_admission_discards_invalid_state}.
     *
     * @param helper the GameTest helper
     */
    public static void load_time_admission_discards_invalid_state(GameTestHelper helper) {
        StateScenarios.load_time_admission_discards_invalid_state(helper);
    }

    /**
     * In game: hover over a Big Bucket of water, a Junk Bucket and a Mob Bucket holding a pig with
     * the game language changed; each tooltip, including the pig's name, appears in that language.
     *
     * @param helper the GameTest helper
     */
    public static void bucket_tooltips_preserve_translatable_components(GameTestHelper helper) {
        StateScenarios.bucket_tooltips_preserve_translatable_components(helper);
    }

    /**
     * No in-game form: guards that a Mob Bucket releases its stored mobs oldest first and that
     * removing the last one leaves an empty bucket with unrelated custom data kept.
     *
     * @param helper the GameTest helper
     */
    public static void entity_snapshots_are_fifo_and_final_removal_is_canonical(
            GameTestHelper helper) {
        StateScenarios.entity_snapshots_are_fifo_and_final_removal_is_canonical(helper);
    }

    /**
     * Entity snapshot network sync preserves payloads.
     *
     * @param helper the GameTest helper
     */
    public static void entity_snapshot_network_sync_preserves_payloads(GameTestHelper helper) {
        StateScenarios.entity_snapshot_network_sync_preserves_payloads(helper);
    }

    /**
     * See {@link StateScenarios#fluid_content_network_sync_preserves_variant_and_rejects_empty}.
     *
     * @param helper the GameTest helper
     */
    public static void fluid_content_network_sync_preserves_variant_and_rejects_empty(
            GameTestHelper helper) {
        StateScenarios.fluid_content_network_sync_preserves_variant_and_rejects_empty(helper);
    }

    /**
     * See {@link StateScenarios#junk_contents_network_sync_bounds_set_aside_entries}.
     *
     * @param helper the GameTest helper
     */
    public static void junk_contents_network_sync_bounds_set_aside_entries(GameTestHelper helper) {
        StateScenarios.junk_contents_network_sync_bounds_set_aside_entries(helper);
    }

    /**
     * No in-game form: guards the crafting remainder a modded recipe that consumes a filled Big
     * Bucket would receive: the same bucket with one unit of water, milk, or powder snow less.
     *
     * @param helper the GameTest helper
     */
    public static void finite_crafting_remainders_consume_one_unit(GameTestHelper helper) {
        StateScenarios.finite_crafting_remainders_consume_one_unit(helper);
    }

    /**
     * No in-game form: guards that the crafting remainder of a Big Bucket holding its last unit of
     * water, milk, or powder snow is an empty Big Bucket.
     *
     * @param helper the GameTest helper
     */
    public static void final_finite_crafting_remainder_is_empty(GameTestHelper helper) {
        StateScenarios.final_finite_crafting_remainder_is_empty(helper);
    }

    /**
     * No in-game form: guards that an empty Big Bucket or Source Bucket consumed by a modded recipe
     * leaves nothing behind.
     *
     * @param helper the GameTest helper
     */
    public static void empty_finite_and_source_buckets_have_no_crafting_remainder(
            GameTestHelper helper) {
        StateScenarios.empty_finite_and_source_buckets_have_no_crafting_remainder(helper);
    }

    /**
     * See {@link StateScenarios#released_bucket_state_loads_in_current_form}.
     *
     * @param helper the GameTest helper
     */
    public static void released_bucket_state_loads_in_current_form(GameTestHelper helper) {
        StateScenarios.released_bucket_state_loads_in_current_form(helper);
    }

    /**
     * See {@link StateScenarios#unreadable_storage_entries_are_set_aside_and_restored}.
     *
     * @param helper the GameTest helper
     */
    public static void unreadable_storage_entries_are_set_aside_and_restored(
            GameTestHelper helper) {
        StateScenarios.unreadable_storage_entries_are_set_aside_and_restored(helper);
    }

    /**
     * No in-game form: simulates fluid-capability fill and drain calls and verifies the Big Bucket
     * stack is unchanged.
     *
     * @param helper the GameTest helper
     */
    public static void big_bucket_capability_simulation_does_not_mutate(GameTestHelper helper) {
        NativeFluidStorageScenarios.big_bucket_capability_simulation_does_not_mutate(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * No in-game form: exercises simulated and partial capability drains and verifies amount,
     * identity, and components are preserved.
     *
     * @param helper the GameTest helper
     */
    public static void big_bucket_capability_partial_drain_and_simulation_preserve_state(
            GameTestHelper helper) {
        NativeFluidStorageScenarios
                .big_bucket_capability_partial_drain_and_simulation_preserve_state(
                        helper, StateGameTests::fluidProbe);
    }

    /**
     * No in-game form: fills through the item capability to capacity, rejects excess, and verifies
     * the final drain returns canonical empty state.
     *
     * @param helper the GameTest helper
     */
    public static void big_bucket_capability_honors_capacity_and_clears_on_final_drain(
            GameTestHelper helper) {
        NativeFluidStorageScenarios.big_bucket_capability_honors_capacity_and_clears_on_final_drain(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * Draining part of a Big Bucket's milk leaves the rest, and draining the remainder leaves a
     * canonical empty bucket that keeps unrelated data. No in-game form: it calls the finite-drain
     * state operation that drinking, pouring, and dispensing share.
     *
     * @param helper the GameTest helper
     */
    public static void finite_content_drain_handles_partial_and_final_milk(GameTestHelper helper) {
        StateScenarios.finite_content_drain_handles_partial_and_final_milk(helper);
    }

    /**
     * No in-game form: guards that the item fluid handler refuses lava into a Big Bucket holding
     * water and leaves the bucket unchanged.
     *
     * @param helper the GameTest helper
     */
    public static void big_bucket_capability_rejects_incompatible_fluid(GameTestHelper helper) {
        NativeFluidStorageScenarios.big_bucket_capability_rejects_incompatible_fluid(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * No in-game form: queries a powder-snow Big Bucket through the fluid capability and requires
     * it to appear empty.
     *
     * @param helper the GameTest helper
     */
    public static void powder_snow_is_hidden_from_fluid_capability(GameTestHelper helper) {
        NativeFluidStorageScenarios.powder_snow_is_hidden_from_fluid_capability(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * No in-game form: exchanges milk with Big and Source Buckets through the fluid capability.
     * With a mod that enables NeoForge's milk fluid, such as Create (this test mod enables it),
     * pipe milk into an empty Big Bucket in a tank or machine slot: it becomes drinkable milk, and
     * a milk Big or Source Bucket supplies milk to machines.
     *
     * @param helper the GameTest helper
     */
    public static void milk_is_exchanged_as_the_loader_milk_fluid(GameTestHelper helper) {
        NativeFluidStorageScenarios.milk_is_exchanged_as_the_loader_milk_fluid(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * No in-game form: fills and drains an assigned Source Bucket capability repeatedly and
     * verifies its identity never changes or depletes.
     *
     * @param helper the GameTest helper
     */
    public static void source_capability_is_an_infinite_source_and_sink(GameTestHelper helper) {
        NativeFluidStorageScenarios.source_capability_is_an_infinite_source_and_sink(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * In game: sixteen empty buckets of each kind fit in one slot, while a bucket holding anything
     * stacks alone; picking up a second Big Bucket of water puts it in its own slot even when both
     * hold the same amount.
     *
     * @param helper the GameTest helper
     */
    public static void variable_stack_size_tracks_fill_state(GameTestHelper helper) {
        StateScenarios.variable_stack_size_tracks_fill_state(helper);
    }

    private static IFluidHandlerItem fluidHandler(ItemStack stack) {
        IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null)
            throw new GameTestAssertException(
                    Component.literal("Bucket exposed no fluid capability"), 0);
        return handler;
    }

    private static NativeFluidStorageScenarios.FluidProbe fluidProbe(ItemStack stack) {
        return new NativeFluidStorageScenarios.FluidProbe() {
            @Override
            public ItemStack stack() {
                return stack;
            }

            @Override
            public int fill(StoredFluid offered, boolean execute) {
                return fluidHandler(stack).fill(NeoForgeFluidStacks.of(offered), action(execute));
            }

            @Override
            public StoredFluid drain(int amountMb, boolean execute) {
                return NeoForgeFluidStacks.stored(
                        fluidHandler(stack).drain(amountMb, action(execute)));
            }

            @Override
            public boolean isEmpty() {
                return fluidHandler(stack).getFluidInTank(0).isEmpty();
            }
        };
    }

    private static IFluidHandler.FluidAction action(boolean execute) {
        return execute ? IFluidHandler.FluidAction.EXECUTE : IFluidHandler.FluidAction.SIMULATE;
    }

    /**
     * No in-game form: verifies every shared scenario is wrapped by a GameTest method of this
     * loader, so none silently goes unrun.
     *
     * @param helper the GameTest helper
     */
    public static void every_shared_scenario_has_a_loader_wrapper(GameTestHelper helper) {
        GameTestSupport.assertEveryScenarioRegistered(helper);
        helper.succeed();
    }
}
