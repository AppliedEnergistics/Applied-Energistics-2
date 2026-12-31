package appeng.me.cells;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;

import appeng.api.config.Actionable;
import appeng.api.ids.AEComponents;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.StorageCells;
import appeng.api.storage.cells.CellState;
import appeng.core.definitions.AEItems;
import appeng.me.helpers.BaseActionSource;
import appeng.util.BootstrapMinecraft;

@BootstrapMinecraft
public class BasicInventoryTest {
    private static final IActionSource SRC = new BaseActionSource();

    /**
     * Check that we can extract more than MAX_INT fluid at once from a cell. Regression test for
     * <a href="https://github.com/AppliedEnergistics/Applied-Energistics-2/issues/6794">#6794</a>
     */
    @Test
    void testFluidExtract() {
        var item = AEItems.FLUID_CELL_256K.asItem();
        var stack = new ItemStack(item);
        var cell = StorageCells.getCellInventory(stack, null);
        Objects.requireNonNull(cell);
        // Values are more than Integer.MAX_VALUE
        long testAmount = 40_000L * AEFluidKey.AMOUNT_BUCKET;
        assertThat(cell.insert(AEFluidKey.of(Fluids.LAVA), testAmount, Actionable.MODULATE, SRC))
                .isEqualTo(testAmount);
        assertThat(cell.extract(AEFluidKey.of(Fluids.LAVA), testAmount, Actionable.MODULATE, SRC))
                .isEqualTo(testAmount);
    }

    @Test
    void testTypeLimit() {
        var item = AEItems.ITEM_CELL_1K.get();
        var stack = new ItemStack(item);
        var cell = StorageCells.getCellInventory(stack, null);
        Objects.requireNonNull(cell);

        var maxTypes = item.getTotalTypes(stack);
        var keys = generateDifferentKeys(128);

        for (int i = 0; i < maxTypes; ++i) {
            assertThat(cell.insert(keys[i], 1, Actionable.MODULATE, SRC)).isEqualTo(1);
        }

        // Can't insert new types!
        assertThat(cell.insert(keys[maxTypes], 1, Actionable.MODULATE, SRC)).isEqualTo(0);

        for (int i = 0; i < maxTypes; ++i) {
            assertThat(cell.insert(keys[i], 1, Actionable.MODULATE, SRC)).isEqualTo(1);
        }
    }

    @Test
    void testSingleType() {
        var item = AEItems.ITEM_CELL_1K.get();
        var stack = new ItemStack(item);
        var cell = StorageCells.getCellInventory(stack, null);
        Objects.requireNonNull(cell);

        long maxItems = (long) (item.getBytes(stack) - item.getBytesPerType(stack))
                * AEKeyType.items().getAmountPerByte();

        assertThat(cell.insert(AEItemKey.of(Items.DIAMOND_PICKAXE), Long.MAX_VALUE, Actionable.MODULATE, SRC))
                .isEqualTo(maxItems);
    }

    @Test
    void testEvenDistribution() {
        var item = AEItems.ITEM_CELL_1K.get();
        var stack = new ItemStack(item);
        item.getUpgrades(stack).addItems(AEItems.EQUAL_DISTRIBUTION_CARD.stack());
        var cell = StorageCells.getCellInventory(stack, null);
        Objects.requireNonNull(cell);

        int totalTypes = item.getTotalTypes(stack);
        long maxTotalCount = (item.getBytes(stack) - (long) totalTypes * item.getBytesPerType(stack))
                * AEKeyType.items().getAmountPerByte();
        // Should be inserted for the first totalTypes-1 types
        long maxItemsPerType = (long) Math.ceil((double) maxTotalCount / item.getTotalTypes(stack));
        // Should be inserted for the very last type
        long lastTypeItems = maxTotalCount - maxItemsPerType * (totalTypes - 1);

        var keys = generateDifferentKeys(totalTypes);

        // Check that totalTypes-1 keys are correctly limited by the distribution card
        for (int i = 0; i < totalTypes - 1; ++i) {
            assertThat(cell.insert(keys[i], Long.MAX_VALUE, Actionable.MODULATE, SRC)).isEqualTo(maxItemsPerType);
        }
        // Check that the last one is limited to a lower number (since the distribution is not perfectly even)
        assertThat(cell.insert(keys[totalTypes - 1], Long.MAX_VALUE, Actionable.MODULATE, SRC))
                .isEqualTo(lastTypeItems);
        // Check that the cell is now full, as it should be.
        assertThat(cell.getStatus()).isEqualTo(CellState.FULL);
    }

