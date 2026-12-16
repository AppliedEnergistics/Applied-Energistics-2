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

package appeng.util;

import java.util.Locale;

import net.minecraft.resources.Identifier;

import appeng.core.AppEng;

/**
 * Icons used throughout the AE2 user interface. Each icon is a GUI sprite named after the lowercase constant name, i.e.
 * {@link #REDSTONE_LOW} is drawn from {@code assets/ae2/textures/gui/sprites/icon/redstone_low.png}.
 */
public enum Icon {
    REDSTONE_LOW,
    REDSTONE_HIGH,
    REDSTONE_PULSE,
    REDSTONE_IGNORE,
    REDSTONE_OFF,
    REDSTONE_ON,
    REDSTONE_ABOVE_EQUAL,
    REDSTONE_BELOW,
    // CLEAR, STASH
    CLEAR,
    ENTER,
    // ENCODE
    WHITE_ARROW_DOWN,
    LOCKED,
    UNLOCKED,
    HELP,
    BACKGROUND_PRIMARY_OUTPUT,
    BACKGROUND_STORAGE_CELL,

    VIEW_MODE_STORED,
    VIEW_MODE_ALL,
    VIEW_MODE_CRAFTING,
    BLOCKING_MODE_NO,
    BLOCKING_MODE_YES,
    BACK,
    TRANSPARENT_FACADES_OFF,
    TRANSPARENT_FACADES_ON,
    TYPE_FILTER_ITEMS,
    TYPE_FILTER_FLUIDS,
    TYPE_FILTER_ALL,
    BACKGROUND_ORE,

    SEARCH_AUTO_FOCUS,
    SEARCH_DEFAULT,
    SEARCH_JEI,
    SEARCH_REI,
    SEARCH_AUTO_FOCUS_REMEMBER,
    SEARCH_REMEMBER,
    SEARCH_JEI_AUTO_CLEAR,
    SEARCH_REI_AUTO_CLEAR,
    BACKGROUND_PLATE,
    BACKGROUND_DUST,
    TAB_CRAFTING,
    TAB_PROCESSING,
    TAB_SMITHING,
    TAB_STONECUTTING,

    ARROW_UP,
    ARROW_DOWN,
    ARROW_RIGHT,
    ARROW_LEFT,
    SUBSTITUTION_ENABLED,
    STORAGE_FILTER_EXTRACTABLE_ONLY,
    STORAGE_FILTER_EXTRACTABLE_NONE,
    SUBSTITUTION_DISABLED,
    FLUID_SUBSTITUTION_ENABLED,
    FLUID_SUBSTITUTION_DISABLED,
    FILTER_ON_EXTRACT_ENABLED,
    FILTER_ON_EXTRACT_DISABLED,
    BACKGROUND_INGOT,
    BACKGROUND_STORAGE_COMPONENT,

    SORT_BY_NAME,
    SORT_BY_AMOUNT,
    // WRENCH | PARTITION STORAGE
    COG,
    COG_DISABLED,
    LEVEL_ITEM,
    SORT_BY_INVENTORY_TWEAKS,
    SORT_BY_MOD,
    PRIORITY,
    BACKGROUND_VIEW_CELL,
    BACKGROUND_WIRELESS_TERM,

    FULLNESS_EMPTY,
    FULLNESS_HALF,
    FULLNESS_FULL,
    LEVEL_ENERGY,
    PATTERN_ACCESS_SHOW,
    PATTERN_ACCESS_HIDE,
    PATTERN_TERMINAL_VISIBLE,
    PATTERN_TERMINAL_ALL,
    PATTERN_TERMINAL_NOT_FULL,
    BACKGROUND_TRASH,

    FUZZY_PERCENT_25,
    FUZZY_PERCENT_50,
    FUZZY_PERCENT_75,
    FUZZY_PERCENT_99,
    FUZZY_IGNORE,
    INSCRIBER_SEPARATE_SIDES,
    INSCRIBER_COMBINED_SIDES,
    AUTO_EXPORT_OFF,
    AUTO_EXPORT_ON,
    INSCRIBER_BUFFER_4,
    INSCRIBER_BUFFER_64,
    INSCRIBER_BUFFER_1,
    BACKGROUND_WIRELESS_BOOSTER,

    CONDENSER_OUTPUT_TRASH,
    CONDENSER_OUTPUT_MATTER_BALL,
    CONDENSER_OUTPUT_SINGULARITY,
    BACKGROUND_ENCODED_PATTERN,

    INVALID,
    VALID,
    WHITELIST,
    BLACKLIST,
    HORIZONTAL_TAB,
    HORIZONTAL_TAB_SELECTED,
    HORIZONTAL_TAB_FOCUS,
    BACKGROUND_BLANK_PATTERN,
    TOOLBAR_BUTTON_BACKGROUND,
    TOOLBAR_BUTTON_BACKGROUND_FOCUS,
    TOOLBAR_BUTTON_BACKGROUND_HOVER,

    ACCESS_WRITE,
    ACCESS_READ,
    ACCESS_READ_WRITE,
    CRAFT_HAMMER,
    BACKGROUND_CHARGABLE,

    POWER_UNIT_AE,
    POWER_UNIT_EU,
    POWER_UNIT_J,
    POWER_UNIT_W,
    POWER_UNIT_RF,
    POWER_UNIT_TR,
    BACKGROUND_SINGULARITY,

    COPY_MODE_ON,
    BACKGROUND_SPATIAL_CELL_NO_SHADOW,
    BACKGROUND_SPATIAL_CELL,

    COPY_MODE_OFF,
    TAB_BUTTON_BACKGROUND_BORDERLESS,
    TAB_BUTTON_BACKGROUND,
    SLOT_BACKGROUND,
    BACKGROUND_FUEL,

    TERMINAL_STYLE_SMALL,
    TERMINAL_STYLE_MEDIUM,
    TERMINAL_STYLE_TALL,
    TERMINAL_STYLE_FULL,
    BACKGROUND_UPGRADE,

    PLACEMENT_BLOCK,
    PLACEMENT_ITEM,
    TAB_BUTTON_BACKGROUND_BORDERLESS_FOCUS,
    TAB_BUTTON_BACKGROUND_FOCUS,

    SCHEDULING_DEFAULT,
    SCHEDULING_ROUND_ROBIN,
    SCHEDULING_RANDOM,
    OVERLAY_OFF,
    OVERLAY_ON,

    // Small Icons
    S_ARROW_UP,
    S_ARROW_DOWN,
    S_CLEAR,
    S_CYCLE,
    S_SUBSTITUTION_ENABLED,
    S_SUBSTITUTION_DISABLED,
    S_FLUID_SUBSTITUTION_ENABLED,
    S_FLUID_SUBSTITUTION_DISABLED,
    S_STORAGE,
    S_PROCESSOR,
    S_CRAFT,
    S_SUSPENDED,
    S_TERMINAL,
    S_MACHINE;

    private final Identifier sprite;

    Icon() {
        this.sprite = AppEng.makeId("icon/" + name().toLowerCase(Locale.ROOT));
    }

    /**
     * @return The id of the GUI sprite for this icon.
     */
    public Identifier getSprite() {
        return sprite;
    }
}
