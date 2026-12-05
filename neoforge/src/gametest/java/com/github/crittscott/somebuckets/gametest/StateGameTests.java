package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.fluid.NeoForgeFluidStacks;
import com.github.crittscott.somebuckets.util.StoredFluid;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/** NeoForge bucket-state GameTests, including shared scenarios and capability coverage. */
public final class StateGameTests {
    private StateGameTests() {}

    /**
     * Automation-only: aborts nested native transfers and final fluid/milk extraction, checking the
     * entire item state, then commits a variant-bearing fill. A machine that cancels its transfer
     * must leave the bucket's contents, stack limit, consumable state, and unrelated data intact.
     *
     * @param helper the GameTest harness
     */
    public static void native_fluid_transactions_restore_bucket_state_on_abort(
            GameTestHelper helper) {
        CompoundTag marker = new CompoundTag();
        marker.putString("sb_transaction_probe", "kept");
        StoredFluid offered =
                new StoredFluid(
                        Fluids.WATER,
                        1000,
                        DataComponentPatch.builder()
                                .set(DataComponents.CUSTOM_DATA, CustomData.of(marker))
                                .build());
        FluidResource resource = FluidResource.of(NeoForgeFluidStacks.of(offered));
        ItemStack bucket = GameTestSupport.big8();
        bucket.set(DataComponents.CUSTOM_DATA, CustomData.of(marker));
        ItemStack empty = bucket.copy();
        ResourceHandler<FluidResource> handler = GameTestSupport.fluidHandler(bucket);
        try (Transaction outer = Transaction.open(null)) {
            GameTestSupport.check(
                    handler.insert(resource, 1000, outer) == 1000, "Outer insertion failed");
            try (Transaction nested = Transaction.open(outer)) {
                GameTestSupport.check(
                        handler.insert(resource, 1000, nested) == 1000, "Nested insertion failed");
                nested.commit();
            }
        }
        GameTestSupport.assertSameStack(
                empty, bucket, "Aborted nested transfer changed the bucket");

        GameTestSupport.check(
                GameTestSupport.fill(bucket, offered, true) == 1000, "Committed insertion failed");
        GameTestSupport.check(
                resource.equals(handler.getResource(0)), "Committed fill lost variant components");
        ItemStack filled = bucket.copy();
        GameTestSupport.check(
                GameTestSupport.drain(bucket, 1000, false).amount() == 1000,
                "Drain preview failed");
        GameTestSupport.assertSameStack(
                filled, bucket, "Aborted final extraction changed the bucket");

        ItemStack milk = GameTestSupport.milk(GameTestSupport.big8(), 1000);
        ItemStack milkBefore = milk.copy();
        GameTestSupport.check(
                GameTestSupport.drain(milk, 1000, false).amount() == 1000, "Milk preview failed");
        GameTestSupport.assertSameStack(
                milkBefore, milk, "Aborted milk extraction changed consumable state");

        ItemStack source = GameTestSupport.source();
        ItemStack sourceBefore = source.copy();
        GameTestSupport.check(
                GameTestSupport.fill(source, offered, false) == 1000,
                "Source assignment preview failed");
        GameTestSupport.assertSameStack(
                sourceBefore, source, "Aborted Source assignment changed the bucket");
        helper.succeed();
    }

    /**
     * See {@link StateScenarios#vanilla_fluids_report_their_bucket_sounds}.
     *
     * @param helper the GameTest harness
     */
    public static void vanilla_fluids_report_their_bucket_sounds(GameTestHelper helper) {
        StateScenarios.vanilla_fluids_report_their_bucket_sounds(helper);
    }

    /**
     * See {@link StateScenarios#pristine_bucket_reads_do_not_attach_components}.
     *
     * @param helper the GameTest harness
     */
    public static void pristine_bucket_reads_do_not_attach_components(GameTestHelper helper) {
        StateScenarios.pristine_bucket_reads_do_not_attach_components(helper);
    }

    /**
     * See {@link StateScenarios#clear_removes_all_content_and_preserves_unrelated_components}.
     *
     * @param helper the GameTest harness
     */
    public static void clear_removes_all_content_and_preserves_unrelated_components(
            GameTestHelper helper) {
        StateScenarios.clear_removes_all_content_and_preserves_unrelated_components(helper);
    }

