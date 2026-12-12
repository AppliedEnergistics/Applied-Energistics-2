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

package appeng.datagen.providers.recipes;

import net.minecraft.advancements.Advancement;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;

import appeng.core.AppEng;
import appeng.recipes.entropy.EntropyRecipeBuilder;
import appeng.recipes.entropy.PropertyValueMatcher;

public class EntropyRecipes extends AE2RecipeProvider {
    public EntropyRecipes(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }

    @Override
    public void buildRecipes() {
        buildCoolRecipes();
        buildHeatRecipes();
    }

    private void buildCoolRecipes() {

        EntropyRecipeBuilder.cool()
                .setInputFluid(Fluids.WATER)
                .addFluidStateMatcher("source", new PropertyValueMatcher.SingleValue("false"))
                .setDrops(new ItemStackTemplate(Items.SNOWBALL))
                .save(output, AppEng.makeId("entropy/cool/flowing_water_snowball"));

        EntropyRecipeBuilder.cool()
                .setInputBlock(Blocks.GRASS_BLOCK)
                .setOutputBlock(Blocks.DIRT)
                .save(output, AppEng.makeId("entropy/cool/grass_block_dirt"));

        EntropyRecipeBuilder.cool()
                .setInputFluid(Fluids.LAVA)
                .setOutputBlock(Blocks.OBSIDIAN)
                .save(output, AppEng.makeId("entropy/cool/lava_obsidian"));

        EntropyRecipeBuilder.cool()
                .setInputBlock(Blocks.STONE_BRICKS)
                .setOutputBlock(Blocks.CRACKED_STONE_BRICKS)
                .save(output, AppEng.makeId("entropy/cool/stone_bricks_cracked_stone_bricks"));

        EntropyRecipeBuilder.cool()
                .setInputBlock(Blocks.STONE)
                .setOutputBlock(Blocks.COBBLESTONE)
                .save(output, AppEng.makeId("entropy/cool/stone_cobblestone"));

        EntropyRecipeBuilder.cool()
                .setInputFluid(Fluids.WATER)
                .addFluidStateMatcher("source", new PropertyValueMatcher.SingleValue("true"))
                .setOutputBlock(Blocks.ICE)
                .save(output, AppEng.makeId("entropy/cool/water_ice"));

    }

    private void buildHeatRecipes() {

        EntropyRecipeBuilder.heat()
                .setInputBlock(Blocks.COBBLESTONE)
                .setOutputBlock(Blocks.STONE)
                .save(output, AppEng.makeId("entropy/heat/cobblestone_stone"));

        EntropyRecipeBuilder.heat()
                .setInputBlock(Blocks.ICE)
                .setOutputFluid(Fluids.WATER)
                .save(output, AppEng.makeId("entropy/heat/ice_water"));

        EntropyRecipeBuilder.heat()
                .setInputBlock(Blocks.SNOW)
                .setOutputFluid(Fluids.WATER)
                // Flowing water with the lowest level, which is what flowing water used to default to
                .addFluidStateAppliers("source", "false")
                .addFluidStateAppliers("level", "1")
                .save(output, AppEng.makeId("entropy/heat/snow_water"));

        EntropyRecipeBuilder.heat()
                .setInputFluid(Fluids.WATER)
                .addFluidStateMatcher("source", new PropertyValueMatcher.SingleValue("true"))
                .setOutputBlock(Blocks.AIR)
                .save(output, AppEng.makeId("entropy/heat/water_air"));

    }
}
