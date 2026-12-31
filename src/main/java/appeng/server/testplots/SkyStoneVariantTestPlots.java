package appeng.server.testplots;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import appeng.api.networking.IGridNode;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.blockentity.crafting.CraftingBlockEntity;
import appeng.blockentity.misc.InterfaceBlockEntity;
import appeng.blockentity.qnb.QuantumBridgeBlockEntity;
import appeng.blockentity.spatial.SpatialPylonBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.helpers.InterfaceLogicHost;
import appeng.helpers.SkyStoneVariantConversion;
import appeng.me.cluster.implementations.CraftingCPUCluster;
import appeng.parts.misc.InterfacePart;
import appeng.parts.p2p.P2PTunnelPart;
import appeng.server.testworld.PlotBuilder;
import appeng.server.testworld.PlotTestHelper;

@TestPlotClass
public final class SkyStoneVariantTestPlots {

    private SkyStoneVariantTestPlots() {
    }

    /**
     * Converts a placed interface block to its sky stone variant and back, checking that its block entity and grid node
     * are kept.
     */
    @TestPlot("sky_stone_variant_block_conversion")
    public static void blockConversion(PlotBuilder plot) {
        var origin = BlockPos.ZERO;
        plot.creativeEnergyCell(origin.below());
        plot.block(origin, AEBlocks.INTERFACE);

        plot.test(helper -> {
            var player = helper.makeMockPlayer(GameType.SURVIVAL);
            var original = new Object() {
                InterfaceBlockEntity blockEntity;
                IGridNode node;
            };

            helper.startSequence()
                    .thenWaitUntil(() -> helper.check(
                            helper.getBlockEntity(origin, InterfaceBlockEntity.class).getMainNode().isReady(),
                            "grid node is not ready", origin))
                    .thenExecute(() -> {
                        original.blockEntity = helper.getBlockEntity(origin, InterfaceBlockEntity.class);
                        original.node = original.blockEntity.getMainNode().getNode();
                        fillInterface(original.blockEntity);

                        convertBlock(helper, player, origin, AEItems.SKY_DUST.stack(2));
                        helper.assertBlockPresent(AEBlocks.INTERFACE.skyStone().block(), origin);
                        assertHeldCount(helper, player, origin, 1);
                    })
                    .thenIdle(2)
                    .thenExecute(() -> {
                        var be = helper.getBlockEntity(origin, InterfaceBlockEntity.class);
                        helper.check(be == original.blockEntity, "block entity was replaced", origin);
                        helper.check(be.getMainNode().getNode() == original.node, "grid node was replaced", origin);
                        assertInterfaceContent(helper, origin, be);
                        if (!AEBlocks.INTERFACE.skyStone().is(be.getMainMenuIcon())) {
                            throw helper.assertionException(origin, "wrong menu icon " + be.getMainMenuIcon());
                        }
                        var visual = be.getMainNode().getNode().getVisualRepresentation();
                        helper.check(visual != null && visual.is(AEBlocks.INTERFACE.skyStone().asItem()),
                                "wrong grid node visual representation " + visual, origin);

                        // Sky stone dust does nothing on a sky stone variant
                        player.setItemInHand(InteractionHand.MAIN_HAND, AEItems.SKY_DUST.stack());
                        var state = helper.getBlockState(origin);
                        if (SkyStoneVariantConversion.tryConvertBlock(player.getMainHandItem(), state,
                                helper.getLevel(), helper.absolutePos(origin), player)) {
                            throw helper.assertionException(origin, "sky stone variant converted again");
                        }

                        convertBlock(helper, player, origin, AEItems.CERTUS_QUARTZ_DUST.stack());
                        helper.assertBlockPresent(AEBlocks.INTERFACE.block(), origin);
                        helper.check(helper.getBlockEntity(origin, InterfaceBlockEntity.class) == original.blockEntity,
                                "block entity was replaced when converting back", origin);
                        assertHeldCount(helper, player, origin, 0);
                        assertInterfaceContent(helper, origin,
                                helper.getBlockEntity(origin, InterfaceBlockEntity.class));
                        helper.assertItemEntityNotPresent(Items.STICK);
                        helper.assertItemEntityNotPresent(AEItems.FUZZY_CARD.asItem());
                    })
                    .thenSucceed();
        });
    }

