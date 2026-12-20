package appeng.client.integrations.jei;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.fluids.FluidStack;

import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.rendering.IIngredientRenderContext;

import appeng.client.integrations.itemlists.FluidBlockRendering;

public class FluidBlockRenderer implements IIngredientRenderer<FluidStack> {
    /**
     * Still abstract in JEI's API, so it has to be implemented until JEI removes it.
     */
    @SuppressWarnings("removal")
    @Override
    public void render(GuiGraphicsExtractor guiGraphics, FluidStack ingredient) {
        render(guiGraphics, ingredient, 0, 0, IIngredientRenderContext.INGREDIENT);
    }

    @Override
    public void render(GuiGraphicsExtractor guiGraphics, FluidStack ingredient, int posX, int posY,
            IIngredientRenderContext context) {
        var fluid = ingredient.getFluid();
        FluidBlockRendering.render(guiGraphics, fluid, posX, posY, 16, 16);
    }

    @Override
    public List<Component> getTooltip(FluidStack ingredient, Item.TooltipContext tooltipContext,
            @Nullable Player player, TooltipFlag tooltipFlag) {
        // JEI adds the mod name automatically
        return List.of(ingredient.getHoverName());
    }
}
