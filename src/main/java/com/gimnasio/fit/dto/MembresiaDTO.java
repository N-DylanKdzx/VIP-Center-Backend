package com.gimnasio.fit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO para mostrar información de una membresía.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MembresiaDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private Integer duracionDias;
    private BigDecimal precio;
    private BigDecimal precioDescuento;
    private BigDecimal precioEfectivo;
    private Boolean activa;
    private String color;
    private Integer orden;
    private String beneficios;
    private Boolean tieneDescuento;
    private Integer porcentajeDescuento;
}
