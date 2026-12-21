package net.wehbi.backpack;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class BackpackUpgradeListener implements Listener {
    private final WehbiBackpack plugin;
    private final NamespacedKey tierKey;

    public BackpackUpgradeListener(WehbiBackpack plugin) {
        this.plugin = plugin;
        this.tierKey = new NamespacedKey(plugin, "backpack_tier");
    }

    private boolean isUpgradeRecipe(ShapedRecipe recipe) {
        return recipe.getKey().getKey().startsWith("upgrade_");
    }

    private BackpackTier getTier(ItemStack item) {
        if (item == null || item.getType() != Material.CHEST || !item.hasItemMeta()) {
            return null;
        }
        String name = item.getItemMeta().getPersistentDataContainer()
                .get(tierKey, PersistentDataType.STRING);
        if (name == null) {
            return null;
        }
        try {
            return BackpackTier.valueOf(name);
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private Material getUpgradeMaterial(BackpackTier tier) {
        return switch (tier) {
            case COPPER -> Material.IRON_INGOT;
            case IRON -> Material.GOLD_INGOT;
            case GOLD -> Material.DIAMOND;
            case DIAMOND -> Material.NETHERITE_INGOT;
            case NETHERITE -> null;
        };
    }

    private boolean isValidUpgrade(ItemStack[] matrix) {
        if (matrix.length != 9) {
            return false;
        }
        BackpackTier oldTier = getTier(matrix[4]);
        if (oldTier == null || oldTier.getNextTier() == null) {
            return false;
        }
        Material required = getUpgradeMaterial(oldTier);
        for (int i = 0; i < matrix.length; i++) {
            if (i == 4) {
                continue;
            }
            ItemStack item = matrix[i];
            if (item == null || item.getType() != required || item.getAmount() < 1) {
                return false;
            }
        }
        return true;
    }

    private ItemStack createUpgradedBackpack(BackpackTier tier) {
        ItemStack backpack = new ItemStack(Material.CHEST);
        ItemMeta meta = backpack.getItemMeta();
        meta.setDisplayName("§6WEHBI BACKPACK - " + tier.getDisplayName());
        meta.getPersistentDataContainer().set(tierKey, PersistentDataType.STRING, tier.name());
        backpack.setItemMeta(meta);
        return backpack;
    }

    @EventHandler
    public void onPrepareCraft(PrepareItemCraftEvent event) {
        if (!(event.getRecipe() instanceof ShapedRecipe recipe) || !isUpgradeRecipe(recipe)) {
            return;
        }
        ItemStack[] matrix = event.getInventory().getMatrix();
        if (!isValidUpgrade(matrix)) {
            event.getInventory().setResult(null);
            return;
        }
        BackpackTier oldTier = getTier(matrix[4]);
        event.getInventory().setResult(createUpgradedBackpack(oldTier.getNextTier()));
    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        if (!(event.getRecipe() instanceof ShapedRecipe recipe) || !isUpgradeRecipe(recipe)) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player player) || event.isShiftClick()) {
            event.setCancelled(true);
            return;
        }

        ItemStack[] matrix = event.getInventory().getMatrix();
        if (!isValidUpgrade(matrix)) {
            event.setCancelled(true);
            return;
        }

        BackpackTier oldTier = getTier(matrix[4]);
        BackpackTier newTier = oldTier.getNextTier();
        BackpackManager manager = new BackpackManager(plugin);

        if (!manager.upgradeBackpack(player, oldTier, newTier)) {
            event.setCancelled(true);
            player.sendMessage("§cUpgrade nicht möglich. Bitte prüfe den Speicherplatz.");
            return;
        }
        player.sendMessage("§aDein Rucksack wurde auf " + newTier.getDisplayName() + " verbessert!");
    }
}