    /**
     * Converts a placed interface part to its sky stone variant and back, checking that its content is kept.
     */
    /**
     * Attuning a sky stone P2P tunnel keeps its sky stone style, and dust used on a P2P tunnel converts it rather than
     * being treated as an attunement item.
     */
    @TestPlot("sky_stone_variant_p2p_attunement")
    public static void p2pAttunement(PlotBuilder plot) {
        var origin = BlockPos.ZERO;
        plot.cable(origin).part(Direction.NORTH, AEParts.ME_P2P_TUNNEL.skyStone());

        plot.test(helper -> {
            var player = helper.makeMockPlayer(GameType.SURVIVAL);
            var hitPos = Vec3.atCenterOf(helper.absolutePos(origin));

            helper.startSequence()
                    .thenExecute(() -> {
                        var tunnel = helper.getPart(origin, Direction.NORTH, P2PTunnelPart.class);
                        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.REDSTONE));
                        tunnel.onUseItemOn(player.getMainHandItem(), player, InteractionHand.MAIN_HAND, hitPos);

                        var attuned = helper.getPart(origin, Direction.NORTH, P2PTunnelPart.class);
                        if (attuned.getPartItem() != AEParts.REDSTONE_P2P_TUNNEL.skyStone().asItem()) {
                            throw helper.assertionException(origin, "wrong attuned tunnel " + attuned.getPartItem());
                        }

                        player.setItemInHand(InteractionHand.MAIN_HAND, AEItems.CERTUS_QUARTZ_DUST.stack());
                        attuned.onUseItemOn(player.getMainHandItem(), player, InteractionHand.MAIN_HAND, hitPos);
                        var reverted = helper.getPart(origin, Direction.NORTH, P2PTunnelPart.class);
                        if (reverted.getPartItem() != AEParts.REDSTONE_P2P_TUNNEL.asItem()) {
                            throw helper.assertionException(origin, "wrong reverted tunnel " + reverted.getPartItem());
                        }
                    })
                    .thenSucceed();
        });
    }

    /**
     * Upgrading a sky stone crafting unit in world, and removing the upgrade again, keeps the sky stone style.
     */
    @TestPlot("sky_stone_variant_crafting_unit_upgrade")
    public static void craftingUnitUpgrade(PlotBuilder plot) {
        var origin = BlockPos.ZERO;
        plot.block(origin, AEBlocks.CRAFTING_UNIT.skyStone());

        plot.test(helper -> {
            var player = helper.makeMockPlayer(GameType.SURVIVAL);
            var absolutePos = helper.absolutePos(origin);
            var hit = new BlockHitResult(Vec3.atCenterOf(absolutePos), Direction.UP, absolutePos, false);

            helper.startSequence()
                    .thenExecute(() -> {
                        player.setItemInHand(InteractionHand.MAIN_HAND, AEItems.CELL_COMPONENT_1K.stack());
                        helper.getLevel().getBlockState(absolutePos).useItemOn(player.getMainHandItem(),
                                helper.getLevel(), player, InteractionHand.MAIN_HAND, hit);
                        helper.assertBlockPresent(AEBlocks.CRAFTING_STORAGE_1K.skyStone().block(), origin);
                        assertHeldCount(helper, player, origin, 0);

                        player.setShiftKeyDown(true);
                        helper.getLevel().getBlockState(absolutePos).useWithoutItem(helper.getLevel(), player, hit);
                        helper.assertBlockPresent(AEBlocks.CRAFTING_UNIT.skyStone().block(), origin);
                        if (!player.getInventory().contains(AEItems.CELL_COMPONENT_1K.stack())) {
                            throw helper.assertionException(origin, "the removed upgrade was not returned");
                        }
                    })
                    .thenSucceed();
        });
    }

    /**
     * A quantum bridge can be built from a mix of regular and sky stone quantum rings.
     */
    @TestPlot("sky_stone_variant_mixed_quantum_bridge")
    public static void mixedQuantumBridge(PlotBuilder plot) {
        var origin = BlockPos.ZERO;
        plot.creativeEnergyCell(origin.below(2));
        plot.block(origin, AEBlocks.QUANTUM_LINK);
        for (var x = -1; x <= 1; x++) {
            for (var y = -1; y <= 1; y++) {
                if (x != 0 || y != 0) {
                    plot.block(origin.offset(x, y, 0),
                            x == 0 ? AEBlocks.QUANTUM_RING.skyStone() : AEBlocks.QUANTUM_RING);
                }
            }
        }

        plot.test(helper -> helper.succeedWhen(() -> {
            var link = helper.getBlockEntity(origin, QuantumBridgeBlockEntity.class);
            helper.check(link.isFormed(), "quantum bridge is not formed", origin);
        }));
    }

    /**
     * Converting a block of a formed crafting CPU keeps the CPU, so it would also keep a running job.
     */
    @TestPlot("sky_stone_variant_crafting_cpu_conversion")
    public static void craftingCpuConversion(PlotBuilder plot) {
        var origin = BlockPos.ZERO;
        plot.creativeEnergyCell(origin.below());
        plot.block("[0,1] 0 0", AEBlocks.CRAFTING_STORAGE_1K);

        plot.test(helper -> {
            var player = helper.makeMockPlayer(GameType.SURVIVAL);
            var original = new Object() {
                CraftingCPUCluster cluster;
            };

            helper.startSequence()
                    .thenWaitUntil(() -> helper.check(
                            helper.getBlockEntity(origin, CraftingBlockEntity.class).getCluster() != null,
                            "crafting CPU is not formed", origin))
                    .thenExecute(() -> {
                        original.cluster = helper.getBlockEntity(origin, CraftingBlockEntity.class).getCluster();
                        convertBlock(helper, player, origin, AEItems.SKY_DUST.stack());
                        helper.assertBlockPresent(AEBlocks.CRAFTING_STORAGE_1K.skyStone().block(), origin);
                    })
                    .thenIdle(5)
                    .thenExecute(() -> {
                        for (var pos : List.of(origin, origin.east())) {
                            var cluster = helper.getBlockEntity(pos, CraftingBlockEntity.class).getCluster();
                            helper.check(cluster == original.cluster, "crafting CPU was re-formed", pos);
                            helper.check(!cluster.isDestroyed(), "crafting CPU was destroyed", pos);
                        }
                    })
                    .thenSucceed();
        });
    }

    /**
     * Converting the blocks of a valid spatial pylon structure one by one keeps the structure valid.
     */
    @TestPlot(value = "sky_stone_variant_spatial_pylon_conversion", maxTicks = 600)
    public static void spatialPylonConversion(PlotBuilder plot) {
        var pylons = new ArrayList<BlockPos>();
        plot.creativeEnergyCell("0 0 0");
        for (var i = 1; i <= 3; i++) {
            pylons.add(new BlockPos(i, 0, 0));
            pylons.add(new BlockPos(0, i, 0));
            pylons.add(new BlockPos(0, 0, i));
        }
        for (var pos : pylons) {
            plot.block(pos, AEBlocks.SPATIAL_PYLON);
        }
        plot.block(new BlockPos(-1, 0, 0), AEBlocks.SPATIAL_IO_PORT);

        plot.test(helper -> {
            var player = helper.makeMockPlayer(GameType.CREATIVE);
            var sequence = helper.startSequence()
                    .thenWaitUntil(() -> assertPylonsValid(helper, pylons));
            for (var pos : pylons) {
                sequence = sequence
                        .thenExecute(() -> {
                            var absolutePos = helper.absolutePos(pos);
                            var level = helper.getLevel();
                            player.setItemInHand(InteractionHand.MAIN_HAND, AEItems.SKY_DUST.stack());
                            if (!SkyStoneVariantConversion.tryConvertBlock(player.getMainHandItem(),
                                    level.getBlockState(absolutePos), level, absolutePos, player)) {
                                throw helper.assertionException(pos, "pylon was not converted");
                            }
                        })
                        // The structure must become valid again on its own
                        .thenIdle(40)
                        .thenExecute(() -> assertPylonsValid(helper, pylons));
            }
            sequence.thenSucceed();
        });
    }

    private static void assertPylonsValid(PlotTestHelper helper, List<BlockPos> pylons) {
        for (var pos : pylons) {
            var pylon = helper.getBlockEntity(pos, SpatialPylonBlockEntity.class);
            var cluster = pylon.getCluster();
            helper.check(cluster != null, "pylon is not part of a cluster", pos);
            helper.check(cluster.isValid(), "pylon structure is not valid", pos);
            helper.check(pylon.getClientState().online(), "pylon is not shown as online", pos);
        }
    }

    @TestPlot("sky_stone_variant_part_conversion")
    public static void partConversion(PlotBuilder plot) {
        var origin = BlockPos.ZERO;
        plot.creativeEnergyCell(origin.below());
        plot.cable(origin).part(Direction.NORTH, AEParts.INTERFACE);

        plot.test(helper -> {
            var player = helper.makeMockPlayer(GameType.SURVIVAL);

            helper.startSequence()
                    .thenExecute(() -> {
                        var part = helper.getPart(origin, Direction.NORTH, InterfacePart.class);
                        fillInterface(part);

                        player.setItemInHand(InteractionHand.MAIN_HAND, AEItems.SKY_DUST.stack());
                        if (!SkyStoneVariantConversion.tryConvertPart(part, player.getMainHandItem(), player)) {
                            throw helper.assertionException(origin, "part was not converted");
                        }
                        assertHeldCount(helper, player, origin, 0);
                    })
                    .thenIdle(2)
                    .thenExecute(() -> {
                        var part = helper.getPart(origin, Direction.NORTH, InterfacePart.class);
                        if (part.getPartItem() != AEParts.INTERFACE.skyStone().asItem()) {
                            throw helper.assertionException(origin, "wrong part item " + part.getPartItem());
                        }
                        assertInterfaceContent(helper, origin, part);
                        if (part.getMainNode().getNode() == null) {
                            throw helper.assertionException(origin, "grid node was not recreated");
                        }

                        player.setItemInHand(InteractionHand.MAIN_HAND, AEItems.CERTUS_QUARTZ_DUST.stack());
                        if (!SkyStoneVariantConversion.tryConvertPart(part, player.getMainHandItem(), player)) {
                            throw helper.assertionException(origin, "part was not converted back");
                        }
                        var revertedPart = helper.getPart(origin, Direction.NORTH, InterfacePart.class);
                        if (revertedPart.getPartItem() != AEParts.INTERFACE.asItem()) {
                            throw helper.assertionException(origin, "wrong part item " + revertedPart.getPartItem());
                        }
                        assertInterfaceContent(helper, origin, revertedPart);
                        helper.assertItemEntityNotPresent(Items.STICK);
                    })
                    .thenSucceed();
        });
    }

    private static void convertBlock(PlotTestHelper helper, Player player, BlockPos pos,
            ItemStack dust) {
        player.setItemInHand(InteractionHand.MAIN_HAND, dust);
        var state = helper.getBlockState(pos);
        if (!SkyStoneVariantConversion.tryConvertBlock(player.getMainHandItem(), state, helper.getLevel(),
                helper.absolutePos(pos), player)) {
            throw helper.assertionException(pos, "block was not converted");
        }
    }

    private static void assertHeldCount(PlotTestHelper helper, Player player, BlockPos pos, int expected) {
        var count = player.getMainHandItem().getCount();
        if (count != expected) {
            throw helper.assertionException(pos, "expected " + expected + " dust to remain, but got " + count);
        }
    }

    private static void fillInterface(InterfaceLogicHost host) {
        var logic = host.getInterfaceLogic();
        logic.getConfig().setStack(1, new GenericStack(AEItemKey.of(Items.DIAMOND), 1));
        logic.getStorage().setStack(0, new GenericStack(AEItemKey.of(Items.STICK), 10));
        logic.getUpgrades().addItems(AEItems.FUZZY_CARD.stack());
    }

    private static void assertInterfaceContent(PlotTestHelper helper, BlockPos pos, InterfaceLogicHost host) {
        var logic = host.getInterfaceLogic();
        if (!Objects.equals(logic.getStorage().getStack(0), new GenericStack(AEItemKey.of(Items.STICK), 10))) {
            throw helper.assertionException(pos, "storage not kept: " + logic.getStorage().getStack(0));
        }
        if (!Objects.equals(logic.getConfig().getKey(1), AEItemKey.of(Items.DIAMOND))) {
            throw helper.assertionException(pos, "config not kept: " + logic.getConfig().getKey(1));
        }
        if (!logic.getUpgrades().isInstalled(AEItems.FUZZY_CARD)) {
            throw helper.assertionException(pos, "upgrades not kept");
        }
    }
}
