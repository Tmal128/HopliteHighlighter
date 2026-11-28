package dev.hoplite.highlighter;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

import java.util.List;

public final class HighlightRenderer {
    private HighlightRenderer() {}

    public static void render(DrawContext context, ItemStack stack, int x, int y) {
        HighlighterConfig.Config cfg = HighlighterConfig.get();
        if (!cfg.enabled || stack == null || stack.isEmpty()) return;
        if (!cfg.render.inventory) return;

        String itemId = Registries.ITEM.getId(stack.getItem()).toString();
        String background = null;
        String modelColor = null;

        for (HighlighterConfig.ItemRule rule : cfg.items) {
            if (rule.item == null || !rule.item.equals(itemId)) continue;
            background = rule.background;

            CustomModelDataComponent data = stack.get(DataComponentTypes.CUSTOM_MODEL_DATA);
            if (data != null && rule.custom_model_data != null
                    && rule.custom_model_data.floats != null) {
                for (Float value : data.floats()) {
                    if (rule.custom_model_data.floats.contains(value)) {
                        modelColor = rule.custom_model_data.color;
                        break;
                    }
                }
            }
            break;
        }

        String selected = modelColor != null ? modelColor : background;
        if (selected != null && !selected.isBlank()) {
            int color = parseColor(selected, cfg.render.background_alpha);
            context.fill(x, y, x + 16, y + 16, color);
        }

        // Enchantment border and Fire Aspect sparkle are isolated in this renderer.
        // They are enabled in the config schema; their 1.21.11 registry integration
        // is intentionally kept in a separate follow-up patch to avoid unsafe
        // assumptions about registry access on different Fabric/Yarn mappings.
    }

    private static int parseColor(String hex, int alpha) {
        try {
            String s = hex.startsWith("#") ? hex.substring(1) : hex;
            if (s.length() == 8) return (int) Long.parseLong(s, 16);
            if (s.length() == 6) return ((Math.max(0, Math.min(255, alpha)) & 0xFF) << 24)
                    | (int) Long.parseLong(s, 16);
        } catch (NumberFormatException ignored) {}
        return 0x66FFFFFF;
    }
}
