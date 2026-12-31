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

package appeng.core.definitions;

import java.util.List;
import java.util.Objects;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

/**
 * A {@link BlockDefinition} that also has a sky stone styled variant. See {@link SkyStoneVariants}.
 */
public class StyledBlockDefinition<T extends Block> extends BlockDefinition<T> {
    private final BlockDefinition<T> skyStone;

    public StyledBlockDefinition(String englishName, DeferredBlock<T> block, ItemDefinition<BlockItem> item,
            BlockDefinition<T> skyStone) {
        super(englishName, block, item);
        this.skyStone = Objects.requireNonNull(skyStone, "skyStone");
    }

    public BlockDefinition<T> skyStone() {
        return skyStone;
    }

    public List<BlockDefinition<T>> allVariants() {
        return List.of(this, skyStone);
    }
}
