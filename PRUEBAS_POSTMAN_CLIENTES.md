# 🧪 Colección Completa de Postman - Clientes API

## 📋 Preparación Inicial

### 1️⃣ **Obtener Token de Autenticación**

Todos los endpoints de clientes requieren autenticación. Primero haz login:

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "admin@gym.com",
  "password": "admin123"
}
```

**Respuesta:**
```json
{
  "accessToken": "eyJhbGciOiJIUzM4NCJ9...",
  "refreshToken": "eyJhbGciOiJIUzM4NCJ9...",
  ...
}
```

**⚠️ IMPORTANTE:** Copia el `accessToken` y úsalo en todos los endpoints siguientes.

---

## 🔐 Configurar Autorización en Postman

Para **TODOS** los siguientes endpoints:

1. Tab: **Authorization**
2. Type: **Bearer Token**
3. Token: `<pega_tu_accessToken>`

O agrega el header manualmente:
```
Authorization: Bearer <tu_accessToken>
```

---

# 📝 Endpoints de Clientes

## 1️⃣ **POST - Crear Cliente**

```http
POST http://localhost:8080/api/clientes
Authorization: Bearer <tu_accessToken>
Content-Type: application/json

{
  "nombre": "Juan Carlos",
  "apellido": "Pérez García",
  "telefono": "987654321",
  "email": "juan.perez@gmail.com",
  "dni": "12345678",
  "notas": "Cliente nuevo, estudiante universitario. Interesado en plan mensual."
}
```

**Respuesta Esperada (201 Created):**
```json
{
  "id": 1,
  "nombre": "Juan Carlos",
  "apellido": "Pérez García",
  "nombreCompleto": "Juan Carlos Pérez García",
  "telefono": "987654321",
  "email": "juan.perez@gmail.com",
  "dni": "12345678",
  "estado": "sin_membresia",
  "fechaVencimiento": null,
  "qrActivo": true,
  "qrAcceso": null,
  "registradoPor": null,
  "fechaRegistro": "2025-10-03T15:30:00.123Z",
  "notas": "Cliente nuevo, estudiante universitario. Interesado en plan mensual."
}
```

### ✅ Crear Más Clientes de Prueba

**Cliente 2:**
```json
{
  "nombre": "María",
  "apellido": "García López",
  "telefono": "912345678",
  "email": "maria.garcia@gmail.com",
  "dni": "87654321",
  "notas": "Cliente referido por Juan. Prefiere entrenar por las mañanas."
}
```

**Cliente 3:**
```json
{
  "nombre": "Carlos",
  "apellido": "López Martínez",
  "telefono": "923456789",
  "email": "carlos.lopez@gmail.com",
  "notas": "Atleta profesional. Requiere rutina personalizada."
}
```

**Cliente 4 (sin email ni DNI):**
```json
{
  "nombre": "Ana",
  "apellido": "Rodríguez",
  "telefono": "934567890"
}
```

**Cliente 5 (con todos los campos opcionales):**
```json
{
  "nombre": "Pedro",
  "apellido": "Sánchez Gómez",
  "telefono": "945678901",
  "email": "pedro.sanchez@outlook.com",
  "dni": "11223344",
  "notas": "Cliente VIP. Descuento especial del 15%. Paga siempre adelantado."
}
```

---

## 2️⃣ **POST - Validar Duplicados (Debe Fallar)**

Intenta crear un cliente duplicado:

```http
POST http://localhost:8080/api/clientes
Authorization: Bearer <tu_accessToken>
Content-Type: application/json

