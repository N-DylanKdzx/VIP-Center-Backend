package com.gimnasio.fit.serviceImpl;

import com.gimnasio.fit.dto.CrearMembresiaRequest;
import com.gimnasio.fit.dto.MembresiaDTO;
import com.gimnasio.fit.entity.Membresia;
import com.gimnasio.fit.repository.MembresiaRepository;
import com.gimnasio.fit.service.MembresiaService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de membresías.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MembresiaServiceImpl implements MembresiaService {

    private final MembresiaRepository membresiaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<MembresiaDTO> listarActivas() {
        log.info("Listando membresías activas");
        return membresiaRepository.findByActivaTrueOrderByOrdenAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembresiaDTO> listarTodas() {
        log.info("Listando todas las membresías");
        return membresiaRepository.findAllByOrderByOrdenAsc()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MembresiaDTO obtenerPorId(Long id) {
        log.info("Buscando membresía con ID: {}", id);
        Membresia membresia = membresiaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Membresía no encontrada con ID: " + id));
        return toDTO(membresia);
    }

    @Override
    @Transactional(readOnly = true)
    public MembresiaDTO obtenerPorCodigo(String codigo) {
        log.info("Buscando membresía con código: {}", codigo);
        Membresia membresia = membresiaRepository.findByCodigo(codigo)
                .orElseThrow(() -> new EntityNotFoundException("Membresía no encontrada con código: " + codigo));
        return toDTO(membresia);
    }

    @Override
    @Transactional
    public MembresiaDTO crear(CrearMembresiaRequest request) {
        log.info("Creando nueva membresía: {}", request.getCodigo());

        // Validar que no exista código duplicado
        if (membresiaRepository.existsByCodigo(request.getCodigo())) {
            throw new IllegalArgumentException("Ya existe una membresía con el código: " + request.getCodigo());
        }

        // Validar que precio con descuento sea menor al precio normal
        if (request.getPrecioDescuento() != null && 
            request.getPrecioDescuento().compareTo(request.getPrecio()) >= 0) {
            throw new IllegalArgumentException("El precio con descuento debe ser menor al precio normal");
        }

        Membresia membresia = Membresia.builder()
                .codigo(request.getCodigo().toUpperCase())
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .duracionDias(request.getDuracionDias())
                .precio(request.getPrecio())
                .precioDescuento(request.getPrecioDescuento())
                .activa(request.getActiva() != null ? request.getActiva() : true)
                .color(request.getColor())
                .orden(request.getOrden() != null ? request.getOrden() : 0)
                .beneficios(request.getBeneficios())
                .build();

        Membresia guardada = membresiaRepository.save(membresia);
        log.info("✅ Membresía creada exitosamente: {} (ID: {})", guardada.getCodigo(), guardada.getId());
        
        return toDTO(guardada);
    }

    @Override
    @Transactional
    public MembresiaDTO actualizar(Long id, CrearMembresiaRequest request) {
        log.info("Actualizando membresía ID: {}", id);

        Membresia membresia = membresiaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Membresía no encontrada con ID: " + id));

        // Validar código duplicado (excepto si es el mismo)
        if (!membresia.getCodigo().equals(request.getCodigo()) && 
            membresiaRepository.existsByCodigo(request.getCodigo())) {
            throw new IllegalArgumentException("Ya existe una membresía con el código: " + request.getCodigo());
        }

        // Validar precio con descuento
        if (request.getPrecioDescuento() != null && 
            request.getPrecioDescuento().compareTo(request.getPrecio()) >= 0) {
            throw new IllegalArgumentException("El precio con descuento debe ser menor al precio normal");
        }

        membresia.setCodigo(request.getCodigo().toUpperCase());
        membresia.setNombre(request.getNombre());
        membresia.setDescripcion(request.getDescripcion());
        membresia.setDuracionDias(request.getDuracionDias());
        membresia.setPrecio(request.getPrecio());
        membresia.setPrecioDescuento(request.getPrecioDescuento());
        membresia.setActiva(request.getActiva() != null ? request.getActiva() : true);
        membresia.setColor(request.getColor());
        membresia.setOrden(request.getOrden() != null ? request.getOrden() : 0);
        membresia.setBeneficios(request.getBeneficios());

        Membresia actualizada = membresiaRepository.save(membresia);
        log.info("✅ Membresía actualizada: {}", actualizada.getCodigo());
        
        return toDTO(actualizada);
    }

    @Override
    @Transactional
    public MembresiaDTO cambiarEstado(Long id, boolean activa) {
        log.info("Cambiando estado de membresía ID {} a: {}", id, activa ? "ACTIVA" : "INACTIVA");

        Membresia membresia = membresiaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Membresía no encontrada con ID: " + id));

        membresia.setActiva(activa);
        Membresia actualizada = membresiaRepository.save(membresia);
        
        log.info("✅ Estado actualizado para: {}", actualizada.getCodigo());
        return toDTO(actualizada);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        log.info("Eliminando (desactivando) membresía ID: {}", id);

        Membresia membresia = membresiaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Membresía no encontrada con ID: " + id));

        membresia.setActiva(false);
        membresiaRepository.save(membresia);
        
        log.info("✅ Membresía desactivada: {}", membresia.getCodigo());
    }

    // ========== Métodos auxiliares ==========

    private MembresiaDTO toDTO(Membresia membresia) {
        return MembresiaDTO.builder()
                .id(membresia.getId())
                .codigo(membresia.getCodigo())
                .nombre(membresia.getNombre())
                .descripcion(membresia.getDescripcion())
                .duracionDias(membresia.getDuracionDias())
                .precio(membresia.getPrecio())
                .precioDescuento(membresia.getPrecioDescuento())
                .precioEfectivo(membresia.getPrecioEfectivo())
                .activa(membresia.getActiva())
                .color(membresia.getColor())
                .orden(membresia.getOrden())
                .beneficios(membresia.getBeneficios())
                .tieneDescuento(membresia.tieneDescuento())
                .porcentajeDescuento(membresia.getPorcentajeDescuento())
                .build();
    }
}
