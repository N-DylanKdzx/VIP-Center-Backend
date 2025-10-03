# 📋 EPIC 3: Gestión de Clientes - Guía Completa

## ✅ Componentes Implementados

### 1. **Migración de Base de Datos**
- ✅ `V3__crear_tabla_clientes.sql` - Tabla `clientes` con índices y constraints

### 2. **Entidades y Persistencia**
- ✅ `Cliente.java` - Entidad JPA con validaciones
- ✅ `ClienteRepository.java` - Queries personalizadas

### 3. **DTOs**
- ✅ `CrearClienteRequest.java` - Validaciones para crear
- ✅ `ActualizarClienteRequest.java` - Actualización parcial
- ✅ `ClienteResponse.java` - Respuesta con estado calculado

### 4. **Lógica de Negocio**
- ✅ `ClienteService.java` - Interface
- ✅ `ClienteServiceImpl.java` - Implementación con validaciones

### 5. **API REST**
- ✅ `ClienteController.java` - Endpoints CRUD + búsquedas + filtros

---

## 🚀 Configuración Previa

### 1. **Agregar Flyway al pom.xml**
Ya está agregado. Verifica que contenga:
```xml
<dependency>
  <groupId>org.flywaydb</groupId>
  <artifactId>flyway-core</artifactId>
</dependency>
<dependency>
  <groupId>org.flywaydb</groupId>
  <artifactId>flyway-mysql</artifactId>
</dependency>
```

### 2. **Configuración de application.properties**
Ya está configurado con:
```properties
spring.jpa.hibernate.ddl-auto=validate  # Flyway controla el schema
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
spring.flyway.locations=classpath:db/migration
```

### 3. **Reiniciar la Aplicación**
```cmd
mvnw clean spring-boot:run
```

Flyway ejecutará automáticamente `V3__crear_tabla_clientes.sql` y creará la tabla.

---

## 🧪 Pruebas en Postman

### 📝 Preparación
1. **Haz login** para obtener un `accessToken`:
```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "admin@gym.com",
  "password": "admin123"
}
```

2. **Copia el `accessToken`** de la respuesta

3. **Configura la autorización** en Postman:
   - Tab: Authorization
   - Type: Bearer Token
   - Token: `<pega_tu_accessToken>`

---

### ✅ Prueba 1: Crear Cliente

```http
POST http://localhost:8080/api/clientes
Authorization: Bearer <tu_accessToken>
Content-Type: application/json

{
  "nombre": "Juan",
  "apellido": "Pérez",
  "telefono": "987654321",
  "email": "juan.perez@gmail.com",
  "dni": "12345678",
  "notas": "Cliente nuevo, estudiante universitario"
}
```

**Respuesta esperada (201 Created):**
```json
{
  "id": 1,
  "nombre": "Juan",
  "apellido": "Pérez",
  "nombreCompleto": "Juan Pérez",
  "telefono": "987654321",
  "email": "juan.perez@gmail.com",
  "dni": "12345678",
  "estado": "sin_membresia",
  "fechaVencimiento": null,
  "qrActivo": true,
  "qrAcceso": null,
  "registradoPor": null,
  "fechaRegistro": "2025-10-03T...",
  "notas": "Cliente nuevo, estudiante universitario"
}
```

**Notas importantes:**
- `estado`: "sin_membresia" (aún no tiene pago)
- `qrAcceso`: null (se genera tras primer pago)
- `fechaVencimiento`: null (sin membresía activa)

---

### ✅ Prueba 2: Validar Duplicados

Intenta crear el mismo cliente:

```http
POST http://localhost:8080/api/clientes
Body: (mismo JSON que Prueba 1)
```

**Respuesta esperada (400 Bad Request):**
```json
{
  "timestamp": "2025-10-03T...",
  "status": 400,
  "error": "Bad Request",
  "message": "Ya existe un cliente con nombre 'Juan Pérez' y teléfono '987654321'"
}
```

---

### ✅ Prueba 3: Listar Todos los Clientes

```http
GET http://localhost:8080/api/clientes
Authorization: Bearer <tu_accessToken>
```

**Respuesta esperada (200 OK):**
```json
[
  {
    "id": 1,
    "nombre": "Juan",
    "apellido": "Pérez",
    ...
  }
]
```

---

### ✅ Prueba 4: Buscar Cliente por ID

```http
GET http://localhost:8080/api/clientes/1
Authorization: Bearer <tu_accessToken>
```

**Respuesta esperada (200 OK):** Datos completos del cliente

---

### ✅ Prueba 5: Buscar por Teléfono

```http
GET http://localhost:8080/api/clientes/telefono/987654321
Authorization: Bearer <tu_accessToken>
```

**Respuesta esperada (200 OK):** Cliente encontrado

**Si NO existe (404):**
```json
{
  "timestamp": "...",
  "status": 404,
  "error": "Not Found",
  "message": "Cliente no encontrado con teléfono: 987654321"
}
```

---

### ✅ Prueba 6: Actualizar Cliente

```http
PUT http://localhost:8080/api/clientes/1
Authorization: Bearer <tu_accessToken>
Content-Type: application/json

{
  "email": "juan.nuevo@gmail.com",
  "notas": "Actualizó su email"
}
```

**Respuesta esperada (200 OK):** Cliente con datos actualizados

**Nota:** Solo se actualizan los campos proporcionados (parcial update)

---

### ✅ Prueba 7: Buscar por Nombre

