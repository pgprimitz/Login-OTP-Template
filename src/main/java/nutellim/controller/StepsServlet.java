package nutellim.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import nutellim.domain.StepsSummary;
import nutellim.service.StepsService;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;

public class StepsServlet extends HttpServlet {

    private StepsService stepsService;
    private final Gson gson = new Gson();

    @Override
    public void init() throws ServletException {
        // Recuperamos la instancia compartida de StepsService desde el ServletContext
        this.stepsService = (StepsService) getServletContext().getAttribute("stepsService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");

        // El email del usuario ya viene provisto de forma segura por el JwtFilter
        String email = (String) req.getAttribute("userEmail");

        if (email == null) {
            sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Acceso denegado: No se encontro informacion del usuario autenticado.");
            return;
        }

        try {
            // Obtener el reporte consolidado
            StepsSummary summary = stepsService.getSummary(email);
            
            // Devolver reporte completo en formato JSON
            String jsonResponse = gson.toJson(summary);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write(jsonResponse);
        } catch (Exception e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al generar el reporte de pasos del usuario: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json;charset=UTF-8");

        String email = (String) req.getAttribute("userEmail");

        if (email == null) {
            sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Acceso denegado: No se encontro informacion del usuario autenticado.");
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
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "El cuerpo del registro de pasos no puede estar vacio.");
                return;
            }

            // 2. Parsear a JsonObject
            JsonObject body = gson.fromJson(requestBody, JsonObject.class);

            if (body == null || !body.has("date") || !body.has("steps") || !body.has("approxTime")) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Faltan parametros requeridos: date (yyyy-MM-dd), steps, y approxTime (minutos).");
                return;
            }

            String date = body.get("date").getAsString();
            int steps = body.get("steps").getAsInt();
            int approxTime = body.get("approxTime").getAsInt();

            if (date.trim().isEmpty()) {
                sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "La fecha no puede ser vacia.");
                return;
            }

            // 3. Loguear pasos en el servicio
            stepsService.logSteps(email, date, steps, approxTime);

            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write("{\"message\": \"Actividad de pasos registrada exitosamente.\"}");

        } catch (IllegalArgumentException e) {
            // Error de validacion (valores negativos)
            sendError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error al registrar la actividad de pasos: " + e.getMessage());
        }
    }

    private void sendError(HttpServletResponse resp, int statusCode, String message) throws IOException {
        resp.setStatus(statusCode);
        resp.getWriter().write("{\"error\": \"" + message + "\"}");
    }
}
