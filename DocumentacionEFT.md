# Documentación EFT - Evaluación Final Trimestral

## Minimarket Plus API v2.0

**Autor:** Mauricio Mora  
**Fecha:** Julio 2026  
**Plataforma:** Spring Boot 3.4.1 / Java 17  
**Dependencias:** Spring Security, JWT (jjwt 0.12.6), Spring HATEOAS, OpenAPI/Swagger, H2 Database

---

## 1. Resumen de Cambios y Optimizaciones

### 1.1 Autenticación JWT

Se implementó un sistema completo de autenticación basado en JSON Web Tokens (JWT):

- **JwtUtil.java**: Generación, validación y extracción de claims de tokens JWT usando HMAC-SHA con clave secreta Base64.
- **JwtAuthenticationFilter.java**: Filtro `OncePerRequestFilter` que intercepta cada petición HTTP, valida el token del header `Authorization: Bearer <token>` y establece la autenticación en el `SecurityContext`.
- **AuthController.java**: Endpoint `POST /api/auth/login` que recibe credenciales, autentica al usuario y retorna un token JWT con los roles del usuario.
- **LoginRequest.java / LoginResponse.java**: Modelos de transferencia de datos para el flujo de autenticación.

### 1.2 Autorización Basada en Roles

Se definieron tres roles con permisos claros y diferenciados:

| Rol | Permisos |
|-----|----------|
| **ADMINISTRADOR** | Acceso total: CRUD productos, categorías, usuarios, inventario, ventas, detalles de venta, sucursales |
| **CAJERO** | Listar productos, ver inventario, listar/crear ventas, agregar/modificar/eliminar items del carrito |
| **CLIENTE** | Listar productos, agregar/modificar/eliminar items del carrito |

La autorización se implementa mediante anotaciones `@PreAuthorize` en cada método de los controllers.

### 1.3 SecurityConfig Rediseñado

- Sesiones stateless (sin estado en servidor) - cada petición se valida con JWT
- Filtro JWT antes del `UsernamePasswordAuthenticationFilter`
- Endpoints públicos: `/public/**`, `/swagger-ui/**`, `/v3/api-docs/**`, `/api/auth/**`
- Todos los demás endpoints requieren JWT válido

### 1.4 Nueva Entidad: Sucursal

Se agregó soporte para sucursales del minimarket:

- **Sucursal.java**: Entidad con id, nombre, dirección y teléfono
- **SucursalRepository.java**: Repositorio JPA
- **SucursalService.java / SucursalServiceImpl.java**: Interfaz e implementación del servicio
- **SucursalController.java**: API REST completa con HATEOAS

Los productos ahora tienen una relación ManyToOne con Sucursal, permitiendo consultar disponibilidad por sucursal.

### 1.5 Datos de Prueba Cargados

| Tipo | Datos |
|------|-------|
| Roles | ADMINISTRADOR, CAJERO, CLIENTE |
| Usuarios | admin/admin123, cajero1/cajero123, cliente1/cliente123 |
| Sucursales | Minimarket Centro (Santiago), Minimarket Norte (Valparaíso) |
| Categorías | Lacteos, Bebidas, Alimentos, Limpieza |
| Productos | 10 items: Leche, Queso, Yogurt, Jugo Natural, Cafe, Pan, Arroz, Detergente, Jabon, Gaseosa Cola, Fideos |
| Inventario | 5 movimientos (entradas y salidas) |
| Ventas | 2 ventas con 4 detalles |
| Carrito | 3 items para cliente1 |

### 1.6 OpenAPI/Swagger Actualizado

- Esquema de seguridad cambiado de HTTP Basic a **Bearer JWT**
- Descripción de cada endpoint actualizada con detalles de roles requeridos
- Anotaciones `@Operation` y `@ApiResponses` renovadas en todos los controllers
- Swagger UI accesible sin autenticación en `/swagger-ui.html`

### 1.7 HATEOAS Mejorado

- Enlaces de navegación actualizados en todos los controllers
- Nuevo enlace `sucursal` en respuestas de productos
- Nuevo enlace `productos-disponibles` en respuestas de sucursales
- Enlace `usuario-vendedor` en respuestas de ventas
- Enlace `productos-en-categoria` en respuestas de categorías

---

## 2. Pruebas de Seguridad

### 2.1 Criterio de Eliminación de Pruebas Anteriores

Se eliminaron **todos** los archivos de test existentes (10 archivos, ~81 pruebas) y sus informes respectivos:
- `UsuarioTest.java`, `UsuarioServiceTest.java`, `UsuarioAuthServiceTest.java`
- `CarritoServiceTest.java`, `InventarioServiceTest.java`, `InventarioServiceSecurityTest.java`
- `ProductoServiceSecurityTest.java`, `VentaServiceTest.java`, `VentaServiceSecurityTest.java`
- Informes: `INFORME_IMPLEMENTACION.md`, `INFORME_SEMANA5.md`, `INFORME_SEMANA6.md`, `INFORME_SEMANA7.md`, `VALIDACION_SEMANA7.md`

