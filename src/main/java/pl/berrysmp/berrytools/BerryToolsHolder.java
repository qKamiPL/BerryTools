package pl.berrysmp.berrytools;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.Map;

public final class BerryToolsHolder implements InventoryHolder {

    public enum Screen {
        MAIN,
        CATEGORY,
        PREVIEW
    }

    private final Screen screen;
    private final GearCategory category;
    private final String entryId;
    private final Map<Integer, String> entriesBySlot = new HashMap<>();
    private Inventory inventory;

    public BerryToolsHolder(Screen screen, GearCategory category, String entryId) {
        this.screen = screen;
        this.category = category;
        this.entryId = entryId;
    }

    public Screen getScreen() {
        return screen;
    }

    public GearCategory getCategory() {
        return category;
    }

    public String getEntryId() {
        return entryId;
    }

    public Map<Integer, String> getEntriesBySlot() {
        return entriesBySlot;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}
