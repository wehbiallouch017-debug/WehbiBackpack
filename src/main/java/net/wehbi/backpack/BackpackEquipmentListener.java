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

import java.util.ArrayList;
import java.util.List;

public class BackpackEquipmentListener implements Listener {
    private static final String TITLE = "WEHBI RUCKSACK-SLOT";
    private final WehbiBackpack plugin;
    private final NamespacedKey tierKey;

    public BackpackEquipmentListener(WehbiBackpack plugin) {
        this.plugin = plugin;
        this.tierKey = new NamespacedKey(plugin, "backpack_tier");
    }

    // Intercepts the normal swap-hands key (usually F on Java Edition).
    @EventHandler
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        ItemStack equipped = plugin.getConfig().getItemStack(path(player));
        if (isBackpack(equipped)) {
            event.setCancelled(true);
            openEquippedBackpack(player, equipped);
            return;
        }

        event.setCancelled(true);
        Inventory menu = Bukkit.createInventory(player, 27, TITLE);
        ItemStack filler = namedItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < menu.getSize(); i++) menu.setItem(i, filler);

        menu.setItem(4, namedItem(Material.PURPLE_DYE, "§dWEHBI BACKPACK",
                "§7Setze deinen Rucksack in den Slot.",
                "§7Drücke danach auf Öffnen."));
        menu.setItem(13, namedItem(Material.BARRIER, "§7Rucksack hier einsetzen"));
        menu.setItem(22, namedItem(Material.LIME_DYE, "§aRucksack öffnen"));
        player.openInventory(menu);
    }

    @EventHandler
    public void onEquipmentClick(InventoryClickEvent event) {
        if (!TITLE.equals(event.getView().getTitle())) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) return;

        Inventory top = event.getView().getTopInventory();
        int raw = event.getRawSlot();
        if (raw < 0) return;

        if (raw == 13) {
            ItemStack current = top.getItem(13);
            if (current != null && current.getType() == Material.BARRIER) current = null;
            ItemStack cursor = event.getCursor();
            if (isBackpack(cursor)) {
                if (isBackpack(current)) {
                    top.setItem(13, cursor.clone());
                    player.setItemOnCursor(current.clone());
                } else {
                    top.setItem(13, cursor.clone());
                    player.setItemOnCursor(null);
                }
                return;
            }
            if ((cursor == null || cursor.getType() == Material.AIR) && isBackpack(current)
                    && event.getClick() == ClickType.RIGHT) {
                player.setItemOnCursor(current.clone());
                top.setItem(13, namedItem(Material.BARRIER, "§7Rucksack hier einsetzen"));
            }
            return;
        }

        if (raw == 22) {
            ItemStack equipped = top.getItem(13);
            if (isBackpack(equipped)) openEquippedBackpack(player, equipped);
            else player.sendMessage("§cSetze zuerst einen Rucksack in den Slot.");
            return;
        }

        if (raw >= top.getSize() && event.isShiftClick()) {
            ItemStack clicked = event.getCurrentItem();
            ItemStack equipped = top.getItem(13);
            if (isBackpack(clicked) && !isBackpack(equipped)) {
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

    private void openEquippedBackpack(Player player, ItemStack item) {
        String tierName = item.getItemMeta().getPersistentDataContainer()
                .get(tierKey, PersistentDataType.STRING);
        try {
            plugin.openBackpack(player, BackpackTier.valueOf(tierName));
        } catch (Exception ignored) {
            player.sendMessage("§cDieser Rucksack ist ungültig.");
        }
    }

    private boolean isBackpack(ItemStack item) {
        if (item == null || item.getType() != Material.CHEST || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(tierKey, PersistentDataType.STRING);
    }

    private ItemStack namedItem(Material material, String name, String... lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(name);
        if (lore.length > 0) {
            List<String> lines = new ArrayList<>();
            for (String line : lore) lines.add(line);
            meta.setLore(lines);
        }
        item.setItemMeta(meta);
        return item;
    }

    private String path(Player player) {
        return "equipment." + player.getUniqueId() + ".backpack";
    }
}
