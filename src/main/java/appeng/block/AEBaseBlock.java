/*
 * This file is part of Applied Energistics 2.
 * Copyright (c) 2013 - 2015, AlgorithmX2, All rights reserved.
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

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;

import appeng.api.orientation.IOrientableBlock;
import appeng.api.orientation.IOrientationStrategy;
import appeng.api.orientation.OrientationStrategies;
import appeng.core.definitions.SkyStoneVariants;
import appeng.helpers.SkyStoneVariantConversion;
import appeng.hooks.WrenchHook;

public abstract class AEBaseBlock extends Block implements IOrientableBlock {

    /**
     * Map color used by the sky stone styled variants of blocks.
     */
    public static final MapColor SKY_STONE_MAP_COLOR = MapColor.COLOR_BLACK;

    private boolean skyStoneVariant;

    protected AEBaseBlock(Properties props) {
        super(props);
    }

    /**
     * Marks this block as the sky stone styled variant of another block. See {@link SkyStoneVariants}.
     */
    public final void setSkyStoneVariant() {
        this.skyStoneVariant = true;
    }

    public final boolean isSkyStoneVariant() {
        return skyStoneVariant;
    }

    /**
     * @return True if the given block state belongs to the sky stone styled variant of a block.
     */
    public static boolean isSkyStoneVariant(BlockState state) {
        return state.getBlock() instanceof AEBaseBlock block && block.skyStoneVariant;
    }

    @Override
    public MapColor getMapColor(BlockState state, BlockGetter level, BlockPos pos, MapColor defaultColor) {
        return skyStoneVariant ? SKY_STONE_MAP_COLOR : defaultColor;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack heldItem, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (SkyStoneVariantConversion.tryConvertBlock(heldItem, state, level, pos, player)) {
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(heldItem, state, level, pos, player, hand, hit);
    }

    @Override
    public IOrientationStrategy getOrientationStrategy() {
        return OrientationStrategies.none();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        for (var property : getOrientationStrategy().getProperties()) {
            builder.add(property);
        }
    }

    /**
     * Utility function to create block properties with some sensible defaults for AE blocks.
     */
    public static Properties defaultProps(Properties p, MapColor mapColor, ResourceKey<BlockSoundSet> soundType) {
        return p
                // These values previously were encoded in AEBaseBlock
                .strength(2.2f, 11.f)
                .mapColor(mapColor)
                .sound(soundType);
    }

    public static Properties stoneProps(Properties p) {
        return defaultProps(p, MapColor.STONE, BlockSoundSets.STONE).forceSolidOn();
    }

    public static Properties metalProps(Properties p) {
        return defaultProps(p, MapColor.METAL, BlockSoundSets.METAL).forceSolidOn();
    }

    public static Properties glassProps(Properties p) {
        return defaultProps(p, MapColor.NONE, BlockSoundSets.GLASS);
    }

    public static Properties fixtureProps(Properties p) {
        return defaultProps(p, MapColor.METAL, BlockSoundSets.GLASS)
                .noCollision()
                .noOcclusion()
                .pushReaction(PushReaction.POPPED);
    }

    public void addToMainCreativeTab(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        output.accept(this);
    }

    @Override
    public String toString() {
        String regName = this.getRegistryName() != null ? this.getRegistryName().getPath() : "unregistered";
        return this.getClass().getSimpleName() + "[" + regName + "]";
    }

    @Nullable
    public Identifier getRegistryName() {
        var id = BuiltInRegistries.BLOCK.getKey(this);
        return id != BuiltInRegistries.BLOCK.getDefaultKey() ? id : null;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = this.defaultBlockState();
        return getOrientationStrategy().getStateForPlacement(state, context);
    }

    @Override
    public void spawnDestroyByEntityParticles(Level level, @Nullable Entity entity, BlockPos pos, BlockState state) {
        // Suppress break particles & sound when being disassembled by a wrench
        if (!WrenchHook.isDisassembling()) {
            super.spawnDestroyByEntityParticles(level, entity, pos, state);
        }
    }

    public void appendHoverText(ItemStack stack, Item.TooltipContext context, Consumer<Component> tooltip,
            TooltipFlag flag) {
    }
}
