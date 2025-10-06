package com.gimnasio.fit.serviceImpl;

import com.gimnasio.fit.dto.ActualizarClienteRequest;
import com.gimnasio.fit.dto.ClienteResponse;
import com.gimnasio.fit.dto.CrearClienteRequest;
import com.gimnasio.fit.entity.Cliente;
import com.gimnasio.fit.repository.ClienteRepository;
import com.gimnasio.fit.repository.UsuarioRepository;
import com.gimnasio.fit.service.ClienteService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    // ============================================================
    // CREAR CLIENTE (con QR automático)
    // ============================================================
    @Override
    @Transactional
    public ClienteResponse crear(CrearClienteRequest request, Integer registradoPorId) {
        // Validar duplicado por nombre+apellido+teléfono
        if (clienteRepository.existsByNombreAndApellidoAndTelefono(
                request.getNombre(),
                request.getApellido(),
                request.getTelefono())) {
            throw new IllegalArgumentException(
                    String.format("Ya existe un cliente con nombre '%s %s' y teléfono '%s'",
                            request.getNombre(), request.getApellido(), request.getTelefono()));
        }

        Cliente cliente = new Cliente();
        cliente.setNombre(request.getNombre());
        cliente.setApellido(request.getApellido());
        cliente.setTelefono(request.getTelefono());
        cliente.setEmail(request.getEmail());
        cliente.setDni(request.getDni());
        cliente.setNotas(request.getNotas());

        // 🔹 Generar QR único automáticamente
        String qrAcceso = UUID.randomUUID().toString();
        cliente.setQrAcceso(qrAcceso);
        cliente.setQrActivo(true); // activo por defecto
        cliente.setFechaVencimiento(null); // sin membresía aún

        // 🔹 Registrar usuario creador si existe
        if (registradoPorId != null) {
            usuarioRepository.findById(registradoPorId)
                    .ifPresent(cliente::setRegistradoPor);
        }

        Cliente guardado = clienteRepository.save(cliente);
        return mapearAResponse(guardado);
    }

    // ============================================================
    // ACTUALIZAR CLIENTE
    // ============================================================
    @Override
    @Transactional
    public ClienteResponse actualizar(Integer id, ActualizarClienteRequest request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + id));

        if (request.getNombre() != null) cliente.setNombre(request.getNombre());
        if (request.getApellido() != null) cliente.setApellido(request.getApellido());
        if (request.getTelefono() != null) {
            if (!request.getTelefono().equals(cliente.getTelefono())) {
                if (clienteRepository.existsByNombreAndApellidoAndTelefono(
                        cliente.getNombre(),
                        cliente.getApellido(),
                        request.getTelefono())) {
                    throw new IllegalArgumentException(
                            "Ya existe otro cliente con esa combinación de nombre y teléfono");
                }
            }
            cliente.setTelefono(request.getTelefono());
        }
        if (request.getEmail() != null) cliente.setEmail(request.getEmail());
        if (request.getDni() != null) cliente.setDni(request.getDni());
        if (request.getNotas() != null) cliente.setNotas(request.getNotas());

        Cliente actualizado = clienteRepository.save(cliente);
        return mapearAResponse(actualizado);
    }

    // ============================================================
    // OBTENER CLIENTE POR ID
    // ============================================================
    @Override
    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Integer id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + id));
        return mapearAResponse(cliente);
    }

    // ============================================================
    // BUSCAR POR TELÉFONO
    // ============================================================
    @Override
    @Transactional(readOnly = true)
    public ClienteResponse buscarPorTelefono(String telefono) {
        Cliente cliente = clienteRepository.findByTelefono(telefono)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con teléfono: " + telefono));
        return mapearAResponse(cliente);
    }

    // ============================================================
    // BUSCAR POR QR
    // ============================================================
    @Override
    @Transactional(readOnly = true)
    public ClienteResponse buscarPorQr(String qrAcceso) {
        Cliente cliente = clienteRepository.findByQrAcceso(qrAcceso)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con QR: " + qrAcceso));
        return mapearAResponse(cliente);
    }

    // ============================================================
    // BUSCAR POR NOMBRE O APELLIDO
    // ============================================================
    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> buscarPorNombreOApellido(String termino) {
        return clienteRepository.buscarPorNombreOApellido(termino).stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    // ============================================================
    // LISTADOS
    // ============================================================
    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listarTodos() {
        return clienteRepository.findAllWithRegistrador().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listarActivos() {
        LocalDate hoy = LocalDate.now();
        return clienteRepository.listarActivos(hoy).stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listarVencidos() {
        LocalDate hoy = LocalDate.now();
        return clienteRepository.listarVencidos(hoy).stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listarSinMembresia() {
        return clienteRepository.listarSinMembresia().stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> listarProximosAVencer(int dias) {
        LocalDate hoy = LocalDate.now();
        LocalDate fechaLimite = hoy.plusDays(dias);
        return clienteRepository.listarProximosAVencer(hoy, fechaLimite).stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

    // ============================================================
    // ELIMINAR CLIENTE
    // ============================================================
    @Override
    @Transactional
    public void eliminar(Integer id) {
        if (!clienteRepository.existsById(id)) {
            throw new EntityNotFoundException("Cliente no encontrado con ID: " + id);
        }
        clienteRepository.deleteById(id);
    }

    // ============================================================
    // (Opcional) REGENERAR QR
    // ============================================================
    @Transactional
    public ClienteResponse regenerarQr(Integer id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + id));
        cliente.setQrActivo(false); // desactiva el anterior por seguridad
        cliente.setQrAcceso(UUID.randomUUID().toString());
        cliente.setQrActivo(true);
        Cliente actualizado = clienteRepository.save(cliente);
        return mapearAResponse(actualizado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> obtenerMetricasMensuales() {
        List<Map<String, Object>> resultado = new ArrayList<>();

        // Inicializar meses 1-12
        String[] nombresMeses = {
                "Ene", "Feb", "Mar", "Abr", "May", "Jun",
                "Jul", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
        };

        // Cargar clientes del año actual
        LocalDate inicio = LocalDate.of(LocalDate.now().getYear(), 1, 1);
        LocalDate fin = LocalDate.of(LocalDate.now().getYear(), 12, 31);
        List<Cliente> clientes = clienteRepository.findByFechaRegistroBetween(inicio.atStartOfDay(), fin.atTime(23, 59));

        ZoneId zona = ZoneId.systemDefault(); // o ZoneId.of("America/Lima")

        Map<Integer, Long> conteo = clientes.stream()
                .collect(Collectors.groupingBy(
                        c -> LocalDateTime.ofInstant(c.getFechaRegistro(), zona).getMonthValue(),
                        Collectors.counting()
                ));


        // Mapear a respuesta con nombres
        for (int i = 1; i <= 12; i++) {
            Map<String, Object> fila = new HashMap<>();
            fila.put("mes", nombresMeses[i - 1]);
            fila.put("total", conteo.getOrDefault(i, 0L));
            resultado.add(fila);
        }

        return resultado;
    }


    // ============================================================
    // MAPEO ENTITY → DTO
    // ============================================================
    private ClienteResponse mapearAResponse(Cliente cliente) {
        ClienteResponse.ClienteResponseBuilder builder = ClienteResponse.builder()
                .id(cliente.getId())
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellido())
                .nombreCompleto(cliente.getNombreCompleto())
                .telefono(cliente.getTelefono())
                .email(cliente.getEmail())
                .dni(cliente.getDni())
                .estado(cliente.getEstado())
                .fechaVencimiento(cliente.getFechaVencimiento())
                .qrActivo(cliente.getQrActivo())
                .qrAcceso(cliente.getQrAcceso())
                .fechaRegistro(cliente.getFechaRegistro())
                .notas(cliente.getNotas());

        if (cliente.getRegistradoPor() != null) {
            builder.registradoPor(cliente.getRegistradoPor().getNombre() + " " +
                    cliente.getRegistradoPor().getApellido());
        }

        return builder.build();
    }
}
