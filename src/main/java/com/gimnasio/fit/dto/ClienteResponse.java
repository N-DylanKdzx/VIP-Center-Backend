package com.gimnasio.fit.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/**
 * DTO de respuesta con información completa del cliente.
 * 
 * Incluye:
 * - Datos personales
 * - Estado de membresía (calculado)
 * - Información de QR
 * - Auditoría
 */
@Getter
@Setter
@Builder
public class ClienteResponse {

    private Integer id;
    private String nombre;
    private String apellido;
    private String nombreCompleto;
    private String telefono;
    private String email;
    private String dni;
    
    // Estado de membresía
    private String estado; // "activo", "vencido", "sin_membresia", "qr_deshabilitado"
    private LocalDate fechaVencimiento;
    private Boolean qrActivo;
    private String qrAcceso; // Solo incluir si tiene QR generado
    
    // Auditoría
    private String registradoPor; // Nombre del usuario que lo registró
    private Instant fechaRegistro;
    private String notas;
}
