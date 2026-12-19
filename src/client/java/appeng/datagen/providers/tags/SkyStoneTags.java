package appeng.datagen.providers.tags;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagBuilder;
import net.minecraft.tags.TagEntry;
import net.minecraft.world.item.BlockItem;

import appeng.core.definitions.SkyStoneVariants;

/**
 * Adds the sky stone variants (see {@link SkyStoneVariants}) of blocks and items to all tags that contain their base
 * block or item, so that they behave the same.
 */
final class SkyStoneTags {
    private SkyStoneTags() {
    }

    /**
     * @param variantIds Maps the id of a base block or item to the id of its sky stone variant.
     */
    private static void addVariants(Map<Identifier, TagBuilder> builders, Map<Identifier, Identifier> variantIds) {
        for (var builder : builders.values()) {
            var entries = builder.build();
            var newEntries = new ArrayList<TagEntry>();
            for (var entry : entries) {
                if (entry.isTag()) {
                    continue;
                }
                var variantId = variantIds.get(entry.getId());
                if (variantId != null && entries.stream().noneMatch(e -> !e.isTag() && e.getId().equals(variantId))) {
                    newEntries.add(entry.isRequired() ? TagEntry.element(variantId)
                            : TagEntry.optionalElement(variantId));
                }
            }
            newEntries.forEach(builder::add);
        }
    }

    static void addBlockVariants(Map<Identifier, TagBuilder> builders) {
        var variantIds = new HashMap<Identifier, Identifier>();
        for (var variant : SkyStoneVariants.getVariants()) {
            if (variant.base().asItem() instanceof BlockItem base
                    && variant.skyStone().asItem() instanceof BlockItem skyStone) {
                variantIds.put(BuiltInRegistries.BLOCK.getKey(base.getBlock()),
                        BuiltInRegistries.BLOCK.getKey(skyStone.getBlock()));
            }
        }
        addVariants(builders, variantIds);
    }

    static void addItemVariants(Map<Identifier, TagBuilder> builders) {
        var variantIds = new HashMap<Identifier, Identifier>();
        for (var variant : SkyStoneVariants.getVariants()) {
            variantIds.put(BuiltInRegistries.ITEM.getKey(variant.base().asItem()),
                    BuiltInRegistries.ITEM.getKey(variant.skyStone().asItem()));
        }
        addVariants(builders, variantIds);
    }
}
