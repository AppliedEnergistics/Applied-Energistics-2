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

package appeng.client.render.model;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.math.Transformation;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.DevUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.ComposedModelState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

import appeng.api.client.StorageCellModels;
import appeng.block.storage.DriveModelData;
import appeng.client.model.SpinnableVariant;
import appeng.client.render.SkyStoneBlockStateModel;
import appeng.client.render.SkyStoneModels;
import appeng.core.AppEng;

public class DriveModel implements DynamicBlockStateModel {
    private static final Logger LOG = LoggerFactory.getLogger(DriveModel.class);

    private static final Transformation[] BAY_TRANSLATIONS = buildBayTranslations();

    private final BlockStateModelPart baseModel;

    // Indices are the bay indices
    private final BlockStateModelPart[] defaultCellModels;
    private final Map<Item, BlockStateModelPart[]> cellModels;

    public DriveModel(BlockStateModelPart baseModel,
            Map<Item, BlockStateModelPart[]> cellModels,
            BlockStateModelPart[] defaultCellModels) {
        this.baseModel = baseModel;
        this.defaultCellModels = defaultCellModels;
        this.cellModels = cellModels;
    }

    /**
     * Pre-computes a {@link Transformation} from the base cell model into each respective bay. This assumes no further
     * rotation of the drive.
     */
    private static Transformation[] buildBayTranslations() {
        var result = new Transformation[5 * 2];

        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 2; col++) {
                Vector3f translation = new Vector3f();
                getSlotOrigin(row, col, translation);
                result[getBayIndex(row, col)] = new Transformation(translation, null, null, null);
            }
        }

        return result;
    }

    /**
     * Calculates the origin of a drive slot for positioning a cell model into it.
     */
    public static void getSlotOrigin(int row, int col, Vector3f translation) {
        // Position this drive model copy at the correct slot. The transform is based on
        // the cell-model being in slot 0,0,0 while the upper left slot's origin is at
        // 9,13,1
        float xOffset = (9 - col * 8) / 16.0f;
        float yOffset = (13 - row * 3) / 16.0f;
        float zOffset = 1 / 16.0f;
        translation.set(xOffset, yOffset, zOffset);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
            List<BlockStateModelPart> parts) {
        parts.add(baseModel);

        var cells = level.getModelData(pos).get(DriveModelData.STATE);

        // Add cell models on top of the base model, if possible
        if (cells != null) {
            for (int row = 0; row < 5; row++) {
                for (int col = 0; col < 2; col++) {
                    int slot = getBayIndex(row, col);

                    // Add the cell chassis
                    Item cell = slot < cells.length ? cells[slot] : null;
                    if (cell != null && cell != Items.AIR) {
                        parts.add(getCellChassisModel(cell, row, col));
                    }
                }
            }
        }
    }

    @Override
    public Material.Baked particleMaterial() {
        return baseModel.particleMaterial();
    }

    @Override
    public @BakedQuad.MaterialFlags int materialFlags() {
        return baseModel.materialFlags();
    }

    // Determine which drive chassis to show based on the used cell
    @Nullable
    public BlockStateModelPart getCellChassisModel(Item cell, int row, int col) {
        if (cell == null) {
            return null;
        }

        var bayIndex = getBayIndex(row, col);
        var models = cellModels.get(cell);
        return models != null ? models[bayIndex] : defaultCellModels[bayIndex];
    }

    private static int getBayIndex(int row, int col) {
        return row * 2 + col;
    }

    /**
     * @param skyStoneCells Use the sky stone version of the cell models, see {@link SkyStoneModels}.
     */
    public record Unbaked(SpinnableVariant variant, boolean skyStoneCells) implements SkyStoneBlockStateModel {
        public static final Identifier ID = AppEng.makeId("drive");
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
                SpinnableVariant.MAP_CODEC.forGetter(Unbaked::variant),
                Codec.BOOL.optionalFieldOf(SkyStoneModels.SKY_STONE_FIELD, false).forGetter(Unbaked::skyStoneCells))
                .apply(builder, Unbaked::new));

        public Unbaked withVariant(SpinnableVariant variant) {
            return new Unbaked(variant, skyStoneCells);
        }

        /**
         * Only affects the storage cells, since the model of the drive itself is part of the variant.
         */
        @Override
        public Unbaked withSkyStone(boolean skyStone) {
            return new Unbaked(variant, skyStone);
        }

        @Override
        public MapCodec<? extends CustomUnbakedBlockStateModel> codec() {
            return MAP_CODEC;
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            final Map<Item, BlockStateModelPart[]> cellModels = new IdentityHashMap<>();
            var modelState = variant.modelState().asModelState();

            ModelState[] bayTransforms = new ModelState[BAY_TRANSLATIONS.length];
            for (int i = 0; i < BAY_TRANSLATIONS.length; i++) {
                bayTransforms[i] = new ComposedModelState(modelState, BAY_TRANSLATIONS[i]);
            }

            // Load the base model and the model for each cell model.
            for (var entry : StorageCellModels.models().entrySet()) {
                var location = getCellModel(entry.getValue());
                // TODO: This might now be validated independently in vanilla
                if (DevUtil.IS_RUNNING_IN_IDE) {
                    var slots = baker.getModel(location).getTopTextureSlots();
                    if (slots.getMaterial("particle") == null) {
                        LOG.error("Storage cell model {} is missing a 'particle' texture", location);
                    }
                }

                cellModels.put(entry.getKey(), preBakeCellInBays(baker, bayTransforms, location));
            }
            var defaultCells = preBakeCellInBays(baker, bayTransforms,
                    getCellModel(StorageCellModels.getDefaultModel()));

            var baseModel = SimpleModelWrapper.bake(baker, variant.modelLocation(), modelState);

            return new DriveModel(baseModel, cellModels, defaultCells);
        }

        private BlockStateModelPart @NotNull [] preBakeCellInBays(ModelBaker baker, ModelState[] bayTransforms,
                Identifier location) {
            // Bake each cell pre-translated into each of the bays
            var cellsInBay = new BlockStateModelPart[BAY_TRANSLATIONS.length];
            for (int i = 0; i < bayTransforms.length; i++) {
                cellsInBay[i] = SimpleModelWrapper.bake(baker, location, bayTransforms[i]);
            }
            return cellsInBay;
        }

        @Override
        public void resolveDependencies(Resolver resolver) {
            resolver.markDependency(variant.modelLocation());
            resolver.markDependency(getCellModel(StorageCellModels.getDefaultModel()));
            StorageCellModels.models().values().forEach(model -> resolver.markDependency(getCellModel(model)));
        }

        private Identifier getCellModel(Identifier cellModel) {
            return skyStoneCells ? SkyStoneModels.getCellModel(cellModel) : cellModel;
        }
    }

}
