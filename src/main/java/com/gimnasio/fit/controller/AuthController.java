package com.gimnasio.fit.controller;

import com.gimnasio.fit.dto.*;
import com.gimnasio.fit.entity.Usuario;
import com.gimnasio.fit.repository.UsuarioRepository;
import com.gimnasio.fit.utils.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody AuthRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);

            UserDetails principal = (UserDetails) authentication.getPrincipal();
            Usuario usuario = usuarioRepository.fetchWithRolesAndPermisos(principal.getUsername())
                    .orElseThrow();

            Set<String> roles = usuario.getUsuarioRoles().stream()
                    .map(ur -> ur.getRol().getNombre())
                    .collect(Collectors.toSet());

            Set<String> permisos = usuario.getUsuarioRoles().stream()
                    .flatMap(ur -> ur.getRol().getRolPermisos().stream())
                    .map(rp -> rp.getPermiso().getCodigo())
                    .collect(Collectors.toSet());

            Map<String,Object> claims = new HashMap<>();
            claims.put("roles", roles);
            claims.put("permisos", permisos);

            String accessToken = jwtUtil.generateAccessToken(usuario.getEmail(), claims);
            String refreshToken = jwtUtil.generateRefreshToken(usuario.getEmail());

            AuthResponse resp = AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(3600L)
                    .userId(usuario.getId())
                    .email(usuario.getEmail())
                    .nombreCompleto(usuario.getNombre() + " " + usuario.getApellido())
                    .roles(roles)
                    .permisos(permisos)
                    .build();

            return ResponseEntity.ok(resp);

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenciales incorrectas"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Error interno en el login"));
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
                    .nombreCompleto(usuario.getNombre() + " " + usuario.getApellido())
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
        body.put("roles", u.getUsuarioRoles().stream().map(ur -> ur.getRol().getNombre()).collect(Collectors.toSet()));
        body.put("permisos", u.getUsuarioRoles().stream()
                .flatMap(ur -> ur.getRol().getRolPermisos().stream())
                .map(rp -> rp.getPermiso().getCodigo()).collect(Collectors.toSet()));
        return ResponseEntity.ok(body);
    }
}