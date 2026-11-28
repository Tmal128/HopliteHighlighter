package dev.hoplite.highlighter.mixin;

import dev.hoplite.highlighter.HighlightRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
    // Draw the tint before the item icon so the item remains visible.
    @Inject(method = "drawSlot", at = @At("HEAD"))
    private void hoplite$drawSlotBackground(DrawContext context, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        HighlightRenderer.renderBackground(context, slot.getStack(), slot.x, slot.y);
    }

    // Draw enchantment borders and the Fire Aspect sparkle over the finished slot.
    @Inject(method = "drawSlot", at = @At("TAIL"))
    private void hoplite$drawSlotIndicators(DrawContext context, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        HighlightRenderer.renderEnchantmentIndicators(context, slot.getStack(), slot.x, slot.y);
    }
}
