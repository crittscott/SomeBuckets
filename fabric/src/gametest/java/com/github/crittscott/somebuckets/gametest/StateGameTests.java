package com.github.crittscott.somebuckets.gametest;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;

import java.util.Objects;

/** GameTests for state. */
public final class StateGameTests {

    /** Creates a state game tests. */
    public StateGameTests() {}

    /**
     * No in-game form: guards the bucket-sound choice: a fluid's registered fill or empty sound
     * wins, and a fluid without one falls back to vanilla's water or lava bucket sound.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void fluid_sound_resolution_prefers_registered_sound_then_fallback(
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
    public void pristine_bucket_reads_do_not_attach_nbt(GameTestHelper helper) {
        StateScenarios.pristine_bucket_reads_do_not_attach_nbt(helper);
    }

    /**
     * No in-game form: guards that emptying a bucket removes every bucket-state component and keeps
     * unrelated custom data, such as another mod's tag.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void clear_removes_all_content_and_preserves_unrelated_nbt(GameTestHelper helper) {
        StateScenarios.clear_removes_all_content_and_preserves_unrelated_nbt(helper);
    }

    /**
     * No in-game form: guards that setting zero milk, zero powder snow, or no fluid leaves a bucket
     * with no bucket-state component, so it stacks with new empty buckets.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void zero_content_mutators_leave_canonical_empty_state(GameTestHelper helper) {
        StateScenarios.zero_content_mutators_leave_canonical_empty_state(helper);
    }

    /**
     * No in-game form: guards that a Junk Bucket's stored stacks keep their order, counts and
     * custom data, and that empty entries are dropped.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void stored_items_round_trip_with_order_counts_and_tags(GameTestHelper helper) {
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
    public void stored_item_reads_are_detached_and_empty_writes_clean_tags(GameTestHelper helper) {
        StateScenarios.stored_item_reads_are_detached_and_empty_writes_clean_tags(helper);
    }

    /**
     * In game: hover over a Big Bucket of water, a Junk Bucket and a Mob Bucket holding a pig with
     * the game language changed; each tooltip, including the pig's name, appears in that language.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void bucket_tooltips_preserve_translatable_components(GameTestHelper helper) {
        StateScenarios.bucket_tooltips_preserve_translatable_components(helper);
    }

    /**
     * No in-game form: guards that a Mob Bucket releases its stored mobs oldest first and that
     * removing the last one leaves an empty bucket with unrelated custom data kept.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void entity_snapshots_are_fifo_and_final_removal_is_canonical(GameTestHelper helper) {
        StateScenarios.entity_snapshots_are_fifo_and_final_removal_is_canonical(helper);
    }

    /**
     * Entity snapshot network sync preserves payloads.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void entity_snapshot_network_sync_preserves_payloads(GameTestHelper helper) {
        StateScenarios.entity_snapshot_network_sync_preserves_payloads(helper);
    }

    /**
     * No in-game form: guards the crafting remainder a modded recipe that consumes a filled Big
     * Bucket would receive: the same bucket with one unit of water, milk, or powder snow less.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void finite_crafting_remainders_consume_one_unit(GameTestHelper helper) {
        StateScenarios.finite_crafting_remainders_consume_one_unit(helper);
    }

    /**
     * No in-game form: guards that the crafting remainder of a Big Bucket holding its last unit of
     * water, milk, or powder snow is an empty Big Bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void final_finite_crafting_remainder_is_empty(GameTestHelper helper) {
        StateScenarios.final_finite_crafting_remainder_is_empty(helper);
    }

    /**
     * No in-game form: guards that an empty Big Bucket or Source Bucket consumed by a modded recipe
     * leaves nothing behind.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void empty_finite_and_source_buckets_have_no_crafting_remainder(GameTestHelper helper) {
        StateScenarios.empty_finite_and_source_buckets_have_no_crafting_remainder(helper);
    }

    /**
     * No in-game form: guards that a simulated Fabric fluid-storage fill of an empty Big Bucket, as
     * a pipe or tank mod asks before committing, reports the full amount without changing the
     * bucket.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void big_bucket_capability_simulation_does_not_mutate(GameTestHelper helper) {
        SimpleContainer container = GameTestSupport.containerOf(GameTestSupport.big8());
        Storage<FluidVariant> storage = GameTestSupport.fluidStorage(container);

        long filled =
                GameTestSupport.insert(
                        storage,
                        FluidVariant.of(Fluids.WATER),
                        3000L * GameTestSupport.DROPLETS_PER_MB,
                        false);

        GameTestSupport.check(
                filled == 3000L * GameTestSupport.DROPLETS_PER_MB,
                "Simulated fill moved " + filled + " droplets instead of 3000 mB worth");
        GameTestSupport.assertEmpty(container.getItem(0));
        helper.succeed();
    }

    /**
     * No in-game form: guards that Fabric fluid storage drains a Big Bucket by any amount, leaves
     * it unchanged when only simulated, and keeps unrelated item data, as a pipe or tank mod would
     * see.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void big_bucket_capability_partial_drain_and_simulation_preserve_state(
            GameTestHelper helper) {
        ItemStack stack = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 2500);
        GameTestSupport.updateCustomData(stack, tag -> tag.putString("Unrelated", "preserve-me"));
        ItemStack beforeSimulation = stack.copy();
        SimpleContainer container = GameTestSupport.containerOf(stack);

        long simulated =
                GameTestSupport.extract(
                        GameTestSupport.fluidStorage(container),
                        FluidVariant.of(Fluids.WATER),
                        750L * GameTestSupport.DROPLETS_PER_MB,
                        false);

        GameTestSupport.check(
                simulated == 750L * GameTestSupport.DROPLETS_PER_MB,
                "Simulated partial drain moved " + simulated + " droplets instead of 750 mB worth");
        GameTestSupport.assertSameStack(
                beforeSimulation, container.getItem(0), "Simulated drain mutated Big Bucket");

        long executed =
                GameTestSupport.extract(
                        GameTestSupport.fluidStorage(container),
                        FluidVariant.of(Fluids.WATER),
                        750L * GameTestSupport.DROPLETS_PER_MB,
                        true);

        GameTestSupport.check(
                executed == 750L * GameTestSupport.DROPLETS_PER_MB,
                "Executed partial drain moved " + executed + " droplets instead of 750 mB worth");
        ItemStack after = container.getItem(0);
        GameTestSupport.assertFluid(after, Fluids.WATER, 1750);
        GameTestSupport.check(
                "preserve-me"
                        .equals(
                                Objects.requireNonNull(
                                                GameTestSupport.copyCustomData(after),
                                                "Required custom-data fixture is absent")
                                        .getString("Unrelated")),
                "Partial drain removed unrelated NBT");
        helper.succeed();
    }

    /**
     * No in-game form: guards that Fabric fluid storage fills a Big Bucket only to its eight units
     * and that draining the last unit leaves an empty bucket with its unrelated item data kept.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void big_bucket_capability_honors_capacity_and_clears_on_final_drain(
            GameTestHelper helper) {
        ItemStack stack = GameTestSupport.big8();
        GameTestSupport.updateCustomData(stack, tag -> tag.putString("Unrelated", "preserve-me"));
        SimpleContainer container = GameTestSupport.containerOf(stack);

        long filled =
                GameTestSupport.insert(
                        GameTestSupport.fluidStorage(container),
                        FluidVariant.of(Fluids.WATER),
                        9000L * GameTestSupport.DROPLETS_PER_MB,
                        true);
        long drained =
                GameTestSupport.extract(
                        GameTestSupport.fluidStorage(container),
                        FluidVariant.of(Fluids.WATER),
                        8000L * GameTestSupport.DROPLETS_PER_MB,
                        true);

        GameTestSupport.check(
                filled == 8000L * GameTestSupport.DROPLETS_PER_MB,
                "8-unit bucket accepted " + filled + " droplets instead of 8000 mB worth");
        GameTestSupport.check(
                drained == 8000L * GameTestSupport.DROPLETS_PER_MB,
                "Final drain moved " + drained + " droplets instead of 8000 mB worth");
        ItemStack after = container.getItem(0);
        GameTestSupport.assertEmpty(after);
        GameTestSupport.check(
                "preserve-me"
                        .equals(
                                Objects.requireNonNull(
                                                GameTestSupport.copyCustomData(after),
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
    public void finite_content_drain_handles_partial_and_final_milk(GameTestHelper helper) {
        StateScenarios.finite_content_drain_handles_partial_and_final_milk(helper);
    }

    /**
     * No in-game form: guards that Fabric fluid storage cannot add lava to a Big Bucket of water.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void big_bucket_capability_rejects_incompatible_fluid(GameTestHelper helper) {
        ItemStack stack = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 1000);
        ItemStack before = stack.copy();
        SimpleContainer container = GameTestSupport.containerOf(stack);

        long filled =
                GameTestSupport.insert(
                        GameTestSupport.fluidStorage(container),
                        FluidVariant.of(Fluids.LAVA),
                        1000L * GameTestSupport.DROPLETS_PER_MB,
                        true);

        GameTestSupport.check(filled == 0, "Incompatible fluid fill moved " + filled + " droplets");
        GameTestSupport.assertSameStack(
                before, container.getItem(0), "Incompatible fill mutated Big Bucket");
        helper.succeed();
    }

    /**
     * No in-game form: guards that a Big Bucket of milk or powder snow shows no fluid to Fabric
     * fluid storage, so pipe and tank mods cannot move either.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void nonfluid_modes_are_hidden_from_fluid_capability(GameTestHelper helper) {
        ItemStack milk = GameTestSupport.milk(GameTestSupport.big8(), 1000);
        ItemStack powder = GameTestSupport.powder(GameTestSupport.big8(), 1);

        GameTestSupport.check(
                GameTestSupport.isEmpty(
                        GameTestSupport.fluidStorage(GameTestSupport.containerOf(milk))),
                "Milk appeared as a Fabric fluid");
        GameTestSupport.check(
                GameTestSupport.isEmpty(
                        GameTestSupport.fluidStorage(GameTestSupport.containerOf(powder))),
                "Powder snow appeared as a Fabric fluid");
        helper.succeed();
    }

    /**
     * No in-game form: guards Fabric fluid storage on a Source Bucket: an empty one is assigned by
     * any amount of water, and an assigned one then accepts and supplies a full unit without
     * changing.
     *
     * @param helper the GameTest helper
     */
    @GameTest(template = GameTestSupport.TEMPLATE, timeoutTicks = GameTestSupport.SHORT_TIMEOUT)
    public void source_capability_is_an_infinite_source_and_sink(GameTestHelper helper) {
        SimpleContainer container = GameTestSupport.containerOf(GameTestSupport.source());

        long assigned =
                GameTestSupport.insert(
                        GameTestSupport.fluidStorage(container),
                        FluidVariant.of(Fluids.WATER),
                        500L * GameTestSupport.DROPLETS_PER_MB,
                        true);
        long accepted =
                GameTestSupport.insert(
                        GameTestSupport.fluidStorage(container),
                        FluidVariant.of(Fluids.WATER),
                        4000L * GameTestSupport.DROPLETS_PER_MB,
                        true);
        long drained =
                GameTestSupport.extract(
                        GameTestSupport.fluidStorage(container),
                        FluidVariant.of(Fluids.WATER),
                        1000L * GameTestSupport.DROPLETS_PER_MB,
                        true);

        GameTestSupport.check(
                assigned == 500L * GameTestSupport.DROPLETS_PER_MB,
                "Initial Source fill moved " + assigned + " droplets instead of 500 mB worth");
        GameTestSupport.check(
                accepted == 1000L * GameTestSupport.DROPLETS_PER_MB,
                "Assigned Source accepted " + accepted + " droplets instead of 1000 mB worth");
        GameTestSupport.check(
                drained == 1000L * GameTestSupport.DROPLETS_PER_MB,
                "Source drain moved " + drained + " droplets instead of 1000 mB worth");
        GameTestSupport.assertFluid(container.getItem(0), Fluids.WATER, 1000);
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
    public void variable_stack_size_tracks_fill_state(GameTestHelper helper) {
        StateScenarios.variable_stack_size_tracks_fill_state(helper);
    }
}
