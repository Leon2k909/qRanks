package pw.vera.qranks.data;

import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;

/**
 * MineHQ Style Ranks
 * Ordered by weight (highest first)
 */
public enum Rank {
    
    // Staff Ranks
    OWNER("Owner", "&4", "Owner", 100, Material.REDSTONE_BLOCK, Color.fromRGB(170, 0, 0), true),
    DEVELOPER("Developer", "&b", "Developer", 95, Material.COMMAND, Color.fromRGB(85, 255, 255), true),
    ADMIN("Admin", "&c", "Admin", 90, Material.DIAMOND, Color.fromRGB(255, 85, 85), true),
    SRMOD("Sr.Mod", "&9", "Sr.Mod", 80, Material.DIAMOND_SWORD, Color.fromRGB(85, 85, 255), true),
    MOD("Mod", "&5", "Mod", 70, Material.IRON_SWORD, Color.fromRGB(170, 0, 170), true),
    TRIAL("Trial", "&e", "Trial", 60, Material.BOOK, Color.fromRGB(255, 255, 85), true),
    
    // Donator Ranks  
    FAMOUS("Famous", "&d", "Famous", 50, Material.NETHER_STAR, Color.fromRGB(255, 85, 255), false),
    YOUTUBE("YouTube", "&c", "You&fTube", 45, Material.REDSTONE_TORCH_ON, Color.fromRGB(255, 85, 85), false),
    PARTNER("Partner", "&5", "Partner", 42, Material.EYE_OF_ENDER, Color.fromRGB(170, 0, 170), false),
    
    // Premium Ranks
    PLATINUM("Platinum", "&3", "Platinum", 35, Material.DIAMOND_BLOCK, Color.fromRGB(0, 170, 170), false),
    GOLD("Gold", "&6", "Gold", 30, Material.GOLD_INGOT, Color.fromRGB(255, 170, 0), false),
    SILVER("Silver", "&7", "Silver", 25, Material.IRON_INGOT, Color.fromRGB(170, 170, 170), false),
    BRONZE("Bronze", "&c", "Bronze", 20, Material.BRICK, Color.fromRGB(255, 85, 85), false),
    
    // Default
    DEFAULT("Default", "&7", "", 10, Material.PAPER, Color.fromRGB(170, 170, 170), false);

    private final String name;
    private final String color;
    private final String prefix;
    private final int weight;
    private final Material icon;
    private final Color armorColor;
    private final boolean staff;

    Rank(String name, String color, String prefix, int weight, Material icon, Color armorColor, boolean staff) {
        this.name = name;
        this.color = color;
        this.prefix = prefix;
        this.weight = weight;
        this.icon = icon;
        this.armorColor = armorColor;
        this.staff = staff;
    }

    public String getName() { return name; }
    public String getColor() { return color; }
    public String getPrefix() { return prefix; }
    public int getWeight() { return weight; }
    public Material getIcon() { return icon; }
    public Color getArmorColor() { return armorColor; }
    public boolean isStaff() { return staff; }
    
    public String getDisplayName() {
        if (prefix.isEmpty()) {
            return ChatColor.translateAlternateColorCodes('&', color + name);
        }
        return ChatColor.translateAlternateColorCodes('&', color + prefix);
    }
    
    public String getColoredName() {
        return ChatColor.translateAlternateColorCodes('&', color + name);
    }
    
    public ChatColor getChatColor() {
        String code = color.replace("&", "");
        if (code.isEmpty()) return ChatColor.GRAY;
        return ChatColor.getByChar(code.charAt(0));
    }
    
    public static Rank fromName(String name) {
        for (Rank rank : values()) {
            if (rank.getName().equalsIgnoreCase(name)) {
                return rank;
            }
        }
        return DEFAULT;
    }
    
    public static Rank[] getStaffRanks() {
        return new Rank[] { OWNER, DEVELOPER, ADMIN, SRMOD, MOD, TRIAL };
    }
    
    public static Rank[] getDonatorRanks() {
        return new Rank[] { FAMOUS, YOUTUBE, PARTNER };
    }
    
    public static Rank[] getPremiumRanks() {
        return new Rank[] { PLATINUM, GOLD, SILVER, BRONZE };
    }
}
