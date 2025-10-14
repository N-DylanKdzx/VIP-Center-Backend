# 📜 Sistema de Historial de Accesos

## 📋 Resumen

Sistema completo de auditoría que registra todos los accesos y eventos importantes del sistema:
- ✅ Logins exitosos y fallidos
- ✅ Cambios de contraseña
- ✅ Logouts
- ✅ Detección de navegador y sistema operativo
- ✅ Registro de IP (con soporte para proxies)
- ✅ Consultas paginadas y filtros

---

## 🗂️ Archivos Creados

### 1. **Migración SQL**
- `src/main/resources/db/migration/V6__create_historial_acceso.sql`
- Tabla: `historial_acceso`
- Índices optimizados para consultas rápidas

### 2. **Entity**
- `src/main/java/com/gimnasio/fit/entity/HistorialAcceso.java`
- Enum `TipoEvento` con 10 tipos de eventos

### 3. **Repository**
- `src/main/java/com/gimnasio/fit/repository/HistorialAccesoRepository.java`
- 10+ queries especializadas

### 4. **DTO**
- `src/main/java/com/gimnasio/fit/dto/HistorialAccesoDTO.java`
- Extrae info del User-Agent (navegador, SO)

### 5. **Service & ServiceImpl**
- `src/main/java/com/gimnasio/fit/service/HistorialAccesoService.java`
- `src/main/java/com/gimnasio/fit/serviceImpl/HistorialAccesoServiceImpl.java`
- Métodos de registro y consulta

### 6. **AuthController Actualizado**
- Integrado con historial
- Registra automáticamente:
  - Login exitoso
  - Login fallido
  - Logout
  - Cambio de contraseña

---

## 🎯 Tipos de Eventos

```java
public enum TipoEvento {
    LOGIN,                  // Inicio de sesión exitoso
    LOGOUT,                 // Cierre de sesión
    LOGIN_FAILED,           // Intento fallido
    PASSWORD_CHANGE,        // Cambio de contraseña
    PASSWORD_RESET,         // Restablecimiento
    PROFILE_UPDATE,         // Actualización de perfil
    TOKEN_REFRESH,          // Renovación de token
    UNAUTHORIZED_ACCESS,    // Acceso no autorizado
    ACCOUNT_LOCKED,         // Cuenta bloqueada
    ACCOUNT_UNLOCKED        // Cuenta desbloqueada
}
```

---

## 🔌 API Endpoints

### 1. **Obtener Mi Historial** (Usuario Autenticado)
```http
GET /api/auth/usuarios/me/historial?page=0&size=20
Authorization: Bearer <token>
```

**Respuesta:**
```json
{
  "content": [
    {
      "id": 1,
      "username": "admin@vipgym.com",
      "tipoEvento": "LOGIN",
      "descripcionEvento": "Inicio de sesión exitoso",
      "ipAddress": "192.168.1.100",
      "navegador": "Chrome",
      "sistemaOperativo": "Windows",
      "exitoso": true,
      "fechaHora": "2025-10-14T10:30:00",
      "detalles": null
    },
    {
      "id": 2,
      "username": "admin@vipgym.com",
      "tipoEvento": "PASSWORD_CHANGE",
      "descripcionEvento": "Cambio de contraseña",
      "ipAddress": "192.168.1.100",
      "navegador": "Chrome",
      "sistemaOperativo": "Windows",
      "exitoso": true,
      "fechaHora": "2025-10-14T09:15:00",
      "detalles": null
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 20
  },
  "totalElements": 45,
  "totalPages": 3
}
```

---

## 📊 Estructura de la Tabla

```sql
CREATE TABLE historial_acceso (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    username VARCHAR(100) NOT NULL,
    tipo_evento VARCHAR(50) NOT NULL,
    ip_address VARCHAR(45),          -- IPv4 o IPv6
    user_agent TEXT,                 -- Navegador/cliente
    detalles TEXT,                   -- JSON con info adicional
    exitoso BOOLEAN DEFAULT TRUE,
    fecha_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT fk_historial_usuario 
        FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE,
    
    INDEX idx_usuario_id (usuario_id),
    INDEX idx_username (username),
    INDEX idx_tipo_evento (tipo_evento),
    INDEX idx_fecha_hora (fecha_hora),
    INDEX idx_exitoso (exitoso)
);
```

---

## 🔧 Métodos del Service

### Registro de Eventos

