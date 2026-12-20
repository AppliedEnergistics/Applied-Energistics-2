package appeng.core.definitions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/**
 * Tracks which blocks and parts have a sky stone styled variant. The variants are separate items, but behave exactly
 * like their base item. Players convert between the two using sky stone dust (to the sky stone variant) and certus
 * quartz dust (back to the base variant).
 */
public final class SkyStoneVariants {
    /**
     * Prefix of the id and english name of sky stone variants.
     */
    public static final String ID_PREFIX = "sky_stone_";
    public static final String ENGLISH_NAME_PREFIX = "Sky Stone ";

    private static final List<Variant> VARIANTS = new ArrayList<>();
    private static final Map<BlockDefinition<?>, BlockDefinition<?>> BLOCK_VARIANTS = new IdentityHashMap<>();

    @Nullable
    private static volatile Map<Item, Item> toSkyStone;
    @Nullable
    private static volatile Map<Item, Item> toBase;

    private SkyStoneVariants() {
    }

    /**
     * @param base     The regular variant of the block or part.
     * @param skyStone The sky stone styled variant.
     */
    public record Variant(ItemLike base, ItemLike skyStone) {
    }

    static synchronized void register(ItemLike base, ItemLike skyStone) {
        if (toSkyStone != null) {
            throw new IllegalStateException("Sky stone variants have already been resolved");
        }
        VARIANTS.add(new Variant(base, skyStone));
        if (base instanceof BlockDefinition<?> baseBlock && skyStone instanceof BlockDefinition<?> skyStoneBlock) {
            BLOCK_VARIANTS.put(baseBlock, skyStoneBlock);
        }
    }

    public static List<Variant> getVariants() {
        return Collections.unmodifiableList(VARIANTS);
    }

    /**
     * Gets the sky stone variant of a block definition. Unlike the other methods, this can be used during registration.
     */
    @Nullable
    public static synchronized BlockDefinition<?> getSkyStoneBlock(BlockDefinition<?> base) {
        return BLOCK_VARIANTS.get(base);
    }

    /**
     * @return The base variant of the given item if it is a sky stone variant, otherwise the item itself.
     */
    public static Item getBase(ItemLike item) {
        var asItem = item.asItem();
        return getToBase().getOrDefault(asItem, asItem);
    }

    /**
     * @return The sky stone variant of the given base item, or null if it has none.
     */
    @Nullable
    public static Item getSkyStoneVariant(ItemLike item) {
        return getToSkyStone().get(item.asItem());
    }

    /**
     * @return The base variant of the given sky stone item, or null if it is not a sky stone variant.
     */
    @Nullable
    public static Item getBaseVariant(ItemLike item) {
        return getToBase().get(item.asItem());
    }

    public static boolean isSkyStoneVariant(ItemLike item) {
        return getToBase().containsKey(item.asItem());
    }

    /**
     * Gets the variant of an item that has the same style as another item. This is used when one block or part is
     * changed into a different kind of block or part (i.e. attuning a P2P tunnel), to keep its style.
     *
     * @param item       The item to get the variant of.
     * @param styleOwner The item whose style should be used.
     * @return The sky stone variant of item if styleOwner is a sky stone variant and item has one. Otherwise the base
     *         variant of item.
     */
    public static Item withStyleOf(ItemLike item, ItemLike styleOwner) {
        var base = getBase(item);
        if (isSkyStoneVariant(styleOwner)) {
            var skyStone = getSkyStoneVariant(base);
            if (skyStone != null) {
                return skyStone;
            }
        }
        return base;
    }

    /**
     * @return True if the two blocks or items are the regular and sky stone variant of the same block or item.
     */
    public static boolean areStyleVariants(ItemLike a, ItemLike b) {
        var itemA = a.asItem();
        var itemB = b.asItem();
        return itemA != itemB && getBase(itemA) == getBase(itemB);
    }

    /**
     * Same as {@link #withStyleOf(ItemLike, ItemLike)}, but for blocks.
     */
    public static Block blockWithStyleOf(Block block, Block styleOwner) {
        return withStyleOf(block, styleOwner) instanceof BlockItem blockItem ? blockItem.getBlock() : block;
    }

    /**
     * @return The base variant of the given block if it is a sky stone variant, otherwise the block itself.
     */
    public static Block getBaseBlock(Block block) {
        return getBase(block) instanceof BlockItem blockItem ? blockItem.getBlock() : block;
    }

    private static Map<Item, Item> getToSkyStone() {
        var result = toSkyStone;
        if (result == null) {
            resolve();
            result = toSkyStone;
        }
        return result;
    }

    private static Map<Item, Item> getToBase() {
        var result = toBase;
        if (result == null) {
            resolve();
            result = toBase;
        }
        return result;
    }

    private static synchronized void resolve() {
        if (toSkyStone != null) {
            return;
        }
        var forward = new IdentityHashMap<Item, Item>(VARIANTS.size());
        var backward = new IdentityHashMap<Item, Item>(VARIANTS.size());
        for (var variant : VARIANTS) {
            forward.put(variant.base().asItem(), variant.skyStone().asItem());
            backward.put(variant.skyStone().asItem(), variant.base().asItem());
        }
        toBase = backward;
        toSkyStone = forward;
    }
}