{
  "nombre": "Juan Carlos",
  "apellido": "Pérez García",
  "telefono": "987654321",
  "email": "otro.email@gmail.com"
}
```

**Respuesta Esperada (400 Bad Request):**
```json
{
  "timestamp": "2025-10-03T15:31:00.000Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Ya existe un cliente con nombre 'Juan Carlos Pérez García' y teléfono '987654321'"
}
```

---

## 3️⃣ **GET - Listar Todos los Clientes**

```http
GET http://localhost:8080/api/clientes
Authorization: Bearer <tu_accessToken>
```

**Sin parámetros adicionales.**

**Respuesta Esperada (200 OK):**
```json
[
  {
    "id": 1,
    "nombre": "Juan Carlos",
    "apellido": "Pérez García",
    "nombreCompleto": "Juan Carlos Pérez García",
    "telefono": "987654321",
    ...
  },
  {
    "id": 2,
    "nombre": "María",
    "apellido": "García López",
    ...
  },
  ...
]
```

**Si no hay clientes (204 No Content):**
Sin cuerpo de respuesta.

---

## 4️⃣ **GET - Buscar Cliente por ID**

```http
GET http://localhost:8080/api/clientes/1
Authorization: Bearer <tu_accessToken>
```

**Sin body.**

**Respuesta Esperada (200 OK):**
```json
{
  "id": 1,
  "nombre": "Juan Carlos",
  "apellido": "Pérez García",
  "nombreCompleto": "Juan Carlos Pérez García",
  "telefono": "987654321",
  "email": "juan.perez@gmail.com",
  "dni": "12345678",
  "estado": "sin_membresia",
  "fechaVencimiento": null,
  "qrActivo": true,
  "qrAcceso": null,
  "registradoPor": null,
  "fechaRegistro": "2025-10-03T15:30:00.123Z",
  "notas": "Cliente nuevo, estudiante universitario. Interesado en plan mensual."
}
```

**Si NO existe (404 Not Found):**
```json
{
  "timestamp": "2025-10-03T15:32:00.000Z",
  "status": 404,
  "error": "Not Found",
  "message": "Cliente no encontrado con ID: 999"
}
```

---

## 5️⃣ **PUT - Actualizar Cliente**

```http
PUT http://localhost:8080/api/clientes/1
Authorization: Bearer <tu_accessToken>
Content-Type: application/json

