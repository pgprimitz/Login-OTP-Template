# 🏃 StepTracker API & Frontend (Java Webapp)

StepTracker es una aplicación web Single Page Application (SPA) con arquitectura premium en colores morado y blanco, respaldada por una API REST construida puramente en **Java/Jakarta Servlets**. 

El sistema implementa un flujo de seguridad robusto basado en **JSON Web Tokens (JWT)** para la protección de rutas, hasheo criptográfico de contraseñas con **BCrypt**, autenticación basada en **OTP (One-Time Password)** con simulador y envío de correos real por SMTP, persistencia resiliente en memoria basada en el principio **SOLID DIP (Dependency Inversion)** y cálculo de métricas agregadas de actividad de salud.

---

## 🏛️ Decisiones de Arquitectura y Diseño

*   **Sin Magic Frameworks**: Se utilizaron Servlets puros de Java (especificación Servlet 3.1) para comprender de forma explícita el ciclo de vida de peticiones HTTP, middlewares (Filtros) e inyección manual de dependencias.
*   **Dependency Inversion (DIP)**: La capa de datos (`Repositories`) y de envío de correos (`EmailService`) se encuentran desacopladas bajo interfaces abstractas. Esto permite migrar el almacenamiento de memoria a una Base de Datos SQL (JDBC/Hibernate) o cambiar el proveedor de emails sin alterar una sola línea de lógica de negocio o servlets.
*   **IoC Container Nativo**: Se implementó un `ServletContextListener` (`AppContextListener.java`) para centralizar la instanciación e inyección manual de todas las dependencias al levantar el servidor.
*   **Asincronía Cero-Bloqueo**: El envío de correos reales SMTP se ejecuta en un hilo de ejecución independiente (`new Thread`) para evitar congelar la respuesta del backend mientras se realiza el handshake con los servidores de Google.

---

## 🚀 Guía de Inicio Rápido en IntelliJ IDEA

El proyecto cuenta con un servidor web ultra-liviano embebido (**Jetty Server**). **No necesitás instalar Tomcat ni configurar servidores locales en tu computadora.**

1.  **Cargar dependencias**: Abrí el proyecto en IntelliJ. En la esquina superior derecha del archivo `pom.xml`, hacé clic en el botón flotante de Maven (flecha circular azul) o presioná `Ctrl + Shift + O` para recargar el proyecto.
2.  **Iniciar el Servidor**:
    *   En el borde derecho de tu IntelliJ, abrí la pestaña vertical **`Maven`** (ícono de la letra "M").
    *   Navegá expandiendo las carpetas: `LoginTest` ──→ `Plugins` ──→ `jetty`.
    *   Hacé **doble clic** en la tarea **`jetty:run`**.
3.  **Acceder a la aplicación**: Una vez que en la consola se lea `Started Jetty Server`, abrí tu navegador e ingresá a:
    👉 **`http://localhost:8080/LoginTest/`**

---

## 🔐 Configuración de Variables de Entorno (`.env`)

Para resguardar tus datos confidenciales, el proyecto implementa un parser nativo y dinámico de archivos de configuración.

1.  En la raíz del proyecto vas a encontrar un archivo llamado `.env`.
2.  Abrilo y colocá tus datos reales al lado del signo `=` (sin espacios):
    ```env
    GMAIL_SENDER_EMAIL=tu_cuenta_de_gmail@gmail.com
    GMAIL_APP_PASSWORD=abcdefghijklmnop
    ```

> [!WARNING]
> **SEGURIDAD ANTE TODO**: El archivo `.env` ya se encuentra registrado de forma estricta dentro del archivo `.gitignore`. **Bajo ningún caso o circunstancia Git subirá este archivo al repositorio de GitHub**, protegiendo tus credenciales de filtraciones públicas.

---

## 📬 Guía de Configuración para Envío de Correos con Google

Google bloquea el uso de contraseñas de cuentas personales para SMTP por seguridad. Tenés dos alternativas para autenticar tu servidor:

