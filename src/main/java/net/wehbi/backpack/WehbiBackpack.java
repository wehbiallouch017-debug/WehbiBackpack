
package net.wehbi.backpack;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;

public class WehbiBackpack extends JavaPlugin implements Listener {

    private BackpackManager backpackManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        backpackManager = new BackpackManager(this);
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("WEHBI BACKPACK gestartet!");
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (!command.getName().equalsIgnoreCase("backpack")) {
            return false;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Nur Spieler können das benutzen!");
            return true;
        }

        BackpackTier tier = BackpackTier.COPPER;

        Inventory backpack = backpackManager.createBackpack(player, tier);

        player.openInventory(backpack);
        return true;
    }

    @EventHandler
    public void onBackpackClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        Inventory inventory = event.getInventory();

        if (ChatColor.stripColor(inventory.getViewers().isEmpty()
                ? "" : player.getOpenInventory().getTitle())
                .startsWith("WEHBI BACKPACK")) {
            backpackManager.saveBackpack(player, inventory);
        }
    }
}
