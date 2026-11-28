# Hoplite CustomModel Highlighter — clean GitHub Actions project

**Target:** Minecraft Java 1.21.11 / Fabric / Java 21  
**Build:** GitHub Actions; Java does not need to be installed on your PC.

## Create a NEW GitHub repository

1. Download and extract this ZIP on your PC.
2. On GitHub, create a new empty repository, for example `HopliteCustomModelHighlighter`.
   - Do not add a README, `.gitignore`, or license during repository creation.
3. Open the extracted folder.
4. Upload the **contents inside** this folder to the new repository root (not the ZIP itself).
   - Important: include the hidden `.github` folder. On Windows File Explorer, enable **View → Show → Hidden items** if needed.
   - The repository must contain `.github/workflows/build.yml` at exactly that path.
   - The repository root should also contain `build.gradle`, `settings.gradle`, and `gradle.properties`.
5. Commit the uploaded files to the `main` branch.
6. Open **Actions** → **Build Fabric mod**. The workflow should start automatically after the commit. If not, choose **Run workflow**.
7. When the run finishes with a green check, open it and download the artifact named **HopliteCustomModelHighlighter-JAR**.
8. Extract the downloaded artifact and put the `.jar` in your Minecraft `mods` folder.

## Why this is a fresh project

The source uses Fabric/Yarn class names (`DrawContext`, `HandledScreen`, `net.minecraft.screen.slot.Slot`).
Do not copy old source files into this repository. In particular, do not add an old
`AbstractContainerScreenMixin.java` that imports Mojang-mapped classes such as `GuiGraphics`.

## Configuration

After the mod starts once, edit:
`.minecraft/config/hoplite-custom-model-highlighter.json`

The included default config is only an example. The current source scaffold supports:
- item-ID background rules;
- CustomModelData float-list background rules;
- inventory/container-slot rendering only. The hotbar/HUD mixin has been removed, so the mod does not draw highlights outside inventory screens.

**Not implemented yet:** Sharpness/Protection colored borders and the Fire Aspect sparkle.
The project is a development scaffold, not a finished release. GitHub Actions must succeed
before installing the JAR. If the build fails, send the complete log from the first compiler
error onward.
