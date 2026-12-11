package pl.berrysmp.berrytools;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Registry;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GearCatalog {

    private final BerryToolsPlugin plugin;
    private final Map<String, GearEntry> entries = new LinkedHashMap<>();

    public GearCatalog(BerryToolsPlugin plugin) {
        this.plugin = plugin;
        registerDefaults();
    }

    private void registerDefaults() {
        // Narzędzia użytkowe — bez przedmiotów bojowych.
        register("pickaxe_fortune", "&bNetherite Pickaxe &7(Fortune)",
                Material.NETHERITE_PICKAXE, GearCategory.TOOLS, "fortune");
        register("pickaxe_silk", "&bNetherite Pickaxe &7(Silk Touch)",
                Material.NETHERITE_PICKAXE, GearCategory.TOOLS, "silk");
        register("shovel_fortune", "&bNetherite Shovel &7(Fortune)",
                Material.NETHERITE_SHOVEL, GearCategory.TOOLS, "fortune");
        register("shovel_silk", "&bNetherite Shovel &7(Silk Touch)",
                Material.NETHERITE_SHOVEL, GearCategory.TOOLS, "silk");
        register("hoe_fortune", "&bNetherite Hoe &7(Fortune)",
                Material.NETHERITE_HOE, GearCategory.TOOLS, "fortune");
        register("hoe_silk", "&bNetherite Hoe &7(Silk Touch)",
                Material.NETHERITE_HOE, GearCategory.TOOLS, "silk");
        register("shears", "&fEfficiency Shears",
                Material.SHEARS, GearCategory.TOOLS, "default");
        register("fishing_rod", "&bPerfect Fishing Rod",
                Material.FISHING_ROD, GearCategory.TOOLS, "default");

        // Zbroja z maksymalnymi kompatybilnymi enchantami.
        register("helmet", "&bNetherite Helmet",
                Material.NETHERITE_HELMET, GearCategory.ARMOR, "protection");
        register("chestplate", "&bNetherite Chestplate",
                Material.NETHERITE_CHESTPLATE, GearCategory.ARMOR, "protection");
        register("leggings", "&bNetherite Leggings",
                Material.NETHERITE_LEGGINGS, GearCategory.ARMOR, "protection");
        register("boots_depth", "&bNetherite Boots &7(Depth Strider)",
                Material.NETHERITE_BOOTS, GearCategory.ARMOR, "depth");
        register("boots_frost", "&bNetherite Boots &7(Frost Walker)",
                Material.NETHERITE_BOOTS, GearCategory.ARMOR, "frost");

        register("elytra", "&dElytra",
                Material.ELYTRA, GearCategory.SPECIAL, "default");
        register("spyglass", "&bSpyglass",
                Material.SPYGLASS, GearCategory.SPECIAL, "default");
        register("recovery_compass", "&dRecovery Compass",
                Material.RECOVERY_COMPASS, GearCategory.SPECIAL, "default");
        register("compass", "&fCompass",
                Material.COMPASS, GearCategory.SPECIAL, "default");
    }

    private void register(String id, String displayName, Material material,
                          GearCategory category, String variant) {
        entries.put(id, new GearEntry(id, displayName, material, category, variant));
    }

    public List<GearEntry> getEntries(GearCategory category) {
        return entries.values().stream()
                .filter(entry -> entry.category() == category)
                .toList();
    }

    public GearEntry get(String id) {
        return entries.get(id);
    }

    public ItemStack createItem(GearEntry entry) {
        ItemStack item = new ItemStack(entry.material());

        List<Enchantment> compatible = new ArrayList<>();
        for (Enchantment enchantment : Registry.ENCHANTMENT) {
            if (enchantment.isCursed()) {
                continue;
            }
            if (enchantment.canEnchantItem(item)) {
                compatible.add(enchantment);
            }
        }

        compatible.sort(Comparator
                .comparingInt((Enchantment enchantment) ->
                        enchantmentPriority(enchantment, entry.enchantmentVariant()))
                .reversed()
                .thenComparing(enchantment -> enchantment.getKey().toString()));

        List<Enchantment> selected = new ArrayList<>();
        for (Enchantment candidate : compatible) {
            boolean conflict = selected.stream().anyMatch(existing ->
                    existing.conflictsWith(candidate) || candidate.conflictsWith(existing));
            if (conflict) {
                continue;
            }

            int maxLevel = Math.max(enchantmentStart(candidate), candidate.getMaxLevel());
            item.addUnsafeEnchantment(candidate, maxLevel);
            selected.add(candidate);
        }

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(color(entry.displayName()));
            List<String> lore = new ArrayList<>();
            lore.add(color("&8BerryTools"));
            lore.add(color("&7Maksymalne kompatybilne enchanty"));
            lore.add("");
            lore.add(color("&aKliknij ODBIERZ, aby otrzymać przedmiot."));
            lore.add(color("&8Klątwy i wzajemnie wykluczające się enchanty są pomijane."));
            meta.setLore(lore);
            item.setItemMeta(meta);
        }

        return item;
    }

    private int enchantmentStart(Enchantment enchantment) {
        return enchantment.getStartLevel();
    }

    private int enchantmentPriority(Enchantment enchantment, String variant) {
        String key = enchantment.getKey().getKey();
        int priority = 0;

        switch (key) {
            case "mending", "unbreaking" -> priority = 60;
            case "efficiency", "fortune", "silk_touch" -> priority = 50;
            case "protection" -> priority = 70;
            case "feather_falling" -> priority = 75;
            case "respiration", "aqua_affinity", "thorns", "swift_sneak" -> priority = 45;
            case "depth_strider" -> priority = 65;
            case "frost_walker" -> priority = 40;
            case "luck_of_the_sea", "lure" -> priority = 60;
            default -> priority = 10;
        }

        if ("fortune".equals(variant) && "fortune".equals(key)) {
            priority += 200;
        } else if ("silk".equals(variant) && "silk_touch".equals(key)) {
            priority += 200;
        } else if ("depth".equals(variant) && "depth_strider".equals(key)) {
            priority += 200;
        } else if ("frost".equals(variant) && "frost_walker".equals(key)) {
            priority += 200;
        } else if ("protection".equals(variant) && "protection".equals(key)) {
            priority += 100;
        }

        return priority;
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }
}
