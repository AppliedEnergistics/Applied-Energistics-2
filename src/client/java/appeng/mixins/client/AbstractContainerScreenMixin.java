package appeng.mixins.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import appeng.client.gui.AEBaseScreen;
import appeng.menu.slot.AppEngSlot;

/**
 * Ensure we render {@link AppEngSlot#getDisplayStack()} instead of {@link AppEngSlot#getItem()}, and replace the
 * vanilla slot hover highlight with AE2's own highlight in AE2 screens.
 */
@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
    @ModifyVariable(method = "extractSlot", index = 7, at = @At(value = "STORE", ordinal = 0))
    protected ItemStack ae2_changeStackForDisplay(ItemStack stack, GuiGraphicsExtractor guiGraphics, Slot slot,
            int mouseX,
            int mouseY) {
        if (slot instanceof AppEngSlot aeSlot) {
            return aeSlot.getDisplayStack();
        }
        return stack;
    }

    @Inject(method = "extractSlotHighlightBack", at = @At("HEAD"), cancellable = true)
    private void ae2_extractSlotHighlightBack(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if ((Object) this instanceof AEBaseScreen<?> screen) {
            screen.renderSlotHighlightBack(guiGraphics);
            ci.cancel();
        }
    }

    @Inject(method = "extractSlotHighlightFront", at = @At("HEAD"), cancellable = true)
    private void ae2_extractSlotHighlightFront(GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if ((Object) this instanceof AEBaseScreen<?> screen) {
            screen.renderSlotHighlightFront(guiGraphics);
            ci.cancel();
        }
    }
}
