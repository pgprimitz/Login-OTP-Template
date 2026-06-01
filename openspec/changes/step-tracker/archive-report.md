# Archivo de Ingeniería: API Backend Step Tracker

## 📋 Resumen Ejecutivo
El cambio `step-tracker` ha sido implementado y verificado con éxito absoluto. Diseñamos y construimos una API REST robusta para la autenticación de usuarios basada en códigos OTP (One-Time Password) enviados por consola (Mail Simulator), emisión y validación de tokens seguros **JWT (JSON Web Tokens)** y el seguimiento de actividad de pasos diarios con métricas acumuladas.

El diseño sigue estrictamente los principios **SOLID**, desacoplando la capa de datos de la lógica de negocio mediante interfaces abstractas, e inyectando las dependencias manualmente en el arranque de la aplicación usando un contenedor nativo basado en `ServletContextListener`.

---

## 🛠️ Componentes y Archivos Entregados

### 1. Infraestructura y Dependencias
*   `pom.xml`: Agregadas las dependencias de producción para hasheo de contraseñas (`jbcrypt 0.4`), firma y parseo de tokens (`jjwt-api`, `jjwt-impl`, `jjwt-gson 0.11.5`), serialización JSON (`gson 2.10.1`) y la especificación moderna de Servlets (`javax.servlet-api 4.0.1`).

### 2. Capa de Dominio (Domain Model)
*   `User.java`: Entidad de usuario con soporte para estados (`PENDING` y `ACTIVE`).
*   `Otp.java`: Entidad de código OTP temporal con lógica nativa de auto-expiración.
*   `DailyStep.java`: Registro de pasos por fecha para un usuario determinado.
*   `StepsSummary.java`: DTO especializado para transferir el reporte de métricas agregadas del usuario en un solo viaje HTTP.

### 3. Capa de Persistencia (Repositories)
Diseñados bajo abstracciones sólidas que permiten una futura migración a bases de datos relacionales sin alterar el negocio:
*   `UserRepository.java` & `MemoryUserRepository.java`
*   `OtpRepository.java` & `MemoryOtpRepository.java`
*   `StepsRepository.java` & `MemoryStepsRepository.java`
*(Implementados de manera segura en hilos usando colecciones `ConcurrentHashMap`)*.

### 4. Capa de Negocio (Core Services)
*   `JwtService.java` & `DefaultJwtService.java`: Firmado y parseo robusto usando algoritmo HMAC-SHA256 y llaves de seguridad de 256 bits fijas.
*   `AuthService.java` & `DefaultAuthService.java`: Control del registro (con salting de contraseñas), simulación de mail en consola de servidor y verificación del OTP (validación de existencia, coincidencia y no expiración con borrado defensivo inmediato).
*   `StepsService.java` & `DefaultStepsService.java`: Cálculo de métricas y acumulados (total de pasos, promedios y recuento de días que cumplieron la meta saludable de 10,000 pasos) con lógica de actualización (upsert).

### 5. Capa Web & Middleware (Controllers & Filters)
*   `CorsFilter.java`: Filtro global para habilitar cabeceras CORS y responder a peticiones preflight `OPTIONS` del navegador con `200 OK`.
*   `JwtFilter.java`: Middleware de seguridad que intercepta `/api/steps/*`, valida la firma y expiración del JWT e inyecta el `userEmail` del payload directamente a los atributos de la petición.
*   `AuthServlet.java`: Servlet para `POST /api/auth/register` y `POST /api/auth/verify` con respuestas JSON semánticas y códigos HTTP de diseño REST (201 Created, 200 OK, 400 Bad Request, 401 Unauthorized).
*   `StepsServlet.java`: Servlet protegido para `GET /api/steps` y `POST /api/steps`.
*   `AppContextListener.java`: Cablea el grafo completo de dependencias en memoria al levantar el servidor.
*   `web.xml`: Descriptor actualizado a la especificación estándar de **Java Servlet 4.0** mapeando los servlets y filtros.

### 6. Suite de Pruebas (Testing)
*   `AuthServiceTest.java`: Suite unitaria 100% compatible con **JUnit 3.8.1** (extiende de `TestCase` y sobrecarga `setUp()`), logrando validar con total éxito:
    *   Registro de usuario exitoso (estado `PENDING` y creación de OTP).
    *   Prevención de registros con emails duplicados.
    *   Verificación exitosa de OTP con activación del usuario a `ACTIVE`, borrado de OTP y emisión exitosa de JWT.
    *   Rechazo de OTPs expiradas en tiempo real.
    *   Rechazo de OTPs incorrectas.

---

## 🟢 Resultados de Verificación
*   **Compilación del Proyecto**: Exitosa.
*   **Suite de Pruebas Unitarias**: **100% Passed**. Ejecutadas con éxito absoluto en el motor integrado de IntelliJ IDEA, demostrando la fiabilidad y estabilidad del backend.

---

## 🔮 Deuda Técnica & Próximos Pasos (Recomendaciones del Arquitecto)

1.  **Migración a Base de Datos Físicos (SQL)**:
    *   *Facilidad de cambio*: **Extremadamente simple.**
    *   *Cómo proceder*: Solo tenés que crear implementaciones de repositorio con JDBC/Hibernate (por ejemplo, `JdbcUserRepository`, `JdbcOtpRepository` y `JdbcStepsRepository`) y modificar **únicamente** tres líneas en `AppContextListener.java` para instanciar las nuevas clases de base de datos en lugar de las de memoria. La lógica de tus servlets y servicios core **no se verá afectada en absoluto** (SOLID DIP).
2.  **Cableado de Frontend**:
    *   Implementar llamadas Ajax/Fetch para enviar credenciales a `/api/auth/register` y `/api/auth/verify`.
    *   Almacenar el token JWT retornado en el `localStorage` o `sessionStorage`.
    *   Incluir el token en todas las peticiones a `/api/steps` dentro del header `Authorization: Bearer <mi_token_jwt>`.
