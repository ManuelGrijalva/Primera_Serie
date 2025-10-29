package com.examen.hexagonal.domain.componentB;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 👤 Entidad de Dominio - User
 * Representa un usuario en el sistema.
 * Contiene lógica de negocio relacionada con usuarios y autenticación.
 * 
 * Principios aplicados:
 * - Rica en comportamiento
 * - Validaciones de dominio
 * - Inmutable donde sea posible
 * - Sin dependencias de infraestructura
 */
public class User {
    
    private final UserId id;
    private String firstName;
    private String lastName;
    private Email email;
    private String hashedPassword;
    private UserRole role;
    private UserStatus status;
    private UserPreferences preferences;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLoginAt;
    
    // Constructor para crear nuevo usuario
    public User(String firstName, String lastName, Email email, String hashedPassword) {
        this.id = UserId.generate();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = UserStatus.ACTIVE;
        this.role = UserRole.CUSTOMER;
        this.preferences = UserPreferences.defaultPreferences();
        
        this.changeFirstName(firstName);
        this.changeLastName(lastName);
        this.changeEmail(email);
        this.changePassword(hashedPassword);
    }
    
    // Constructor para reconstruir desde persistencia
    public User(UserId id, String firstName, String lastName, Email email, 
                String hashedPassword, UserRole role, UserStatus status,
                UserPreferences preferences, LocalDateTime createdAt, 
                LocalDateTime updatedAt, LocalDateTime lastLoginAt) {
        this.id = Objects.requireNonNull(id, "UserId cannot be null");
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.hashedPassword = hashedPassword;
        this.role = role;
        this.status = status;
        this.preferences = preferences != null ? preferences : UserPreferences.defaultPreferences();
        this.createdAt = Objects.requireNonNull(createdAt, "CreatedAt cannot be null");
        this.updatedAt = Objects.requireNonNull(updatedAt, "UpdatedAt cannot be null");
        this.lastLoginAt = lastLoginAt;
    }
    
    // 🎯 LÓGICA DE NEGOCIO
    
    public void changeFirstName(String newFirstName) {
        if (newFirstName == null || newFirstName.trim().isEmpty()) {
            throw new IllegalArgumentException("First name cannot be null or empty");
        }
        if (newFirstName.length() > 50) {
            throw new IllegalArgumentException("First name cannot exceed 50 characters");
        }
        this.firstName = newFirstName.trim();
        this.markAsUpdated();
    }
    
    public void changeLastName(String newLastName) {
        if (newLastName == null || newLastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Last name cannot be null or empty");
        }
        if (newLastName.length() > 50) {
            throw new IllegalArgumentException("Last name cannot exceed 50 characters");
        }
        this.lastName = newLastName.trim();
        this.markAsUpdated();
    }
    
    public void changeEmail(Email newEmail) {
        this.email = Objects.requireNonNull(newEmail, "Email cannot be null");
        this.markAsUpdated();
    }
    
    public void changePassword(String newHashedPassword) {
        if (newHashedPassword == null || newHashedPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        this.hashedPassword = newHashedPassword.trim();
        this.markAsUpdated();
    }
    
    public void changeRole(UserRole newRole) {
        this.role = Objects.requireNonNull(newRole, "User role cannot be null");
        this.markAsUpdated();
    }
    
    public void activate() {
        if (this.status == UserStatus.DELETED) {
            throw new IllegalStateException("Cannot activate a deleted user");
        }
        this.status = UserStatus.ACTIVE;
        this.markAsUpdated();
    }
    
    public void deactivate() {
        if (this.status == UserStatus.DELETED) {
            throw new IllegalStateException("Cannot deactivate a deleted user");
        }
        this.status = UserStatus.INACTIVE;
        this.markAsUpdated();
    }
    
    public void suspend() {
        if (this.status == UserStatus.DELETED) {
            throw new IllegalStateException("Cannot suspend a deleted user");
        }
        this.status = UserStatus.SUSPENDED;
        this.markAsUpdated();
    }
    
    public void markAsDeleted() {
        this.status = UserStatus.DELETED;
        this.markAsUpdated();
    }
    
    public void recordLogin() {
        if (!isActive()) {
            throw new IllegalStateException("Cannot record login for inactive user");
        }
        this.lastLoginAt = LocalDateTime.now();
        this.markAsUpdated();
    }
    
    public void updatePreferences(UserPreferences newPreferences) {
        this.preferences = Objects.requireNonNull(newPreferences, "User preferences cannot be null");
        this.markAsUpdated();
    }
    
    public boolean isActive() {
        return this.status == UserStatus.ACTIVE;
    }
    
    public boolean canLogin() {
        return this.status == UserStatus.ACTIVE;
    }
    
    public boolean isAdmin() {
        return this.role == UserRole.ADMIN || this.role == UserRole.SUPER_ADMIN;
    }
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public boolean hasRole(UserRole expectedRole) {
        return this.role == expectedRole;
    }
    
    private void markAsUpdated() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // 📖 GETTERS (Read-only access)
    
    public UserId getId() {
        return id;
    }
    
    public String getFirstName() {
        return firstName;
    }
    
    public String getLastName() {
        return lastName;
    }
    
    public Email getEmail() {
        return email;
    }
    
    public String getHashedPassword() {
        return hashedPassword;
    }
    
    public UserRole getRole() {
        return role;
    }
    
    public UserStatus getStatus() {
        return status;
    }
    
    public UserPreferences getPreferences() {
        return preferences;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public LocalDateTime getLastLoginAt() {
        return lastLoginAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(id, user.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("User{id=%s, email=%s, role=%s, status=%s}", 
                           id, email, role, status);
    }
}

/**
 * 👑 Enum - UserRole
 * Roles disponibles para usuarios
 */
enum UserRole {
    CUSTOMER("Customer"),
    ADMIN("Administrator"),
    SUPER_ADMIN("Super Administrator"),
    MODERATOR("Moderator");
    
    private final String displayName;
    
    UserRole(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}

/**
 * 📊 Enum - UserStatus
 * Estados posibles de un usuario
 */
enum UserStatus {
    ACTIVE("Active"),
    INACTIVE("Inactive"),
    SUSPENDED("Suspended"),
    DELETED("Deleted");
    
    private final String displayName;
    
    UserStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
}

/**
 * ⚙️ Value Object - UserPreferences
 * Preferencias de configuración del usuario
 */
class UserPreferences {
    private final boolean emailNotifications;
    private final boolean smsNotifications;
    private final String language;
    private final String timezone;
    
    public UserPreferences(boolean emailNotifications, boolean smsNotifications, 
                          String language, String timezone) {
        this.emailNotifications = emailNotifications;
        this.smsNotifications = smsNotifications;
        this.language = language != null ? language : "en";
        this.timezone = timezone != null ? timezone : "UTC";
    }
    
    public static UserPreferences defaultPreferences() {
        return new UserPreferences(true, false, "es", "America/Mexico_City");
    }
    
    public boolean isEmailNotifications() {
        return emailNotifications;
    }
    
    public boolean isSmsNotifications() {
        return smsNotifications;
    }
    
    public String getLanguage() {
        return language;
    }
    
    public String getTimezone() {
        return timezone;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserPreferences that = (UserPreferences) o;
        return emailNotifications == that.emailNotifications &&
               smsNotifications == that.smsNotifications &&
               Objects.equals(language, that.language) &&
               Objects.equals(timezone, that.timezone);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(emailNotifications, smsNotifications, language, timezone);
    }
}