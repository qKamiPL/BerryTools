package pl.berrysmp.berrytools;

public enum GearCategory {
    TOOLS("&b&lNarzędzia", "Narzędzia użytkowe"),
    ARMOR("&a&lZbroja", "Ochrona i pancerz"),
    SPECIAL("&d&lSpecjalne", "Pozostałe wyposażenie");

    private final String displayName;
    private final String description;

    GearCategory(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
