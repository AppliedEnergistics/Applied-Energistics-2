/*
 * This file is part of Applied Energistics 2.
 * Copyright (c) 2013 - 2014, AlgorithmX2, All rights reserved.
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

package appeng.hooks;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.DispenserBlock;

public final class BlockToolDispenseItemBehavior implements DispenseBehavior {
    public static final BlockToolDispenseItemBehavior INSTANCE = new BlockToolDispenseItemBehavior();
    public static final MapCodec<BlockToolDispenseItemBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private BlockToolDispenseItemBehavior() {
    }

    @Override
    public MapCodec<BlockToolDispenseItemBehavior> codec() {
        return MAP_CODEC;
    }

    @Override
    public DispenseResult execute(BlockSource dispenser, ItemStack dispensedItem) {
        if (dispensedItem.getItem() instanceof IBlockTool blockTool) {
            var direction = dispenser.state().getValue(DispenserBlock.FACING);
            var context = new DirectionalPlaceContext(dispenser.level(), dispenser.pos().relative(direction),
                    direction, dispensedItem, direction.getOpposite());
            blockTool.useOn(context);
        }
        return DispenseResult.success(dispensedItem);
    }
}
