package appeng.blockentity.storage;

import static org.assertj.core.api.Assertions.assertThat;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import io.netty.buffer.Unpooled;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.testframework.junit.EphemeralTestServerProvider;

import appeng.api.stacks.AEFluidKey;
import appeng.core.definitions.AEBlockEntities;
import appeng.core.definitions.AEBlocks;
import appeng.util.BootstrapMinecraft;

@BootstrapMinecraft
@ExtendWith(EphemeralTestServerProvider.class)
class SkyStoneTankBlockEntityTest {
    private static final String UNKNOWN_FLUID = "{tank:{stacks:[{id:\"unknown_mod:fluid\",amount:1000}]}}";

    private final MinecraftServer server;

    SkyStoneTankBlockEntityTest(MinecraftServer server) {
        this.server = server;
    }

    @Test
    void testFluidSurvivesSaveAndSync() throws Exception {
        var tank = load("{tank:{stacks:[{id:\"minecraft:lava\",amount:1500}]}}");
        assertContent(tank, FluidResource.of(Fluids.LAVA), 1500);
        assertContent(load(save(tank)), FluidResource.of(Fluids.LAVA), 1500);
        assertContent(sync(tank), FluidResource.of(Fluids.LAVA), 1500);
    }

    /**
     * A fluid that can't be decoded (e.g. because its mod was removed) must leave an empty tank behind. A tank without
     * a slot crashes the renderer (#9150).
     */
    @Test
    void testUnknownFluidLeavesEmptyTank() throws Exception {
        var tank = load(UNKNOWN_FLUID);
        assertContent(tank, FluidResource.EMPTY, 0);
        assertContent(sync(tank), FluidResource.EMPTY, 0);
    }

    /**
     * Tanks that lost their slot before #9150 was fixed have been saved with an empty list.
     */
    @Test
    void testEmptyListLeavesEmptyTank() throws Exception {
        var tank = load("{tank:{stacks:[]}}");
        assertContent(tank, FluidResource.EMPTY, 0);
        assertContent(sync(tank), FluidResource.EMPTY, 0);
    }

    @Test
    void testTankIsUsableAfterLoadingUnknownFluid() throws Exception {
        var tank = load(UNKNOWN_FLUID);
        var water = FluidResource.of(Fluids.WATER);

        try (var tx = Transaction.open(null)) {
            assertThat(tank.getFluidHandler().insert(water, AEFluidKey.AMOUNT_BUCKET, tx))
                    .isEqualTo(AEFluidKey.AMOUNT_BUCKET);
            tx.commit();
        }

        assertContent(load(save(tank)), water, AEFluidKey.AMOUNT_BUCKET);
    }

    private static void assertContent(SkyStoneTankBlockEntity tank, FluidResource resource, int amount) {
        var handler = tank.getFluidHandler();
        assertThat(handler.size()).isEqualTo(1);
        assertThat(handler.getResource(0)).isEqualTo(resource);
        assertThat(handler.getAmountAsLong(0)).isEqualTo(amount);
    }

    private static SkyStoneTankBlockEntity createTank() {
        return new SkyStoneTankBlockEntity(AEBlockEntities.SKY_STONE_TANK.get(), BlockPos.ZERO,
                AEBlocks.SKY_STONE_TANK.block().defaultBlockState());
    }

    private SkyStoneTankBlockEntity load(String snbt) throws CommandSyntaxException {
        return load(TagParser.parseCompoundFully(snbt));
    }

    private SkyStoneTankBlockEntity load(CompoundTag tag) {
        var tank = createTank();
        tank.loadTag(TagValueInput.create(ProblemReporter.DISCARDING, server.registryAccess(), tag));
        return tank;
    }

    private CompoundTag save(SkyStoneTankBlockEntity tank) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, server.registryAccess());
        tank.saveAdditional(output);
        return output.buildResult();
    }

    /**
     * Sends the given tank to a new client-side tank.
     */
    private SkyStoneTankBlockEntity sync(SkyStoneTankBlockEntity tank) {
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), server.registryAccess(), ConnectionType.NEOFORGE);
        tank.writeToStream(buffer);
        var clientTank = createTank();
        clientTank.readFromStream(buffer);
        return clientTank;
    }
}
