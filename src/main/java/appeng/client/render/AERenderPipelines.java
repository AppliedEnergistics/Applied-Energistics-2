package appeng.client.render;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;

import org.jspecify.annotations.Nullable;

import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.pipeline.variant.EntityRenderPipelineVariant;
import net.minecraft.resources.Identifier;

import appeng.core.AppEng;

/**
 * Pipelines that support improved transparency (OIT) are exposed as functions from the {@link OitStage} (or null when
 * OIT is not active) to the pipeline, which is what {@link net.minecraft.client.renderer.rendertype.RenderSetup}
 * expects.
 */
public final class AERenderPipelines {

    private AERenderPipelines() {
    }

    private static final DepthStencilState BEHIND_DEPTH_TEST = new DepthStencilState(CompareOp.LESS_THAN, false);

    /**
     * Similar to translucent lines, but with inverted depth test. With OIT, only the parts of the lines hidden behind
     * other geometry are rendered as well.
     */
    public static final Function<@Nullable OitStage, RenderPipeline> LINES_BEHIND_BLOCK = oitAware(
            AppEng.makeId("lines_behind_block"),
            AERenderPipelines::linesBuilder,
            nonOit -> nonOit.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                    .withDepthStencilState(BEHIND_DEPTH_TEST),
            null,
            AERenderPipelines::invertDepthTest);

    public static final RenderPipeline SPATIAL_SKYBOX = RenderPipeline
            .builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withLocation(AppEng.makeId("pipeline/spatial_skybox"))
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .build();

    public static final RenderPipeline SPATIAL_SKYBOX_SPARKLES = RenderPipeline
            .builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withLocation(AppEng.makeId("pipeline/spatial_skybox_sparkles"))
            .withVertexShader("core/position_color")
            .withFragmentShader("core/position_color")
            .withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE))
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .build();

    public static final Function<@Nullable OitStage, RenderPipeline> AREA_OVERLAY_FACE = oitAware(
            AppEng.makeId("area_overlay_face"),
            () -> RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                    .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                    .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                    .withVertexShader("core/position_color")
                    .withFragmentShader("core/position_color")
                    .withCull(false)
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS),
            nonOit -> nonOit.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                    .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false)),
            null,
            null);

    /**
     * With OIT, the lines are blended additively, so they do not contribute to the transmittance.
     */
    public static final Function<@Nullable OitStage, RenderPipeline> AREA_OVERLAY_LINE = oitAware(
            AppEng.makeId("area_overlay_line"),
            AERenderPipelines::linesBuilder,
            nonOit -> nonOit.withDepthStencilState(DepthStencilState.DEFAULT)
                    .withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE)),
            oit -> oit.withShaderDefine("OIT_ADDITIVE"),
            null);

    /**
     * Like the non-OIT pipeline, the OIT pipelines only render the parts of the lines that are hidden behind other
     * geometry.
     */
    public static final Function<@Nullable OitStage, RenderPipeline> AREA_OVERLAY_LINE_OCCLUDED = oitAware(
            AppEng.makeId("area_overlay_line_occluded"),
            AERenderPipelines::linesBuilder,
            nonOit -> nonOit.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                    .withDepthStencilState(BEHIND_DEPTH_TEST),
            null,
            AERenderPipelines::invertDepthTest);

    /**
     * Same as the entity "eyes" pipeline, which shader packs treat as emissive, but without blending since the LEDs are
     * opaque, and with a depth bias to stop the LEDs from z-fighting with the cell model right behind them.
     */
    public static final RenderPipeline STORAGE_CELL_LEDS = RenderPipelines
            .entity(new RenderPipelines.EntityParameters(EntityRenderPipelineVariant.EYES, null))
            .toBuilder()
            .withLocation(AppEng.makeId("pipeline/storage_cell_leds"))
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, 1.0F, 10.0F))
            .build();

    public static final Function<@Nullable OitStage, RenderPipeline> LIGHTNING_FX = oitAware(
            AppEng.makeId("lightning_fx"),
            () -> RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                    .withVertexShader("core/particle")
                    .withFragmentShader("core/particle")
                    .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                    .withVertexBinding(0, DefaultVertexFormat.PARTICLE)
                    .withPrimitiveTopology(PrimitiveTopology.QUADS)
                    .withCull(false),
            nonOit -> nonOit.withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
                    .withDepthStencilState(DepthStencilState.DEFAULT)
                    .withBindGroupLayout(BindGroupLayouts.SAMPLER2),
            null,
            null,
            oitAccumulate -> oitAccumulate.withBindGroupLayout(BindGroupLayouts.SAMPLER2));

    /**
     * All pipelines that support OIT, for precompilation.
     */
    public static final java.util.List<Function<@Nullable OitStage, RenderPipeline>> OIT_AWARE_PIPELINES = java.util.List
            .of(LINES_BEHIND_BLOCK, AREA_OVERLAY_FACE, AREA_OVERLAY_LINE, AREA_OVERLAY_LINE_OCCLUDED, LIGHTNING_FX);

    /**
     * Mirrors the base of {@link RenderPipelines#lines}.
     */
    private static RenderPipeline.Builder linesBuilder() {
        return RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
                .withVertexShader("core/rendertype_lines")
                .withFragmentShader("core/rendertype_lines")
                .withCull(false)
                .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH)
                .withPrimitiveTopology(PrimitiveTopology.LINES);
    }

    private static void invertDepthTest(RenderPipeline.Builder builder) {
        builder.withDepthStencilState(BEHIND_DEPTH_TEST);
    }

    private static Function<@Nullable OitStage, RenderPipeline> oitAware(Identifier id,
            Supplier<RenderPipeline.Builder> base,
            Consumer<RenderPipeline.Builder> nonOitSetup,
            @Nullable Consumer<RenderPipeline.Builder> oitSetup,
            @Nullable Consumer<RenderPipeline.Builder> oitPostSetup) {
        return oitAware(id, base, nonOitSetup, oitSetup, oitPostSetup, null);
    }

    /**
     * @param oitSetup     Applied to all OIT pipelines before the stage-specific settings.
     * @param oitPostSetup Applied to all OIT pipelines after the stage-specific settings, i.e. to override the depth
     *                     test.
     */
    private static Function<@Nullable OitStage, RenderPipeline> oitAware(Identifier id,
            Supplier<RenderPipeline.Builder> base,
            Consumer<RenderPipeline.Builder> nonOitSetup,
            @Nullable Consumer<RenderPipeline.Builder> oitSetup,
            @Nullable Consumer<RenderPipeline.Builder> oitPostSetup,
            @Nullable Consumer<RenderPipeline.Builder> oitAccumulateSetup) {
        return stage -> RenderPipelines.dynamicPipeline(stage, id, s -> {
            var pipeline = RenderPipelines.finishDynamicPipeline(base.get(), id, true, s, nonOitSetup, oitSetup,
                    oitAccumulateSetup, null);
            if (s != null && oitPostSetup != null) {
                var builder = pipeline.toBuilder();
                oitPostSetup.accept(builder);
                pipeline = builder.build();
            }
            return pipeline;
        });
    }
}
