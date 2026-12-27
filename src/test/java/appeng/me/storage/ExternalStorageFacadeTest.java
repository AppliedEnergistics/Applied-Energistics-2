package appeng.me.storage;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.transfer.InfiniteResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.KeyCounter;
import appeng.util.BootstrapMinecraft;

@BootstrapMinecraft
class ExternalStorageFacadeTest {
    /**
     * Handlers for infinite resources report Long.MAX_VALUE as their amount. Regression test for
     * <a href="https://github.com/AppliedEnergistics/Applied-Energistics-2/issues/9161">#9161</a>.
     */
    @Test
    void testInfiniteAmountDoesNotOverflow() {
        var water = AEFluidKey.of(Fluids.WATER);
        var facade = ExternalStorageFacade
                .ofFluidHandler(new InfiniteResourceHandler<>(FluidResource.of(Fluids.WATER)));

        var stacks = new KeyCounter();
        stacks.add(water, AEFluidKey.AMOUNT_BUCKET);
        facade.getAvailableStacks(stacks);

        assertThat(stacks.get(water)).isGreaterThan(AEFluidKey.AMOUNT_BUCKET);
    }
}
