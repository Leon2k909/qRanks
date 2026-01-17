package pw.vera.qranks.data;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * Represents a grant record - when a rank was given to a player
 */
public class Grant {
    
    private int id;
    private UUID targetUuid;
    private String targetName;
    private Rank rank;
    private String grantedBy;
    private long grantedAt;
    private String reason;
    private boolean active;
    private String removedBy;
    private long removedAt;
    private String removeReason;
    
    public Grant(int id, UUID targetUuid, String targetName, Rank rank, 
                 String grantedBy, long grantedAt, String reason, boolean active) {
        this.id = id;
        this.targetUuid = targetUuid;
        this.targetName = targetName;
        this.rank = rank;
        this.grantedBy = grantedBy;
        this.grantedAt = grantedAt;
        this.reason = reason;
        this.active = active;
    }
    
    // Getters
    public int getId() { return id; }
    public UUID getTargetUuid() { return targetUuid; }
    public String getTargetName() { return targetName; }
    public Rank getRank() { return rank; }
    public String getGrantedBy() { return grantedBy; }
    public long getGrantedAt() { return grantedAt; }
    public String getReason() { return reason; }
    public boolean isActive() { return active; }
    public String getRemovedBy() { return removedBy; }
    public long getRemovedAt() { return removedAt; }
    public String getRemoveReason() { return removeReason; }
    
    // Setters
    public void setId(int id) { this.id = id; }
    public void setTargetUuid(UUID targetUuid) { this.targetUuid = targetUuid; }
    public void setTargetName(String targetName) { this.targetName = targetName; }
    public void setRank(Rank rank) { this.rank = rank; }
    public void setGrantedBy(String grantedBy) { this.grantedBy = grantedBy; }
    public void setGrantedAt(long grantedAt) { this.grantedAt = grantedAt; }
    public void setReason(String reason) { this.reason = reason; }
    public void setActive(boolean active) { this.active = active; }
    public void setRemovedBy(String removedBy) { this.removedBy = removedBy; }
    public void setRemovedAt(long removedAt) { this.removedAt = removedAt; }
    public void setRemoveReason(String removeReason) { this.removeReason = removeReason; }
    
    /**
     * Get time since grant was created
     */
    public String getTimeSinceGrant() {
        long diff = System.currentTimeMillis() - grantedAt;
        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        
        if (days > 0) return days + "d ago";
        if (hours > 0) return hours + "h ago";
        if (minutes > 0) return minutes + "m ago";
        return seconds + "s ago";
    }
    
    /**
     * Get formatted date string
     */
    public String getFormattedDate() {
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy HH:mm");
        return sdf.format(new Date(grantedAt));
    }
}
