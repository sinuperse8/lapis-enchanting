package ee.sinuperse8.lapisenchanting;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * The gameplay rules are supplied by the mod's 26.2 datapack resources:
 * - forge:enchanting_fuels contains only minecraft:lapis_block
 * - both lapis ore loot tables contain exactly one lapis lazuli item
 */
@Mod(LapisEnchanting.MOD_ID)
public final class LapisEnchanting {
    public static final String MOD_ID = "lapisenchanting";

    public LapisEnchanting(FMLJavaModLoadingContext context) {
        // Datapack resources are automatically discovered from this mod's resources.
    }
}
