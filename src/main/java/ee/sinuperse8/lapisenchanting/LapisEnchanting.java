package ee.sinuperse8.lapisenchanting;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.enchanting.EnchantmentLevelSetEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Gameplay rules:
 * - Lapis ore always drops one lapis lazuli.
 * - Enchanting consumes lapis blocks.
 * - A 5x5 perimeter ring (one entrance gap) of metal/gem blocks controls power.
 */
@Mod(LapisEnchanting.MOD_ID)
public final class LapisEnchanting {
    public static final String MOD_ID = "lapisenchanting";

    public LapisEnchanting(FMLJavaModLoadingContext context) {
        EnchantmentLevelSetEvent.BUS.addListener(LapisEnchanting::onEnchantmentLevelSet);
    }

    private static void onEnchantmentLevelSet(EnchantmentLevelSetEvent event) {
        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }

        int ironBlocks = 0;
        int diamondBlocks = 0;
        int netheriteBlocks = 0;

        // Match the supplied top-down design: a 5x5 outer ring with the
        // middle block of the near/bottom side left open as the entrance.
        // Count each of the 15 positions once. Blocks may sit level with
        // the table or one block above it.
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != 2) {
                    continue;
                }
                if (dx == 0 && dz == 2) {
                    continue;
                }

                BlockPos ringPos = event.getPos().offset(dx, 0, dz);
                var state = level.getBlockState(ringPos);
                if (state.isAir()) {
                    state = level.getBlockState(ringPos.above());
                }

                if (state.is(Blocks.IRON_BLOCK)) {
                    ironBlocks++;
                } else if (state.is(Blocks.DIAMOND_BLOCK)) {
                    diamondBlocks++;
                } else if (state.is(Blocks.NETHERITE_BLOCK)) {
                    netheriteBlocks++;
                }
            }
        }

        // Do not inspect or require clearing the inner gap: snow layers,
        // carpet, grass, and other harmless decoration there are ignored.
        if (netheriteBlocks == 15) {
            // Netherite provides the maximum vanilla enchanting-table power.
            event.setEnchantLevel(30);
        } else if (diamondBlocks == 15) {
            // Usually power 20; a 10% roll upgrades this offer to power 30.
            event.setEnchantLevel(level.getRandom().nextFloat() < 0.10F ? 30 : 20);
        } else if (ironBlocks == 15) {
            // Iron provides a steady mid-tier enchanting power.
            event.setEnchantLevel(15);
        } else {
            event.setEnchantLevel(0);
        }
    }
}
