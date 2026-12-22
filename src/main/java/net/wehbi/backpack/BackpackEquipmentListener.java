package net.wehbi.backpack;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;

public class BackpackEquipmentListener implements Listener {
    private static final String TITLE = "WEHBI RUCKSACK-SLOT";
    private final WehbiBackpack plugin;
    private final NamespacedKey tierKey;

    public BackpackEquipmentListener(WehbiBackpack plugin) {
        this.plugin = plugin;
        this.tierKey = new NamespacedKey(plugin, "backpack_tier");
    }

    // F (the normal swap-hands key on many PC layouts):
    // open the equipped backpack directly; if none is equipped, show its slot.
    @EventHandler
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        ItemStack equipped = plugin.getConfig().getItemStack(path(player));
        if (isBackpack(equipped)) {
            event.setCancelled(true);
            String tierName = equipped.getItemMeta().getPersistentDataContainer()
                    .get(tierKey, PersistentDataType.STRING);
            try {
                plugin.openBackpack(player, BackpackTier.valueOf(tierName));
            } catch (Exception ignored) {
                player.sendMessage("§cDieser Rucksack ist ungültig.");
            }
            return;
        }

        // If no backpack is equipped, use F to open the equipment slot.
        event.setCancelled(true);
        Inventory menu = Bukkit.createInventory(player, 27, TITLE);
        ItemStack placeholder = new ItemStack(Material.BARRIER);
        ItemMeta meta = placeholder.getItemMeta();
        meta.setDisplayName("§7Rucksack hier einsetzen");
        placeholder.setItemMeta(meta);
        menu.setItem(13, placeholder);
        player.openInventory(menu);
    }

    @EventHandler
    public void onEquipmentClick(InventoryClickEvent event) {
        if (!TITLE.equals(event.getView().getTitle())) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Inventory top = event.getView().getTopInventory();
        int raw = event.getRawSlot();

        if (raw == 13) {
            ItemStack current = top.getItem(13);
            ItemStack cursor = event.getCursor();

            if (isBackpack(cursor) && (current == null || current.getType() == Material.BARRIER)) {
                top.setItem(13, cursor.clone());
                player.setItemOnCursor(null);
                return;
            }

            if ((cursor == null || cursor.getType() == Material.AIR)
                    && isBackpack(current)) {
                if (event.getClick() == ClickType.RIGHT) {
                    player.setItemOnCursor(current.clone());
                    top.setItem(13, null);
                } else {
                    String tierName = current.getItemMeta().getPersistentDataContainer()
                            .get(tierKey, PersistentDataType.STRING);
                    try {
                        plugin.openBackpack(player, BackpackTier.valueOf(tierName));
                    } catch (Exception ignored) {
                        player.sendMessage("§cDieser Rucksack ist ungültig.");
                    }
                }
            }
            return;
        }

        if (raw >= top.getSize() && event.isShiftClick()) {
            ItemStack clicked = event.getCurrentItem();
            ItemStack equipped = top.getItem(13);
            if (isBackpack(clicked) && (equipped == null || equipped.getType() == Material.BARRIER)) {
                top.setItem(13, clicked.clone());
                event.setCurrentItem(null);
            }
        }
    }

    @EventHandler
    public void onEquipmentClose(InventoryCloseEvent event) {
        if (!TITLE.equals(event.getView().getTitle())) return;
        if (!(event.getPlayer() instanceof Player player)) return;
        ItemStack item = event.getView().getTopInventory().getItem(13);
        if (item != null && item.getType() == Material.BARRIER) item = null;
        plugin.getConfig().set(path(player), item == null ? null : item.clone());
        plugin.saveConfig();
    }

    private boolean isBackpack(ItemStack item) {
        if (item == null || item.getType() != Material.CHEST || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(tierKey, PersistentDataType.STRING);
    }

    private String path(Player player) {
        return "equipment." + player.getUniqueId() + ".backpack";
    }
}
