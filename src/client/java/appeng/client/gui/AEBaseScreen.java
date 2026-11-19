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

package appeng.client.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import com.google.common.base.Stopwatch;
import com.mojang.blaze3d.platform.InputConstants;

import org.jetbrains.annotations.MustBeInvokedByOverriders;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ComponentRenderUtils;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import guideme.GuidesCommon;
import guideme.PageAnchor;
import guideme.color.SymbolicColor;
import guideme.compiler.IdUtils;
import guideme.document.DefaultStyles;
import guideme.indices.ItemIndex;
import guideme.style.ResolvedTextStyle;
import guideme.style.TextStyle;

import appeng.api.behaviors.ContainerItemStrategies;
import appeng.api.behaviors.EmptyingAction;
import appeng.api.implementations.menuobjects.ItemMenuHost;
import appeng.api.parts.IPart;
import appeng.api.stacks.GenericStack;
import appeng.client.AppEngClient;
import appeng.client.Point;
import appeng.client.gui.layout.SlotGridLayout;
import appeng.client.gui.style.Blitter;
import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.style.SlotBackgroundRenderer;
import appeng.client.gui.style.SlotPosition;
import appeng.client.gui.style.SpriteRenderer;
import appeng.client.gui.style.Text;
import appeng.client.gui.style.TextAlignment;
import appeng.client.gui.widgets.ITickingWidget;
import appeng.client.gui.widgets.ITooltip;
import appeng.client.gui.widgets.OpenGuideButton;
import appeng.client.gui.widgets.PanelBlitter;
import appeng.client.gui.widgets.VerticalButtonBar;
import appeng.core.AEConfig;
import appeng.core.AELog;
import appeng.core.AppEng;
import appeng.core.localization.ButtonToolTips;
import appeng.core.localization.Tooltips;
import appeng.core.network.ServerboundPacket;
import appeng.core.network.serverbound.InventoryActionPacket;
import appeng.core.network.serverbound.SwapSlotsPacket;
import appeng.helpers.InventoryAction;
import appeng.items.tools.GuideItem;
import appeng.menu.AEBaseMenu;
import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;
import appeng.menu.slot.AppEngSlot;
import appeng.menu.slot.CraftingTermSlot;
import appeng.menu.slot.DisabledSlot;
import appeng.menu.slot.FakeSlot;
import appeng.menu.slot.IOptionalSlot;
import appeng.menu.slot.ResizableSlot;
import appeng.util.ConfigMenuInventory;

public abstract class AEBaseScreen<T extends AEBaseMenu> extends AbstractContainerScreen<T> {
    private static final Logger LOG = LoggerFactory.getLogger(AEBaseScreen.class);

    private static final Point HIDDEN_SLOT_POS = new Point(-9999, -9999);

    /**
     * Commonly used id for text that is used to show the dialog title.
     */
    public static final String TEXT_ID_DIALOG_TITLE = "dialog_title";

    protected static final ResolvedTextStyle ERROR_TEXT_STYLE = TextStyle.builder()
            .color(SymbolicColor.ERROR_TEXT)
            .font(FontDescription.DEFAULT)
            .dropShadow(true)
            .build()
            .mergeWith(DefaultStyles.BASE_STYLE);

    private final VerticalButtonBar verticalToolbar;
    private final OpenGuideButton helpButton;

    // drag y
    private final Set<Slot> drag_click = new HashSet<>();
    private boolean disableShiftClick = false;
    private Stopwatch dbl_clickTimer = Stopwatch.createStarted();
    private ItemStack dbl_whichItem = ItemStack.EMPTY;
    private Slot bl_clicked;
    private boolean handlingRightClick;
    private final Map<String, TextOverride> textOverrides = new HashMap<>();
    private final Set<SlotSemantic> hiddenSlots = new HashSet<>();
    protected final WidgetContainer widgets;
    protected final ScreenStyle style;
    protected final AEConfig config = AEConfig.instance();
    /**
     * The positions of all slots when a subscreen is opened.
     */
    private final List<SavedSlotInfo> savedSlotInfos = new ArrayList<>();
    /**
     * The widgets created for each of the menus slots.
     */
    private final Map<Slot, AESlotWidget> slotWidgets = new IdentityHashMap<>();

    public AEBaseScreen(T menu, Inventory playerInventory, Component title, ScreenStyle style) {
        super(menu, playerInventory, title);

        this.style = Objects.requireNonNull(style, "style");
        this.widgets = new WidgetContainer(style);
        this.verticalToolbar = new VerticalButtonBar();
//        this.widgets.add("verticalToolbar", this.verticalToolbar = new VerticalButtonBar());

        // TODO (RID): Added a check if a Screen should have the Vertical Tool Bar. This was added to avoid rendering
        // the bar from the SkyChestScreen.
        if (shouldAddToolbar()) {
            this.widgets.add("verticalToolbar", this.verticalToolbar);
        }

        // Add a help-button to the vertical button bar
        this.helpButton = addToLeftToolbar(new OpenGuideButton(btn -> openHelp()));

        if (style.getGeneratedBackground() != null) {
            this.imageWidth = style.getGeneratedBackground().getWidth();
            this.imageHeight = style.getGeneratedBackground().getHeight();
        } else if (style.getBackground() != null) {
            this.imageWidth = style.getBackground().getSrcWidth();
            this.imageHeight = style.getBackground().getSrcHeight();
        }
    }

