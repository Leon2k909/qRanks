package pw.vera.qranks.listeners;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import pw.vera.qranks.data.Rank;
import pw.vera.qranks.qRanks;

import java.util.UUID;

public class RankListener implements Listener {

    private final qRanks plugin;

    public RankListener(qRanks plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getRankManager().loadPlayer(player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        plugin.getGrantSessions().remove(event.getPlayer().getUniqueId());
        plugin.getGrantsSessions().remove(event.getPlayer().getUniqueId());
        plugin.getRankManager().unloadPlayer(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onChat(AsyncPlayerChatEvent event) {
        // Check if vCore is handling chat (disable qRanks chat if vCore is present)
        if (Bukkit.getPluginManager().getPlugin("vCore") != null) {
            // vCore handles chat with faction prefixes, don't override
            return;
        }
        
        Player player = event.getPlayer();
        Rank rank = plugin.getRankManager().getRank(player);
        
        // MineHQ Style: [Rank] PlayerName: Message
        // Default rank has no prefix bracket
        String prefix;
        if (rank == Rank.DEFAULT) {
            prefix = "";
        } else {
            prefix = "&7[" + rank.getColor() + rank.getName() + "&7] ";
        }
        
        String format = ChatColor.translateAlternateColorCodes('&', 
            prefix + rank.getColor() + player.getName() + "&7: &f" + event.getMessage());
        
        event.setCancelled(true);
        Bukkit.broadcastMessage(format);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        
        String title = event.getInventory().getTitle();
        
        // Grant Menu
        if (title.startsWith(ChatColor.translateAlternateColorCodes('&', "&4Grant Rank"))) {
            event.setCancelled(true);
            
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.STAINED_GLASS_PANE || clicked.getType() == Material.SKULL_ITEM) {
                return;
            }
            
            // Get target player
            UUID targetUUID = plugin.getGrantSessions().get(player.getUniqueId());
            if (targetUUID == null) {
                player.closeInventory();
                return;
            }
            
            Player target = Bukkit.getPlayer(targetUUID);
            if (target == null) {
                player.sendMessage(colorize("&4&l(!) &cPlayer is no longer online."));
                player.closeInventory();
                return;
            }
            
            // Find which rank was clicked
            String itemName = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
            Rank selectedRank = null;
            
            for (Rank rank : Rank.values()) {
                if (rank.getName().equalsIgnoreCase(itemName)) {
                    selectedRank = rank;
                    break;
                }
            }
            
            if (selectedRank != null) {
                plugin.getRankManager().setRank(target, selectedRank);
                
                player.closeInventory();
                player.sendMessage(colorize("&a&l(!) &aGranted " + selectedRank.getDisplayName() + " &ato &f" + target.getName()));
                target.sendMessage(colorize("&a&l(!) &aYour rank has been set to " + selectedRank.getDisplayName()));
                
                // Broadcast to staff
                for (Player staff : Bukkit.getOnlinePlayers()) {
                    if (staff.hasPermission("qranks.admin") && staff != player) {
                        staff.sendMessage(colorize("&7[Staff] &f" + player.getName() + " &7granted " + selectedRank.getDisplayName() + " &7to &f" + target.getName()));
                    }
                }
                
                plugin.getGrantSessions().remove(player.getUniqueId());
            }
        }
        
        // Grants History Menu
        if (title.startsWith(ChatColor.translateAlternateColorCodes('&', "&4Grants"))) {
            event.setCancelled(true);
            
            ItemStack clicked = event.getCurrentItem();
            if (clicked == null || clicked.getType() == Material.STAINED_GLASS_PANE || 
                clicked.getType() == Material.SKULL_ITEM || clicked.getType() == Material.BARRIER) {
                return;
            }
            
            // Only green wool (active grants) can be removed
            if (clicked.getType() != Material.WOOL || clicked.getDurability() != 5) {
                return; // Red wool or other = inactive grant
            }
            
            // Get target player UUID
            UUID targetUUID = plugin.getGrantsSessions().get(player.getUniqueId());
            if (targetUUID == null) {
                player.closeInventory();
                return;
            }
            
            // Find the grant by matching the rank name from the item
            String rankName = ChatColor.stripColor(clicked.getItemMeta().getDisplayName());
            java.util.List<pw.vera.qranks.data.Grant> grants = plugin.getRankManager().getGrants(targetUUID);
            
            pw.vera.qranks.data.Grant grantToRemove = null;
            for (pw.vera.qranks.data.Grant grant : grants) {
                if (grant.isActive() && grant.getRank().getName().equalsIgnoreCase(rankName)) {
                    grantToRemove = grant;
                    break;
                }
            }
            
            if (grantToRemove != null) {
                plugin.getRankManager().removeGrant(grantToRemove.getId(), player.getName(), "Removed via GUI");
                
                player.sendMessage(colorize("&c&l(!) &cRemoved " + grantToRemove.getRank().getDisplayName() + 
                    " &cfrom &f" + grantToRemove.getTargetName()));
                
                // Refresh the GUI
                String targetName = grantToRemove.getTargetName();
                player.closeInventory();
                
                // Reopen with updated data
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    plugin.getRankGUI().openGrantsMenu(player, targetUUID, targetName);
                }, 2L);
            }
        }
        
        // Staff List
        if (title.equals(ChatColor.translateAlternateColorCodes('&', "&4Online Staff"))) {
            event.setCancelled(true);
        }
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
