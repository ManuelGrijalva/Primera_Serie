# 🏗️ Arquitectura Hexagonal: Estructura General

## 🔌 Puertos (Ports)

### Definición
Los **puertos** son interfaces que definen los contratos de comunicación entre el núcleo de la aplicación y el mundo exterior. Son abstracciones que no contienen lógica de implementación.

### Tipos de Puertos

#### 1. **Puertos Primarios (Driver Ports)** 🚗
- **Función**: Permiten que actores externos **conduzcan** la aplicación
- **Dirección**: De afuera hacia adentro
- **Ejemplos**: APIs REST, Controllers, CLI, Interfaces gráficas

```java
// 📝 Ejemplo de Puerto Primario
public interface UserService {
    User createUser(CreateUserCommand command);
    User findUserById(UserId userId);
    List<User> findAllUsers();
    void deleteUser(UserId userId);
}
```

#### 2. **Puertos Secundarios (Driven Ports)** 🔧
- **Función**: Permiten que la aplicación **conduzca** recursos externos
- **Dirección**: De adentro hacia afuera
- **Ejemplos**: Repositorios, APIs externas, Servicios de email

```java
// 📝 Ejemplo de Puerto Secundario
public interface UserRepository {
    void save(User user);
    Optional<User> findById(UserId userId);
    List<User> findAll();
    void delete(UserId userId);
}
```

### 🎯 Características de los Puertos
- **Abstractos**: Solo definen contratos, no implementaciones
- **Estables**: Cambian raramente una vez definidos
- **Orientados al dominio**: Expresan conceptos del negocio
- **Independientes de tecnología**: No mencionan frameworks específicos

## 🔗 Adaptadores (Adapters)

### Definición
Los **adaptadores** son implementaciones concretas de los puertos que traducen entre el lenguaje del dominio y las tecnologías específicas.

### Tipos de Adaptadores

#### 1. **Adaptadores Primarios (Driver Adapters)** 🚗
Implementan la interfaz definida por la tecnología externa y llaman a los puertos primarios.

```java
// 📝 Ejemplo de Adaptador Primario - REST Controller
@RestController
@RequestMapping("/api/users")
public class UserRestController {
    
    private final UserService userService; // Puerto primario
    
    public UserRestController(UserService userService) {
        this.userService = userService;
    }
    
    @PostMapping
    public ResponseEntity<UserDto> createUser(@RequestBody CreateUserDto dto) {
        // Traducir DTO a Command del dominio
        CreateUserCommand command = new CreateUserCommand(dto.getName(), dto.getEmail());
        
        // Llamar al puerto (dominio)
        User user = userService.createUser(command);
        
        // Traducir resultado del dominio a DTO
        UserDto responseDto = UserDto.from(user);
        return ResponseEntity.ok(responseDto);
    }
}
```

#### 2. **Adaptadores Secundarios (Driven Adapters)** 🔧
Implementan los puertos secundarios y traducen las llamadas del dominio a tecnologías específicas.

```java
// 📝 Ejemplo de Adaptador Secundario - JPA Repository
@Repository
public class JpaUserRepository implements UserRepository {
    
    private final UserJpaRepository jpaRepository;
    
    public JpaUserRepository(UserJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    
    @Override
    public void save(User user) {
        // Traducir entidad de dominio a entidad JPA
        UserJpaEntity entity = UserJpaEntity.from(user);
        jpaRepository.save(entity);
    }
    
    @Override
    public Optional<User> findById(UserId userId) {
        return jpaRepository.findById(userId.getValue())
            .map(UserJpaEntity::toDomainUser); // Traducir JPA a dominio
    }
}
```

## 🏛️ Las Tres Capas Principales

### 1. **Capa de Dominio** 🎯
**Ubicación**: Centro del hexágono
**Responsabilidad**: Contiene la lógica de negocio pura

#### Componentes:
- **Entidades**: Objetos con identidad y ciclo de vida
- **Value Objects**: Objetos inmutables sin identidad
- **Servicios de Dominio**: Lógica que no pertenece a una entidad específica
- **Eventos de Dominio**: Notificaciones de cambios importantes

```java
// 📝 Ejemplo de Entidad de Dominio
public class User {
    private final UserId id;
    private UserName name;
    private Email email;
    private UserStatus status;
    
    public User(UserId id, UserName name, Email email) {
        this.id = Objects.requireNonNull(id);
        this.name = Objects.requireNonNull(name);
        this.email = Objects.requireNonNull(email);
        this.status = UserStatus.ACTIVE;
    }
    
    public void changeName(UserName newName) {
        if (this.status == UserStatus.DELETED) {
            throw new IllegalStateException("Cannot change name of deleted user");
        }
        this.name = newName;
        // Podría disparar un evento de dominio aquí
    }
    
    // Getters y lógica de negocio...
}
```

#### 🎯 Principios de la Capa de Dominio:
- **Sin dependencias externas**: No conoce frameworks ni tecnologías
- **Rica en comportamiento**: No solo datos, sino lógica de negocio
- **Lenguaje ubicuo**: Usa términos del negocio
- **Inmutable cuando sea posible**: Reduce bugs y mejora concurrencia

### 2. **Capa de Aplicación** ⚙️
**Ubicación**: Entre el dominio y los adaptadores
**Responsabilidad**: Orquesta casos de uso y coordina el dominio

#### Componentes:
- **Servicios de Aplicación**: Implementan casos de uso
- **Commands y Queries**: Objetos que representan intenciones
- **Handlers**: Procesan commands y queries
- **DTOs**: Objetos de transferencia de datos

