package ee.sinuperse8.lapisenchanting;

import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(LapisEnchanting.MOD_ID)
public final class LapisEnchanting {
    public static final String MOD_ID = "lapisenchanting";

    private static final Identifier LAPIS_ORE_LOOT =
            Identifier.fromNamespaceAndPath("minecraft", "blocks/lapis_ore");
    private static final Identifier DEEPSLATE_LAPIS_ORE_LOOT =
            Identifier.fromNamespaceAndPath("minecraft", "blocks/deepslate_lapis_ore");

    public LapisEnchanting(FMLJavaModLoadingContext context) {
        // The server menu must accept lapis blocks, not lapis lazuli.
        PlayerContainerEvent.Open.BUS.addListener(
                event -> replaceLapisSlot(event.getContainer())
        );

        // Replace both vanilla ore loot tables with a single-lapis drop.
        LootTableLoadEvent.BUS.addListener(this::onLootTableLoad);

        // The client has its own menu instance; update its slot before the screen is initialized.
        if (FMLEnvironment.dist == Dist.CLIENT) {
            LapisEnchantingClient.register();
        }
    }

    public static void replaceLapisSlot(AbstractContainerMenu menu) {
        if (!(menu instanceof EnchantmentMenu) || menu.slots.size() < 2) {
            return;
        }

        Slot oldSlot = menu.slots.get(1);
        if (oldSlot instanceof LapisBlockSlot) {
            return;
        }

        LapisBlockSlot newSlot = new LapisBlockSlot(oldSlot);
        newSlot.index = oldSlot.index;
        menu.slots.set(1, newSlot);
    }

    private void onLootTableLoad(LootTableLoadEvent event) {
        Identifier tableId = event.getName();
        if (!LAPIS_ORE_LOOT.equals(tableId) && !DEEPSLATE_LAPIS_ORE_LOOT.equals(tableId)) {
            return;
        }

        LootTable singleLapis = LootTable.lootTable()
                .setParamSet(LootContextParamSets.BLOCK)
                .withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(Items.LAPIS_LAZULI)))
                .build();

        event.setTable(singleLapis);
    }

    private static final class LapisBlockSlot extends Slot {
        private LapisBlockSlot(Slot original) {
            super(original.container, original.getContainerSlot(), original.x, original.y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.is(Items.LAPIS_BLOCK);
        }
    }
}
