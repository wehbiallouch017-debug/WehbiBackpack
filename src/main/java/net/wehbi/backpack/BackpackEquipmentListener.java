package net.wehbi.backpack;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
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

    @EventHandler
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        event.setCancelled(true);
        Player player = event.getPlayer();
        ItemStack equipped = plugin.getConfig().getItemStack(path(player));
        if (isBackpack(equipped)) {
            openEquippedBackpack(player, equipped);
            return;
        }
        openEquipmentMenu(player, equipped);
    }

    private void openEquipmentMenu(Player player, ItemStack equipped) {
        Inventory menu = Bukkit.createInventory(null, 27, TITLE);
        ItemStack filler = namedItem(Material.GRAY_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < menu.getSize(); i++) menu.setItem(i, filler);
        menu.setItem(4, namedItem(Material.BUNDLE, "§dWEHBI BACKPACK",
                "§7Klicke einen Rucksack in deinem Inventar an,",
                "§7um ihn in den Ausrüstungsslot zu legen."));
        menu.setItem(13, isBackpack(equipped) ? equipped.clone()
                : namedItem(Material.BARRIER, "§7Rucksack hier einsetzen"));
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
            ItemStack equipped = top.getItem(13);
            if (equipped != null && equipped.getType() == Material.BARRIER) equipped = null;
            ItemStack cursor = event.getCursor();
            if (isBackpack(cursor)) {
                top.setItem(13, cursor.clone());
                player.setItemOnCursor(equipped == null ? null : equipped.clone());
            } else if ((cursor == null || cursor.getType() == Material.AIR) && isBackpack(equipped)) {
                player.setItemOnCursor(equipped.clone());
                top.setItem(13, namedItem(Material.BARRIER, "§7Rucksack hier einsetzen"));
            }
            return;
        }

        if (raw == 22) {
            ItemStack equipped = top.getItem(13);
            if (isBackpack(equipped)) openEquippedBackpack(player, equipped);
            else player.sendMessage("§cLege zuerst einen Rucksack in den Slot.");
            return;
        }

        // Clicking a backpack in the player's inventory equips it directly.
        if (raw >= top.getSize()) {
            int playerSlot = raw - top.getSize();
            ItemStack clicked = event.getCurrentItem();
            if (!isBackpack(clicked)) return;

            ItemStack equipped = top.getItem(13);
            if (equipped != null && equipped.getType() == Material.BARRIER) equipped = null;
            player.getInventory().setItem(playerSlot, equipped == null ? null : equipped.clone());
            top.setItem(13, clicked.clone());
        }
    }


    @EventHandler
    public void onEquipmentDrag(InventoryDragEvent event) {
        if (!TITLE.equals(event.getView().getTitle())) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;

        // Only allow a backpack to be placed into the dedicated equipment slot.
        if (!event.getRawSlots().contains(13)) return;
        ItemStack cursor = event.getOldCursor();
        if (!isBackpack(cursor)) {
            event.setCancelled(true);
            return;
        }

        event.setCancelled(true);
        Inventory top = event.getView().getTopInventory();
        ItemStack currentlyEquipped = top.getItem(13);
        if (currentlyEquipped != null && currentlyEquipped.getType() == Material.BARRIER) {
            currentlyEquipped = null;
        }
        top.setItem(13, cursor.clone());
        player.setItemOnCursor(currentlyEquipped == null ? null : currentlyEquipped.clone());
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
        if (tierName == null) {
            player.sendMessage("§cDieser Rucksack hat keine gültige Stufe.");
            return;
        }
        try {
            plugin.openBackpack(player, BackpackTier.valueOf(tierName));
        } catch (IllegalArgumentException ignored) {
            player.sendMessage("§cDieser Rucksack ist ungültig.");
        }
    }

    private boolean isBackpack(ItemStack item) {
        if (item == null || (item.getType() != Material.BUNDLE && item.getType() != Material.CHEST) || !item.hasItemMeta()) return false;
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
