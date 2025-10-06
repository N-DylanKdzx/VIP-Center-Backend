package com.gimnasio.fit.service;

import com.gimnasio.fit.dto.ActualizarClienteRequest;
import com.gimnasio.fit.dto.ClienteResponse;
import com.gimnasio.fit.dto.CrearClienteRequest;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ClienteService {
    
    /**
     * Crea un nuevo cliente.
     * Valida que no exista otro con la misma combinación nombre+apellido+telefono.
     * 
     * @param request Datos del cliente a crear
     * @param registradoPorId ID del usuario que registra al cliente
     * @return Cliente creado
     * @throws IllegalArgumentException si ya existe un cliente con esos datos
     */
    ClienteResponse crear(CrearClienteRequest request, Integer registradoPorId);

    /**
     * Actualiza datos de un cliente existente.
     * NO permite modificar: qr_acceso, fecha_vencimiento (manejados por el sistema).
     * 
     * @param id ID del cliente a actualizar
     * @param request Datos a actualizar (solo campos no nulos)
     * @return Cliente actualizado
     * @throws jakarta.persistence.EntityNotFoundException si no existe el cliente
     */
    ClienteResponse actualizar(Integer id, ActualizarClienteRequest request);

    /**
     * Busca un cliente por ID.
     * 
     * @param id ID del cliente
     * @return Cliente encontrado
     * @throws jakarta.persistence.EntityNotFoundException si no existe
     */
    ClienteResponse buscarPorId(Integer id);

    /**
     * Busca un cliente por teléfono.
     */
    ClienteResponse buscarPorTelefono(String telefono);

    /**
     * Busca un cliente por código QR.
     */
    ClienteResponse buscarPorQr(String qrAcceso);

    /**
     * Busca clientes por nombre o apellido (búsqueda parcial).
     */
    List<ClienteResponse> buscarPorNombreOApellido(String termino);

    /**
     * Lista todos los clientes.
     */
    List<ClienteResponse> listarTodos();

    /**
     * Lista clientes con membresía activa.
     */
    List<ClienteResponse> listarActivos();

    /**
     * Lista clientes con membresía vencida.
     */
    List<ClienteResponse> listarVencidos();

    /**
     * Lista clientes sin membresía (nunca han pagado).
     */
    List<ClienteResponse> listarSinMembresia();

    /**
     * Lista clientes que vencen en los próximos N días.
     * Útil para alertas y recordatorios.
     */
    List<ClienteResponse> listarProximosAVencer(int dias);

    /**
     * Elimina un cliente (soft delete recomendado en futuro).
     * Por ahora hace eliminación física.
     */
    void eliminar(Integer id);

    /**
     * Regenera el código QR del cliente (nuevo UUID).
     * El QR anterior se considera inválido y el nuevo se marca como activo.
     */
    ClienteResponse regenerarQr(Integer id);

    List<Map<String, Object>> obtenerMetricasMensuales();

}
