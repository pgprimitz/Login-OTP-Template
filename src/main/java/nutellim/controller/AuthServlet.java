package nutellim.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import nutellim.service.AuthService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.Optional;

public class AuthServlet extends HttpServlet {

    private AuthService authService;
    private final Gson gson = new Gson();

    @Override
    public void init() throws ServletException {
        // Recuperamos la instancia compartida de AuthService desde el ServletContext
        this.authService = (AuthService) getServletContext().getAttribute("authService");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String pathInfo = req.getPathInfo(); // Retornará "/register" o "/verify"

        resp.setContentType("application/json;charset=UTF-8");

        if (pathInfo == null || pathInfo.trim().isEmpty()) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Ruta no especificada en el endpoint.");
            return;
        }

        try {
            // 1. Leer el cuerpo de la peticion HTTP (JSON)
            StringBuilder stringBuilder = new StringBuilder();
            String line;
            try (BufferedReader reader = req.getReader()) {
                while ((line = reader.readLine()) != null) {
                    stringBuilder.append(line);
                }
            }

            String requestBody = stringBuilder.toString();
            if (requestBody.trim().isEmpty()) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "El cuerpo de la peticion no puede estar vacio.");
                return;
            }

            // 2. Parsear el body a JsonObject usando Gson
            JsonObject jsonBody = gson.fromJson(requestBody, JsonObject.class);
            if (jsonBody == null) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Cuerpo JSON invalido.");
                return;
            }

            // 3. Rutear segun el sub-path solicitado
            if ("/register".equals(pathInfo)) {
                handleRegister(jsonBody, resp);
            } else if ("/verify".equals(pathInfo)) {
                handleVerify(jsonBody, resp);
            } else if ("/login".equals(pathInfo)) {
                handleLogin(jsonBody, resp);
            } else {
                sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Recurso no encontrado.");
            }
        } catch (Exception e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error interno en el servidor: " + e.getMessage());
        }
    }

    private void handleRegister(JsonObject body, HttpServletResponse resp) throws IOException {
        if (!body.has("email") || !body.has("password")) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Faltan datos requeridos: email y password.");
            return;
        }

        String email = body.get("email").getAsString();
        String password = body.get("password").getAsString();

        if (email.trim().isEmpty() || password.trim().isEmpty()) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "El email y la password no pueden ser vacios.");
            return;
        }

        try {
            authService.register(email, password);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write("{\"message\": \"Usuario registrado exitosamente. Se ha generado el codigo OTP en la consola del servidor.\"}");
        } catch (IllegalArgumentException e) {
            // El usuario ya existe o error de validacion
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    private void handleVerify(JsonObject body, HttpServletResponse resp) throws IOException {
        if (!body.has("email") || !body.has("code")) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Faltan datos requeridos: email y code (OTP).");
            return;
        }

        String email = body.get("email").getAsString();
        String code = body.get("code").getAsString();

        if (email.trim().isEmpty() || code.trim().isEmpty()) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "El email y el codigo OTP no pueden ser vacios.");
            return;
        }

        Optional<String> tokenOpt = authService.verifyOtpAndIssueJwt(email, code);

        if (tokenOpt.isPresent()) {
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write("{\"token\": \"" + tokenOpt.get() + "\"}");
        } else {
            // OTP expirado, invalido o usuario inexistente
            sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Codigo OTP incorrecto, inexistente o expirado.");
        }
    }

    private void handleLogin(JsonObject body, HttpServletResponse resp) throws IOException {
        if (!body.has("email") || !body.has("password")) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Faltan datos requeridos: email y password.");
            return;
        }

        String email = body.get("email").getAsString();
        String password = body.get("password").getAsString();

        if (email.trim().isEmpty() || password.trim().isEmpty()) {
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "El email y la password no pueden ser vacios.");
            return;
        }

        try {
            Optional<String> tokenOpt = authService.login(email, password);
            if (tokenOpt.isPresent()) {
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write("{\"token\": \"" + tokenOpt.get() + "\"}");
            } else {
                sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Credenciales incorrectas: Email o password invalidos.");
            }
        } catch (IllegalStateException e) {
            // Cuenta pendiente de activacion
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        }
    }

    private void sendError(HttpServletResponse resp, int statusCode, String message) throws IOException {
        resp.setStatus(statusCode);
        resp.getWriter().write("{\"error\": \"" + message + "\"}");
    }
}
