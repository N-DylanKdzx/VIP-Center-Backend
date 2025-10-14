package com.gimnasio.fit.service;

import com.gimnasio.fit.dto.*;
import com.gimnasio.fit.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportesService {

    private final PagoRepository pagoRepository;
    private final AsistenciaRepository asistenciaRepository;
    private final ClienteRepository clienteRepository;
    private final MembresiaRepository membresiaRepository;

    /**
     * 📊 REPORTE DE INGRESOS MENSUAL
     * Genera reporte detallado de ingresos de un mes específico
     */
    @Transactional(readOnly = true)
    public ReporteIngresosDTO obtenerReporteIngresosMensual(int anio, int mes) {
        try {
            log.info("📊 Generando reporte de ingresos para {}/{}", mes, anio);

            YearMonth yearMonth = YearMonth.of(anio, mes);
            LocalDate inicio = yearMonth.atDay(1);
            LocalDate fin = yearMonth.atEndOfMonth();
            
            Instant inicioInstant = toInstant(inicio.atStartOfDay());
            Instant finInstant = toInstant(fin.atTime(23, 59, 59));

            // Consultas a BD
            Double totalIngresos = pagoRepository.sumMontoByFechaBetween(inicioInstant, finInstant);
            Integer cantidadPagos = pagoRepository.countByFechaRegistroBetween(inicioInstant, finInstant);
            
            Double ingresosAprobados = pagoRepository.sumMontoByEstadoAndFechaBetween("approved", inicioInstant, finInstant);
            Double ingresosPendientes = pagoRepository.sumMontoByEstadoAndFechaBetween("pending", inicioInstant, finInstant);
            Double ingresosRechazados = pagoRepository.sumMontoByEstadoAndFechaBetween("rejected", inicioInstant, finInstant);

            // Validaciones
            if (totalIngresos == null) totalIngresos = 0.0;
            if (cantidadPagos == null) cantidadPagos = 0;
            if (ingresosAprobados == null) ingresosAprobados = 0.0;
            if (ingresosPendientes == null) ingresosPendientes = 0.0;
            if (ingresosRechazados == null) ingresosRechazados = 0.0;

            Double promedioTicket = cantidadPagos > 0 ? totalIngresos / cantidadPagos : 0.0;
            
            String nombreMes = yearMonth.getMonth().getDisplayName(TextStyle.FULL, new Locale("es", "ES"));
            String periodo = nombreMes.substring(0, 1).toUpperCase() + nombreMes.substring(1) + " " + anio;

            return new ReporteIngresosDTO(
                periodo,
                totalIngresos,
                cantidadPagos,
                promedioTicket,
                ingresosAprobados,
                ingresosPendientes,
                ingresosRechazados,
                inicio,
                fin
            );

        } catch (Exception e) {
            log.error("❌ Error al generar reporte de ingresos: {}", e.getMessage(), e);
            return new ReporteIngresosDTO("Error", 0.0, 0, 0.0, 0.0, 0.0, 0.0, LocalDate.now(), LocalDate.now());
        }
    }

    /**
     * 📅 REPORTE DE INGRESOS ANUAL
     * Genera reporte de ingresos mes a mes de un año
     */
    @Transactional(readOnly = true)
    public List<ReporteIngresosDTO> obtenerReporteIngresosAnual(int anio) {
        List<ReporteIngresosDTO> reportes = new ArrayList<>();
        
        for (int mes = 1; mes <= 12; mes++) {
            reportes.add(obtenerReporteIngresosMensual(anio, mes));
        }
        
        return reportes;
    }

    /**
     * 👥 REPORTE DE ASISTENCIAS POR CLIENTE
     * Analiza asistencias de cada cliente en un período
     */
    @Transactional(readOnly = true)
    public List<ReporteAsistenciaClienteDTO> obtenerReporteAsistenciasPorCliente(LocalDate inicio, LocalDate fin) {
        try {
            log.info("👥 Generando reporte de asistencias por cliente desde {} hasta {}", inicio, fin);

            LocalDateTime inicioDateTime = inicio.atStartOfDay();
            LocalDateTime finDateTime = fin.atTime(23, 59, 59);

            List<Object[]> resultados = asistenciaRepository.obtenerAsistenciasPorCliente(inicioDateTime, finDateTime);
            List<ReporteAsistenciaClienteDTO> reportes = new ArrayList<>();

            for (Object[] fila : resultados) {
                Integer clienteId = (Integer) fila[0];
                String nombre = (String) fila[1];
                String apellido = (String) fila[2];
                String nombreCompleto = nombre + " " + apellido;
                String email = (String) fila[3];
                String telefono = (String) fila[4];
                Long totalAsistencias = (Long) fila[5];
                LocalDateTime primeraAsistencia = (LocalDateTime) fila[6];
                LocalDateTime ultimaAsistencia = (LocalDateTime) fila[7];
                String estadoMembresia = (String) fila[8];
                LocalDate fechaVencimiento = (LocalDate) fila[9];

                // Calcular promedio de asistencias por mes
                long diasEnPeriodo = ChronoUnit.DAYS.between(inicio, fin);
                double mesesEnPeriodo = diasEnPeriodo / 30.0;
                Double promedioMes = mesesEnPeriodo > 0 ? totalAsistencias / mesesEnPeriodo : 0.0;

                reportes.add(new ReporteAsistenciaClienteDTO(
                    clienteId,
                    nombreCompleto,
                    email,
                    telefono,
                    totalAsistencias.intValue(),
                    primeraAsistencia.toLocalDate(),
                    ultimaAsistencia.toLocalDate(),
                    Math.round(promedioMes * 100.0) / 100.0,
                    estadoMembresia,
                    fechaVencimiento
                ));
            }

            // Ordenar por total de asistencias descendente
            reportes.sort((a, b) -> b.getTotalAsistencias().compareTo(a.getTotalAsistencias()));

            log.info("✅ Reporte generado con {} clientes", reportes.size());
            return reportes;

        } catch (Exception e) {
            log.error("❌ Error al generar reporte de asistencias: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    /**
     * 🎫 REPORTE DE MEMBRESÍAS MÁS VENDIDAS
     * Analiza rendimiento de cada tipo de membresía
     */
    @Transactional(readOnly = true)
    public List<ReporteMembresiaDTO> obtenerReporteMembresiasMasVendidas(LocalDate inicio, LocalDate fin) {
        try {
            log.info("🎫 Generando reporte de membresías desde {} hasta {}", inicio, fin);

            // Convertir LocalDate a Instant
            Instant inicioInstant = inicio.atStartOfDay(ZoneId.systemDefault()).toInstant();
            Instant finInstant = fin.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant();
            
            List<Object[]> resultados = membresiaRepository.obtenerReporteMembresiasPorVentas(inicioInstant, finInstant);
            List<ReporteMembresiaDTO> reportes = new ArrayList<>();

            for (Object[] fila : resultados) {
                Long membresiaId = (Long) fila[0];
                String nombreMembresia = (String) fila[1];
                Double precioBase = fila[2] != null ? ((Number) fila[2]).doubleValue() : 0.0;
                Integer duracionDias = (Integer) fila[3];
                Long cantidadVentas = (Long) fila[4];
                Double totalIngresos = fila[5] != null ? ((Number) fila[5]).doubleValue() : 0.0;
                Long clientesActivos = (Long) fila[6];
                Long clientesVencidos = (Long) fila[7];

                // Calcular métricas
                long diasEnPeriodo = ChronoUnit.DAYS.between(inicio, fin);
                double mesesEnPeriodo = diasEnPeriodo / 30.0;
                Double promedioMensual = mesesEnPeriodo > 0 ? totalIngresos / mesesEnPeriodo : 0.0;

                Double tasaRetencion = 0.0;
                if (cantidadVentas > 0) {
                    tasaRetencion = (clientesActivos.doubleValue() / cantidadVentas.doubleValue()) * 100;
                }

                reportes.add(new ReporteMembresiaDTO(
                    membresiaId,
                    nombreMembresia,
                    precioBase,
                    duracionDias,
                    cantidadVentas.intValue(),
                    totalIngresos,
                    Math.round(promedioMensual * 100.0) / 100.0,
                    clientesActivos.intValue(),
                    clientesVencidos.intValue(),
                    Math.round(tasaRetencion * 100.0) / 100.0
                ));
            }

            // Ordenar por total ingresos descendente
            reportes.sort((a, b) -> b.getTotalIngresos().compareTo(a.getTotalIngresos()));

            log.info("✅ Reporte generado con {} membresías", reportes.size());
            return reportes;

        } catch (Exception e) {
            log.error("❌ Error al generar reporte de membresías: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    /**
     * 📈 REPORTE COMPARATIVO
     * Compara métricas del mes actual vs mes anterior
     */
    @Transactional(readOnly = true)
    public List<ReporteComparativoDTO> obtenerReporteComparativo() {
        try {
            log.info("📈 Generando reporte comparativo");

            LocalDate hoy = LocalDate.now();
            YearMonth mesActual = YearMonth.from(hoy);
            YearMonth mesAnterior = mesActual.minusMonths(1);

            List<ReporteComparativoDTO> reportes = new ArrayList<>();

            // 1. Comparar Ingresos
            ReporteIngresosDTO ingresosActuales = obtenerReporteIngresosMensual(mesActual.getYear(), mesActual.getMonthValue());
            ReporteIngresosDTO ingresosAnteriores = obtenerReporteIngresosMensual(mesAnterior.getYear(), mesAnterior.getMonthValue());
            
            reportes.add(crearComparativo(
                "Ingresos Totales",
                ingresosActuales.getTotalIngresos(),
                ingresosAnteriores.getTotalIngresos(),
                ingresosActuales.getPeriodo()
            ));

            reportes.add(crearComparativo(
                "Cantidad de Pagos",
                ingresosActuales.getCantidadPagos().doubleValue(),
                ingresosAnteriores.getCantidadPagos().doubleValue(),
                ingresosActuales.getPeriodo()
            ));

            // 2. Comparar Asistencias
            Instant inicioActual = toInstant(mesActual.atDay(1).atStartOfDay());
            Instant finActual = toInstant(mesActual.atEndOfMonth().atTime(23, 59, 59));
            Instant inicioAnterior = toInstant(mesAnterior.atDay(1).atStartOfDay());
            Instant finAnterior = toInstant(mesAnterior.atEndOfMonth().atTime(23, 59, 59));

            Integer asistenciasActuales = asistenciaRepository.countByFechaHoraBetween(
                toLocalDateTime(inicioActual), 
                toLocalDateTime(finActual)
            );
            Integer asistenciasAnteriores = asistenciaRepository.countByFechaHoraBetween(
                toLocalDateTime(inicioAnterior), 
                toLocalDateTime(finAnterior)
            );

            if (asistenciasActuales == null) asistenciasActuales = 0;
            if (asistenciasAnteriores == null) asistenciasAnteriores = 0;

            reportes.add(crearComparativo(
                "Total de Asistencias",
                asistenciasActuales.doubleValue(),
                asistenciasAnteriores.doubleValue(),
                ingresosActuales.getPeriodo()
            ));

            // 3. Comparar Clientes Activos
            Integer clientesActuales = clienteRepository.countClientesActivos(mesActual.atEndOfMonth());
            Integer clientesAnteriores = clienteRepository.countClientesActivos(mesAnterior.atEndOfMonth());

            if (clientesActuales == null) clientesActuales = 0;
            if (clientesAnteriores == null) clientesAnteriores = 0;

            reportes.add(crearComparativo(
                "Clientes Activos",
                clientesActuales.doubleValue(),
                clientesAnteriores.doubleValue(),
                ingresosActuales.getPeriodo()
            ));

            log.info("✅ Reporte comparativo generado con {} métricas", reportes.size());
            return reportes;

        } catch (Exception e) {
            log.error("❌ Error al generar reporte comparativo: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    // ========== MÉTODOS HELPER ==========

    private ReporteComparativoDTO crearComparativo(String metrica, Double valorActual, Double valorAnterior, String periodo) {
        Double diferencia = valorActual - valorAnterior;
        Double porcentajeCambio = valorAnterior > 0 ? (diferencia / valorAnterior) * 100 : 0.0;
        
        String tendencia;
        if (porcentajeCambio > 5) tendencia = "subida";
        else if (porcentajeCambio < -5) tendencia = "bajada";
        else tendencia = "estable";

        return new ReporteComparativoDTO(
            metrica,
            Math.round(valorActual * 100.0) / 100.0,
            Math.round(valorAnterior * 100.0) / 100.0,
            Math.round(diferencia * 100.0) / 100.0,
            Math.round(porcentajeCambio * 100.0) / 100.0,
            tendencia,
            periodo
        );
    }

    private Instant toInstant(LocalDateTime ldt) {
        return ldt.atZone(ZoneId.systemDefault()).toInstant();
    }

    private LocalDateTime toLocalDateTime(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}
