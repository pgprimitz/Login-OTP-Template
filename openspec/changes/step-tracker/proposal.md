# Proposal: API Backend para Autenticación OTP, JWT y Seguimiento de Pasos

## Intent

El objetivo es proveer una API REST sólida, escalable y estructurada en capas que demuestre los fundamentos de la autenticación moderna (registro, hashing con BCrypt, verificación OTP vía mail simulado y emisión de JWT firmados con HS256) acoplada a un dominio de negocio real: un registrador de pasos diarios (fecha, pasos, tiempo aproximado) con métricas y logs históricos.

## Scope

### In Scope
- Hashing seguro de contraseñas de usuarios usando **BCrypt**.
- Generación de códigos OTP numéricos de 6 dígitos con expiración de 5 minutos, mostrados por la consola del servidor (simulación de email).
- Emisión de tokens **JWT firmados criptográficamente** usando clave secreta y algoritmo **HS256**.
- Endpoint de verificación OTP `/api/auth/verify` que valida el código y retorna el JWT.
- Filtro/Middleware de autenticación HTTP Bearer para restringir accesos a rutas protegidas.
- Endpoints protegidos `/api/steps` (GET para consultar historial y metas, POST para subir un registro de pasos).
- Soporte para **CORS** para que la futura SPA pueda consumir los endpoints libremente.

### Out of Scope
- Integración con base de datos real (se usarán interfaces con implementaciones en memoria altamente acopladas a DIP para fácil migración posterior).
- Integración real con servidor SMTP para mails (el código OTP se lee desde la consola de ejecución de Java).

## Capabilities

### New Capabilities
- `user-auth`: Registro, login, generación/verificación OTP y emisión/validación de tokens JWT firmados criptográficamente.
- `step-tracker`: Creación de registros diarios de pasos (fecha, cantidad, tiempo) y cálculo de métricas y objetivos acumulados.

### Modified Capabilities
None.

## Approach

Añadiremos librerías estándar en el `pom.xml`: `jbcrypt` para hashing, `io.jsonwebtoken:jjwt-*` para JWT, y `gson` para serialización JSON.
Crearemos una estructura de paquetes sólida bajo `src/main/java/nutellim/`:
1. `domain`: Entidades puras (`User`, `Otp`, `DailyStep`).
2. `repository`: Interfaces (`UserRepository`, etc.) e implementaciones en memoria con `ConcurrentHashMap`.
3. `service`: Capa lógica (`AuthService`, `StepsService`, `JwtService`).
4. `controller`: Servlets HTTP (`AuthServlet`, `StepsServlet`) y un filtro HTTP (`JwtFilter`) para denegar peticiones no firmadas.

## Affected Areas

| Area | Impact | Description |
|------|--------|-------------|
| `pom.xml` | Modified | Añadir dependencias de JWT, BCrypt y JSON parser (Gson). |
| `src/main/webapp/WEB-INF/web.xml` | Modified | Mapear los Servlets de la API y el filtro JWT global. |
| `src/main/java/nutellim/` | New | Directorios de código fuente Java para toda la arquitectura del back. |

## Risks

| Risk | Likelihood | Mitigation |
|------|------------|------------|
| Pérdida de datos en reinicio | High | Los datos se simularán en memoria. Se documentará que cada reinicio de Tomcat limpia los datos creados. |
| Exposición de JWT en SPA | Medium | El backend retornará el JWT en la response JSON. En el diseño de la SPA explicaremos las consideraciones de guardarlo en `localStorage` o `sessionStorage` y sus pros/contras frente a ataques XSS. |

## Rollback Plan

Dado que es una suite de archivos de código nuevo y cambios menores en `pom.xml`, el rollback consiste en descartar las ramas creadas o remover los paquetes creados bajo `src/main/java/nutellim/` y revertir `pom.xml` y `web.xml` vía control de versiones (Git).

## Dependencies

- Java JDK 8 o superior.
- Apache Maven instalado.
- Servidor de aplicaciones web compatible con Servlets (ej: Tomcat o GlassFish).

## Success Criteria

- [ ] Registro exitoso: Un POST a `/api/auth/register` crea un usuario pendiente de verificación y loguea el OTP en consola.
- [ ] Validación OTP: Un POST a `/api/auth/verify` con el OTP correcto devuelve un token JWT firmado.
- [ ] Seguridad en endpoints: Peticiones a `/api/steps` sin cabecera `Authorization: Bearer <token>` o con token inválido devuelven HTTP 401 Unauthorized.
- [ ] Log de pasos exitoso: Peticiones autorizadas pueden guardar (`POST`) y listar (`GET`) registros diarios de pasos correspondientes únicamente al usuario autenticado.