{
  "email": "juan.perez.actualizado@gmail.com",
  "notas": "Email actualizado. Cliente confirmó asistencia regular."
}
```

**📌 Notas:**
- Solo envía los campos que quieres actualizar
- Los campos `null` o no enviados NO se modifican
- NO puedes modificar: `qrAcceso`, `fechaVencimiento` (manejados por el sistema)

**Otras Actualizaciones de Ejemplo:**

**Cambiar teléfono:**
```json
{
  "telefono": "999888777"
}
```

**Actualizar nombre completo y DNI:**
```json
{
  "nombre": "Juan Carlos",
  "apellido": "Pérez García-Rodríguez",
  "dni": "12345679"
}
```

**Actualizar solo notas:**
```json
{
  "notas": "Cliente suspendió membresía temporalmente por viaje al extranjero."
}
```

**Respuesta Esperada (200 OK):**
Cliente con datos actualizados.

---

## 6️⃣ **DELETE - Eliminar Cliente**

```http
DELETE http://localhost:8080/api/clientes/5
Authorization: Bearer <tu_accessToken>
```

**Sin body.**

**Respuesta Esperada (204 No Content):**
Sin cuerpo de respuesta. El cliente fue eliminado.

**Si NO existe (404 Not Found):**
```json
{
  "timestamp": "...",
  "status": 404,
  "error": "Not Found",
  "message": "Cliente no encontrado con ID: 999"
}
```

---

## 7️⃣ **GET - Buscar por Nombre o Apellido**

```http
GET http://localhost:8080/api/clientes/buscar?termino=juan
Authorization: Bearer <tu_accessToken>
```

**Parámetro:** `termino` (query parameter)

**Ejemplos de búsqueda:**

**Buscar "maría":**
```http
GET http://localhost:8080/api/clientes/buscar?termino=maría
```

**Buscar "garcía" (encuentra todos los García):**
```http
GET http://localhost:8080/api/clientes/buscar?termino=garcía
```

**Buscar "car" (encuentra Carlos, Juan Carlos, etc.):**
```http
GET http://localhost:8080/api/clientes/buscar?termino=car
```

**Respuesta Esperada (200 OK):**
```json
[
  {
    "id": 1,
    "nombre": "Juan Carlos",
    "apellido": "Pérez García",
    ...
  }
]
```

**Si no encuentra (204 No Content):**
Sin cuerpo.

---

## 8️⃣ **GET - Buscar por Teléfono**

```http
GET http://localhost:8080/api/clientes/telefono/987654321
Authorization: Bearer <tu_accessToken>
```

**Sin body. El teléfono va en la URL.**

**Respuesta Esperada (200 OK):**
```json
{
  "id": 1,
  "nombre": "Juan Carlos",
  "apellido": "Pérez García",
  "telefono": "987654321",
  ...
}
```

**Si NO existe (404 Not Found):**
```json
{
  "timestamp": "...",
  "status": 404,
  "error": "Not Found",
  "message": "Cliente no encontrado con teléfono: 999999999"
}
```

---

## 9️⃣ **GET - Buscar por QR**

```http
GET http://localhost:8080/api/clientes/qr/abc123def456
Authorization: Bearer <tu_accessToken>
```

**Sin body. El código QR va en la URL.**

**⚠️ NOTA:** Por ahora, todos los clientes tienen `qrAcceso: null` porque el QR se genera **tras el primer pago** (EPIC 5).

**Para probar este endpoint:**
1. Crea un cliente
2. Actualiza manualmente en la BD para pruebas:
```sql
UPDATE clientes SET qr_acceso = 'TEST-QR-12345' WHERE id = 1;
```
3. Luego prueba:
```http
GET http://localhost:8080/api/clientes/qr/TEST-QR-12345
```

**Respuesta Esperada (200 OK):**
```json
{
  "id": 1,
  "nombre": "Juan Carlos",
  "qrAcceso": "TEST-QR-12345",
  ...
}
```

**Si NO existe (404 Not Found):**
```json
{
  "message": "Cliente no encontrado con QR: xyz789"
}
```

---

## 🔟 **GET - Filtro: Clientes Sin Membresía**

```http
GET http://localhost:8080/api/clientes/filtro/sin-membresia
Authorization: Bearer <tu_accessToken>
```

**Sin body ni parámetros.**

**Respuesta Esperada (200 OK):**
```json
[
  {
    "id": 1,
    "nombre": "Juan Carlos",
    "estado": "sin_membresia",
    "fechaVencimiento": null,
    ...
  },
  {
    "id": 2,
    "nombre": "María",
    "estado": "sin_membresia",
    "fechaVencimiento": null,
    ...
  }
]
```

**Condición:** Clientes con `fechaVencimiento == null`

---

## 1️⃣1️⃣ **GET - Filtro: Clientes Activos**

```http
GET http://localhost:8080/api/clientes/filtro/activos
Authorization: Bearer <tu_accessToken>
```

**Sin body ni parámetros.**

**Respuesta Esperada (200 OK):**
```json
[
  {
    "id": 3,
    "nombre": "Carlos",
    "estado": "activo",
    "fechaVencimiento": "2025-11-15",
    "qrActivo": true,
    ...
  }
]
```

**Condición:** `fechaVencimiento >= HOY AND qrActivo = true`

**⚠️ NOTA:** Por ahora, todos tienen `fechaVencimiento: null`, así que este endpoint devolverá lista vacía. Para probarlo:

**Opción 1 - Manual en BD:**
```sql
UPDATE clientes 
SET fecha_vencimiento = '2025-11-15', qr_acceso = 'QR-TEST-001' 
WHERE id = 1;
```

**Opción 2 - Esperar a EPIC 5 (Pagos):**
Cuando implementemos pagos, se asignará automáticamente.

---

## 1️⃣2️⃣ **GET - Filtro: Clientes Vencidos**

```http
GET http://localhost:8080/api/clientes/filtro/vencidos
Authorization: Bearer <tu_accessToken>
```

**Sin body ni parámetros.**

**Respuesta Esperada (200 OK):**
```json
[
  {
    "id": 4,
    "nombre": "Ana",
    "estado": "vencido",
    "fechaVencimiento": "2025-09-30",
    ...
  }
]
```

**Condición:** `fechaVencimiento < HOY`

**Para probar:**
```sql
UPDATE clientes 
SET fecha_vencimiento = '2025-09-30', qr_acceso = 'QR-TEST-002' 
WHERE id = 2;
```

---

## 1️⃣3️⃣ **GET - Filtro: Próximos a Vencer**

```http
GET http://localhost:8080/api/clientes/filtro/proximos-vencer?dias=7
Authorization: Bearer <tu_accessToken>
```

**Parámetro:** `dias` (opcional, default = 7)

**Otros ejemplos:**

**Próximos a vencer en 15 días:**
```http
GET http://localhost:8080/api/clientes/filtro/proximos-vencer?dias=15
```

**Próximos a vencer en 30 días:**
```http
GET http://localhost:8080/api/clientes/filtro/proximos-vencer?dias=30
```

**Respuesta Esperada (200 OK):**
```json
[
  {
    "id": 3,
    "nombre": "Carlos",
    "fechaVencimiento": "2025-10-08",
    "estado": "activo",
    ...
  }
]
```

**Condición:** `HOY <= fechaVencimiento <= (HOY + dias) AND qrActivo = true`

**Para probar:**
```sql
UPDATE clientes 
SET fecha_vencimiento = DATE_ADD(CURDATE(), INTERVAL 5 DAY), 
    qr_acceso = 'QR-TEST-003' 
