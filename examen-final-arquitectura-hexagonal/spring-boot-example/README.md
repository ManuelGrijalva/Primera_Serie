# 🚀 Ejemplo Práctico - Spring Boot con Arquitectura Hexagonal

## 📋 Componentes del Examen - A, B, C

Este proyecto implementa los **tres componentes** solicitados en el examen usando Arquitectura Hexagonal:

### 🛒 **Componente A: E-commerce (Gestión de Productos)**
- **Dominio**: Product, ProductId, Money, ProductCategory
- **Casos de uso**: Crear producto, buscar productos, actualizar inventario
- **Puertos**: ProductService, ProductRepository
- **Adaptadores**: REST API, JPA Repository

### 👥 **Componente B: Gestión de Usuarios**
- **Dominio**: User, UserId, Email, UserProfile
- **Casos de uso**: Registrar usuario, autenticar, actualizar perfil
- **Puertos**: UserService, UserRepository, AuthenticationService
- **Adaptadores**: REST API, JPA Repository, JWT Authentication

### 📧 **Componente C: Sistema de Notificaciones**
- **Dominio**: Notification, NotificationType, NotificationChannel
- **Casos de uso**: Enviar notificación, configurar preferencias
- **Puertos**: NotificationService, NotificationRepository
- **Adaptadores**: Email, SMS, Push Notifications

## 🏗️ Estructura del Proyecto

```
src/main/java/com/examen/hexagonal/
├── 🎯 domain/                    # CAPA DE DOMINIO
│   ├── componentA/               # Componente A - E-commerce
│   │   ├── Product.java          # Entidad de dominio
│   │   ├── ProductId.java        # Value Object
│   │   ├── Money.java            # Value Object
│   │   └── ProductService.java   # Puerto primario
│   ├── componentB/               # Componente B - Usuarios
│   │   ├── User.java             # Entidad de dominio
│   │   ├── UserId.java           # Value Object
│   │   ├── Email.java            # Value Object
│   │   └── UserService.java      # Puerto primario
│   └── componentC/               # Componente C - Notificaciones
│       ├── Notification.java     # Entidad de dominio
│       ├── NotificationId.java   # Value Object
│       └── NotificationService.java # Puerto primario
│
├── ⚙️ application/               # CAPA DE APLICACIÓN
│   ├── componentA/
│   │   ├── ProductApplicationService.java    # Caso de uso
│   │   ├── CreateProductCommand.java         # Command
│   │   └── ProductRepository.java            # Puerto secundario
│   ├── componentB/
│   │   ├── UserApplicationService.java       # Caso de uso
│   │   ├── RegisterUserCommand.java          # Command
│   │   └── UserRepository.java               # Puerto secundario
│   └── componentC/
│       ├── NotificationApplicationService.java # Caso de uso
│       ├── SendNotificationCommand.java       # Command
│       └── NotificationRepository.java        # Puerto secundario
│
└── 🔧 infrastructure/           # CAPA DE INFRAESTRUCTURA
    ├── web/                     # Adaptadores primarios (REST)
    │   ├── ProductController.java        # REST API Componente A
    │   ├── UserController.java           # REST API Componente B
    │   └── NotificationController.java   # REST API Componente C
    ├── persistence/             # Adaptadores secundarios (BD)
    │   ├── JpaProductRepository.java     # Persistencia Componente A
    │   ├── JpaUserRepository.java        # Persistencia Componente B
    │   └── JpaNotificationRepository.java # Persistencia Componente C
    └── config/                  # Configuración
        └── ApplicationConfig.java        # Inyección de dependencias
```

## 🎯 Beneficios Demostrados

### 1. **Comunicación entre Componentes**
```java
// Los componentes pueden comunicarse por:
// ✅ API REST - Para comunicación externa
// ✅ Dependencia Maven - Para comunicación interna
// ✅ Eventos de dominio - Para comunicación asíncrona

// Ejemplo: Cuando se crea un usuario (B), se envía notificación (C)
@Service
public class UserApplicationService {
    private final NotificationService notificationService; // Componente C
    
    public User registerUser(RegisterUserCommand command) {
        User user = new User(/*...*/);
        userRepository.save(user);
        
        // Comunicación con Componente C
        notificationService.sendWelcomeNotification(user.getEmail());
        
        return user;
    }
}
```

### 2. **Flexibilidad de Implementación**
```java
// Desarrollo: Notificaciones por consola
@Profile("development")
@Component
public class ConsoleNotificationService implements NotificationService {
    public void send(Notification notification) {
        System.out.println("📧 " + notification.getMessage());
    }
}

// Producción: Notificaciones por email real
@Profile("production") 
@Component
public class EmailNotificationService implements NotificationService {
    public void send(Notification notification) {
        emailClient.sendEmail(notification.getRecipient(), notification.getMessage());
    }
}
```

### 3. **Testing Independiente**
```java
// Test del dominio sin infraestructura
@Test
public void should_calculate_product_price_with_discount() {
    // Arrange - Solo objetos de dominio
    Product product = new Product("Laptop", Money.of(1000));
    
    // Act - Solo lógica de negocio
    Money discountedPrice = product.applyDiscount(Percentage.of(10));
    
    // Assert - Sin BD, sin HTTP, sin frameworks
    assertThat(discountedPrice).isEqualTo(Money.of(900));
}
```

## 🚀 Cómo Ejecutar

### Prerrequisitos
- Java 17+
- Maven 3.8+

### Comandos
```bash
# Compilar el proyecto
mvn clean compile

# Ejecutar tests
mvn test

# Ejecutar la aplicación
mvn spring-boot:run

# La aplicación estará disponible en http://localhost:8080
```

### 🌐 Endpoints Disponibles

#### Componente A - Productos
- `POST /api/products` - Crear producto
- `GET /api/products` - Listar productos  
- `GET /api/products/{id}` - Obtener producto por ID

#### Componente B - Usuarios
- `POST /api/users` - Registrar usuario
- `GET /api/users/{id}` - Obtener usuario por ID
- `PUT /api/users/{id}` - Actualizar usuario

#### Componente C - Notificaciones
- `POST /api/notifications` - Enviar notificación
- `GET /api/notifications/user/{userId}` - Obtener notificaciones de usuario

## 🎓 Valor Académico

### Para el Examen
Este ejemplo demuestra:

1. **Separación clara de responsabilidades** en las 3 capas
2. **Implementación de puertos y adaptadores** funcionales
3. **Comunicación entre componentes** A, B y C
4. **Flexibilidad para cambiar tecnologías** sin afectar dominio
5. **Testing efectivo** en múltiples niveles
6. **Buenas prácticas** de Spring Boot y Maven

### Para el Video de 5 minutos
- **Minuto 1**: Mostrar estructura del proyecto
- **Minuto 2**: Explicar capa de dominio (entidades y value objects)
- **Minuto 3**: Mostrar puertos y servicios de aplicación
- **Minuto 4**: Demostrar adaptadores (REST y persistencia)
- **Minuto 5**: Ejecutar aplicación y mostrar APIs funcionando

---
