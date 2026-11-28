package dev.hoplite.highlighter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class HighlighterConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir()
            .resolve("hoplite-custom-model-highlighter.json");
    private static Config config = Config.defaults();

    private HighlighterConfig() {}

    public static void load() {
        try {
            if (Files.notExists(FILE)) {
                Files.createDirectories(FILE.getParent());
                save();
                return;
            }
            Config loaded = GSON.fromJson(Files.readString(FILE), Config.class);
            config = loaded == null ? Config.defaults() : loaded;
        } catch (IOException | JsonParseException ex) {
            System.err.println("[Hoplite Highlighter] Could not read config: " + ex.getMessage());
            config = Config.defaults();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(config));
        } catch (IOException ex) {
            System.err.println("[Hoplite Highlighter] Could not save config: " + ex.getMessage());
        }
    }

    public static Config get() {
        return config;
    }

    public static final class Config {
        public boolean enabled = true;
        public List<ItemRule> items = new ArrayList<>();
        public EnchantmentSettings enchantments = new EnchantmentSettings();
        public RenderSettings render = new RenderSettings();

        static Config defaults() {
            Config c = new Config();
            ItemRule coal = new ItemRule();
            coal.item = "minecraft:coal";
            coal.background = "#FFFF00";
            c.items.add(coal);

            ItemRule sword = new ItemRule();
            sword.item = "minecraft:diamond_sword";
            sword.custom_model_data.floats = List.of(1.0f, 2.0f, 3.0f, 10.0f, 11.0f);
            sword.custom_model_data.color = "#FF5555";
            c.items.add(sword);
            return c;
        }
    }

    public static final class ItemRule {
        public String item;
        public String background;
        public CustomModelRule custom_model_data = new CustomModelRule();
    }

    public static final class CustomModelRule {
        public List<Float> floats = new ArrayList<>();
        public String color;
    }

    public static final class EnchantmentSettings {
        public boolean enabled = true;
        public boolean sharpness = true;
        public boolean protection = true;
        public boolean fire_aspect = true;
    }

    public static final class RenderSettings {
        public boolean inventory = true;
        public int background_alpha = 90;
        public int border_width = 2;
    }
}
