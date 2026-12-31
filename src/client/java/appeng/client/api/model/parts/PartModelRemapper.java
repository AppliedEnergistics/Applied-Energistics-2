package appeng.client.api.model.parts;

import net.minecraft.resources.Identifier;

/**
 * Replaces the models and textures referenced by a part model.
 *
 * @see PartModel.Unbaked#remap(PartModelRemapper)
 */
public interface PartModelRemapper {
    /**
     * @return The model to use instead of the given model, or the given model if it should not be replaced.
     */
    Identifier remapModel(Identifier model);

    /**
     * @return The texture to use instead of the given texture, or the given texture if it should not be replaced.
     */
    Identifier remapTexture(Identifier texture);
}
