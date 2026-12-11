package pl.berrysmp.berrytools;

import org.bukkit.Material;

public record GearEntry(
        String id,
        String displayName,
        Material material,
        GearCategory category,
        String enchantmentVariant
) {
}
