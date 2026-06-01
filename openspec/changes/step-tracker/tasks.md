# Tasks: API Backend para Autenticación OTP, JWT y Seguimiento de Pasos

## Phase 1: Foundation / Infrastructure (Estructura y Dependencias)

- [x] 1.1 Modificar [pom.xml](file:///C:/Users/Usuario/Desktop/Cosas%20de%20la%20uni/Universidad/TUP/2do%20año/Progra%203/LoginTest/pom.xml) agregando dependencias de `jbcrypt`, `jjwt-api`, `jjwt-impl`, `jjwt-jackson`, y `gson`.
- [x] 1.2 Crear entidades `User.java` (id, email, passwordHash, status), `Otp.java` (email, code, expiresAt), y `DailyStep.java` (id, email, date, steps, approxTime) en `src/main/java/nutellim/domain/`.
- [x] 1.3 Crear interfaces de repositorios `UserRepository.java`, `OtpRepository.java`, y `StepsRepository.java` en `src/main/java/nutellim/repository/`.
- [x] 1.4 Crear implementaciones `MemoryUserRepository.java`, `MemoryOtpRepository.java`, y `MemoryStepsRepository.java` usando `ConcurrentHashMap` en `src/main/java/nutellim/repository/memory/`.

## Phase 2: Core Services (Lógica de Negocio)

- [x] 2.1 Crear `JwtService.java` e implementarlo en `src/main/java/nutellim/service/` para firmado HS256 y validación de tokens JWT.
- [x] 2.2 Crear `AuthService.java` e implementarlo en `src/main/java/nutellim/service/` para registro (hashing con BCrypt) y validación de OTP.
- [x] 2.3 Crear `StepsService.java` e implementarlo en `src/main/java/nutellim/service/` para almacenar actividad y calcular métricas agregadas (promedio, totales, meta de 10k).

## Phase 3: Web Wiring (Servlets & Middleware)

- [x] 3.1 Crear filtro `CorsFilter.java` en `src/main/java/nutellim/controller/filter/` para habilitar cabeceras CORS en todas las respuestas.
- [x] 3.2 Crear filtro `JwtFilter.java` en `src/main/java/nutellim/controller/filter/` para validar el JWT y denegar acceso no autorizado (HTTP 401) en `/api/steps/*`.
- [x] 3.3 Crear `AuthServlet.java` en `src/main/java/nutellim/controller/` con endpoints POST `/api/auth/register` y POST `/api/auth/verify`.
- [x] 3.4 Crear `StepsServlet.java` en `src/main/java/nutellim/controller/` con endpoints GET e POST `/api/steps`.
- [x] 3.5 Registrar servlets y filtros en [web.xml](file:///C:/Users/Usuario/Desktop/Cosas%20de%20la%20uni/Universidad/TUP/2do%20año/Progra%203/LoginTest/src/main/webapp/WEB-INF/web.xml) mapeando adecuadamente los filtros globales y locales.

## Phase 4: Testing & Verification

- [x] 4.1 Escribir pruebas unitarias en `src/test/java/nutellim/service/AuthServiceTest.java` para validar el registro y verificar que el código OTP expira correctamente.
- [x] 4.2 Verificar manualmente el flujo completo: registrar usuario, copiar OTP de consola, verificar OTP para recibir JWT y hacer peticiones GET/POST a `/api/steps` usando Bearer JWT.
