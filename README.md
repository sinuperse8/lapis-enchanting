# Lapis Enchanting

A Minecraft Forge mod for **Minecraft 26.2 / Forge 65.1.x**.

## Gameplay changes

- **Lapis ore:** lapis ore and deepslate lapis ore always drop exactly **1 lapis lazuli**. Fortune does not increase the amount. Silk Touch also produces the single lapis lazuli drop.
- **Lapis payment:** the enchanting table accepts **lapis blocks only**. Lapis lazuli cannot be inserted, including through quick-move. The three offer buttons consume 1, 2, or 3 lapis blocks respectively.
- **Evil enchanting progression:** ordinary bookshelves do not power the table. You must fill **all 15 vanilla bookshelf positions** with one matching block type. Keep the normal one-block gap between the table and those blocks clear.

### Resource-block tiers

| Complete 15-block ring | Enchanting power | Actual enchantments applied |
| --- | ---: | --- |
| 15 iron blocks | **15** | Enchantments selected by Minecraft are set to **level I** |
| 15 diamond blocks | **20** | Enchantments selected by Minecraft are set to **level II**, with a **10% chance** for level III (capped by each enchantment's own maximum) |
| 15 netherite blocks | **30** | Compatible normal enchanting-table enchantments for the item are added at their **maximum level** |

Enchanting power is used to generate the offers. It is separate from the player's XP-level price displayed by the table. The diamond 10% level-III roll is made once per completed enchanting action. Snow, carpet, grass, and other blocks inside the ring do not affect the ring check.

For netherite, mutually exclusive enchantments cannot all be placed together (for example, Fortune and Silk Touch). The mod keeps Minecraft's selected enchantments, raises them to maximum, then adds other compatible enchantments from the normal enchanting-table pool at maximum level.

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
