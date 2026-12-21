
package net.wehbi.backpack;

import java.util.ArrayList;
import java.util.List;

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

    private String getPath(Player player, BackpackTier tier) {
        return "backpacks."
                + player.getUniqueId()
                + "."
                + tier.name().toLowerCase()
                + ".items";
    }

    public Inventory createBackpack(Player player, BackpackTier tier) {

        String path = getPath(player, tier);

        Inventory inventory = Bukkit.createInventory(
                null,
                tier.getSlots(),
                "WEHBI BACKPACK - " + tier.getDisplayName()
        );

        List<ItemStack> items =
                plugin.getConfig().getItemStackList(path);

        for (int i = 0; i < Math.min(items.size(), tier.getSlots()); i++) {
            inventory.setItem(i, items.get(i));
        }

        return inventory;
    }

    public void saveBackpack(
            Player player,
            Inventory inventory,
            BackpackTier tier
    ) {
        if (player == null) {
            return;
        }

        String path = getPath(player, tier);
        List<ItemStack> items = new ArrayList<>();

        for (ItemStack item : inventory.getContents()) {
            items.add(item == null ? null : item.clone());
        }

        plugin.getConfig().set(path, items);
        plugin.saveConfig();
    }

    public boolean upgradeBackpack(
            Player player,
            BackpackTier oldTier,
            BackpackTier newTier
    ) {
        String oldPath = getPath(player, oldTier);
        String newPath = getPath(player, newTier);

        Inventory oldInventory = createBackpack(player, oldTier);
        Inventory newInventory = createBackpack(player, newTier);

        for (ItemStack item : oldInventory.getContents()) {
            if (item != null) {
                if (newInventory.addItem(item.clone()).size() > 0) {
                    return false;
                }
            }
        }

        List<ItemStack> items = new ArrayList<>();

        for (ItemStack item : newInventory.getContents()) {
            items.add(item == null ? null : item.clone());
        }

        plugin.getConfig().set(newPath, items);
        plugin.getConfig().set(oldPath, null);
        plugin.saveConfig();

        return true;
    }
}
