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
        Set<Long> idsYaAsociados = rolAdmin.getRolPermisos().stream() // ✅ Cambiado a Long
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

        // 4. Crear usuario admin (si no existe) - DESDE VARIABLES DE ENTORNO
        String adminEmail = System.getenv("ADMIN_EMAIL");
        String adminPassword = System.getenv("ADMIN_PASSWORD");
        
        // Valores por defecto SOLO para desarrollo local (NO usar en producción)
        if (adminEmail == null || adminEmail.isBlank()) {
            adminEmail = "admin@gym.com";
            System.out.println("⚠️ ADVERTENCIA: Usando email admin por defecto. Configure ADMIN_EMAIL en producción.");
        }
        if (adminPassword == null || adminPassword.isBlank()) {
            adminPassword = "Admin123!";
            System.out.println("⚠️ ADVERTENCIA: Usando password admin por defecto. Configure ADMIN_PASSWORD en producción.");
        }
        
        final String emailFinal = adminEmail;
        final String passwordFinal = adminPassword;
        
        Usuario admin = usuarioRepository.findByEmail(emailFinal).orElseGet(() -> {
            Usuario u = new Usuario();
            u.setEmail(emailFinal);
            u.setPasswordHash(passwordEncoder.encode(passwordFinal));
            u.setNombre("Admin");
            u.setApellido("Principal");
            u.setTelefono("000000000");
            u.setActivo(true);
            u.setDebeCambiarPassword(true); // 🔐 OBLIGAR cambio de contraseña en primer login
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
                nuevo.setNombre(generarNombrePermiso(code)); // ✅ EPIC 2.5: campo requerido
                nuevo.setModulo(modulo);
                nuevo.setAccion(accion);
                nuevo.setDescripcion("Permiso " + code);
                return permisoRepository.save(nuevo);
            });
            result.put(code, p);
        }
        return result;
    }
    
    /**
     * Genera un nombre legible para el permiso basado en su código
     */
    private String generarNombrePermiso(String codigo) {
        return switch (codigo) {
            case "clientes.crear" -> "Crear Cliente";
            case "clientes.leer" -> "Ver Clientes";
            case "clientes.actualizar" -> "Actualizar Cliente";
            case "clientes.eliminar" -> "Eliminar Cliente";
            case "usuarios.crear" -> "Crear Usuario";
            case "usuarios.leer" -> "Ver Usuarios";
            case "usuarios.actualizar" -> "Actualizar Usuario";
            case "usuarios.eliminar" -> "Eliminar Usuario";
            case "usuarios.asignar_roles" -> "Asignar Roles";
            case "roles.crear" -> "Crear Rol";
            case "roles.leer" -> "Ver Roles";
            case "roles.actualizar" -> "Actualizar Rol";
            case "roles.eliminar" -> "Eliminar Rol";
            case "roles.asignar_permisos" -> "Asignar Permisos";
            case "permisos.leer" -> "Ver Permisos";
            case "reportes.ingresos" -> "Reportes de Ingresos";
            case "reportes.asistencia" -> "Reportes de Asistencia";
            case "suscripciones.crear" -> "Crear Suscripción";
            case "suscripciones.renovar" -> "Renovar Suscripción";
            default -> "Permiso " + codigo;
        };
    }
}