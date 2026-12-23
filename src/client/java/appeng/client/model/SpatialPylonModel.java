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

package appeng.client.model;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import com.google.common.collect.ImmutableMap;
import com.mojang.math.Quadrant;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;

import appeng.blockentity.spatial.SpatialPylonBlockEntity;
import appeng.client.render.CubeBuilder;
import appeng.client.render.SkyStoneBlockStateModel;
import appeng.client.render.SkyStoneModels;
import appeng.core.AppEng;

/**
 * The baked model that will be used for rendering the spatial pylon.
 */
public class SpatialPylonModel implements DynamicBlockStateModel {
    private final Map<SpatialPylonTextureType, Material.Baked> materials;
    private final int materialFlags;

    private SpatialPylonModel(Map<SpatialPylonTextureType, Material.Baked> materials) {
        this.materials = ImmutableMap.copyOf(materials);
        // TODO 26.1: Compute the worst-case flags
        var materialFlags = 0;
        if (materials.values().stream().anyMatch(m -> m.sprite().contents().isAnimated())) {
            materialFlags |= BakedQuad.FLAG_ANIMATED;
        }
        if (materials.values().stream()
                .anyMatch(m -> m.forceTranslucent() || m.sprite().contents().transparency().hasTranslucent())) {
            materialFlags |= BakedQuad.FLAG_TRANSLUCENT;
        }
        this.materialFlags = materialFlags;
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState blockState, RandomSource random,
            List<BlockStateModelPart> parts) {
        var state = Objects.requireNonNullElse(
                level.getModelData(pos).get(SpatialPylonBlockEntity.STATE),
                SpatialPylonBlockEntity.ClientState.DEFAULT);

        var quadCollection = new QuadCollection.Builder();

        // TODO: This should and could use cull faces
        CubeBuilder builder = new CubeBuilder(quadCollection::addUnculledFace);

        if (state.axisPosition() != SpatialPylonBlockEntity.AxisPosition.NONE) {
            Direction ori = null;
            var displayAxis = state.axis();
            var axisPos = state.axisPosition();

            if (displayAxis == Direction.Axis.Y) {
                ori = Direction.UP;
                if (axisPos == SpatialPylonBlockEntity.AxisPosition.END) {
                    builder.setFlipV(Direction.NORTH, true);
                    builder.setFlipV(Direction.SOUTH, true);
                    builder.setFlipV(Direction.WEST, true);
                    builder.setFlipV(Direction.EAST, true);
                }
            } else if (displayAxis == Direction.Axis.X) {
                ori = Direction.EAST;

                builder.setUvRotation(Direction.NORTH, Quadrant.R90);
                builder.setUvRotation(Direction.SOUTH, Quadrant.R90);
                builder.setUvRotation(Direction.UP, Quadrant.R270);
                builder.setUvRotation(Direction.DOWN, Quadrant.R270);

                if (axisPos == SpatialPylonBlockEntity.AxisPosition.START) {
                    builder.setFlipV(Direction.UP, true);
                    builder.setFlipV(Direction.DOWN, true);
                    builder.setFlipV(Direction.NORTH, true);
                } else if (axisPos == SpatialPylonBlockEntity.AxisPosition.END) {
                    builder.setFlipV(Direction.SOUTH, true);
                }
            } else if (displayAxis == Direction.Axis.Z) {
                ori = Direction.NORTH;

                builder.setUvRotation(Direction.WEST, Quadrant.R90);
                builder.setUvRotation(Direction.EAST, Quadrant.R90);

                if (axisPos == SpatialPylonBlockEntity.AxisPosition.START) {
                    builder.setFlipV(Direction.UP, true);
                    builder.setFlipV(Direction.EAST, true);
                } else if (axisPos == SpatialPylonBlockEntity.AxisPosition.END) {
                    builder.setFlipV(Direction.DOWN, true);
                    builder.setFlipV(Direction.WEST, true);
                }
            }

            builder.setTextures(this.materials.get(getTextureTypeFromSideOutside(state, ori, Direction.UP)),
                    this.materials.get(getTextureTypeFromSideOutside(state, ori, Direction.DOWN)),
                    this.materials.get(getTextureTypeFromSideOutside(state, ori, Direction.NORTH)),
                    this.materials.get(getTextureTypeFromSideOutside(state, ori, Direction.SOUTH)),
                    this.materials.get(getTextureTypeFromSideOutside(state, ori, Direction.EAST)),
                    this.materials.get(getTextureTypeFromSideOutside(state, ori, Direction.WEST)));
            builder.addCube(0, 0, 0, 16, 16, 16);

            if (state.powered()) {
                builder.setEmissiveMaterial(true);
            }

            builder.setTextures(this.materials.get(getTextureTypeFromSideInside(state, ori, Direction.UP)),
                    this.materials.get(getTextureTypeFromSideInside(state, ori, Direction.DOWN)),
                    this.materials.get(getTextureTypeFromSideInside(state, ori, Direction.NORTH)),
                    this.materials.get(getTextureTypeFromSideInside(state, ori, Direction.SOUTH)),
                    this.materials.get(getTextureTypeFromSideInside(state, ori, Direction.EAST)),
                    this.materials.get(getTextureTypeFromSideInside(state, ori, Direction.WEST)));
        } else {
            builder.setTexture(this.materials.get(SpatialPylonTextureType.BASE));
            builder.addCube(0, 0, 0, 16, 16, 16);

            builder.setTexture(this.materials.get(SpatialPylonTextureType.DIM));
        }
        builder.addCube(0, 0, 0, 16, 16, 16);

        // Reset back to default
        builder.setEmissiveMaterial(false);

        parts.add(new SimpleModelWrapper(quadCollection.build(), true, particleMaterial()));
    }

