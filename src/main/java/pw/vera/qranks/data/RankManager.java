package pw.vera.qranks.data;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;
import pw.vera.qranks.qRanks;

import java.sql.*;
import java.util.*;

public class RankManager {

    private final qRanks plugin;
    private final Map<UUID, Rank> playerRanks = new HashMap<>();
    private final Map<UUID, PermissionAttachment> permissionAttachments = new HashMap<>();
    private Connection connection;
    
    // Database config
    private static final String DB_HOST = "127.0.0.1";
    private static final int DB_PORT = 3306;
    private static final String DB_NAME = "vera_hub";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "veramc2026";

    public RankManager(qRanks plugin) {
        this.plugin = plugin;
        connectDatabase();
        createTables();
        loadData();
    }
    
    private void connectDatabase() {
        try {
            Class.forName("com.mysql.jdbc.Driver");
            String url = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME + 
                "?useSSL=false&autoReconnect=true";
            connection = DriverManager.getConnection(url, DB_USER, DB_PASS);
            plugin.getLogger().info("Connected to MySQL database!");
        } catch (Exception e) {
            plugin.getLogger().severe("Failed to connect to MySQL: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void createTables() {
        // Main players table
        String playerSql = "CREATE TABLE IF NOT EXISTS qranks_players (" +
            "uuid VARCHAR(36) PRIMARY KEY," +
            "name VARCHAR(16)," +
            "rank_name VARCHAR(32) DEFAULT 'Default'," +
            "granted_by VARCHAR(16)," +
            "granted_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")";
        
        // Grant history table
        String grantsSql = "CREATE TABLE IF NOT EXISTS qranks_grants (" +
            "id INT AUTO_INCREMENT PRIMARY KEY," +
            "uuid VARCHAR(36) NOT NULL," +
            "name VARCHAR(16)," +
            "rank_name VARCHAR(32) NOT NULL," +
            "granted_by VARCHAR(16)," +
            "granted_at BIGINT," +
            "reason TEXT," +
            "active BOOLEAN DEFAULT TRUE," +
            "removed_by VARCHAR(16)," +
            "removed_at BIGINT," +
            "remove_reason TEXT," +
            "INDEX idx_uuid (uuid)," +
            "INDEX idx_active (uuid, active)" +
            ")";
            
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(playerSql);
            stmt.executeUpdate(grantsSql);
            plugin.getLogger().info("qranks tables ready!");
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to create tables: " + e.getMessage());
        }
    }