    @Override
    @MustBeInvokedByOverriders
    protected void init() {
        super.init();
        positionSlots();
        updateSlotWidgetPositions();

        widgets.populateScreen(this::addRenderableWidget, getBounds(true), this);
    }

    @Override
    protected void updateSlotWidgets() {
        slotWidgets.clear();
        var widgetList = new ArrayList<SlotWidget>(menu.slots.size());
        for (var slot : menu.slots) {
            var widget = new AESlotWidget(this, slot, minecraft, imageWidth, leftPos, topPos);
            slotWidgets.put(slot, widget);
            widgetList.add(widget);
        }
        setSlotWidgets(widgetList);
    }

    /**
     * Our slots are moved after the slot widgets have been created, so we need to keep them in sync. Vanilla only
     * computes the bounds of {@link SlotGroup}s when they're created, which happens before we position our slots, so
     * they need to be updated as well.
     */
    private void updateSlotWidgetPositions() {
        for (var widget : slotWidgets.values()) {
            widget.updatePosition(leftPos, topPos);
        }
        for (var child : children()) {
            if (child instanceof SlotGroup slotGroup) {
                // Re-applies the slot widget x positions (same as ours) and recomputes the group bounds
                slotGroup.updateX(leftPos);
            }
        }
    }

    /**
     * @return The widget representing the given slot in this screen, or null.
     */
    @Nullable
    protected final AESlotWidget getSlotWidget(@Nullable Slot slot) {
        return slot != null ? slotWidgets.get(slot) : null;
    }

    protected boolean shouldAddToolbar() {
        return true; // Default behavior is to add the toolbar
    }

    private void positionSlots() {
        for (var entry : style.getSlots().entrySet()) {
            var semantic = SlotSemantics.getOrThrow(entry.getKey());

            // Do not position slots that are hidden
            if (hiddenSlots.contains(semantic)) {
                continue;
            }

            repositionSlots(semantic);
        }
    }

    private Point getSlotPosition(SlotPosition position, int semanticIndex) {
        Point pos = position.resolve(getBounds(false));

        SlotGridLayout grid = position.getGrid();
        if (grid != null) {
            pos = grid.getPosition(pos.getX(), pos.getY(), semanticIndex);
        }
        return pos;
    }

    public final void repositionSlots(SlotSemantic semantic) {
        var position = style.getSlots().get(semantic.id());

        if (position.isHidden()) {
            menu.hideSlot(semantic.id());
            setSlotsHidden(semantic, true);
            return;
        }

        var hidden = hiddenSlots.contains(semantic);
        var slots = menu.getSlots(semantic);
        for (int i = 0; i < slots.size(); i++) {
            Slot slot = slots.get(i);

            // Slots that are part of this screen's layout are visible, even if a previous screen hid them
            if (slot instanceof AppEngSlot appEngSlot) {
                appEngSlot.setHidden(hidden);
            }

            // Special case for slots with overridable width/height, which use widget styles instead of
            // semantic based slot positioning
            if (slot instanceof ResizableSlot resizableSlot) {
                var widgetStyle = style.getWidget(resizableSlot.getStyleId());
                var pos = widgetStyle.resolve(getBounds(false));
                slot.x = pos.getX();
                slot.y = pos.getY();
                resizableSlot.setWidth(widgetStyle.getWidth());
                resizableSlot.setHeight(widgetStyle.getHeight());
            } else {
                Point pos = getSlotPosition(position, i);

                slot.x = pos.getX();
                slot.y = pos.getY();
            }
        }
    }

    private Rect2i getBounds(boolean absolute) {
        if (absolute) {
            return new Rect2i(leftPos, topPos, imageWidth, imageHeight);
        } else {
            return new Rect2i(0, 0, imageWidth, imageHeight);
        }
    }

    private List<Slot> getInventorySlots() {
        return this.menu.slots;
    }

    /**
     * This method is called directly before rendering the screen, and should be used to perform layout, and other
     * rendering-related updates.
     */
    @MustBeInvokedByOverriders
    protected void updateBeforeRender() {
        helpButton.setVisibility(getHelpTopic() != null);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics) {
        int mouseX = guiGraphics.mouseX();
        int mouseY = guiGraphics.mouseY();
        this.updateBeforeRender();
        this.widgets.updateBeforeRender();
        this.updateSlotWidgetPositions();

        super.extractRenderState(guiGraphics);

        renderTooltips(guiGraphics, mouseX, mouseY);

        if (AEConfig.instance().isShowDebugGuiOverlays()) {
            // Show a green overlay on exclusion zones
            List<Rect2i> exclusionZones = getExclusionZones();
            for (Rect2i rectangle2d : exclusionZones) {
                fillRect(guiGraphics, rectangle2d, 0x7f00FF00);
            }

            guiGraphics.horizontalLine(leftPos, leftPos + imageWidth - 1, topPos, 0xFFFFFFFF);
            guiGraphics.horizontalLine(leftPos, leftPos + imageWidth - 1, topPos + imageHeight - 1, 0xFFFFFFFF);
            guiGraphics.verticalLine(leftPos, topPos, topPos + imageHeight, 0xFFFFFFFF);
            guiGraphics.verticalLine(leftPos + imageWidth - 1, topPos, topPos + imageHeight - 1, 0xFFFFFFFF);
        }
    }

