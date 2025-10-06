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
 * Inicializa datos base: permisos, roles y usuarios (ADMIN y SECRETARIA).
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
        // 1️⃣ Crear permisos base
        Map<String, Permiso> permisosMap = crearPermisosBase();

        // 2️⃣ Crear roles
        Rol rolAdmin = crearRolSiNoExiste("ADMIN", "Acceso total al sistema");
        Rol rolSecretaria = crearRolSiNoExiste("SECRETARIA", "Gestión de clientes y pagos");

        // 3️⃣ Asociar permisos
        asignarPermisos(rolAdmin, permisosMap.values()); // todos
        asignarPermisos(rolSecretaria, filtrarPermisosSecretaria(permisosMap)); // subset

        // 4️⃣ Crear usuarios base
        crearUsuarioConRol("admin@gym.com", "Admin", "Principal", "000000000", "admin123", rolAdmin);
        crearUsuarioConRol("secretaria@gym.com", "Secretaria", "General", "111111111", "secret123", rolSecretaria);

        System.out.println("=== ✅ DataInitializer completado (ADMIN y SECRETARIA creados) ===");
    }

    private Rol crearRolSiNoExiste(String nombre, String descripcion) {
        return rolRepository.findByNombre(nombre).orElseGet(() -> {
            Rol rol = new Rol();
            rol.setNombre(nombre);
            rol.setDescripcion(descripcion);
            rol.setActivo(true);
            return rolRepository.save(rol);
        });
    }

    private void asignarPermisos(Rol rol, Collection<Permiso> permisos) {
        Set<Integer> existentes = rol.getRolPermisos() != null
                ? rol.getRolPermisos().stream().map(rp -> rp.getPermiso().getId()).collect(Collectors.toSet())
                : new HashSet<>();

        List<RolPermiso> nuevos = permisos.stream()
                .filter(p -> !existentes.contains(p.getId()))
                .map(p -> {
                    RolPermiso rp = new RolPermiso();
                    rp.setRol(rol);
                    rp.setPermiso(p);
                    return rp;
                })
                .collect(Collectors.toList());

        if (!nuevos.isEmpty()) {
            rolPermisoRepository.saveAll(nuevos);
        }
    }

    private List<Permiso> filtrarPermisosSecretaria(Map<String, Permiso> permisosMap) {
        // Permisos que puede tener la secretaria
        String[] codigos = {
                "clientes.ver",
                "clientes.crear",
                "clientes.editar",
                "pagos.crear",
                "pagos.ver_mes",
                "asistencias.ver",
                "asistencias.validar"
        };
        return Arrays.stream(codigos)
                .map(permisosMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private void crearUsuarioConRol(String email, String nombre, String apellido, String telefono, String password, Rol rol) {
        Usuario usuario = usuarioRepository.findByEmail(email).orElseGet(() -> {
            Usuario u = new Usuario();
            u.setEmail(email);
            u.setNombre(nombre);
            u.setApellido(apellido);
            u.setTelefono(telefono);
            u.setPasswordHash(passwordEncoder.encode(password));
            u.setActivo(true);
            return usuarioRepository.save(u);
        });

        boolean tieneRol = usuario.getUsuarioRoles().stream()
                .anyMatch(ur -> ur.getRol().getNombre().equalsIgnoreCase(rol.getNombre()));

        if (!tieneRol) {
            UsuarioRol ur = new UsuarioRol();
            ur.setUsuario(usuario);
            ur.setRol(rol);
            usuarioRolRepository.save(ur);
        }
    }

    private Map<String, Permiso> crearPermisosBase() {
        String[] codigos = {
                "usuarios.crear", "usuarios.ver", "usuarios.editar", "usuarios.asignar_rol",
                "clientes.crear", "clientes.ver", "clientes.editar", "clientes.regenerar_qr",
                "pagos.crear", "pagos.ver_mes", "pagos.ver_todos", "pagos.confirmar",
                "membresias.crear", "membresias.editar",
                "asistencias.validar", "asistencias.ver",
                "reportes.ingresos", "reportes.asistencias", "reportes.clientes_activos"
        };

        Map<String, Permiso> result = new HashMap<>();
        for (String code : codigos) {
            Permiso permiso = permisoRepository.findByCodigo(code).orElseGet(() -> {
                String[] parts = code.split("\\.");
                Permiso nuevo = new Permiso();
                nuevo.setCodigo(code);
                nuevo.setModulo(parts[0]);
                nuevo.setAccion(parts.length > 1 ? parts[1] : "accion");
                nuevo.setDescripcion("Permiso " + code);
                return permisoRepository.save(nuevo);
            });
            result.put(code, permiso);
        }
        return result;
    }
}
