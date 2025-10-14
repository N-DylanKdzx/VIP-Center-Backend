# 📋 ENDPOINTS DISPONIBLES - VIP CENTER FIT

## 🔐 Autenticación y Perfil

### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "admin@gym.com",
  "password": "admin123"
}
```

### Obtener Perfil del Usuario Autenticado
```http
GET /api/auth/usuarios/me
Authorization: Bearer {token}
```

### Historial de Accesos del Usuario
```http
GET /api/auth/usuarios/me/historial?page=0&size=20
Authorization: Bearer {token}
```

**Respuesta:**
```json
{
  "content": [
    {
      "id": 1,
      "usuarioId": 1,
      "username": "admin@gym.com",
      "tipoEvento": "LOGIN",
      "ipAddress": "127.0.0.1",
      "navegador": "Chrome",
      "sistemaOperativo": "Windows",
      "exitoso": true,
      "detalles": null,
      "fechaHora": "2025-10-14T12:42:00"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalElements": 1,
  "totalPages": 1
}
```

---

## 📊 REPORTES

### 1. Reporte de Ingresos Mensual
```http
GET /api/reportes/ingresos/mensual?anio=2025&mes=10
Authorization: Bearer {token}
```

**Respuesta:**
```json
{
  "anio": 2025,
  "mes": 10,
  "nombreMes": "Octubre",
  "totalIngresos": 15000.00,
  "totalTransacciones": 25,
  "ingresosPorEstado": {
    "approved": 14500.00,
    "pending": 300.00,
    "cancelled": 200.00
  },
  "desglosePorMetodo": [
    {"metodoPago": "MERCADOPAGO", "total": 10000.00, "cantidad": 15},
    {"metodoPago": "EFECTIVO", "total": 5000.00, "cantidad": 10}
  ]
}
```

### 2. Reporte de Ingresos Anual
```http
GET /api/reportes/ingresos/anual?anio=2025
Authorization: Bearer {token}
```

**Respuesta:** Array de reportes mensuales (12 elementos)

### 3. Reporte de Asistencias por Cliente
```http
GET /api/reportes/asistencias/por-cliente?inicio=2025-10-01&fin=2025-10-31
Authorization: Bearer {token}
```

**Respuesta:**
```json
[
  {
    "clienteId": 1,
    "nombreCompleto": "Juan Pérez",
    "email": "juan@example.com",
    "telefono": "555-1234",
    "totalAsistencias": 20,
    "primeraAsistencia": "2025-10-01T08:00:00",
    "ultimaAsistencia": "2025-10-31T18:00:00",
    "estadoMembresia": "VIGENTE",
    "fechaVencimiento": "2025-11-30"
  }
]
```

### 4. Reporte de Membresías Más Vendidas
```http
GET /api/reportes/membresias/mas-vendidas?inicio=2025-10-01&fin=2025-10-31
Authorization: Bearer {token}
```

**Respuesta:**
```json
[
  {
    "membresiaId": 1,
    "nombreMembresia": "Premium Anual",
    "precioBase": 1200.00,
    "duracionDias": 365,
    "cantidadVentas": 15,
    "totalIngresos": 18000.00,
    "promedioIngresoMensual": 1500.00,
    "clientesActivos": 14,
    "clientesVencidos": 1,
    "tasaRetencion": 93.33
  }
]
```

### 5. Reporte Comparativo (Mes Actual vs Anterior)
```http
GET /api/reportes/comparativo
Authorization: Bearer {token}
```

**Respuesta:**
```json
[
  {
    "metrica": "Ingresos",
    "valorActual": 15000.00,
    "valorAnterior": 12000.00,
    "diferencia": 3000.00,
    "porcentajeCambio": 25.00,
    "tendencia": "ALZA"
  },
  {
    "metrica": "Asistencias",
    "valorActual": 250,
    "valorAnterior": 220,
    "diferencia": 30,
    "porcentajeCambio": 13.64,
    "tendencia": "ALZA"
  }
]
```

---

## 🎯 ESTADO DEL BACKEND

✅ **Backend corriendo en:** `http://localhost:8080`
✅ **Base de datos:** MySQL 8.0.42
✅ **Spring Boot:** 3.4.10
✅ **Autenticación:** JWT con roles y permisos
✅ **CORS:** Habilitado para todos los orígenes

---

## 🔍 VERIFICACIÓN DE ENDPOINTS

### Probar si el backend responde:
```bash
curl http://localhost:8080/api/reportes/comparativo \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

### Probar historial (después de hacer login):
```bash
curl http://localhost:8080/api/auth/usuarios/me/historial?page=0&size=20 \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

---

## ⚠️ NOTAS IMPORTANTES

1. **Historial estará vacío** hasta que hagas login desde el frontend
2. **Reportes necesitan datos** en las tablas `pagos`, `asistencias`, `clientes`
3. **Token expira en 1 hora** - usa el endpoint `/api/auth/refresh` para renovarlo
4. **Roles requeridos:**
   - `reportes/ingresos/*` → ADMIN o RECEPCIONISTA
   - `reportes/membresias/*` → Solo ADMIN
   - `reportes/comparativo` → ADMIN o RECEPCIONISTA
   - `historial` → Usuario autenticado

---

## 📝 FRONTEND - URLs CORRECTAS

Asegúrate que tu frontend use estas URLs:

```javascript
// Historial
const historialUrl = `${API_BASE_URL}/auth/usuarios/me/historial?page=0&size=20`;

// Reportes
const reporteIngresosUrl = `${API_BASE_URL}/reportes/ingresos/mensual?anio=2025&mes=10`;
const reporteComparativoUrl = `${API_BASE_URL}/reportes/comparativo`;
const reporteAsistenciasUrl = `${API_BASE_URL}/reportes/asistencias/por-cliente?inicio=2025-10-01&fin=2025-10-31`;
const reporteMembresiasUrl = `${API_BASE_URL}/reportes/membresias/mas-vendidas?inicio=2025-10-01&fin=2025-10-31`;
```

---

## 🚀 PRÓXIMOS PASOS

1. **Verifica que el frontend use las URLs correctas**
2. **Abre la consola del navegador (F12)** y revisa los errores
3. **Comparte el error exacto** que sale en la consola
4. **Verifica que estés enviando el token JWT** en el header `Authorization: Bearer {token}`

---

## 🐛 DEBUG

Si sigues teniendo errores, ejecuta esto en la consola del navegador:

```javascript
// Ver el token actual
console.log('Token:', localStorage.getItem('access_token'));

// Probar endpoint manualmente
fetch('http://localhost:8080/api/reportes/comparativo', {
  headers: {
    'Authorization': `Bearer ${localStorage.getItem('access_token')}`
  }
})
.then(r => r.json())
.then(console.log)
.catch(console.error);
```
