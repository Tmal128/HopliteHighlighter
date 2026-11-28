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
    @Inject(method = "drawSlot", at = @At("HEAD"))
    private void hoplite$highlightSlot(DrawContext context, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
        HighlightRenderer.render(context, slot.getStack(), slot.x, slot.y);
    }
}
