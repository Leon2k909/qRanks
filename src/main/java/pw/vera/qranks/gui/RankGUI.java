package pw.vera.qranks.gui;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import pw.vera.qranks.data.Rank;
import pw.vera.qranks.qRanks;

import java.util.Arrays;
import java.util.UUID;

public class RankGUI {

    private final qRanks plugin;

    public RankGUI(qRanks plugin) {
        this.plugin = plugin;
    }

    /**
     * Opens the main grant menu for selecting a rank category
     */
    public void openGrantMenu(Player admin, Player target) {
        Inventory gui = Bukkit.createInventory(null, 45, colorize("&4Grant Rank &8» &f" + target.getName()));

        // Target player head in center top
        ItemStack head = new ItemStack(Material.SKULL_ITEM, 1, (short) 3);
        SkullMeta headMeta = (SkullMeta) head.getItemMeta();
        headMeta.setOwner(target.getName());
        Rank currentRank = plugin.getRankManager().getRank(target);
        headMeta.setDisplayName(colorize("&e" + target.getName()));
        headMeta.setLore(Arrays.asList(
            colorize("&7Current Rank: " + currentRank.getDisplayName()),
            "",
            colorize("&7Select a rank below to grant")
        ));
        head.setItemMeta(headMeta);
        gui.setItem(4, head);

        // Staff Ranks Section (Red Glass Label)
        gui.setItem(18, createLabel(Material.STAINED_GLASS_PANE, 14, "&c&lSTAFF RANKS"));
        int staffSlot = 19;
        for (Rank rank : Rank.getStaffRanks()) {
            gui.setItem(staffSlot++, createRankItem(rank, currentRank));
        }

        // Donator Ranks Section (Pink Glass Label)  
        gui.setItem(27, createLabel(Material.STAINED_GLASS_PANE, 6, "&d&lSPECIAL RANKS"));
        int donatorSlot = 28;
        for (Rank rank : Rank.getDonatorRanks()) {
            gui.setItem(donatorSlot++, createRankItem(rank, currentRank));
        }

        // Premium Ranks Section (Yellow Glass Label)
        gui.setItem(36, createLabel(Material.STAINED_GLASS_PANE, 4, "&6&lPREMIUM RANKS"));
        int premiumSlot = 37;
        for (Rank rank : Rank.getPremiumRanks()) {
            gui.setItem(premiumSlot++, createRankItem(rank, currentRank));
        }
        // Add Default rank
        gui.setItem(premiumSlot, createRankItem(Rank.DEFAULT, currentRank));

        // Fill empty with black glass
        ItemStack filler = new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) 15);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);
        
        for (int i = 0; i < 45; i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, filler);
            }
        }

        // Store target UUID for click handling
        plugin.getGrantSessions().put(admin.getUniqueId(), target.getUniqueId());

        admin.openInventory(gui);
    }

    private ItemStack createRankItem(Rank rank, Rank currentRank) {
        ItemStack item = new ItemStack(rank.getIcon());
        ItemMeta meta = item.getItemMeta();
        
        boolean isCurrent = rank == currentRank;
        
        meta.setDisplayName(colorize(rank.getColor() + "&l" + rank.getName().toUpperCase()));
        meta.setLore(Arrays.asList(
            "",
            colorize("&7Prefix: " + rank.getDisplayName()),
            colorize("&7Weight: &f" + rank.getWeight()),
            colorize("&7Staff: " + (rank.isStaff() ? "&aYes" : "&cNo")),
            "",
            isCurrent ? colorize("&a✓ Current Rank") : colorize("&eClick to grant!")
        ));
        
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack createLabel(Material material, int data, String name) {
        ItemStack item = new ItemStack(material, 1, (short) data);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(colorize(name));
        item.setItemMeta(meta);
        return item;
    }

    /**
     * Opens the staff list GUI
     */
    public void openStaffList(Player player) {
        Inventory gui = Bukkit.createInventory(null, 54, colorize("&4Online Staff"));

        int slot = 0;
        for (Player online : Bukkit.getOnlinePlayers()) {
            Rank rank = plugin.getRankManager().getRank(online);
            if (rank.isStaff()) {
                ItemStack head = new ItemStack(Material.SKULL_ITEM, 1, (short) 3);
                SkullMeta meta = (SkullMeta) head.getItemMeta();
                meta.setOwner(online.getName());
                meta.setDisplayName(colorize(rank.getColor() + online.getName()));
                meta.setLore(Arrays.asList(
                    colorize("&7Rank: " + rank.getDisplayName()),
                    "",
                    colorize("&7" + (online.isOp() ? "&aOnline" : "&cOffline"))
                ));
                head.setItemMeta(meta);
                gui.setItem(slot++, head);
                
                if (slot >= 54) break;
            }
        }

        // Fill empty with gray glass
        ItemStack filler = new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) 7);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);
        
        for (int i = slot; i < 54; i++) {
            gui.setItem(i, filler);
        }

        if (slot == 0) {
            ItemStack noStaff = new ItemStack(Material.BARRIER);
            ItemMeta noStaffMeta = noStaff.getItemMeta();
            noStaffMeta.setDisplayName(colorize("&cNo staff online"));
            noStaff.setItemMeta(noStaffMeta);
            gui.setItem(22, noStaff);
        }

        player.openInventory(gui);
    }
    
    /**
     * Opens the grants history menu for a player
     */
    public void openGrantsMenu(Player admin, UUID targetUuid, String targetName) {
        java.util.List<pw.vera.qranks.data.Grant> grants = plugin.getRankManager().getGrants(targetUuid);
        Rank currentRank = plugin.getRankManager().getRank(targetUuid);
        
        int size = Math.max(27, Math.min(54, ((grants.size() / 7) + 2) * 9));
        Inventory gui = Bukkit.createInventory(null, size, colorize("&4Grants &8» &f" + targetName));
        
        // Target player head in center top
        ItemStack head = new ItemStack(Material.SKULL_ITEM, 1, (short) 3);
        SkullMeta headMeta = (SkullMeta) head.getItemMeta();
        headMeta.setOwner(targetName);
        headMeta.setDisplayName(colorize("&e" + targetName));
        headMeta.setLore(Arrays.asList(
            colorize("&7Current Rank: " + currentRank.getDisplayName()),
            colorize("&7Total Grants: &f" + grants.size()),
            "",
            colorize("&7Click a grant to remove it")
        ));
        head.setItemMeta(headMeta);
        gui.setItem(4, head);
        
        // List all grants
        int slot = 9;
        for (pw.vera.qranks.data.Grant grant : grants) {
            if (slot >= size - 9) break;
            
            ItemStack item;
            if (grant.isActive()) {
                item = new ItemStack(Material.WOOL, 1, (short) 5); // Green wool for active
            } else {
                item = new ItemStack(Material.WOOL, 1, (short) 14); // Red wool for inactive
            }
            
            ItemMeta meta = item.getItemMeta();
            meta.setDisplayName(colorize(grant.getRank().getColor() + "&l" + grant.getRank().getName()));
            
            java.util.List<String> lore = new java.util.ArrayList<>();
            lore.add("");
            lore.add(colorize("&7Granted by: &f" + grant.getGrantedBy()));
            lore.add(colorize("&7Date: &f" + grant.getFormattedDate()));
            lore.add(colorize("&7Time: &f" + grant.getTimeSinceGrant()));
            if (grant.getReason() != null && !grant.getReason().isEmpty()) {
                lore.add(colorize("&7Reason: &f" + grant.getReason()));
            }
            lore.add("");
            if (grant.isActive()) {
                lore.add(colorize("&a✓ ACTIVE"));
                lore.add("");
                lore.add(colorize("&c&lClick to remove grant"));
            } else {
                lore.add(colorize("&c✗ REMOVED"));
                if (grant.getRemovedBy() != null) {
                    lore.add(colorize("&7Removed by: &f" + grant.getRemovedBy()));
                }
                if (grant.getRemoveReason() != null && !grant.getRemoveReason().isEmpty()) {
                    lore.add(colorize("&7Remove reason: &f" + grant.getRemoveReason()));
                }
            }
            
            meta.setLore(lore);
            item.setItemMeta(meta);
            gui.setItem(slot++, item);
        }
        
        // Fill empty with black glass
        ItemStack filler = new ItemStack(Material.STAINED_GLASS_PANE, 1, (short) 15);
        ItemMeta fillerMeta = filler.getItemMeta();
        fillerMeta.setDisplayName(" ");
        filler.setItemMeta(fillerMeta);
        
        for (int i = 0; i < size; i++) {
            if (gui.getItem(i) == null) {
                gui.setItem(i, filler);
            }
        }
        
        // Store session for click handling
        plugin.getGrantsSessions().put(admin.getUniqueId(), targetUuid);
        
        admin.openInventory(gui);
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
