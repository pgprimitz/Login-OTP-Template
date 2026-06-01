## Exploration: Step Tracker SPA Backend

### Current State
El sistema actual es un esqueleto de proyecto web clásico de Java configurado con Maven (`pom.xml` con empaquetado `war` y JUnit 3.8.1). No posee lógica implementada, controladores (Servlets), persistencia ni endpoints. Contamos con un archivo `index.jsp` básico y una estructura estándar bajo `src/main`.

### Affected Areas
- `src/main/java/` — Creación de toda la estructura de paquetes para controladores, servicios, repositorios y modelos de dominio en Java.
- `pom.xml` — Añadir dependencias clave como una librería de JWT (ej. `io.jsonwebtoken:jjwt-api`), BCrypt para hashing de contraseñas (`org.mindrot:jbcrypt`), y JSON handling (ej. `com.google.code.gson:gson`).
- `src/main/webapp/WEB-INF/web.xml` — Configuración del mapeo de los Servlets para las rutas `/api/*`.

### Approaches
1. **Arquitectura por Capas Desacoplada (Interfaces + Memoria)**
   - Crear abstracciones claras mediante interfaces para Repositorios y Servicios. La persistencia se simula en memoria (`ConcurrentHashMap`) dentro de clases del tipo `MemoryUserRepository`, etc.
   - **Pros**: Rápido de implementar, no requiere configurar bases de datos relacionales, fácil de testear con JUnit. Excelente para fines educativos.
   - **Cons**: Si se reinicia el servidor Tomcat/Glassfish, los datos se pierden.
   - **Effort**: Medium

2. **Arquitectura Conectada a Base de Datos H2/SQLite**
   - Implementar persistencia en archivos local o base de datos en memoria relacional H2 usando JDBC directo.
   - **Pros**: Los datos persisten entre reinicios.
   - **Cons**: Aumenta la complejidad técnica del setup educativo inicial innecesariamente para entender el flujo del OTP y JWT.
   - **Effort**: High

### Recommendation
Recomiendo utilizar el **Enfoque 1 (Interfaces + Memoria)**. Nuestro foco principal es que entiendas a fondo la lógica del flujo de Registro -> Envío de OTP -> Verificación de OTP -> Emisión de JWT Firmado -> Consumo de endpoints protegidos usando el JWT. Usar interfaces limpias nos permitirá, en el futuro, migrar a una base de datos real (como MySQL o PostgreSQL) simplemente creando nuevas implementaciones de las interfaces, cumpliendo con el principio SOLID de Inversión de Dependencias (DIP).

### Risks
- **Persistencia Volátil**: Al no tener base de datos física, reiniciar el servidor borrará los usuarios y los pasos registrados. Se debe documentar este comportamiento claramente para el usuario.
- **Entorno J2EE Clásico**: El uso de servlets crudos requiere mapeos claros y configuración cuidadosa de las cabeceras CORS para que la SPA (que correrá en otro puerto/servidor estático) pueda comunicarse con la API.

### Ready for Proposal
Yes. Estamos listos para estructurar la propuesta de cambios formal.
