
package net.wehbi.backpack;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class BackpackListener implements Listener {

    private final WehbiBackpack plugin;

    public BackpackListener(WehbiBackpack plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onBackpackUse(PlayerInteractEvent event) {

        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        if (event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        ItemStack item = event.getItem();

        if (item == null || item.getType() != Material.CHEST) {
            return;
        }

        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return;
        }

        NamespacedKey key = new NamespacedKey(plugin, "backpack_tier");

        String tierName = meta.getPersistentDataContainer().get(
                key,
                PersistentDataType.STRING
        );

        if (tierName == null) {
            return;
        }

        event.setCancelled(true);

        Player player = event.getPlayer();

        BackpackTier tier;

        try {
            tier = BackpackTier.valueOf(tierName);
        } catch (IllegalArgumentException exception) {
            return;
        }

        plugin.openBackpack(player, tier);
    }
}

