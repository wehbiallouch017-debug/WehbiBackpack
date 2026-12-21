
package net.wehbi.backpack;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WehbiBackpack extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("WEHBI BACKPACK wurde gestartet!");
    }

    @Override
    public void onDisable() {
        getLogger().info("WEHBI BACKPACK wurde beendet!");
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (command.getName().equalsIgnoreCase("backpack")) {

            if (!(sender instanceof Player player)) {
                sender.sendMessage("Dieser Befehl ist nur für Spieler!");
                return true;
            }

            player.sendMessage("§6§lWEHBI BACKPACK");
            player.sendMessage("§eDein Rucksack wird bald verfügbar sein!");

            return true;
        }

        return false;
    }
}


        package net.wehbi.backpack;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class WehbiBackpack extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("WEHBI BACKPACK wurde gestartet!");
    }

    @Override
    public void onDisable() {
        getLogger().info("WEHBI BACKPACK wurde beendet!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command,
                             String label, String[] args) {
        if (command.getName().equalsIgnoreCase("backpack")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Nur Spieler können diesen Befehl benutzen!");
                return true;
            }

            player.sendMessage("§6§lWEHBI BACKPACK");
            player.sendMessage("§eDein Rucksack kommt bald!");
            return true;
        }
        return false;
    }
}

, String[] args) {
        if (command.getName().equalsIgnoreCase("backpack")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Nur Spieler können diesen Befehl benutzen!");
                return true;
            }

            player.sendMessage("§6§lWEHBI BACKPACK");
            player.sendMessage("§eDein Rucksack kommt bald!");
            return true;
        }
        return false;
    }
}


    @Override
    public void onEnable() {

package net.wehbi.backpack;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;

public class WehbiBackpack extends JavaPlugin {

    @Override
    public void onEnable() {
        getLogger().info("WEHBI BACKPACK gestartet!");
    }

    @Override
    public boolean onCommand(
            CommandSender sender,
            Command command,
            String label,
            String[] args
    ) {
        if (command.getName().equalsIgnoreCase("backpack")) {

            if (!(sender instanceof Player player)) {
                sender.sendMessage("Nur Spieler können das benutzen!");
                return true;
            }

            Inventory backpack = Bukkit.createInventory(
                    null,
                    9,
                    ChatColor.GOLD + "WEHBI BACKPACK - Kupfer"
            );

            player.openInventory(backpack);
            return true;
        }

        return false;
    }
}

package net.wehbi.backpack;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

public class WehbiBackpack extends JavaPlugin implements Listener {

    private final Map<UUID, Inventory> backpacks = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("WEHBI BACKPACK gestartet!");
    }

    @Override
    public void onDisable() {
        for (Map.Entry<UUID, Inventory> entry : backpacks.entrySet()) {
            saveBackpack(entry.getKey(), entry.getValue());
        }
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

        UUID uuid = player.getUniqueId();

        Inventory backpack = Bukkit.createInventory(
                null,
                9,
                ChatColor.GOLD + "WEHBI BACKPACK - Kupfer"
        );

        List<?> stored = getConfig().getList("backpacks." + uuid);

        if (stored != null) {
            for (int i = 0; i < Math.min(9, stored.size()); i++) {
                Object item = stored.get(i);
                if (item instanceof ItemStack stack) {
                    backpack.setItem(i, stack);
                }
            }
        }

        backpacks.put(uuid, backpack);
        player.openInventory(backpack);

        return true;
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }

        UUID uuid = player.getUniqueId();
        Inventory backpack = backpacks.get(uuid);

        if (backpack != null && backpack == event.getInventory()) {
            saveBackpack(uuid, backpack);
            backpacks.remove(uuid);
        }
    }

    private void saveBackpack(UUID uuid, Inventory inventory) {
        getConfig().set(
                "backpacks." + uuid,
                Arrays.asList(inventory.getContents())
        );
        saveConfig();
    }
}
