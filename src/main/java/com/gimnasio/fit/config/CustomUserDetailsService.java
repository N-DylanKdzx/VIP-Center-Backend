package com.gimnasio.fit.config;

import com.gimnasio.fit.entity.Rol;
import com.gimnasio.fit.entity.Usuario;
import com.gimnasio.fit.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

/**
 * Carga los detalles del usuario incluyendo roles y permisos.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario u = usuarioRepository.fetchWithRolesAndPermisos(username)
                .orElseThrow(() -> new UsernameNotFoundException("No existe usuario: " + username));

        Set<GrantedAuthority> authorities = new HashSet<>();

        // Roles
        u.getUsuarioRoles().forEach(ur -> {
            Rol rol = ur.getRol();
            authorities.add(new SimpleGrantedAuthority("ROLE_" + rol.getNombre().toUpperCase()));
            // Permisos asociados al rol
            rol.getRolPermisos().forEach(rp -> {
                if (rp.getPermiso() != null) {
                    authorities.add(new SimpleGrantedAuthority(rp.getPermiso().getCodigo()));
                }
            });
        });

        return User.builder()
                .username(u.getEmail())
                .password(u.getPasswordHash())
                .authorities(authorities)
                .disabled(!u.getActivo())
                .build();
    }
}