    @Test
    void testVoidUpgrade() {
        var item = AEItems.ITEM_CELL_1K.get();
        var stack = new ItemStack(item);
        item.getUpgrades(stack).addItems(AEItems.VOID_CARD.stack());

        // Setup whitelist
        var allowed = AEItemKey.of(Items.DIAMOND);
        var allowed2 = AEItemKey.of(Items.DIAMOND_BLOCK);
        var rejected = AEItemKey.of(Items.GOLD_INGOT);
        item.getConfigInventory(stack).addFilter(allowed).addFilter(allowed2);

        var cell = StorageCells.getCellInventory(stack, null);
        Objects.requireNonNull(cell);

        // Ensure that the first insert voids.
        assertThat(cell.insert(allowed, Long.MAX_VALUE, Actionable.MODULATE, SRC)).isEqualTo(Long.MAX_VALUE);
        // Ensure that subsequent inserts void too even if the cell is full.
        assertThat(cell.insert(allowed, Long.MAX_VALUE, Actionable.MODULATE, SRC)).isEqualTo(Long.MAX_VALUE);
        assertThat(cell.insert(allowed2, Long.MAX_VALUE, Actionable.MODULATE, SRC)).isEqualTo(Long.MAX_VALUE);

        // Ensure that items that don't match the filter don't get voided.
        assertThat(cell.insert(rejected, Long.MAX_VALUE, Actionable.MODULATE, SRC)).isZero();
    }

    @Test
    void testVoidUpgradeUnformatted() {
        var item = AEItems.ITEM_CELL_1K.get();
        var stack = new ItemStack(item);
        item.getUpgrades(stack).addItems(AEItems.VOID_CARD.stack());

        var cell = StorageCells.getCellInventory(stack, null);
        Objects.requireNonNull(cell);

        // Ensure that the first insert of a single type voids only excess.
        var filler = AEItemKey.of(Items.DIAMOND);
        assertThat(cell.insert(filler, Long.MAX_VALUE, Actionable.MODULATE, SRC)).isEqualTo(Long.MAX_VALUE);
        assertThat(cell.getAvailableStacks().get(filler)).isNotZero();
        // Ensure that new item types that the cell cannot store don't get voided.
        var rejected = AEItemKey.of(Items.STICK);
        assertThat(cell.insert(rejected, Long.MAX_VALUE, Actionable.MODULATE, SRC)).isZero();

        // Part two, fill cell with 63 different types this time.
        cell.extract(filler, Long.MAX_VALUE, Actionable.MODULATE, SRC);
        item.getUpgrades(stack).removeItems(1, AEItems.VOID_CARD.stack(), null);
        item.getUpgrades(stack).addItems(AEItems.EQUAL_DISTRIBUTION_CARD.stack());
        cell = StorageCells.getCellInventory(stack, null);
        Objects.requireNonNull(cell);

        var maxTypes = item.getTotalTypes(stack);
        var keys = generateDifferentKeys(maxTypes);

        for (int i = 0; i < maxTypes; ++i) {
            cell.insert(keys[i], Long.MAX_VALUE, Actionable.MODULATE, SRC);
        }

        item.getUpgrades(stack).addItems(AEItems.VOID_CARD.stack());
        cell = StorageCells.getCellInventory(stack, null);
        Objects.requireNonNull(cell);

        // Ensure that inserting an already-stored item voids.
        assertThat(cell.insert(keys[0], Long.MAX_VALUE, Actionable.MODULATE, SRC)).isEqualTo(Long.MAX_VALUE);
        // Ensure that items that aren't on the cell don't get voided.
        assertThat(cell.insert(rejected, Long.MAX_VALUE, Actionable.MODULATE, SRC)).isZero();
    }

