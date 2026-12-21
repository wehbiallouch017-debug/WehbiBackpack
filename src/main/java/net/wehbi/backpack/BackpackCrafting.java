
package net.wehbi.backpack;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class BackpackCrafting {

    private final JavaPlugin plugin;

    public BackpackCrafting(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void registerRecipes() {

        registerBackpack(BackpackTier.COPPER, Material.COPPER_INGOT);
        registerBackpack(BackpackTier.IRON, Material.IRON_INGOT);
        registerBackpack(BackpackTier.GOLD, Material.GOLD_INGOT);
        registerBackpack(BackpackTier.DIAMOND, Material.DIAMOND);
        registerBackpack(BackpackTier.NETHERITE, Material.NETHERITE_INGOT);

        registerUpgrade(BackpackTier.COPPER, Material.IRON_INGOT);
        registerUpgrade(BackpackTier.IRON, Material.GOLD_INGOT);
        registerUpgrade(BackpackTier.GOLD, Material.DIAMOND);
        registerUpgrade(BackpackTier.DIAMOND, Material.NETHERITE_INGOT);
    }

    private ItemStack createBackpack(BackpackTier tier) {

        ItemStack backpack = new ItemStack(Material.CHEST);
        ItemMeta meta = backpack.getItemMeta();

        meta.setDisplayName("§6WEHBI BACKPACK - " + tier.getDisplayName());

        meta.getPersistentDataContainer().set(
                new NamespacedKey(plugin, "backpack_tier"),
                PersistentDataType.STRING,
                tier.name()
        );

        backpack.setItemMeta(meta);

        return backpack;
    }

    private void registerBackpack(
            BackpackTier tier,
            Material material
    ) {

        ItemStack backpack = createBackpack(tier);

        NamespacedKey key = new NamespacedKey(
                plugin,
                "backpack_" + tier.name().toLowerCase()
        );

        ShapedRecipe recipe = new ShapedRecipe(key, backpack);

        recipe.shape(
                "MMM",
                "MCM",
                "MMM"
        );

        recipe.setIngredient('M', material);
        recipe.setIngredient('C', Material.CHEST);

        Bukkit.addRecipe(recipe);
    }

    private void registerUpgrade(
            BackpackTier oldTier,
            Material material
    ) {

        BackpackTier newTier = oldTier.getNextTier();

        if (newTier == null) {
            return;
        }

        ItemStack backpack = createBackpack(newTier);

        NamespacedKey key = new NamespacedKey(
                plugin,
                "upgrade_" + oldTier.name().toLowerCase()
        );

        ShapedRecipe recipe = new ShapedRecipe(key, backpack);

        recipe.shape(
                "MMM",
                "MBM",
                "MMM"
        );

        recipe.setIngredient('M', material);
        recipe.setIngredient('B', Material.CHEST);

        Bukkit.addRecipe(recipe);
    }
}
