package com.gimnasio.fit.controller;

import com.gimnasio.fit.dto.*;
import com.gimnasio.fit.entity.Usuario;
import com.gimnasio.fit.repository.UsuarioRepository;
import com.gimnasio.fit.service.LoginAttemptService;
import com.gimnasio.fit.service.TokenBlacklistService;
import com.gimnasio.fit.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepository;
    private final LoginAttemptService loginAttemptService;
    private final TokenBlacklistService tokenBlacklistService;
    private final BCryptPasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request) {
        // 1. Buscar usuario antes de autenticar (para validar bloqueo)
        Usuario usuario = usuarioRepository.fetchWithRolesAndPermisos(request.getEmail())
                .orElse(null);

        if (usuario == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Credenciales inválidas"));
        }

        // 2. Verificar si está bloqueado
        if (loginAttemptService.estaBloqueado(usuario)) {
            long minutosRestantes = loginAttemptService.minutosRestantesBloqueo(usuario);
            return ResponseEntity.status(403)
                    .body(Map.of(
                            "error", "Cuenta bloqueada por múltiples intentos fallidos",
                            "minutosRestantes", minutosRestantes,
                            "mensaje", "Contacte al administrador o intente en " + minutosRestantes + " minutos"
                    ));
        }

        // 3. Verificar si cuenta está desactivada
        if (!usuario.getActivo()) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "Cuenta desactivada. Contacte al administrador"));
        }

        // 4. Intentar autenticar
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 5. Login exitoso: resetear intentos fallidos
            loginAttemptService.resetearIntentos(usuario);

            // 6. Actualizar último acceso
            usuario.setUltimoAcceso(Instant.now());
            usuarioRepository.save(usuario);

            // 7. Obtener roles y permisos
            Set<String> roles = usuario.getUsuarioRoles().stream()
                    .map(ur -> ur.getRol().getNombre())
                    .collect(Collectors.toSet());

            Set<String> permisos = usuario.getUsuarioRoles().stream()
                    .flatMap(ur -> ur.getRol().getRolPermisos().stream())
                    .map(rp -> rp.getPermiso().getCodigo())
                    .collect(Collectors.toSet());

            // 8. Generar tokens JWT
            Map<String,Object> claims = new HashMap<>();
            claims.put("roles", roles);
            claims.put("permisos", permisos);

            String accessToken = jwtUtil.generateAccessToken(usuario.getEmail(), claims);
            String refreshToken = jwtUtil.generateRefreshToken(usuario.getEmail());

            // 9. Construir respuesta
            AuthResponse resp = AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(3600L)
                    .userId(usuario.getId())
                    .email(usuario.getEmail())
                    .nombre(usuario.getNombre())
                    .apellido(usuario.getApellido())
                    .telefono(usuario.getTelefono())
                    .roles(roles)
                    .permisos(permisos)
                    .debeCambiarPassword(usuario.getDebeCambiarPassword()) // 🔐 Flag crítico
                    .build();

            return ResponseEntity.ok(resp);

        } catch (BadCredentialsException e) {
            // Login fallido: registrar intento
            loginAttemptService.registrarIntentoFallido(request.getEmail());
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Credenciales inválidas"));
        } catch (DisabledException e) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "Cuenta desactivada"));
        } catch (LockedException e) {
            return ResponseEntity.status(403)
                    .body(Map.of("error", "Cuenta bloqueada"));
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest req) {
        try {
            var jws = jwtUtil.parseToken(req.getRefreshToken());
            if (!jwtUtil.isRefreshToken(jws)) {
                return ResponseEntity.badRequest().build();
            }
            String email = jws.getPayload().getSubject();
            Usuario usuario = usuarioRepository.fetchWithRolesAndPermisos(email).orElseThrow();

            Set<String> roles = usuario.getUsuarioRoles().stream()
                    .map(ur -> ur.getRol().getNombre()).collect(Collectors.toSet());

            Set<String> permisos = usuario.getUsuarioRoles().stream()
                    .flatMap(ur -> ur.getRol().getRolPermisos().stream())
                    .map(rp -> rp.getPermiso().getCodigo())
                    .collect(Collectors.toSet());

            Map<String,Object> claims = new HashMap<>();
            claims.put("roles", roles);
            claims.put("permisos", permisos);

            String newAccess = jwtUtil.generateAccessToken(email, claims);
            String newRefresh = jwtUtil.generateRefreshToken(email); // Puedes rotarlo o mantener el mismo

            AuthResponse resp = AuthResponse.builder()
                    .accessToken(newAccess)
                    .refreshToken(newRefresh)
                    .tokenType("Bearer")
                    .expiresIn(3600L)
                    .userId(usuario.getId())
                    .email(usuario.getEmail())
                    .nombre(usuario.getNombre())
                    .apellido(usuario.getApellido())
                    .telefono(usuario.getTelefono())
                    .roles(roles)
                    .permisos(permisos)
                    .build();
            return ResponseEntity.ok(resp);
        } catch (Exception e) {
            return ResponseEntity.status(401).build();
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails ud)) {
            return ResponseEntity.status(401).build();
        }
        Usuario u = usuarioRepository.fetchWithRolesAndPermisos(ud.getUsername()).orElseThrow();
        Map<String,Object> body = new HashMap<>();
        body.put("id", u.getId());
        body.put("email", u.getEmail());
        body.put("nombre", u.getNombre());
        body.put("apellido", u.getApellido());
        body.put("debeCambiarPassword", u.getDebeCambiarPassword());
        body.put("roles", u.getUsuarioRoles().stream().map(ur -> ur.getRol().getNombre()).collect(Collectors.toSet()));
        body.put("permisos", u.getUsuarioRoles().stream()
                .flatMap(ur -> ur.getRol().getRolPermisos().stream())
                .map(rp -> rp.getPermiso().getCodigo()).collect(Collectors.toSet()));
        return ResponseEntity.ok(body);
    }

    /**
     * Endpoint para cambio obligatorio de contraseña (primer login).
     * El usuario DEBE estar autenticado con token temporal.
     */
    @PostMapping("/change-password")
    public ResponseEntity<?> cambiarPassword(@Valid @RequestBody CambiarPasswordRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails ud)) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "No autenticado"));
        }

        // Validar que ambas contraseñas coincidan
        if (!request.getNuevaPassword().equals(request.getConfirmarPassword())) {
            return ResponseEntity.status(400)
                    .body(Map.of("error", "Las contraseñas no coinciden"));
        }

        Usuario usuario = usuarioRepository.findByEmail(ud.getUsername()).orElseThrow();

        // Validar que efectivamente deba cambiar password
        if (!usuario.getDebeCambiarPassword()) {
            return ResponseEntity.status(400)
                    .body(Map.of("error", "No es necesario cambiar la contraseña"));
        }

        // Actualizar contraseña
        usuario.setPasswordHash(passwordEncoder.encode(request.getNuevaPassword()));
        usuario.setDebeCambiarPassword(false);
        usuarioRepository.save(usuario);

        return ResponseEntity.ok(Map.of(
                "mensaje", "Contraseña actualizada exitosamente",
                "debeCambiarPassword", false
        ));
    }

    /**
     * Endpoint para que usuario autenticado actualice su contraseña.
     * Requiere contraseña actual para validación.
     */
    @PostMapping("/update-password")
    public ResponseEntity<?> actualizarPassword(@Valid @RequestBody ActualizarPasswordRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails ud)) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "No autenticado"));
        }

        // Validar coincidencia de nuevas contraseñas
        if (!request.getNuevaPassword().equals(request.getConfirmarPassword())) {
            return ResponseEntity.status(400)
                    .body(Map.of("error", "Las contraseñas nuevas no coinciden"));
        }

        Usuario usuario = usuarioRepository.findByEmail(ud.getUsername()).orElseThrow();

        // Validar contraseña actual
        if (!passwordEncoder.matches(request.getPasswordActual(), usuario.getPasswordHash())) {
            return ResponseEntity.status(400)
                    .body(Map.of("error", "Contraseña actual incorrecta"));
        }

        // Validar que nueva contraseña sea diferente
        if (passwordEncoder.matches(request.getNuevaPassword(), usuario.getPasswordHash())) {
            return ResponseEntity.status(400)
                    .body(Map.of("error", "La nueva contraseña debe ser diferente a la actual"));
        }

        // Actualizar contraseña
        usuario.setPasswordHash(passwordEncoder.encode(request.getNuevaPassword()));
        usuarioRepository.save(usuario);

        // TODO: Opcionalmente invalidar tokens existentes
        // tokenBlacklistService.invalidarTodosLosTokensDeUsuario(usuario, "cambio_password");

        return ResponseEntity.ok(Map.of(
                "mensaje", "Contraseña actualizada exitosamente"
        ));
    }

    /**
     * Endpoint para cerrar sesión (logout).
     * Invalida el token actual agregándolo a la blacklist.
     */
    @PostMapping("/logout")
    public ResponseEntity<LogoutResponse> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(400)
                    .body(null);
        }

        String token = authHeader.substring(7);

        try {
            // Parsear token para obtener información
            var jws = jwtUtil.parseToken(token);
            String email = jws.getPayload().getSubject();
            Instant expiracion = jws.getPayload().getExpiration().toInstant();

            Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);

            // Invalidar token
            tokenBlacklistService.invalidarToken(token, expiracion, "logout", usuario);

            return ResponseEntity.ok(LogoutResponse.success());

        } catch (Exception e) {
            // Token inválido o expirado (ya no se puede usar de todos modos)
            return ResponseEntity.ok(LogoutResponse.success());
        }
    }

    // ==================== ENDPOINTS TEMPORALES PARA PERFIL (EPIC 2.5) ====================

    /**
     * Endpoint temporal para obtener perfil del usuario autenticado.
     * Usado por frontend /api/usuarios/me
     */
    @GetMapping("/usuarios/me")
    public ResponseEntity<?> obtenerMiPerfil() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails ud)) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "No autenticado"));
        }

        Usuario usuario = usuarioRepository.fetchWithRolesAndPermisos(ud.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Construir respuesta compatible con UsuarioResponse
        Map<String, Object> response = new HashMap<>();
        response.put("id", usuario.getId());
        response.put("email", usuario.getEmail());
        response.put("nombre", usuario.getNombre());
        response.put("apellido", usuario.getApellido());
        response.put("telefono", usuario.getTelefono());
        response.put("activo", usuario.getActivo());
        response.put("debeCambiarPassword", usuario.getDebeCambiarPassword());
        response.put("fechaCreacion", usuario.getFechaCreacion());
        
        // Obtener nombres de roles
        Set<String> roles = usuario.getUsuarioRoles().stream()
                .map(ur -> ur.getRol().getNombre())
                .collect(Collectors.toSet());
        response.put("roles", new ArrayList<>(roles));

        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint temporal para actualizar perfil del usuario autenticado.
     * Usado por frontend PUT /api/usuarios/me
     */
    @PutMapping("/usuarios/me")
    public ResponseEntity<?> actualizarMiPerfil(@Valid @RequestBody ActualizarPerfilRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails ud)) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "No autenticado"));
        }

        Usuario usuario = usuarioRepository.findByEmail(ud.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Actualizar campos si están presentes
        if (request.getNombre() != null && !request.getNombre().isBlank()) {
            // Como tenemos nombre y apellido separados, usamos el nombre completo en "nombre"
            usuario.setNombre(request.getNombre());
        }

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            // Validar que el nuevo email no exista
            usuarioRepository.findByEmail(request.getEmail()).ifPresent(u -> {
                if (!u.getId().equals(usuario.getId())) {
                    throw new RuntimeException("El email ya está en uso");
                }
            });
            usuario.setEmail(request.getEmail());
        }

        if (request.getTelefono() != null) {
            usuario.setTelefono(request.getTelefono());
        }

        usuarioRepository.save(usuario);

        // Retornar respuesta actualizada
        Map<String, Object> response = new HashMap<>();
        response.put("id", usuario.getId());
        response.put("email", usuario.getEmail());
        response.put("nombre", usuario.getNombre());
        response.put("apellido", usuario.getApellido());
        response.put("telefono", usuario.getTelefono());
        response.put("activo", usuario.getActivo());
        response.put("debeCambiarPassword", usuario.getDebeCambiarPassword());
        response.put("fechaCreacion", usuario.getFechaCreacion());

        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint temporal para cambiar contraseña desde perfil.
     * Usado por frontend POST /api/usuarios/me/cambiar-password
     */
    @PostMapping("/usuarios/me/cambiar-password")
    public ResponseEntity<?> cambiarMiPasswordPerfil(@Valid @RequestBody CambiarPasswordPerfilRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails ud)) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "No autenticado"));
        }

        // Validar que las contraseñas nuevas coincidan
        if (!request.getPasswordNueva().equals(request.getConfirmarPassword())) {
            return ResponseEntity.status(400)
                    .body(Map.of("error", "Las contraseñas nuevas no coinciden"));
        }

        Usuario usuario = usuarioRepository.findByEmail(ud.getUsername())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Validar contraseña actual
        if (!passwordEncoder.matches(request.getPasswordActual(), usuario.getPasswordHash())) {
            return ResponseEntity.status(400)
                    .body(Map.of("error", "Contraseña actual incorrecta"));
        }

        // Validar que la nueva contraseña sea diferente
        if (passwordEncoder.matches(request.getPasswordNueva(), usuario.getPasswordHash())) {
            return ResponseEntity.status(400)
                    .body(Map.of("error", "La nueva contraseña debe ser diferente a la actual"));
        }

        // Actualizar contraseña
        usuario.setPasswordHash(passwordEncoder.encode(request.getPasswordNueva()));
        usuario.setDebeCambiarPassword(false);
        usuarioRepository.save(usuario);

        return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada correctamente"));
    }

    /**
     * Endpoint temporal para obtener historial de acceso.
     * Usado por frontend GET /api/usuarios/me/historial
     */
    @GetMapping("/usuarios/me/historial")
    public ResponseEntity<?> obtenerMiHistorial() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserDetails ud)) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "No autenticado"));
        }

        // Por ahora retornamos lista vacía
        // TODO: Implementar tabla historial_acceso cuando se complete EPIC 2.5
        return ResponseEntity.ok(List.of());
    }
}