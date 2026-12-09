package appeng.server.testplots;

import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayer;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.blockentity.crafting.PatternProviderBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.core.network.serverbound.QuickMovePatternPacket;
import appeng.menu.implementations.PatternAccessTermMenu;
import appeng.menu.locator.MenuLocators;
import appeng.parts.reporting.PatternAccessTerminalPart;
import appeng.server.testworld.PlotBuilder;
import appeng.server.testworld.PlotTestHelper;

@TestPlotClass
public final class PatternAccessTerminalTestPlots {
    private static final BlockPos TERMINAL = BlockPos.ZERO;
    // Pattern provider next to a molecular assembler without upgrades
    private static final BlockPos ASSEMBLER_PROVIDER = new BlockPos(1, 1, 0);
    // Pattern provider next to a molecular assembler with a speed card, which puts it in a different group
    private static final BlockPos UPGRADED_ASSEMBLER_PROVIDER = new BlockPos(3, 1, 0);
    // Pattern provider next to a chest
    private static final BlockPos CHEST_PROVIDER = new BlockPos(5, 1, 0);

    private PatternAccessTerminalTestPlots() {
    }

    /**
     * Shift-clicking a crafting pattern should move it into a provider next to a molecular assembler, even if the
     * assemblers are in different groups (here: because only one of them has a speed card).
     */
    @TestPlot("pattern_access_terminal_quick_move_crafting_pattern")
    public static void quickMoveCraftingPattern(PlotBuilder plot) {
        buildPlot(plot);
        plot.test(helper -> helper.startSequence()
                .thenWaitUntil(() -> checkProvidersActive(helper))
                .thenExecute(() -> {
                    var assemblerProvider = getProvider(helper, ASSEMBLER_PROVIDER);
                    var upgradedAssemblerProvider = getProvider(helper, UPGRADED_ASSEMBLER_PROVIDER);
                    helper.check(!assemblerProvider.getTerminalGroup()
                            .equals(upgradedAssemblerProvider.getTerminalGroup()),
                            "the two assembler providers should be in different groups");

                    var pattern = CraftingPatternHelper.encodeShapelessCraftingRecipe(helper.getLevel(),
                            new ItemStack(Items.OAK_LOG));
                    quickMovePattern(helper, pattern);

                    helper.check(countPatterns(assemblerProvider) + countPatterns(upgradedAssemblerProvider) == 1,
                            "crafting pattern should have been moved to a provider next to an assembler");
                    helper.check(countPatterns(getProvider(helper, CHEST_PROVIDER)) == 0,
                            "crafting pattern should not have been moved to the provider next to the chest");
                })
                .thenSucceed());
    }

    /**
     * Shift-clicking a processing pattern should still move it into the only provider that isn't next to an assembler.
     */
    @TestPlot("pattern_access_terminal_quick_move_processing_pattern")
    public static void quickMoveProcessingPattern(PlotBuilder plot) {
        buildPlot(plot);
        plot.test(helper -> helper.startSequence()
                .thenWaitUntil(() -> checkProvidersActive(helper))
                .thenExecute(() -> {
                    var pattern = PatternDetailsHelper.encodeProcessingPattern(
                            List.of(new GenericStack(AEItemKey.of(Items.COBBLESTONE), 1)),
                            List.of(new GenericStack(AEItemKey.of(Items.STONE), 1)));
                    quickMovePattern(helper, pattern);

                    helper.check(countPatterns(getProvider(helper, CHEST_PROVIDER)) == 1,
                            "processing pattern should have been moved to the provider next to the chest");
                    helper.check(countPatterns(getProvider(helper, ASSEMBLER_PROVIDER)) == 0
                            && countPatterns(getProvider(helper, UPGRADED_ASSEMBLER_PROVIDER)) == 0,
                            "processing pattern should not have been moved to a provider next to an assembler");
                })
                .thenSucceed());
    }

    private static void buildPlot(PlotBuilder plot) {
        plot.creativeEnergyCell(TERMINAL.below());
        plot.cable("[0,5] 0 0");
        plot.part(TERMINAL, Direction.NORTH, AEParts.PATTERN_ACCESS_TERMINAL);

        plot.block(ASSEMBLER_PROVIDER, AEBlocks.PATTERN_PROVIDER);
        plot.block(ASSEMBLER_PROVIDER.above(), AEBlocks.MOLECULAR_ASSEMBLER);

        plot.block(UPGRADED_ASSEMBLER_PROVIDER, AEBlocks.PATTERN_PROVIDER);
        plot.blockEntity(UPGRADED_ASSEMBLER_PROVIDER.above(), AEBlocks.MOLECULAR_ASSEMBLER,
                assembler -> assembler.getUpgrades().addItems(AEItems.SPEED_CARD.stack()));

        plot.block(CHEST_PROVIDER, AEBlocks.PATTERN_PROVIDER);
        plot.chest(CHEST_PROVIDER.above());
    }

    private static void checkProvidersActive(PlotTestHelper helper) {
        for (var pos : List.of(ASSEMBLER_PROVIDER, UPGRADED_ASSEMBLER_PROVIDER, CHEST_PROVIDER)) {
            helper.check(getProvider(helper, pos).getMainNode().isActive(), "pattern provider is not active", pos);
        }
    }

    private static PatternProviderBlockEntity getProvider(PlotTestHelper helper, BlockPos pos) {
        return helper.getBlockEntity(pos, PatternProviderBlockEntity.class);
    }

    private static int countPatterns(PatternProviderBlockEntity provider) {
        var count = 0;
        for (var stack : provider.getLogic().getPatternInv()) {
            count += stack.getCount();
        }
        return count;
    }

    /**
     * Simulates shift-clicking the pattern from the player inventory while every pattern provider is shown in the
     * terminal.
     */
    private static void quickMovePattern(PlotTestHelper helper, ItemStack pattern) {
        var part = helper.getPart(TERMINAL, Direction.NORTH, PatternAccessTerminalPart.class);
        // Use a separate fake player, so we don't interfere with the shared one
        var player = new FakePlayer(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "test-pattern-access-terminal"));
        try {
            helper.check(PatternDetailsHelper.decodePattern(pattern, helper.getLevel()) != null,
                    "test pattern couldn't be decoded");
            player.getInventory().setItem(0, pattern);

            // NeoForge's FakePlayer ignores openMenu, so we have to set the menu ourselves
            var menu = new PatternAccessTermMenu(1, player.getInventory(), part);
            menu.setLocator(MenuLocators.forPart(part));
            player.containerMenu = menu;
            // Opening the menu normally would do this, and it registers the pattern providers with the menu
            menu.broadcastChanges();

            var clickedSlot = -1;
            for (var slot : menu.slots) {
                if (slot.container == player.getInventory() && slot.getContainerSlot() == 0) {
                    clickedSlot = slot.index;
                }
            }
            helper.check(clickedSlot != -1, "couldn't find the player inventory slot in the menu");

            // Simulates the client shift-clicking the pattern while it shows every pattern container
            new QuickMovePatternPacket(menu.containerId, clickedSlot, menu.getContainerIds()).handleOnServer(player);

            helper.check(player.getInventory().getItem(0).isEmpty(),
                    "pattern should have been moved out of the player inventory");
        } finally {
            player.closeContainer();
        }
    }

}
