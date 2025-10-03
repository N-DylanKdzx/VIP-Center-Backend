package com.gimnasio.fit.controller;

import com.gimnasio.fit.entity.Rol;
import com.gimnasio.fit.service.RolService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RolController {

    private final RolService rolService;

    @PostMapping
    public ResponseEntity<Rol> crear(@RequestParam @NotBlank String nombre,
                                     @RequestParam(required=false) String descripcion){
        Rol r = new Rol();
        r.setNombre(nombre);
        r.setDescripcion(descripcion);
        Rol guardado = rolService.crear(r);
        return ResponseEntity.created(URI.create("/api/roles/"+guardado.getId())).body(guardado);
    }

    @GetMapping
    public ResponseEntity<?> listar(){
        var roles = rolService.listar();
        if (roles.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(roles);
    }
}