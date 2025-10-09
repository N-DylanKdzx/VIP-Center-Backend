package com.gimnasio.fit.config;

import com.gimnasio.fit.service.TokenBlacklistService;
import com.gimnasio.fit.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que valida el access token en cada request y verifica blacklist.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;
    private final TokenBlacklistService tokenBlacklistService;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        String token = null;

        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            token = header.substring(7);
        }

        if (token != null) {
            try {
                // 🔐 VALIDACIÓN 1: Verificar si el token está en la blacklist
                if (tokenBlacklistService.estaInvalidado(token)) {
                    request.setAttribute("jwt_error", "Token invalidado (logout realizado)");
                    filterChain.doFilter(request, response);
                    return; // Detener procesamiento
                }

                // VALIDACIÓN 2: Parsear y verificar firma/expiración
                Jws<Claims> jws = jwtUtil.parseToken(token);
                String username = jws.getPayload().getSubject();

                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }

            } catch (io.jsonwebtoken.ExpiredJwtException ex) {
                // Token expirado - registrar para debugging
                request.setAttribute("jwt_error", "Token expirado");
            } catch (io.jsonwebtoken.security.SignatureException ex) {
                // Firma inválida
                request.setAttribute("jwt_error", "Firma de token inválida");
            } catch (io.jsonwebtoken.MalformedJwtException ex) {
                // Token malformado
                request.setAttribute("jwt_error", "Token malformado");
            } catch (Exception ex) {
                // Otros errores
                request.setAttribute("jwt_error", "Error al procesar token: " + ex.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) {
        String path = request.getServletPath();
        // Solo excluir login y refresh, NO /api/auth/me (que requiere JWT)
        return path.equals("/api/auth/login") || path.equals("/api/auth/refresh");
    }
}