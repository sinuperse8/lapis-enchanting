# Lapis Enchanting

A small Minecraft Forge mod for **Minecraft 26.2 / Forge 65.1.0** (compatible with later 65.1.x builds).

## Gameplay changes

- **Lapis ore:** lapis ore and deepslate lapis ore always drop exactly **1 lapis lazuli**. Fortune does not increase the amount. Silk Touch also produces the single lapis lazuli drop.
- **Enchanting table:** the lapis payment slot accepts **lapis blocks only**. Lapis lazuli cannot be inserted, including through quick-move.
- Vanilla enchanting choices, bookshelf rules, and XP-level costs remain unchanged. The three enchantment buttons consume 1, 2, or 3 lapis blocks respectively.

The enchanting fuel rule uses Forge's `forge:enchanting_fuels` item tag, rather than replacing menu slots at runtime. Both ore drops use normal Minecraft 26.2 loot-table data files.

## Compatibility

- Minecraft **26.2**
- Minecraft Forge **65.1.0 or newer in the 65.1.x line**
- Java **25**

## Build

On Windows:

```powershell
.\gradlew.bat build
```

On Linux/macOS:

```sh
./gradlew build
```

The JAR is created in `build/libs/`.

## Download the built JAR

Every push and pull request runs the GitHub Actions build. Open the repository's **Actions** tab, select the latest successful **Build Lapis Enchanting** run, and download the artifact named:

`lapis-enchanting-minecraft-26.2-forge-65.1.0`

Extract the ZIP and put the `.jar` in your Minecraft instance's `mods` folder. This build is intended for Minecraft 26.2 and works with your Forge 65.1.3 setup.
