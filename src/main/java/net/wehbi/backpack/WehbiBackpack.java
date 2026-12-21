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
    private final Map<UUID, BackpackTier> openBackpackTiers = new HashMap<>();

    @Override
    public void onEnable() {getServer().getPluginManager().registerEvents(
        new BackpackListener(this), thisgetServer().getPluginManager().registerEvents(
        new BackpackUpgradeListener(this), this
);
);

getServer().getPluginManager().registerEvents(
        new BackpackUpgradeListener(this), this
);

        saveDefaultConfig();

        backpackManager = new BackpackManager(this);

        BackpackCrafting backpackCrafting = new BackpackCrafting(this);
        backpackCrafting.registerRecipes();

        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(
                new BackpackListener(this), this
        );

        getLogger().info("WEHBI BACKPACK gestartet!");
    }

    public void openBackpack(Player player, BackpackTier tier) {

        Inventory backpack = backpackManager.createBackpack(player, tier);

        UUID uuid = player.getUniqueId();

        openBackpacks.put(uuid, backpack);
        openBackpackTiers.put(uuid, tier);

        player.openInventory(backpack);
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

        openBackpack(player, BackpackTier.COPPER);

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

            BackpackTier tier = openBackpackTiers.get(uuid);

            if (tier != null) {
                backpackManager.saveBackpack(player, backpack, tier);
            }

            openBackpacks.remove(uuid);
            openBackpackTiers.remove(uuid);
        }
    }

    @Override
    public void onDisable() {

        for (Map.Entry<UUID, Inventory> entry :
                new HashMap<>(openBackpacks).entrySet()) {

            UUID uuid = entry.getKey();
            Player player = getServer().getPlayer(uuid);
            BackpackTier tier = openBackpackTiers.get(uuid);

            if (player != null && tier != null) {
                backpackManager.saveBackpack(player, entry.getValue(), tier);
            }
        }

        getLogger().info("WEHBI BACKPACK beendet!");
    }
}
