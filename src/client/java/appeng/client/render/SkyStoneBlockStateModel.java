package appeng.client.render;

import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;

/**
 * An unbaked block state model that uses textures or models that are not referenced by the block state definition, and
 * can use the sky stone version of those instead (see {@link SkyStoneModels}).
 */
public interface SkyStoneBlockStateModel extends CustomUnbakedBlockStateModel {
    /**
     * @return A copy of this model that uses the sky stone version of its implicit textures and models, or not.
     */
    SkyStoneBlockStateModel withSkyStone(boolean skyStone);
}
