# CustomMinecraft (Fabric 1.21)

CustomMinecraft is a Fabric client mod that lets you customize core UI elements without editing game files.

## What You Can Customize

- Window title
- Loading overlay text
- Title screen button layout and labels
- Optional custom title-screen background image
- In-game watermark text and position

## In-Game Config

Open the title screen and click `CustomMC Config`.

From there, you can:
- Enable/disable custom title menu behavior
- Edit and drag menu buttons in the visual menu editor
- Choose a custom background image file from disk
- Configure watermark text, position, and offsets

Config is stored at:
- `config/customminecraft.json`

## Build

```bash
./gradlew build
```

Output jar:
- `build/libs/`

## Install

1. Install Fabric Loader for Minecraft 1.21.
2. Put the built jar into `.minecraft/mods`.
3. Start the game with the Fabric profile.
