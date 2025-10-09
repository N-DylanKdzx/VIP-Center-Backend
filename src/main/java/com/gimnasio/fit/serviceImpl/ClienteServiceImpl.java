package com.gimnasio.fit.serviceImpl;

import com.gimnasio.fit.dto.ActualizarClienteRequest;
import com.gimnasio.fit.dto.ClienteResponse;
import com.gimnasio.fit.dto.CrearClienteRequest;
import com.gimnasio.fit.entity.Cliente;
import com.gimnasio.fit.entity.Usuario;
import com.gimnasio.fit.repository.ClienteRepository;
import com.gimnasio.fit.repository.UsuarioRepository;
import com.gimnasio.fit.service.ClienteService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    @Override
    @Transactional
    public ClienteResponse crear(CrearClienteRequest request, Integer registradoPorId) {
        // Validar que no exista otro cliente con la misma combinación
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
        cliente.setQrActivo(true); // Por defecto activo
        // qrAcceso y fechaVencimiento quedan NULL hasta el primer pago

        if (registradoPorId != null) {
            usuarioRepository.findById(registradoPorId.longValue()) // ✅ Convertir Integer a Long
                    .ifPresent(cliente::setRegistradoPor);
        }

        Cliente guardado = clienteRepository.save(cliente);
        return mapearAResponse(guardado);
    }

    @Override
    @Transactional
    public ClienteResponse actualizar(Integer id, ActualizarClienteRequest request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + id));

        // Actualizar solo campos no nulos
        if (request.getNombre() != null) {
            cliente.setNombre(request.getNombre());
        }
        if (request.getApellido() != null) {
            cliente.setApellido(request.getApellido());
        }
        if (request.getTelefono() != null) {
            // Validar que no exista otro cliente con la nueva combinación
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
        if (request.getEmail() != null) {
            cliente.setEmail(request.getEmail());
        }
        if (request.getDni() != null) {
            cliente.setDni(request.getDni());
        }
        if (request.getNotas() != null) {
            cliente.setNotas(request.getNotas());
        }

        Cliente actualizado = clienteRepository.save(cliente);
        return mapearAResponse(actualizado);
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse buscarPorId(Integer id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con ID: " + id));
        return mapearAResponse(cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse buscarPorTelefono(String telefono) {
        Cliente cliente = clienteRepository.findByTelefono(telefono)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con teléfono: " + telefono));
        return mapearAResponse(cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponse buscarPorQr(String qrAcceso) {
        Cliente cliente = clienteRepository.findByQrAcceso(qrAcceso)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con QR: " + qrAcceso));
        return mapearAResponse(cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponse> buscarPorNombreOApellido(String termino) {
        return clienteRepository.buscarPorNombreOApellido(termino).stream()
                .map(this::mapearAResponse)
                .collect(Collectors.toList());
    }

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

    @Override
    @Transactional
    public void eliminar(Integer id) {
        if (!clienteRepository.existsById(id)) {
            throw new EntityNotFoundException("Cliente no encontrado con ID: " + id);
        }
        clienteRepository.deleteById(id);
    }

    // ====================================
    // Método auxiliar de mapeo
    // ====================================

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
