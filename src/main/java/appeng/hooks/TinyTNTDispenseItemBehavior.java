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

import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;

import appeng.entity.TinyTNTPrimedEntity;

public final class TinyTNTDispenseItemBehavior implements DispenseBehavior {
    public static final TinyTNTDispenseItemBehavior INSTANCE = new TinyTNTDispenseItemBehavior();
    public static final MapCodec<TinyTNTDispenseItemBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private TinyTNTDispenseItemBehavior() {
    }

    @Override
    public MapCodec<TinyTNTDispenseItemBehavior> codec() {
        return MAP_CODEC;
    }

    @Override
    public DispenseResult execute(BlockSource dispenser, ItemStack dispensedItem) {
        final Direction Direction = dispenser.state().getValue(DispenserBlock.FACING);
        final Level level = dispenser.level();
        final int i = dispenser.pos().getX() + Direction.getStepX();
        final int j = dispenser.pos().getY() + Direction.getStepY();
        final int k = dispenser.pos().getZ() + Direction.getStepZ();
        final TinyTNTPrimedEntity primedTinyTNTEntity = new TinyTNTPrimedEntity(level, i + 0.5F, j, k + 0.5F,
                null);
        level.addFreshEntity(primedTinyTNTEntity);
        dispensedItem.setCount(dispensedItem.getCount() - 1);
        return DispenseResult.success(dispensedItem);
    }
}
