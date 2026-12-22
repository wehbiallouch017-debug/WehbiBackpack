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
    private final NamespacedKey backpackTierKey;

    public BackpackListener(WehbiBackpack plugin) {
        this.plugin = plugin;
        this.backpackTierKey = new NamespacedKey(plugin, "backpack_tier");
    }

    @EventHandler
    public void onBackpackUse(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        // Handle either hand, so touch/controller players are not restricted
        // to holding the backpack in the main hand.
        EquipmentSlot hand = event.getHand();
        if (hand == null) {
            return;
        }

        ItemStack item = hand == EquipmentSlot.OFF_HAND
                ? event.getPlayer().getInventory().getItemInOffHand()
                : event.getPlayer().getInventory().getItemInMainHand();

        if (item.getType() != Material.CHEST || !item.hasItemMeta()) {
            return;
        }

        ItemMeta meta = item.getItemMeta();
        String tierName = meta.getPersistentDataContainer().get(
                backpackTierKey, PersistentDataType.STRING);

        if (tierName == null) {
            return;
        }

        BackpackTier tier;
        try {
            tier = BackpackTier.valueOf(tierName);
        } catch (IllegalArgumentException exception) {
            return;
        }

        event.setCancelled(true);
        Player player = event.getPlayer();
        plugin.openBackpack(player, tier);
    }
}
