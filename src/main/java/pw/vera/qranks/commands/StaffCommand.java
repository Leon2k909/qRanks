package pw.vera.qranks.commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import pw.vera.qranks.qRanks;

public class StaffCommand implements CommandExecutor {

    private final qRanks plugin;

    public StaffCommand(qRanks plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Console cannot use GUI commands.");
            return true;
        }

        Player player = (Player) sender;
        plugin.getRankGUI().openStaffList(player);
        return true;
    }
}
