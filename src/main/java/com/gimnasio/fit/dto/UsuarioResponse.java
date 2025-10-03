package com.gimnasio.fit.dto;

import lombok.*;

import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class UsuarioResponse {
    private Integer id;
    private String email;
    private String nombreCompleto;
    private Boolean activo;
    private Set<String> roles;
}