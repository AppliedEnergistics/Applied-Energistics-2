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

package appeng.client.gui.widgets;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.mojang.blaze3d.platform.InputConstants;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;

import appeng.client.Point;
import appeng.client.gui.style.Blitter;
import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.style.ScreenStyle;

/**
 * A modified version of the Minecraft text field. You can initialize it over the full element span. The mouse click
 * area is increased to the full element subtracted with the defined padding.
 * <p>
 * The rendering does pay attention to the size of the '_' caret.
 */
public class AETextField extends EditBox implements IResizableWidget, ITooltip {
    private static final Blitter BLITTER = Blitter.texture("guis/text_field.png", 128, 128);

    private static final int PADDING = 2;

    private final int fontPad;
    private final ScreenStyle style;
    private List<Component> tooltipMessage = Collections.emptyList();

    /**
     * Displayed with a muted text color when the text box is unfocused and has no content.
     */
    @Nullable
    private Component placeholder;

    /**
     * If set, the text color is taken from this palette color when the text field is drawn.
     */
    @Nullable
    private PaletteColor textColor;

    /**
     * Uses the values to instantiate a padded version of a text field. Pays attention to the '_' caret.
     *
     * @param fontRenderer renderer for the strings
     * @param xPos         absolute left position
     * @param yPos         absolute top position
     * @param width        absolute width
     * @param height       absolute height
     */
    public AETextField(ScreenStyle style, Font fontRenderer, int xPos, int yPos, int width,
            int height) {
        super(fontRenderer, xPos + PADDING, yPos + PADDING,
                width - 2 * PADDING - fontRenderer.width("_"), height - 2 * PADDING,
                Component.empty());

        this.style = style;
        this.fontPad = fontRenderer.width("_");
        setTextColor(PaletteColor.TEXTFIELD_TEXT);
    }

    /**
     * Uses a color from the palette as the text color, which follows the active UI theme.
     */
    public void setTextColor(PaletteColor textColor) {
        this.textColor = textColor;
    }

    /**
     * Uses a fixed text color, regardless of the active UI theme.
     */
    @Override
    public void setTextColor(int textColor) {
        this.textColor = null;
        super.setTextColor(textColor);
    }

    // Extend the clickable area by the padding so we don't have a mouse deadzone that is still visually within
    // the background we render.
    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        var bounds = getVisualBounds();
        return mouseX >= bounds.left && mouseX < bounds.right
                && mouseY >= bounds.top && mouseY < bounds.bottom;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // This hack is used to allow the standard mouse-click logic to recognize our clicks
        // that are on the padding, but not really inside the edit box.
        if (isMouseOver(event.x(), event.y())) {
            var mouseX = Math.clamp(event.x(), getX(), getX() + width - 1);
            var mouseY = Math.clamp(event.y(), getY(), getY() + height - 1);
            event = new MouseButtonEvent(mouseX, mouseY, event.buttonInfo());
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (super.keyPressed(event)) {
            return true;
        }

        // Swallow all key presses except for focus escape when we're focused to prevent "e" from
        // closing the window instead of typing into the text field
        return isFocused() && canConsumeInput() && event.key() != InputConstants.KEY_TAB
                && event.key() != InputConstants.KEY_ESCAPE;
    }

    @Override
    public void move(Point pos) {
        super.setX(pos.getX() + PADDING);
        setY(pos.getY() + PADDING);
    }

    @Override
    public void resize(int width, int height) {
        super.setWidth(width - 2 * PADDING - fontPad);
        this.height = height - 2 * PADDING;
    }

    public void selectAll() {
        this.moveCursorTo(0, false);
        this.setHighlightPos(this.getMaxLength());
    }

    @Override
    public void extractWidgetRenderState(GuiGraphicsExtractor guiGraphics) {
        int mouseX = guiGraphics.mouseX();
        int mouseY = guiGraphics.mouseY();
        float partial = guiGraphics.partialTicks();
        if (this.isVisible()) {
            var yOffset = 0;
            if (!this.isEditable()) {
                yOffset = 12;
            } else if (isFocused()) {
                yOffset = 24;
            }

            var bounds = getVisualBounds();

            BLITTER.src(0, yOffset, 1, 12)
                    .dest(bounds.left, bounds.top)
                    .blit(guiGraphics);
            var backgroundWidth = Math.min(126, bounds.right - bounds.left - 2);
            BLITTER.src(1, yOffset, backgroundWidth, 12)
                    .dest(bounds.left + 1, bounds.top)
                    .blit(guiGraphics);
            BLITTER.src(127, yOffset, 1, 12)
                    .dest(bounds.right - 1, bounds.top)
                    .blit(guiGraphics);

            if (textColor != null) {
                super.setTextColor(ARGB.opaque(style.getColor(textColor).toARGB()));
            }
            super.extractWidgetRenderState(guiGraphics);

            // Render a placeholder value if the text field isn't focused and is empty
            if (placeholder != null && !isFocused() && getValue().isEmpty()) {
                var font = Minecraft.getInstance().font;
                guiGraphics.text(font, placeholder, getX(), getY(),
                        style.getColor(PaletteColor.TEXTFIELD_PLACEHOLDER).toARGB(), false);
            }
        }
    }

    @Override
    public Rect2i getTooltipArea() {
        return new Rect2i(
                getX() - PADDING,
                getY() - PADDING,
                width + 2 * PADDING + fontPad,
                height + 2 * PADDING);
    }

    @Override
    public boolean isTooltipAreaVisible() {
        return visible;
    }

    @NotNull
    @Override
    public List<Component> getTooltipMessage() {
        return tooltipMessage;
    }

    public void setTooltipMessage(List<Component> tooltipMessage) {
        this.tooltipMessage = Objects.requireNonNull(tooltipMessage);
    }

    private VisualBounds getVisualBounds() {
        // Render background
        int left = getX() - PADDING;
        int top = getY() - PADDING;
        int right = left + width + 2 * PADDING + fontPad;
        return new VisualBounds(
                left,
                top,
                right,
                top + height + 2 * PADDING);
    }

    public void setPlaceholder(Component placeholder) {
        this.placeholder = placeholder;
    }

    public Component getPlaceholder() {
        return placeholder;
    }

    private record VisualBounds(int left, int top, int right, int bottom) {
    }
}
