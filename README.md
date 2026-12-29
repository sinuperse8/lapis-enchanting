# Lapis Enchanting

A small Minecraft Forge mod for **Minecraft 26.2 / Forge 65.1.0**.

## Gameplay changes

- **Lapis ore:** both lapis ore and deepslate lapis ore drop exactly **1 lapis lazuli**. Fortune does not increase the amount. Silk Touch also produces the single lapis lazuli drop.
- **Enchanting table:** the lapis payment slot accepts **lapis blocks only**. Lapis lazuli cannot be inserted.
- The vanilla enchanting menu, enchantment choices, bookshelf rules, and XP-level costs remain unchanged. As in vanilla, the three buttons consume 1, 2, or 3 payment items respectively — here, those items are lapis blocks.

To place a block in the payment slot, drag or click it into the lapis slot. (The vanilla quick-move shortcut is unchanged.)

## Compatibility

- Minecraft **26.2**
- Minecraft Forge **65.1.0**
- Java **25**

## Build

On Windows:

```powershell
.gradlew.bat build
```

On Linux/macOS:

```sh
./gradlew build
```

The JAR is created in `build/libs/`.

## Download the built JAR

Every push and pull request runs the GitHub Actions build. Open the repository's **Actions** tab, select the latest successful **Build Lapis Enchanting** run, and download the artifact named:

`lapis-enchanting-minecraft-26.2-forge-65.1.0`

Extract the ZIP and put the `.jar` in your Minecraft instance's `mods` folder. Install the matching Forge 65.1.0 profile first.
