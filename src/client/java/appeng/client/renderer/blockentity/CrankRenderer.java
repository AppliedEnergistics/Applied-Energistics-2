package appeng.client.renderer.blockentity;

import java.util.Objects;

import com.mojang.blaze3d.vertex.PoseStack;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;

import appeng.api.orientation.BlockOrientation;
import appeng.block.AEBaseBlock;
import appeng.blockentity.misc.CrankBlockEntity;
import appeng.client.render.SkyStoneModels;
import appeng.core.AppEng;

public class CrankRenderer implements BlockEntityRenderer<CrankBlockEntity, CrankRenderState> {

    public static final Identifier HANDLE_MODEL_ID = AppEng.makeId("block/crank_handle");
    public static final StandaloneModelKey<BlockStateModelPart> HANDLE_MODEL = new StandaloneModelKey<>(
            HANDLE_MODEL_ID::toString);
    public static final Identifier SKY_STONE_HANDLE_MODEL_ID = SkyStoneModels.getSkyStoneId(HANDLE_MODEL_ID);
    public static final StandaloneModelKey<BlockStateModelPart> SKY_STONE_HANDLE_MODEL = new StandaloneModelKey<>(
            SKY_STONE_HANDLE_MODEL_ID::toString);

    private final BlockStateModel handleModel;
    private final BlockStateModel skyStoneHandleModel;

    public CrankRenderer(BlockEntityRendererProvider.Context context) {
        var modelManager = Minecraft.getInstance().getModelManager();
        handleModel = new SingleVariant(Objects.requireNonNull(modelManager.getStandaloneModel(HANDLE_MODEL)));
        skyStoneHandleModel = new SingleVariant(
                Objects.requireNonNull(modelManager.getStandaloneModel(SKY_STONE_HANDLE_MODEL)));
    }

    @Override
    public CrankRenderState createRenderState() {
        return new CrankRenderState();
    }

    @Override
    public void extractRenderState(CrankBlockEntity be, CrankRenderState state, float partialTicks, Vec3 cameraPos,
            @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlay) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPos, crumblingOverlay);

        state.orientation = BlockOrientation.get(be);
        state.visibleRotation = be.getVisibleRotation();
        var handleModel = AEBaseBlock.isSkyStoneVariant(be.getBlockState()) ? skyStoneHandleModel : this.handleModel;
        var parts = state.modelRenderState.setupModel(new Matrix4f(), handleModel.hasMaterialFlag(
                (BlockAndTintGetter) be.getLevel(), be.getBlockPos(), be.getBlockState(), BakedQuad.FLAG_TRANSLUCENT));
        handleModel.collectParts((BlockAndTintGetter) be.getLevel(), be.getBlockPos(), be.getBlockState(),
                state.modelRenderState.scratchRandomSource(42L), parts);
    }

    @Override
    public void submit(CrankRenderState state, PoseStack poseStack, SubmitNodeCollector nodes,
            CameraRenderState cameraRenderState) {

        poseStack.pushPose();
        var rotation = new Quaternionf(state.orientation.getQuaternion());
        // The base model points "up" towards positive Y by default, although the unrotated state would
        // be facing north
        rotation.rotateX(Mth.DEG_TO_RAD * 270);
        rotation.rotateY(-Mth.DEG_TO_RAD * state.visibleRotation);
        poseStack.rotateAround(rotation, 0.5f, 0.5f, 0.5f);

        state.modelRenderState.submit(poseStack, nodes, state.lightCoords, OverlayTexture.NO_OVERLAY, 0);

        poseStack.popPose();
    }

}
