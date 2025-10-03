package com.gimnasio.fit.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Maneja errores de autenticación JWT y devuelve respuestas JSON consistentes.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

        Map<String, Object> errorDetails = new HashMap<>();
        errorDetails.put("timestamp", Instant.now().toString());
        errorDetails.put("status", 401);
        errorDetails.put("error", "Unauthorized");
        
        // Si hay error específico del filtro JWT, incluirlo
        Object jwtError = request.getAttribute("jwt_error");
        if (jwtError != null) {
            errorDetails.put("message", jwtError.toString());
        } else {
            errorDetails.put("message", "Credenciales inválidas o token no proporcionado");
        }
        
        errorDetails.put("path", request.getServletPath());

        response.getWriter().write(objectMapper.writeValueAsString(errorDetails));
    }
}
