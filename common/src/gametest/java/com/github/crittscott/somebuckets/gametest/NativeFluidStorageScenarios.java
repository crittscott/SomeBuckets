package com.github.crittscott.somebuckets.gametest;

import com.github.crittscott.somebuckets.platform.BucketOperations;
import com.github.crittscott.somebuckets.util.BucketState;
import com.github.crittscott.somebuckets.util.StoredFluid;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.Objects;

/** Shared behavioral contract for each loader's native item-fluid storage API. */
final class NativeFluidStorageScenarios {
    private NativeFluidStorageScenarios() {}

    /**
     * No in-game form: simulated native fluid fill leaves the Big Bucket unchanged.
     *
     * @param helper the GameTest harness
     * @param probes factory for accessing native fluid storage on the test stack
     */
    static void big_bucket_capability_simulation_does_not_mutate(
            GameTestHelper helper, ProbeFactory probes) {
        FluidProbe probe = probes.open(GameTestSupport.big8());

        int filled = probe.fill(new StoredFluid(Fluids.WATER, 3_000), false);

        GameTestSupport.check(
                filled == 3_000, "Simulated fill reported " + filled + " mB instead of 3000");
        GameTestSupport.assertEmpty(probe.stack());
        helper.succeed();
    }

    /**
     * No in-game form: simulated and partial native drains preserve identity, components, and
     * state.
     *
     * @param helper the GameTest harness
     * @param probes factory for accessing native fluid storage on the test stack
     */
    static void big_bucket_capability_partial_drain_and_simulation_preserve_state(
            GameTestHelper helper, ProbeFactory probes) {
        ItemStack stack = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 2_500);
        GameTestSupport.updateCustomData(stack, tag -> tag.putString("Unrelated", "preserve-me"));
        FluidProbe probe = probes.open(stack);
        ItemStack beforeSimulation = probe.stack().copy();

        StoredFluid simulated = probe.drain(750, false);

        GameTestSupport.check(
                simulated.fluid() == Fluids.WATER && simulated.amount() == 750,
                "Simulated partial drain returned " + simulated);
        GameTestSupport.assertSameStack(
                beforeSimulation, probe.stack(), "Simulated drain mutated Big Bucket");

        StoredFluid executed = probe.drain(750, true);

