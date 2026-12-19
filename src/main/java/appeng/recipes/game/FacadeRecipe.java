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

package appeng.recipes.game;

import com.mojang.serialization.MapCodec;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.core.definitions.SkyStoneVariants;
import appeng.items.parts.FacadeItem;

public final class FacadeRecipe extends CustomRecipe {
    public static final MapCodec<FacadeRecipe> CODEC = MapCodec.unit(() -> new FacadeRecipe(AEItems.FACADE.get()));

    public static final StreamCodec<RegistryFriendlyByteBuf, FacadeRecipe> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public FacadeRecipe decode(RegistryFriendlyByteBuf input) {
            return new FacadeRecipe(AEItems.FACADE.get());
        }

        @Override
        public void encode(RegistryFriendlyByteBuf output, FacadeRecipe value) {
        }
    };

    public static RecipeSerializer<FacadeRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private final FacadeItem facade;

    public FacadeRecipe(FacadeItem facade) {
        this.facade = facade;
    }

    @Override
    public boolean matches(CraftingInput inv, Level level) {
        return !this.getOutput(inv, false).isEmpty();
    }

    private ItemStack getOutput(CraftingInput inv, boolean createFacade) {
        if (inv.width() == 3 && inv.height() == 3 && inv.getItem(0).isEmpty() && inv.getItem(2).isEmpty()
                && inv.getItem(6).isEmpty() && inv.getItem(8).isEmpty()) {
            if (isAnchor(inv.getItem(1)) && isAnchor(inv.getItem(3))
                    && isAnchor(inv.getItem(5)) && isAnchor(inv.getItem(7))) {
                final ItemStack facades = this.facade.createFacadeForItem(inv.getItem(4), !createFacade);
                if (!facades.isEmpty() && createFacade) {
                    facades.setCount(4);
                }
                return facades;
            }
        }

        return ItemStack.EMPTY;
    }

    /**
     * Both the regular and the sky stone cable anchor can be used.
     */
    private static boolean isAnchor(ItemStack stack) {
        return SkyStoneVariants.getBase(stack.getItem()) == AEParts.CABLE_ANCHOR.asItem();
    }

    @Override
    public ItemStack assemble(CraftingInput inv) {
        return this.getOutput(inv, true);
    }

    @Override
    public RecipeSerializer<FacadeRecipe> getSerializer() {
        return SERIALIZER;
    }

}
