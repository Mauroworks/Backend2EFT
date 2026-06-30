# Minimarket - Sistema de Gestión

API REST para la gestión de un minimarket con autenticación y autorización basada en roles.

---

## Requisitos

- Java 17+
- Maven 3.6+

## Instalación

```bash
# Clonar el repositorio
git clone https://github.com/tuusuario/minimarket.git
cd minimarket

# Compilar y ejecutar pruebas
.\mvnw.cmd clean test

# Iniciar la aplicación
.\mvnw.cmd spring-boot:run
```

La aplicación se ejecutará en `http://localhost:8080`.

---

## Base de Datos

Usa H2 en memoria (se crea al iniciar). Consola disponible en:
- `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`
- Password: *(vacío)*

---

## Credenciales de Prueba

No hay datos precargados. Debes registrar usuarios mediante `POST /api/usuarios` con las contraseñas codificadas en BCrypt.

Para generar contraseñas BCrypt, usa el encoder incluido:
- Password `admin123` → `$2a$10$...`
- Password `user123` → `$2a$10$...`

### Roles disponibles
- **ADMIN** — Acceso completo (productos, inventario, ventas, usuarios)
- **USER** — Acceso limitado (solo consulta)
- **VENDEDOR** — Acceso intermedio (consulta + carrito)

---

## Endpoints Principales

### Autenticación
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| POST | `/api/usuarios` | Registrar nuevo usuario |
| GET | `/api/usuarios` | Listar usuarios (requiere auth) |
| GET | `/api/usuarios/{id}` | Obtener usuario por ID |

### Productos
| Método | Endpoint | Rol requerido |
|--------|----------|---------------|
| GET | `/api/productos` | Todos (autenticado) |
| GET | `/api/productos/{id}` | Todos (autenticado) |
| POST | `/api/productos` | **ADMIN** |
| PUT | `/api/productos/{id}` | **ADMIN** |
| DELETE | `/api/productos/{id}` | **ADMIN** |

### Inventario
| Método | Endpoint | Rol requerido |
|--------|----------|---------------|
| GET | `/api/inventario` | Todos (autenticado) |
| GET | `/api/inventario/{id}` | Todos (autenticado) |
| POST | `/api/inventario` | **ADMIN** |
| PUT | `/api/inventario/{id}` | **ADMIN** |
| DELETE | `/api/inventario/{id}` | **ADMIN** |

### Ventas
| Método | Endpoint | Rol requerido |
|--------|----------|---------------|
| GET | `/api/ventas` | Todos (autenticado) |
| GET | `/api/ventas/{id}` | Todos (autenticado) |
| POST | `/api/ventas` | **ADMIN** |
| GET | `/api/ventas/usuario/{usuarioId}` | Todos (autenticado) |

### Carrito
| Método | Endpoint | Rol requerido |
|--------|----------|---------------|
| GET | `/api/carrito` | Todos (autenticado) |
| POST | `/api/carrito` | Todos (autenticado) |
| DELETE | `/api/carrito/{id}` | Todos (autenticado) |
| GET | `/api/carrito/usuario/{usuarioId}` | Todos (autenticado) |

### Público
| Método | Endpoint | Descripción |
|--------|----------|-------------|
| GET | `/public/hola` | Endpoint de prueba (sin autenticación) |

---

## Ejecutar Pruebas

```bash
# Ejecutar todas las pruebas
.\mvnw.cmd test

# Generar reporte de cobertura JaCoCo
.\mvnw.cmd clean test
# Reporte disponible en: target/site/jacoco/index.html
```

### Tests incluidos (81 tests)

| Clase | Tests | Descripción |
|---|---|---|
| `ProductoServiceSecurityTest` | 7 | Solo ADMIN modifica productos |
| `InventarioServiceSecurityTest` | 8 | Solo ADMIN registra movimientos |
| `VentaServiceSecurityTest` | 8 | Solo ADMIN genera ventas |
| `UsuarioAuthServiceTest` | 10 | Autenticación y BCrypt |
| `UsuarioServiceTest` | 9 | CRUD y roles de usuario |
| `VentaServiceTest` | 10 | Stock y cálculo de totales |
| `CarritoServiceTest` | 9 | Stock y relación usuario |
| `InventarioServiceTest` | 16 | Movimientos y relación producto |
| `UsuarioTest` | 3 | Entidad Usuario |
| `MinimarketApplicationTests` | 1 | Contexto Spring Boot |

---

## Estructura del Proyecto

```
src/
├── main/java/com/minimarket/
│   ├── controller/       # Controladores REST
│   ├── entity/           # Entidades JPA
│   ├── repository/       # Repositorios JPA
│   ├── security/         # Configuración Spring Security
│   │   ├── config/
│   │   ├── model/
│   │   ├── service/
│   │   └── util/
│   └── service/          # Servicios (interface + impl)
└── test/java/com/minimarket/
    ├── service/           # Pruebas unitarias de servicios
    └── UsuarioTest.java   # Pruebas de entidad
```

---

## Tecnologías

- **Spring Boot 3.4.1** — Framework principal
- **Spring Security** — Autenticación y autorización
- **Spring Data JPA** — Persistencia
- **H2 Database** — Base de datos en memoria
- **BCrypt** — Codificación de contraseñas
- **JUnit 5** — Pruebas unitarias
- **Mockito** — Simulación de dependencias
- **JaCoCo** — Cobertura de código
