package pl.berrysmp.berrytools;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

public final class BerryToolsPlugin extends JavaPlugin implements CommandExecutor, TabCompleter {

    private GearCatalog catalog;
    private BerryToolsMenu menu;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        catalog = new GearCatalog(this);
        menu = new BerryToolsMenu(this, catalog);
        getServer().getPluginManager().registerEvents(menu, this);

        if (getCommand("berrytools") == null) {
            getLogger().severe("Command 'berrytools' is missing from plugin.yml.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getCommand("berrytools").setExecutor(this);
        getCommand("berrytools").setTabCompleter(this);

        getLogger().info("BerryTools 1.0.2 enabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command,
                              String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("berrytools.admin")) {
                sender.sendMessage(message("no-permission"));
                return true;
            }
            reloadConfig();
            sender.sendMessage(message("config-reloaded"));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(message("players-only"));
            return true;
        }

        if (!player.hasPermission("berrytools.use")) {
            player.sendMessage(message("no-permission"));
            return true;
        }

        if (args.length > 0) {
            player.sendMessage(message("usage"));
            return true;
        }

        menu.openMain(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command,
                                      String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission("berrytools.admin")) {
            if ("reload".startsWith(args[0].toLowerCase(Locale.ROOT))) {
                return List.of("reload");
            }
        }
        return List.of();
    }

    public String message(String key) {
        String prefix = getConfig().getString("messages.prefix", "&8[&dBerryTools&8] ");
        String message = getConfig().getString("messages." + key, "");
        return color(prefix + message);
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }
}