    /**
     * Get the potential result of emptying an item for the purposes of setting a filter. Null even if the item could be
     * emptied, but the filter doesn't support the resulting key.
     */
    protected EmptyingAction getEmptyingAction(Slot slot, ItemStack carried) {
        if (!(slot instanceof AppEngSlot appEngSlot) || carried.isEmpty()) {
            return null;
        }

        if (!(appEngSlot.getInventory() instanceof ConfigMenuInventory configInv)) {
            return null;
        }

        // See if we should offer the left-/right-click differentiation for setting a different filter
        var emptyingAction = ContainerItemStrategies.getEmptyingAction(carried);
        if (emptyingAction != null) {
            var wrappedStack = GenericStack.wrapInItemStack(new GenericStack(emptyingAction.what(), 1));
            if (configInv.isItemValid(slot.getSlotIndex(), wrappedStack)) {
                return emptyingAction;
            }
        }

        return null;
    }

    private boolean renderEmptyingTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        // See if we should offer the left-/right-click differentiation for setting a different filter
        var emptyingAction = getEmptyingAction(getSlotUnderMouse(), menu.getCarried());
        if (emptyingAction != null) {
            drawTooltip(
                    guiGraphics,
                    mouseX,
                    mouseY,
                    Tooltips.getEmptyingTooltip(ButtonToolTips.SetAction, menu.getCarried(), emptyingAction));
            return true;
        }