```http
GET http://localhost:8080/api/clientes/buscar?termino=juan
Authorization: Bearer <tu_accessToken>
```

**Respuesta esperada (200 OK):** Lista de clientes que contengan "juan" en nombre o apellido

---

### ✅ Prueba 8: Filtrar Clientes Sin Membresía

```http
GET http://localhost:8080/api/clientes/filtro/sin-membresia
Authorization: Bearer <tu_accessToken>
```

**Respuesta esperada (200 OK):** Lista de clientes sin `fechaVencimiento`

---

### ✅ Prueba 9: Crear Más Clientes (Para Pruebas Posteriores)

```http
POST http://localhost:8080/api/clientes
Body:
{
  "nombre": "María",
  "apellido": "García",
  "telefono": "912345678",
  "email": "maria.garcia@gmail.com"
}
```

```http
POST http://localhost:8080/api/clientes
Body:
{
  "nombre": "Carlos",
  "apellido": "López",
  "telefono": "923456789"
}
```

---

### ✅ Prueba 10: Eliminar Cliente

```http
DELETE http://localhost:8080/api/clientes/3
Authorization: Bearer <tu_accessToken>
```

**Respuesta esperada (204 No Content):** Sin cuerpo, cliente eliminado

---

## 📊 Estados Calculados del Cliente

El campo `estado` se calcula dinámicamente según:

| **Estado**         | **Condición**                                      |
|--------------------|----------------------------------------------------|
| `sin_membresia`    | `fechaVencimiento == null`                         |
| `qr_deshabilitado` | `qrActivo == false`                                |
| `activo`           | `fechaVencimiento >= HOY && qrActivo == true`      |
| `vencido`          | `fechaVencimiento < HOY`                           |

**Implementado en:** `Cliente.java` método `getEstado()`

---

## 🔍 Validaciones Implementadas

### Al Crear Cliente:
✅ Nombre, apellido, teléfono: **obligatorios**  
✅ Email: formato válido (opcional)  
✅ **Unicidad**: (nombre + apellido + teléfono) debe ser único  
✅ Si existe, lanza `IllegalArgumentException`

### Al Actualizar:
✅ Solo campos NO nulos se actualizan  
✅ NO se puede modificar: `qrAcceso`, `fechaVencimiento` (manejados por el sistema)  
✅ Si cambia teléfono, valida que no genere duplicado

---

## 🗂️ Endpoints Disponibles

| **Método** | **Endpoint**                          | **Descripción**                    |
|------------|---------------------------------------|------------------------------------|
| POST       | `/api/clientes`                       | Crear cliente                      |
| GET        | `/api/clientes`                       | Listar todos                       |
| GET        | `/api/clientes/{id}`                  | Buscar por ID                      |
| PUT        | `/api/clientes/{id}`                  | Actualizar cliente                 |
| DELETE     | `/api/clientes/{id}`                  | Eliminar cliente                   |
| GET        | `/api/clientes/buscar?termino=X`      | Buscar por nombre/apellido         |
| GET        | `/api/clientes/telefono/{telefono}`   | Buscar por teléfono                |
| GET        | `/api/clientes/qr/{qr}`               | Buscar por QR                      |
| GET        | `/api/clientes/filtro/activos`        | Listar con membresía activa        |
| GET        | `/api/clientes/filtro/vencidos`       | Listar con membresía vencida       |
| GET        | `/api/clientes/filtro/sin-membresia`  | Listar sin membresía               |
| GET        | `/api/clientes/filtro/proximos-vencer?dias=7` | Próximos a vencer |

---

## 🎯 Próximos Pasos

Has completado **EPIC 3: Gestión de Clientes**. Ahora puedes continuar con:

### **EPIC 4: Membresías (Catálogo)**
- Crear entidad `Membresia`
- CRUD de planes de membresía (Mensual, Trimestral, etc.)
- Validaciones de precio y duración

### **EPIC 5: Pagos**
- Primer pago (genera QR)
- Renovaciones
- Confirmación manual/automática

### **EPIC 7: QR y Historial**
- Generación de QR tras primer pago
- Regeneración por pérdida/robo
- Historial de QR

---

## ❓ Solución de Problemas

### Error: "Table 'gym.clientes' doesn't exist"
**Causa:** Flyway no ejecutó la migración

**Solución:**
1. Verifica que el archivo esté en `src/main/resources/db/migration/V3__crear_tabla_clientes.sql`
2. Reinicia la aplicación
3. Revisa los logs para ver si Flyway ejecutó

### Error 401: Unauthorized
**Causa:** Token JWT expirado o inválido

**Solución:** Haz login de nuevo y obtén un nuevo `accessToken`

### Error: "Already exists"
**Causa:** Intentas crear un cliente duplicado

**Solución:** Cambia nombre, apellido o teléfono

---

## ✅ Checklist de Completitud

- [x] Migración V3 creada
- [x] Entidad `Cliente` con validaciones
- [x] Repository con queries personalizadas
- [x] DTOs con Bean Validation
- [x] Service con lógica de negocio
- [x] Controller con endpoints REST
- [x] Flyway habilitado
- [ ] Pruebas en Postman realizadas
- [ ] Clientes de prueba creados

---

**¿Todo funcionó correctamente?** Si sí, puedes continuar con EPIC 4 (Membresías). Si no, avísame qué error encontraste y te ayudo a resolverlo. 🚀
