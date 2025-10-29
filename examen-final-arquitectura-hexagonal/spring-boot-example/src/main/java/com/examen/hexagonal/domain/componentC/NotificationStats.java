package com.examen.hexagonal.domain.componentC;

/**
 * 📊 Value Object - NotificationStats
 * Estadísticas de notificaciones para un usuario
 */
public class NotificationStats {
    
    private final int totalNotifications;
    private final int pendingNotifications;
    private final int sentNotifications;
    private final int failedNotifications;
    private final int readNotifications;
    private final int unreadNotifications;
    
    public NotificationStats(int totalNotifications, int pendingNotifications, 
                           int sentNotifications, int failedNotifications,
                           int readNotifications, int unreadNotifications) {
        this.totalNotifications = totalNotifications;
        this.pendingNotifications = pendingNotifications;
        this.sentNotifications = sentNotifications;
        this.failedNotifications = failedNotifications;
        this.readNotifications = readNotifications;
        this.unreadNotifications = unreadNotifications;
    }
    
    public static NotificationStats empty() {
        return new NotificationStats(0, 0, 0, 0, 0, 0);
    }
    
    public int getTotalNotifications() {
        return totalNotifications;
    }
    
    public int getPendingNotifications() {
        return pendingNotifications;
    }
    
    public int getSentNotifications() {
        return sentNotifications;
    }
    
    public int getFailedNotifications() {
        return failedNotifications;
    }
    
    public int getReadNotifications() {
        return readNotifications;
    }
    
    public int getUnreadNotifications() {
        return unreadNotifications;
    }
    
    public double getReadPercentage() {
        return totalNotifications > 0 ? (double) readNotifications / totalNotifications * 100 : 0;
    }
    
    public double getFailureRate() {
        return totalNotifications > 0 ? (double) failedNotifications / totalNotifications * 100 : 0;
    }
    
    @Override
    public String toString() {
        return String.format("NotificationStats{total=%d, pending=%d, sent=%d, failed=%d, read=%d, unread=%d}",
                           totalNotifications, pendingNotifications, sentNotifications, 
                           failedNotifications, readNotifications, unreadNotifications);
    }
}