/*
 * This file is part of Applied Energistics 2.
 * Copyright (c) 2026, TeamAppliedEnergistics, All rights reserved.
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

package appeng.client.gui.style;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.gui.GuiMetadataSection;
import net.minecraft.client.resources.metadata.gui.GuiSpriteScaling;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;

/**
 * Draws sprites from the GUI sprite atlas using Vanilla GUI rendering, after resolving them for the current UI
 * {@link Theme}.
 */
public final class GuiSprites {
    private GuiSprites() {
    }

    /**
     * Gets the atlas sprite that is drawn for the given GUI sprite with the current UI theme.
     */
    public static TextureAtlasSprite getAtlasSprite(Identifier sprite) {
        var atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.GUI);
        return atlas.getSprite(Theme.resolveGuiSprite(sprite));
    }

    /**
     * Gets how the given GUI sprite scales (stretch, tile or nine-slice), as defined by its metadata.
     */
    public static GuiSpriteScaling getScaling(Identifier sprite) {
        return getAtlasSprite(sprite).contents().getAdditionalMetadata(GuiMetadataSection.TYPE)
                .orElse(GuiMetadataSection.DEFAULT)
                .scaling();
    }

    /**
     * The logical width of a GUI sprite. For nine-slice and tiled sprites, this is the width given in its metadata,
     * otherwise it is the actual width of the sprite.
     */
    public static int getWidth(Identifier sprite) {
        var atlasSprite = getAtlasSprite(sprite);
        return switch (getScaling(sprite)) {
            case GuiSpriteScaling.Tile tile -> tile.width();
            case GuiSpriteScaling.NineSlice nineSlice -> nineSlice.width();
            default -> atlasSprite.contents().width();
        };
    }

    /**
     * The logical height of a GUI sprite. See {@link #getWidth}.
     */
    public static int getHeight(Identifier sprite) {
        var atlasSprite = getAtlasSprite(sprite);
        return switch (getScaling(sprite)) {
            case GuiSpriteScaling.Tile tile -> tile.height();
            case GuiSpriteScaling.NineSlice nineSlice -> nineSlice.height();
            default -> atlasSprite.contents().height();
        };
    }

    /**
     * Draws a GUI sprite at its natural size.
     */
    public static void blit(GuiGraphicsExtractor guiGraphics, Identifier sprite, int x, int y, int color) {
        blit(guiGraphics, sprite, x, y, getWidth(sprite), getHeight(sprite), color);
    }

    /**
     * Draws a GUI sprite at the given size, using its scaling metadata (stretch, tile or nine-slice).
     */
    public static void blit(GuiGraphicsExtractor guiGraphics, Identifier sprite, int x, int y, int width, int height,
            int color) {
        if (width > 0 && height > 0) {
            guiGraphics.blitSprite(GuiPipeline.TEXTURED, Theme.resolveGuiSprite(sprite), x, y, width, height, color);
        }
    }

    /**
     * Draws a part of a GUI sprite without scaling it. The part is given in the logical coordinate space of the sprite
     * (see {@link #getWidth}).
     */
    public static void blitRegion(GuiGraphicsExtractor guiGraphics, Identifier sprite, int srcX, int srcY, int width,
            int height, int x, int y, int color) {
        if (width > 0 && height > 0) {
            guiGraphics.blitSprite(GuiPipeline.TEXTURED, Theme.resolveGuiSprite(sprite),
                    getWidth(sprite), getHeight(sprite), srcX, srcY, x, y, width, height, color);
        }
    }
}