### Opción A: Contraseñas de Aplicación (Rápido y Didáctico)
Es el método ideal para desarrollo local. Genera una clave única de 16 caracteres para tu aplicación Java:
1.  Ingresá a tu cuenta de Google (https://myaccount.google.com/) y activá la **Verificación en 2 pasos** en la solapa *Seguridad*.
2.  Buscá en la barra superior *"Contraseñas de aplicación"*.
3.  Generá una nueva contraseña seleccionando "Otra" (ej. `StepTracker-Java`).
4.  Copiá el código de 16 letras que te da Google y pegalo en la variable `GMAIL_APP_PASSWORD` de tu `.env`.

---

### Opción B: Autenticación OAuth2 de Gmail (Estándar de la Industria en Producción)
Si querés usar el estándar premium de seguridad OAuth2 (intercambio de tokens de acceso), Google requiere que configures credenciales OAuth en su consola de la nube:

#### Paso 1: Configurar el proyecto en Google Cloud
1.  Ingresá a [Google Cloud Console](https://console.cloud.google.com/).
2.  Creá un nuevo proyecto llamado `StepTracker`.
3.  En la barra de búsqueda, buscá **Gmail API** y hacé clic en **Habilitar**.

#### Paso 2: Configurar la Pantalla de Consentimiento OAuth
1.  En el menú lateral de Google Cloud, andá a **API y Servicios** ──→ **Pantalla de consentimiento de OAuth**.
2.  Elegí el tipo de usuario **Externo** y completá los datos básicos del formulario (nombre de la app y tu correo de soporte).
3.  En la solapa de **Usuarios de prueba**, agregá tu propia cuenta de Gmail (la misma que vas a usar para enviar mails). Esto es obligatorio mientras la app esté en desarrollo.

#### Paso 3: Crear Credenciales de Cliente
1.  Andá a **API y Servicios** ──→ **Credenciales**.
2.  Hacé clic en **Crear credenciales** ──→ **ID de cliente de OAuth**.
3.  Tipo de aplicación: Seleccioná **Aplicación web**.
4.  En la sección **URIs de redireccionamiento autorizados**, agregá exactamente la siguiente dirección de prueba de Google:
    👉 `https://developers.google.com/oauthplayground`
5.  Hacé clic en **Crear** y copiá de inmediato los dos valores generados:
    *   `Client ID` (ID de cliente)
    *   `Client Secret` (Secreto de cliente)

#### Paso 4: Obtener el Refresh Token usando OAuth Playground
Dado que los Access Tokens de Google vencen cada 1 hora, necesitás un **Refresh Token** de larga duración para renovarlos de forma indefinida en tu código Java.
1.  Ingresá a [Google OAuth Playground](https://developers.google.com/oauthplayground).
2.  Hacá clic en el ícono del **engranaje de configuración** (arriba a la derecha):
    *   Tildá **Use own OAuth credentials**.
    *   Pegá tu `OAuth Client ID` y tu `OAuth Client Secret`.
    *   Cerrá la ventanita.
3.  En el panel izquierdo **Step 1 (Select & authorize APIs)**:
    *   Buscá en la lista **Gmail API v1**.
    *   Desplegala y tildá el scope: `https://mail.google.com/`.
    *   Hacé clic en **Authorize APIs**.
4.  Iniciá sesión con tu cuenta de Gmail de prueba. Te saltará una advertencia de que la app no está verificada (es normal porque está en desarrollo). Hacé clic en *Opciones avanzadas* y luego en **Ir a StepTracker (no seguro)**.
5.  En **Step 2 (Exchange authorization code for tokens)**:
    *   El playground te redirigirá con un código de autorización.
    *   Hacá clic en el botón azul **Exchange authorization code for tokens**.
    *   El playground generará de fondo las llaves. Copiá de la caja de texto el **`Refresh Token`** que te aparece allí.

#### Paso 5: Cableado en tu código Java
Con tu `Client ID`, `Client Secret` y `Refresh Token`, podés usar librerías SMTP compatibles con OAuth2 en Java (configurando el flujo de autenticación SASL XOAUTH2 en las propiedades de JavaMail) para solicitar dinámicamente un token de acceso fresco al arrancar el servidor y enviar correos con la máxima seguridad moderna de la industria.