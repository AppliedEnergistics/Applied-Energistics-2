package appeng.server.testplots;

import java.util.Objects;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.blockentity.misc.InterfaceBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.helpers.InterfaceLogicHost;
import appeng.helpers.SkyStoneVariantConversion;
import appeng.parts.misc.InterfacePart;
import appeng.parts.p2p.P2PTunnelPart;
import appeng.server.testworld.PlotBuilder;
import appeng.server.testworld.PlotTestHelper;

@TestPlotClass
public final class SkyStoneVariantTestPlots {

    private SkyStoneVariantTestPlots() {
    }

    /**
     * Converts a placed interface block to its sky stone variant and back, checking that its content is kept.
     */
    @TestPlot("sky_stone_variant_block_conversion")
    public static void blockConversion(PlotBuilder plot) {
        var origin = BlockPos.ZERO;
        plot.creativeEnergyCell(origin.below());
        plot.block(origin, AEBlocks.INTERFACE);

        plot.test(helper -> {
            var player = helper.makeMockPlayer(GameType.SURVIVAL);

            helper.startSequence()
                    .thenExecute(() -> {
                        fillInterface(helper.getBlockEntity(origin, InterfaceBlockEntity.class));

                        convertBlock(helper, player, origin, AEItems.SKY_DUST.stack(2));
                        helper.assertBlockPresent(AEBlocks.SKY_STONE_INTERFACE.block(), origin);
                        assertHeldCount(helper, player, origin, 1);
                    })
                    .thenIdle(2)
                    .thenExecute(() -> {
                        var be = helper.getBlockEntity(origin, InterfaceBlockEntity.class);
                        assertInterfaceContent(helper, origin, be);
                        if (be.getMainNode().getNode() == null) {
                            throw helper.assertionException(origin, "grid node was not recreated");
                        }
                        if (!AEBlocks.SKY_STONE_INTERFACE.is(be.getMainMenuIcon())) {
                            throw helper.assertionException(origin, "wrong menu icon " + be.getMainMenuIcon());
                        }

                        // Sky stone dust does nothing on a sky stone variant
                        player.setItemInHand(InteractionHand.MAIN_HAND, AEItems.SKY_DUST.stack());
                        var state = helper.getBlockState(origin);
                        if (SkyStoneVariantConversion.tryConvertBlock(player.getMainHandItem(), state,
                                helper.getLevel(), helper.absolutePos(origin), player)) {
                            throw helper.assertionException(origin, "sky stone variant converted again");
                        }

                        convertBlock(helper, player, origin, AEItems.CERTUS_QUARTZ_DUST.stack());
                        helper.assertBlockPresent(AEBlocks.INTERFACE.block(), origin);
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
        plot.cable(origin).part(Direction.NORTH, AEParts.SKY_STONE_ME_P2P_TUNNEL);

        plot.test(helper -> {
            var player = helper.makeMockPlayer(GameType.SURVIVAL);
            var hitPos = Vec3.atCenterOf(helper.absolutePos(origin));

            helper.startSequence()
                    .thenExecute(() -> {
                        var tunnel = helper.getPart(origin, Direction.NORTH, P2PTunnelPart.class);
                        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.REDSTONE));
                        tunnel.onUseItemOn(player.getMainHandItem(), player, InteractionHand.MAIN_HAND, hitPos);

                        var attuned = helper.getPart(origin, Direction.NORTH, P2PTunnelPart.class);
                        if (attuned.getPartItem() != AEParts.SKY_STONE_REDSTONE_P2P_TUNNEL.asItem()) {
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
                        if (part.getPartItem() != AEParts.SKY_STONE_INTERFACE.asItem()) {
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