    /**
     * See {@link StateScenarios#zero_content_mutators_leave_canonical_empty_state}.
     *
     * @param helper the GameTest harness
     */
    public static void zero_content_mutators_leave_canonical_empty_state(GameTestHelper helper) {
        StateScenarios.zero_content_mutators_leave_canonical_empty_state(helper);
    }

    /**
     * See {@link StateScenarios#stored_items_round_trip_with_order_counts_and_tags}.
     *
     * @param helper the GameTest harness
     */
    public static void stored_items_round_trip_with_order_counts_and_tags(GameTestHelper helper) {
        StateScenarios.stored_items_round_trip_with_order_counts_and_tags(helper);
    }

    /**
     * See {@link StateScenarios#partial_bucket_refuses_different_fluid_variant}.
     *
     * @param helper the GameTest harness
     */
    public static void partial_bucket_refuses_different_fluid_variant(GameTestHelper helper) {
        StateScenarios.partial_bucket_refuses_different_fluid_variant(helper);
    }

    /**
     * See {@link StateScenarios#stored_item_reads_are_detached_and_empty_writes_clean_components}.
     *
     * @param helper the GameTest harness
     */
    public static void stored_item_reads_are_detached_and_empty_writes_clean_components(
            GameTestHelper helper) {
        StateScenarios.stored_item_reads_are_detached_and_empty_writes_clean_components(helper);
    }

    /**
     * See {@link StateScenarios#full_buckets_report_no_room}.
     *
     * @param helper the GameTest harness
     */
    public static void full_buckets_report_no_room(GameTestHelper helper) {
        StateScenarios.full_buckets_report_no_room(helper);
    }

    /**
     * See {@link StateScenarios#load_time_admission_discards_invalid_state}.
     *
     * @param helper the GameTest harness
     */
    public static void load_time_admission_discards_invalid_state(GameTestHelper helper) {
        StateScenarios.load_time_admission_discards_invalid_state(helper);
    }

    /**
     * See {@link StateScenarios#bucket_tooltips_preserve_translatable_components}.
     *
     * @param helper the GameTest harness
     */
    public static void bucket_tooltips_preserve_translatable_components(GameTestHelper helper) {
        StateScenarios.bucket_tooltips_preserve_translatable_components(helper);
    }

    /**
     * See {@link StateScenarios#entity_snapshots_are_fifo_and_final_removal_is_canonical}.
     *
     * @param helper the GameTest harness
     */
    public static void entity_snapshots_are_fifo_and_final_removal_is_canonical(
            GameTestHelper helper) {
        StateScenarios.entity_snapshots_are_fifo_and_final_removal_is_canonical(helper);
    }

    /**
     * See {@link StateScenarios#entity_snapshot_network_sync_preserves_payloads}.
     *
     * @param helper the GameTest harness
     */
    public static void entity_snapshot_network_sync_preserves_payloads(GameTestHelper helper) {
        StateScenarios.entity_snapshot_network_sync_preserves_payloads(helper);
    }

    /**
     * See {@link StateScenarios#fluid_content_network_sync_preserves_variant_and_rejects_empty}.
     *
     * @param helper the GameTest harness
     */
    public static void fluid_content_network_sync_preserves_variant_and_rejects_empty(
            GameTestHelper helper) {
        StateScenarios.fluid_content_network_sync_preserves_variant_and_rejects_empty(helper);
    }

    /**
     * See {@link StateScenarios#junk_contents_network_sync_bounds_set_aside_entries}.
     *
     * @param helper the GameTest harness
     */
    public static void junk_contents_network_sync_bounds_set_aside_entries(GameTestHelper helper) {
        StateScenarios.junk_contents_network_sync_bounds_set_aside_entries(helper);
    }

    /**
     * See {@link StateScenarios#finite_crafting_remainders_consume_one_unit}.
     *
     * @param helper the GameTest harness
     */
    public static void finite_crafting_remainders_consume_one_unit(GameTestHelper helper) {
        StateScenarios.finite_crafting_remainders_consume_one_unit(helper);
    }

    /**
     * See {@link StateScenarios#final_finite_crafting_remainder_is_empty}.
     *
     * @param helper the GameTest harness
     */
    public static void final_finite_crafting_remainder_is_empty(GameTestHelper helper) {
        StateScenarios.final_finite_crafting_remainder_is_empty(helper);
    }

