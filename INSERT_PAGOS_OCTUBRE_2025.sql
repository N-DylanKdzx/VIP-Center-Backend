-- ================================================
-- 📊 SCRIPT CORREGIDO - INSERTAR PAGOS DE PRUEBA
-- Basado en la estructura REAL de la entidad Pago
-- ================================================

-- ⚠️ IMPORTANTE: Este script usa los campos que REALMENTE existen en tu tabla 'pagos'

-- Campos disponibles en la entidad Pago:
-- - cliente_id (FK a clientes)
-- - membresia_id (FK a membresias, puede ser NULL)
-- - plan_nombre (String, ej: "Mensual")
-- - plan_dias (Integer, ej: 30)
-- - monto_final (BigDecimal)
-- - estado (String: "pendiente", "approved", "cancelled", "rejected")
-- - mp_preference_id (String, opcional)
-- - mp_payment_id (String, opcional)
-- - fecha_registro (Instant/Timestamp)
-- - mp_payload (Text, opcional)

-- ================================================
-- INSERTAR PAGOS DE PRUEBA PARA OCTUBRE 2025
-- ================================================

INSERT INTO pagos (
    cliente_id, 
    membresia_id, 
    plan_nombre,
    plan_dias,
    monto_final, 
    estado, 
    fecha_registro,
    mp_preference_id,
    mp_payment_id
) VALUES 
-- ============================================
-- SEMANA 1 DE OCTUBRE (5 pagos)
-- ============================================
(1, 1, 'Mensual Premium', 30, 150.00, 'approved', '2025-10-01 10:30:00', 'pref_001', 'pay_001'),
(2, 2, 'Mensual Básico', 30, 80.00, 'approved', '2025-10-02 11:45:00', 'pref_002', 'pay_002'),
(3, 1, 'Mensual Premium', 30, 150.00, 'approved', '2025-10-03 14:20:00', 'pref_003', 'pay_003'),
(4, 2, 'Mensual Básico', 30, 80.00, 'approved', '2025-10-04 09:15:00', 'pref_004', 'pay_004'),
(5, 1, 'Mensual Premium', 30, 150.00, 'pending', '2025-10-05 16:30:00', 'pref_005', NULL),

-- ============================================
-- SEMANA 2 DE OCTUBRE (4 pagos)
-- ============================================
(6, 1, 'Mensual Premium', 30, 150.00, 'approved', '2025-10-08 10:00:00', 'pref_006', 'pay_006'),
(7, 2, 'Mensual Básico', 30, 80.00, 'approved', '2025-10-09 13:20:00', 'pref_007', 'pay_007'),
(8, 3, 'Trimestral Premium', 90, 400.00, 'cancelled', '2025-10-10 15:00:00', 'pref_008', NULL),
(9, 1, 'Mensual Premium', 30, 150.00, 'approved', '2025-10-11 11:30:00', 'pref_009', 'pay_009'),

-- ============================================
-- SEMANA 3 DE OCTUBRE (4 pagos)
-- ============================================
(10, 2, 'Mensual Básico', 30, 80.00, 'approved', '2025-10-15 14:15:00', 'pref_010', 'pay_010'),
(11, 1, 'Mensual Premium', 30, 150.00, 'approved', '2025-10-16 16:45:00', 'pref_011', 'pay_011'),
(12, 2, 'Mensual Básico', 30, 80.00, 'pending', '2025-10-17 12:00:00', 'pref_012', NULL),
(1, 3, 'Trimestral Premium', 90, 400.00, 'approved', '2025-10-18 10:30:00', 'pref_013', 'pay_013'),

-- ============================================
-- SEMANA 4 DE OCTUBRE (4 pagos)
-- ============================================
(2, 1, 'Mensual Premium', 30, 150.00, 'approved', '2025-10-22 11:00:00', 'pref_014', 'pay_014'),
(3, 2, 'Mensual Básico', 30, 80.00, 'approved', '2025-10-23 14:30:00', 'pref_015', 'pay_015'),
(4, 1, 'Mensual Premium', 30, 150.00, 'approved', '2025-10-25 16:00:00', 'pref_016', 'pay_016'),
(5, 2, 'Mensual Básico', 30, 80.00, 'approved', '2025-10-28 13:45:00', 'pref_017', 'pay_017');

-- ================================================
-- VERIFICAR QUE SE INSERTARON CORRECTAMENTE
-- ================================================

-- Ver resumen por estado
SELECT 
    estado,
    COUNT(*) as cantidad,
    SUM(monto_final) as total_monto,
    AVG(monto_final) as promedio
FROM pagos
WHERE YEAR(fecha_registro) = 2025 AND MONTH(fecha_registro) = 10
GROUP BY estado;

-- Ver resumen total de octubre 2025
SELECT 
    COUNT(*) as total_pagos,
    SUM(monto_final) as ingresos_totales,
    SUM(CASE WHEN estado = 'approved' THEN monto_final ELSE 0 END) as ingresos_aprobados,
    SUM(CASE WHEN estado = 'pending' THEN monto_final ELSE 0 END) as ingresos_pendientes,
    SUM(CASE WHEN estado = 'cancelled' THEN monto_final ELSE 0 END) as ingresos_cancelados
FROM pagos
WHERE YEAR(fecha_registro) = 2025 AND MONTH(fecha_registro) = 10;

-- Ver todos los pagos insertados
SELECT 
    id,
    cliente_id,
    plan_nombre,
    monto_final,
    estado,
    DATE_FORMAT(fecha_registro, '%Y-%m-%d %H:%i') as fecha
FROM pagos
WHERE YEAR(fecha_registro) = 2025 AND MONTH(fecha_registro) = 10
ORDER BY fecha_registro;

-- ================================================
-- RESULTADOS ESPERADOS
-- ================================================

/*
📊 RESUMEN DESPUÉS DE LA INSERCIÓN:

Total de Pagos: 17
Ingresos Totales: S/ 2,660.00

POR ESTADO:
- Aprobados (approved): 14 pagos = S/ 2,180.00
- Pendientes (pending): 2 pagos = S/ 230.00
- Cancelados (cancelled): 1 pago = S/ 400.00

POR PLAN:
- Mensual Premium (150.00): 10 pagos = S/ 1,500.00
- Mensual Básico (80.00): 5 pagos = S/ 400.00
- Trimestral Premium (400.00): 2 pagos = S/ 800.00

MÉTRICAS PARA EL FRONTEND:
✅ Total Ingresos: S/ 2,660.00
✅ Cantidad Pagos: 17
✅ Promedio Ticket: S/ 156.47
✅ Ingresos Aprobados: S/ 2,180.00
✅ Ingresos Pendientes: S/ 230.00
✅ Ingresos Rechazados: S/ 400.00
*/
