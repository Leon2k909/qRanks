package pw.vera.qranks.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pw.vera.qranks.qRanks;

import java.util.UUID;

public class GrantsCommand implements CommandExecutor {

    private final qRanks plugin;

    public GrantsCommand(qRanks plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Console cannot use GUI commands.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("qranks.admin")) {
            player.sendMessage(colorize("&4&l(!) &cNo permission."));
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(colorize("&4&l(!) &cUsage: /grants <player>"));
            return true;
        }

        String targetName = args[0];
        
        // Try to find online player first
        Player target = Bukkit.getPlayer(targetName);
        if (target != null) {
            plugin.getRankGUI().openGrantsMenu(player, target.getUniqueId(), target.getName());
            return true;
        }
        
        // Try offline player
        @SuppressWarnings("deprecation")
        OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(targetName);
        if (offlinePlayer.hasPlayedBefore()) {
            plugin.getRankGUI().openGrantsMenu(player, offlinePlayer.getUniqueId(), offlinePlayer.getName());
            return true;
        }
        
        // Look up by name in database
        UUID uuid = plugin.getRankManager().getUUIDByName(targetName);
        if (uuid != null) {
            plugin.getRankGUI().openGrantsMenu(player, uuid, targetName);
            return true;
        }

        player.sendMessage(colorize("&4&l(!) &cPlayer not found."));
        return true;
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
