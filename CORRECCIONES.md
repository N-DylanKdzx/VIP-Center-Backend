# 🔧 Correcciones Aplicadas al Proyecto VIP-Center-Fit

## ✅ Problemas Resueltos

### 1. **Filtro JWT excluía incorrectamente `/api/auth/me`**
**Antes:** El filtro excluía toda la ruta `/api/auth/**`, incluyendo `/me` que DEBE validar JWT.

**Después:** Solo se excluyen `/api/auth/login` y `/api/auth/refresh`.

```java
// JwtAuthenticationFilter.java - Método shouldNotFilter()
return path.equals("/api/auth/login") || path.equals("/api/auth/refresh");
```

---

### 2. **Manejo de errores JWT mejorado**
**Antes:** Todas las excepciones JWT se capturaban genéricamente sin información.

**Después:** Excepciones específicas con mensajes útiles:
- Token expirado
- Firma inválida
- Token malformado
- Otros errores

---

### 3. **SecurityConfig actualizado**
**Antes:** Permitía todo `/api/auth/**` como público.

**Después:** Solo permite específicamente `/login` y `/refresh`.

```java
.requestMatchers("/api/auth/login", "/api/auth/refresh").permitAll()
```

---

### 4. **Manejadores de excepciones agregados**
- `JwtAuthenticationEntryPoint`: Respuestas JSON para errores 401
- `GlobalExceptionHandler`: Manejo consistente de excepciones en toda la API

---

## 🧪 Pruebas en Postman

### ✅ Endpoint 1: Login (Público)
```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "email": "admin@gym.com",
  "password": "admin123"
}
```

**Respuesta esperada (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "userId": 1,
  "email": "admin@gym.com",
  "nombreCompleto": "Admin Principal",
  "roles": ["admin"],
  "permisos": ["usuarios.crear", "usuarios.ver", ...]
}
```

---

### ✅ Endpoint 2: Refresh Token (Público)
```http
POST http://localhost:8080/api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "<pega_aquí_el_refreshToken_del_login>"
}
```

**Respuesta esperada (200 OK):**
Misma estructura que login con nuevos tokens.

---

### ✅ Endpoint 3: Me (Protegido - **AHORA FUNCIONA**)
```http
GET http://localhost:8080/api/auth/me
Authorization: Bearer <pega_aquí_el_accessToken>
```

**Respuesta esperada (200 OK):**
```json
{
  "id": 1,
  "email": "admin@gym.com",
  "nombre": "Admin",
  "apellido": "Principal",
  "roles": ["admin"],
  "permisos": ["usuarios.crear", "usuarios.ver", ...]
}
```

**Si NO incluyes el token o es inválido (401):**
```json
{
  "timestamp": "2025-10-03T...",
  "status": 401,
  "error": "Unauthorized",
  "message": "Credenciales inválidas o token no proporcionado",
  "path": "/api/auth/me"
}
```

---

### ✅ Endpoint 4: Listar Usuarios (Protegido)
```http
GET http://localhost:8080/api/usuarios
Authorization: Bearer <accessToken>
```

**Respuesta esperada (200 OK o 204 No Content):**
Lista de usuarios o sin contenido si está vacía.

---

## 🔍 Errores Comunes y Soluciones

### ❌ Error 401: "Token expirado"
**Causa:** El `accessToken` solo dura 1 hora (3600 segundos).

**Solución:** Usa el endpoint `/refresh` con tu `refreshToken` para obtener un nuevo `accessToken`.

---

### ❌ Error 401: "Firma de token inválida"
**Causa:** 
1. El `app.security.jwt.secret` cambió después de generar el token.
2. Token copiado incorrectamente (espacios, saltos de línea).

**Solución:** 
1. Reinicia el servidor y haz login de nuevo.
2. Verifica que copiaste el token completo sin espacios.

---

### ❌ Error 401: "Token malformado"
**Causa:** El formato del token no es válido (falta "Bearer" o está corrupto).

**Solución:** Asegúrate de que el header sea:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

---

### ❌ Error 400: Credenciales incorrectas
**Causa:** Email o contraseña incorrectos en `/login`.

**Solución:** Verifica que el usuario exista en la BD:
```sql
SELECT * FROM usuarios WHERE email = 'admin@gym.com';
```

---

## 📁 Archivos Modificados

1. ✏️ `JwtAuthenticationFilter.java` - Corregido método `shouldNotFilter()` y manejo de excepciones
2. ✏️ `SecurityConfig.java` - Rutas públicas específicas + `AuthenticationEntryPoint`
3. ✨ `JwtAuthenticationEntryPoint.java` - **NUEVO** - Respuestas JSON para errores 401
4. ✨ `GlobalExceptionHandler.java` - **NUEVO** - Manejo global de excepciones

---

## 🎯 Próximos Pasos Recomendados

### Opcional pero Recomendado:

1. **Configurar CORS globalmente** (si tienes frontend separado):
```java
// En SecurityConfig.java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("http://localhost:5173")); // Tu frontend
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    config.setAllowedHeaders(List.of("*"));
    config.setAllowCredentials(true);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
}
```

2. **Mejorar la clave JWT** (en `application.properties`):
```properties
# Generar una clave más robusta (mínimo 256 bits)
app.security.jwt.secret=TU_CLAVE_SECRETA_MUY_LARGA_Y_ALEATORIA_DE_AL_MENOS_32_CARACTERES_123456789
```

3. **Agregar logging** para debugging:
```properties
# En application.properties
logging.level.com.gimnasio.fit.config=DEBUG
```

---

## 🚀 Cómo Reiniciar y Probar

1. **Detén la aplicación** si está corriendo
2. **Compila:**
   ```cmd
   mvnw clean install
   ```
3. **Ejecuta:**
   ```cmd
   mvnw spring-boot:run
   ```
4. **Verifica logs** que no haya errores al iniciar
5. **Prueba en Postman** los 4 endpoints en orden

---

## 📞 Si Algo No Funciona

Verifica:
1. ✅ La BD MySQL está corriendo
2. ✅ La tabla `usuarios` tiene el usuario admin
3. ✅ Los logs no muestran errores de JWT
4. ✅ Copiaste el token completo en el header `Authorization`
5. ✅ El formato del header es: `Bearer <token>`

---

## 🎉 ¡Listo!

Ahora los 4 endpoints deberían funcionar correctamente:
- ✅ POST `/api/auth/login`
- ✅ POST `/api/auth/refresh`  
- ✅ GET `/api/auth/me` (con JWT)
- ✅ GET `/api/usuarios` (con JWT)
