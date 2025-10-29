package com.examen.hexagonal.domain.componentC;

import com.examen.hexagonal.domain.componentB.UserId;
import java.util.List;
import java.util.Optional;

/**
 * 🔌 Puerto Primario - NotificationService
 * Define el contrato para operaciones relacionadas con notificaciones.
 * Este puerto será implementado por la capa de aplicación.
 */
public interface NotificationService {
    
    /**
     * Envía una notificación a un usuario
     */
    Notification sendNotification(UserId recipientId, String subject, String message,
                                NotificationType type, NotificationChannel channel,
                                NotificationPriority priority);
    
    /**
     * Envía una notificación de bienvenida
     */
    Notification sendWelcomeNotification(UserId recipientId, NotificationChannel channel);
    
    /**
     * Envía notificación de confirmación de pedido
     */
    Notification sendOrderConfirmation(UserId recipientId, String orderDetails, 
                                     NotificationChannel channel);
    
    /**
     * Envía notificación de pago exitoso
     */
    Notification sendPaymentSuccess(UserId recipientId, String paymentDetails,
                                  NotificationChannel channel);
    
    /**
     * Envía alerta de seguridad
     */
    Notification sendSecurityAlert(UserId recipientId, String alertMessage,
                                 NotificationChannel channel);
    
    /**
     * Busca una notificación por ID
     */
    Optional<Notification> findNotificationById(NotificationId notificationId);
    
    /**
     * Obtiene todas las notificaciones de un usuario
     */
    List<Notification> findNotificationsByUser(UserId userId);
    
    /**
     * Obtiene notificaciones pendientes de un usuario
     */
    List<Notification> findPendingNotificationsByUser(UserId userId);
    
    /**
     * Obtiene notificaciones no leídas de un usuario
     */
    List<Notification> findUnreadNotificationsByUser(UserId userId);
    
    /**
     * Obtiene notificaciones por tipo
     */
    List<Notification> findNotificationsByType(NotificationType type);
    
    /**
     * Obtiene notificaciones por canal
     */
    List<Notification> findNotificationsByChannel(NotificationChannel channel);
    
    /**
     * Obtiene notificaciones por prioridad
     */
    List<Notification> findNotificationsByPriority(NotificationPriority priority);
    
    /**
     * Marca una notificación como leída
     */
    Notification markAsRead(NotificationId notificationId);
    
    /**
     * Reintenta enviar una notificación fallida
     */
    Notification retryNotification(NotificationId notificationId);
    
    /**
     * Procesa notificaciones pendientes (para jobs en background)
     */
    void processPendingNotifications();
    
    /**
     * Limpia notificaciones expiradas
     */
    void cleanupExpiredNotifications();
    
    /**
     * Obtiene estadísticas de notificaciones
     */
    NotificationStats getNotificationStats(UserId userId);
}