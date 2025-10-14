package com.gimnasio.fit.controller;

import com.gimnasio.fit.dto.*;
import com.gimnasio.fit.service.ReportesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ReportesController {

    private final ReportesService reportesService;

    /**
     * GET /api/reportes/ingresos/mensual
     * Reporte de ingresos de un mes específico
     * 
     * @param anio Año (ej: 2025)
     * @param mes Mes (1-12)
     */
    @GetMapping("/ingresos/mensual")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<ReporteIngresosDTO> obtenerReporteIngresosMensual(
            @RequestParam int anio,
            @RequestParam int mes
    ) {
        log.info("📊 GET /api/reportes/ingresos/mensual?anio={}&mes={}", anio, mes);
        
        if (mes < 1 || mes > 12) {
            return ResponseEntity.badRequest().build();
        }
        
        ReporteIngresosDTO reporte = reportesService.obtenerReporteIngresosMensual(anio, mes);
        return ResponseEntity.ok(reporte);
    }

    /**
     * GET /api/reportes/ingresos/anual
     * Reporte de ingresos mes a mes de un año completo
     * 
     * @param anio Año (ej: 2025)
     */
    @GetMapping("/ingresos/anual")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<List<ReporteIngresosDTO>> obtenerReporteIngresosAnual(
            @RequestParam int anio
    ) {
        log.info("📅 GET /api/reportes/ingresos/anual?anio={}", anio);
        
        List<ReporteIngresosDTO> reportes = reportesService.obtenerReporteIngresosAnual(anio);
        return ResponseEntity.ok(reportes);
    }

    /**
     * GET /api/reportes/asistencias/por-cliente
     * Reporte de asistencias agrupadas por cliente
     * 
     * @param inicio Fecha de inicio (formato: YYYY-MM-DD)
     * @param fin Fecha de fin (formato: YYYY-MM-DD)
     */
    @GetMapping("/asistencias/por-cliente")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<List<ReporteAsistenciaClienteDTO>> obtenerReporteAsistenciasPorCliente(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin
    ) {
        log.info("👥 GET /api/reportes/asistencias/por-cliente?inicio={}&fin={}", inicio, fin);
        
        if (fin.isBefore(inicio)) {
            return ResponseEntity.badRequest().build();
        }
        
        List<ReporteAsistenciaClienteDTO> reportes = reportesService.obtenerReporteAsistenciasPorCliente(inicio, fin);
        return ResponseEntity.ok(reportes);
    }

    /**
     * GET /api/reportes/membresias/mas-vendidas
     * Reporte de membresías más vendidas y rentables
     * 
     * @param inicio Fecha de inicio (formato: YYYY-MM-DD)
     * @param fin Fecha de fin (formato: YYYY-MM-DD)
     */
    @GetMapping("/membresias/mas-vendidas")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ReporteMembresiaDTO>> obtenerReporteMembresiasMasVendidas(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin
    ) {
        log.info("🎫 GET /api/reportes/membresias/mas-vendidas?inicio={}&fin={}", inicio, fin);
        
        if (fin.isBefore(inicio)) {
            return ResponseEntity.badRequest().build();
        }
        
        List<ReporteMembresiaDTO> reportes = reportesService.obtenerReporteMembresiasMasVendidas(inicio, fin);
        return ResponseEntity.ok(reportes);
    }

    /**
     * GET /api/reportes/comparativo
     * Reporte comparativo mes actual vs mes anterior
     */
    @GetMapping("/comparativo")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCIONISTA')")
    public ResponseEntity<List<ReporteComparativoDTO>> obtenerReporteComparativo() {
        log.info("📈 GET /api/reportes/comparativo");
        
        List<ReporteComparativoDTO> reportes = reportesService.obtenerReporteComparativo();
        return ResponseEntity.ok(reportes);
    }
}