    /**
     * See {@link StateScenarios#empty_finite_and_source_buckets_have_no_crafting_remainder}.
     *
     * @param helper the GameTest harness
     */
    public static void empty_finite_and_source_buckets_have_no_crafting_remainder(
            GameTestHelper helper) {
        StateScenarios.empty_finite_and_source_buckets_have_no_crafting_remainder(helper);
    }

    /**
     * See {@link StateScenarios#released_bucket_state_loads_in_current_form}.
     *
     * @param helper the GameTest harness
     */
    public static void released_bucket_state_loads_in_current_form(GameTestHelper helper) {
        StateScenarios.released_bucket_state_loads_in_current_form(helper);
    }

    /**
     * See {@link StateScenarios#unreadable_storage_entries_are_set_aside_and_restored}.
     *
     * @param helper the GameTest harness
     */
    public static void unreadable_storage_entries_are_set_aside_and_restored(
            GameTestHelper helper) {
        StateScenarios.unreadable_storage_entries_are_set_aside_and_restored(helper);
    }

    /**
     * No in-game form: simulates fluid-capability fill and drain calls and verifies the Big Bucket
     * stack is unchanged.
     *
     * @param helper the GameTest harness
     */
    public static void big_bucket_capability_simulation_does_not_mutate(GameTestHelper helper) {
        NativeFluidStorageScenarios.big_bucket_capability_simulation_does_not_mutate(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * No in-game form: exercises simulated and partial capability drains and verifies amount,
     * identity, and components are preserved.
     *
     * @param helper the GameTest harness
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
     * @param helper the GameTest harness
     */
    public static void big_bucket_capability_honors_capacity_and_clears_on_final_drain(
            GameTestHelper helper) {
        NativeFluidStorageScenarios.big_bucket_capability_honors_capacity_and_clears_on_final_drain(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * See {@link StateScenarios#finite_content_drain_handles_partial_and_final_milk}.
     *
     * @param helper the GameTest harness
     */
    public static void finite_content_drain_handles_partial_and_final_milk(GameTestHelper helper) {
        StateScenarios.finite_content_drain_handles_partial_and_final_milk(helper);
    }

    /**
     * No in-game form: offers a different fluid to a nonempty Big Bucket capability and verifies no
     * content is accepted or changed.
     *
     * @param helper the GameTest harness
     */
    public static void big_bucket_capability_rejects_incompatible_fluid(GameTestHelper helper) {
        NativeFluidStorageScenarios.big_bucket_capability_rejects_incompatible_fluid(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * No in-game form: queries a powder-snow Big Bucket through the fluid capability and requires
     * it to appear empty.
     *
     * @param helper the GameTest harness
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
     * @param helper the GameTest harness
     */
    public static void milk_is_exchanged_as_the_loader_milk_fluid(GameTestHelper helper) {
        NativeFluidStorageScenarios.milk_is_exchanged_as_the_loader_milk_fluid(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * No in-game form: fills and drains an assigned Source Bucket capability repeatedly and
     * verifies its identity never changes or depletes.
     *
     * @param helper the GameTest harness
     */
    public static void source_capability_is_an_infinite_source_and_sink(GameTestHelper helper) {
        NativeFluidStorageScenarios.source_capability_is_an_infinite_source_and_sink(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * See {@link StateScenarios#variable_stack_size_tracks_fill_state}.
     *
     * @param helper the GameTest harness
     */
    public static void variable_stack_size_tracks_fill_state(GameTestHelper helper) {
        StateScenarios.variable_stack_size_tracks_fill_state(helper);
    }

    private static NativeFluidStorageScenarios.FluidProbe fluidProbe(ItemStack stack) {
        return new NativeFluidStorageScenarios.FluidProbe() {
            @Override
            public ItemStack stack() {
                return stack;
            }

            @Override
            public int fill(StoredFluid offered, boolean execute) {
                return GameTestSupport.fill(stack, offered, execute);
            }

            @Override
            public StoredFluid drain(int amountMb, boolean execute) {
                return GameTestSupport.drain(stack, amountMb, execute);
            }

            @Override
            public boolean isEmpty() {
                return GameTestSupport.fluidHandler(stack).getResource(0).isEmpty();
            }
        };
    }

    /**
     * No in-game form: verifies every shared scenario is wrapped by a GameTest method of this
     * loader, so none silently goes unrun.
     *
     * @param helper the GameTest harness
     */
    public static void every_shared_scenario_has_a_loader_wrapper(GameTestHelper helper) {
        GameTestSupport.assertEveryScenarioRegistered(helper);
        helper.succeed();
    }
}
