package appeng.datagen.providers.models;

import java.io.IOException;
import java.io.StringReader;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.WeightedVariants;
import net.minecraft.client.renderer.block.dispatch.multipart.Selector;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.CompositeModel;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.UnbakedModelParser;

import appeng.client.api.model.parts.ClientPart;
import appeng.client.api.model.parts.PartModelRemapper;
import appeng.client.model.SpinnableVariant;
import appeng.client.render.SkyStoneBlockStateModel;
import appeng.client.render.SkyStoneModels;
import appeng.client.render.model.DriveModel;
import appeng.client.render.model.SingleSpinnableVariant;
import appeng.core.AppEng;

/**
 * Derives the models of sky stone variants (see {@link appeng.core.definitions.SkyStoneVariants}) from the models of
 * their base block or part.
 * <p>
 * Every texture of the base that has a sky stone version is replaced by it. The sky stone version of a texture or model
 * is found by inserting {@code sky_stone/} after the first path segment, i.e. the sky stone version of
 * {@code ae2:block/drive/drive_front} is {@code ae2:block/sky_stone/drive/drive_front}.
 * <p>
 * For every model that uses such a texture, a sky stone model is generated that has the original model as its parent
 * and overrides the textures. Block state definitions, item model definitions and part model definitions of the base
 * are then copied with all references to such models and textures replaced by their sky stone versions.
 */
final class SkyStoneModelGenerator implements PartModelRemapper {
    private final ResourceManager resources;
    private final Map<Identifier, ModelInstance> generatedModels;
    private final BiConsumer<Identifier, ModelInstance> modelOutput;

    private final Map<Identifier, Optional<UnbakedModel>> unbakedModels = new HashMap<>();
    private final Map<Identifier, Optional<Identifier>> skyStoneModels = new HashMap<>();
    private final Map<Identifier, Boolean> skyStoneTextures = new HashMap<>();

    SkyStoneModelGenerator(ResourceManager resources, Map<Identifier, ModelInstance> generatedModels,
            BiConsumer<Identifier, ModelInstance> modelOutput) {
        this.resources = resources;
        this.generatedModels = generatedModels;
        this.modelOutput = modelOutput;
    }

    private static Identifier getSkyStoneId(Identifier id) {
        return SkyStoneModels.getSkyStoneId(id);
    }

    BlockModelDefinitionGenerator createBlockModelDefinition(Block skyStoneBlock,
            BlockModelDefinitionGenerator baseGenerator) {
        var definition = remap(baseGenerator.create());
        return new BlockModelDefinitionGenerator() {
            @Override
            public Block block() {
                return skyStoneBlock;
            }

            @Override
            public BlockStateModelDispatcher create() {
                return definition;
            }
        };
    }

    ClientItem createClientItem(ClientItem baseItem) {
        return new ClientItem(remap(baseItem.model()), baseItem.properties());
    }

    ClientPart createClientPart(ClientPart basePart) {
        return new ClientPart(basePart.model().remap(this), basePart.properties());
    }

    private BlockStateModelDispatcher remap(BlockStateModelDispatcher definition) {
        if (definition.customDefinition().isPresent()) {
            throw new IllegalArgumentException("Custom block model definitions are not supported");
        }
        return new BlockStateModelDispatcher(
                definition.simpleModels().map(selectors -> {
                    var models = new LinkedHashMap<String, BlockStateModel.Unbaked>();
                    selectors.models().forEach((selector, model) -> models.put(selector, remap(model)));
                    return new BlockStateModelDispatcher.SimpleModelSelectors(models);
                }),
                definition.multiPart().map(multiPart -> new BlockStateModelDispatcher.MultiPartDefinition(
                        multiPart.selectors().stream()
                                .map(selector -> new Selector(selector.condition(), remap(selector.variant())))
                                .toList())));
    }

    private BlockStateModel.Unbaked remap(BlockStateModel.Unbaked model) {
        return switch (model) {
            case SingleVariant.Unbaked(var variant) ->
                new SingleVariant.Unbaked(variant.withModel(remapModel(variant.modelLocation())));
            case WeightedVariants.Unbaked(var entries) -> new WeightedVariants.Unbaked(entries.map(this::remap));
            case SingleSpinnableVariant.Unbaked(var variant) -> new SingleSpinnableVariant.Unbaked(remap(variant));
            case DriveModel.Unbaked drive -> drive.withVariant(remap(drive.variant())).withSkyStone(true);
            case SkyStoneBlockStateModel skyStoneModel -> skyStoneModel.withSkyStone(true);
            default -> throw new IllegalArgumentException(
                    "Don't know how to create the sky stone version of block state model " + model);
        };
    }

