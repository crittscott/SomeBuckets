package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.fluid.FabricFluidVariants;
import com.github.crittscott.somebuckets.util.BucketState;
import com.github.crittscott.somebuckets.util.StoredFluid;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluids;

import java.util.List;
import java.util.Set;

/** GameTests for state. */
public final class StateGameTests {

    /** Creates a state game tests. */
    public StateGameTests() {}

    /** Mod id of the GameTest suite whose {@code fabric-gametest} entrypoints Fabric API runs. */
    private static final String TEST_MOD_ID = "somebuckets_gametest";

    /**
     * See {@link StateScenarios#vanilla_fluids_report_their_bucket_sounds}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void vanilla_fluids_report_their_bucket_sounds(GameTestHelper helper) {
        StateScenarios.vanilla_fluids_report_their_bucket_sounds(helper);
    }

    /**
     * See {@link StateScenarios#pristine_bucket_reads_do_not_attach_components}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void pristine_bucket_reads_do_not_attach_components(GameTestHelper helper) {
        StateScenarios.pristine_bucket_reads_do_not_attach_components(helper);
    }

    /**
     * See {@link StateScenarios#clear_removes_all_content_and_preserves_unrelated_components}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void clear_removes_all_content_and_preserves_unrelated_components(
            GameTestHelper helper) {
        StateScenarios.clear_removes_all_content_and_preserves_unrelated_components(helper);
    }

    /**
     * No in-game form: guards that setting zero milk, zero powder snow, or no fluid leaves a bucket
     * with no bucket-state component, so it stacks with new empty buckets.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void zero_content_mutators_leave_canonical_empty_state(GameTestHelper helper) {
        StateScenarios.zero_content_mutators_leave_canonical_empty_state(helper);
    }

    /**
     * No in-game form: guards that a Junk Bucket's stored stacks keep their order, counts and
     * custom data, and that empty entries are dropped.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void stored_items_round_trip_with_order_counts_and_tags(GameTestHelper helper) {
        StateScenarios.stored_items_round_trip_with_order_counts_and_tags(helper);
    }

    /**
     * See {@link StateScenarios#partial_bucket_refuses_different_fluid_variant}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void partial_bucket_refuses_different_fluid_variant(GameTestHelper helper) {
        StateScenarios.partial_bucket_refuses_different_fluid_variant(helper);
    }

    /**
     * See {@link StateScenarios#stored_item_reads_are_detached_and_empty_writes_clean_components}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void stored_item_reads_are_detached_and_empty_writes_clean_components(
            GameTestHelper helper) {
        StateScenarios.stored_item_reads_are_detached_and_empty_writes_clean_components(helper);
    }

    /**
     * See {@link StateScenarios#full_buckets_report_no_room}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void full_buckets_report_no_room(GameTestHelper helper) {
        StateScenarios.full_buckets_report_no_room(helper);
    }

    /**
     * See {@link StateScenarios#load_time_admission_discards_invalid_state}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void load_time_admission_discards_invalid_state(GameTestHelper helper) {
        StateScenarios.load_time_admission_discards_invalid_state(helper);
    }

    /**
     * In game: hover over a Big Bucket of water, a Junk Bucket and a Mob Bucket holding a pig with
     * the game language changed; each tooltip, including the pig's name, appears in that language.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void bucket_tooltips_preserve_translatable_components(GameTestHelper helper) {
        StateScenarios.bucket_tooltips_preserve_translatable_components(helper);
    }

    /**
     * No in-game form: guards that a Mob Bucket releases its stored mobs oldest first and that
     * removing the last one leaves an empty bucket with unrelated custom data kept.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void entity_snapshots_are_fifo_and_final_removal_is_canonical(GameTestHelper helper) {
        StateScenarios.entity_snapshots_are_fifo_and_final_removal_is_canonical(helper);
    }

    /**
     * Entity snapshot network sync preserves payloads.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void entity_snapshot_network_sync_preserves_payloads(GameTestHelper helper) {
        StateScenarios.entity_snapshot_network_sync_preserves_payloads(helper);
    }

    /**
     * See {@link StateScenarios#fluid_content_network_sync_preserves_variant_and_rejects_empty}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void fluid_content_network_sync_preserves_variant_and_rejects_empty(
            GameTestHelper helper) {
        StateScenarios.fluid_content_network_sync_preserves_variant_and_rejects_empty(helper);
    }

    /**
     * See {@link StateScenarios#junk_contents_network_sync_bounds_set_aside_entries}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void junk_contents_network_sync_bounds_set_aside_entries(GameTestHelper helper) {
        StateScenarios.junk_contents_network_sync_bounds_set_aside_entries(helper);
    }

    /**
     * No in-game form: guards the crafting remainder a modded recipe that consumes a filled Big
     * Bucket would receive: the same bucket with one unit of water, milk, or powder snow less.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void finite_crafting_remainders_consume_one_unit(GameTestHelper helper) {
        StateScenarios.finite_crafting_remainders_consume_one_unit(helper);
    }

    /**
     * No in-game form: guards that the crafting remainder of a Big Bucket holding its last unit of
     * water, milk, or powder snow is an empty Big Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void final_finite_crafting_remainder_is_empty(GameTestHelper helper) {
        StateScenarios.final_finite_crafting_remainder_is_empty(helper);
    }

    /**
     * No in-game form: guards that an empty Big Bucket or Source Bucket consumed by a modded recipe
     * leaves nothing behind.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void empty_finite_and_source_buckets_have_no_crafting_remainder(GameTestHelper helper) {
        StateScenarios.empty_finite_and_source_buckets_have_no_crafting_remainder(helper);
    }

    /**
     * See {@link StateScenarios#released_bucket_state_loads_in_current_form}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void released_bucket_state_loads_in_current_form(GameTestHelper helper) {
        StateScenarios.released_bucket_state_loads_in_current_form(helper);
    }

    /**
     * See {@link StateScenarios#unreadable_storage_entries_are_set_aside_and_restored}.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void unreadable_storage_entries_are_set_aside_and_restored(GameTestHelper helper) {
        StateScenarios.unreadable_storage_entries_are_set_aside_and_restored(helper);
    }

    /**
     * No in-game form: simulates fluid-capability fill and drain calls and verifies the Big Bucket
     * stack is unchanged.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void big_bucket_capability_simulation_does_not_mutate(GameTestHelper helper) {
        NativeFluidStorageScenarios.big_bucket_capability_simulation_does_not_mutate(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * No in-game form: exercises simulated and partial capability drains and verifies amount,
     * identity, and components are preserved.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void big_bucket_capability_partial_drain_and_simulation_preserve_state(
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
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void big_bucket_capability_honors_capacity_and_clears_on_final_drain(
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
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void finite_content_drain_handles_partial_and_final_milk(GameTestHelper helper) {
        StateScenarios.finite_content_drain_handles_partial_and_final_milk(helper);
    }

    /**
     * No in-game form: guards that Fabric fluid storage cannot add lava to a Big Bucket of water.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void big_bucket_capability_rejects_incompatible_fluid(GameTestHelper helper) {
        NativeFluidStorageScenarios.big_bucket_capability_rejects_incompatible_fluid(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * No in-game form: converts a component-carrying fluid through {@link FabricFluidVariants},
     * inserts it into a Big Bucket through Transfer API storage, and verifies the variant is kept
     * and a plain variant of the same fluid is neither accepted nor extracted.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void fluid_variant_components_survive_storage_round_trip(GameTestHelper helper) {
        CompoundTag marker = new CompoundTag();
        marker.putString("sb_variant_probe", "kept");
        DataComponentPatch components =
                DataComponentPatch.builder()
                        .set(DataComponents.CUSTOM_DATA, CustomData.of(marker))
                        .build();
        FluidVariant variant =
                FabricFluidVariants.toVariant(new StoredFluid(Fluids.WATER, 1000, components));
        GameTestSupport.check(
                variant.getFluid() == Fluids.WATER && variant.getComponents().equals(components),
                "FabricFluidVariants did not carry the stored components");

        SimpleContainer container = GameTestSupport.containerOf(GameTestSupport.big8());
        long filled =
                GameTestSupport.insert(
                        GameTestSupport.fluidStorage(container),
                        variant,
                        2000L * GameTestSupport.DROPLETS_PER_MB,
                        true);
        GameTestSupport.check(
                filled == 2000L * GameTestSupport.DROPLETS_PER_MB,
                "Variant fluid insert moved " + filled + " droplets");
        StoredFluid stored = BucketState.getStoredFluid(container.getItem(0));
        GameTestSupport.check(
                stored.amount() == 2000 && stored.components().equals(components),
                "Big Bucket did not keep the inserted fluid variant: " + stored);

        FluidVariant plain = FluidVariant.of(Fluids.WATER);
        long plainFilled =
                GameTestSupport.insert(
                        GameTestSupport.fluidStorage(container),
                        plain,
                        1000L * GameTestSupport.DROPLETS_PER_MB,
                        true);
        long plainDrained =
                GameTestSupport.extract(
                        GameTestSupport.fluidStorage(container),
                        plain,
                        1000L * GameTestSupport.DROPLETS_PER_MB,
                        true);
        GameTestSupport.check(
                plainFilled == 0 && plainDrained == 0,
                "Plain water mixed with a component-carrying variant");
        GameTestSupport.check(
                GameTestSupport.fluidStorage(container)
                        .iterator()
                        .next()
                        .getResource()
                        .equals(variant),
                "Storage view did not report the stored variant");
        helper.succeed();
    }

    /**
     * No in-game form: moves bottle-sized amounts through Big Bucket storage and verifies each
     * transfer rounds down to whole millibuckets and reports exactly the droplets it moved.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void bottle_transfers_round_down_to_whole_millibuckets(GameTestHelper helper) {
        long bottleMb = FluidConstants.BOTTLE / GameTestSupport.DROPLETS_PER_MB;
        long bottleDroplets = bottleMb * GameTestSupport.DROPLETS_PER_MB;

        SimpleContainer empty = GameTestSupport.containerOf(GameTestSupport.big8());
        long inserted =
                GameTestSupport.insert(
                        GameTestSupport.fluidStorage(empty),
                        FluidVariant.of(Fluids.WATER),
                        FluidConstants.BOTTLE,
                        true);
        GameTestSupport.check(
                inserted == bottleDroplets,
                "Bottle insert reported " + inserted + " droplets instead of " + bottleDroplets);
        GameTestSupport.assertFluid(empty.getItem(0), Fluids.WATER, (int) bottleMb);

        SimpleContainer full =
                GameTestSupport.containerOf(
                        GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 1000));
        long extracted =
                GameTestSupport.extract(
                        GameTestSupport.fluidStorage(full),
                        FluidVariant.of(Fluids.WATER),
                        FluidConstants.BOTTLE,
                        true);
        GameTestSupport.check(
                extracted == bottleDroplets,
                "Bottle extract reported " + extracted + " droplets instead of " + bottleDroplets);
        GameTestSupport.assertFluid(full.getItem(0), Fluids.WATER, 1000 - (int) bottleMb);
        helper.succeed();
    }

    /**
     * No in-game form: queries a powder-snow Big Bucket through the fluid capability and requires
     * it to appear empty.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void powder_snow_is_hidden_from_fluid_capability(GameTestHelper helper) {
        NativeFluidStorageScenarios.powder_snow_is_hidden_from_fluid_capability(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * No in-game form: exchanges milk with Big and Source Buckets through the fluid capability.
     * Fabric has no shared milk fluid, so a milk Big Bucket in a tank or machine slot appears empty
     * to the machine.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void milk_is_exchanged_as_the_loader_milk_fluid(GameTestHelper helper) {
        NativeFluidStorageScenarios.milk_is_exchanged_as_the_loader_milk_fluid(
                helper, StateGameTests::fluidProbe);
    }

    /**
     * No in-game form: fills and drains an assigned Source Bucket capability repeatedly and
     * verifies its identity never changes or depletes.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void source_capability_is_an_infinite_source_and_sink(GameTestHelper helper) {
        NativeFluidStorageScenarios.source_capability_is_an_infinite_source_and_sink(
                helper, StateGameTests::fluidProbe);
    }

    private static NativeFluidStorageScenarios.FluidProbe fluidProbe(ItemStack initial) {
        SimpleContainer container = GameTestSupport.containerOf(initial);
        return new NativeFluidStorageScenarios.FluidProbe() {
            @Override
            public ItemStack stack() {
                return container.getItem(0);
            }

            @Override
            public int fill(StoredFluid offered, boolean execute) {
                long moved =
                        GameTestSupport.insert(
                                GameTestSupport.fluidStorage(container),
                                FabricFluidVariants.toVariant(offered),
                                (long) offered.amount() * GameTestSupport.DROPLETS_PER_MB,
                                execute);
                return (int) (moved / GameTestSupport.DROPLETS_PER_MB);
            }

            @Override
            public StoredFluid drain(int amountMb, boolean execute) {
                StoredFluid available = BucketState.getStoredFluid(stack());
                if (available.isEmpty()) return StoredFluid.EMPTY;
                long moved =
                        GameTestSupport.extract(
                                GameTestSupport.fluidStorage(container),
                                FabricFluidVariants.toVariant(available),
                                (long) amountMb * GameTestSupport.DROPLETS_PER_MB,
                                execute);
                return available.withAmount((int) (moved / GameTestSupport.DROPLETS_PER_MB));
            }

            @Override
            public boolean isEmpty() {
                return GameTestSupport.isEmpty(GameTestSupport.fluidStorage(container));
            }
        };
    }

    /**
     * In game: sixteen empty buckets of each kind fit in one slot, while a bucket holding anything
     * stacks alone; picking up a second Big Bucket of water puts it in its own slot even when both
     * hold the same amount.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void variable_stack_size_tracks_fill_state(GameTestHelper helper) {
        StateScenarios.variable_stack_size_tracks_fill_state(helper);
    }

    /**
     * No in-game form: verifies every shared scenario is wrapped by a GameTest method of this
     * loader, so none silently goes unrun. The loader test classes are the suite's {@code
     * fabric-gametest} entrypoints, the classes Fabric API actually runs.
     *
     * @param helper the GameTest helper
     */
    @GameTest(structure = GameTestSupport.TEMPLATE, maxTicks = GameTestSupport.SHORT_TIMEOUT)
    public void every_shared_scenario_has_a_loader_wrapper(GameTestHelper helper) {
        List<Class<?>> testClasses =
                FabricLoader.getInstance()
                        .getEntrypointContainers("fabric-gametest", Object.class)
                        .stream()
                        .filter(container ->
                                container.getProvider().getMetadata().getId().equals(TEST_MOD_ID))
                        .<Class<?>>map(container -> container.getEntrypoint().getClass())
                        .toList();
        GameTestSupport.assertEveryScenarioWrapped(
                GameTest.class,
                testClasses,
                Set.of(
                        GameTestSupport.scenarioId(
                                BBScenarios.class,
                                "powder_snow_place_event_cancellation_is_atomic"),
                        GameTestSupport.scenarioId(
                                MBScenarios.class,
                                "rejected_aquatic_spawn_preserves_committed_water_and_snapshot"),
                        GameTestSupport.scenarioId(
                                MBScenarios.class,
                                "cancelled_place_check_keeps_aquatic_mob_in_bucket"),
                        GameTestSupport.scenarioId(
                                ProtectionScenarios.class,
                                "cancelled_place_check_denies_player_fluid_place"),
                        GameTestSupport.scenarioId(
                                ProtectionScenarios.class,
                                "cancelled_place_check_restores_replaced_plant_without_drops"),
                        GameTestSupport.scenarioId(
                                ProtectionScenarios.class,
                                "source_bucket_stack_on_cauldron_is_block_use_not_placement")));
        helper.succeed();
    }
}
