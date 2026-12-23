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

package appeng.client.model;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;

import appeng.block.qnb.QnbFormedState;
import appeng.blockentity.qnb.QuantumBridgeBlockEntity;
import appeng.client.render.CubeBuilder;
import appeng.client.render.MaterialUtil;
import appeng.client.render.SkyStoneBlockStateModel;
import appeng.client.render.SkyStoneModels;
import appeng.core.AppEng;
import appeng.core.definitions.AEBlocks;

public class QnbFormedModel implements DynamicBlockStateModel {
    private static final Identifier MODEL_RING = AppEng.makeId("block/quantum_ring");
    private static final Identifier MODEL_LINK = AppEng.makeId("block/quantum_link");

    private static final Material TEXTURE_LINK = new Material(AppEng.makeId("block/quantum_link"));
    private static final Material TEXTURE_RING = new Material(AppEng.makeId("block/quantum_ring"));
    private static final Material TEXTURE_RING_LIGHT = new Material(AppEng.makeId("block/quantum_ring_light"));
    private static final Material TEXTURE_RING_LIGHT_CORNER = new Material(
            AppEng.makeId("block/quantum_ring_light_corner"));
    private static final Material TEXTURE_CABLE_GLASS = new Material(AppEng.makeId("part/cable/glass/transparent"));
    private static final Material TEXTURE_COVERED_CABLE = new Material(AppEng.makeId("part/cable/covered/transparent"));

    private static final float DEFAULT_RENDER_MIN = 2.0f;
    private static final float DEFAULT_RENDER_MAX = 14.0f;

    private static final float CORNER_POWERED_RENDER_MIN = 3.9f;
    private static final float CORNER_POWERED_RENDER_MAX = 12.1f;

    private static final float CENTER_POWERED_RENDER_MIN = -0.01f;
    private static final float CENTER_POWERED_RENDER_MAX = 16.01f;

    private final BlockStateModelPart unformedRing;
    private final BlockStateModelPart unformedLink;

    private final Block linkBlock;

    private final Material.Baked linkTexture;
    private final Material.Baked ringTexture;
    private final Material.Baked glassCableTexture;
    private final Material.Baked coveredCableTexture;
    private final Material.Baked lightTexture;
    private final Material.Baked lightCornerTexture;
    private final int materialFlags;

    public QnbFormedModel(BlockStateModelPart unformedRing, BlockStateModelPart unformedLink,
            MaterialBaker materialBaker, boolean skyStone) {
        this.unformedLink = unformedLink;
        ModelDebugName debugName = QnbFormedModel.class::toString;

        this.unformedRing = unformedRing;
        this.linkTexture = materialBaker.get(TEXTURE_LINK, debugName);
        this.ringTexture = materialBaker.get(SkyStoneModels.getMaterial(TEXTURE_RING, skyStone), debugName);
        this.glassCableTexture = materialBaker.get(TEXTURE_CABLE_GLASS, debugName);
        this.coveredCableTexture = materialBaker.get(TEXTURE_COVERED_CABLE, debugName);
        this.lightTexture = materialBaker.get(TEXTURE_RING_LIGHT, debugName);
        this.lightCornerTexture = materialBaker.get(TEXTURE_RING_LIGHT_CORNER, debugName);
        this.linkBlock = AEBlocks.QUANTUM_LINK.block();
        this.materialFlags = unformedRing.materialFlags() | MaterialUtil.getMaterialFlags(
                linkTexture,
                ringTexture,
                glassCableTexture,
                coveredCableTexture,
                lightTexture,
                lightCornerTexture);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
            List<BlockStateModelPart> parts) {
        var modelData = level.getModelData(pos);
        var formedState = modelData.get(QuantumBridgeBlockEntity.FORMED_STATE);

        if (formedState == null) {
            if (state.is(AEBlocks.QUANTUM_LINK.block())) {
                parts.add(unformedLink);
            } else {
                parts.add(unformedRing);
            }
            return;
        }

        parts.add(new SimpleModelWrapper(
                getQuads(formedState, state),
                true,
                unformedRing.particleMaterial()));
    }

