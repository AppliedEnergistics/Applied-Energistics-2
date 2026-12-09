/*
 * This file is part of Applied Energistics 2.
 * Copyright (c) 2013 - 2014, AlgorithmX2, All rights reserved.
 *
 * Applied Energistics 2 is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Applied Energistics 2 is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Applied Energistics 2.  If not, see <http://www.gnu.org/licenses/lgpl>.
 */

package appeng.block;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;

import appeng.api.ids.AEComponents;
import appeng.api.implementations.items.IMemoryCard;
import appeng.api.implementations.items.MemoryCardMessages;
import appeng.block.networking.CableBusBlock;
import appeng.blockentity.AEBaseBlockEntity;
import appeng.blockentity.AEBaseInvBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEParts;
import appeng.items.tools.MemoryCardItem;
import appeng.util.InteractionUtil;
import appeng.util.SettingsFrom;

/**
 * Base class for blocks that have a {@link BlockEntity}.
 *
 * @param <T> The type of {@link BlockEntity} or this block.
 */
public abstract class AEBaseEntityBlock<T extends AEBaseBlockEntity> extends AEBaseBlock implements EntityBlock {

    private Class<T> blockEntityClass;

    private BlockEntityType<T> blockEntityType;

    @Nullable
    private BlockEntityTicker<T> serverTicker;

    @Nullable
    private BlockEntityTicker<T> clientTicker;

    public AEBaseEntityBlock(Properties props) {
        super(props);
    }

    // TODO : Was this change needed?
    public void setBlockEntity(Class<T> blockEntityClass,
            BlockEntityType<T> blockEntityType,
            BlockEntityTicker<T> clientTicker,
            BlockEntityTicker<T> serverTicker) {
        this.blockEntityClass = blockEntityClass;
        this.blockEntityType = blockEntityType;
        this.serverTicker = serverTicker;
        this.clientTicker = clientTicker;
    }

    @Nullable
    public T getBlockEntity(BlockGetter level, int x, int y, int z) {
        return this.getBlockEntity(level, new BlockPos(x, y, z));
    }

    @Nullable
    public T getBlockEntity(BlockGetter level, BlockPos pos) {
        final BlockEntity te = level.getBlockEntity(pos);
        // FIXME: This gets called as part of building the block state cache
        if (this.blockEntityClass != null && this.blockEntityClass.isInstance(te)) {
            return this.blockEntityClass.cast(te);
        }

        return null;
    }

    public BlockEntityType<T> getBlockEntityType() {
        return blockEntityType;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return blockEntityType.create(pos, state);
    }

