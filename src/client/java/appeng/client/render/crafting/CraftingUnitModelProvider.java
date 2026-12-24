package appeng.client.render.crafting;

import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.MaterialBaker;

import appeng.block.crafting.CraftingUnitType;
import appeng.client.render.SkyStoneModels;
import appeng.core.AppEng;

public class CraftingUnitModelProvider extends AbstractCraftingUnitModelProvider<CraftingUnitType>
        implements ModelDebugName {

    protected final static Material RING_CORNER = texture("ring_corner");
    protected final static Material RING_SIDE_HOR = texture("ring_side_hor");
    protected final static Material RING_SIDE_VER = texture("ring_side_ver");
    protected final static Material UNIT_BASE = texture("unit_base");
    protected final static Material LIGHT_BASE = texture("light_base");
    protected final static Material ACCELERATOR_LIGHT = texture("accelerator_light");
    protected final static Material STORAGE_1K_LIGHT = texture("1k_storage_light");
    protected final static Material STORAGE_4K_LIGHT = texture("4k_storage_light");
    protected final static Material STORAGE_16K_LIGHT = texture("16k_storage_light");
    protected final static Material STORAGE_64K_LIGHT = texture("64k_storage_light");
    protected final static Material STORAGE_256K_LIGHT = texture("256k_storage_light");
    protected final static Material MONITOR_BASE = texture("monitor_base");
    protected final static Material MONITOR_LIGHT_DARK = texture("monitor_light_dark");
    protected final static Material MONITOR_LIGHT_MEDIUM = texture("monitor_light_medium");
    protected final static Material MONITOR_LIGHT_BRIGHT = texture("monitor_light_bright");

    private final boolean skyStone;

    public CraftingUnitModelProvider(CraftingUnitType type) {
        this(type, false);
    }

    /**
     * @param skyStone Use the sky stone version of the textures that have one. The lights keep their texture.
     */
    public CraftingUnitModelProvider(CraftingUnitType type, boolean skyStone) {
        super(type);
        this.skyStone = skyStone;
    }

    private Material.Baked getStyledMaterial(MaterialBaker materialBaker, Material material) {
        return materialBaker.get(SkyStoneModels.getMaterial(material, skyStone), this);
    }

    public Material.Baked getLightMaterial(MaterialBaker materialBaker) {
        return switch (this.type) {
            case ACCELERATOR -> materialBaker.get(ACCELERATOR_LIGHT, this);
            case STORAGE_1K -> materialBaker.get(STORAGE_1K_LIGHT, this);
            case STORAGE_4K -> materialBaker.get(STORAGE_4K_LIGHT, this);
            case STORAGE_16K -> materialBaker.get(STORAGE_16K_LIGHT, this);
            case STORAGE_64K -> materialBaker.get(STORAGE_64K_LIGHT, this);
            case STORAGE_256K -> materialBaker.get(STORAGE_256K_LIGHT, this);
            default -> throw new IllegalArgumentException(
                    "Crafting unit type " + this.type + " does not use a light texture.");
        };
    }

    @Override
    public BlockStateModel bake(MaterialBaker materialBaker) {
        Material.Baked ringCorner = getStyledMaterial(materialBaker, RING_CORNER);
        Material.Baked ringSideHor = getStyledMaterial(materialBaker, RING_SIDE_HOR);
        Material.Baked ringSideVer = getStyledMaterial(materialBaker, RING_SIDE_VER);

        return switch (type) {
            case UNIT -> new UnitBakedModel(ringCorner, ringSideHor, ringSideVer,
                    getStyledMaterial(materialBaker, UNIT_BASE));
            case ACCELERATOR, STORAGE_1K, STORAGE_4K, STORAGE_16K, STORAGE_64K, STORAGE_256K -> new LightBakedModel(
                    ringCorner, ringSideHor, ringSideVer, getStyledMaterial(materialBaker, LIGHT_BASE),
                    this.getLightMaterial(materialBaker));
            case MONITOR -> new MonitorBakedModel(ringCorner, ringSideHor, ringSideVer,
                    getStyledMaterial(materialBaker, UNIT_BASE), getStyledMaterial(materialBaker, MONITOR_BASE),
                    materialBaker.get(MONITOR_LIGHT_DARK, this),
                    materialBaker.get(MONITOR_LIGHT_MEDIUM, this),
                    materialBaker.get(MONITOR_LIGHT_BRIGHT, this));
        };
    }

    private static Material texture(String name) {
        return new Material(AppEng.makeId("block/crafting/" + name));
    }

    @Override
    public String debugName() {
        return getClass().toString();
    }
}
