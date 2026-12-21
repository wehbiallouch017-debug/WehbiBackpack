
package net.wehbi.backpack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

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

    private final Map<UUID, Inventory> openBackpacks = new HashMap<>();

    @Override
    public void onEnable() {BackpackCrafting backpackCrafting = new BackpackCrafting(this);
backpackCrafting.registerRecipes();public void onEnable() {

    saveDefaultConfig();

    backpackManager = new BackpackManager(this);

    BackpackCrafting backpackCrafting = new BackpackCrafting(this);
    backpackCrafting.registerRecipes();

    getServer().getPluginManager().registerEvents(this, this);
}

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

        Inventory backpack = backpackManager.createBackpack(
                player,
                BackpackTier.COPPER
        );

        openBackpacks.put(player.getUniqueId(), backpack);

        player.openInventory(backpack);

        return true;
    }

    @EventHandler
    public void onBackpackClose(InventoryCloseEvent event) {

        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        UUID uuid = player.getUniqueId();

        Inventory backpack = openBackpacks.get(uuid);

        if (backpack == event.getInventory()) {

            backpackManager.saveBackpack(player, backpack);

            openBackpacks.remove(uuid);
        }
    }

    @Override
    public void onDisable() {

        for (Map.Entry<UUID, Inventory> entry : openBackpacks.entrySet()) {

            Player player = getServer().getPlayer(entry.getKey());

            if (player != null) {
                backpackManager.saveBackpack(player, entry.getValue());
            }
        }

        getLogger().info("WEHBI BACKPACK gespeichert und beendet!");
    }
}
