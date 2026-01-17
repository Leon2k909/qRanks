package pw.vera.qranks.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pw.vera.qranks.data.Rank;
import pw.vera.qranks.qRanks;

public class RankCommand implements CommandExecutor {

    private final qRanks plugin;

    public RankCommand(qRanks plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // /rank - show own rank
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("Usage: /rank <player> [rank]");
                return true;
            }
            
            Player player = (Player) sender;
            Rank rank = plugin.getRankManager().getRank(player);
            player.sendMessage(colorize("&6&l(!) &eYour rank: " + rank.getDisplayName()));
            return true;
        }

        // /rank <player> - show player's rank
        if (args.length == 1) {
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(colorize("&4&l(!) &cPlayer not found."));
                return true;
            }
            
            Rank rank = plugin.getRankManager().getRank(target);
            sender.sendMessage(colorize("&6&l(!) &e" + target.getName() + "'s rank: " + rank.getDisplayName()));
            return true;
        }

        // /rank <player> <rank> - set rank (admin only)
        if (args.length == 2) {
            if (!sender.hasPermission("qranks.admin")) {
                sender.sendMessage(colorize("&4&l(!) &cNo permission."));
                return true;
            }

            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage(colorize("&4&l(!) &cPlayer not found."));
                return true;
            }

            Rank rank = Rank.fromName(args[1]);
            if (rank == null) {
                sender.sendMessage(colorize("&4&l(!) &cInvalid rank. Available ranks:"));
                StringBuilder ranks = new StringBuilder("&7");
                for (Rank r : Rank.values()) {
                    ranks.append(r.getName()).append(", ");
                }
                sender.sendMessage(colorize(ranks.toString()));
                return true;
            }

            plugin.getRankManager().setRank(target, rank);
            sender.sendMessage(colorize("&a&l(!) &aSet " + target.getName() + "'s rank to " + rank.getDisplayName()));
            target.sendMessage(colorize("&a&l(!) &aYour rank has been set to " + rank.getDisplayName()));
            return true;
        }

        sender.sendMessage(colorize("&4&l(!) &cUsage: /rank [player] [rank]"));
        return true;
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
