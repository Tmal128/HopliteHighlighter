# Hoplite CustomModel Highlighter

Client-side Fabric mod for Minecraft 1.21.11. Highlights configured item slots in inventory screens only.

## Features
- Per-item background colors by item ID.
- Shared background color for a list of CustomModelData float values.
- Sharpness border: yellow → orange → red for levels I–V; purple for VI+.
- Protection border: cyan → blue for levels I–IV; purple for V+.
- Fire Aspect pixel sparkle in the top-right corner.
- Backgrounds and enchantment indicators render independently.
- No hotbar or in-world rendering.

## Config
File: `.minecraft/config/hoplite-custom-model-highlighter.json`

The first launch creates a default config with the requested examples: coal gray and diamond sword CustomModelData floats 1–4 red. Example structure:

```json
{
  "enabled": true,
  "items": [
    {
      "item": "minecraft:coal",
      "background": "#808080",
      "custom_model_data": { "floats": "", "color": null }
    },
    {
      "item": "minecraft:diamond_sword",
      "background": null,
      "custom_model_data": { "floats": "1,2,3,4", "color": "#FF3333" }
    }
  ],
  "enchantments": {
    "enabled": true,
    "sharpness": true,
    "protection": true,
    "fire_aspect": true
  },
  "render": {
    "inventory": true,
    "background_alpha": 90,
    "border_width": 2
  }
}
```

`custom_model_data.floats` is a single comma-separated string (for example `"1,2,3,4"`); every listed value shares `custom_model_data.color`. Spaces after commas are also accepted.

## Build
GitHub Actions workflow: **Build Fabric mod**. It uses Java 21 and Gradle 9.2.0 and uploads the JAR as `HopliteCustomModelHighlighter-JAR`.