        return false;
    }

    /**
     * Renders a potential tooltip (from one of the possible tooltip sources)
     */
    private void renderTooltips(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        if (renderEmptyingTooltip(guiGraphics, mouseX, mouseY)) {
            return;
        } else if (getSlotUnderMouse() instanceof AppEngSlot appEngSlot) {
            var customTooltip = appEngSlot.getCustomTooltip(menu.getCarried());
            if (customTooltip != null) {
                drawTooltip(guiGraphics, mouseX, mouseY, customTooltip);
            }
        }

        this.extractTooltip(guiGraphics, mouseX, mouseY);

        // The line above should have render a tooltip if this condition is true, and no
        // additional tooltips should be shown
        var hoveredSlot = getSlotUnderMouse();
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            return;
        }

        for (var c : this.renderables) {
            if (c instanceof ITooltip tooltipWidget) {
                if (!tooltipWidget.isTooltipAreaVisible()) {
                    continue;
                }

                var area = tooltipWidget.getTooltipArea();
                if (mouseX >= area.getX() && mouseY >= area.getY() &&
                        mouseX < area.getX() + area.getWidth()
                        && mouseY < area.getY() + area.getHeight()) {
                    var tooltip = new Tooltip(tooltipWidget.getTooltipMessage());
                    if (!tooltip.getContent().isEmpty()) {
                        drawTooltipWithHeader(guiGraphics, tooltip, mouseX, mouseY);
                    }
                }
            }
        }

        // Widget-container uses screen-relative coordinates while the rest uses window-relative
        Tooltip tooltip = this.widgets.getTooltip(mouseX - leftPos, mouseY - topPos);
        if (tooltip != null) {
            drawTooltipWithHeader(guiGraphics, tooltip, mouseX, mouseY);
        }
    }

    /**
     * Renders the tooltip for the slot currently under the mouse. This replaces the vanilla slot tooltip, which is
     * disabled for our slot widgets.
     */
    protected void extractTooltip(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        var hoveredSlot = getSlotUnderMouse();
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            var item = hoveredSlot.getItem();
            if (menu.getCarried().isEmpty() || showTooltipWithItemInHand(item)) {
                guiGraphics.setTooltipForNextFrame(font, getTooltipFromContainerItem(item), item.getTooltipImage(),
                        item, mouseX, mouseY, item.get(DataComponents.TOOLTIP_STYLE), 0);
            }
        }
    }

    private static boolean showTooltipWithItemInHand(ItemStack item) {
        return item.getTooltipImage()
                .map(ClientTooltipComponent::create)
                .map(ClientTooltipComponent::showTooltipWithItemInHand)
                .orElse(false);
    }

    protected List<Component> getTooltipFromContainerItem(ItemStack itemStack) {
        return getTooltipFromItem(this.minecraft, itemStack);
    }

    private void drawTooltipWithHeader(GuiGraphicsExtractor guiGraphics, Tooltip tooltip, int mouseX, int mouseY) {
        drawTooltipWithHeader(guiGraphics, mouseX, mouseY, tooltip.getContent());
    }

    /**
     * Draws a tooltip and word-wraps it to a maximum width.
     */
    public void drawTooltip(GuiGraphicsExtractor guiGraphics, int x, int y, List<Component> lines) {
        if (lines.isEmpty()) {
            return;
        }

        // Max width should be half screen with some padding.
        // Vanilla will place the tooltip on the right or left of the cursor
        // automatically, but uses a 12px offset (we use 40px for some extra space)
        int maxWidth = width / 2 - 40;

        // Make the first line white
        // All lines after the first are colored gray
        List<FormattedCharSequence> styledLines = new ArrayList<>(lines.size());
        for (Component line : lines) {
            styledLines.addAll(ComponentRenderUtils.wrapComponents(line, maxWidth, font));
        }
        guiGraphics.setTooltipForNextFrame(font, styledLines, x, y);

    }

    /**
     * Draws a tooltip and word-wraps it to a maximum width.
     */
    public void drawTooltipWithHeader(GuiGraphicsExtractor guiGraphics, int x, int y, List<Component> lines) {
        if (lines.isEmpty()) {
            return;
        }

        var formattedLines = new ArrayList<Component>(lines.size());
        for (int i = 0; i < lines.size(); i++) {
            if (i == 0) {
                formattedLines.add(lines.get(i).copy().withStyle(s -> s.withColor(ChatFormatting.WHITE)));
            } else {
                formattedLines.add(lines.get(i).copy().withStyle(s -> {
                    if (s.getColor() != null) {
                        return s;
                    } else {
                        return s.withColor(ChatFormatting.GRAY);
                    }
                }));
            }
        }
        drawTooltip(guiGraphics, x, y, formattedLines);
    }

    @Override
    protected final void extractLabels(GuiGraphicsExtractor guiGraphics) {
        final int x = guiGraphics.mouseX();
        final int y = guiGraphics.mouseY();
        final int ox = this.leftPos;
        final int oy = this.topPos;

        widgets.drawForegroundLayer(guiGraphics, getBounds(false), new Point(x - ox, y - oy));

        this.drawFG(guiGraphics, ox, oy, x, y);

        if (style != null) {
            for (var entry : style.getText().entrySet()) {
                // Process text overrides
                var override = textOverrides.get(entry.getKey());
                drawText(guiGraphics, entry.getValue(), override);
            }
        }
    }

    private void drawText(GuiGraphicsExtractor guiGraphics, Text text, @Nullable TextOverride override) {
        // Don't draw if the screen decided to hide this
        if (override != null && override.isHidden()) {
            return;
        }

        int color = style.getColor(text.getColor()).toARGB();

        Point pos = text.getPosition().resolve(getBounds(false));

        float scale = text.getScale();

        // Allow overrides for which content is shown
        Component content = text.getText();
        if (override != null && override.getContent() != null) {
            content = override.getContent().copy().withStyle(content.getStyle());
        }

        // Account for max width and split into lines
        List<FormattedCharSequence> lines;
        if (text.getMaxWidth() <= 0) {
            var line = content.getVisualOrderText();
            lines = List.of(line);
        } else {
            lines = this.font.split(content, text.getMaxWidth());
        }

        int y = pos.getY();
        for (var line : lines) {
            int lineWidth = this.font.width(line);
            int x = pos.getX();
            if (text.getAlign() == TextAlignment.CENTER) {
                int textWidth = Math.round(lineWidth * scale);
                x -= textWidth / 2;
            } else if (text.getAlign() == TextAlignment.RIGHT) {
                int textWidth = Math.round(lineWidth * scale);
                x -= textWidth;
            }

            if (text.getScale() == 1) {
                guiGraphics.text(font, line, x, y, color, false);
            } else {
                guiGraphics.pose().pushMatrix();
                guiGraphics.pose().translate(x, y);
                guiGraphics.pose().scale(scale);
                guiGraphics.text(
                        font,
                        line,
                        0,
                        0,
                        color,
                        false);
                guiGraphics.pose().popMatrix();
            }
            y += text.getScale() * this.font.lineHeight;
        }
    }

    public void drawFG(GuiGraphicsExtractor guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY) {
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        this.drawBG(graphics, leftPos, topPos, mouseX, mouseY, graphics.partialTicks());

        widgets.drawBackgroundLayer(graphics, getBounds(true), new Point(mouseX - leftPos, mouseY - topPos));

        drawSlotBackgrounds(SpriteRenderer.of(graphics), leftPos, topPos);

        // TODO 26.1 - Mithi83 - double-check the order of rendering in here
        super.extractContents(graphics);

        graphics.nextStratum();
    }

    /**
     * Draws the backgrounds of all slots that are positioned by the screen style.
     */
    protected void drawSlotBackgrounds(SpriteRenderer renderer, int offsetX, int offsetY) {
        var backgrounds = new SlotBackgroundRenderer();

        for (var entry : style.getSlots().entrySet()) {
            var slotStyle = entry.getValue();
            var background = slotStyle.getBackground();
            if (slotStyle.isHidden() || !background.isVisible()) {
                continue;
            }

            var semantic = SlotSemantics.get(entry.getKey());
            if (semantic == null || hiddenSlots.contains(semantic)) {
                continue;
            }

            for (var slot : menu.getSlots(semantic)) {
                if (slot instanceof AppEngSlot appEngSlot && appEngSlot.isHidden()) {
                    continue;
                }

                float opacity;
                if (slot instanceof IOptionalSlot optionalSlot && optionalSlot.isRenderDisabled()) {
                    // Optional slots that are currently not usable still show a background, which is shaded if
                    // they are disabled.
                    opacity = optionalSlot.isSlotEnabled() ? 1.0f : 0.2f;
                } else if (slot.isActive()) {
                    opacity = 1.0f;
                } else {
                    continue;
                }

                backgrounds.add(renderer, background, slot.x, slot.y, opacity);
            }
        }

        backgrounds.render(renderer, offsetX, offsetY);
    }

    // Convert global mouse x,y to relative Point
    private Point getMousePoint(double x, double y) {
        return new Point((int) Math.round(x - leftPos), (int) Math.round(y - topPos));
    }

    private boolean focusChangedToSomething = false;

    @Override
    public void setFocused(@Nullable GuiEventListener listener) {
        if (listener != null) {
            this.focusChangedToSomething = true;
        }
        super.setFocused(listener);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double deltaX, double deltaY) {
        if (deltaY != 0 && widgets.onMouseWheel(getMousePoint(x, y), deltaY)) {
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        this.drag_click.clear();

        // Handler for Pick Block mouse click in Survival mode
        // (Key presses & Creative clicks all reach slotClicked handler as CLONE slot clicks)
        var pickBlockButton = InputConstants.Type.MOUSE.getOrCreate(event.button());
        if (getMinecraft().options.keyPickItem.isActiveAndMatches(pickBlockButton)
                && handlePickBlock(getSlotUnderMouse())) {
            return true;
        }

        // Forward right-clicks as-if they were left-clicks
        if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            handlingRightClick = true;
            try {
                for (var widget : this.children()) {
                    if (widget.isMouseOver(event.x(), event.y())) {
                        return super.mouseClicked(new MouseButtonEvent(
                                event.x(), event.y(),
                                new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, event.buttonInfo().modifiers())),
                                doubleClick);
                    }
                }
            } finally {
                handlingRightClick = false;
            }
        }

        if (widgets.onMouseDown(getMousePoint(event.x(), event.y()), event.button())) {
            return true;
        }

        // super.mouseClicked will always return true, so we try to capture if
        // anything received focus due to the mouse click (see setFocused override)
        focusChangedToSomething = false;
        var result = super.mouseClicked(event, doubleClick);
        if (!focusChangedToSomething) {
            var currentFocus = getCurrentFocusPath();
            if (currentFocus != null) {
                currentFocus.applyFocus(false);
            }
        }
        return result;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (widgets.onMouseUp(getMousePoint(event.x(), event.y()), event.button())) {
            return true;
        }

        return super.mouseReleased(event);
    }

    /**
     * Called when the player uses the Pick Block binding (mouse button or key) while hovering the given slot.
     *
     * @return whether the event was handled and should not be processed further
     */
    protected boolean handlePickBlock(@Nullable Slot slot) {
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        final Slot slot = getSlotUnderMouse();
        var itemstack = getMenu().getCarried();

        Point mousePos = new Point((int) Math.round(event.x() - leftPos), (int) Math.round(event.y() - topPos));
        if (widgets.onMouseDrag(mousePos, event.button())) {
            return true;
        }

        if (slot instanceof FakeSlot && !itemstack.isEmpty()) {
            this.drag_click.add(slot);
            if (this.drag_click.size() > 1) {
                for (Slot dr : this.drag_click) {
                    var p = new InventoryActionPacket(
                            event.button() == InputConstants.MOUSE_BUTTON_LEFT ? InventoryAction.PICKUP_OR_SET_DOWN
                                    : InventoryAction.PLACE_SINGLE,
                            dr.index, 0);
                    ClientPacketDistributor.sendToServer(p);
                }
            }

            return true;
        } else {
            return super.mouseDragged(event, dragX, dragY);
        }
    }

    @Override
    protected final void slotClicked(@Nullable SlotWidget slotWidget, int slotIdx, int mouseButton,
            ContainerInput clickType) {
        slotClicked(slotWidget != null ? slotWidget.slot() : null, slotIdx, mouseButton, clickType);
    }

    protected void slotClicked(@Nullable Slot slot, int slotIdx, int mouseButton, ContainerInput clickType) {

        // Do not further process clicks on client-only slots
        if (getMenu().isClientSideSlot(slot)) {
            return;
        }

        // Do not allow clicks on disabled player inventory slots
        if (slot instanceof DisabledSlot) {
            return;
        }

        if (clickType == ContainerInput.CLONE) {
            // Pick Block bound to a keyboard key, or to a mouse button in Creative
            if (handlePickBlock(slot)) {
                return;
            }

            // Cloning would empty a FakeSlot
            if (slot instanceof FakeSlot) {
                return;
            }

            // Wrapped stacks (fluids, etc.) cannot be cloned into the player's hand
            if (slot != null && GenericStack.isWrapped(slot.getItem())) {
                return;
            }
        }

        if (this.drag_click.size() <= 1
                && mouseButton == 1 // Right-click (container click numbering)
                && getEmptyingAction(slot, menu.getCarried()) != null) {
            var p = new InventoryActionPacket(InventoryAction.EMPTY_ITEM, slotIdx, 0);
            ClientPacketDistributor.sendToServer(p);
            return;
        }

        if (slot instanceof FakeSlot) {
            if (this.drag_click.size() > 1) {
                return;
            }

            var action = mouseButton == 1 ? InventoryAction.SPLIT_OR_PLACE_SINGLE
                    : InventoryAction.PICKUP_OR_SET_DOWN;
            var p = new InventoryActionPacket(action, slotIdx, 0);
            ClientPacketDistributor.sendToServer(p);
            return;
        }

        if (slot instanceof CraftingTermSlot) {
            InventoryAction action;
            if (getMinecraft().hasShiftDown()) {
                action = InventoryAction.CRAFT_SHIFT;
            } else if (InputConstants.isKeyDown(InputConstants.KEY_SPACE)) {
                action = InventoryAction.CRAFT_ALL;
            } else {
                // Craft stack on right-click, craft single on left-click
                action = mouseButton == 1 ? InventoryAction.CRAFT_STACK : InventoryAction.CRAFT_ITEM;
            }

            final InventoryActionPacket p = new InventoryActionPacket(action, slotIdx, 0);
            ClientPacketDistributor.sendToServer(p);

            return;
        }

        if (slot != null && InputConstants.isKeyDown(InputConstants.KEY_SPACE)) {
            int slotNum = slot.index;
            final InventoryActionPacket p = new InventoryActionPacket(InventoryAction.MOVE_REGION, slotNum, 0);
            ClientPacketDistributor.sendToServer(p);
            return;
        }

        if (slot != null && !this.disableShiftClick && getMinecraft().hasShiftDown() && mouseButton == 0) {
            this.disableShiftClick = true;

            if (this.dbl_whichItem.isEmpty() || this.bl_clicked != slot
                    || this.dbl_clickTimer.elapsed(TimeUnit.MILLISECONDS) > 250) {
                // some simple double click logic.
                this.bl_clicked = slot;
                this.dbl_clickTimer = Stopwatch.createStarted();
                this.dbl_whichItem = slot.hasItem() ? slot.getItem().copy() : ItemStack.EMPTY;
            } else if (!this.dbl_whichItem.isEmpty()) {
                // a replica of the weird broken vanilla feature.

                final List<Slot> slots = this.getInventorySlots();
                for (Slot inventorySlot : slots) {
                    if (inventorySlot != null && inventorySlot.mayPickup(getPlayer()) && inventorySlot.hasItem()
                            && inventorySlot.isSameInventory(slot)
                            && AbstractContainerMenu.canItemQuickReplace(inventorySlot, this.dbl_whichItem, true)) {
                        this.slotClicked(inventorySlot, inventorySlot.index, 0, ContainerInput.QUICK_MOVE);
                    }
                }
                this.dbl_whichItem = ItemStack.EMPTY;
            }

            this.disableShiftClick = false;
        }

        super.slotClicked(getSlotWidget(slot), slotIdx, mouseButton, clickType);
    }

    /**
     * Vanilla groups slot widgets into {@link SlotGroup}s by {@link Slot.Section}, whose bounds are the bounding box of
     * all slots in the group. Our layouts frequently place buttons and other widgets between slots of the same section,
     * and non-AE slots are still hidden by moving them far off-screen. In both cases, the group bounds cover other
     * widgets, and since only the first child under the mouse receives clicks, those widgets would become unclickable.
     * Only consider a slot group to be under the mouse if one of its slots actually is.
     */
    @Override
    public Optional<GuiEventListener> getChildAt(double mouseX, double mouseY) {
        for (var child : children()) {
            if (child instanceof SlotGroup slotGroup) {
                for (var slotWidget : slotGroup.children()) {
                    if (slotWidget.isMouseOver(mouseX, mouseY)) {
                        return Optional.of(child);
                    }
                }
            } else if (child.isMouseOver(mouseX, mouseY)) {
                return Optional.of(child);
            }
        }
        return Optional.empty();
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY) {
        // Consider clicks within attached compound widgets as still inside the screen
        var mousePos = new Point((int) Math.round(mouseX - leftPos), (int) Math.round(mouseY - topPos));
        if (widgets.hitTest(mousePos)) {
            return false;
        }

        return super.hasClickedOutside(mouseX, mouseY);
    }

    protected LocalPlayer getPlayer() {
        // Our UIs are usually not opened when not in-game, so this should not be a
        // problem
        return Objects.requireNonNull(getMinecraft().player);
    }

    @Override
    protected boolean checkHotbarKeyPressed(KeyEvent event) {
        final Slot theSlot = this.getSlotUnderMouse();

        if (getMenu().getCarried().isEmpty() && theSlot != null) {
            if (this.minecraft.options.keySwapOffhand.matches(event)) {
                this.slotClicked(theSlot, theSlot.index, Inventory.SLOT_OFFHAND, ContainerInput.SWAP);
                return true;
            }

            for (int j = 0; j < 9; ++j) {
                if (getMinecraft().options.keyHotbarSlots[j].matches(event)) {
                    final List<Slot> slots = this.getInventorySlots();
                    for (Slot s : slots) {
                        if (s.getSlotIndex() == j && s.container == this.menu.getPlayerInventory()
                                && !s.mayPickup(this.menu.getPlayerInventory().player)) {
                            return false;
                        }
                    }

                    if (theSlot.getMaxStackSize() == 64) {
                        this.slotClicked(theSlot, theSlot.index, j, ContainerInput.SWAP);
                        return true;
                    } else {
                        for (Slot s : slots) {
                            if (s.getSlotIndex() == j
                                    && s.container == this.menu.getPlayerInventory()) {
                                ServerboundPacket message = new SwapSlotsPacket(s.index, theSlot.index);
                                ClientPacketDistributor.sendToServer(message);
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    public void drawBG(GuiGraphicsExtractor guiGraphics, int offsetX, int offsetY, int mouseX, int mouseY,
            float partialTicks) {

        guiGraphics.nextStratum();

        var renderer = SpriteRenderer.of(guiGraphics);

        var panels = new PanelBlitter();
        addBackgroundPanels(panels);
        widgets.addBackgroundPanels(panels);
        panels.render(renderer, offsetX, offsetY, -1);

        // Legacy support for static background images
        var background = style.getBackground();
        if (background != null) {
            background.dest(offsetX, offsetY).blit(guiGraphics);
        }

        drawBackgroundSprites(renderer, offsetX, offsetY);
    }

    /**
     * Adds the shape of this screen's window to the given panel blitter. Coordinates are relative to the screen origin.
     */
    protected void addBackgroundPanels(PanelBlitter panels) {
        var generatedBackground = style.getGeneratedBackground();
        if (generatedBackground != null) {
            generatedBackground.addToPanel(panels);
        }
    }

    /**
     * Draws the sprites defined in the screen style on top of the window.
     */
    protected final void drawBackgroundSprites(SpriteRenderer renderer, int offsetX, int offsetY) {
        var bounds = new Rect2i(offsetX, offsetY, imageWidth, imageHeight);
        for (var sprite : style.getSprites().values()) {
            sprite.draw(renderer, bounds);
        }
    }

    public void drawItem(GuiGraphicsExtractor guiGraphics, int x, int y, ItemStack is) {
        guiGraphics.item(is, x, y);
        guiGraphics.itemDecorations(font, is, x, y);
    }

    protected Component getGuiDisplayName(Component in) {
        return title.getString().isEmpty() ? in : title;
    }

    /**
     * Renders a slot of this screen. The pose is relative to the screen origin (leftPos, topPos).
     */
    protected void extractSlot(GuiGraphicsExtractor guiGraphics, AESlotWidget slotWidget) {
        if (slotWidget.slot() instanceof AppEngSlot appEngSlot) {
            try {
                renderAppEngSlot(guiGraphics, slotWidget, appEngSlot);
            } catch (Exception err) {
                AELog.warn("[AppEng] AE prevented crash while drawing slot: " + err);
            }
        } else {
            slotWidget.extractDefault(guiGraphics);
        }
    }

    private void renderAppEngSlot(GuiGraphicsExtractor guiGraphics, AESlotWidget slotWidget, AppEngSlot s) {
        var is = s.getItem();

        // If the slot has a background icon, render it, but only if the slot is empty
        // or it requests the icon to be always drawn
        if ((s.renderIconWithItem() || is.isEmpty()) && s.isSlotEnabled() && s.getIcon() != null) {
            Blitter.icon(s.getIcon())
                    .dest(s.x, s.y)
                    .opacity(s.getOpacityOfIcon())
                    .blit(guiGraphics);
        }

        // Draw a red background for slots that are in an invalid state
        if (!s.isValid()) {
            guiGraphics.fill(s.x, s.y, 16 + s.x, 16 + s.y, style.getColor(PaletteColor.SLOT_INVALID_OVERLAY).toARGB());
        }

        slotWidget.extractDefault(guiGraphics);
    }

    @Override
    public void containerTick() {
        super.containerTick();

        widgets.tick();

        for (var child : children()) {
            if (child instanceof ITickingWidget) {
                ((ITickingWidget) child).tick();
            }
        }
    }

    /**
     * Returns true while the current event being handled is a click of the right mouse button.
     */
    public boolean isHandlingRightClick() {
        return handlingRightClick;
    }

    /**
     * Adds a button to the vertical toolbar to the left of the screen and returns that button to the caller. The button
     * will automatically be positioned. This button will automatically be re-added to the screen when it's resized.
     */
    protected final <B extends Button> B addToLeftToolbar(B button) {
        verticalToolbar.add(button);
        return button;
    }

    /**
     * Returns rectangles in UI-space that define areas of the screen occluded by this GUI, in addition to the rectangle
     * defined by [guiLeft, guiTop, xSize, ySize], which is assumed to be occluded. This is used for moving JEI items
     * out of the way.
     */
    public List<Rect2i> getExclusionZones() {
        List<Rect2i> result = new ArrayList<>(2);
        widgets.addExclusionZones(result, getBounds(true));
        return result;
    }

    protected void fillRect(GuiGraphicsExtractor guiGraphics, Rect2i rect, int color) {
        guiGraphics.fill(rect.getX(), rect.getY(), rect.getX() + rect.getWidth(), rect.getY() + rect.getHeight(),
                color);
    }

    private TextOverride getOrCreateTextOverride(String id) {
        return textOverrides.computeIfAbsent(id, x -> new TextOverride());
    }

    /**
     * Hides (or shows) a text that is defined in this screen's style file.
     */
    protected final void setTextHidden(String id, boolean hidden) {
        getOrCreateTextOverride(id).setHidden(hidden);
    }

    /**
     * Hides (or shows) a group of slots based on semantic.
     */
    public final void setSlotsHidden(SlotSemantic semantic, boolean hidden) {
        if (hidden) {
            if (hiddenSlots.add(semantic)) {
                for (Slot slot : menu.getSlots(semantic)) {
                    hideSlot(slot);
                }
            }
        } else if (hiddenSlots.remove(semantic)) {
            positionSlots();
        }
    }

    /**
     * Hides a slot from this screen's layout. Our own slots are deactivated, which Vanilla respects for rendering,
     * hovering, keyboard navigation and narration. Other slots (i.e. the player inventory) can't be deactivated and are
     * moved off-screen instead.
     */
    private static void hideSlot(Slot slot) {
        if (slot instanceof AppEngSlot appEngSlot) {
            appEngSlot.setHidden(true);
        } else {
            slot.x = HIDDEN_SLOT_POS.getX();
            slot.y = HIDDEN_SLOT_POS.getY();
        }
    }

    /**
     * Changes the text that will be displayed for a text defined in this screen's style file.
     */
    protected final void setTextContent(String id, Component content) {
        getOrCreateTextOverride(id).setContent(content);
    }

    public ScreenStyle getStyle() {
        return style;
    }

    /**
     * Return the key of the resource if there is one at the given window coordinates. This is used by JEI/REI to allow
     * the U and R hotkeys to work for ingredients (such as fluids) that are not stored in normal slots, and for
     * ingredients wrapped in {@link appeng.items.misc.WrappedGenericStack}.
     * <p/>
     * The given coordinates are in window space.
     */
    @Nullable
    public StackWithBounds getStackUnderMouse(double mouseX, double mouseY) {
        // First check the vanilla slots
        var hoveredSlot = getSlotUnderMouse();
        if (hoveredSlot != null) {
            return StackWithBounds.fromSlot(this, hoveredSlot);
        }

        return null;
    }

    public final int getGuiLeft() {
        return this.leftPos;
    }

    public final int getGuiTop() {
        return this.topPos;
    }

    public final Minecraft getMinecraft() {
        return minecraft;
    }

    @Nullable
    public final Slot getSlotUnderMouse() {
        return getRawHoveredSlot();
    }

    public final void switchToScreen(AEBaseScreen<?> screen) {
        savedSlotInfos.clear();
        for (var slot : menu.slots) {
            savedSlotInfos.add(new SavedSlotInfo(slot));
            // Hide all slots and give the sub-screen a chance to reposition whatever slots it wants
            hideSlot(slot);
        }

        minecraft.gui.screen = null;
        minecraft.gui.setScreen(screen);

        if (!screen.savedSlotInfos.isEmpty()) {
            // Restore slot state to that of the new screen
            for (var savedSlotInfo : screen.savedSlotInfos) {
                savedSlotInfo.restore();
            }
            screen.savedSlotInfos.clear();
        }
    }

    /**
     * Called when a sub-screen returns to this screen.
     */
    protected <P extends AEBaseScreen<T>> void onReturnFromSubScreen(AESubScreen<T, P> subScreen) {
    }

    record SavedSlotInfo(Slot slot, boolean active, boolean hidden, int x, int y) {
        public SavedSlotInfo(Slot slot) {
            this(slot,
                    !(slot instanceof AppEngSlot appEngSlot) || appEngSlot.isActiveFlagSet(),
                    slot instanceof AppEngSlot appEngSlot && appEngSlot.isHidden(),
                    slot.x,
                    slot.y);
        }

        public void restore() {
            if (slot instanceof AppEngSlot appEngSlot) {
                appEngSlot.setActive(active);
                appEngSlot.setHidden(hidden);
            }
            slot.x = x;
            slot.y = y;
        }
    }

    protected void openHelp() {
        var topic = getHelpTopic();
        if (topic != null) {
            GuidesCommon.openGuide(getPlayer(), GuideItem.GUIDE_ID, topic);
        } else {
            LOG.warn("No topic assigned to screen {}, but button was clicked", this);
        }
    }

    @Nullable
    protected PageAnchor getHelpTopic() {
        // Help topic may be overridden via screen style
        String helpTopic = style.getHelpTopic();
        if (helpTopic != null) {
            var sep = helpTopic.indexOf('#');
            String fragment = null;
            if (sep != -1) {
                fragment = helpTopic.substring(sep + 1);
                helpTopic = helpTopic.substring(0, sep);
            }
            try {
                return new PageAnchor(IdUtils.resolveId(helpTopic, AppEng.MOD_ID), fragment);
            } catch (Exception e) {
                LOG.warn("Invalid helpTopic for screen {}: {}", this, helpTopic);
            }
        }

        // Try finding the help topic automatically via the guidebook item index
        var guide = AppEngClient.instance().getGuide();
        var itemIndex = guide.getIndex(ItemIndex.class);

        Object target = getMenu().getTarget();
        if (target instanceof BlockEntity be) {
            var block = be.getBlockState().getBlock();
            var blockId = BuiltInRegistries.BLOCK.getKey(block);
            return itemIndex.get(blockId);
        } else if (target instanceof IPart part) {
            var item = part.getPartItem().asItem();
            var itemId = BuiltInRegistries.ITEM.getKey(item);
            return itemIndex.get(itemId);
        } else if (target instanceof ItemMenuHost<?> menuHost) {
            var item = menuHost.getItem();
            var itemId = BuiltInRegistries.ITEM.getKey(item);
            return itemIndex.get(itemId);
        }
        return null;
    }
}