    /**
     * Regression test for <a href="https://github.com/AppliedEnergistics/Applied-Energistics-2/issues/9113">#9113</a>:
     * when previously distinct items in a cell deserialize to identical {@code AEKey}s (e.g. after a mod update removes
     * a data component), their stored amounts must be merged instead of overwriting and losing items.
     */
    @Test
    void testMergeDuplicateKeysOnLoad() {
        var cellStack = AEItems.ITEM_CELL_1K.stack();
        var cell = BasicCellInventory.createInventory(cellStack, null);
        Objects.requireNonNull(cell);

        var paperA = new ItemStack(Items.PAPER);
        paperA.set(DataComponents.CUSTOM_NAME, Component.literal("A"));
        var paperB = new ItemStack(Items.PAPER);
        paperB.set(DataComponents.CUSTOM_NAME, Component.literal("B"));

        assertThat(cell.insert(AEItemKey.of(paperA), 1, Actionable.MODULATE, SRC)).isEqualTo(1);
        assertThat(cell.insert(AEItemKey.of(paperB), 1, Actionable.MODULATE, SRC)).isEqualTo(1);
        assertThat(cell.getStoredItemTypes()).isEqualTo(2);
        assertThat(cell.getStoredItemCount()).isEqualTo(2);
        assertThat(cell.getUsedBytes()).isEqualTo(17);

        // Simulate a mod update removing the custom_name component so both stored entries become plain minecraft:paper
        var rawStacks = cellStack.get(AEComponents.STORAGE_CELL_INV);
        assertThat(rawStacks).hasSize(2);
        var strippedStacks = rawStacks.stream()
                .map(s -> {
                    var itemStack = ((AEItemKey) s.what()).toStack();
                    itemStack.remove(DataComponents.CUSTOM_NAME);
                    return new GenericStack(AEItemKey.of(itemStack), s.amount());
                })
                .toList();
        cellStack.set(AEComponents.STORAGE_CELL_INV, strippedStacks);

        // Reload cell and verify metrics are accurate even before getAvailableStacks() is called
        var paper = AEItemKey.of(Items.PAPER);
        var reloaded = BasicCellInventory.createInventory(cellStack, null);
        Objects.requireNonNull(reloaded);
        assertThat(reloaded.getStoredItemTypes()).isEqualTo(1);
        assertThat(reloaded.getStoredItemCount()).isEqualTo(2);
        assertThat(reloaded.getUsedBytes()).isEqualTo(9);
        assertThat(reloaded.getStatus()).isEqualTo(CellState.NOT_EMPTY);
        assertThat(reloaded.getAvailableStacks().get(paper)).isEqualTo(2);

        // Extracting 1 leaves 1 remaining, and survives another reload
        assertThat(reloaded.extract(paper, 1, Actionable.MODULATE, SRC)).isEqualTo(1);
        assertThat(reloaded.getAvailableStacks().get(paper)).isEqualTo(1);

        var reloadedAgain = BasicCellInventory.createInventory(cellStack, null);
        Objects.requireNonNull(reloadedAgain);
        assertThat(reloadedAgain.getAvailableStacks().get(paper)).isEqualTo(1);
        assertThat(reloadedAgain.extract(paper, 10, Actionable.MODULATE, SRC)).isEqualTo(1);
        assertThat(reloadedAgain.getStatus()).isEqualTo(CellState.EMPTY);
        assertThat(cellStack.get(AEComponents.STORAGE_CELL_INV)).isNull();
    }

    @Test
    void testMergeMultipleDuplicatesAndUniqueEntries() {
        var paper = AEItemKey.of(Items.PAPER);
        var cobblestone = AEItemKey.of(Items.COBBLESTONE);
        var stone = AEItemKey.of(Items.STONE);

        var cellStack = AEItems.ITEM_CELL_1K.stack();
        cellStack.set(AEComponents.STORAGE_CELL_INV, List.of(
                new GenericStack(paper, 5),
                new GenericStack(cobblestone, 10),
                new GenericStack(paper, 7),
                new GenericStack(stone, 4),
                new GenericStack(paper, 3)));

        var cell = BasicCellInventory.createInventory(cellStack, null);
        Objects.requireNonNull(cell);

        // 3 distinct types (paper=15, cobblestone=10, stone=4), total 29 items -> 3 * 8 + ceil(29 / 8) = 28 bytes
        assertThat(cell.getStoredItemTypes()).isEqualTo(3);
        assertThat(cell.getStoredItemCount()).isEqualTo(29);
        assertThat(cell.getUsedBytes()).isEqualTo(28);

        var available = cell.getAvailableStacks();
        assertThat(available.get(paper)).isEqualTo(15);
        assertThat(available.get(cobblestone)).isEqualTo(10);
        assertThat(available.get(stone)).isEqualTo(4);

        assertThat(cell.extract(paper, 100, Actionable.MODULATE, SRC)).isEqualTo(15);
        assertThat(cell.extract(cobblestone, 100, Actionable.MODULATE, SRC)).isEqualTo(10);
        assertThat(cell.extract(stone, 100, Actionable.MODULATE, SRC)).isEqualTo(4);
        assertThat(cell.getStatus()).isEqualTo(CellState.EMPTY);
    }

