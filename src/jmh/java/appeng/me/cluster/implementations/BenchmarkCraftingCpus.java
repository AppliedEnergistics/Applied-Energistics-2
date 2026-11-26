package appeng.me.cluster.implementations;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

import appeng.api.networking.IGridNode;
import appeng.blockentity.crafting.CraftingBlockEntity;
import appeng.core.definitions.AEBlockEntities;
import appeng.core.definitions.AEBlocks;

/**
 * Builds {@link CraftingCPUCluster crafting CPUs} for benchmarks, without placing their blocks in a level.
 */
public final class BenchmarkCraftingCpus {
    private BenchmarkCraftingCpus() {
    }

    /**
     * Creates a crafting CPU with the given number of co-processor threads, whose blocks use the given node to access
     * the grid.
     */
    public static CraftingCPUCluster create(ServerLevel level, IGridNode node, int coProcessors) {
        var cluster = new CraftingCPUCluster(BlockPos.ZERO, BlockPos.ZERO);
        // The first block becomes the core block that the cluster gets its node and level from
        cluster.addBlockEntity(new UnitBlockEntity(level, node, Long.MAX_VALUE / 2, 0));
        for (var remaining = coProcessors; remaining > 0; remaining -= 16) {
            cluster.addBlockEntity(new UnitBlockEntity(level, node, 0, Math.min(16, remaining)));
        }
        return cluster;
    }

    /**
     * A crafting unit that is not part of a level.
     */
    private static class UnitBlockEntity extends CraftingBlockEntity {
        private final ServerLevel level;
        private final IGridNode node;
        private final long storageBytes;
        private final int acceleratorThreads;

        UnitBlockEntity(ServerLevel level, IGridNode node, long storageBytes, int acceleratorThreads) {
            super(AEBlockEntities.CRAFTING_UNIT.get(), BlockPos.ZERO,
                    AEBlocks.CRAFTING_UNIT.block().defaultBlockState());
            this.level = level;
            this.node = node;
            this.storageBytes = storageBytes;
            this.acceleratorThreads = acceleratorThreads;
        }

        @Override
        public ServerLevel getLevel() {
            return level;
        }

        @Override
        public IGridNode getActionableNode() {
            return node;
        }

        @Override
        public long getStorageBytes() {
            return storageBytes;
        }

        @Override
        public int getAcceleratorThreads() {
            return acceleratorThreads;
        }

        @Override
        public void saveChanges() {
            // Not part of a level, so there's nothing to save
        }
    }
}
