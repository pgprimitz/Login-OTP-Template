package nutellim.config;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import nutellim.repository.*;
import nutellim.repository.memory.*;
import nutellim.service.*;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // 1. Instanciar Repositorios en Memoria (Singletons de aplicación)
        UserRepository userRepository = new MemoryUserRepository();
        OtpRepository otpRepository = new MemoryOtpRepository();
        StepsRepository stepsRepository = new MemoryStepsRepository();

        // 2. Cargar configuracion local desde el archivo .env de forma inteligente
        Map<String, String> dotEnv = loadEnvFile(sce.getServletContext().getRealPath("/"));

        String senderEmail = dotEnv.get("GMAIL_SENDER_EMAIL");
        if (senderEmail == null || senderEmail.trim().isEmpty()) {
            senderEmail = System.getenv("GMAIL_SENDER_EMAIL"); // Fallback
        }

        String appPassword = dotEnv.get("GMAIL_APP_PASSWORD");
        if (appPassword == null || appPassword.trim().isEmpty()) {
            appPassword = System.getenv("GMAIL_APP_PASSWORD"); // Fallback
        }

        if (senderEmail == null || appPassword == null) {
            System.out.println("⚠️ [APP INITIALIZATION] WARNING: GMAIL_SENDER_EMAIL o GMAIL_APP_PASSWORD no se encontraron en .env ni en variables del sistema.");
        } else {
            System.out.println("🌱 [APP INITIALIZATION] Credenciales de correo cargadas correctamente.");
        }

        EmailService emailService = new GmailEmailService(senderEmail, appPassword);

        // 3. Instanciar Servicios inyectando sus dependencias requeridas (Constructor Injection)
        JwtService jwtService = new DefaultJwtService();
        AuthService authService = new DefaultAuthService(userRepository, otpRepository, jwtService, emailService);
        StepsService stepsService = new DefaultStepsService(stepsRepository);

        // 4. Registrar todo en el ServletContext global para acceso desde Servlets y Filtros
        sce.getServletContext().setAttribute("jwtService", jwtService);
        sce.getServletContext().setAttribute("authService", authService);
        sce.getServletContext().setAttribute("stepsService", stepsService);

        System.out.println("\n🚀 [APP INITIALIZATION] El grafo de dependencias se ha inyectado y registrado en el ServletContext de forma exitosa.\n");
    }

    /**
     * Parsea un archivo .env de manera resiliente buscando en múltiples rutas de despliegue.
     */
    private Map<String, String> loadEnvFile(String contextRealPath) {
        Map<String, String> env = new HashMap<>();
        
        // Rutas candidatas para localizar el archivo .env segun el entorno de ejecucion
        String[] candidatePaths = {
            ".env", // Directorio actual de trabajo
            contextRealPath + "/../../.env", // Fuera de la carpeta de build target/ (Estilo Tomcat local)
            contextRealPath + "/.env" // Dentro del contexto desplegado
        };

        for (String path : candidatePaths) {
            File file = new File(path);
            if (file.exists()) {
                System.out.println("🌱 [DOTENV] Archivo de configuracion detectado en: " + file.getAbsolutePath());
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();
                        // Ignorar lineas vacias o comentarios
                        if (line.isEmpty() || line.startsWith("#")) {
                            continue;
                        }
                        int equalIdx = line.indexOf('=');
                        if (equalIdx > 0) {
                            String key = line.substring(0, equalIdx).trim();
                            String value = line.substring(equalIdx + 1).trim();
                            // Quitar comillas si existieran en los valores
                            if (value.startsWith("\"") && value.endsWith("\"") && value.length() > 1) {
                                value = value.substring(1, value.length() - 1);
                            }
                            env.put(key, value);
                        }
                    }
                    break; // Salir en el primer archivo .env valido cargado
                } catch (Exception e) {
                    System.err.println("❌ [DOTENV] Error al parsear el archivo .env: " + e.getMessage());
                }
            }
        }
        return env;
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("🛑 [APP SHUTDOWN] Apagando el contexto de la aplicación.");
    }
}
