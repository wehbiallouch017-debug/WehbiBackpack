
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
