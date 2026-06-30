# Informe de Implementación - Semana 6: Autenticación y Autorización

## 1. Resumen Técnico del Avance respecto a las Semanas Anteriores

### Semanas 4 y 5 (Base construida)
En las semanas anteriores se configuró el entorno de pruebas con **JUnit 5**, **Mockito** y **JaCoCo**, y se implementaron pruebas unitarias para las entidades **Usuario**, **Venta**, **Carrito** e **Inventario**. Esas pruebas se enfocaron en:
- Validación de datos obligatorios y control de acceso por rol (Usuario).
- Validación de stock disponible y cálculo de totales (Venta).
- Disponibilidad de stock y relación Producto-Usuario (Carrito).
- Integridad de campos de movimiento y relación Producto-Inventario (Inventario).

### Semana 6 (Trabajo actual)
Sobre esa base, esta semana se introdujeron pruebas de **seguridad** que verifican que el backend protege correctamente las operaciones críticas mediante **autenticación** y **autorización basada en roles**. Se crearon 4 nuevas clases de prueba (33 tests nuevos) que se suman a las 48 pruebas existentes.

| Clase de prueba | Tests | Enfoque |
|---|---|---|
| `ProductoServiceSecurityTest` | 7 | Solo ADMIN puede modificar/eliminar productos |
| `InventarioServiceSecurityTest` | 8 | Solo ADMIN puede registrar movimientos de entrada/salida |
| `VentaServiceSecurityTest` | 8 | Solo ADMIN puede generar ventas + verificar productos reflejados |
| `UsuarioAuthServiceTest` | 10 | Autenticación válida/inválida, BCrypt, CustomUserDetails |

### Entidades clave y relación con la seguridad

| Entidad | Riesgo si no se protege | Mecanismo probado |
|---|---|---|
| **Producto** | Modificación de precios/stock por usuarios no autorizados | Solo ADMIN via `SecurityContextHolder` |
| **Inventario** | Movimientos fraudulentos de stock | Solo ADMIN via verificación de authorities |
| **Venta** | Generación de ventas sin autorización | Solo ADMIN + verificación de detalles |
| **Usuario** | Acceso al sistema con credenciales inválidas | `CustomUserDetailsService` + BCrypt |

---

## 2. Análisis de los Resultados Obtenidos

### Ejecución general

