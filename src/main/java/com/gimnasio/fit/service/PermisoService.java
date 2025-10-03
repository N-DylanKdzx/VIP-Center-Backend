package com.gimnasio.fit.service;

import com.gimnasio.fit.entity.Permiso;

import java.util.List;

public interface PermisoService {
    Permiso crear(Permiso p);
    List<Permiso> listar();
}