    private static SpatialPylonTextureType getTextureTypeFromSideOutside(SpatialPylonBlockEntity.ClientState state,
            Direction ori, Direction dir) {
        if (ori == dir || ori.getOpposite() == dir) {
            return SpatialPylonTextureType.BASE;
        }

        if (state.axisPosition() == SpatialPylonBlockEntity.AxisPosition.MIDDLE) {
            return SpatialPylonTextureType.BASE_SPANNED;
        } else if (state.axisPosition() == SpatialPylonBlockEntity.AxisPosition.START
                || state.axisPosition() == SpatialPylonBlockEntity.AxisPosition.END) {
            return SpatialPylonTextureType.BASE_END;
        }

        return SpatialPylonTextureType.BASE;
    }

    private static SpatialPylonTextureType getTextureTypeFromSideInside(SpatialPylonBlockEntity.ClientState state,
            Direction ori, Direction dir) {
        final boolean good = state.online();

        if (ori == dir || ori.getOpposite() == dir) {
            return good ? SpatialPylonTextureType.DIM : SpatialPylonTextureType.RED;
        }

        if (state.axisPosition() == SpatialPylonBlockEntity.AxisPosition.MIDDLE) {
            return good ? SpatialPylonTextureType.DIM_SPANNED : SpatialPylonTextureType.RED_SPANNED;
        } else if (state.axisPosition() == SpatialPylonBlockEntity.AxisPosition.START
                || state.axisPosition() == SpatialPylonBlockEntity.AxisPosition.END) {
            return good ? SpatialPylonTextureType.DIM_END : SpatialPylonTextureType.RED_END;
        }

        return SpatialPylonTextureType.BASE;
    }

    @Override
    public Material.Baked particleMaterial() {
        return this.materials.get(SpatialPylonTextureType.DIM);
    }

    @Override
    public @BakedQuad.MaterialFlags int materialFlags() {
        return materialFlags;
    }

    @Override
    public @BakedQuad.MaterialFlags int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
        // TODO 26.1: Compute the actual wost-case material flags based on the concrete texture used by the pylon at the
        // location
        return DynamicBlockStateModel.super.materialFlags(level, pos, state);
    }

    /**
     * @param skyStone Use the sky stone version of the base textures, see {@link SkyStoneModels}.
     */
    public record Unbaked(boolean skyStone) implements SkyStoneBlockStateModel {
        public static final Identifier ID = AppEng.makeId("spatial_pylon");
        public static final MapCodec<Unbaked> MAP_CODEC = Codec.BOOL
                .optionalFieldOf(SkyStoneModels.SKY_STONE_FIELD, false)
                .xmap(Unbaked::new, Unbaked::skyStone);

        @Override
        public Unbaked withSkyStone(boolean skyStone) {
            return new Unbaked(skyStone);
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            ModelDebugName debugName = getClass()::toString;
            Map<SpatialPylonTextureType, Material.Baked> pylonTextures = new EnumMap<>(
                    SpatialPylonTextureType.class);

            for (SpatialPylonTextureType type : SpatialPylonTextureType.values()) {
                var material = getTexturePath(type);
                // The pack only restyles the base of the pylon, not its lights
                if (type == SpatialPylonTextureType.BASE || type == SpatialPylonTextureType.BASE_END
                        || type == SpatialPylonTextureType.BASE_SPANNED) {
                    material = SkyStoneModels.getMaterial(material, skyStone);
                }
                pylonTextures.put(type, baker.materials().get(material, debugName));
            }

            return new SpatialPylonModel(pylonTextures);
        }

        private static Material getTexturePath(SpatialPylonTextureType type) {
            return new Material(AppEng.makeId("block/spatial_pylon/" + type.name().toLowerCase(Locale.ROOT)));
        }

        @Override
        public void resolveDependencies(Resolver resolver) {
        }

        @Override
        public MapCodec<SpatialPylonModel.Unbaked> codec() {
            return MAP_CODEC;
        }
    }
}
