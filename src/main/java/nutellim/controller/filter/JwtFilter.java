package nutellim.controller.filter;

import nutellim.service.JwtService;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;

public class JwtFilter implements Filter {

    private JwtService jwtService;

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // En filtros tradicionales recuperamos el ServletContext del objeto FilterConfig
        this.jwtService = (JwtService) filterConfig.getServletContext().getAttribute("jwtService");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        // Si es OPTIONS, lo dejamos pasar
        if ("OPTIONS".equalsIgnoreCase(req.getMethod())) {
            chain.doFilter(request, response);
            return;
        }

        String authHeader = req.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendUnauthorized(res, "Acceso no autorizado: Falta el token JWT en la cabecera de Autorizacion (Bearer <token>).");
            return;
        }

        // Extraemos el JWT excluyendo el prefijo 'Bearer '
        String token = authHeader.substring(7).trim();
        Optional<String> emailOpt = jwtService.validateTokenAndGetEmail(token);

        if (!emailOpt.isPresent()) {
            sendUnauthorized(res, "Acceso no autorizado: El token JWT provisto es invalido o ya ha expirado.");
            return;
        }

        // Colocamos el email en los atributos de la request
        req.setAttribute("userEmail", emailOpt.get());

        // Continuamos la ejecucion
        chain.doFilter(request, response);
    }

    private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write("{\"error\": \"" + message + "\"}");
    }

    @Override
    public void destroy() {
        // Requerido por la especificación de Servlet 3.1
    }
}
