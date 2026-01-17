package pw.vera.qranks;

import org.bukkit.ChatColor;
import org.bukkit.plugin.java.JavaPlugin;
import pw.vera.qranks.commands.GrantCommand;
import pw.vera.qranks.commands.GrantsCommand;
import pw.vera.qranks.commands.RankCommand;
import pw.vera.qranks.commands.StaffCommand;
import pw.vera.qranks.data.Rank;
import pw.vera.qranks.data.RankManager;
import pw.vera.qranks.gui.RankGUI;
import pw.vera.qranks.listeners.RankListener;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class qRanks extends JavaPlugin {

    private static qRanks instance;
    private RankManager rankManager;
    private RankGUI rankGUI;
    private Map<UUID, UUID> grantSessions = new HashMap<>(); // Admin UUID -> Target UUID (for granting)
    private Map<UUID, UUID> grantsSessions = new HashMap<>(); // Admin UUID -> Target UUID (for viewing grants)

    @Override
    public void onEnable() {
        instance = this;
        
        saveDefaultConfig();
        
        // Initialize
        rankManager = new RankManager(this);
        rankGUI = new RankGUI(this);
        
        // Commands
        getCommand("rank").setExecutor(new RankCommand(this));
        getCommand("grant").setExecutor(new GrantCommand(this));
        getCommand("grants").setExecutor(new GrantsCommand(this));
        getCommand("staff").setExecutor(new StaffCommand(this));
        
        // Listeners
        getServer().getPluginManager().registerEvents(new RankListener(this), this);
        
        getLogger().info(colorize("&4qRanks &7- MineHQ Style &aenabled!"));
        getLogger().info(colorize("&7Loaded &c" + Rank.values().length + " &7ranks."));
    }

    @Override
    public void onDisable() {
        if (rankManager != null) {
            rankManager.closeConnection();
        }
        getLogger().info(colorize("&4qRanks &cdisabled!"));
    }

    public static qRanks getInstance() {
        return instance;
    }

    public RankManager getRankManager() {
        return rankManager;
    }

    public RankGUI getRankGUI() {
        return rankGUI;
    }

    public Map<UUID, UUID> getGrantSessions() {
        return grantSessions;
    }
    
    public Map<UUID, UUID> getGrantsSessions() {
        return grantsSessions;
    }

    public String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