    private QuadCollection getQuads(QnbFormedState formedState, BlockState state) {
        var result = new QuadCollection.Builder();
        CubeBuilder builder = new CubeBuilder(result::addUnculledFace);

        if (state.getBlock() == this.linkBlock) {
            Set<Direction> sides = formedState.adjacentQuantumBridges();

            this.renderCableAt(builder, 0.11f * 16, this.glassCableTexture, 0.141f * 16, sides);

            this.renderCableAt(builder, 0.188f * 16, this.coveredCableTexture, 0.1875f * 16, sides);

            builder.setTexture(this.linkTexture);
            builder.addCube(DEFAULT_RENDER_MIN, DEFAULT_RENDER_MIN, DEFAULT_RENDER_MIN, DEFAULT_RENDER_MAX,
                    DEFAULT_RENDER_MAX, DEFAULT_RENDER_MAX);
        } else if (formedState.corner()) {
            this.renderCableAt(builder, 0.188f * 16, this.coveredCableTexture, 0.05f * 16,
                    formedState.adjacentQuantumBridges());

            builder.setTexture(this.ringTexture);
            builder.addCube(DEFAULT_RENDER_MIN, DEFAULT_RENDER_MIN, DEFAULT_RENDER_MIN, DEFAULT_RENDER_MAX,
                    DEFAULT_RENDER_MAX, DEFAULT_RENDER_MAX);

            if (formedState.powered()) {
                builder.setTexture(this.lightCornerTexture);
                builder.setEmissiveMaterial(true);
                for (Direction facing : Direction.values()) {
                    // Offset the face by a slight amount so that it is drawn over the already drawn
                    // ring texture
                    // (avoids z-fighting)
                    float xOffset = Math.abs(facing.getStepX() * 0.01f);
                    float yOffset = Math.abs(facing.getStepY() * 0.01f);
                    float zOffset = Math.abs(facing.getStepZ() * 0.01f);

                    builder.setDrawFaces(EnumSet.of(facing));
                    builder.addCube(DEFAULT_RENDER_MIN - xOffset, DEFAULT_RENDER_MIN - yOffset,
                            DEFAULT_RENDER_MIN - zOffset, DEFAULT_RENDER_MAX + xOffset,
                            DEFAULT_RENDER_MAX + yOffset, DEFAULT_RENDER_MAX + zOffset);
                }
                builder.setEmissiveMaterial(false);
            }
        } else {
            builder.setTexture(this.ringTexture);

            builder.addCube(0, DEFAULT_RENDER_MIN, DEFAULT_RENDER_MIN, 16, DEFAULT_RENDER_MAX, DEFAULT_RENDER_MAX);

            builder.addCube(DEFAULT_RENDER_MIN, 0, DEFAULT_RENDER_MIN, DEFAULT_RENDER_MAX, 16, DEFAULT_RENDER_MAX);

            builder.addCube(DEFAULT_RENDER_MIN, DEFAULT_RENDER_MIN, 0, DEFAULT_RENDER_MAX, DEFAULT_RENDER_MAX, 16);

            if (formedState.powered()) {
                builder.setTexture(this.lightTexture);
                builder.setEmissiveMaterial(true);
                for (Direction facing : Direction.values()) {
                    // Offset the face by a slight amount so that it is drawn over the already drawn
                    // ring texture
                    // (avoids z-fighting)
                    float xOffset = Math.abs(facing.getStepX() * 0.01f);
                    float yOffset = Math.abs(facing.getStepY() * 0.01f);
                    float zOffset = Math.abs(facing.getStepZ() * 0.01f);

                    builder.setDrawFaces(EnumSet.of(facing));
                    builder.addCube(-xOffset, -yOffset, -zOffset, 16 + xOffset, 16 + yOffset, 16 + zOffset);
                }
            }
        }

        return result.build();
    }

    private void renderCableAt(CubeBuilder builder, float thickness, Material.Baked texture, float pull,
            Set<Direction> connections) {
        builder.setTexture(texture);

        if (connections.contains(Direction.WEST)) {
            builder.addCube(0, 8 - thickness, 8 - thickness, 8 - thickness - pull, 8 + thickness, 8 + thickness);
        }

        if (connections.contains(Direction.EAST)) {
            builder.addCube(8 + thickness + pull, 8 - thickness, 8 - thickness, 16, 8 + thickness, 8 + thickness);
        }

        if (connections.contains(Direction.NORTH)) {
            builder.addCube(8 - thickness, 8 - thickness, 0, 8 + thickness, 8 + thickness, 8 - thickness - pull);
        }

        if (connections.contains(Direction.SOUTH)) {
            builder.addCube(8 - thickness, 8 - thickness, 8 + thickness + pull, 8 + thickness, 8 + thickness, 16);
        }

        if (connections.contains(Direction.DOWN)) {
            builder.addCube(8 - thickness, 0, 8 - thickness, 8 + thickness, 8 - thickness - pull, 8 + thickness);
        }

        if (connections.contains(Direction.UP)) {
            builder.addCube(8 - thickness, 8 + thickness + pull, 8 - thickness, 8 + thickness, 16, 8 + thickness);
        }
    }

    @Override
    public Material.Baked particleMaterial() {
        return this.unformedRing.particleMaterial();
    }

    @Override
    public @BakedQuad.MaterialFlags int materialFlags() {
        return materialFlags;
    }

    // TODO 26.1: Implement the world-aware particleMaterial/materialFlags methods

    /**
     * @param skyStone Use the sky stone version of the ring, see {@link SkyStoneModels}. The link chamber has none.
     */
    public record Unbaked(boolean skyStone) implements SkyStoneBlockStateModel {
        public static final Identifier ID = AppEng.makeId("qnb_formed");
        public static final MapCodec<Unbaked> MAP_CODEC = Codec.BOOL
                .optionalFieldOf(SkyStoneModels.SKY_STONE_FIELD, false)
                .xmap(Unbaked::new, Unbaked::skyStone);

        @Override
        public Unbaked withSkyStone(boolean skyStone) {
            return new Unbaked(skyStone);
        }

        private Identifier ringModel() {
            return skyStone ? SkyStoneModels.getSkyStoneId(MODEL_RING) : MODEL_RING;
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            var ring = SimpleModelWrapper.bake(baker, ringModel(), BlockModelRotation.IDENTITY);
            var link = SimpleModelWrapper.bake(baker, MODEL_LINK, BlockModelRotation.IDENTITY);

            return new QnbFormedModel(ring, link, baker.materials(), skyStone);
        }

        @Override
        public void resolveDependencies(Resolver resolver) {
            resolver.markDependency(ringModel());
            resolver.markDependency(MODEL_LINK);
        }

        @Override
        public MapCodec<Unbaked> codec() {
            return MAP_CODEC;
        }
    }
}
