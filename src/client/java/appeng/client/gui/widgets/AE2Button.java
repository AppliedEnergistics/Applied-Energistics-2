package appeng.client.gui.widgets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

import appeng.client.gui.style.PaletteColor;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.style.StyleManager;
import appeng.client.gui.style.Theme;
import appeng.core.AppEng;

public class AE2Button extends Button {
    protected static final WidgetSprites SPRITES = new WidgetSprites(
            AppEng.makeId("button"), AppEng.makeId("button_disabled"), AppEng.makeId("button_highlighted"));
    protected static final Identifier FOCUSED_SPRITE = AppEng.makeId("button_focus");

    public AE2Button(int pX, int pY, int pWidth, int pHeight, Component component, OnPress onPress) {
        super(pX, pY, pWidth, pHeight, component, onPress, supplier -> Component.empty());
    }

    public AE2Button(Component component, OnPress onPress) {
        super(0, 0, 0, 0, component, onPress, supplier -> Component.empty());
    }

    @Override
    protected void extractContents(GuiGraphicsExtractor pGuiGraphics) {
        int pMouseX = pGuiGraphics.mouseX();
        int pMouseY = pGuiGraphics.mouseY();
        float pPartialTick = pGuiGraphics.partialTicks();
        Minecraft minecraft = Minecraft.getInstance();
        pGuiGraphics.blitSprite(GuiPipeline.TEXTURED,
                Theme.resolveGuiSprite(getSprite()),
                this.getX(),
                this.getY(),
                this.getWidth(),
                this.getHeight(),
                ARGB.white(alpha));
        var palette = StyleManager.getCommonPalette();
        if (!this.active) {
            this.renderButtonText(pGuiGraphics, minecraft.font, 2,
                    getTextColor(palette, PaletteColor.BUTTON_TEXT_DISABLED), -1);
        } else if (this.isHovered()) {
            this.renderButtonText(pGuiGraphics, minecraft.font, 2,
                    getTextColor(palette, PaletteColor.BUTTON_TEXT_HOVER), 0);
        } else if (this.isFocused()) {
            this.renderButtonText(pGuiGraphics, minecraft.font, 2,
                    getTextColor(palette, PaletteColor.BUTTON_TEXT_HOVER), 1);
        } else {
            this.renderButtonText(pGuiGraphics, minecraft.font, 2, getTextColor(palette, PaletteColor.BUTTON_TEXT), 1);
        }
    }

    private Identifier getSprite() {
        if (this.active && !this.isHovered() && this.isFocused()) {
            return FOCUSED_SPRITE;
        }
        return SPRITES.get(this.active, this.isHovered());
    }

    private int getTextColor(ScreenStyle palette, PaletteColor color) {
        return palette.getColor(color).toARGB() & 0xFFFFFF | Mth.ceil(this.alpha * 255.0F) << 24;
    }

    public static void renderButtonText(GuiGraphicsExtractor pGuiGraphics, Font pFont, Component pText, int pMinX,
            int pMinY,
            int pMaxX, int pMaxY, int yOffset, int pColor) {
        renderButtonText(pGuiGraphics, pFont, pText, (pMinX + pMaxX) / 2, pMinX, pMinY, pMaxX, pMaxY, yOffset, pColor);
    }

    public static void renderButtonText(GuiGraphicsExtractor pGuiGraphics, Font pFont, Component pText, int pCenterX,
            int pMinX,
            int pMinY, int pMaxX, int pMaxY, int yOffset, int pColor) {
        int i = pFont.width(pText);
        int j = (pMinY + pMaxY - 9) / 2 + 1;
        int k = pMaxX - pMinX;
        if (i > k) {
            int l = i - k;
            double d0 = (double) Util.getMillis() / 1000.0;
            double d1 = Math.max((double) l * 0.5, 3.0);
            double d2 = Math.sin((Math.PI / 2) * Math.cos((Math.PI * 2) * d0 / d1)) / 2.0 + 0.5;
            double d3 = Mth.lerp(d2, 0.0, (double) l);
            pGuiGraphics.enableScissor(pMinX, pMinY, pMaxX, pMaxY);
            pGuiGraphics.text(pFont, pText, pMinX - (int) d3, j, pColor, false);
            pGuiGraphics.disableScissor();
        } else {
            int i1 = Math.clamp(pCenterX, pMinX + i / 2, pMaxX - i / 2);
            FormattedCharSequence formattedcharsequence = pText.getVisualOrderText();
            pGuiGraphics.text(pFont, formattedcharsequence, i1 - pFont.width(formattedcharsequence) / 2,
                    j - yOffset, pColor, false);
        }
    }

    protected void renderButtonText(GuiGraphicsExtractor pGuiGraphics, Font pFont, int pWidth, int pColor,
            int yOffset) {
        int i = this.getX() + pWidth;
        int j = this.getX() + this.getWidth() - pWidth;
        renderButtonText(pGuiGraphics, pFont, this.getMessage(), i, this.getY(), j, this.getY() + this.getHeight(),
                yOffset, pColor);
    }
}
