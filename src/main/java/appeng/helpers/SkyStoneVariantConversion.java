package appeng.helpers;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

import appeng.api.parts.IPartItem;
import appeng.api.util.DimensionalBlockPos;
import appeng.blockentity.AEBaseBlockEntity;
import appeng.core.ConventionTags;
import appeng.core.definitions.SkyStoneVariants;
import appeng.parts.AEBasePart;
import appeng.util.Platform;

/**
 * Converts placed blocks and parts between their base and sky stone variant, keeping all of their data. Using sky stone
 * dust on a block or part converts it to its sky stone variant, and using certus quartz dust converts it back.
 */
public final class SkyStoneVariantConversion {
    private SkyStoneVariantConversion() {
    }

    /**
     * @return The item that the given placed item should be converted to when using the held item on it, or null if the
     *         held item doesn't convert it.
     */
    @Nullable
    public static Item getConversionTarget(Item placedItem, ItemStack heldItem) {
        if (heldItem.is(ConventionTags.SKY_STONE_DUST)) {
            return SkyStoneVariants.getSkyStoneVariant(placedItem);
        } else if (heldItem.is(ConventionTags.CERTUS_QUARTZ_DUST)) {
            return SkyStoneVariants.getBaseVariant(placedItem);
        }
        return null;
    }

    /**
     * Tries converting a placed block using the held item.
     *
     * @return True if the held item converts the block. The conversion itself only happens on the server.
     */
    public static boolean tryConvertBlock(ItemStack heldItem, BlockState state, Level level, BlockPos pos,
            Player player) {
        var target = getConversionTarget(state.getBlock().asItem(), heldItem);
        if (!(target instanceof BlockItem targetBlockItem)) {
            return false;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return true;
        }

        if (!Platform.hasPermissions(new DimensionalBlockPos(level, pos), player)) {
            return false;
        }

        convertBlock(serverLevel, pos, state, targetBlockItem.getBlock());
        heldItem.consume(1, player);
        playConversionSound(level, pos);
        return true;
    }

    private static void convertBlock(ServerLevel level, BlockPos pos, BlockState state, Block targetBlock) {
        var registries = level.registryAccess();

        // Save the block entity data and clear its content, so the old block entity doesn't drop it when it is removed
        var blockEntity = level.getBlockEntity(pos);
        var data = blockEntity != null ? blockEntity.saveWithoutMetadata(registries) : null;
        if (blockEntity instanceof AEBaseBlockEntity aeBlockEntity) {
            aeBlockEntity.clearContent();
        }

        level.setBlock(pos, targetBlock.withPropertiesOf(state), Block.UPDATE_ALL);

        var newBlockEntity = level.getBlockEntity(pos);
        if (data != null && newBlockEntity != null) {
            newBlockEntity.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, registries, data));
            newBlockEntity.setChanged();
            if (newBlockEntity instanceof AEBaseBlockEntity aeBlockEntity) {
                aeBlockEntity.markForUpdate();
            }
        }
    }

    /**
     * Tries converting a placed part using the held item.
     *
     * @return True if the held item converts the part. The conversion itself only happens on the server.
     */
    public static boolean tryConvertPart(AEBasePart part, ItemStack heldItem, Player player) {
        var target = getConversionTarget(part.getPartItem().asItem(), heldItem);
        if (!(target instanceof IPartItem<?> targetPartItem)) {
            return false;
        }

        var host = part.getHost();
        var level = host.getBlockEntity().getLevel();
        if (!(level instanceof ServerLevel)) {
            return true;
        }

        var pos = host.getBlockEntity().getBlockPos();
        if (!Platform.hasPermissions(new DimensionalBlockPos(level, pos), player)) {
            return false;
        }

        var side = part.getSide();
        var registries = level.registryAccess();
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        part.writeToNBT(output);
        var data = output.buildResult();

        // Use no owner, the original owner is restored from the saved data
        var newPart = host.replacePart(targetPartItem, side, null, null);
        if (newPart == null) {
            return false;
        }
        newPart.readFromNBT(TagValueInput.create(ProblemReporter.DISCARDING, registries, data));
        host.markForUpdate();
        host.markForSave();

        heldItem.consume(1, player);
        playConversionSound(level, pos);
        return true;
    }

    private static void playConversionSound(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
    }
}
