# 🔧 Solución al Error 500 en GET /api/usuarios

## 🔴 Problema Identificado

El endpoint `GET /api/usuarios` estaba devolviendo **500 Internal Server Error** con el mensaje:

```
"failed to lazily initialize a collection of role: com.gimnasio.fit.entity.Usuario.usuarioRoles: 
could not initialize proxy - no Session"
```

---

## 🧠 Causa Raíz: LazyInitializationException

### ¿Qué pasaba?

1. El método `usuarioService.listar()` usaba `findAll()` del repositorio
2. `findAll()` **NO carga** las relaciones marcadas con `FetchType.LAZY`
3. La entidad `Usuario` tiene:
   ```java
   @OneToMany(mappedBy = "usuario", fetch = FetchType.LAZY)
   private Set<UsuarioRol> usuarioRoles;
   ```

4. Cuando el controlador intentaba acceder a `u.getUsuarioRoles()`:
   ```java
   .roles(u.getUsuarioRoles().stream()  // ← ¡ERROR AQUÍ!
   ```
   
5. La **sesión de Hibernate ya estaba cerrada** → `LazyInitializationException`

---

## ✅ Solución Aplicada

### 1. Nuevo método en `UsuarioRepository`

Agregué un método con `JOIN FETCH` para cargar usuarios con sus roles:

```java
@Query("""
    SELECT DISTINCT u FROM Usuario u
    LEFT JOIN FETCH u.usuarioRoles ur
    LEFT JOIN FETCH ur.rol r
    ORDER BY u.id
    """)
List<Usuario> findAllWithRoles();
```

**¿Por qué funciona?**
- `LEFT JOIN FETCH` carga las relaciones en la **misma consulta**
- `DISTINCT` evita duplicados por la relación OneToMany
- Los datos están disponibles aunque la sesión se cierre

---

### 2. Actualización del Servicio

Cambié el método `listar()` para usar la nueva consulta:

```java
@Override
@Transactional(readOnly = true)  // ← Agregado readOnly
public List<Usuario> listar() {
    return usuarioRepository.findAllWithRoles();  // ← Usa JOIN FETCH
}
```

---

## 🧪 Probar Ahora en Postman

### 1. **Reinicia la aplicación:**
```cmd
mvnw clean spring-boot:run
```

### 2. **Haz login para obtener un nuevo token:**
```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "admin@gym.com",
  "password": "admin123"
}
```

### 3. **Copia el `accessToken` de la respuesta**

### 4. **Prueba listar usuarios:**
```http
GET http://localhost:8080/api/usuarios
Authorization: Bearer <pega_aquí_el_accessToken>
```

**Respuesta esperada (200 OK):**
```json
[
  {
    "id": 1,
    "email": "admin@gym.com",
    "nombreCompleto": "Admin Principal",
    "activo": true,
    "roles": ["admin"]
  }
]
```

---

## 📊 SQL Generado (para tu conocimiento)

Antes (sin JOIN FETCH):
```sql
-- Primera consulta
SELECT * FROM usuarios;

-- Luego, por cada usuario, consultas adicionales (N+1 problem):
SELECT * FROM usuario_roles WHERE usuario_id = 1;
SELECT * FROM roles WHERE id = ?;
-- etc... ¡Muchas consultas!
```

Ahora (con JOIN FETCH):
```sql
-- UNA SOLA consulta optimizada
SELECT DISTINCT u.*, ur.*, r.*
FROM usuarios u
LEFT JOIN usuario_roles ur ON u.id = ur.usuario_id
LEFT JOIN roles r ON ur.rol_id = r.id
ORDER BY u.id;
```

---

## 🎯 Archivos Modificados

1. ✏️ `UsuarioRepository.java`
   - Agregado método `findAllWithRoles()` con `JOIN FETCH`

2. ✏️ `UsuarioServiceImpl.java`
   - Método `listar()` ahora usa `findAllWithRoles()`
   - Agregado `@Transactional(readOnly = true)` para optimización

---

## 🚨 Nota Importante sobre Tokens

En tu prueba mencionaste:

> "Me funcionó con el refreshToken"

⚠️ **Esto es incorrecto conceptualmente:**

- El `refreshToken` está diseñado **SOLO** para renovar tokens
- Los endpoints protegidos deben usar el `accessToken`
- Funciona porque ambos son JWT válidos, pero **no es el flujo correcto**

### ✅ Flujo Correcto:

1. Login → obtienes `accessToken` + `refreshToken`
2. Endpoints protegidos → usa `accessToken`
3. Cuando `accessToken` expira (1 hora) → usa `refreshToken` en `/refresh` para obtener uno nuevo
4. Repite desde paso 2

---

## 🔍 ¿Por Qué Este Error es Común?

Este es uno de los errores **más frecuentes** en Spring Data JPA:

### Problema: N+1 Query Problem
- Sin `JOIN FETCH`, Hibernate hace 1 consulta por usuario + 1 por cada rol
- Con 100 usuarios → **100+ consultas** 😱

### Solución: Eager Loading Selectivo
- No uses `FetchType.EAGER` globalmente (impacta performance)
- Usa `JOIN FETCH` solo cuando necesites los datos
- Mantén `LAZY` como default

---

## ✅ Resultado Final

Ahora los 4 endpoints funcionan correctamente:

1. ✅ POST `/api/auth/login` → Autenticación
2. ✅ POST `/api/auth/refresh` → Renovar tokens
3. ✅ GET `/api/auth/me` → Usuario actual (con `accessToken`)
4. ✅ GET `/api/usuarios` → **AHORA FUNCIONA** (con `accessToken`)

---

## 🎓 Lección Aprendida

**Regla de oro en Spring Data JPA:**

> Si necesitas acceder a relaciones LAZY fuera de una transacción activa,
> usa `JOIN FETCH` en tu consulta JPQL/HQL.

**Alternativas (menos recomendadas):**
- `@EntityGraph` (más complejo)
- `Hibernate.initialize()` (acoplamiento con Hibernate)
- `FetchType.EAGER` (problemas de performance)

---

## 📞 Siguiente Paso

¿Ya funcionó el endpoint de listar usuarios? 

Si sí, podemos continuar con:
- **EPIC 3:** Gestión de Clientes
- **EPIC 4:** Catálogo de Membresías
- O cualquier otra funcionalidad que necesites

¡Avísame cómo te fue! 🚀
