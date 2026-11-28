package dev.hoplite.highlighter;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.CustomModelDataComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.Registries;

import java.util.List;

public final class HighlightRenderer {
    private HighlightRenderer() {}

    public static void renderBackground(DrawContext context, ItemStack stack, int x, int y) {
        HighlighterConfig.Config cfg = HighlighterConfig.get();
        if (!cfg.enabled || stack == null || stack.isEmpty()) return;
        if (cfg.render == null || !cfg.render.inventory) return;

        String itemId = Registries.ITEM.getId(stack.getItem()).toString();
        String background = null;
        String modelColor = null;

        if (cfg.items != null) {
            for (HighlighterConfig.ItemRule rule : cfg.items) {
                if (rule == null || rule.item == null || !rule.item.equals(itemId)) continue;
                background = rule.background;

                CustomModelDataComponent data = stack.get(DataComponentTypes.CUSTOM_MODEL_DATA);
                if (data != null && rule.custom_model_data != null
                        && rule.custom_model_data.floats != null
                        && !rule.custom_model_data.floats.isBlank()) {
                    java.util.Set<Float> configuredFloats = parseFloatList(rule.custom_model_data.floats);
                    for (Float value : data.floats()) {
                        if (configuredFloats.contains(value)) {
                            modelColor = rule.custom_model_data.color;
                            break;
                        }
                    }
                }
                break;
            }
        }

        // The custom-model color takes priority over the item's general background.
        String selected = modelColor != null ? modelColor : background;
        if (selected != null && !selected.isBlank()) {
            context.fill(x, y, x + 16, y + 16, parseColor(selected, cfg.render.background_alpha));
        }
    }

    public static void renderEnchantmentIndicators(DrawContext context, ItemStack stack, int x, int y) {
        HighlighterConfig.Config cfg = HighlighterConfig.get();
        if (!cfg.enabled || stack == null || stack.isEmpty()) return;
        if (cfg.render == null || !cfg.render.inventory) return;
        if (cfg.enchantments == null || !cfg.enchantments.enabled) return;

        int sharpness = cfg.enchantments.sharpness
                ? getEnchantmentLevel(stack, Enchantments.SHARPNESS) : 0;
        int protection = cfg.enchantments.protection
                ? getEnchantmentLevel(stack, Enchantments.PROTECTION) : 0;

        // The intended rules use one enchantment border per item. Sharpness wins
        // only if a stack somehow contains both enchantments.
        int borderColor = sharpness > 0 ? sharpnessColor(sharpness)
                : protection > 0 ? protectionColor(protection) : 0;
        if (borderColor != 0) {
            int width = Math.max(1, Math.min(4, cfg.render.border_width));
            drawBorder(context, x, y, width, borderColor);
        }

        if (cfg.enchantments.fire_aspect
                && getEnchantmentLevel(stack, Enchantments.FIRE_ASPECT) > 0) {
            drawFireSparkle(context, x, y);
        }
    }

    private static int getEnchantmentLevel(ItemStack stack, RegistryKey<Enchantment> key) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) return 0;
        try {
            Registry<Enchantment> registry = client.world.getRegistryManager()
                    .getOrThrow(RegistryKeys.ENCHANTMENT);
            RegistryEntry<Enchantment> entry = registry.getEntry(key.getValue()).orElse(null);
            return entry == null ? 0 : EnchantmentHelper.getLevel(entry, stack);
        } catch (RuntimeException ignored) {
            // Avoid breaking inventory rendering if a server has an unusual registry.
            return 0;
        }
    }

    private static int sharpnessColor(int level) {
        return switch (level) {
            case 1 -> 0xFFFFFF55; // yellow
            case 2 -> 0xFFFFAA22; // yellow-orange
            case 3 -> 0xFFFF7711; // orange
            case 4 -> 0xFFFF3333; // red
            case 5 -> 0xFFCC1111; // deep red
            default -> 0xFFB04CFF; // level 6+
        };
    }

    private static int protectionColor(int level) {
        return switch (level) {
            case 1 -> 0xFF55FFFF; // cyan
            case 2 -> 0xFF55BBFF; // light blue
            case 3 -> 0xFF3377EE; // blue
            case 4 -> 0xFF2222AA; // deep blue
            default -> 0xFFB04CFF; // level 5+
        };
    }

    private static void drawBorder(DrawContext context, int x, int y, int width, int color) {
        context.fill(x, y, x + 16, y + width, color);
        context.fill(x, y + 16 - width, x + 16, y + 16, color);
        context.fill(x, y + width, x + width, y + 16 - width, color);
        context.fill(x + 16 - width, y + width, x + 16, y + 16 - width, color);
    }

    private static void drawFireSparkle(DrawContext context, int x, int y) {
        int gold = 0xFFFFD84D;
        int pale = 0xFFFFFFAA;
        // Small pixel-style sparkle in the top-right corner of the slot.
        context.fill(x + 13, y + 1, x + 15, y + 5, gold);
        context.fill(x + 11, y + 3, x + 16, y + 5, gold);
        context.fill(x + 13, y + 2, x + 14, y + 4, pale);
        context.fill(x + 12, y + 1, x + 13, y + 2, pale);
    }

    private static java.util.Set<Float> parseFloatList(String text) {
        java.util.Set<Float> values = new java.util.HashSet<>();
        for (String part : text.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) continue;
            try {
                values.add(Float.parseFloat(trimmed));
            } catch (NumberFormatException ignored) {
                System.err.println("[Hoplite Highlighter] Ignoring invalid CustomModelData float: " + trimmed);
            }
        }
        return values;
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