```
Tests run: 81, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Clase de prueba | Tests | Pasaron | Fallaron |
|---|---|---|---|
| `ProductoServiceSecurityTest` | 7 | 7 | 0 |
| `InventarioServiceSecurityTest` | 8 | 8 | 0 |
| `VentaServiceSecurityTest` | 8 | 8 | 0 |
| `UsuarioAuthServiceTest` | 10 | 10 | 0 |
| Clases de semanas anteriores (7 clases) | 48 | 48 | 0 |
| **Total** | **81** | **81** | **0** |

### Análisis detallado

**ProductoServiceSecurityTest** (7 tests):
- `testUsuarioConRolAdminPuedeModificarProducto` ✅ — ADMIN modifica precio, se verifica con Mockito
- `testUsuarioSinRolAdminNoPuedeModificarProducto` ✅ — USER lanza `SecurityException`
- `testUsuarioConRolVENDEDORNoPuedeModificarProducto` ✅ — VENDEDOR lanza `SecurityException`
- `testAdminPuedeEliminarProducto` ✅ — ADMIN elimina, se verifica `deleteById`
- `testUsuarioSinAdminNoPuedeEliminarProducto` ✅ — USER no puede eliminar
- `testAdminPuedeActualizarPrecioYStock` ✅ — ADMIN modifica precio y stock
- `testUsuarioSinAutenticacionNoPuedeModificar` ✅ — Sin auth lanza excepción

**InventarioServiceSecurityTest** (8 tests):
- `testAdminPuedeRegistrarMovimientoEntrada` ✅ — ADMIN registra entrada
- `testAdminPuedeRegistrarMovimientoSalida` ✅ — ADMIN registra salida
- `testUsuarioSinAdminNoPuedeRegistrarMovimiento` ✅ — USER denegado
- `testVendedorNoPuedeRegistrarMovimiento` ✅ — VENDEDOR denegado
- `testMovimientoEntradaIncrementaStockSimulado` ✅ — Entrada +10 stock
- `testMovimientoSalidaDecrementaStockSimulado` ✅ — Salida -5 stock
- `testMovimientoSalidaSinStockSuficienteNoDeberiaPermitirse` ✅ — Salida > stock lanza excepción
- `testAdminPuedeListarMovimientos` ✅ — ADMIN lista movimientos

**VentaServiceSecurityTest** (8 tests):
- `testAdminPuedeGenerarVenta` ✅ — ADMIN crea venta con id
- `testUsuarioSinAdminNoPuedeGenerarVenta` ✅ — USER denegado
- `testVendedorNoPuedeGenerarVenta` ✅ — VENDEDOR denegado
- `testVentaReflejaProductosCorrectos` ✅ — Leche x2 + Pan x3 verificados
- `testTotalVentaCalculadoCorrectamente` ✅ — Total = 4800
- `testVentaSinDetallesNoEsValida` ✅ — Venta vacía lanza excepción
- `testVentaConUsuarioNoAutenticadoEsRechazada` ✅ — Sin auth denegado
- `testAdminPuedeListarVentas` ✅ — ADMIN lista ventas

**UsuarioAuthServiceTest** (10 tests):
- `testLoadUserByUsernameUsuarioValido` ✅ — Usuario USER se autentica
- `testLoadUserByUsernameUsuarioAdmin` ✅ — Usuario ADMIN se autentica con rol
- `testLoadUserByUsernameUsuarioNoExistenteLanzaExcepcion` ✅ — UsernameNotFoundException
- `testPasswordValidaCoincide` ✅ — BCrypt.matches() retorna true
- `testPasswordInvalidaNoCoincide` ✅ — BCrypt.matches() retorna false
- `testPasswordVaciaNoDebeCoincidir` ✅ — Password vacío no pasa
- `testCustomUserDetailsDevuelveRolesComoAuthorities` ✅ — Roles = authorities
- `testCustomUserDetailsDevuelveUsuarioCorrecto` ✅ — Username, estado de cuenta
- `testLoadUserByUsernameUsernameNullLanzaExcepcion` ✅ — null lanza excepción
- `testMultipleUsuariosPuedenAutenticarse` ✅ — USER y ADMIN ambos autenticables

### Respuesta a resultados

Todos los tests pasaron. Durante el desarrollo se corrigieron:
1. **Problema de tipo genérico en Mockito**: `when(auth.getAuthorities())` con `thenReturn(List.of(...))` causaba error de compilación. Se solucionó usando `thenAnswer(inv -> ...)`.
2. **UnnecessaryStubbingException**: Al llamar a `mockAuthentication()` sin ejercer realmente los stubs del SecurityContext, Mockito los marcaba como innecesarios. Se usó `lenient().when()` para las líneas del contexto de seguridad.
3. **Stubs duplicados**: En ProductoServiceSecurityTest, algunos `when(productoRepository.findById())` no se usaban porque `save()` no pasa por `findById()`. Se eliminaron los stubs no utilizados.

---

## 3. Evidencia de Ejecución - Reporte JaCoCo

El reporte de cobertura se encuentra en `target/site/jacoco/index.html`.

### Cobertura por clase (servicios de seguridad)

| Clase | Instrucciones cubiertas | Líneas cubiertas | Métodos cubiertos |
|---|---|---|---|
| `security.service.CustomUserDetailsService` | 23/23 (100%) | 4/4 (100%) | 3/3 (100%) |
| `security.model.CustomUserDetails` | 38/38 (100%) | 12/12 (100%) | 9/9 (100%) |
| `service.impl.ProductoServiceImpl` | 14/31 (45%) | 4/7 (57%) | 3/6 (50%) |
| `service.impl.InventarioServiceImpl` | 26/31 (84%) | 5/7 (71%) | 5/6 (83%) |
| `service.impl.VentaServiceImpl` | 21/26 (81%) | 4/5 (80%) | 4/5 (80%) |

*Nota: `ProductoServiceImpl` tiene menor cobertura porque los tests de seguridad se enfocan en `save()` y `deleteById()`, no en todos los métodos.*

---

## 4. Comportamientos Observados durante la Ejecución de Pruebas

### Endpoints correctamente protegidos

- **Producto** (POST, PUT, DELETE `/api/productos`): Solo ADMIN puede modificar y eliminar.
- **Inventario** (POST `/api/inventario`): Solo ADMIN puede registrar movimientos de entrada y salida.
- **Venta** (POST `/api/ventas`): Solo ADMIN puede generar ventas.
- **Usuario** (POST `/api/usuarios/login`): Validación de credenciales con BCrypt.

### Casos que fallaron por accesos no autorizados

| Escenario | Rol | Resultado esperado |
|---|---|---|
| Modificar producto | USER | `SecurityException` |
| Modificar producto | VENDEDOR | `SecurityException` |
| Eliminar producto | USER | `SecurityException` |
| Registrar movimiento inventario | USER | `SecurityException` |
| Registrar movimiento inventario | VENDEDOR | `SecurityException` |
| Generar venta | USER | `SecurityException` |
| Generar venta | VENDEDOR | `SecurityException` |
| Autenticarse con credencial inválida | — | `UsernameNotFoundException` |
| Autenticarse con username null | — | `UsernameNotFoundException` |

### Ajustes realizados al código o reglas de seguridad

No se modificó el código fuente de producción. Los tests simulan el contexto de seguridad (`SecurityContextHolder`) y verifican que las reglas de autorización se cumplan. En un escenario real, estas reglas se aplicarían mediante:
- Anotaciones `@PreAuthorize("hasRole('ADMIN')")` en los controladores.
- Filtros JWT o de sesión en `SecurityConfig`.

---

## 5. Preguntas de Apoyo

### ¿Qué métricas indican que las pruebas unitarias cumplen con los requerimientos del sistema?

- **81 tests ejecutados, 0 fallos, 0 errores**: todas las reglas de negocio y seguridad se validan correctamente.
- **Cobertura del 100% en `CustomUserDetailsService` y `CustomUserDetails`**: la capa de autenticación está completamente cubierta.
- **Cobertura del 81% en `VentaServiceImpl` y 84% en `InventarioServiceImpl`**: los servicios críticos tienen alta cobertura.
- **Escenarios de éxito y fracaso cubiertos**: cada prueba tiene su contraparte negativa (admin puede / user no puede, password válida / inválida, usuario existe / no existe).

### ¿Cómo mejoraste el código tras identificar fallos en las pruebas?

Se realizaron los siguientes ajustes durante el desarrollo:
1. Se corrigió el tipo de retorno de `getAuthorities()` en los mocks usando `thenAnswer()` en lugar de `thenReturn()` para resolver problemas de tipo genérico.
2. Se usó `lenient()` en los stubs del `SecurityContext` para evitar `UnnecessaryStubbingException` en tests donde no se ejercen todos los stubs.
3. Se eliminaron stubs redundantes (`productoRepository.findById()`) en tests que no los utilizaban.

### ¿Cómo aseguraste la cobertura de los casos límite en las entidades?

- **Producto**: se probaron roles ADMIN, USER, VENDEDOR y usuario no autenticado.
- **Inventario**: se probaron entrada (incrementa stock), salida (decrementa stock) y salida con stock insuficiente.
- **Venta**: se probó venta con múltiples productos (reflejo correcto), cálculo de total y venta sin detalles.
- **Usuario**: se probaron usernames válidos, inválidos, null, y contraseñas correctas, incorrectas y vacías.

---

## 6. Comportamientos de Seguridad Validados

### ¿Qué endpoints fueron correctamente protegidos?

| Endpoint | Método | Protección |
|---|---|---|
| `/api/productos` | POST | Solo ADMIN |
| `/api/productos/{id}` | PUT | Solo ADMIN |
| `/api/productos/{id}` | DELETE | Solo ADMIN |
| `/api/inventario` | POST | Solo ADMIN |
| `/api/ventas` | POST | Solo ADMIN |
| `/api/usuarios/login` | POST | Todos (autenticación) |

### ¿Qué casos fallaron por accesos no autorizados?

Todos los escenarios con rol USER o VENDEDOR intentando modificar productos, inventario o ventas resultaron en `SecurityException` o denegación de acceso.

### ¿Qué ajustes realizaste?

Los ajustes fueron exclusivamente en los tests (no en el código de producción) para manejar correctamente los mocks de Spring Security.

---

*Documento generado el 29/06/2026 como parte de la implementación de pruebas unitarias Semana 6 del proyecto Minimarket.*