    @Test
    void testMergedDuplicatesPersistAcrossReload() {
        var paper = AEItemKey.of(Items.PAPER);
        var duplicateStacks = List.of(
                new GenericStack(paper, 5),
                new GenericStack(paper, 7));

        // With an ISaveProvider (e.g. ME Drive / ME Chest), loading duplicates notifies the host and persist() writes
        // the merged stack.
        var cellStack = AEItems.ITEM_CELL_1K.stack();
        cellStack.set(AEComponents.STORAGE_CELL_INV, duplicateStacks);

        var saveCalls = new AtomicInteger();
        var cell = BasicCellInventory.createInventory(cellStack, saveCalls::incrementAndGet);
        Objects.requireNonNull(cell);

        assertThat(cell.getAvailableStacks().get(paper)).isEqualTo(12);
        assertThat(saveCalls.get()).isEqualTo(1);

        cell.persist();
        assertThat(cellStack.get(AEComponents.STORAGE_CELL_INV))
                .containsExactly(new GenericStack(paper, 12));

        // Reloading the already-persisted cell does not report spurious changes
        var reloadSaveCalls = new AtomicInteger();
        var reloaded = BasicCellInventory.createInventory(cellStack, reloadSaveCalls::incrementAndGet);
        Objects.requireNonNull(reloaded);
        assertThat(reloaded.getAvailableStacks().get(paper)).isEqualTo(12);
        assertThat(reloaded.getStoredItemTypes()).isEqualTo(1);
        assertThat(reloaded.getStoredItemCount()).isEqualTo(12);
        assertThat(reloadSaveCalls.get()).isZero();

        // Without an ISaveProvider (e.g. client tooltip/tint), reading does not mutate the stack until persist() is
        // called.
        var readOnlyCellStack = AEItems.ITEM_CELL_1K.stack();
        readOnlyCellStack.set(AEComponents.STORAGE_CELL_INV, duplicateStacks);
        var readOnlyCell = BasicCellInventory.createInventory(readOnlyCellStack, null);
        Objects.requireNonNull(readOnlyCell);
        assertThat(readOnlyCell.getStoredItemTypes()).isEqualTo(1);
        assertThat(readOnlyCell.getStoredItemCount()).isEqualTo(12);
        assertThat(readOnlyCellStack.get(AEComponents.STORAGE_CELL_INV)).hasSize(2);

        readOnlyCell.persist();
        assertThat(readOnlyCellStack.get(AEComponents.STORAGE_CELL_INV))
                .containsExactly(new GenericStack(paper, 12));
    }

    @Test
    void testMergedDuplicatesFreeTypeSlot() {
        var item = AEItems.ITEM_CELL_1K.get();
        var cellStack = new ItemStack(item);
        int maxTypes = item.getTotalTypes(cellStack);
        var keys = generateDifferentKeys(maxTypes + 1);

        // 63 entries where 2 entries share keys[0] -> 62 distinct types
        var stacks = new ArrayList<GenericStack>(maxTypes);
        stacks.add(new GenericStack(keys[0], 1));
        stacks.add(new GenericStack(keys[0], 1));
        for (int i = 1; i < maxTypes - 1; ++i) {
            stacks.add(new GenericStack(keys[i], 1));
        }
        cellStack.set(AEComponents.STORAGE_CELL_INV, stacks);

        var cell = BasicCellInventory.createInventory(cellStack, null);
        Objects.requireNonNull(cell);

        assertThat(cell.getStoredItemTypes()).isEqualTo(maxTypes - 1);
        assertThat(cell.getStoredItemCount()).isEqualTo(maxTypes);
        assertThat(cell.getStatus()).isEqualTo(CellState.NOT_EMPTY);
        assertThat(cell.canHoldNewItem()).isTrue();

        // Inserting one more distinct type succeeds now that the duplicate freed a type slot
        assertThat(cell.insert(keys[maxTypes], 1, Actionable.MODULATE, SRC)).isEqualTo(1);
        assertThat(cell.getStoredItemTypes()).isEqualTo(maxTypes);
        assertThat(cell.getStatus()).isEqualTo(CellState.TYPES_FULL);
    }

