package appeng.client.integrations.jei;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

import mezz.jei.api.gui.drawable.IDrawable;

import appeng.client.gui.style.Blitter;

/**
 * Creates {@link IDrawable} from an icon sprite, such as those in {@link appeng.util.Icons}. The sprite is resolved
 * when it is drawn, since JEI creates drawables before the GUI atlas is loaded, and the UI theme can change at any
 * time.
 */
final class IconDrawable implements IDrawable {
    private final Identifier icon;
    private final int x;
    private final int y;

    IconDrawable(Identifier icon, int x, int y) {
        this.icon = icon;
        this.x = x;
        this.y = y;
    }

    IconDrawable(Identifier icon) {
        this(icon, 0, 0);
    }

    @Override
    public int getWidth() {
        return Blitter.guiSprite(icon).getSrcWidth();
    }

    @Override
    public int getHeight() {
        return Blitter.guiSprite(icon).getSrcHeight();
    }

    @Override
    public void draw(GuiGraphicsExtractor guiGraphics, int xOffset, int yOffset) {
        Blitter.guiSprite(icon).dest(x + xOffset, y + yOffset).blit(guiGraphics);
    }
}