WHERE id = 3;
```

---

# 📊 Resumen de Endpoints

| **#** | **Método** | **Endpoint**                          | **Requiere Body** |
|-------|------------|---------------------------------------|-------------------|
| 1     | POST       | `/api/clientes`                       | ✅ JSON           |
| 2     | POST       | `/api/clientes` (duplicado)           | ✅ JSON           |
| 3     | GET        | `/api/clientes`                       | ❌                |
| 4     | GET        | `/api/clientes/{id}`                  | ❌                |
| 5     | PUT        | `/api/clientes/{id}`                  | ✅ JSON           |
| 6     | DELETE     | `/api/clientes/{id}`                  | ❌                |
| 7     | GET        | `/api/clientes/buscar?termino=X`      | ❌                |
| 8     | GET        | `/api/clientes/telefono/{telefono}`   | ❌                |
| 9     | GET        | `/api/clientes/qr/{qr}`               | ❌                |
| 10    | GET        | `/api/clientes/filtro/sin-membresia`  | ❌                |
| 11    | GET        | `/api/clientes/filtro/activos`        | ❌                |
| 12    | GET        | `/api/clientes/filtro/vencidos`       | ❌                |
| 13    | GET        | `/api/clientes/filtro/proximos-vencer?dias=7` | ❌   |

---

# 🎯 Orden Recomendado de Pruebas

### **Fase 1: CRUD Básico**
1. ✅ Crear 5 clientes (Endpoint #1)
2. ✅ Validar duplicados (Endpoint #2)
3. ✅ Listar todos (Endpoint #3)
4. ✅ Buscar por ID (Endpoint #4)
5. ✅ Actualizar cliente (Endpoint #5)
6. ✅ Eliminar cliente (Endpoint #6)

### **Fase 2: Búsquedas**
7. ✅ Buscar por nombre (Endpoint #7)
8. ✅ Buscar por teléfono (Endpoint #8)
9. ⏭️ Buscar por QR (Endpoint #9) - Requiere datos de prueba

### **Fase 3: Filtros**
10. ✅ Sin membresía (Endpoint #10)
11. ⏭️ Activos (Endpoint #11) - Requiere datos de prueba
12. ⏭️ Vencidos (Endpoint #12) - Requiere datos de prueba
13. ⏭️ Próximos a vencer (Endpoint #13) - Requiere datos de prueba

---

# 🔧 Scripts SQL para Datos de Prueba

Si quieres probar los filtros sin esperar a EPIC 5, ejecuta:

```sql
-- Cliente con membresía activa
UPDATE clientes 
SET fecha_vencimiento = '2025-11-15', 
    qr_acceso = 'QR-ACT-001' 
WHERE id = 1;

-- Cliente vencido
UPDATE clientes 
SET fecha_vencimiento = '2025-09-30', 
    qr_acceso = 'QR-VEN-001' 
WHERE id = 2;

-- Cliente próximo a vencer (en 5 días)
UPDATE clientes 
SET fecha_vencimiento = DATE_ADD(CURDATE(), INTERVAL 5 DAY), 
    qr_acceso = 'QR-PROX-001' 
WHERE id = 3;

-- Cliente con QR deshabilitado
UPDATE clientes 
SET qr_activo = false, 
    qr_acceso = 'QR-DESHABILITADO' 
WHERE id = 4;
```

---

# ❓ Posibles Errores y Soluciones

### **Error 401: Unauthorized**
**Causa:** Token expirado o inválido  
**Solución:** Haz login de nuevo y obtén un nuevo `accessToken`

### **Error 400: Ya existe un cliente...**
**Causa:** Intentas crear un duplicado  
**Solución:** Cambia `nombre`, `apellido` o `telefono`

### **Error 404: Cliente no encontrado**
**Causa:** El ID, teléfono o QR no existe  
**Solución:** Verifica el valor o usa ID/teléfono existente

### **Error 500: Internal Server Error**
**Causa:** Error en el servidor (probablemente BD o validación)  
**Solución:** Revisa los logs de la consola

---

# ✅ Checklist de Pruebas

- [ ] Crear cliente con todos los campos
- [ ] Crear cliente sin email ni DNI
- [ ] Validar error de duplicado
- [ ] Listar todos los clientes
- [ ] Buscar por ID existente
- [ ] Buscar por ID inexistente (404)
- [ ] Actualizar email
- [ ] Actualizar notas
- [ ] Eliminar cliente
- [ ] Buscar por nombre parcial
- [ ] Buscar por teléfono
- [ ] Buscar por QR (con datos de prueba)
- [ ] Filtrar sin membresía
- [ ] Filtrar activos (con datos de prueba)
- [ ] Filtrar vencidos (con datos de prueba)
- [ ] Filtrar próximos a vencer (con datos de prueba)

---

**¿Listo para probar?** Empieza por la **Fase 1** y avísame si encuentras algún error. Una vez que todos funcionen, podemos continuar con **EPIC 4: Membresías**. 🚀