    private ItemModel.Unbaked remap(ItemModel.Unbaked model) {
        return switch (model) {
            case CuboidItemModelWrapper.Unbaked(var modelId, var transformation, var tints) ->
                new CuboidItemModelWrapper.Unbaked(remapModel(modelId), transformation, tints);
            case CompositeModel.Unbaked(var models, var transformation) ->
                new CompositeModel.Unbaked(models.stream().map(this::remap).toList(), transformation);
            case RangeSelectItemModel.Unbaked(var transformation, var property, var scale, var entries, var fallback) ->
                new RangeSelectItemModel.Unbaked(
                        transformation,
                        property,
                        scale,
                        entries.stream()
                                .map(entry -> new RangeSelectItemModel.Entry(entry.threshold(), remap(entry.model())))
                                .toList(),
                        fallback.map(this::remap));
            default -> throw new IllegalArgumentException(
                    "Don't know how to create the sky stone version of item model " + model);
        };
    }

    private SpinnableVariant remap(SpinnableVariant variant) {
        return variant.withModel(remapModel(variant.modelLocation()));
    }

    /**
     * @return The sky stone version of the model, or the model itself if it has none.
     */
    @Override
    public Identifier remapModel(Identifier model) {
        var skyStoneModel = getSkyStoneModel(model);
        return skyStoneModel != null ? skyStoneModel : model;
    }

    /**
     * @return The sky stone version of the texture, or the texture itself if it has none.
     */
    @Override
    public Identifier remapTexture(Identifier texture) {
        return hasSkyStoneTexture(texture) ? getSkyStoneId(texture) : texture;
    }

    /**
     * Gets the sky stone version of a model, generating it if necessary.
     *
     * @return Null if the model doesn't exist or doesn't use any texture that has a sky stone version.
     */
    @Nullable
    Identifier getSkyStoneModel(Identifier model) {
        var existing = skyStoneModels.get(model);
        if (existing != null) {
            return existing.orElse(null);
        }

        Identifier result = null;
        if (AppEng.MOD_ID.equals(model.getNamespace())) {
            var textures = new TextureMapping();
            getTextureSlots(model).forEach((slot, contents) -> {
                // References to other slots will pick up the overridden texture of the referenced slot
                if (contents instanceof TextureSlots.Value(var material) && hasSkyStoneTexture(material.sprite())) {
                    textures.putForced(TextureSlot.create(slot), SkyStoneModels.getMaterial(material, true));
                }
            });

            if (textures.getForced().findAny().isPresent()) {
                result = new ModelTemplate(Optional.of(model), Optional.empty())
                        .create(getSkyStoneId(model), textures, modelOutput);
            }
        }

        skyStoneModels.put(model, Optional.ofNullable(result));
        return result;
    }

    /**
     * Gets the texture slots of a model, including those inherited from its parents.
     */
    private Map<String, TextureSlots.SlotContents> getTextureSlots(Identifier modelId) {
        var result = new HashMap<String, TextureSlots.SlotContents>();
        var model = getUnbakedModel(modelId);
        while (model != null) {
            model.textureSlots().values().forEach(result::putIfAbsent);
            model = model.parent() != null ? getUnbakedModel(model.parent()) : null;
        }
        return result;
    }

    @Nullable
    private UnbakedModel getUnbakedModel(Identifier model) {
        return unbakedModels.computeIfAbsent(model, this::loadUnbakedModel).orElse(null);
    }

    private Optional<UnbakedModel> loadUnbakedModel(Identifier model) {
        var generated = generatedModels.get(model);
        if (generated != null) {
            return Optional.of(UnbakedModelParser.parse(new StringReader(generated.get().toString())));
        }

        var resource = resources.getResource(model.withPath(path -> "models/" + path + ".json"));
        if (resource.isEmpty()) {
            return Optional.empty();
        }
        try (var reader = resource.get().openAsReader()) {
            return Optional.of(UnbakedModelParser.parse(reader));
        } catch (IOException e) {
            throw new RuntimeException("Failed to read model " + model, e);
        }
    }

    private boolean hasSkyStoneTexture(Identifier texture) {
        if (!AppEng.MOD_ID.equals(texture.getNamespace())) {
            return false;
        }
        return skyStoneTextures.computeIfAbsent(texture, id -> resources
                .getResource(getSkyStoneId(id).withPath(path -> "textures/" + path + ".png")).isPresent());
    }
}
