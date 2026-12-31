/*
 * This file is part of Applied Energistics 2.
 * Copyright (c) 2021, TeamAppliedEnergistics, All rights reserved.
 *
 * Applied Energistics 2 is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Applied Energistics 2 is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Applied Energistics 2.  If not, see <http://www.gnu.org/licenses/lgpl>.
 */

package appeng.init.internal;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.level.ItemLike;

import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.core.definitions.SkyStoneVariants;
import appeng.core.localization.GuiText;

public final class InitUpgrades {

    private InitUpgrades() {
    }

    public static void init() {
        // Block and part interface have different translation keys, but support the
        // same upgrades
        String interfaceGroup = GuiText.Interface.getTranslationKey();
        String itemIoBusGroup = GuiText.IOBuses.getTranslationKey();
        String storageCellGroup = GuiText.StorageCells.getTranslationKey();
        String portableCellGroup = GuiText.PortableCells.getTranslationKey();
        String wirelessTerminalGroup = GuiText.WirelessTerminals.getTranslationKey();

        // Interface
        add(AEItems.CRAFTING_CARD, AEParts.INTERFACE, 1, interfaceGroup);
        add(AEItems.CRAFTING_CARD, AEBlocks.INTERFACE, 1, interfaceGroup);
        add(AEItems.FUZZY_CARD, AEParts.INTERFACE, 1, interfaceGroup);
        add(AEItems.FUZZY_CARD, AEBlocks.INTERFACE, 1, interfaceGroup);

        // IO Port!
        add(AEItems.SPEED_CARD, AEBlocks.IO_PORT, 3);
        add(AEItems.REDSTONE_CARD, AEBlocks.IO_PORT, 1);

        // Level Emitter!
        add(AEItems.FUZZY_CARD, AEParts.LEVEL_EMITTER, 1);
        add(AEItems.CRAFTING_CARD, AEParts.LEVEL_EMITTER, 1);

        // Import Bus
        add(AEItems.FUZZY_CARD, AEParts.IMPORT_BUS, 1, itemIoBusGroup);
        add(AEItems.REDSTONE_CARD, AEParts.IMPORT_BUS, 1, itemIoBusGroup);
        add(AEItems.CAPACITY_CARD, AEParts.IMPORT_BUS, 5, itemIoBusGroup);
        add(AEItems.SPEED_CARD, AEParts.IMPORT_BUS, 4, itemIoBusGroup);
        add(AEItems.INVERTER_CARD, AEParts.IMPORT_BUS, 1, itemIoBusGroup);

        // Export Bus
        add(AEItems.FUZZY_CARD, AEParts.EXPORT_BUS, 1, itemIoBusGroup);
        add(AEItems.REDSTONE_CARD, AEParts.EXPORT_BUS, 1, itemIoBusGroup);
        add(AEItems.CAPACITY_CARD, AEParts.EXPORT_BUS, 5, itemIoBusGroup);
        add(AEItems.SPEED_CARD, AEParts.EXPORT_BUS, 4, itemIoBusGroup);
        add(AEItems.CRAFTING_CARD, AEParts.EXPORT_BUS, 1, itemIoBusGroup);

        // Storage Cells
        var itemCells = List.of(
                AEItems.ITEM_CELL_1K, AEItems.ITEM_CELL_4K, AEItems.ITEM_CELL_16K, AEItems.ITEM_CELL_64K,
                AEItems.ITEM_CELL_256K);
        for (var itemCell : itemCells) {
            add(AEItems.FUZZY_CARD, itemCell, 1, storageCellGroup);
            add(AEItems.INVERTER_CARD, itemCell, 1, storageCellGroup);
            add(AEItems.EQUAL_DISTRIBUTION_CARD, itemCell, 1, storageCellGroup);
            add(AEItems.VOID_CARD, itemCell, 1, storageCellGroup);
        }

        var fluidCells = List.of(
                AEItems.FLUID_CELL_1K, AEItems.FLUID_CELL_4K, AEItems.FLUID_CELL_16K, AEItems.FLUID_CELL_64K,
                AEItems.FLUID_CELL_256K);
        for (var fluidCell : fluidCells) {
            add(AEItems.INVERTER_CARD, fluidCell, 1, storageCellGroup);
            add(AEItems.EQUAL_DISTRIBUTION_CARD, fluidCell, 1, storageCellGroup);
            add(AEItems.VOID_CARD, fluidCell, 1, storageCellGroup);
        }

        var portableCells = List.of(
                AEItems.PORTABLE_ITEM_CELL1K, AEItems.PORTABLE_ITEM_CELL4K, AEItems.PORTABLE_ITEM_CELL16K,
                AEItems.PORTABLE_ITEM_CELL64K, AEItems.PORTABLE_ITEM_CELL256K);
        for (var portableCell : portableCells) {
            add(AEItems.FUZZY_CARD, portableCell, 1, portableCellGroup);
            add(AEItems.INVERTER_CARD, portableCell, 1, portableCellGroup);
            add(AEItems.EQUAL_DISTRIBUTION_CARD, portableCell, 1, portableCellGroup);
            add(AEItems.VOID_CARD, portableCell, 1, portableCellGroup);
            add(AEItems.ENERGY_CARD, portableCell, 2, portableCellGroup);
        }

        var portableFluidCells = List.of(
                AEItems.PORTABLE_FLUID_CELL1K, AEItems.PORTABLE_FLUID_CELL4K, AEItems.PORTABLE_FLUID_CELL16K,
                AEItems.PORTABLE_FLUID_CELL64K, AEItems.PORTABLE_FLUID_CELL256K);
        for (var portableFluidCell : portableFluidCells) {
            add(AEItems.INVERTER_CARD, portableFluidCell, 1, portableCellGroup);
            add(AEItems.EQUAL_DISTRIBUTION_CARD, portableFluidCell, 1, portableCellGroup);
            add(AEItems.VOID_CARD, portableFluidCell, 1, portableCellGroup);
            add(AEItems.ENERGY_CARD, portableFluidCell, 2, portableCellGroup);
        }

        // Wireless Terminals
        add(AEItems.ENERGY_CARD, AEItems.WIRELESS_TERMINAL, 2, wirelessTerminalGroup);
        add(AEItems.ENERGY_CARD, AEItems.WIRELESS_CRAFTING_TERMINAL, 2, wirelessTerminalGroup);

        // View Cell
        add(AEItems.FUZZY_CARD, AEItems.VIEW_CELL, 1);
        add(AEItems.INVERTER_CARD, AEItems.VIEW_CELL, 1);

        // Storage Bus
        add(AEItems.FUZZY_CARD, AEParts.STORAGE_BUS, 1);
        add(AEItems.INVERTER_CARD, AEParts.STORAGE_BUS, 1);
        add(AEItems.CAPACITY_CARD, AEParts.STORAGE_BUS, 5);
        add(AEItems.VOID_CARD, AEParts.STORAGE_BUS, 1);

        // Formation Plane
        add(AEItems.FUZZY_CARD, AEParts.FORMATION_PLANE, 1);
        add(AEItems.INVERTER_CARD, AEParts.FORMATION_PLANE, 1);
        add(AEItems.CAPACITY_CARD, AEParts.FORMATION_PLANE, 5);

        // Color Applicator
        add(AEItems.ENERGY_CARD, AEItems.COLOR_APPLICATOR, 2);
        add(AEItems.EQUAL_DISTRIBUTION_CARD, AEItems.COLOR_APPLICATOR, 1);
        add(AEItems.VOID_CARD, AEItems.COLOR_APPLICATOR, 1);

        // Matter Cannon
        add(AEItems.ENERGY_CARD, AEItems.MATTER_CANNON, 2);
        add(AEItems.FUZZY_CARD, AEItems.MATTER_CANNON, 1);
        add(AEItems.INVERTER_CARD, AEItems.MATTER_CANNON, 1);
        add(AEItems.VOID_CARD, AEItems.MATTER_CANNON, 1);
        add(AEItems.SPEED_CARD, AEItems.MATTER_CANNON, 4);

        // Molecular Assembler
        add(AEItems.SPEED_CARD, AEBlocks.MOLECULAR_ASSEMBLER, 5);

        // Inscriber
        add(AEItems.SPEED_CARD, AEBlocks.INSCRIBER, 4);

        // Vibration Chamber
        add(AEItems.ENERGY_CARD, AEBlocks.VIBRATION_CHAMBER, 3);
        add(AEItems.SPEED_CARD, AEBlocks.VIBRATION_CHAMBER, 3);
    }

    private static void add(ItemLike card, ItemLike upgradable, int maxSupported) {
        add(card, upgradable, maxSupported, null);
    }

    /**
     * Registers the upgrade for the upgradable object and its sky stone variant, if it has one. The sky stone variant
     * is grouped with its base variant in the upgrade card tooltip.
     */
    private static void add(ItemLike card, ItemLike upgradable, int maxSupported, @Nullable String tooltipGroup) {
        Upgrades.add(card, upgradable, maxSupported, tooltipGroup);

        var skyStoneVariant = SkyStoneVariants.getSkyStoneVariant(upgradable);
        if (skyStoneVariant != null) {
            var variantGroup = tooltipGroup != null ? tooltipGroup : upgradable.asItem().getDescriptionId();
            Upgrades.add(card, skyStoneVariant, maxSupported, variantGroup);
        }
    }

}
