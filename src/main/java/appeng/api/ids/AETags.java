/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2021 TeamAppliedEnergistics
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to
 * use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of
 * the Software, and to permit persons to whom the Software is furnished to do so,
 * subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS
 * FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR
 * COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER
 * IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN
 * CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package appeng.api.ids;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

/**
 * Tags that AE uses for functional purposes. For recipe tags that you may use in your recipe data generation, please
 * see the non-api class ConventionTags.
 */
public final class AETags {

    private AETags() {
    }

    /**
     * Contains blocks that are blacklisted from being moved in and out of spatial storage.
     * <p/>
     * To blacklist block entities from being moved, you need to add the hosting block to this tag.
     */
    public static final TagKey<Block> SPATIAL_BLACKLIST = blockTag("ae2:blacklisted/spatial");

    /**
     * Contains blocks that are blacklisted from being picked up by an item annihilation plane.
     */
    public static final TagKey<Block> ANNIHILATION_PLANE_BLOCK_BLACKLIST = blockTag(
            "ae2:blacklisted/annihilation_plane");

    /**
     * Contains items that are blacklisted from being picked up by an item annihilation plane.
     */
    public static final TagKey<Item> ANNIHILATION_PLANE_ITEM_BLACKLIST = itemTag(
            "ae2:blacklisted/annihilation_plane");

    /**
     * Contains items that are blacklisted from being picked up by a fluid annihilation plane.
     */
    public static final TagKey<Fluid> ANNIHILATION_PLANE_FLUID_BLACKLIST = fluidTag(
            "ae2:blacklisted/annihilation_plane");

    /**
     * Used by the quartz knife to decide which ingots can be crafted into nameplates, as well as the crafting recipe
     * for cable anchors.
     */
    public static TagKey<Item> METAL_INGOTS = itemTag("ae2:metal_ingots");

    /**
     * Block tag used to explicitly whitelist blocks for use in facades, even if they don't meet the general criteria
     * for being used in facades.
     */
    public static final TagKey<Block> FACADE_BLOCK_WHITELIST = blockTag("ae2:whitelisted/facades");

    /**
     * Crystal growth accelerators will trigger additional random ticks for blocks in that tag, regardless of what the
     * blocks are. By default, includes {@code c:budding_blocks} which includes budding amethyst and the various budding
     * certus quartz blocks.
     */
    public static final TagKey<Block> GROWTH_ACCELERATABLE = blockTag("ae2:growth_acceleratable");

    /**
     * Pattern containers whose terminal group icon is in this tag accept patterns that the molecular assembler can
     * craft (crafting, smithing table and stonecutting patterns). Shift-clicking such a pattern into the pattern access
     * terminal moves it into one of these containers, and never moves processing patterns into them.
     * <p/>
     * Contains the molecular assembler by default. Add-ons with their own crafting machines can add the item they use
     * as the icon of their {@link appeng.api.implementations.blockentities.PatternContainerGroup}. Only the group icon
     * is checked: a pattern provider that was renamed, or that is next to machines with different icons, shows its own
     * icon and doesn't count.
     */
    public static final TagKey<Item> CRAFTING_PATTERN_CONTAINERS = itemTag("ae2:crafting_pattern_containers");

    /**
     * A level 1 trade for the AE2 villager.
     */
    public static final TagKey<VillagerTrade> VILLAGER_TRADE_LEVEL_1 = villagerTrade("ae2:fluix_researcher/level_1");
    /**
     * A level 2 trade for the AE2 villager.
     */
    public static final TagKey<VillagerTrade> VILLAGER_TRADE_LEVEL_2 = villagerTrade("ae2:fluix_researcher/level_2");
    /**
     * A level 3 trade for the AE2 villager.
     */
    public static final TagKey<VillagerTrade> VILLAGER_TRADE_LEVEL_3 = villagerTrade("ae2:fluix_researcher/level_3");
    /**
     * A level 4 trade for the AE2 villager.
     */
    public static final TagKey<VillagerTrade> VILLAGER_TRADE_LEVEL_4 = villagerTrade("ae2:fluix_researcher/level_4");
    /**
     * A level 5 trade for the AE2 villager.
     */
    public static final TagKey<VillagerTrade> VILLAGER_TRADE_LEVEL_5 = villagerTrade("ae2:fluix_researcher/level_5");

    private static TagKey<Item> itemTag(String name) {
        return TagKey.create(Registries.ITEM, Identifier.parse(name));
    }

    private static TagKey<Fluid> fluidTag(String name) {
        return TagKey.create(Registries.FLUID, Identifier.parse(name));
    }

    private static TagKey<Block> blockTag(String name) {
        return TagKey.create(Registries.BLOCK, Identifier.parse(name));
    }

    private static TagKey<VillagerTrade> villagerTrade(String name) {
        return TagKey.create(Registries.VILLAGER_TRADE, Identifier.parse(name));
    }

}
