package pl.berrysmp.berrytools;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public final class BerryToolsMenu implements Listener {

    private static final int[] ITEM_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private final BerryToolsPlugin plugin;
    private final GearCatalog catalog;

    public BerryToolsMenu(BerryToolsPlugin plugin, GearCatalog catalog) {
        this.plugin = plugin;
        this.catalog = catalog;
    }

    public void openMain(Player player) {
        BerryToolsHolder holder = new BerryToolsHolder(
                BerryToolsHolder.Screen.MAIN, null, null);
        Inventory inventory = createInventory(holder, "&8BerryTools &7» &fMenu", 27);
        fill(inventory);

        inventory.setItem(11, menuItem(Material.NETHERITE_PICKAXE,
                "&b&lNarzędzia",
                List.of("&7Kilofy, łopaty, motyki, nożyce", "&7i wędki z enchantami.", "",
                        "&eKliknij, aby otworzyć.")));
        inventory.setItem(13, menuItem(Material.NETHERITE_CHESTPLATE,
                "&a&lZbroja",
                List.of("&7Netherite armor z maksymalnymi", "&7kompatybilnymi enchantami.", "",
                        "&eKliknij, aby otworzyć.")));
        inventory.setItem(15, menuItem(Material.ELYTRA,
                "&d&lSpecjalne",
                List.of("&7Elytra, Spyglass i kompasy.", "",
                        "&eKliknij, aby otworzyć.")));
        inventory.setItem(22, menuItem(Material.BARRIER, "&cZamknij", List.of()));
        player.openInventory(inventory);
    }

    public void openCategory(Player player, GearCategory category) {
        BerryToolsHolder holder = new BerryToolsHolder(
                BerryToolsHolder.Screen.CATEGORY, category, null);
        Inventory inventory = createInventory(holder,
                "&8BerryTools &7» " + category.getDisplayName(), 54);
        fill(inventory);

        int index = 0;
        for (GearEntry entry : catalog.getEntries(category)) {
            if (index >= ITEM_SLOTS.length) {
                break;
            }
            int slot = ITEM_SLOTS[index++];
            inventory.setItem(slot, catalog.createItem(entry));
            holder.getEntriesBySlot().put(slot, entry.id());
        }

        inventory.setItem(45, menuItem(Material.ARROW, "&ePowrót",
                List.of("&7Wróć do menu głównego.")));
        inventory.setItem(49, menuItem(Material.BOOK, "&bMenu główne", List.of()));
        inventory.setItem(53, menuItem(Material.BARRIER, "&cZamknij", List.of()));
        player.openInventory(inventory);
    }

    public void openPreview(Player player, GearEntry entry) {
        BerryToolsHolder holder = new BerryToolsHolder(
                BerryToolsHolder.Screen.PREVIEW, entry.category(), entry.id());
        Inventory inventory = createInventory(holder,
                "&8Podgląd &7» " + entry.displayName(), 27);
        fill(inventory);

        ItemStack preview = catalog.createItem(entry);
        inventory.setItem(13, preview);
        inventory.setItem(11, menuItem(Material.LIME_DYE, "&a&lODBIERZ",
                List.of("&7Otrzymasz ten przedmiot z enchantami.", "",
                        "&eKliknij, aby odebrać.")));
        inventory.setItem(15, menuItem(Material.ARROW, "&ePowrót",
                List.of("&7Wróć do listy przedmiotów.")));
        inventory.setItem(22, menuItem(Material.BARRIER, "&cZamknij", List.of()));
        player.openInventory(inventory);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        if (!(event.getView().getTopInventory().getHolder() instanceof BerryToolsHolder holder)) {
            return;
        }

        event.setCancelled(true);
        if (event.getClickedInventory() == null
                || event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        int slot = event.getRawSlot();

        if (slot == 53 || (holder.getScreen() == BerryToolsHolder.Screen.MAIN && slot == 22)
                || (holder.getScreen() == BerryToolsHolder.Screen.PREVIEW && slot == 22)) {
            player.closeInventory();
            return;
        }

        switch (holder.getScreen()) {
            case MAIN -> handleMainClick(player, slot);
            case CATEGORY -> handleCategoryClick(player, holder, slot);
            case PREVIEW -> handlePreviewClick(player, holder, slot);
        }
    }

    private void handleMainClick(Player player, int slot) {
        switch (slot) {
            case 11 -> openCategory(player, GearCategory.TOOLS);
            case 13 -> openCategory(player, GearCategory.ARMOR);
            case 15 -> openCategory(player, GearCategory.SPECIAL);
            default -> {
            }
        }
    }

    private void handleCategoryClick(Player player, BerryToolsHolder holder, int slot) {
        if (slot == 45 || slot == 49) {
            openMain(player);
            return;
        }

        String entryId = holder.getEntriesBySlot().get(slot);
        if (entryId == null) {
            return;
        }
        GearEntry entry = catalog.get(entryId);
        if (entry != null) {
            openPreview(player, entry);
        }
    }

    private void handlePreviewClick(Player player, BerryToolsHolder holder, int slot) {
        if (slot == 15) {
            openCategory(player, holder.getCategory());
            return;
        }
        if (slot != 11) {
            return;
        }

        GearEntry entry = catalog.get(holder.getEntryId());
        if (entry == null) {
            player.closeInventory();
            return;
        }

        if (player.getInventory().firstEmpty() == -1) {
            player.sendMessage(plugin.message("inventory-full"));
            return;
        }

        player.getInventory().addItem(catalog.createItem(entry));
        player.sendMessage(plugin.message("item-received")
                .replace("{item}", ChatColor.stripColor(color(entry.displayName()))));
        player.closeInventory();
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof BerryToolsHolder) {
            event.setCancelled(true);
        }
    }

    private Inventory createInventory(BerryToolsHolder holder, String title, int size) {
        Inventory inventory = Bukkit.createInventory(holder, size, color(title));
        holder.setInventory(inventory);
        return inventory;
    }

    private void fill(Inventory inventory) {
        ItemStack pane = menuItem(Material.GRAY_STAINED_GLASS_PANE, " ", List.of());
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            inventory.setItem(slot, pane.clone());
        }
        for (int row = 1; row < inventory.getSize() / 9 - 1; row++) {
            inventory.setItem(row * 9, pane.clone());
            inventory.setItem(row * 9 + 8, pane.clone());
        }
    }

    private ItemStack menuItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color(name));
            meta.setLore(lore.stream().map(this::color).toList());
            item.setItemMeta(meta);
        }
        return item;
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }
}