```java
// Login exitoso
historialAccesoService.registrarLoginExitoso(
    usuarioId, username, ip, userAgent
);

// Login fallido
historialAccesoService.registrarLoginFallido(
    username, ip, userAgent, "Credenciales incorrectas"
);

// Logout
historialAccesoService.registrarLogout(
    usuarioId, username, ip, userAgent
);

// Cambio de contraseña
historialAccesoService.registrarCambioPassword(
    usuarioId, username, ip, userAgent
);
```

### Consultas

```java
// Historial paginado de un usuario
Page<HistorialAccesoDTO> historial = 
    historialAccesoService.obtenerHistorialUsuario(usuarioId, 0, 20);

// Últimos N accesos
List<HistorialAccesoDTO> ultimos = 
    historialAccesoService.obtenerUltimosAccesos(usuarioId, 10);

// Intentos fallidos recientes (últimas N horas)
List<HistorialAccesoDTO> fallidos = 
    historialAccesoService.obtenerIntentosfallidosRecientes(24);

// Verificar muchos intentos fallidos
boolean bloqueado = historialAccesoService.tieneMuchosIntentosFallidos(
    username, 5, 30  // 5 intentos en 30 minutos
);

// Último acceso exitoso
HistorialAccesoDTO ultimo = 
    historialAccesoService.obtenerUltimoAccesoExitoso(usuarioId);

// Historial por rango de fechas
List<HistorialAccesoDTO> rango = 
    historialAccesoService.obtenerHistorialPorFechas(
        usuarioId, inicio, fin
    );
```

---

## 🎨 Frontend - Ejemplo de Uso

### TypeScript Interface

```typescript
interface HistorialAccesoDTO {
  id: number;
  username: string;
  tipoEvento: string;
  descripcionEvento: string;
  ipAddress: string;
  navegador: string;
  sistemaOperativo: string;
  exitoso: boolean;
  fechaHora: string;
  detalles?: string;
}

interface PaginaHistorial {
  content: HistorialAccesoDTO[];
  pageable: {
    pageNumber: number;
    pageSize: number;
  };
  totalElements: number;
  totalPages: number;
}
```

### API Service

```typescript
// src/api/historialApi.ts
import axiosClient from './axiosClient';

export const historialApi = {
  obtenerMiHistorial: async (page = 0, size = 20) => {
    const { data } = await axiosClient.get<PaginaHistorial>(
      `/auth/usuarios/me/historial`,
      { params: { page, size } }
    );
    return data;
  }
};
```

### React Component

```tsx
import React, { useEffect, useState } from 'react';
import { historialApi } from '@/api/historialApi';

const MiHistorialPage: React.FC = () => {
  const [historial, setHistorial] = useState<PaginaHistorial | null>(null);
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);

  useEffect(() => {
    cargarHistorial();
  }, [page]);

  const cargarHistorial = async () => {
    try {
      setLoading(true);
      const data = await historialApi.obtenerMiHistorial(page, 20);
      setHistorial(data);
    } catch (error) {
      console.error('Error al cargar historial:', error);
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div>Cargando...</div>;

  return (
    <div className="container mx-auto p-4">
      <h1 className="text-2xl font-bold mb-4">Mi Historial de Accesos</h1>
      
      <table className="min-w-full bg-white">
        <thead>
          <tr>
            <th>Fecha</th>
            <th>Evento</th>
            <th>IP</th>
            <th>Navegador</th>
            <th>SO</th>
            <th>Estado</th>
          </tr>
        </thead>
        <tbody>
          {historial?.content.map((item) => (
            <tr key={item.id}>
              <td>{new Date(item.fechaHora).toLocaleString()}</td>
              <td>
                <span className="font-medium">{item.descripcionEvento}</span>
              </td>
              <td className="text-gray-600">{item.ipAddress}</td>
              <td>{item.navegador}</td>
              <td>{item.sistemaOperativo}</td>
              <td>
                {item.exitoso ? (
                  <span className="text-green-600">✓ Exitoso</span>
                ) : (
                  <span className="text-red-600">✗ Fallido</span>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      
      {/* Paginación */}
      <div className="flex justify-center gap-2 mt-4">
        <button
          disabled={page === 0}
          onClick={() => setPage(page - 1)}
          className="px-4 py-2 bg-blue-500 text-white rounded disabled:bg-gray-300"
        >
          Anterior
        </button>
        <span className="px-4 py-2">
          Página {page + 1} de {historial?.totalPages}
        </span>
        <button
          disabled={page >= (historial?.totalPages ?? 0) - 1}
          onClick={() => setPage(page + 1)}
          className="px-4 py-2 bg-blue-500 text-white rounded disabled:bg-gray-300"
        >
          Siguiente
        </button>
      </div>
    </div>
  );
};

export default MiHistorialPage;
```

