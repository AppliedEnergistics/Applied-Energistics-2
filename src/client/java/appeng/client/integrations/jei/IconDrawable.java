package appeng.client.integrations.jei;

import net.minecraft.client.gui.GuiGraphicsExtractor;

import mezz.jei.api.gui.drawable.IDrawable;

import appeng.client.gui.style.Blitter;
import appeng.util.Icon;

/**
 * Creates {@link IDrawable} from {@link Icon}. The sprite is resolved when it is drawn, since JEI creates drawables
 * before the GUI atlas is loaded, and the UI theme can change at any time.
 */
final class IconDrawable implements IDrawable {
    private final Icon icon;
    private final int x;
    private final int y;

    IconDrawable(Icon icon, int x, int y) {
        this.icon = icon;
        this.x = x;
        this.y = y;
    }

    IconDrawable(Icon icon) {
        this(icon, 0, 0);
    }

    @Override
    public int getWidth() {
        return Blitter.icon(icon).getSrcWidth();
    }

    @Override
    public int getHeight() {
        return Blitter.icon(icon).getSrcHeight();
    }

    @Override
    public void draw(GuiGraphicsExtractor guiGraphics, int xOffset, int yOffset) {
        Blitter.icon(icon).dest(x + xOffset, y + yOffset).blit(guiGraphics);
    }
}
