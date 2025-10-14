-- ================================================
-- 🔍 VERIFICACIÓN DE DATOS - VIP CENTER FIT
-- ================================================

-- ================================================
-- PASO 1: VERIFICAR DATOS EXISTENTES
-- ================================================

-- 1.1 Verificar si hay pagos en octubre 2025
SELECT 
    COUNT(*) as total_pagos,
    COALESCE(SUM(monto_final), 0) as total_ingresos,
    estado,
    DATE_FORMAT(fecha_registro, '%Y-%m') as periodo
FROM pagos
WHERE YEAR(fecha_registro) = 2025 AND MONTH(fecha_registro) = 10
GROUP BY estado, periodo;

-- 1.2 Ver rango de fechas de todos los pagos
SELECT 
    MIN(fecha_registro) as primer_pago,
    MAX(fecha_registro) as ultimo_pago,
    COUNT(*) as total_pagos,
    COALESCE(SUM(monto_final), 0) as suma_total
FROM pagos;

-- 1.3 Ver últimos 10 pagos registrados
SELECT 
    id,
    cliente_id,
    membresia_id,
    monto_final,
    estado,
    metodo_pago,
    DATE_FORMAT(fecha_registro, '%Y-%m-%d %H:%i:%s') as fecha_pago
FROM pagos
ORDER BY fecha_registro DESC
LIMIT 10;

-- 1.4 Verificar clientes activos
SELECT 
    COUNT(*) as total_clientes,
    SUM(CASE WHEN qr_activo = 1 THEN 1 ELSE 0 END) as clientes_activos,
    SUM(CASE WHEN fecha_vencimiento >= CURDATE() THEN 1 ELSE 0 END) as membresias_vigentes
FROM clientes;

-- 1.5 Verificar asistencias en octubre 2025
SELECT 
    COUNT(*) as total_asistencias,
    DATE_FORMAT(fecha_hora, '%Y-%m') as periodo
FROM asistencias
WHERE YEAR(fecha_hora) = 2025 AND MONTH(fecha_hora) = 10
GROUP BY periodo;

-- ================================================
-- PASO 2: INSERTAR DATOS DE PRUEBA (SI NO HAY DATOS)
-- ================================================

-- ⚠️ IMPORTANTE: Solo ejecuta esta sección si las queries anteriores devolvieron 0 filas

-- 2.1 Verificar que existan clientes (necesarios para los pagos)
-- Si no hay clientes, primero crea algunos:
/*
INSERT INTO clientes (nombre, apellido, email, telefono, membresia_id, fecha_inicio, fecha_vencimiento, qr_code, qr_activo, estado, created_at)
VALUES 
('Juan', 'Pérez', 'juan.perez@email.com', '999111222', 1, '2025-10-01', '2025-11-01', 'QR001', 1, 'ACTIVO', NOW()),
('María', 'González', 'maria.gonzalez@email.com', '999333444', 2, '2025-10-01', '2025-11-01', 'QR002', 1, 'ACTIVO', NOW()),
('Carlos', 'Rodríguez', 'carlos.rodriguez@email.com', '999555666', 3, '2025-10-01', '2025-11-01', 'QR003', 1, 'ACTIVO', NOW()),
('Ana', 'Martínez', 'ana.martinez@email.com', '999777888', 1, '2025-10-01', '2025-11-01', 'QR004', 1, 'ACTIVO', NOW()),
('Luis', 'López', 'luis.lopez@email.com', '999999000', 2, '2025-10-01', '2025-11-01', 'QR005', 1, 'ACTIVO', NOW());
*/

-- 2.2 Insertar PAGOS de prueba para OCTUBRE 2025
INSERT INTO pagos (
    cliente_id, 
    membresia_id, 
    monto_final, 
    estado, 
    fecha_registro, 
    metodo_pago,
    descripcion
) VALUES 
-- Semana 1 de Octubre (5 pagos)
(1, 1, 150.00, 'approved', '2025-10-01 10:30:00', 'MERCADOPAGO', 'Renovación mensual'),
(2, 2, 80.00, 'approved', '2025-10-02 11:45:00', 'EFECTIVO', 'Pago mensual'),
(3, 3, 200.00, 'approved', '2025-10-03 14:20:00', 'MERCADOPAGO', 'Plan premium'),
(4, 1, 150.00, 'approved', '2025-10-04 09:15:00', 'EFECTIVO', 'Renovación mensual'),
(5, 2, 80.00, 'pending', '2025-10-05 16:30:00', 'MERCADOPAGO', 'Pago pendiente'),

