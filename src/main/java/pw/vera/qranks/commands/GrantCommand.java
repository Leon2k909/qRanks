package pw.vera.qranks.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pw.vera.qranks.data.Rank;
import pw.vera.qranks.qRanks;

public class GrantCommand implements CommandExecutor {

    private final qRanks plugin;

    public GrantCommand(qRanks plugin) {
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
            player.sendMessage(colorize("&4&l(!) &cUsage: /grant <player>"));
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            player.sendMessage(colorize("&4&l(!) &cPlayer not found."));
            return true;
        }

        plugin.getRankGUI().openGrantMenu(player, target);
        return true;
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
