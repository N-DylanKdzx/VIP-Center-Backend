package com.gimnasio.fit.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter @Setter
@Builder
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;   // "Bearer"
    private Long expiresIn;     // segundos (access)
    private Integer userId;
    private String email;
    private String nombreCompleto;
    private Set<String> roles;
    private Set<String> permisos;
}