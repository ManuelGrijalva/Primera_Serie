package com.examen.hexagonal.domain.componentC;

import java.util.Objects;
import java.util.UUID;

/**
 * 🆔 Value Object - NotificationId
 * Identifica de forma única una notificación en el sistema.
 */
public class NotificationId {
    
    private final String value;
    
    private NotificationId(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("NotificationId cannot be null or empty");
        }
        this.value = value.trim();
    }
    
    public static NotificationId of(String value) {
        return new NotificationId(value);
    }
    
    public static NotificationId generate() {
        return new NotificationId(UUID.randomUUID().toString());
    }
    
    public String getValue() {
        return value;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        NotificationId that = (NotificationId) o;
        return Objects.equals(value, that.value);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
    
    @Override
    public String toString() {
        return "NotificationId{" + value + "}";
    }
}

/**
 * 📧 Enum - NotificationType
 * Tipos de notificaciones disponibles
 */
enum NotificationType {
    WELCOME("Welcome"),
    ORDER_CONFIRMATION("Order Confirmation"),
    PAYMENT_SUCCESS("Payment Success"),
    PAYMENT_FAILED("Payment Failed"),
    SHIPPING_UPDATE("Shipping Update"),
    PROMOTION("Promotion"),
    SECURITY_ALERT("Security Alert"),
    SYSTEM_UPDATE("System Update"),
    REMINDER("Reminder"),
    CUSTOM("Custom");
    
    private final String displayName;
    
    NotificationType(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}

/**
 * 📱 Enum - NotificationChannel
 * Canales de envío de notificaciones
 */
enum NotificationChannel {
    EMAIL("Email"),
    SMS("SMS"),
    PUSH("Push Notification"),
    IN_APP("In-App Notification"),
    SLACK("Slack"),
    WEBHOOK("Webhook");
    
    private final String displayName;
    
    NotificationChannel(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}

/**
 * ⚡ Enum - NotificationPriority
 * Prioridades de notificaciones
 */
enum NotificationPriority {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High"),
    URGENT("Urgent");
    
    private final String displayName;
    
    NotificationPriority(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}

/**
 * 📊 Enum - NotificationStatus
 * Estados de las notificaciones
 */
enum NotificationStatus {
    PENDING("Pending"),
    SENT("Sent"),
    FAILED("Failed"),
    READ("Read"),
    EXPIRED("Expired");
    
    private final String displayName;
    
    NotificationStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}