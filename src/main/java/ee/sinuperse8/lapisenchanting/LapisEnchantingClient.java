package ee.sinuperse8.lapisenchanting;

import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraftforge.client.event.ScreenEvent;

public final class LapisEnchantingClient {
    private LapisEnchantingClient() {
    }

    public static void register() {
        ScreenEvent.Init.Pre.BUS.addListener(event -> {
            if (event.getScreen() instanceof EnchantmentScreen screen) {
                LapisEnchanting.replaceLapisSlot(screen.getMenu());
            }
        });
    }
}