**Razón:** Las pruebas anteriores simulaban verificación de roles mediante métodos helper locales (ej. `tieneRolAdmin()`), pero el código de producción NO implementaba autorización real. Las nuevas pruebas validan el sistema de seguridad real con JWT y `@PreAuthorize`.

### 2.2 Pruebas de Seguridad Nuevas

#### Prueba 1: JwtUtilTest - Generación y Extracción de Token
```java
testGeneracionYExtraccionDeToken()
```
Verifica que un token JWT se genere correctamente y que se pueda extraer el username del token.

#### Prueba 2: JwtUtilTest - Validación de Token Válido
```java
testValidacionDeTokenConUsuarioCorrecto()
```
Confirma que un token generado para un usuario específico es validado correctamente por ese mismo usuario.

#### Prueba 3: JwtUtilTest - Rechazo de Token con Usuario Incorrecto
```java
testRechazoDeTokenConUsuarioIncorrecto()
```
Verifica que un token válido para un usuario NO es aceptado por un usuario diferente.

#### Prueba 4: JwtUtilTest - Detección de Token con Formato Inválido
```java
testDeteccionDeTokenConFormatoInvalido()
```
Confirma que un token con formato inválido es detectado y rechazado.

#### Prueba 5: JwtUtilTest - Extracción de Roles desde Token
```java
testExtraccionDeRolesDesdeToken()
```
Verifica que los roles codificados en el token se extraen correctamente.

#### Prueba 6: SecurityAuthorizationTest - Admin Accede a Todos los Endpoints
```java
testAdministradorAccedeATodosLosEndpoints()
```
Verifica que el rol ADMINISTRADOR puede acceder a productos, ventas, inventario, usuarios y categorías.

#### Prueba 7: SecurityAuthorizationTest - Cajero Accede a Productos, Ventas e Inventario
```java
testCajeroAccedeAProductosVentasEInventario()
```
Confirma que el rol CAJERO puede listar productos, ventas e inventario.

#### Prueba 8: SecurityAuthorizationTest - Cajero Denegado en Usuarios
```java
testCajeroNoAccedeAGestionDeUsuarios()
```
Verifica que el rol CAJERO recibe HTTP 403 (Forbidden) al intentar gestionar usuarios.

#### Prueba 9: SecurityAuthorizationTest - Cliente Solo Lista Productos
```java
testClienteSoloListaProductos()
```
Confirma que el rol CLIENTE puede listar productos y categorías.

#### Prueba 10: SecurityAuthorizationTest - Cliente Denegado en Ventas e Inventario
```java
testClienteNoAccedeAVentasNiInventario()
```
Verifica que el rol CLIENTE recibe 403 en ventas, inventario y usuarios.

#### Prueba 11: MinimarketApplicationTests - Contexto Spring
```java
contextLoads()
```
Verifica que el contexto de la aplicación Spring carga correctamente.

---

## 3. Resultados de Pruebas de Seguridad

### JwtUtilTest (5 pruebas)

| Prueba | Descripción | Resultado |
|--------|-------------|-----------|
| `testGeneracionYExtraccionDeToken` | Generación y extracción JWT | **APROBADA** |
| `testValidacionDeTokenConUsuarioCorrecto` | Validación token válido | **APROBADA** |
| `testRechazoDeTokenConUsuarioIncorrecto` | Rechazo usuario incorrecto | **APROBADA** |
| `testDeteccionDeTokenConFormatoInvalido` | Detección token inválido | **APROBADA** |
| `testExtraccionDeRolesDesdeToken` | Extracción de roles | **APROBADA** |

### SecurityAuthorizationTest (5 pruebas)

| Prueba | Descripción | Resultado |
|--------|-------------|-----------|
| `testAdministradorAccedeATodosLosEndpoints` | Admin accede a todo (productos, ventas, inventario, usuarios, categorías) | **APROBADA** |
| `testCajeroAccedeAProductosVentasEInventario` | Cajero accede a productos, ventas e inventario | **APROBADA** |
| `testCajeroNoAccedeAGestionDeUsuarios` | Cajero denegado en usuarios (403 Forbidden) | **APROBADA** |
| `testClienteSoloListaProductos` | Cliente accede a productos y categorías | **APROBADA** |
| `testClienteNoAccedeAVentasNiInventario` | Cliente denegado en ventas, inventario y usuarios (403 Forbidden) | **APROBADA** |

### MinimarketApplicationTests (1 prueba)