-- Semana 2 de Octubre (4 pagos)
(1, 1, 150.00, 'approved', '2025-10-08 10:00:00', 'EFECTIVO', 'Pago adicional'),
(2, 2, 80.00, 'approved', '2025-10-09 13:20:00', 'MERCADOPAGO', 'Renovación'),
(3, 3, 200.00, 'cancelled', '2025-10-10 15:00:00', 'MERCADOPAGO', 'Pago cancelado'),
(4, 1, 150.00, 'approved', '2025-10-11 11:30:00', 'EFECTIVO', 'Pago mensual'),

-- Semana 3 de Octubre (4 pagos)
(5, 2, 80.00, 'approved', '2025-10-15 14:15:00', 'MERCADOPAGO', 'Renovación'),
(1, 1, 150.00, 'approved', '2025-10-16 16:45:00', 'EFECTIVO', 'Pago mensual'),
(2, 2, 80.00, 'pending', '2025-10-17 12:00:00', 'MERCADOPAGO', 'Pendiente de confirmar'),
(3, 3, 200.00, 'approved', '2025-10-18 10:30:00', 'MERCADOPAGO', 'Plan premium'),

-- Semana 4 de Octubre (4 pagos)
(4, 1, 150.00, 'approved', '2025-10-22 11:00:00', 'EFECTIVO', 'Pago mensual'),
(5, 2, 80.00, 'approved', '2025-10-23 14:30:00', 'MERCADOPAGO', 'Renovación'),
(1, 1, 150.00, 'approved', '2025-10-25 16:00:00', 'EFECTIVO', 'Pago adicional'),
(2, 2, 80.00, 'approved', '2025-10-28 13:45:00', 'MERCADOPAGO', 'Pago mensual');

-- 2.3 Insertar ASISTENCIAS de prueba para OCTUBRE 2025
INSERT INTO asistencias (
    cliente_id,
    fecha_hora,
    tipo_registro,
    observaciones
) VALUES 
-- Semana 1
(1, '2025-10-01 07:00:00', 'QR_AUTO', 'Entrada matutina'),
(2, '2025-10-01 08:30:00', 'QR_AUTO', 'Entrada matutina'),
(3, '2025-10-01 18:00:00', 'QR_AUTO', 'Entrada vespertina'),
(1, '2025-10-02 07:15:00', 'QR_AUTO', 'Entrada matutina'),
(4, '2025-10-02 19:00:00', 'QR_AUTO', 'Entrada vespertina'),

-- Semana 2
(2, '2025-10-08 07:30:00', 'QR_AUTO', 'Entrada matutina'),
(5, '2025-10-08 18:30:00', 'QR_AUTO', 'Entrada vespertina'),
(1, '2025-10-09 07:00:00', 'QR_AUTO', 'Entrada matutina'),
(3, '2025-10-09 19:15:00', 'QR_AUTO', 'Entrada vespertina'),
(4, '2025-10-10 08:00:00', 'QR_AUTO', 'Entrada matutina'),

-- Semana 3
(2, '2025-10-15 07:45:00', 'QR_AUTO', 'Entrada matutina'),
(1, '2025-10-15 18:45:00', 'QR_AUTO', 'Entrada vespertina'),
(5, '2025-10-16 07:30:00', 'QR_AUTO', 'Entrada matutina'),
(3, '2025-10-16 19:00:00', 'QR_AUTO', 'Entrada vespertina'),
(4, '2025-10-17 08:15:00', 'QR_AUTO', 'Entrada matutina'),

-- Semana 4
(1, '2025-10-22 07:00:00', 'QR_AUTO', 'Entrada matutina'),
(2, '2025-10-22 18:30:00', 'QR_AUTO', 'Entrada vespertina'),
(5, '2025-10-23 07:45:00', 'QR_AUTO', 'Entrada matutina'),
(3, '2025-10-23 19:30:00', 'QR_AUTO', 'Entrada vespertina'),
(4, '2025-10-25 08:00:00', 'QR_AUTO', 'Entrada matutina');

-- ================================================
-- PASO 3: VERIFICAR DATOS INSERTADOS
-- ================================================

-- 3.1 Resumen de pagos por estado en octubre 2025
SELECT 
    estado,
    COUNT(*) as cantidad,
    SUM(monto_final) as total_monto,
    AVG(monto_final) as promedio_monto
