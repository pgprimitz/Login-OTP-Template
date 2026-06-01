# Specification: Daily Steps Tracker (step-tracker)

## Purpose

Este módulo define la funcionalidad para que un usuario autenticado registre su actividad física diaria (pasos, tiempo en minutos y fecha) y pueda consultar su historial, métricas de rendimiento, objetivos acumulados y comparar su progreso contra su meta establecida.

## Requirements

### Requirement: Registro de Pasos Diarios (Log Steps)

El sistema MUST permitir a un usuario autenticado guardar o actualizar un registro conteniendo fecha (YYYY-MM-DD), cantidad de pasos (mayor a 0) y duración estimada en minutos.

#### Scenario: Registro Diario Exitoso (Nuevo Registro)
- GIVEN un usuario autenticado cuya sesión es válida
- WHEN envía una petición POST a `/api/steps` con JSON `{ "date": "2026-06-01", "steps": 8500, "approxTime": 45 }`
- THEN el sistema MUST almacenar el registro vinculándolo al usuario autenticado
- AND el sistema MUST responder con HTTP 201 Created

#### Scenario: Actualización de Registro Existente
- GIVEN que el usuario ya tiene un registro guardado para la fecha "2026-06-01" con 8500 pasos y 45 minutos
- WHEN envía una petición POST a `/api/steps` para la misma fecha "2026-06-01" con `{ "steps": 12000, "approxTime": 60 }`
- THEN el sistema MUST sobreescribir el registro existente con los nuevos valores de pasos y tiempo
- AND el sistema MUST responder con HTTP 200 OK

#### Scenario: Registro Rechazado por Valores Inválidos
- GIVEN un usuario autenticado
- WHEN envía una petición POST a `/api/steps` con JSON conteniendo pasos menores o iguales a 0, o tiempo menor o igual a 0
- THEN el sistema MUST rechazar la petición
- AND el sistema MUST responder con HTTP 400 Bad Request

### Requirement: Consulta de Historial y Métricas (Dashboard)

El sistema MUST retornar la lista completa de registros históricos del usuario y un set de métricas de progreso agregadas.

#### Scenario: Consulta de Historial con Datos Existentes
- GIVEN un usuario autenticado con registros en fechas "2026-05-31" (5000 pasos) y "2026-06-01" (12000 pasos)
- WHEN envía una petición GET a `/api/steps`
- THEN el sistema MUST retornar HTTP 200 OK
- AND el sistema MUST devolver la lista ordenada de registros del usuario
- AND el sistema MUST incluir las métricas: pasos totales (17000), promedio diario (8500) y porcentaje de cumplimiento de la meta por día (asumiendo meta estándar de 10000 pasos)

#### Scenario: Consulta de Historial sin Registros
- GIVEN un usuario autenticado que no ha guardado ningún paso todavía
- WHEN envía una petición GET a `/api/steps`
- THEN el sistema MUST retornar HTTP 200 OK
- AND el sistema MUST devolver un listado vacío y métricas en cero
