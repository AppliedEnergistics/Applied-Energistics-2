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

package appeng.datagen.providers.tags;

import java.util.function.Function;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.tags.BlockItemTagsProvider;
import net.minecraft.references.BlockItemId;
import net.minecraft.tags.BlockItemTagId;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.common.Tags;

import appeng.core.ConventionTags;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.BlockDefinition;

/**
 * Tags that apply to both blocks and their items. Used by both {@link BlockTagsProvider} and {@link ItemTagsProvider}.
 */
public class AEBlockItemTagsProvider extends BlockItemTagsProvider {
    private static final BlockItemTagId CERTUS_QUARTZ_STORAGE_BLOCK = new BlockItemTagId(
            ConventionTags.CERTUS_QUARTZ_STORAGE_BLOCK_BLOCK,
            TagKey.create(Registries.ITEM, ConventionTags.CERTUS_QUARTZ_STORAGE_BLOCK_BLOCK.location()));

    public AEBlockItemTagsProvider(Function<BlockItemTagId, CombinedAppender> tagSupplier) {
        super(tagSupplier);
    }

    @Override
    protected void run() {
        tag(CERTUS_QUARTZ_STORAGE_BLOCK).add(id(AEBlocks.QUARTZ_BLOCK));
        tag(Tags.BlockItems.STORAGE_BLOCKS).addTag(CERTUS_QUARTZ_STORAGE_BLOCK);

        // Special behavior is associated with this tag, so our walls need to be added to it
        tag(BlockItemTags.WALLS).add(
                id(AEBlocks.SKY_STONE_WALL),
                id(AEBlocks.SMOOTH_SKY_STONE_WALL),
                id(AEBlocks.SKY_STONE_BRICK_WALL),
                id(AEBlocks.SKY_STONE_SMALL_BRICK_WALL),
                id(AEBlocks.FLUIX_WALL),
                id(AEBlocks.QUARTZ_WALL),
                id(AEBlocks.CUT_QUARTZ_WALL),
                id(AEBlocks.SMOOTH_QUARTZ_WALL),
                id(AEBlocks.QUARTZ_BRICK_WALL),
                id(AEBlocks.CHISELED_QUARTZ_WALL),
                id(AEBlocks.QUARTZ_PILLAR_WALL));

        tag(Tags.BlockItems.CHESTS).add(id(AEBlocks.SKY_STONE_CHEST), id(AEBlocks.SMOOTH_SKY_STONE_CHEST));
        tag(Tags.BlockItems.GLASS_BLOCKS).add(id(AEBlocks.QUARTZ_GLASS), id(AEBlocks.QUARTZ_VIBRANT_GLASS));
    }

    private static BlockItemId id(BlockDefinition<?> definition) {
        return BlockItemId.create(definition.id(), definition.id());
    }
}
