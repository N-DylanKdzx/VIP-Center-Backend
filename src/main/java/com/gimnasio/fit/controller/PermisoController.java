package com.gimnasio.fit.controller;

import com.gimnasio.fit.entity.Permiso;
import com.gimnasio.fit.service.PermisoService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/permisos")
@RequiredArgsConstructor
public class PermisoController {

    private final PermisoService permisoService;

    @PostMapping
    public ResponseEntity<Permiso> crear(@RequestParam @NotBlank String modulo,
                                         @RequestParam @NotBlank String accion,
                                         @RequestParam(required=false) String descripcion){
        Permiso p = new Permiso();
        p.setModulo(modulo);
        p.setAccion(accion);
        p.setDescripcion(descripcion);
        Permiso guardado = permisoService.crear(p);
        return ResponseEntity.created(URI.create("/api/permisos/"+guardado.getId())).body(guardado);
    }

    @GetMapping
    public ResponseEntity<?> listar(){
        var lista = permisoService.listar();
        if (lista.isEmpty()) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(lista);
    }
}