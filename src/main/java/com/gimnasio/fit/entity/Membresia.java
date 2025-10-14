package com.gimnasio.fit.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Catálogo de planes de membresía disponibles en el gimnasio.
 * Ejemplos: Mensual, Trimestral, Semestral, Anual.
 */
@Entity
@Table(name = "membresias", indexes = {
    @Index(name = "idx_membresia_activa", columnList = "activa"),
    @Index(name = "idx_membresia_codigo", columnList = "codigo")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Membresia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Código único de la membresía (ej: MENSUAL, TRIMESTRAL, ANUAL).
     */
    @Column(length = 50, nullable = false, unique = true)
    private String codigo;

    /**
     * Nombre descriptivo del plan (ej: "Membresía Mensual").
     */
    @Column(length = 100, nullable = false)
    private String nombre;

    /**
     * Descripción detallada de los beneficios del plan.
     */
    @Column(columnDefinition = "TEXT")
    private String descripcion;

    /**
     * Duración del plan en días (30, 90, 180, 365).
     */
    @Column(nullable = false)
    private Integer duracionDias;

    /**
     * Precio del plan en la moneda local.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    /**
     * Precio con descuento (opcional).
     */
    @Column(precision = 10, scale = 2)
    private BigDecimal precioDescuento;

    /**
     * Indica si la membresía está disponible para venta.
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean activa = true;

    /**
     * Color para identificar el plan en el frontend (ej: #FF5733).
     */
    @Column(length = 20)
    private String color;

    /**
     * Orden de visualización (menor número = mayor prioridad).
     */
    @Column
    @Builder.Default
    private Integer orden = 0;

    /**
     * Beneficios adicionales (separados por comas o JSON).
     * Ejemplo: "Acceso 24/7, Clase de spinning gratis, Descuento en proteínas"
     */
    @Column(columnDefinition = "TEXT")
    private String beneficios;

    /**
     * Usuario que creó esta membresía.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creado_por")
    private Usuario creadoPor;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    @Builder.Default
    private Instant fechaCreacion = Instant.now();

    @Column(name = "fecha_modificacion")
    private Instant fechaModificacion;

    // ========== Métodos de conveniencia ==========

    /**
     * Retorna el precio efectivo (con descuento si existe, sino el precio normal).
     */
    @Transient
    public BigDecimal getPrecioEfectivo() {
        return (precioDescuento != null && precioDescuento.compareTo(BigDecimal.ZERO) > 0) 
                ? precioDescuento 
                : precio;
    }

    /**
     * Verifica si tiene descuento activo.
     */
    @Transient
    public boolean tieneDescuento() {
        return precioDescuento != null && precioDescuento.compareTo(precio) < 0;
    }

    /**
     * Calcula el porcentaje de descuento.
     */
    @Transient
    public Integer getPorcentajeDescuento() {
        if (!tieneDescuento()) {
            return 0;
        }
        BigDecimal descuento = precio.subtract(precioDescuento);
        return descuento.multiply(BigDecimal.valueOf(100))
                        .divide(precio, 0, java.math.RoundingMode.HALF_UP)
                        .intValue();
    }

    @PrePersist
    protected void onCreate() {
        if (fechaCreacion == null) {
            fechaCreacion = Instant.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        fechaModificacion = Instant.now();
    }
}