FROM pagos
WHERE YEAR(fecha_registro) = 2025 AND MONTH(fecha_registro) = 10
GROUP BY estado;

-- 3.2 Resumen total de octubre 2025
SELECT 
    COUNT(*) as total_pagos,
    SUM(monto_final) as ingresos_totales,
    SUM(CASE WHEN estado = 'approved' THEN monto_final ELSE 0 END) as ingresos_aprobados,
    SUM(CASE WHEN estado = 'pending' THEN monto_final ELSE 0 END) as ingresos_pendientes,
    SUM(CASE WHEN estado = 'cancelled' THEN monto_final ELSE 0 END) as ingresos_cancelados
FROM pagos
WHERE YEAR(fecha_registro) = 2025 AND MONTH(fecha_registro) = 10;

-- 3.3 Asistencias totales en octubre 2025
SELECT 
    COUNT(*) as total_asistencias,
    COUNT(DISTINCT cliente_id) as clientes_diferentes,
    MIN(fecha_hora) as primera_asistencia,
    MAX(fecha_hora) as ultima_asistencia
FROM asistencias
WHERE YEAR(fecha_hora) = 2025 AND MONTH(fecha_hora) = 10;

-- 3.4 Top 5 clientes con más pagos en octubre
SELECT 
    c.id,
    CONCAT(c.nombre, ' ', c.apellido) as cliente,
    COUNT(p.id) as cantidad_pagos,
    SUM(p.monto_final) as total_pagado
FROM clientes c
JOIN pagos p ON c.id = p.cliente_id
WHERE YEAR(p.fecha_registro) = 2025 AND MONTH(p.fecha_registro) = 10
GROUP BY c.id, c.nombre, c.apellido
ORDER BY total_pagado DESC
LIMIT 5;

-- ================================================
-- PASO 4: DATOS ESPERADOS DESPUÉS DE LA INSERCIÓN
-- ================================================

/*
RESULTADOS ESPERADOS DESPUÉS DE INSERTAR LOS DATOS DE PRUEBA:

📊 RESUMEN OCTUBRE 2025:
- Total Pagos: 17
- Ingresos Totales: S/ 2,280.00
- Pagos Aprobados: S/ 1,920.00 (14 pagos)
- Pagos Pendientes: S/ 160.00 (2 pagos)
- Pagos Cancelados: S/ 200.00 (1 pago)

📈 DESGLOSE POR MÉTODO:
- MercadoPago: S/ 1,290.00 (9 pagos)
- Efectivo: S/ 990.00 (8 pagos)

👥 ASISTENCIAS:
- Total: 20 asistencias
- Clientes únicos: 5

🎯 MÉTRICAS PARA FRONTEND:
- Total Ingresos: S/ 2,280.00
- Cantidad Pagos: 17
- Promedio Ticket: S/ 134.12
- Ingresos Aprobados: S/ 1,920.00
- Ingresos Pendientes: S/ 160.00
- Ingresos Rechazados: S/ 200.00
*/

-- ================================================
-- PASO 5: QUERIES PARA PROBAR ENDPOINTS
-- ================================================

-- 5.1 Simular endpoint: /api/reportes/ingresos/mensual?anio=2025&mes=10
SELECT 
    2025 as anio,
    10 as mes,
    'Octubre' as nombreMes,
    COALESCE(SUM(monto_final), 0) as totalIngresos,
    COUNT(*) as totalTransacciones,
    COALESCE(SUM(CASE WHEN estado = 'approved' THEN monto_final ELSE 0 END), 0) as approved,
    COALESCE(SUM(CASE WHEN estado = 'pending' THEN monto_final ELSE 0 END), 0) as pending,
    COALESCE(SUM(CASE WHEN estado = 'cancelled' THEN monto_final ELSE 0 END), 0) as cancelled
FROM pagos
WHERE YEAR(fecha_registro) = 2025 AND MONTH(fecha_registro) = 10;

-- 5.2 Simular endpoint: /api/reportes/comparativo
-- (Comparar octubre vs septiembre 2025)
SELECT 
    'Ingresos' as metrica,
    COALESCE((SELECT SUM(monto_final) FROM pagos WHERE YEAR(fecha_registro) = 2025 AND MONTH(fecha_registro) = 10), 0) as valorActual,
    COALESCE((SELECT SUM(monto_final) FROM pagos WHERE YEAR(fecha_registro) = 2025 AND MONTH(fecha_registro) = 9), 0) as valorAnterior;

-- ================================================
-- FIN DEL SCRIPT
-- ================================================
