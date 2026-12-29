package ee.sinuperse8.lapisenchanting;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EnchantingTableBlock;
import net.minecraftforge.event.enchanting.EnchantmentLevelSetEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Gameplay rules:
 * - Lapis ore always drops one lapis lazuli.
 * - Enchanting consumes lapis blocks.
 * - A complete ring of iron, diamond, or netherite blocks controls enchantment power.
 */
@Mod(LapisEnchanting.MOD_ID)
public final class LapisEnchanting {
    public static final String MOD_ID = "lapisenchanting";

    public LapisEnchanting(FMLJavaModLoadingContext context) {
        // Datapack resources are automatically discovered from this mod's resources.
        EnchantmentLevelSetEvent.BUS.addListener(LapisEnchanting::onEnchantmentLevelSet);
    }

    private static void onEnchantmentLevelSet(EnchantmentLevelSetEvent event) {
        Level level = event.getLevel();

        // The server decides the offer power; the resulting menu data is synced to the client.
        if (level.isClientSide()) {
            return;
        }

        int requiredBlocks = EnchantingTableBlock.BOOKSHELF_OFFSETS.size();
        int ironBlocks = 0;
        int diamondBlocks = 0;
        int netheriteBlocks = 0;

        for (BlockPos offset : EnchantingTableBlock.BOOKSHELF_OFFSETS) {
            BlockPos blockPos = event.getPos().offset(offset);
            BlockPos gapPos = event.getPos().offset(
                    offset.getX() / 2,
                    offset.getY(),
                    offset.getZ() / 2
            );

            // Keep the normal one-block gap between the enchanting table and the structure.
            if (!level.getBlockState(gapPos).is(BlockTags.ENCHANTMENT_POWER_TRANSMITTER)) {
                continue;
            }

            var state = level.getBlockState(blockPos);
            if (state.is(Blocks.IRON_BLOCK)) {
                ironBlocks++;
            } else if (state.is(Blocks.DIAMOND_BLOCK)) {
                diamondBlocks++;
            } else if (state.is(Blocks.NETHERITE_BLOCK)) {
                netheriteBlocks++;
            }
        }

        // Every one of the 15 vanilla bookshelf positions must use the same material.
        if (netheriteBlocks == requiredBlocks) {
            event.setEnchantLevel(30); // Maximum vanilla enchanting-table power.
        } else if (diamondBlocks == requiredBlocks) {
            event.setEnchantLevel(level.getRandom().nextFloat() < 0.10F ? 3 : 2);
        } else if (ironBlocks == requiredBlocks) {
            event.setEnchantLevel(level.getRandom().nextFloat() < 0.40F ? 2 : 1);
        } else {
            // Ordinary bookshelves and incomplete/mixed structures do not grant offers.
            event.setEnchantLevel(0);
        }
    }
}
