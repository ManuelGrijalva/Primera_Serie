package com.examen.hexagonal.domain.componentB;

import java.util.List;
import java.util.Optional;

/**
 * 🔌 Puerto Primario - UserService
 * Define el contrato para operaciones relacionadas con usuarios.
 * Este puerto será implementado por la capa de aplicación.
 * 
 * Características:
 * - Interface definida en el dominio
 * - Orientada a casos de uso de negocio
 * - Independiente de tecnología
 * - Estable ante cambios de infraestructura
 */
public interface UserService {
    
    /**
     * Registra un nuevo usuario en el sistema
     */
    User registerUser(String firstName, String lastName, Email email, String password);
    
    /**
     * Autentica un usuario con email y password
     */
    Optional<User> authenticateUser(Email email, String password);
    
    /**
     * Busca un usuario por su identificador único
     */
    Optional<User> findUserById(UserId userId);
    
    /**
     * Busca un usuario por su email
     */
    Optional<User> findUserByEmail(Email email);
    
    /**
     * Busca usuarios por nombre (búsqueda parcial)
     */
    List<User> findUsersByName(String namePattern);
    
    /**
     * Obtiene todos los usuarios activos
     */
    List<User> findActiveUsers();
    
    /**
     * Obtiene todos los usuarios del sistema
     */
    List<User> findAllUsers();
    
    /**
     * Obtiene usuarios por rol
     */
    List<User> findUsersByRole(UserRole role);
    
    /**
     * Actualiza la información personal de un usuario
     */
    User updateUserProfile(UserId userId, String firstName, String lastName);
    
    /**
     * Cambia el email de un usuario
     */
    User changeUserEmail(UserId userId, Email newEmail);
    
    /**
     * Cambia la contraseña de un usuario
     */
    User changeUserPassword(UserId userId, String currentPassword, String newPassword);
    
    /**
     * Asigna un rol a un usuario (solo admins)
     */
    User assignRole(UserId userId, UserRole newRole);
    
    /**
     * Activa un usuario
     */
    User activateUser(UserId userId);
    
    /**
     * Desactiva un usuario
     */
    User deactivateUser(UserId userId);
    
    /**
     * Suspende un usuario
     */
    User suspendUser(UserId userId);
    
    /**
     * Elimina un usuario del sistema (soft delete)
     */
    void deleteUser(UserId userId);
    
    /**
     * Registra un login exitoso
     */
    User recordSuccessfulLogin(UserId userId);
    
    /**
     * Actualiza las preferencias de un usuario
     */
    User updateUserPreferences(UserId userId, UserPreferences preferences);
    
    /**
     * Verifica si un email ya está registrado
     */
    boolean isEmailAlreadyRegistered(Email email);
    
    /**
     * Verifica si un usuario puede realizar una acción
     */
    boolean canUserPerformAction(UserId userId, String action);
}