| Prueba | Descripción | Resultado |
|--------|-------------|-----------|
| `contextLoads` | Verificación de contexto Spring | **APROBADA** |

**Total pruebas ejecutadas:** 11  
**Pruebas aprobadas:** 11  
**Pruebas fallidas:** 0  
**Tasa de éxito:** 100%  
**Tasa de error:** 0%

---

## 4. Endpoints Disponibles

### Público (sin autenticación)
| Método | Ruta | Descripción |
|--------|------|-------------|
| GET | `/public/hola` | Verificación de servicio |
| POST | `/api/auth/login` | Autenticación y obtención de JWT |

### Protegidos (requieren JWT)
| Método | Ruta | Roles Permitidos |
|--------|------|-------------------|
| GET | `/api/productos` | ADMINISTRADOR, CAJERO, CLIENTE |
| POST | `/api/productos` | ADMINISTRADOR |
| PUT | `/api/productos/{id}` | ADMINISTRADOR |
| DELETE | `/api/productos/{id}` | ADMINISTRADOR |
| GET | `/api/categorias` | ADMINISTRADOR, CAJERO, CLIENTE |
| POST | `/api/categorias` | ADMINISTRADOR |
| PUT | `/api/categorias/{id}` | ADMINISTRADOR |
| DELETE | `/api/categorias/{id}` | ADMINISTRADOR |
| GET | `/api/inventario` | ADMINISTRADOR, CAJERO |
| POST | `/api/inventario` | ADMINISTRADOR |
| PUT | `/api/inventario/{id}` | ADMINISTRADOR |
| DELETE | `/api/inventario/{id}` | ADMINISTRADOR |
| GET | `/api/ventas` | ADMINISTRADOR, CAJERO |
| POST | `/api/ventas` | ADMINISTRADOR, CAJERO |
| GET | `/api/detalle-ventas` | ADMINISTRADOR, CAJERO |
| POST | `/api/detalle-ventas` | ADMINISTRADOR, CAJERO |
| PUT | `/api/detalle-ventas/{id}` | ADMINISTRADOR |
| DELETE | `/api/detalle-ventas/{id}` | ADMINISTRADOR |
| GET | `/api/carrito` | ADMINISTRADOR, CAJERO, CLIENTE |
| POST | `/api/carrito` | CLIENTE, CAJERO |
| PUT | `/api/carrito/{id}` | CLIENTE, CAJERO |
| DELETE | `/api/carrito/{id}` | CLIENTE, CAJERO |
| GET | `/api/usuarios` | ADMINISTRADOR |
| POST | `/api/usuarios` | ADMINISTRADOR |
| PUT | `/api/usuarios/{id}` | ADMINISTRADOR |
| DELETE | `/api/usuarios/{id}` | ADMINISTRADOR |
| GET | `/api/sucursales` | ADMINISTRADOR, CAJERO, CLIENTE |
| POST | `/api/sucursales` | ADMINISTRADOR |
| PUT | `/api/sucursales/{id}` | ADMINISTRADOR |
| DELETE | `/api/sucursales/{id}` | ADMINISTRADOR |

---

## 5. Instrucciones de Prueba

### 5.1 Obtener Token JWT

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Respuesta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer",
  "username": "admin",
  "roles": "ADMINISTRADOR"
}
```

### 5.2 Usar Token en Peticiones

```bash
curl -X GET http://localhost:8080/api/productos \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

### 5.3 Swagger UI

Acceder a `http://localhost:8080/swagger-ui.html` y usar el botón "Authorize" para ingresar el token JWT.

---

## 6. Flujo de Autenticación

```
Cliente → POST /api/auth/login (username, password)
    ↓
AuthController → AuthenticationManager.authenticate()
    ↓
CustomUserDetailsService → LoadUserByUsername()
    ↓
JwtUtil.generateTokenWithRoles() → JWT con roles
    ↓
Respuesta: {token, username, roles}
    ↓
Cliente → Request con Header "Authorization: Bearer <token>"
    ↓
JwtAuthenticationFilter → Extract username → Validate token
    ↓
SecurityContext.setAuthentication() → Autorización por @PreAuthorize
```

---

## 7. Dependencias Agregadas

```xml
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.6</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
```

---

## 8. Conclusión

La implementación de autenticación JWT y autorización basada en roles ha permitido:

1. **Seguridad real**: Las peticiones sin token son rechazadas automáticamente.
2. **Control granular**: Cada endpoint verifica los roles del usuario mediante `@PreAuthorize`.
3. **Documentación viva**: OpenAPI/Swagger refleja los esquemas de seguridad y roles requeridos.
4. **Navegación HATEOAS**: Los enlaces en las respuestas permiten explorar la API de forma autodescriptiva.
5. **Pruebas confiables**: Las 10 pruebas de seguridad validan el comportamiento real del sistema de autenticación y autorización.