---

## 🔐 Seguridad y Privacidad

### Datos Registrados
- ✅ IP del cliente (con soporte para proxies)
- ✅ User-Agent (navegador y SO)
- ✅ Fecha y hora exacta
- ✅ Tipo de evento
- ✅ Éxito/fallo

### NO se registra:
- ❌ Contraseñas
- ❌ Tokens completos
- ❌ Información sensible personal

### Retención de Datos
- Por defecto: Sin límite
- Recomendado: Implementar limpieza automática después de X meses

```sql
-- Ejemplo: Eliminar registros antiguos (más de 6 meses)
DELETE FROM historial_acceso 
WHERE fecha_hora < DATE_SUB(NOW(), INTERVAL 6 MONTH);
```

---

## 📈 Métricas y Reportes

### Consultas Útiles para Admins

```sql
-- Top 10 usuarios con más accesos
SELECT username, COUNT(*) as total_accesos
FROM historial_acceso
WHERE tipo_evento = 'LOGIN'
GROUP BY username
ORDER BY total_accesos DESC
LIMIT 10;

-- Intentos fallidos del día
SELECT username, COUNT(*) as intentos
FROM historial_acceso
WHERE tipo_evento = 'LOGIN_FAILED'
  AND DATE(fecha_hora) = CURDATE()
GROUP BY username
HAVING intentos > 3;

-- Accesos por hora del día
SELECT HOUR(fecha_hora) as hora, COUNT(*) as accesos
FROM historial_acceso
WHERE tipo_evento = 'LOGIN'
  AND DATE(fecha_hora) = CURDATE()
GROUP BY hora
ORDER BY hora;

-- IPs sospechosas (múltiples usuarios desde misma IP)
SELECT ip_address, COUNT(DISTINCT username) as usuarios
FROM historial_acceso
WHERE tipo_evento = 'LOGIN'
GROUP BY ip_address
HAVING usuarios > 5;
```

---

## 🚀 Próximas Mejoras (Opcionales)

### 1. **Endpoint para Admins**
```java
@GetMapping("/api/admin/historial")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<?> obtenerHistorialGlobal(
    @RequestParam(required = false) String username,
    @RequestParam(required = false) String tipoEvento,
    @RequestParam(defaultValue = "0") int page
) {
    // Implementar filtros avanzados
}
```

### 2. **Alertas Automáticas**
- Email al admin cuando hay 10+ intentos fallidos en 1 hora
- Notificación de acceso desde IP nueva
- Alerta de cambio de contraseña

### 3. **Dashboard de Seguridad**
- Gráficos de accesos por día
- Mapa de IPs
- Lista de IPs bloqueadas

### 4. **Exportación**
- Exportar historial a CSV/Excel
- Generar reportes PDF

### 5. **Geolocalización**
- Agregar columna `pais`, `ciudad`
- Usar API de geolocalización por IP
- Alertas de acceso desde país inusual

---

## ✅ Testing

### Probar Login Exitoso
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@vipgym.com","password":"Admin123*"}'

# Luego verificar historial
curl -X GET http://localhost:8080/api/auth/usuarios/me/historial \
  -H "Authorization: Bearer <token>"
```

### Probar Login Fallido
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@vipgym.com","password":"wrongpassword"}'

# Verificar que se registró el intento fallido en BD
```

### Verificar en Base de Datos
```sql
SELECT * FROM historial_acceso 
ORDER BY fecha_hora DESC 
LIMIT 10;
```

---

## 🎉 Resumen

El sistema de historial de accesos está **100% funcional** y registra automáticamente:

✅ **Eventos registrados automáticamente:**
- Login exitoso → `LOGIN`
- Login fallido → `LOGIN_FAILED`
- Logout → `LOGOUT`
- Cambio contraseña → `PASSWORD_CHANGE`

✅ **Información capturada:**
- Usuario (ID + email)
- IP real (con soporte para proxies)
- Navegador y Sistema Operativo
- Fecha y hora exacta
- Éxito/fallo del evento

✅ **API disponible:**
- `GET /api/auth/usuarios/me/historial` → Historial del usuario autenticado (paginado)

✅ **Backend compilado:** 0 errores

**¡Listo para usar!** 🚀
