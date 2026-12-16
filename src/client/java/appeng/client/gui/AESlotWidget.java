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

package appeng.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;

import appeng.menu.slot.ResizableSlot;

/**
 * Slot widget used by all {@link AEBaseScreen}s. It delegates rendering to
 * {@link AEBaseScreen#extractSlot(GuiGraphicsExtractor, AESlotWidget)} so screens can customize how slots are drawn,
 * and leaves tooltip handling to the screen, since our screens have custom tooltips for many slot types.
 */
public class AESlotWidget extends SlotWidget {
    public static final Identifier SLOT_HIGHLIGHT_BACK_SPRITE = SlotWidget.SLOT_HIGHLIGHT_BACK_SPRITE;
    public static final Identifier SLOT_HIGHLIGHT_FRONT_SPRITE = SlotWidget.SLOT_HIGHLIGHT_FRONT_SPRITE;

    private final AEBaseScreen<?> screen;

    public AESlotWidget(AEBaseScreen<?> screen, Slot slot, Minecraft minecraft, int containerWidth, int leftPos,
            int topPos) {
        super(slot, minecraft, containerWidth, leftPos, topPos, SlotWidget.defaultTooltip(minecraft));
        this.screen = screen;
        updatePosition(leftPos, topPos);
    }

    /**
     * Our screens move slots around after the widgets have been created (i.e. to hide them), so the widget position and
     * size needs to be synchronized with the underlying slot.
     */
    void updatePosition(int leftPos, int topPos) {
        var slot = slot();
        setPosition(slot.x + leftPos - 1, slot.y + topPos - 1);
        if (slot instanceof ResizableSlot resizableSlot) {
            setSize(resizableSlot.getWidth() + 2, resizableSlot.getHeight() + 2);
        } else {
            setSize(18, 18);
        }
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor graphics) {
        // AE2 screens draw slots relative to the screen origin
        graphics.pose().pushMatrix();
        graphics.pose().translate(screen.getGuiLeft(), screen.getGuiTop());
        try {
            screen.extractSlot(graphics, this);
        } finally {
            graphics.pose().popMatrix();
        }
    }

    @Override
    protected void extractSlotHighlight(GuiGraphicsExtractor graphics, Identifier highlightSprite) {
        extractSlotHighlight(graphics, highlightSprite, false);
    }

    public void extractSlotHighlight(GuiGraphicsExtractor graphics, Identifier highlightSprite,
            boolean relativeToScreen) {
        boolean keyboardFocused = this.isFocused() && this.minecraft.getLastInputType().isKeyboard();
        if (!keyboardFocused && !this.isHovered()) {
            return;
        }

        if (!this.slot().isHighlightable()) {
            return;
        }

        int x = slot().x;
        int y = slot().y;
        if (!relativeToScreen) {
            x += screen.getGuiLeft();
            y += screen.getGuiTop();
        }

        int w, h;
        if (slot() instanceof ResizableSlot resizableSlot) {
            w = resizableSlot.getWidth();
            h = resizableSlot.getHeight();
        } else {
            w = 16;
            h = 16;
        }

        if (highlightSprite == SLOT_HIGHLIGHT_BACK_SPRITE) {
            graphics.fillGradient(x, y, x + w, y + h, 0x669cd3ff, 0x669cd3ff);
        } else if (highlightSprite == SLOT_HIGHLIGHT_FRONT_SPRITE) {
            graphics.horizontalLine(x, x + w, y - 1, 0xFFdaffff);
            graphics.horizontalLine(x - 1, x + w, y + h, 0xFFdaffff);
            graphics.verticalLine(x - 1, y - 2, y + h, 0xFFdaffff);
            graphics.verticalLine(x + w, y - 2, y + h, 0xFFdaffff);
        }
    }

    /**
     * Renders the slot the same way vanilla would. Must be called with the pose being relative to the screen origin.
     */
    public void extractDefault(GuiGraphicsExtractor graphics) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(-screen.getGuiLeft(), -screen.getGuiTop());
        try {
            super.extractWidgetRenderState(graphics);
        } finally {
            graphics.pose().popMatrix();
        }
    }

    @Override
    protected void extractTooltipForNextRenderPass(GuiGraphicsExtractor graphics) {
        // Handled by AEBaseScreen
    }
}