```java
// 📝 Ejemplo de Servicio de Aplicación
@Service
@Transactional
public class UserApplicationService implements UserService {
    
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final DomainEventPublisher eventPublisher;
    
    @Override
    public User createUser(CreateUserCommand command) {
        // 1. Validaciones de aplicación
        if (userRepository.existsByEmail(command.getEmail())) {
            throw new UserAlreadyExistsException(command.getEmail());
        }
        
        // 2. Crear entidad de dominio
        UserId userId = UserId.generate();
        User user = new User(
            userId,
            new UserName(command.getName()),
            new Email(command.getEmail())
        );
        
        // 3. Persistir
        userRepository.save(user);
        
        // 4. Efectos secundarios
        emailService.sendWelcomeEmail(user.getEmail());
        eventPublisher.publish(new UserCreatedEvent(userId));
        
        return user;
    }
}
```

#### ⚙️ Responsabilidades de la Capa de Aplicación:
- **Orquestación**: Coordina múltiples objetos de dominio
- **Transacciones**: Maneja límites transaccionales
- **Seguridad**: Implementa autorización y autenticación
- **Validación**: Validaciones a nivel de casos de uso

### 3. **Capa de Infraestructura** 🔧
**Ubicación**: Fuera del hexágono
**Responsabilidad**: Implementa los detalles técnicos

#### Componentes:
- **Adaptadores de persistencia**: Implementan repositorios
- **Adaptadores web**: Controllers, APIs
- **Adaptadores de servicios externos**: Clients HTTP, APIs
- **Configuración**: Beans, inyección de dependencias

```java
// 📝 Ejemplo de Configuración de Infraestructura
@Configuration
public class UserConfiguration {
    
    @Bean
    public UserService userService(
            UserRepository userRepository,
            EmailService emailService,
            DomainEventPublisher eventPublisher) {
        return new UserApplicationService(userRepository, emailService, eventPublisher);
    }
    
    @Bean
    public UserRepository userRepository(UserJpaRepository jpaRepository) {
        return new JpaUserRepository(jpaRepository);
    }
    
    @Bean
    public EmailService emailService() {
        return new SmtpEmailService(); // o MockEmailService para testing
    }
}
```

## 🔄 Flujo de Comunicación

### Diagrama de Flujo Típico
```
1. Cliente → Adaptador Primario → Puerto Primario → Dominio
                                                       ↓
2. Dominio → Puerto Secundario → Adaptador Secundario → Tecnología Externa
```

### Ejemplo Completo de Flujo

```java
// 1. 🌐 Cliente hace request HTTP
POST /api/users
{
  "name": "Juan Pérez",
  "email": "juan@email.com"
}

// 2. 🚗 Adaptador Primario (REST Controller)
@PostMapping
public ResponseEntity<UserDto> createUser(@RequestBody CreateUserDto dto) {
    CreateUserCommand command = new CreateUserCommand(dto.getName(), dto.getEmail());
    User user = userService.createUser(command); // ← Llama al puerto
    return ResponseEntity.ok(UserDto.from(user));
}

// 3. ⚙️ Capa de Aplicación (Servicio)
public User createUser(CreateUserCommand command) {
    User user = new User(UserId.generate(), /*...*/);
    userRepository.save(user); // ← Llama al puerto secundario
    return user;
}

// 4. 🔧 Adaptador Secundario (JPA Repository)
public void save(User user) {
    UserJpaEntity entity = UserJpaEntity.from(user);
    jpaRepository.save(entity); // ← Llama a tecnología específica
}

// 5. 💾 Tecnología Externa (Base de Datos)
INSERT INTO users (id, name, email) VALUES (?, ?, ?)
```

## 📊 Comparación con Arquitecturas Tradicionales

| Aspecto | Arquitectura en Capas | Arquitectura Hexagonal |
|---------|----------------------|------------------------|
| **Dependencias** | Top-down (UI → DB) | Hacia el centro (→ Dominio) |
| **Testing** | Requiere toda la pila | Puede testear dominio aislado |
| **Cambio de tecnología** | Afecta múltiples capas | Solo cambia adaptadores |
| **Lógica de negocio** | Dispersa en capas | Concentrada en dominio |
| **Complejidad inicial** | Menor | Mayor |
| **Mantenibilidad a largo plazo** | Menor | Mayor |

## 🎯 Beneficios de Esta Estructura

### ✅ Ventajas
1. **Testabilidad mejorada**: Dominio testeable sin infraestructura
2. **Flexibilidad tecnológica**: Cambiar adaptadores sin afectar dominio
3. **Mantenibilidad**: Lógica de negocio centralizada
4. **Escalabilidad**: Equipos pueden trabajar en paralelo
5. **Reutilización**: Mismo dominio, múltiples interfaces

### ⚠️ Desafíos
1. **Curva de aprendizaje**: Requiere comprensión de DDD
2. **Sobre-ingeniería**: Para aplicaciones simples puede ser excesivo
3. **Complejidad inicial**: Más archivos y abstracciones
4. **Performance**: Capas adicionales pueden impactar ligeramente

---

## 🎬 Puntos Clave para el Video

1. **Puertos**: Contratos/interfaces que definen comunicación
2. **Adaptadores**: Implementaciones tecnológicas específicas
3. **Tres capas**: Dominio (centro), Aplicación (orquestación), Infraestructura (detalles)
4. **Flujo**: De afuera hacia adentro, dependencias hacia el dominio
5. **Beneficio principal**: Dominio independiente de tecnología

---