        GameTestSupport.check(
                executed.fluid() == Fluids.WATER && executed.amount() == 750,
                "Executed partial drain returned " + executed);
        ItemStack after = probe.stack();
        GameTestSupport.assertFluid(after, Fluids.WATER, 1_750);
        GameTestSupport.check(
                "preserve-me"
                        .equals(
                                Objects.requireNonNull(
                                                GameTestSupport.copyCustomData(after),
                                                "Required custom-data fixture is absent")
                                        .getStringOr("Unrelated", "")),
                "Partial drain removed unrelated components");
        helper.succeed();
    }

    /**
     * No in-game form: native fill honors capacity and the final drain restores canonical
     * emptiness.
     *
     * @param helper the GameTest harness
     * @param probes factory for accessing native fluid storage on the test stack
     */
    static void big_bucket_capability_honors_capacity_and_clears_on_final_drain(
            GameTestHelper helper, ProbeFactory probes) {
        ItemStack stack = GameTestSupport.big8();
        GameTestSupport.updateCustomData(stack, tag -> tag.putString("Unrelated", "preserve-me"));
        FluidProbe probe = probes.open(stack);

        int filled = probe.fill(new StoredFluid(Fluids.WATER, 9_000), true);
        StoredFluid drained = probe.drain(8_000, true);

        GameTestSupport.check(filled == 8_000, "8-unit bucket accepted " + filled + " mB");
        GameTestSupport.check(
                drained.fluid() == Fluids.WATER && drained.amount() == 8_000,
                "Final drain returned " + drained);
        ItemStack after = probe.stack();
        GameTestSupport.assertEmpty(after);
        GameTestSupport.check(
                "preserve-me"
                        .equals(
                                Objects.requireNonNull(
                                                GameTestSupport.copyCustomData(after),
                                                "Required custom-data fixture is absent")
                                        .getStringOr("Unrelated", "")),
                "Final drain removed unrelated components");
        helper.succeed();
    }

    /**
     * No in-game form: native item storage refuses a different fluid without mutation.
     *
     * @param helper the GameTest harness
     * @param probes factory for accessing native fluid storage on the test stack
     */
    static void big_bucket_capability_rejects_incompatible_fluid(
            GameTestHelper helper, ProbeFactory probes) {
        ItemStack stack = GameTestSupport.fluid(GameTestSupport.big8(), Fluids.WATER, 1_000);
        FluidProbe probe = probes.open(stack);
        ItemStack before = probe.stack().copy();

        int filled = probe.fill(new StoredFluid(Fluids.LAVA, 1_000), true);

        GameTestSupport.check(filled == 0, "Incompatible fluid fill reported " + filled + " mB");
        GameTestSupport.assertSameStack(
                before, probe.stack(), "Incompatible fill mutated Big Bucket");
        helper.succeed();
    }

    /**
     * No in-game form: powder-snow mode appears empty through the native fluid API.
     *
     * @param helper the GameTest harness
     * @param probes factory for accessing native fluid storage on the test stack
     */
    static void powder_snow_is_hidden_from_fluid_capability(
            GameTestHelper helper, ProbeFactory probes) {
        FluidProbe powder = probes.open(GameTestSupport.powder(GameTestSupport.big8(), 1));

        GameTestSupport.check(powder.isEmpty(), "Powder snow appeared as a loader fluid");
        helper.succeed();
    }

    /**
     * No in-game form: milk is exchanged through the native fluid API as the loader milk fluid and
     * stays drinkable milk in the bucket. Without a loader milk fluid, milk appears empty.
     *
     * @param helper the GameTest harness
     * @param probes factory for accessing native fluid storage on the test stacks
     */
    static void milk_is_exchanged_as_the_loader_milk_fluid(
            GameTestHelper helper, ProbeFactory probes) {
        Fluid milkFluid = BucketOperations.get().milkFluid();
        FluidProbe held = probes.open(GameTestSupport.milk(GameTestSupport.big8(), 2_000));
        if (milkFluid == null) {
            GameTestSupport.check(held.isEmpty(), "Milk appeared as a loader fluid");
            helper.succeed();
            return;
        }

        FluidProbe empty = probes.open(GameTestSupport.big8());
        int filled = empty.fill(new StoredFluid(milkFluid, 1_500), true);
        GameTestSupport.check(
                filled == 1_000,
                "Big Bucket took " + filled + " mB of milk fluid, not one whole bucket");
        GameTestSupport.check(
                BucketState.getMode(empty.stack()) == BucketState.Mode.MILK
                        && BucketState.getAmount(empty.stack()) == 1_000,
                "Milk fluid was not stored as one bucket of milk");

        StoredFluid partial = held.drain(1_500, true);
        GameTestSupport.check(
                partial.fluid().isSame(milkFluid) && partial.amount() == 1_000,
                "Milk Big Bucket yielded "
                        + partial
                        + " instead of one whole bucket of milk fluid");
        GameTestSupport.check(
                BucketState.getAmount(held.stack()) == 1_000,
                "Milk drain removed the wrong amount");

        FluidProbe source = probes.open(GameTestSupport.milk(GameTestSupport.source(), 1_000));
        StoredFluid supplied = source.drain(1_000, true);
        GameTestSupport.check(
                supplied.fluid().isSame(milkFluid) && supplied.amount() == 1_000,
                "Milk Source Bucket supplied " + supplied);
        GameTestSupport.check(
                BucketState.getMode(source.stack()) == BucketState.Mode.MILK,
                "Milk Source Bucket lost its assignment");
        helper.succeed();
    }

    /**
     * No in-game form: an assigned Source Bucket is an infinite native fluid source and sink.
     *
     * @param helper the GameTest harness
     * @param probes factory for accessing native fluid storage on the test stack
     */
    static void source_capability_is_an_infinite_source_and_sink(
            GameTestHelper helper, ProbeFactory probes) {
        FluidProbe probe = probes.open(GameTestSupport.source());

        int assigned = probe.fill(new StoredFluid(Fluids.WATER, 500), true);
        int accepted = probe.fill(new StoredFluid(Fluids.WATER, 4_000), true);
        StoredFluid drained = probe.drain(1_000, true);

        GameTestSupport.check(assigned == 500, "Initial Source fill reported " + assigned + " mB");
        GameTestSupport.check(accepted == 1_000, "Assigned Source accepted " + accepted + " mB");
        GameTestSupport.check(
                drained.fluid() == Fluids.WATER && drained.amount() == 1_000,
                "Source drain returned " + drained);
        GameTestSupport.assertFluid(probe.stack(), Fluids.WATER, 1_000);
        helper.succeed();
    }

    /** Creates probes for native fluid storage on item stacks. */
    @FunctionalInterface
    interface ProbeFactory {
        /**
         * Opens a native fluid storage probe for a stack.
         *
         * @param stack the item stack to probe
         * @return a probe for the stack's fluid storage
         */
        FluidProbe open(ItemStack stack);
    }

    /** Provides test access to an item stack's native fluid storage. */
    interface FluidProbe {
        /**
         * Gets the stack associated with this probe.
         *
         * @return the probe's current item stack
         */
        ItemStack stack();

        /**
         * Fills or simulates filling the probed storage.
         *
         * @param offered the fluid and amount offered
         * @param execute whether to execute the fill rather than simulate it
         * @return the amount accepted in millibuckets
         */
        int fill(StoredFluid offered, boolean execute);

        /**
         * Drains or simulates draining the probed storage.
         *
         * @param amountMb the requested amount in millibuckets
         * @param execute whether to execute the drain rather than simulate it
         * @return the fluid and amount drained or available to drain
         */
        StoredFluid drain(int amountMb, boolean execute);

        /**
         * Checks whether the probed fluid storage is empty.
         *
         * @return whether the storage appears empty to the native fluid API
         */
        boolean isEmpty();
    }
}
