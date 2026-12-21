
package net.wehbi.backpack;

import java.util.Arrays;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class BackpackManager {

    private final JavaPlugin plugin;

    public BackpackManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public Inventory createBackpack(Player player, BackpackTier tier) {
        String path = "backpacks." + player.getUniqueId() + ".items";

        Inventory inventory = Bukkit.createInventory(
                null,
                tier.getSlots(),
                "WEHBI BACKPACK - " + tier.getDisplayName()
        );

        Object stored = plugin.getConfig().get(path);

        if (stored instanceof java.util.List<?> items) {
            for (int i = 0; i < Math.min(items.size(), tier.getSlots()); i++) {
                Object item = items.get(i);

                if (item instanceof ItemStack stack) {
                    inventory.setItem(i, stack);
                }
            }
        }

        return inventory;
    }

    public void saveBackpack(Player player, Inventory inventory) {
        String path = "backpacks." + player.getUniqueId() + ".items";

        plugin.getConfig().set(
                path,
                Arrays.asList(inventory.getContents())
        );

        plugin.saveConfig();
    }

    public void upgradeBackpack(
            Player player,
            BackpackTier oldTier,
            BackpackTier newTier
    ) {
        Inventory oldBackpack = createBackpack(player, oldTier);

        Inventory newBackpack = Bukkit.createInventory(
                null,
                newTier.getSlots(),
                "WEHBI BACKPACK - " + newTier.getDisplayName()
        );

        ItemStack[] oldItems = oldBackpack.getContents();

        for (int i = 0; i < oldItems.length; i++) {
            newBackpack.setItem(i, oldItems[i]);
        }

        saveBackpack(player, newBackpack);
    }
}
