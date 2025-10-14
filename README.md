# VIP-Center-Backend

Backend del sistema de gestión de gimnasios **VIP Center Fit**, desarrollado con Spring Boot 3.4.10 y Java 17.

## 📋 Descripción

Sistema completo de gestión para gimnasios que incluye:
- 🔐 Autenticación y autorización con JWT (Access + Refresh Tokens)
- 👥 Gestión de usuarios del sistema (empleados) con roles y permisos
- 🏃 Gestión de clientes del gimnasio
- 💳 Gestión de membresías y pagos (MercadoPago + Yape)
- 📱 Generación y validación de códigos QR para control de acceso
- 📧 Notificaciones por email (Gmail) y SMS (Twilio)
- � Reembolsos y gestión de pagos
- �📊 Historial de asistencias y reportes

## 🎯 Estado del Proyecto

✅ **Backend COMPLETO y FUNCIONANDO**
- Servidor: `http://localhost:8080`
- Base de datos: MySQL 8.0.42 (gym)
- Usuario admin: `admin@gym.com` / `Admin123!`

## 📚 Documentación para Frontend

Si vas a desarrollar el frontend, consulta estos archivos:

1. **[FRONTEND_QUICKSTART.md](FRONTEND_QUICKSTART.md)** ⚡
   - Quick reference con lo esencial para empezar
   - Ejemplos mínimos de cada endpoint

2. **[FRONTEND_INTEGRATION.md](FRONTEND_INTEGRATION.md)** 📖
   - Guía completa de integración
   - Todos los endpoints documentados
   - Ejemplos de autenticación y manejo de errores

3. **[FRONTEND_EXAMPLES.html](FRONTEND_EXAMPLES.html)** 🧪
   - Ejemplos funcionales listos para probar
   - Abre en navegador y prueba todas las funcionalidades

4. **[YAPE_INTEGRATION_GUIDE.md](YAPE_INTEGRATION_GUIDE.md)** 💳
   - Integración completa de pagos con Yape
   - Testing con credenciales de prueba

5. **[NOTIFICATIONS_REFUNDS_API.md](NOTIFICATIONS_REFUNDS_API.md)** 📧
   - Sistema de notificaciones (email/SMS)
   - API de reembolsos

## 🚀 Tecnologías

- **Java 17**
- **Spring Boot 3.4.10**
  - Spring Web
  - Spring Data JPA
  - Spring Security
  - Spring Validation
- **MySQL 8**
- **Flyway** (migraciones de base de datos)
- **JWT** (autenticación stateless)
- **Lombok** (reducción de código boilerplate)
- **BCrypt** (encriptación de contraseñas)

## 📦 Estructura del Proyecto

```
src/main/java/com/gimnasio/fit/
├── config/              # Configuraciones (Security, JWT, etc.)
├── controller/          # Controladores REST
├── dto/                 # DTOs (Request/Response)
├── entity/              # Entidades JPA
├── repository/          # Repositorios Spring Data
├── service/             # Interfaces de servicios
├── serviceImpl/         # Implementaciones de servicios
└── utils/               # Utilidades
```

## 🗄️ Base de Datos

El proyecto utiliza **Flyway** para control de versiones de la base de datos:

- `V1__crear_tablas_base.sql` - Tablas de usuarios, roles y permisos
- `V2__datos_iniciales.sql` - Datos semilla (admin, roles, permisos)
- `V3__crear_tabla_clientes.sql` - Tabla de clientes del gimnasio

## 🔧 Configuración

### Prerrequisitos

- JDK 17 o superior
- MySQL 8 o superior
- Maven 3.6+

### Variables de Entorno / application.properties

Configura las siguientes propiedades en `src/main/resources/application.properties`:

```properties
# Base de datos
spring.datasource.url=jdbc:mysql://localhost:3306/gimnasio_db
spring.datasource.username=tu_usuario
spring.datasource.password=tu_password

# JWT
jwt.secret=tu_clave_secreta_muy_larga_y_segura
jwt.expiration=3600000
jwt.refresh-expiration=604800000
```

### Instalación

1. Clonar el repositorio:
```bash
git clone https://github.com/N-DylanKdzx/VIP-Center-Backend.git
cd VIP-Center-Backend
```

2. Crear la base de datos:
```sql
CREATE DATABASE gimnasio_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

3. Compilar el proyecto:
```bash
mvn clean install
```

4. Ejecutar la aplicación:
```bash
mvn spring-boot:run
```

La aplicación estará disponible en `http://localhost:8080`

## 🔑 Credenciales Iniciales

El sistema crea automáticamente un usuario administrador:

- **Usuario**: `admin`
- **Contraseña**: `Admin123!`

## 📝 API Endpoints

### Autenticación (`/api/auth`)

- `POST /login` - Iniciar sesión (devuelve access + refresh token)
- `POST /refresh` - Renovar access token
- `GET /me` - Obtener datos del usuario autenticado
- `POST /logout` - Cerrar sesión

### Usuarios (`/api/usuarios`)

- `GET /` - Listar todos los usuarios
- `GET /{id}` - Obtener usuario por ID
- `POST /` - Crear nuevo usuario
- `PUT /{id}` - Actualizar usuario
- `DELETE /{id}` - Eliminar usuario

### Clientes (`/api/clientes`)

- `GET /` - Listar todos los clientes
- `GET /{id}` - Obtener cliente por ID
- `POST /` - Crear nuevo cliente
- `PUT /{id}` - Actualizar cliente
- `DELETE /{id}` - Eliminar cliente
- `GET /buscar?termino={texto}` - Buscar por nombre/apellido/teléfono
- `GET /telefono/{telefono}` - Buscar por teléfono
- `GET /qr/{qrAcceso}` - Buscar por código QR
- `GET /filtro/sin-membresia` - Clientes sin membresía
- `GET /filtro/activos` - Clientes con membresía activa
- `GET /filtro/vencidos` - Clientes con membresía vencida
- `GET /filtro/proximos-vencer?dias={dias}` - Clientes próximos a vencer

### Roles (`/api/roles`)

- `GET /` - Listar todos los roles
- `GET /{id}` - Obtener rol por ID

### Permisos (`/api/permisos`)

- `GET /` - Listar todos los permisos

## 🔐 Seguridad

- **JWT Tokens**: Access token (1 hora) + Refresh token (7 días)
- **BCrypt**: Encriptación de contraseñas con salt
- **CORS**: Configurado para desarrollo (ajustar en producción)
- **Autorización**: Basada en roles y permisos granulares

## 📖 Documentación Adicional

- `GUIA_CLIENTES_EPIC3.md` - Guía de implementación de gestión de clientes
- `PRUEBAS_POSTMAN_CLIENTES.md` - Guía de pruebas con Postman
- `CORRECCIONES.md` - Registro de correcciones y mejoras
- `SOLUCION_ERROR_500.md` - Solución a errores comunes

## 🛣️ Roadmap

- [x] EPIC 1: Infraestructura base
- [x] EPIC 2: Autenticación y autorización
- [x] EPIC 3: Gestión de clientes
- [ ] EPIC 4: Catálogo de membresías
- [ ] EPIC 5: Gestión de pagos
- [ ] EPIC 7: Códigos QR y regeneración
- [ ] EPIC 8: Control de asistencias
- [ ] EPIC 9: Reportes y analytics

## 👥 Autor

Dylan Kdz - [GitHub](https://github.com/N-DylanKdzx)

## 📄 Licencia

Este proyecto está bajo licencia privada.

---

⭐ Si te gusta este proyecto, dale una estrella en GitHub!
