package com.gimnasio.fit.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length=100, nullable=false, unique=true)
    private String email;

    @Column(name="password_hash", nullable=false, length=255)
    private String passwordHash;

    @Column(nullable=false, length=100)
    private String nombre;

    @Column(nullable=false, length=100)
    private String apellido;

    @Column(length=20)
    private String telefono;

    @Column(nullable=false)
    private Boolean activo = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="creado_por")
    private Usuario creadoPor;

    @Column(name="fecha_creacion", insertable=false, updatable=false)
    private Instant fechaCreacion;

    @Column(name="ultimo_acceso")
    private Instant ultimoAcceso;

    // Conveniencia: roles (a través de usuario_roles)
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UsuarioRol> usuarioRoles = new HashSet<>();
}