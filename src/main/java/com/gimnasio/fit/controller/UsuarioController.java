package com.gimnasio.fit.controller;

import com.gimnasio.fit.dto.CrearUsuarioRequest;
import com.gimnasio.fit.dto.UsuarioResponse;
import com.gimnasio.fit.entity.Usuario;
import com.gimnasio.fit.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody CrearUsuarioRequest req){
        Usuario u = new Usuario();
        u.setEmail(req.getEmail());
        u.setPasswordHash(req.getPassword());
        u.setNombre(req.getNombre());
        u.setApellido(req.getApellido());
        u.setTelefono(req.getTelefono());
        Usuario guardado = usuarioService.crear(u);

        UsuarioResponse resp = UsuarioResponse.builder()
                .id(guardado.getId())
                .email(guardado.getEmail())
                .nombreCompleto(guardado.getNombre() + " " + guardado.getApellido())
                .activo(guardado.getActivo())
                .roles(guardado.getUsuarioRoles().stream()
                        .map(ur -> ur.getRol().getNombre())
                        .collect(Collectors.toSet()))
                .build();

        return ResponseEntity.created(URI.create("/api/usuarios/" + guardado.getId())).body(resp);
    }

    @GetMapping
    public ResponseEntity<?> listar(){
        var lista = usuarioService.listar().stream().map(u ->
                UsuarioResponse.builder()
                        .id(u.getId())
                        .email(u.getEmail())
                        .nombreCompleto(u.getNombre() + " " + u.getApellido())
                        .activo(u.getActivo())
                        .roles(u.getUsuarioRoles().stream()
                                .map(ur -> ur.getRol().getNombre()).collect(Collectors.toSet()))
                        .build()
        ).toList();
        if (lista.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(lista);
    }

    @PostMapping("/{usuarioId}/roles/{rolId}")
    public ResponseEntity<?> asignarRol(@PathVariable Integer usuarioId,
                                        @PathVariable Integer rolId,
                                        @RequestParam(name="asignadoPor", required=false) Integer asignadoPor){
        usuarioService.asignarRol(usuarioId, rolId, asignadoPor);
        return ResponseEntity.noContent().build();
    }
}