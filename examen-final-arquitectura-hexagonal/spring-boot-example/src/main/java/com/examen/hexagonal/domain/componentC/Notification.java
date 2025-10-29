package com.examen.hexagonal.domain.componentC;

import com.examen.hexagonal.domain.componentB.UserId;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 📧 Entidad de Dominio - Notification
 * Representa una notificación en el sistema.
 * Contiene lógica de negocio relacionada con envío y gestión de notificaciones.
 */
public class Notification {
    
    private final NotificationId id;
    private final UserId recipientId;
    private final String subject;
    private final String message;
    private final NotificationType type;
    private final NotificationChannel channel;
    private final NotificationPriority priority;
    private NotificationStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime sentAt;
    private LocalDateTime readAt;
    private int retryCount;
    private String failureReason;
    
    // Constructor para crear nueva notificación
    public Notification(UserId recipientId, String subject, String message, 
                       NotificationType type, NotificationChannel channel, 
                       NotificationPriority priority) {
        this.id = NotificationId.generate();
        this.recipientId = Objects.requireNonNull(recipientId, "Recipient ID cannot be null");
        this.subject = validateSubject(subject);
        this.message = validateMessage(message);
        this.type = Objects.requireNonNull(type, "Notification type cannot be null");
        this.channel = Objects.requireNonNull(channel, "Notification channel cannot be null");
        this.priority = Objects.requireNonNull(priority, "Notification priority cannot be null");
        this.status = NotificationStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.retryCount = 0;
    }
    
    // Constructor para reconstruir desde persistencia
    public Notification(NotificationId id, UserId recipientId, String subject, String message,
                       NotificationType type, NotificationChannel channel, NotificationPriority priority,
                       NotificationStatus status, LocalDateTime createdAt, LocalDateTime sentAt,
                       LocalDateTime readAt, int retryCount, String failureReason) {
        this.id = Objects.requireNonNull(id, "Notification ID cannot be null");
        this.recipientId = Objects.requireNonNull(recipientId, "Recipient ID cannot be null");
        this.subject = subject;
        this.message = message;
        this.type = type;
        this.channel = channel;
        this.priority = priority;
        this.status = status;
        this.createdAt = createdAt;
        this.sentAt = sentAt;
        this.readAt = readAt;
        this.retryCount = retryCount;
        this.failureReason = failureReason;
    }
    
    // 🎯 LÓGICA DE NEGOCIO
    
    public void markAsSent() {
        if (this.status == NotificationStatus.SENT) {
            throw new IllegalStateException("Notification is already marked as sent");
        }
        if (this.status == NotificationStatus.FAILED && this.retryCount >= getMaxRetries()) {
            throw new IllegalStateException("Cannot mark as sent a notification that has exceeded retry limit");
        }
        
        this.status = NotificationStatus.SENT;
        this.sentAt = LocalDateTime.now();
        this.failureReason = null;
    }
    
    public void markAsFailed(String reason) {
        this.status = NotificationStatus.FAILED;
        this.failureReason = reason;
        this.retryCount++;
    }
    
    public void markAsRead() {
        if (this.status != NotificationStatus.SENT) {
            throw new IllegalStateException("Cannot mark as read a notification that hasn't been sent");
        }
        
        this.status = NotificationStatus.READ;
        this.readAt = LocalDateTime.now();
    }
    
    public boolean canBeRetried() {
        return this.status == NotificationStatus.FAILED && 
               this.retryCount < getMaxRetries();
    }
    
    public void retry() {
        if (!canBeRetried()) {
            throw new IllegalStateException("Notification cannot be retried");
        }
        
        this.status = NotificationStatus.PENDING;
        this.failureReason = null;
    }
    
    public boolean isPending() {
        return this.status == NotificationStatus.PENDING;
    }
    
    public boolean isSent() {
        return this.status == NotificationStatus.SENT;
    }
    
    public boolean isFailed() {
        return this.status == NotificationStatus.FAILED;
    }
    
    public boolean isRead() {
        return this.status == NotificationStatus.READ;
    }
    
    public boolean isHighPriority() {
        return this.priority == NotificationPriority.HIGH || this.priority == NotificationPriority.URGENT;
    }
    
    public boolean isExpired() {
        if (this.status == NotificationStatus.SENT || this.status == NotificationStatus.READ) {
            return false;
        }
        
        LocalDateTime expirationTime = this.createdAt.plusHours(getExpirationHours());
        return LocalDateTime.now().isAfter(expirationTime);
    }
    
    private String validateSubject(String subject) {
        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException("Notification subject cannot be null or empty");
        }
        if (subject.length() > 200) {
            throw new IllegalArgumentException("Notification subject cannot exceed 200 characters");
        }
        return subject.trim();
    }
    
    private String validateMessage(String message) {
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Notification message cannot be null or empty");
        }
        if (message.length() > 1000) {
            throw new IllegalArgumentException("Notification message cannot exceed 1000 characters");
        }
        return message.trim();
    }
    
    private int getMaxRetries() {
        return switch (this.priority) {
            case URGENT -> 5;
            case HIGH -> 3;
            case MEDIUM -> 2;
            case LOW -> 1;
        };
    }
    
    private int getExpirationHours() {
        return switch (this.priority) {
            case URGENT -> 1;
            case HIGH -> 6;
            case MEDIUM -> 24;
            case LOW -> 72;
        };
    }
    
    // 📖 GETTERS (Read-only access)
    
    public NotificationId getId() {
        return id;
    }
    
    public UserId getRecipientId() {
        return recipientId;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public String getMessage() {
        return message;
    }
    
    public NotificationType getType() {
        return type;
    }
    
    public NotificationChannel getChannel() {
        return channel;
    }
    
    public NotificationPriority getPriority() {
        return priority;
    }
    
    public NotificationStatus getStatus() {
        return status;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getSentAt() {
        return sentAt;
    }
    
    public LocalDateTime getReadAt() {
        return readAt;
    }
    
    public int getRetryCount() {
        return retryCount;
    }
    
    public String getFailureReason() {
        return failureReason;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Notification that = (Notification) o;
        return Objects.equals(id, that.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("Notification{id=%s, type=%s, channel=%s, status=%s, priority=%s}", 
                           id, type, channel, status, priority);
    }
}