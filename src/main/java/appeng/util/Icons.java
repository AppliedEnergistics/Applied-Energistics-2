/*
 * This file is part of Applied Energistics 2.
 * Copyright (c) 2026, TeamAppliedEnergistics, All rights reserved.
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

import net.minecraft.resources.Identifier;

import appeng.core.AppEng;

/**
 * Sprite ids of the icons used throughout the AE2 user interface. Each icon is a GUI sprite named after the lowercase
 * field name, i.e. {@link #REDSTONE_LOW} is drawn from {@code assets/ae2/textures/gui/sprites/icon/redstone_low.png}.
 */
public final class Icons {
    private Icons() {
    }

    public static final Identifier REDSTONE_LOW = icon("redstone_low");
    public static final Identifier REDSTONE_HIGH = icon("redstone_high");
    public static final Identifier REDSTONE_PULSE = icon("redstone_pulse");
    public static final Identifier REDSTONE_IGNORE = icon("redstone_ignore");
    public static final Identifier REDSTONE_OFF = icon("redstone_off");
    public static final Identifier REDSTONE_ON = icon("redstone_on");
    public static final Identifier REDSTONE_ABOVE_EQUAL = icon("redstone_above_equal");
    public static final Identifier REDSTONE_BELOW = icon("redstone_below");
    // CLEAR, STASH
    public static final Identifier CLEAR = icon("clear");
    public static final Identifier ENTER = icon("enter");
    // ENCODE
    public static final Identifier WHITE_ARROW_DOWN = icon("white_arrow_down");
    public static final Identifier LOCKED = icon("locked");
    public static final Identifier UNLOCKED = icon("unlocked");
    public static final Identifier HELP = icon("help");
    public static final Identifier BACKGROUND_PRIMARY_OUTPUT = icon("background_primary_output");
    public static final Identifier BACKGROUND_STORAGE_CELL = icon("background_storage_cell");

    public static final Identifier VIEW_MODE_STORED = icon("view_mode_stored");
    public static final Identifier VIEW_MODE_ALL = icon("view_mode_all");
    public static final Identifier VIEW_MODE_CRAFTING = icon("view_mode_crafting");
    public static final Identifier BLOCKING_MODE_NO = icon("blocking_mode_no");
    public static final Identifier BLOCKING_MODE_YES = icon("blocking_mode_yes");
    public static final Identifier BACK = icon("back");
    public static final Identifier TYPE_FILTER_ITEMS = icon("type_filter_items");
    public static final Identifier TYPE_FILTER_FLUIDS = icon("type_filter_fluids");
    public static final Identifier TYPE_FILTER_ALL = icon("type_filter_all");
    public static final Identifier BACKGROUND_ORE = icon("background_ore");

    public static final Identifier SEARCH_AUTO_FOCUS = icon("search_auto_focus");
    public static final Identifier SEARCH_DEFAULT = icon("search_default");
    public static final Identifier SEARCH_JEI = icon("search_jei");
    public static final Identifier SEARCH_REI = icon("search_rei");
    public static final Identifier SEARCH_AUTO_FOCUS_REMEMBER = icon("search_auto_focus_remember");
    public static final Identifier SEARCH_REMEMBER = icon("search_remember");
    public static final Identifier SEARCH_JEI_AUTO_CLEAR = icon("search_jei_auto_clear");
    public static final Identifier SEARCH_REI_AUTO_CLEAR = icon("search_rei_auto_clear");
    public static final Identifier BACKGROUND_PLATE = icon("background_plate");
    public static final Identifier BACKGROUND_DUST = icon("background_dust");
    public static final Identifier TAB_CRAFTING = icon("tab_crafting");
    public static final Identifier TAB_PROCESSING = icon("tab_processing");
    public static final Identifier TAB_SMITHING = icon("tab_smithing");
    public static final Identifier TAB_STONECUTTING = icon("tab_stonecutting");

    public static final Identifier ARROW_UP = icon("arrow_up");
    public static final Identifier ARROW_DOWN = icon("arrow_down");
    public static final Identifier ARROW_RIGHT = icon("arrow_right");
    public static final Identifier ARROW_LEFT = icon("arrow_left");
    public static final Identifier SUBSTITUTION_ENABLED = icon("substitution_enabled");
    public static final Identifier STORAGE_FILTER_EXTRACTABLE_ONLY = icon("storage_filter_extractable_only");
    public static final Identifier STORAGE_FILTER_EXTRACTABLE_NONE = icon("storage_filter_extractable_none");
    public static final Identifier SUBSTITUTION_DISABLED = icon("substitution_disabled");
    public static final Identifier FLUID_SUBSTITUTION_ENABLED = icon("fluid_substitution_enabled");
    public static final Identifier FLUID_SUBSTITUTION_DISABLED = icon("fluid_substitution_disabled");
    public static final Identifier FILTER_ON_EXTRACT_ENABLED = icon("filter_on_extract_enabled");
    public static final Identifier FILTER_ON_EXTRACT_DISABLED = icon("filter_on_extract_disabled");
    public static final Identifier BACKGROUND_INGOT = icon("background_ingot");
    public static final Identifier BACKGROUND_STORAGE_COMPONENT = icon("background_storage_component");

