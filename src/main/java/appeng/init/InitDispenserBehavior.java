/*
 * This file is part of Applied Energistics 2.
 * Copyright (c) 2021, TeamAppliedEnergistics, All rights reserved.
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

package appeng.init;

import java.util.List;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.Registry;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

import appeng.core.AppEng;
import appeng.hooks.BlockToolDispenseItemBehavior;
import appeng.hooks.MatterCannonDispenseItemBehavior;
import appeng.hooks.TinyTNTDispenseItemBehavior;

/**
 * Registers custom dispenser behaviors for our items. Since 26.4, the behaviors are data-driven: the behavior types are
 * registered as codecs, the behavior lists are datapack registry entries, and items reference them via
 * {@link net.minecraft.world.item.Item.Properties#dispensed}.
 */
public final class InitDispenserBehavior {
    public static final ResourceKey<List<DispenseBehavior>> TINY_TNT = key("tiny_tnt");
    public static final ResourceKey<List<DispenseBehavior>> BLOCK_TOOL = key("block_tool");
    public static final ResourceKey<List<DispenseBehavior>> MATTER_CANNON = key("matter_cannon");

    private InitDispenserBehavior() {
    }

    public static void initTypes(Registry<MapCodec<? extends DispenseBehavior>> registry) {
        Registry.register(registry, AppEng.makeId("tiny_tnt"), TinyTNTDispenseItemBehavior.MAP_CODEC);
        Registry.register(registry, AppEng.makeId("block_tool"), BlockToolDispenseItemBehavior.MAP_CODEC);
        Registry.register(registry, AppEng.makeId("matter_cannon"), MatterCannonDispenseItemBehavior.MAP_CODEC);
    }

    public static void bootstrap(BootstrapContext<List<DispenseBehavior>> context) {
        context.register(TINY_TNT, List.of(TinyTNTDispenseItemBehavior.INSTANCE));
        context.register(BLOCK_TOOL, List.of(BlockToolDispenseItemBehavior.INSTANCE));
        context.register(MATTER_CANNON, List.of(MatterCannonDispenseItemBehavior.INSTANCE));
    }

    private static ResourceKey<List<DispenseBehavior>> key(String id) {
        return ResourceKey.create(Registries.DISPENSE_BEHAVIOR, AppEng.makeId(id));
    }
}
