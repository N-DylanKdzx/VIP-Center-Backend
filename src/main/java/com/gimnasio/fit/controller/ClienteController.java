package com.gimnasio.fit.controller;

import com.gimnasio.fit.dto.ActualizarClienteRequest;
import com.gimnasio.fit.dto.ClienteResponse;
import com.gimnasio.fit.dto.CrearClienteRequest;
import com.gimnasio.fit.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * API REST para gestión de clientes del gimnasio.
 * 
 * Endpoints disponibles:
 * - POST   /api/clientes              → Crear cliente
 * - GET    /api/clientes              → Listar todos
 * - GET    /api/clientes/{id}         → Buscar por ID
 * - PUT    /api/clientes/{id}         → Actualizar cliente
 * - DELETE /api/clientes/{id}         → Eliminar cliente
 * - GET    /api/clientes/buscar       → Buscar por criterios
 * - GET    /api/clientes/telefono/{telefono} → Buscar por teléfono
 * - GET    /api/clientes/qr/{qr}      → Buscar por QR
 * - GET    /api/clientes/filtro/{tipo} → Listar por estado (activos, vencidos, sin-membresia)
 */
@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    /**
     * Crea un nuevo cliente.
     * El usuario autenticado será registrado como quien creó al cliente.
     */
    @PostMapping
    public ResponseEntity<ClienteResponse> crear(
            @Valid @RequestBody CrearClienteRequest request,
            Authentication authentication) {
        
        // Obtener ID del usuario autenticado (quien registra al cliente)
        // Por ahora pasamos null, luego implementaremos la lógica completa
        Integer registradoPorId = null; // TODO: Obtener del usuario autenticado
        
        ClienteResponse response = clienteService.crear(request, registradoPorId);
        return ResponseEntity
                .created(URI.create("/api/clientes/" + response.getId()))
                .body(response);
    }

    /**
     * Lista todos los clientes.
     */
    @GetMapping
    public ResponseEntity<List<ClienteResponse>> listarTodos() {
        List<ClienteResponse> clientes = clienteService.listarTodos();
        if (clientes.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(clientes);
    }

    /**
     * Busca un cliente por ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponse> buscarPorId(@PathVariable Integer id) {
        ClienteResponse response = clienteService.buscarPorId(id);
        return ResponseEntity.ok(response);
    }

    /**
     * Actualiza un cliente existente.
     */
    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponse> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody ActualizarClienteRequest request) {
        ClienteResponse response = clienteService.actualizar(id, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Elimina un cliente.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Busca clientes por nombre o apellido (búsqueda parcial).
     * Ejemplo: /api/clientes/buscar?termino=juan
     */
    @GetMapping("/buscar")
    public ResponseEntity<List<ClienteResponse>> buscarPorNombre(
            @RequestParam String termino) {
        List<ClienteResponse> clientes = clienteService.buscarPorNombreOApellido(termino);
        if (clientes.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(clientes);
    }

    /**
     * Busca un cliente por teléfono.
     */
    @GetMapping("/telefono/{telefono}")
    public ResponseEntity<ClienteResponse> buscarPorTelefono(@PathVariable String telefono) {
        ClienteResponse response = clienteService.buscarPorTelefono(telefono);
        return ResponseEntity.ok(response);
    }

    /**
     * Busca un cliente por código QR.
     */
    @GetMapping("/qr/{qr}")
    public ResponseEntity<ClienteResponse> buscarPorQr(@PathVariable String qr) {
        ClienteResponse response = clienteService.buscarPorQr(qr);
        return ResponseEntity.ok(response);
    }

    /**
     * Lista clientes por estado.
     * Tipos: activos, vencidos, sin-membresia, proximos-vencer
     * 
     * Ejemplos:
     * - GET /api/clientes/filtro/activos
     * - GET /api/clientes/filtro/vencidos
     * - GET /api/clientes/filtro/sin-membresia
     * - GET /api/clientes/filtro/proximos-vencer?dias=7
     */
    @GetMapping("/filtro/{tipo}")
    public ResponseEntity<List<ClienteResponse>> listarPorFiltro(
            @PathVariable String tipo,
            @RequestParam(required = false, defaultValue = "7") int dias) {
        
        List<ClienteResponse> clientes = switch (tipo.toLowerCase()) {
            case "activos" -> clienteService.listarActivos();
            case "vencidos" -> clienteService.listarVencidos();
            case "sin-membresia" -> clienteService.listarSinMembresia();
            case "proximos-vencer" -> clienteService.listarProximosAVencer(dias);
            default -> throw new IllegalArgumentException(
                    "Tipo de filtro inválido. Valores permitidos: activos, vencidos, sin-membresia, proximos-vencer");
        };

        if (clientes.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(clientes);
    }
    /**
     * 🔁 Regenera el código QR de un cliente.
     * Desactiva el anterior y genera uno nuevo activo automáticamente.
     *
     * Ejemplo:
     * PATCH /api/clientes/{id}/regenerar-qr
     */
    @PatchMapping("/{id}/regenerar-qr")
    public ResponseEntity<ClienteResponse> regenerarQr(@PathVariable Integer id) {
        ClienteResponse response = clienteService.regenerarQr(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/metricas/mensuales")
    public ResponseEntity<List<Map<String, Object>>> metricasMensuales() {
        List<Map<String, Object>> resultado = clienteService.obtenerMetricasMensuales();
        return ResponseEntity.ok(resultado);
    }
}
