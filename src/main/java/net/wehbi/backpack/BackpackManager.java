
package net.wehbi.backpack;

import java.util.Arrays;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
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
        String path = "backpacks." + player.getUniqueId();

        Inventory inventory = Bukkit.createInventory(
                null,
                tier.getSlots(),
                "WEHBI BACKPACK - " + tier.getDisplayName()
        );

        ItemStack[] items = plugin.getConfig().getList(
                path + ".items",
                Arrays.asList(new ItemStack[tier.getSlots()])
        ).toArray(new ItemStack[0]);

        for (int i = 0; i < Math.min(items.length, tier.getSlots()); i++) {
            inventory.setItem(i, items[i]);
        }

        return inventory;
    }

    public void saveBackpack(Player player, Inventory inventory) {
        String path = "backpacks." + player.getUniqueId();

        plugin.getConfig().set(
                path + ".items",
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

        newBackpack.setContents(
                Arrays.copyOf(oldBackpack.getContents(), newTier.getSlots())
        );

        saveBackpack(player, newBackpack);
    }
}

