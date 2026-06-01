# Specification: User Authentication (user-auth)

## Purpose

Este módulo cubre el registro de usuarios, la validación segura de contraseñas, la generación y verificación de códigos OTP para activar cuentas, y el mecanismo de interceptación de peticiones protegidas mediante tokens JWT firmados criptográficamente.

## Requirements

### Requirement: Registro de Usuario (Registration)

El sistema MUST registrar un usuario nuevo con contraseña hasheada y generar un código OTP de 6 dígitos expirable en consola.

#### Scenario: Registro Exitoso
- GIVEN que no existe un usuario registrado con el email "lucas@example.com"
- WHEN se envía una petición POST a `/api/auth/register` con email "lucas@example.com" y contraseña "Segura123!"
- THEN el sistema MUST almacenar el usuario con estado "PENDING_VERIFICATION" y contraseña hasheada con BCrypt
- AND el sistema MUST loguear en la consola del servidor un código OTP de 6 dígitos válido por 5 minutos
- AND el sistema MUST responder con HTTP 201 Created

#### Scenario: Registro Fallido por Email Duplicado
- GIVEN que ya existe un usuario registrado con el email "lucas@example.com"
- WHEN se envía una petición POST a `/api/auth/register` con email "lucas@example.com" y contraseña "Otra123!"
- THEN el sistema MUST denegar el registro
- AND el sistema MUST responder con HTTP 400 Bad Request y un mensaje de error explicativo

### Requirement: Verificación OTP y Emisión JWT

El sistema MUST validar el código OTP ingresado por el usuario y, si es correcto y no ha expirado, activar al usuario y emitir un JWT firmado con HS256.

#### Scenario: Verificación OTP Exitosa
- GIVEN que existe el usuario "lucas@example.com" con estado "PENDING_VERIFICATION" y un OTP generado de valor "123456" que no ha expirado
- WHEN se envía una petición POST a `/api/auth/verify` con email "lucas@example.com" y código "123456"
- THEN el sistema MUST cambiar el estado del usuario a "ACTIVE"
- AND el sistema MUST eliminar o invalidar el OTP utilizado
- AND el sistema MUST retornar un HTTP 200 OK incluyendo en el cuerpo JSON un JWT firmado conteniendo el email del usuario
- AND el sistema MUST permitir usar este JWT para subsecuentes peticiones protegidas

#### Scenario: Verificación Fallida por Código OTP Incorrecto
- GIVEN que existe el usuario "lucas@example.com" con un OTP activo de valor "123456"
- WHEN se envía una petición POST a `/api/auth/verify` con email "lucas@example.com" y código "000000"
- THEN el sistema MUST denegar la activación
- AND el sistema MUST responder con HTTP 400 Bad Request

#### Scenario: Verificación Fallida por OTP Expirado
- GIVEN que el OTP para "lucas@example.com" ha superado los 5 minutos desde su creación
- WHEN se envía una petición POST a `/api/auth/verify` con email "lucas@example.com" y el código originalmente generado
- THEN el sistema MUST denegar la activación
- AND el sistema MUST responder con HTTP 400 Bad Request especificando la expiración

### Requirement: Filtro de Autorización JWT (Middleware)

El sistema MUST interceptar y validar el token JWT en las rutas protegidas, denegando el acceso ante tokens ausentes o inválidos.

#### Scenario: Petición Exitosa con JWT Válido
- GIVEN una petición entrante a una ruta protegida (ej: `/api/steps`)
- WHEN la cabecera `Authorization` contiene el formato `Bearer <token_valido_y_firmado>`
- THEN el sistema MUST permitir el paso de la petición al Servlet correspondiente

#### Scenario: Petición Denegada por JWT Ausente
- GIVEN una petición entrante a una ruta protegida `/api/steps`
- WHEN no se envía la cabecera `Authorization` o su formato es incorrecto
- THEN el sistema MUST bloquear el acceso y retornar un HTTP 401 Unauthorized

#### Scenario: Petición Denegada por Firma JWT Inválida
- GIVEN una petición entrante a `/api/steps`
- WHEN se envía un JWT cuya firma no coincide con la clave secreta del servidor o ha expirado
- THEN el sistema MUST bloquear el acceso y retornar un HTTP 401 Unauthorized
