# Design: API Backend para Autenticación OTP, JWT y Seguimiento de Pasos

## Technical Approach

El backend se construirá usando **Servlets de Java puros (J2EE/Jakarta Servlets)** para mantener el diseño liviano, rápido de compilar y libre de la "magia" de frameworks como Spring Boot. Esto forzará la creación manual de instancias de servicios y repositorios, permitiendo comprender exactamente cómo fluyen las dependencias.

## Architecture Decisions

| Decisión | Opción Elegida | Alternativas Consideradas | Razón / Rationale |
|---|---|---|---|
| **Persistencia** | Repositorios en memoria con `ConcurrentHashMap` tras interfaces abstractas. | H2 Database / Hibernate. | H2/Hibernate añade complejidad DDL, drivers JDBC y setup XML de conexión. Las interfaces nos permiten inyectar una base de datos real luego sin alterar la lógica de negocio (cumpliendo SOLID DIP). |
| **Envío de OTP** | Loguear en la consola del servidor (`System.out.println`). | Enviar correo mediante SMTP real. | Las restricciones de seguridad modernas de SMTP (App Passwords, OAuth2) traban el aprendizaje inicial. Loguear en consola es 100% didáctico y no requiere internet. |
| **Seguridad de Rutas** | `HttpFilter` nativo de Java (`JwtFilter`). | Spring Security / Filtros Ad-Hoc en Servlets. | Spring Security no es compatible con servlets crudos sin acoplar dependencias enormes. El `HttpFilter` es el estándar perfecto para entender el concepto de Middleware. |

## Data Flow

```
1. Registro: 
   HTTP POST /api/auth/register ──→ AuthServlet ──→ AuthService ──→ MemoryUserRepository (Status: PENDING)
                                                                 └── MemoryOtpRepository (Print OTP to Console)

2. Verificación:
   HTTP POST /api/auth/verify   ──→ AuthServlet ──→ AuthService ──→ MemoryUserRepository (Status: ACTIVE)
                                                     │           └── JwtService (Sign Token)
                                                     └─── [Retorna Token JWT]

3. Acceso Protegido:
   HTTP GET/POST /api/steps     ──→ JwtFilter ──→ (Valida Firma) ──→ StepsServlet ──→ StepsService ──→ MemoryStepsRepository
```

## File Changes

| File | Action | Description |
|------|--------|-------------|
| `pom.xml` | Modify | Añadir `jjwt-api`, `jjwt-impl`, `jjwt-jackson` (0.11.5), `gson` (2.10.1), `jbcrypt` (0.4). |
| `src/main/webapp/WEB-INF/web.xml` | Modify | Configurar filtros CORS, JwtFilter y mapeo de AuthServlet y StepsServlet. |
| `src/main/java/nutellim/domain/` | Create | Contiene `User.java`, `Otp.java`, `DailyStep.java`. |
| `src/main/java/nutellim/repository/` | Create | Interfaces `UserRepository.java`, `OtpRepository.java`, `StepsRepository.java` e implementaciones `Memory*Repository.java` bajo un subpaquete `memory/`. |
| `src/main/java/nutellim/service/` | Create | Interfaces y clases concretas `AuthService`, `StepsService`, `JwtService`. |
| `src/main/java/nutellim/controller/` | Create | `AuthServlet.java`, `StepsServlet.java` y `filter/JwtFilter.java`, `filter/CorsFilter.java`. |

## Interfaces / Contracts

```java
// nutellim/repository/UserRepository.java
public interface UserRepository {
    Optional<User> findByEmail(String email);
    void save(User user);
}

// nutellim/service/JwtService.java
public interface JwtService {
    String generateToken(String email);
    Optional<String> validateTokenAndGetEmail(String token);
}

// nutellim/service/AuthService.java
public interface AuthService {
    void register(String email, String password);
    Optional<String> verifyOtpAndIssueJwt(String email, String code);
}
```

## Testing Strategy

| Layer | What to Test | Approach |
|-------|-------------|----------|
| Unit | Hasheo de contraseña y firmado de JWT. | Tests unitarios simples con JUnit 3.8.1 en `src/test/java`. |
| Integration | Flujo completo de registro, verificación de OTP erróneo, correcto y emisión. | Instanciar `AuthService` manualmente en un test y mockear el flujo simulando los repositorios en memoria. |

## Migration / Rollout

No database migration required (In-memory storage).
