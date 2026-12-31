package appeng.client.model;

import java.util.List;
import java.util.Objects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.model.data.ModelData;

import appeng.client.api.model.parts.PartModel;
import appeng.client.api.model.parts.PartModelRemapper;
import appeng.core.AppEng;
import appeng.parts.automation.PartModelData;

public record LockableMonitorPartModel(BlockStateModelPart unpoweredUnlockedModel,
        BlockStateModelPart poweredUnlockedModel,
        BlockStateModelPart unpoweredLockedModel,
        BlockStateModelPart poweredLockedModel) implements PartModel {

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, ModelData partModelData, RandomSource random,
            List<BlockStateModelPart> parts) {
        var locked = Objects.requireNonNullElse(partModelData.get(PartModelData.MONITOR_LOCKED), false);
        var statusIndicator = Objects.requireNonNullElse(partModelData.get(PartModelData.STATUS_INDICATOR),
                PartModelData.StatusIndicatorState.UNPOWERED);

        if (statusIndicator == PartModelData.StatusIndicatorState.UNPOWERED) {
            if (locked) {
                parts.add(unpoweredLockedModel);
            } else {
                parts.add(unpoweredUnlockedModel);
            }
        } else {
            if (locked) {
                parts.add(poweredLockedModel);
            } else {
                parts.add(poweredUnlockedModel);
            }
        }
    }

    @Override
    public Material.Baked particleMaterial() {
        return unpoweredLockedModel.particleMaterial();
    }

    public record Unbaked(Identifier unpoweredUnlockedModel,
            Identifier poweredUnlockedModel,
            Identifier unpoweredLockedModel,
            Identifier poweredLockedModel) implements PartModel.Unbaked {

        public static final Identifier ID = AppEng.makeId("lockable_monitor");
        public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
                Identifier.CODEC.fieldOf("unpowered_unlocked_model").forGetter(Unbaked::unpoweredUnlockedModel),
                Identifier.CODEC.fieldOf("powered_unlocked_model").forGetter(Unbaked::poweredUnlockedModel),
                Identifier.CODEC.fieldOf("unpowered_locked_model").forGetter(Unbaked::unpoweredLockedModel),
                Identifier.CODEC.fieldOf("powered_locked_model").forGetter(Unbaked::poweredLockedModel))
                .apply(builder, Unbaked::new));

        @Override
        public MapCodec<? extends PartModel.Unbaked> codec() {
            return MAP_CODEC;
        }

        @Override
        public PartModel bake(ModelBaker baker, ModelState modelState) {
            var unpoweredUnlockedModel = SimpleModelWrapper.bake(baker, this.unpoweredUnlockedModel, modelState);
            var poweredUnlockedModel = SimpleModelWrapper.bake(baker, this.poweredUnlockedModel, modelState);
            var unpoweredLockedModel = SimpleModelWrapper.bake(baker, this.unpoweredLockedModel, modelState);
            var poweredLockedModel = SimpleModelWrapper.bake(baker, this.poweredLockedModel, modelState);

            return new LockableMonitorPartModel(unpoweredUnlockedModel, poweredUnlockedModel, unpoweredLockedModel,
                    poweredLockedModel);
        }

        @Override
        public Unbaked remap(PartModelRemapper remapper) {
            return new Unbaked(
                    remapper.remapModel(unpoweredUnlockedModel),
                    remapper.remapModel(poweredUnlockedModel),
                    remapper.remapModel(unpoweredLockedModel),
                    remapper.remapModel(poweredLockedModel));
        }

        @Override
        public void resolveDependencies(Resolver resolver) {
            resolver.markDependency(unpoweredUnlockedModel);
            resolver.markDependency(poweredUnlockedModel);
            resolver.markDependency(unpoweredLockedModel);
            resolver.markDependency(poweredLockedModel);
        }
    }
}
