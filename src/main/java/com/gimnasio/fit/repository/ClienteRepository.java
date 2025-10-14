package com.gimnasio.fit.repository;

import com.gimnasio.fit.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /**
     * Busca cliente por teléfono (útil para registro/búsqueda rápida).
     */
    Optional<Cliente> findByTelefono(String telefono);

    /**
     * Busca cliente por código QR (para validación de acceso).
     */
    Optional<Cliente> findByQrAcceso(String qrAcceso);

        /**
         * Versión con bloqueo pesimista para flujos de registro de asistencia por QR.
         * Evita condiciones de carrera cuando llegan dos peticiones simultáneas.
         */
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("SELECT c FROM Cliente c WHERE c.qrAcceso = :qr")
        Optional<Cliente> findByQrAccesoForUpdate(@Param("qr") String qrAcceso);

    /**
     * Busca cliente por email.
     */
    Optional<Cliente> findByEmail(String email);

    /**
     * Verifica si ya existe un cliente con la combinación nombre+apellido+telefono.
     * (Para validar el constraint único antes de guardar)
     */
    boolean existsByNombreAndApellidoAndTelefono(String nombre, String apellido, String telefono);

    /**
     * Busca clientes por nombre o apellido (búsqueda parcial).
     */
    @Query("""
            SELECT c FROM Cliente c
            WHERE LOWER(c.nombre) LIKE LOWER(CONCAT('%', :termino, '%'))
            OR LOWER(c.apellido) LIKE LOWER(CONCAT('%', :termino, '%'))
            ORDER BY c.nombre, c.apellido
            """)
    List<Cliente> buscarPorNombreOApellido(@Param("termino") String termino);

    /**
     * Lista clientes con membresía activa (fecha_vencimiento >= HOY y qr_activo = true).
     */
    @Query("""
            SELECT c FROM Cliente c
            WHERE c.fechaVencimiento >= :hoy
            AND c.qrActivo = true
            ORDER BY c.fechaVencimiento ASC
            """)
    List<Cliente> listarActivos(@Param("hoy") LocalDate hoy);

    /**
     * Lista clientes con membresía vencida.
     */
    @Query("""
            SELECT c FROM Cliente c
            WHERE c.fechaVencimiento < :hoy
            ORDER BY c.fechaVencimiento DESC
            """)
    List<Cliente> listarVencidos(@Param("hoy") LocalDate hoy);

    /**
     * Lista clientes sin membresía (nunca han pagado).
     */
    @Query("""
            SELECT c FROM Cliente c
            WHERE c.fechaVencimiento IS NULL
            ORDER BY c.fechaRegistro DESC
            """)
    List<Cliente> listarSinMembresia();

    /**
     * Lista clientes que vencen en los próximos N días (para alertas).
     */
    @Query("""
            SELECT c FROM Cliente c
            WHERE c.fechaVencimiento BETWEEN :hoy AND :fechaLimite
            AND c.qrActivo = true
            ORDER BY c.fechaVencimiento ASC
            """)
    List<Cliente> listarProximosAVencer(@Param("hoy") LocalDate hoy, 
                                        @Param("fechaLimite") LocalDate fechaLimite);

    /**
     * Lista todos los clientes con carga eager de la relación registradoPor.
     */
    @Query("""
            SELECT DISTINCT c FROM Cliente c
            LEFT JOIN FETCH c.registradoPor
            ORDER BY c.id
            """)
    List<Cliente> findAllWithRegistrador();

    /**
     * Cuenta clientes activos: con membresía válida (fecha >= hoy) y QR activo.
     */
    @Query("SELECT COUNT(c) FROM Cliente c WHERE c.fechaVencimiento >= :hoy AND c.qrActivo = true")
    Integer countClientesActivos(@Param("hoy") LocalDate hoy);

    /**
     * Cuenta clientes cuya membresía vence en un rango de fechas.
     */
    Integer countByFechaVencimientoBetween(LocalDate inicio, LocalDate fin);
}
