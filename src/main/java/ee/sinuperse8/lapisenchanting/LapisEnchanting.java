package ee.sinuperse8.lapisenchanting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.enchanting.EnchantmentLevelSetEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Gameplay rules:
 * - Lapis ore always drops one lapis lazuli.
 * - Enchanting consumes lapis blocks.
 * - A 5x5 perimeter ring (one entrance gap) of resource blocks controls offers.
 * - The tier also controls the actual enchantment levels written to the item.
 */
@Mod(LapisEnchanting.MOD_ID)
public final class LapisEnchanting {
    public static final String MOD_ID = "lapisenchanting";

    private static final Map<UUID, ItemStack> LAST_TABLE_ITEMS = new HashMap<>();
    private static final Map<UUID, Map<Holder<Enchantment>, Integer>> LAST_ENCHANTMENTS = new HashMap<>();

    public LapisEnchanting(FMLJavaModLoadingContext context) {
        EnchantmentLevelSetEvent.BUS.addListener(LapisEnchanting::onEnchantmentLevelSet);
        TickEvent.PlayerTickEvent.Post.BUS.addListener(LapisEnchanting::onPlayerTick);
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(
                event -> clearPlayerState(event.getEntity().getUUID())
        );
    }

    /**
     * Sets enchanting power used to generate the table offers.
     * This is separate from the player's XP-level price shown by the GUI.
     */
    private static void onEnchantmentLevelSet(EnchantmentLevelSetEvent event) {
        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }

        int tier = getRingTier(level, event.getPos());
        switch (tier) {
            case 3 -> event.setEnchantLevel(30); // Netherite
            case 2 -> event.setEnchantLevel(20); // Diamond
            case 1 -> event.setEnchantLevel(15); // Iron
            default -> event.setEnchantLevel(0);
        }
    }

    /**
     * Forge 26.2 has no post-enchant event with the resulting stack.
     * Detect the enchanted item in an open EnchantmentMenu and adjust it.
     */
    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (event.side() != LogicalSide.SERVER) {
            return;
        }

        Player player = event.player();
        UUID playerId = player.getUUID();

        if (!(player.containerMenu instanceof EnchantmentMenu menu)) {
            clearPlayerState(playerId);
            return;
        }

        ItemStack current = menu.getSlot(0).getItem();
        if (current.isEmpty()) {
            clearPlayerState(playerId);
            return;
        }

        Map<Holder<Enchantment>, Integer> currentEnchantments = snapshotEnchantments(current);
        ItemStack previous = LAST_TABLE_ITEMS.get(playerId);
        Map<Holder<Enchantment>, Integer> previousEnchantments = LAST_ENCHANTMENTS.get(playerId);

        boolean sameInputItem = previous != null
                && ItemStack.isSameItem(previous, current)
                && previous.getCount() == current.getCount()
                && previous.getDamageValue() == current.getDamageValue();

        if (sameInputItem
                && previousEnchantments != null
                && !previousEnchantments.equals(currentEnchantments)) {
            int tier = findNearbyRingTier(player);
            if (tier > 0) {
                applyTierEnchantments(player.level(), current, player, tier);
                menu.broadcastChanges();
                currentEnchantments = snapshotEnchantments(current);
            }
        }

        LAST_TABLE_ITEMS.put(playerId, current.copy());
        LAST_ENCHANTMENTS.put(playerId, currentEnchantments);
    }

    private static Map<Holder<Enchantment>, Integer> snapshotEnchantments(ItemStack stack) {
        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        Map<Holder<Enchantment>, Integer> result = new HashMap<>();
        for (Holder<Enchantment> holder : enchantments.keySet()) {
            result.put(holder, enchantments.getLevel(holder));
        }
        return Map.copyOf(result);
    }

    private static void clearPlayerState(UUID playerId) {
        LAST_TABLE_ITEMS.remove(playerId);
        LAST_ENCHANTMENTS.remove(playerId);
    }

    /**
     * 1 = iron, 2 = diamond, 3 = netherite, 0 = no complete matching ring.
     * The opening is the centre block of the +Z side, matching the picture.
     */
    private static int getRingTier(Level level, BlockPos tablePos) {
        int ironBlocks = 0;
        int diamondBlocks = 0;
        int netheriteBlocks = 0;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (Math.max(Math.abs(dx), Math.abs(dz)) != 2) {
                    continue;
                }
                if (dx == 0 && dz == 2) {
                    continue;
                }

                BlockPos ringPos = tablePos.offset(dx, 0, dz);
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

        if (netheriteBlocks == 15) {
            return 3;
        }
        if (diamondBlocks == 15) {
            return 2;
        }
        if (ironBlocks == 15) {
            return 1;
        }
        return 0;
    }

    /**
     * Menu access only exists while the player is within reach of its table.
     * This search is only done after an enchantment change, not every tick.
     */
    private static int findNearbyRingTier(Player player) {
        Level level = player.level();
        BlockPos playerPos = player.blockPosition();

        for (int dy = -5; dy <= 5; dy++) {
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -8; dz <= 8; dz++) {
                    BlockPos candidate = playerPos.offset(dx, dy, dz);
                    if (level.getBlockState(candidate).is(Blocks.ENCHANTING_TABLE)) {
                        int tier = getRingTier(level, candidate);
                        if (tier > 0) {
                            return tier;
                        }
                    }
                }
            }
        }
        return 0;
    }

    /**
     * Iron: chosen enchantments become level I.
     * Diamond: chosen enchantments become level II, with a 10% level-III roll.
     * Netherite: chosen enchantments are maxed, then all other compatible
     * normal enchanting-table enchantments for this item are added at max.
     */
    private static void applyTierEnchantments(Level level, ItemStack stack, Player player, int tier) {
        int requestedLevel = switch (tier) {
            case 1 -> 1;
            case 2 -> player.getRandom().nextFloat() < 0.10F ? 3 : 2;
            default -> Integer.MAX_VALUE;
        };

        var enchantmentRegistry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var tableEnchantments = enchantmentRegistry.get(EnchantmentTags.IN_ENCHANTING_TABLE);

        EnchantmentHelper.updateEnchantments(stack, mutable -> {
            List<Holder<Enchantment>> selected = new ArrayList<>(mutable.keySet());

            for (Holder<Enchantment> holder : selected) {
                int targetLevel = tier == 3
                        ? holder.value().getMaxLevel()
                        : Math.min(requestedLevel, holder.value().getMaxLevel());
                targetLevel = Math.max(holder.value().getMinLevel(), targetLevel);
                mutable.set(holder, targetLevel);
            }

            if (tier != 3 || tableEnchantments.isEmpty()) {
                return;
            }

            for (Holder<Enchantment> candidate : tableEnchantments.get()) {
                if (!candidate.value().isPrimaryItem(stack) || selected.contains(candidate)) {
                    continue;
                }

                boolean compatible = true;
                for (Holder<Enchantment> alreadySelected : selected) {
                    if (!Enchantment.areCompatible(candidate, alreadySelected)) {
                        compatible = false;
                        break;
                    }
                }

                if (compatible) {
                    mutable.set(candidate, candidate.value().getMaxLevel());
                    selected.add(candidate);
                }
            }
        });
    }
}
