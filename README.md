# Lapis Enchanting

A Minecraft Forge mod for **Minecraft 26.2 / Forge 65.1.x**.

## Gameplay changes

- **Lapis ore:** lapis ore and deepslate lapis ore always drop exactly **1 lapis lazuli**. Fortune does not increase the amount. Silk Touch also produces the single lapis lazuli drop.
- **Lapis payment:** the enchanting table accepts **lapis blocks only**. Lapis lazuli cannot be inserted, including through quick-move. The three offer buttons consume 1, 2, or 3 lapis blocks respectively.
- **Evil enchanting progression:** ordinary bookshelves do not power the table. You must fill **all 15 vanilla bookshelf positions** with one matching block type. Keep the normal one-block gap between the table and those blocks clear.

### Resource-block tiers

| Complete 15-block ring | Each offer's enchanting power |
| --- | --- |
| 15 iron blocks | **40% chance** of power 2; otherwise power 1 |
| 15 diamond blocks | **90% chance** of power 2; **10% chance** of power 3 |
| 15 netherite blocks | **Guaranteed power 30**, the maximum vanilla enchanting-table power |

The iron and diamond chances are rolled independently for each of the three offer slots. Mixed materials, incomplete rings, regular bookshelves, or blocked gaps do not activate a tier.

**Note about “max”:** netherite guarantees the table's maximum vanilla power value (30). Minecraft still chooses compatible enchantments and their levels using its normal random enchanting algorithm; this does not force every possible enchantment on an item to its absolute maximum level.

The block tiers use Forge's `EnchantmentLevelSetEvent`; the lapis payment rule uses the `forge:enchanting_fuels` item tag. The ore drops use normal Minecraft 26.2 loot-table resources.

## Compatibility

- Minecraft **26.2**
- Minecraft Forge **65.1.x**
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

Extract the ZIP and put the `.jar` in your Minecraft instance's `mods` folder. This build is intended for Minecraft 26.2 and works with Forge 65.1.3.
