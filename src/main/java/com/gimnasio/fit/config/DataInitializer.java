package com.gimnasio.fit.config;

import com.gimnasio.fit.entity.*;
import com.gimnasio.fit.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Inicializa datos base: permisos, rol admin, usuario admin.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PermisoRepository permisoRepository;
    private final RolRepository rolRepository;
    private final RolPermisoRepository rolPermisoRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        // 1. Crear permisos base
        Map<String, Permiso> permisosMap = crearPermisosBase();

        // 2. Crear rol admin (si no existe)
        Rol rolAdmin = rolRepository.findByNombre("admin").orElseGet(() -> {
            Rol r = new Rol();
            r.setNombre("admin");
            r.setDescripcion("Acceso total");
            r.setActivo(true);
            return rolRepository.save(r);
        });

        // 3. Asociar todos los permisos al rol admin (si faltan)
        Set<Integer> idsYaAsociados = rolAdmin.getRolPermisos().stream()
                .map(rp -> rp.getPermiso().getId())
                .collect(Collectors.toSet());

        List<RolPermiso> nuevos = new ArrayList<>();
        for (Permiso p : permisosMap.values()) {
            if (!idsYaAsociados.contains(p.getId())) {
                RolPermiso rp = new RolPermiso();
                rp.setRol(rolAdmin);
                rp.setPermiso(p);
                nuevos.add(rp);
            }
        }
        if (!nuevos.isEmpty()) {
            rolPermisoRepository.saveAll(nuevos);
        }

        // 4. Crear usuario admin (si no existe)
        Usuario admin = usuarioRepository.findByEmail("admin@gym.com").orElseGet(() -> {
            Usuario u = new Usuario();
            u.setEmail("admin@gym.com");
            u.setPasswordHash(passwordEncoder.encode("admin123"));
            u.setNombre("Admin");
            u.setApellido("Principal");
            u.setTelefono("000000000");
            u.setActivo(true);
            return usuarioRepository.save(u);
        });

        // 5. Asignar rol admin a usuario admin si falta
        boolean yaTiene = admin.getUsuarioRoles().stream()
                .anyMatch(ur -> ur.getRol().getNombre().equalsIgnoreCase("admin"));

        if (!yaTiene) {
            UsuarioRol ur = new UsuarioRol();
            ur.setUsuario(admin);
            ur.setRol(rolAdmin);
            usuarioRolRepository.save(ur);
        }

        // Log simple en consola
        System.out.println("=== DataInitializer completado ===");
    }

    private Map<String, Permiso> crearPermisosBase() {
        // Lista basada en tu contexto
        String[] codigos = {
                "usuarios.crear",
                "usuarios.ver",
                "usuarios.editar",
                "usuarios.asignar_rol",
                "clientes.crear",
                "clientes.ver",
                "clientes.editar",
                "clientes.regenerar_qr",
                "pagos.crear",
                "pagos.ver_mes",
                "pagos.ver_todos",
                "pagos.confirmar",
                "membresias.crear",
                "membresias.editar",
                "asistencias.validar",
                "asistencias.ver",
                "reportes.ingresos",
                "reportes.asistencias",
                "reportes.clientes_activos"
        };

        Map<String, Permiso> result = new HashMap<>();
        for (String code : codigos) {
            Permiso p = permisoRepository.findByCodigo(code).orElseGet(() -> {
                String[] parts = code.split("\\.");
                String modulo = parts[0];
                String accion = parts.length > 1 ? parts[1] : "accion";
                Permiso nuevo = new Permiso();
                nuevo.setCodigo(code);
                nuevo.setModulo(modulo);
                nuevo.setAccion(accion);
                nuevo.setDescripcion("Permiso " + code);
                return permisoRepository.save(nuevo);
            });
            result.put(code, p);
        }
        return result;
    }
}