    @Test
    void testMergeDuplicateKeysOverflowAndNonPositiveAmounts() {
        var paper = AEItemKey.of(Items.PAPER);
        var cobblestone = AEItemKey.of(Items.COBBLESTONE);
        var stone = AEItemKey.of(Items.STONE);

        // Merging amounts whose sum exceeds Long.MAX_VALUE clamps instead of overflowing negative
        var overflowCellStack = AEItems.ITEM_CELL_1K.stack();
        overflowCellStack.set(AEComponents.STORAGE_CELL_INV, List.of(
                new GenericStack(paper, Long.MAX_VALUE - 5),
                new GenericStack(paper, 10)));

        var overflowCell = BasicCellInventory.createInventory(overflowCellStack, null);
        Objects.requireNonNull(overflowCell);
        assertThat(overflowCell.getStoredItemTypes()).isEqualTo(1);
        assertThat(overflowCell.getStoredItemCount()).isEqualTo(Long.MAX_VALUE);
        assertThat(overflowCell.getAvailableStacks().get(paper)).isEqualTo(Long.MAX_VALUE);
        assertThat(overflowCell.getUsedBytes()).isPositive();
        assertThat(overflowCell.getRemainingItemCount()).isZero();
        assertThat(overflowCell.getStatus()).isEqualTo(CellState.FULL);
        assertThat(overflowCell.insert(paper, 1, Actionable.MODULATE, SRC)).isZero();
        assertThat(overflowCell.extract(paper, Long.MAX_VALUE, Actionable.MODULATE, SRC)).isEqualTo(Long.MAX_VALUE);
        assertThat(overflowCell.getStatus()).isEqualTo(CellState.EMPTY);

        // Non-positive entries are ignored and cleaned up on persist
        var nonPositiveCellStack = AEItems.ITEM_CELL_1K.stack();
        nonPositiveCellStack.set(AEComponents.STORAGE_CELL_INV, List.of(
                new GenericStack(paper, 0),
                new GenericStack(cobblestone, -5),
                new GenericStack(paper, 4),
                new GenericStack(stone, 0)));

        var nonPositiveCell = BasicCellInventory.createInventory(nonPositiveCellStack, null);
        Objects.requireNonNull(nonPositiveCell);
        assertThat(nonPositiveCell.getStoredItemTypes()).isEqualTo(1);
        assertThat(nonPositiveCell.getStoredItemCount()).isEqualTo(4);
        assertThat(nonPositiveCell.getAvailableStacks().get(paper)).isEqualTo(4);
        assertThat(nonPositiveCell.getAvailableStacks().get(cobblestone)).isZero();
        assertThat(nonPositiveCell.getAvailableStacks().get(stone)).isZero();

        nonPositiveCell.persist();
        assertThat(nonPositiveCellStack.get(AEComponents.STORAGE_CELL_INV))
                .containsExactly(new GenericStack(paper, 4));
    }

    @Test
    void testMergeDuplicateFluidKeysOnLoad() {
        var water = AEFluidKey.of(Fluids.WATER);
        var fluidCellStack = AEItems.FLUID_CELL_1K.stack();
        fluidCellStack.set(AEComponents.STORAGE_CELL_INV, List.of(
                new GenericStack(water, 5_000),
                new GenericStack(water, 7_500)));

        var cell = BasicCellInventory.createInventory(fluidCellStack, null);
        Objects.requireNonNull(cell);

        // 1 type (8 bytes) + ceil(12500 / 8000) (2 bytes) = 10 bytes
        assertThat(cell.getStoredItemTypes()).isEqualTo(1);
        assertThat(cell.getStoredItemCount()).isEqualTo(12_500);
        assertThat(cell.getUsedBytes()).isEqualTo(10);
        assertThat(cell.getAvailableStacks().get(water)).isEqualTo(12_500);
        assertThat(cell.extract(water, 20_000, Actionable.MODULATE, SRC)).isEqualTo(12_500);
        assertThat(cell.getStatus()).isEqualTo(CellState.EMPTY);
    }

    private static AEItemKey[] generateDifferentKeys(int count) {
        var out = new AEItemKey[count];
        for (int i = 0; i < count; ++i) {
            var itemStack = new ItemStack(Items.DIAMOND);
            itemStack.set(DataComponents.CUSTOM_NAME, Component.literal("number" + i));
            out[i] = AEItemKey.of(itemStack);
        }
        return out;
    }
}