    public static final Identifier SORT_BY_NAME = icon("sort_by_name");
    public static final Identifier SORT_BY_AMOUNT = icon("sort_by_amount");
    // WRENCH | PARTITION STORAGE
    public static final Identifier COG = icon("cog");
    public static final Identifier COG_DISABLED = icon("cog_disabled");
    public static final Identifier LEVEL_ITEM = icon("level_item");
    public static final Identifier SORT_BY_INVENTORY_TWEAKS = icon("sort_by_inventory_tweaks");
    public static final Identifier SORT_BY_MOD = icon("sort_by_mod");
    public static final Identifier PRIORITY = icon("priority");
    public static final Identifier BACKGROUND_VIEW_CELL = icon("background_view_cell");
    public static final Identifier BACKGROUND_WIRELESS_TERM = icon("background_wireless_term");

    public static final Identifier FULLNESS_EMPTY = icon("fullness_empty");
    public static final Identifier FULLNESS_HALF = icon("fullness_half");
    public static final Identifier FULLNESS_FULL = icon("fullness_full");
    public static final Identifier LEVEL_ENERGY = icon("level_energy");
    public static final Identifier PATTERN_ACCESS_SHOW = icon("pattern_access_show");
    public static final Identifier PATTERN_ACCESS_HIDE = icon("pattern_access_hide");
    public static final Identifier PATTERN_TERMINAL_VISIBLE = icon("pattern_terminal_visible");
    public static final Identifier PATTERN_TERMINAL_ALL = icon("pattern_terminal_all");
    public static final Identifier PATTERN_TERMINAL_NOT_FULL = icon("pattern_terminal_not_full");
    public static final Identifier BACKGROUND_TRASH = icon("background_trash");

    public static final Identifier FUZZY_PERCENT_25 = icon("fuzzy_percent_25");
    public static final Identifier FUZZY_PERCENT_50 = icon("fuzzy_percent_50");
    public static final Identifier FUZZY_PERCENT_75 = icon("fuzzy_percent_75");
    public static final Identifier FUZZY_PERCENT_99 = icon("fuzzy_percent_99");
    public static final Identifier FUZZY_IGNORE = icon("fuzzy_ignore");
    public static final Identifier INSCRIBER_SEPARATE_SIDES = icon("inscriber_separate_sides");
    public static final Identifier INSCRIBER_COMBINED_SIDES = icon("inscriber_combined_sides");
    public static final Identifier AUTO_EXPORT_OFF = icon("auto_export_off");
    public static final Identifier AUTO_EXPORT_ON = icon("auto_export_on");
    public static final Identifier INSCRIBER_BUFFER_4 = icon("inscriber_buffer_4");
    public static final Identifier INSCRIBER_BUFFER_64 = icon("inscriber_buffer_64");
    public static final Identifier INSCRIBER_BUFFER_1 = icon("inscriber_buffer_1");
    public static final Identifier BACKGROUND_WIRELESS_BOOSTER = icon("background_wireless_booster");

    public static final Identifier CONDENSER_OUTPUT_TRASH = icon("condenser_output_trash");
    public static final Identifier CONDENSER_OUTPUT_MATTER_BALL = icon("condenser_output_matter_ball");
    public static final Identifier CONDENSER_OUTPUT_SINGULARITY = icon("condenser_output_singularity");
    public static final Identifier BACKGROUND_ENCODED_PATTERN = icon("background_encoded_pattern");

    public static final Identifier INVALID = icon("invalid");
    public static final Identifier VALID = icon("valid");
    public static final Identifier WHITELIST = icon("whitelist");
    public static final Identifier BLACKLIST = icon("blacklist");
    public static final Identifier HORIZONTAL_TAB = icon("horizontal_tab");
    public static final Identifier HORIZONTAL_TAB_SELECTED = icon("horizontal_tab_selected");
    public static final Identifier HORIZONTAL_TAB_FOCUS = icon("horizontal_tab_focus");
    public static final Identifier BACKGROUND_BLANK_PATTERN = icon("background_blank_pattern");
    public static final Identifier TOOLBAR_BUTTON_BACKGROUND = icon("toolbar_button_background");
    public static final Identifier TOOLBAR_BUTTON_BACKGROUND_FOCUS = icon("toolbar_button_background_focus");
    public static final Identifier TOOLBAR_BUTTON_BACKGROUND_HOVER = icon("toolbar_button_background_hover");

