package appeng.datagen.providers.models;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.Block;

import appeng.client.api.model.parts.ClientPart;
import appeng.client.model.QnbFormedModel;
import appeng.client.model.SpatialPylonModel;
import appeng.client.render.SkyStoneModels;
import appeng.client.render.crafting.CraftingCubeModel;
import appeng.client.render.model.DriveModel;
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
final class SkyStoneModelGenerator {
    private static final Set<Identifier> CUSTOM_MODELS_WITH_SKY_STONE_FLAG = Set.of(
            DriveModel.Unbaked.ID,
            CraftingCubeModel.Unbaked.ID,
            SpatialPylonModel.Unbaked.ID,
            QnbFormedModel.Unbaked.ID);

    private final ResourceManager resources;
    private final Map<Identifier, ModelInstance> generatedModels;
    private final BiConsumer<Identifier, ModelInstance> modelOutput;

    private final Map<Identifier, Optional<JsonObject>> modelJsonCache = new HashMap<>();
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
        var definition = remap(BlockStateModelDispatcher.CODEC, baseGenerator.create());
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
        return remap(ClientItem.CODEC, baseItem);
    }

    ClientPart createClientPart(ClientPart basePart) {
        return remap(ClientPart.CODEC, basePart);
    }

    private <T> T remap(Codec<T> codec, T value) {
        var json = codec.encodeStart(JsonOps.INSTANCE, value).getOrThrow();
        return codec.parse(JsonOps.INSTANCE, remap(json)).getOrThrow();
    }

    /**
     * Replaces all references to models and textures with their sky stone version, if one exists.
     */
    private JsonElement remap(JsonElement element) {
        if (element instanceof JsonPrimitive primitive && primitive.isString()) {
            var id = Identifier.tryParse(primitive.getAsString());
            if (id != null) {
                var skyStoneModel = getSkyStoneModel(id);
                if (skyStoneModel != null) {
                    return new JsonPrimitive(skyStoneModel.toString());
                } else if (hasSkyStoneTexture(id)) {
                    return new JsonPrimitive(getSkyStoneId(id).toString());
                }
            }
            return element;
        } else if (element instanceof JsonArray array) {
            var result = new JsonArray(array.size());
            for (var child : array) {
                result.add(remap(child));
            }
            return result;
        } else if (element instanceof JsonObject object) {
            var result = new JsonObject();
            for (var entry : object.entrySet()) {
                result.add(entry.getKey(), remap(entry.getValue()));
            }
            // Custom models that use textures or models not referenced by the definition have a flag for that
            if (object.get("type") instanceof JsonPrimitive type
                    && CUSTOM_MODELS_WITH_SKY_STONE_FLAG.contains(Identifier.tryParse(type.getAsString()))) {
                result.addProperty(SkyStoneModels.SKY_STONE_FIELD, true);
            }
            return result;
        }
        return element;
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
        if (AppEng.MOD_ID.equals(model.getNamespace()) && getModelJson(model).isPresent()) {
            var textureOverrides = new JsonObject();
            for (var entry : resolveTextures(model).entrySet()) {
                var skyStoneTexture = remapTexture(entry.getValue());
                if (skyStoneTexture != null) {
                    textureOverrides.add(entry.getKey(), skyStoneTexture);
                }
            }

            if (!textureOverrides.isEmpty()) {
                result = getSkyStoneId(model);
                var json = new JsonObject();
                json.addProperty("parent", model.toString());
                json.add("textures", textureOverrides);
                modelOutput.accept(result, () -> json);
            }
        }

        skyStoneModels.put(model, Optional.ofNullable(result));
        return result;
    }

    /**
     * Texture references in models are either a string, or an object with a sprite property.
     */
    @Nullable
    private JsonElement remapTexture(JsonElement texture) {
        if (texture instanceof JsonPrimitive primitive && primitive.isString()) {
            var value = primitive.getAsString();
            if (value.startsWith("#")) {
                return null; // Reference to another texture variable
            }
            var id = Identifier.tryParse(value);
            if (id != null && hasSkyStoneTexture(id)) {
                return new JsonPrimitive(getSkyStoneId(id).toString());
            }
        } else if (texture instanceof JsonObject object && object.has("sprite")) {
            var sprite = remapTexture(object.get("sprite"));
            if (sprite != null) {
                var result = object.deepCopy();
                result.add("sprite", sprite);
                return result;
            }
        }
        return null;
    }

    /**
     * Resolves the texture variables of a model, including those inherited from its parents.
     */
    private Map<String, JsonElement> resolveTextures(Identifier model) {
        var json = getModelJson(model).orElse(null);
        if (json == null) {
            return new LinkedHashMap<>();
        }

        Map<String, JsonElement> result;
        if (json.get("parent") instanceof JsonPrimitive parent) {
            result = resolveTextures(Identifier.parse(parent.getAsString()));
        } else {
            result = new LinkedHashMap<>();
        }

        if (json.get("textures") instanceof JsonObject textures) {
            for (var entry : textures.entrySet()) {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }

    private Optional<JsonObject> getModelJson(Identifier model) {
        return modelJsonCache.computeIfAbsent(model, this::loadModelJson);
    }

    private Optional<JsonObject> loadModelJson(Identifier model) {
        var generated = generatedModels.get(model);
        if (generated != null) {
            return Optional.of(generated.get().getAsJsonObject());
        }

        var resource = resources.getResource(model.withPath(path -> "models/" + path + ".json"));
        if (resource.isEmpty()) {
            return Optional.empty();
        }
        try (var reader = resource.get().openAsReader()) {
            return Optional.of(JsonParser.parseReader(reader).getAsJsonObject());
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