    private void loadData() {
        String sql = "SELECT uuid, rank_name FROM qranks_players";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                UUID uuid = UUID.fromString(rs.getString("uuid"));
                String rankName = rs.getString("rank_name");
                Rank rank = Rank.fromName(rankName);
                playerRanks.put(uuid, rank);
            }
            plugin.getLogger().info("Loaded " + playerRanks.size() + " player ranks from MySQL.");
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to load ranks: " + e.getMessage());
        }
    }

    public void saveData() {
        // Data is saved immediately on setRank, this is for shutdown cleanup
    }
    
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                plugin.getLogger().info("MySQL connection closed.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public Rank getRank(Player player) {
        return playerRanks.getOrDefault(player.getUniqueId(), Rank.DEFAULT);
    }

    public Rank getRank(UUID uuid) {
        return playerRanks.getOrDefault(uuid, Rank.DEFAULT);
    }

    public void setRank(Player player, Rank rank) {
        setRank(player.getUniqueId(), player.getName(), rank, "Console");
    }
    
    public void setRank(Player player, Rank rank, String grantedBy) {
        setRank(player.getUniqueId(), player.getName(), rank, grantedBy);
    }

    public void setRank(UUID uuid, Rank rank) {
        Player player = Bukkit.getPlayer(uuid);
        String name = player != null ? player.getName() : "Unknown";
        setRank(uuid, name, rank, "Console");
    }
    
    public void setRank(UUID uuid, String playerName, Rank rank, String grantedBy) {
        setRank(uuid, playerName, rank, grantedBy, "Rank granted");
    }
    
    public void setRank(UUID uuid, String playerName, Rank rank, String grantedBy, String reason) {
        // Deactivate any previous grants for this player (same rank)
        deactivateGrants(uuid);
        
        playerRanks.put(uuid, rank);
        
        // Save to main players table
        String sql = "INSERT INTO qranks_players (uuid, name, rank_name, granted_by, granted_at) " +
            "VALUES (?, ?, ?, ?, NOW()) " +
            "ON DUPLICATE KEY UPDATE name = ?, rank_name = ?, granted_by = ?, granted_at = NOW()";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.setString(2, playerName);
            ps.setString(3, rank.getName());
            ps.setString(4, grantedBy);
            ps.setString(5, playerName);
            ps.setString(6, rank.getName());
            ps.setString(7, grantedBy);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to save rank: " + e.getMessage());
        }
        
        // Add to grant history
        addGrant(uuid, playerName, rank, grantedBy, reason);
        
        // Update player permissions if online
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            updatePlayerPermissions(player, rank);
        }
    }
    
    /**
     * Add a grant record to history
     */
    private void addGrant(UUID uuid, String playerName, Rank rank, String grantedBy, String reason) {
        String sql = "INSERT INTO qranks_grants (uuid, name, rank_name, granted_by, granted_at, reason, active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, TRUE)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.setString(2, playerName);
            ps.setString(3, rank.getName());
            ps.setString(4, grantedBy);
            ps.setLong(5, System.currentTimeMillis());
            ps.setString(6, reason);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to add grant: " + e.getMessage());
        }
    }
    
    /**
     * Deactivate all active grants for a player (when setting new rank)
     */
    private void deactivateGrants(UUID uuid) {
        String sql = "UPDATE qranks_grants SET active = FALSE WHERE uuid = ? AND active = TRUE";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to deactivate grants: " + e.getMessage());
        }
    }
    
    /**
     * Get all grants for a player (for /grants GUI)
     */
    public List<Grant> getGrants(UUID uuid) {
        List<Grant> grants = new ArrayList<>();
        String sql = "SELECT * FROM qranks_grants WHERE uuid = ? ORDER BY granted_at DESC";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Grant grant = new Grant(
                    rs.getInt("id"),
                    UUID.fromString(rs.getString("uuid")),
                    rs.getString("name"),
                    Rank.fromName(rs.getString("rank_name")),
                    rs.getString("granted_by"),
                    rs.getLong("granted_at"),
                    rs.getString("reason"),
                    rs.getBoolean("active")
                );
                grant.setRemovedBy(rs.getString("removed_by"));
                grant.setRemovedAt(rs.getLong("removed_at"));
                grant.setRemoveReason(rs.getString("remove_reason"));
                grants.add(grant);
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to get grants: " + e.getMessage());
        }
        return grants;
    }
    
    /**
     * Remove a specific grant by ID
     */
    public void removeGrant(int grantId, String removedBy, String reason) {
        // Get the grant first
        Grant grant = getGrantById(grantId);
        if (grant == null) return;
        
        // Mark grant as inactive
        String sql = "UPDATE qranks_grants SET active = FALSE, removed_by = ?, removed_at = ?, remove_reason = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, removedBy);
            ps.setLong(2, System.currentTimeMillis());
            ps.setString(3, reason);
            ps.setInt(4, grantId);
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to remove grant: " + e.getMessage());
        }
        
        // Recalculate player's rank (highest active grant or default)
        recalculateRank(grant.getTargetUuid());
    }
    
    /**
     * Get a grant by ID
     */
    public Grant getGrantById(int grantId) {
        String sql = "SELECT * FROM qranks_grants WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, grantId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Grant grant = new Grant(
                    rs.getInt("id"),
                    UUID.fromString(rs.getString("uuid")),
                    rs.getString("name"),
                    Rank.fromName(rs.getString("rank_name")),
                    rs.getString("granted_by"),
                    rs.getLong("granted_at"),
                    rs.getString("reason"),
                    rs.getBoolean("active")
                );
                return grant;
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to get grant: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Recalculate a player's rank based on highest active grant
     */
    private void recalculateRank(UUID uuid) {
        // Find highest weight active grant
        String sql = "SELECT rank_name FROM qranks_grants WHERE uuid = ? AND active = TRUE ORDER BY id DESC LIMIT 1";
        Rank newRank = Rank.DEFAULT;
        
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                newRank = Rank.fromName(rs.getString("rank_name"));
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to recalculate rank: " + e.getMessage());
        }
        
        // Update cache and main table
        playerRanks.put(uuid, newRank);
        
        String updateSql = "UPDATE qranks_players SET rank_name = ? WHERE uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(updateSql)) {
            ps.setString(1, newRank.getName());
            ps.setString(2, uuid.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to update rank: " + e.getMessage());
        }
        
        // Update player permissions if online
        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            updatePlayerPermissions(player, newRank);
        }
    }
    
    /**
     * Get UUID by player name from database
     */
    public UUID getUUIDByName(String name) {
        String sql = "SELECT uuid FROM qranks_players WHERE name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return UUID.fromString(rs.getString("uuid"));
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to get UUID: " + e.getMessage());
        }
        return null;
    }

    private void updatePlayerPermissions(Player player, Rank rank) {
        // Remove old permission attachment
        PermissionAttachment old = permissionAttachments.remove(player.getUniqueId());
        if (old != null) {
            player.removeAttachment(old);
        }
        
        // Create new attachment
        PermissionAttachment attachment = player.addAttachment(plugin);
        permissionAttachments.put(player.getUniqueId(), attachment);
        
        // Set OP for staff ranks
        if (rank.isStaff()) {
            player.setOp(true);
        }
        
        // Add permissions for this rank AND all lower weight ranks (inheritance)
        for (Rank r : Rank.values()) {
            if (r.getWeight() <= rank.getWeight()) {
                // Add permissions for this rank
                addRankPermissions(attachment, r);
            }
        }
    }
    
    /**
     * Add permissions for a specific rank
     */
    private void addRankPermissions(PermissionAttachment attachment, Rank rank) {
        // Default permissions for everyone
        attachment.setPermission("qranks.chat", true);
        
        // Rank-specific permissions
        switch (rank) {
            case OWNER:
            case DEVELOPER:
            case ADMIN:
                attachment.setPermission("qranks.admin", true);
                attachment.setPermission("qranks.grant", true);
                // Fall through
            case SRMOD:
            case MOD:
            case TRIAL:
                attachment.setPermission("qranks.staff", true);
                attachment.setPermission("qranks.staffchat", true);
                break;
            case FAMOUS:
            case YOUTUBE:
            case PARTNER:
                attachment.setPermission("qranks.special", true);
                break;
            case PLATINUM:
                attachment.setPermission("qranks.platinum", true);
                // Fall through
            case GOLD:
                attachment.setPermission("qranks.gold", true);
                // Fall through
            case SILVER:
                attachment.setPermission("qranks.silver", true);
                // Fall through
            case BRONZE:
                attachment.setPermission("qranks.bronze", true);
                break;
            default:
                break;
        }
    }
    
    /**
     * Clean up permissions on player quit
     */
    public void unloadPlayer(Player player) {
        PermissionAttachment attachment = permissionAttachments.remove(player.getUniqueId());
        if (attachment != null) {
            player.removeAttachment(attachment);
        }
    }

    public void loadPlayer(Player player) {
        UUID uuid = player.getUniqueId();
        
        // Always force reload from database to sync across servers
        // Check if already cached
        // if (playerRanks.containsKey(uuid)) {
        //    return;
        // }
        
        // Load from database
        String sql = "SELECT rank_name FROM qranks_players WHERE uuid = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Rank rank = Rank.fromName(rs.getString("rank_name"));
                playerRanks.put(uuid, rank);
            } else {
                // New player, insert default rank
                playerRanks.put(uuid, Rank.DEFAULT);
                String insertSql = "INSERT INTO qranks_players (uuid, name, rank_name) VALUES (?, ?, 'Default')";
                try (PreparedStatement insertPs = connection.prepareStatement(insertSql)) {
                    insertPs.setString(1, uuid.toString());
                    insertPs.setString(2, player.getName());
                    insertPs.executeUpdate();
                }
            }
        } catch (SQLException e) {
            plugin.getLogger().severe("Failed to load player rank: " + e.getMessage());
            playerRanks.put(uuid, Rank.DEFAULT);
        }
    }
}