    @SuppressWarnings("unchecked")
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState blockState,
            BlockEntityType<T> type) {
        return (BlockEntityTicker<T>) (level.isClientSide() ? clientTicker : serverTicker);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return AEBaseInvBlockEntity.class.isAssignableFrom(blockEntityClass);
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction side) {
        var te = this.getBlockEntity(level, pos);
        if (te instanceof AEBaseInvBlockEntity invBlockEntity) {
            if (!invBlockEntity.getInternalInventory().isEmpty()) {
                return invBlockEntity.getInternalInventory().getRedstoneSignal();
            }
        }
        return 0;
    }

    @Override
    public boolean triggerEvent(BlockState state, Level level, BlockPos pos, int eventID,
            int eventParam) {
        super.triggerEvent(state, level, pos, eventID, eventParam);
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity != null ? blockEntity.triggerEvent(eventID, eventParam) : false;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
            ItemStack is) {
        // Inherit the item stack's display name, but only if it's a user defined string rather than a translation
        // component, since our custom naming cannot handle untranslated I18N strings and we would translate it using
        // the server's locale :-(
        var blockEntity = this.getBlockEntity(level, pos);

        if (blockEntity == null) {
            return;
        }

        if (blockEntity instanceof IOwnerAwareBlockEntity ownerAware && placer instanceof Player player) {
            ownerAware.setOwner(player);
        }

        var hoverName = is.getHoverName();
        if (hoverName.getContents() instanceof PlainTextContents text) {
            blockEntity.setName(text.text());
        }

        Player player = null;
        if (placer instanceof Player) {
            player = (Player) placer;
        }
        blockEntity.importSettings(SettingsFrom.DISMANTLE_ITEM, is.getComponents(), player);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack heldItem, BlockState state, Level level, BlockPos pos,
            Player player,
            InteractionHand hand, BlockHitResult hit) {
        if (heldItem.getItem() instanceof IMemoryCard memoryCard && !(this instanceof CableBusBlock)) {
            final AEBaseBlockEntity blockEntity = this.getBlockEntity(level, pos);

            if (blockEntity == null) {
                return InteractionResult.FAIL;
            }

            if (InteractionUtil.isInAlternateUseMode(player)) {
                var builder = DataComponentMap.builder();
                blockEntity.exportSettings(SettingsFrom.MEMORY_CARD, builder, player);
                var settings = builder.build();
                if (!settings.isEmpty()) {
                    MemoryCardItem.clearCard(heldItem);
                    heldItem.applyComponents(settings);
                    memoryCard.notifyUser(player, MemoryCardMessages.SETTINGS_SAVED);
                }
            } else {
                var savedName = heldItem.get(AEComponents.EXPORTED_SETTINGS_SOURCE);

                // Blocks and cable-mounted parts share the same soul, but export under different
                // item names (e.g. pattern providers), so accept the cable form's name as well.
                boolean sourceMatches = this.getName().equals(savedName)
                        || (this == AEBlocks.PATTERN_PROVIDER.block()
                                && AEParts.PATTERN_PROVIDER.asItem().getDefaultInstance().getItemName()
                                        .equals(savedName))
                        || (this == AEBlocks.INTERFACE.block()
                                && AEParts.INTERFACE.asItem().getDefaultInstance().getItemName()
                                        .equals(savedName));

                if (sourceMatches) {
                    blockEntity.importSettings(SettingsFrom.MEMORY_CARD, heldItem.getComponents(), player);
                    memoryCard.notifyUser(player, MemoryCardMessages.SETTINGS_LOADED);
                } else {
                    MemoryCardItem.importGenericSettingsAndNotify(blockEntity, heldItem.getComponents(), player);
                }
            }

            return InteractionResult.SUCCESS;
        }

        return super.useItemOn(heldItem, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    /**
     * Returns the BlockState based on the given BlockState while considering the state of the given block entity.
     * <p>
     * If the given block entity is not of the right type for this block, the state is returned unchanged, this is also
     * the case if the given block state does not belong to this block.
     */
    public final BlockState getBlockEntityBlockState(BlockState current, BlockEntity te) {
        if (current.getBlock() != this || !blockEntityClass.isInstance(te)) {
            return current;
        }

        return updateBlockStateFromBlockEntity(current, blockEntityClass.cast(te));
    }

    /**
     * Reimplement this in subclasses to allow block entities to update the state of their block when their own state
     * changes.
     * <p>
     * It is guaranteed that be is not-null and the block of the given block state is this exact block instance.
     */
    protected BlockState updateBlockStateFromBlockEntity(BlockState currentState, T be) {
        return currentState;
    }

    /**
     * Exports settings of the block entity when it is broken.
     */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        var drops = super.getDrops(state, builder);
        for (var drop : drops) {
            if (drop.getItem() instanceof BlockItem blockItem && blockItem.getBlock() == this) {
                builder = builder.withParameter(LootContextParams.BLOCK_STATE, state);
                var be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
                if (be instanceof AEBaseBlockEntity aeBaseBlockEntity) {
                    var looter = builder.getOptionalParameter(LootContextParams.THIS_ENTITY);
                    Player player = null;
                    if (looter instanceof Player) {
                        player = (Player) looter;
                    }

                    var settings = aeBaseBlockEntity.exportSettings(SettingsFrom.DISMANTLE_ITEM, player);
                    drop.applyComponents(settings);
                }
                // Export settings at most for one item
                break;
            }
        }
        return drops;
    }
}