    public static final Identifier ACCESS_WRITE = icon("access_write");
    public static final Identifier ACCESS_READ = icon("access_read");
    public static final Identifier ACCESS_READ_WRITE = icon("access_read_write");
    public static final Identifier CRAFT_HAMMER = icon("craft_hammer");
    public static final Identifier BACKGROUND_CHARGABLE = icon("background_chargable");

    public static final Identifier POWER_UNIT_AE = icon("power_unit_ae");
    public static final Identifier POWER_UNIT_EU = icon("power_unit_eu");
    public static final Identifier POWER_UNIT_J = icon("power_unit_j");
    public static final Identifier POWER_UNIT_W = icon("power_unit_w");
    public static final Identifier POWER_UNIT_RF = icon("power_unit_rf");
    public static final Identifier POWER_UNIT_TR = icon("power_unit_tr");
    public static final Identifier BACKGROUND_SINGULARITY = icon("background_singularity");

    public static final Identifier COPY_MODE_ON = icon("copy_mode_on");
    public static final Identifier BACKGROUND_SPATIAL_CELL_NO_SHADOW = icon("background_spatial_cell_no_shadow");
    public static final Identifier BACKGROUND_SPATIAL_CELL = icon("background_spatial_cell");

    public static final Identifier COPY_MODE_OFF = icon("copy_mode_off");
    public static final Identifier TAB_BUTTON_BACKGROUND_BORDERLESS = icon("tab_button_background_borderless");
    public static final Identifier TAB_BUTTON_BACKGROUND = icon("tab_button_background");
    public static final Identifier SLOT_BACKGROUND = icon("slot_background");
    public static final Identifier BACKGROUND_FUEL = icon("background_fuel");

    public static final Identifier TERMINAL_STYLE_SMALL = icon("terminal_style_small");
    public static final Identifier TERMINAL_STYLE_MEDIUM = icon("terminal_style_medium");
    public static final Identifier TERMINAL_STYLE_TALL = icon("terminal_style_tall");
    public static final Identifier TERMINAL_STYLE_FULL = icon("terminal_style_full");
    public static final Identifier BACKGROUND_UPGRADE = icon("background_upgrade");

    public static final Identifier PLACEMENT_BLOCK = icon("placement_block");
    public static final Identifier PLACEMENT_ITEM = icon("placement_item");
    public static final Identifier TAB_BUTTON_BACKGROUND_BORDERLESS_FOCUS = icon(
            "tab_button_background_borderless_focus");
    public static final Identifier TAB_BUTTON_BACKGROUND_FOCUS = icon("tab_button_background_focus");
    public static final Identifier TAB_BUTTON_BACKGROUND_HOVER = icon("tab_button_background_hover");

    public static final Identifier SCHEDULING_DEFAULT = icon("scheduling_default");
    public static final Identifier SCHEDULING_ROUND_ROBIN = icon("scheduling_round_robin");
    public static final Identifier SCHEDULING_RANDOM = icon("scheduling_random");
    public static final Identifier OVERLAY_OFF = icon("overlay_off");
    public static final Identifier OVERLAY_ON = icon("overlay_on");

    // Small Icons
    public static final Identifier S_ARROW_UP = icon("s_arrow_up");
    public static final Identifier S_ARROW_DOWN = icon("s_arrow_down");
    public static final Identifier S_CLEAR = icon("s_clear");
    public static final Identifier S_CYCLE = icon("s_cycle");
    public static final Identifier S_SUBSTITUTION_ENABLED = icon("s_substitution_enabled");
    public static final Identifier S_SUBSTITUTION_DISABLED = icon("s_substitution_disabled");
    public static final Identifier S_FLUID_SUBSTITUTION_ENABLED = icon("s_fluid_substitution_enabled");
    public static final Identifier S_FLUID_SUBSTITUTION_DISABLED = icon("s_fluid_substitution_disabled");
    public static final Identifier S_STORAGE = icon("s_storage");
    public static final Identifier S_PROCESSOR = icon("s_processor");
    public static final Identifier S_CRAFT = icon("s_craft");
    public static final Identifier S_SUSPENDED = icon("s_suspended");
    public static final Identifier S_TERMINAL = icon("s_terminal");
    public static final Identifier S_MACHINE = icon("s_machine");

    private static Identifier icon(String name) {
        return AppEng.makeId("icon/" + name);
    }
}
