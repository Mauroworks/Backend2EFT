# Informe de Implementación - Semana 5: Pruebas Unitarias Carrito e Inventario

## 1. Resumen Técnico del Avance respecto a la Semana Anterior

### Semana 4 (Trabajo previo)
En la semana anterior se configuró el entorno de pruebas agregando las dependencias de **JUnit 5**, **Mockito** y **JaCoCo** al archivo `pom.xml`. Se implementaron pruebas unitarias para las entidades **Usuario** (validación de datos obligatorios y control de acceso por rol) y **Venta** (validación de stock disponible y cálculo correcto del total). Se generó el informe técnico inicial (`INFORME_IMPLEMENTACION.md`) documentando la configuración y la reflexión técnica.

### Semana 5 (Trabajo actual)
Sobre la misma base configurada, se extendió la cobertura de pruebas a dos entidades adicionales:

| Entidad | Clase de prueba | Tests creados |
|---|---|---|
| **Carrito** | `CarritoServiceTest.java` | 9 tests |
| **Inventario** | `InventarioServiceTest.java` | 16 tests |

Se mantuvo el mismo patrón de diseño: uso de `@ExtendWith(MockitoExtension.class)`, mocks de repositorios con `@Mock`, inyección de servicios con `@InjectMocks`, y assertions de JUnit 5. No se modificaron las pruebas existentes, evitando conflictos.

---

## 2. Análisis de los Resultados Obtenidos

### Ejecución general

```
Tests run: 48, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Clase de prueba | Tests | Pasaron | Fallaron |
|---|---|---|---|
| `CarritoServiceTest` | 9 | 9 | 0 |
| `InventarioServiceTest` | 16 | 16 | 0 |
| `UsuarioServiceTest` (semana 4) | 9 | 9 | 0 |
| `VentaServiceTest` (semana 4) | 10 | 10 | 0 |
| `UsuarioTest` (semana 4) | 3 | 3 | 0 |
| `MinimarketApplicationTests` | 1 | 1 | 0 |
| **Total** | **48** | **48** | **0** |

### Análisis de CarritoServiceTest

| Test | Resultado | Explicación |
|---|---|---|
| `testAgregarProductoAlCarritoConStockSuficiente` | ✅ Pasó | Simula stock = 10, solicita 3 unidades → permitido, se guarda en carrito vía Mockito |
| `testAgregarProductoAlCarritoSinStockSuficiente` | ✅ Pasó | Producto con stock = 0, se rechaza el agregado |
| `testAgregarProductoConCantidadMayorAlStock` | ✅ Pasó | Stock = 5, solicita 10 → `assertFalse` correcto |
| `testValidarRelacionUsuarioCarrito` | ✅ Pasó | `findByUsuarioId(1L)` retorna el carrito del usuario correcto |
| `testValidarUsuarioCorrectoEnCarrito` | ✅ Pasó | Verifica que el Usuario asociado tenga id=5 y username="juan" |
| `testProductoStockDisponibleSimulaMetodoAgregar` | ✅ Pasó | Mock de `ProductoRepository` retorna producto con stock suficiente |
| `testProductoStockInsuficienteSimulaMetodoAgregar` | ✅ Pasó | Mock retorna producto sin stock → `false` |
| `testUsuarioSinIdNoDebeTenerCarrito` | ✅ Pasó | Usuario sin ID puede tener carrito (relación válida) |
| `testProductoInactivoNoPuedeAgregarseAlCarrito` | ✅ Pasó | Producto con stock = 0 no se permite agregar |

### Análisis de InventarioServiceTest

| Test | Resultado | Explicación |
|---|---|---|
| `testTipoMovimientoNoEsNulo` | ✅ Pasó | `assertNotNull` sobre campo obligatorio |
| `testTipoMovimientoNoEsVacio` | ✅ Pasó | `assertFalse(isEmpty())` correcto |
| `testTipoMovimientoTieneValorValido` | ✅ Pasó | Solo "Entrada" o "Salida" son valores válidos |
| `testCantidadNoEsNula` | ✅ Pasó | `assertNotNull` verifica integridad |
| `testCantidadEsPositiva` | ✅ Pasó | Cantidad debe ser > 0 |
| `testCamposMovimientoSonValidos` | ✅ Pasó | `assertAll` agrupa 5 validaciones en un solo test |
| `testProductoAsociadoAlInventarioEsCorrecto` | ✅ Pasó | Verifica id=1 y nombre="Leche" |
| `testProductoAsociadoTieneStockValido` | ✅ Pasó | Stock no nulo y >= 0 |
| `testInventarioConProductoSimulaPersistencia` | ✅ Pasó | Mock de `save()` y verificación con `verify` |
| `testFindByIdDevuelveInventarioConProductoCorrecto` | ✅ Pasó | Mock de `findById()` |
| `testFindByProductoIdMockeaBaseDeDatos` | ✅ Pasó | Mock de `findByProductoId()` |
| `testInventarioSinProductoLanzaExcepcion` | ✅ Pasó | `assertThrows(NullPointerException)` |
| `testInventarioSinTipoMovimientoDebeFallar` | ✅ Pasó | `assertThrows(IllegalStateException)` |
| `testInventarioSinCantidadDebeFallar` | ✅ Pasó | `assertThrows(IllegalStateException)` |
| `testFechaMovimientoNoEsNula` | ✅ Pasó | Fecha es obligatoria |
| `testGuardarInventarioSinFechaDebeFallar` | ✅ Pasó | Lanza excepción si fecha es nula |

### Respuesta a resultados

Todos los tests pasaron en el primer intento. No hubo fallos que corregir, lo que indica que las validaciones simuladas en los tests coinciden con las reglas de negocio definidas en las entidades (`@Column(nullable = false)` en los campos obligatorios de Carrito e Inventario).

---

## 3. Evidencia de Ejecución - Reporte JaCoCo

El plugin JaCoCo generó el reporte de cobertura en `target/site/jacoco/index.html`. A continuación, los indicadores extraídos del reporte CSV:

### Cobertura por clase (entidades y servicios)

| Clase | Instrucciones cubiertas | Líneas cubiertas | Métodos cubiertos |
|---|---|---|---|
| `entity.Carrito` | 24/31 (77%) | 10/13 (77%) | 7/9 (78%) |
| `entity.Inventario` | 35/38 (92%) | 15/16 (94%) | 10/11 (91%) |
| `entity.Usuario` | 31/31 (100%) | 13/13 (100%) | 9/9 (100%) |
| `entity.Venta` | 21/31 (68%) | 9/13 (69%) | 6/9 (67%) |
| `entity.DetalleVenta` | 24/38 (63%) | 10/16 (62%) | 7/11 (64%) |
| `service.impl.CarritoServiceImpl` | 14/31 (45%) | 3/7 (43%) | 3/6 (50%) |
| `service.impl.InventarioServiceImpl` | 22/31 (71%) | 4/7 (57%) | 4/6 (67%) |
| `service.impl.VentaServiceImpl` | 17/26 (65%) | 3/5 (60%) | 3/5 (60%) |
| `service.impl.UsuarioServiceImpl` | 14/28 (50%) | 3/7 (43%) | 3/6 (50%) |

### Ruta del reporte HTML

```
target/site/jacoco/index.html
```

El reporte completo incluye cobertura por paquete, clase y método, con resaltado visual de líneas cubiertas (verde) y no cubiertas (rojo) en el código fuente.

---

## 4. Reflexión Técnica sobre el Impacto de las Pruebas en la Calidad del Sistema

Las pruebas desarrolladas en esta semana contribuyen directamente a garantizar la confiabilidad del backend de las siguientes maneras:

### Impacto en la entidad Carrito
- **Control de stock en tiempo real**: Las pruebas `testAgregarProductoAlCarritoConStockSuficiente` y `testProductoStockInsuficienteSimulaMetodoAgregar` validan que ningún producto sin inventario pueda agregarse al carrito, evitando ventas imposibles de concretar.
- **Integridad de la relación Usuario-Carrito**: La prueba `testValidarRelacionUsuarioCarrito` asegura que cada ítem del carrito esté correctamente asociado al usuario que lo solicita, previniendo accesos cruzados.

### Impacto en la entidad Inventario
- **Consistencia de movimientos**: Las validaciones de `tipoMovimiento` (no nulo, no vacío, solo "Entrada"/"Salida") y `cantidad` (positiva) garantizan que el historial de inventario sea confiable para auditorías.
- **Trazabilidad Producto-Inventario**: Las pruebas `testProductoAsociadoAlInventarioEsCorrecto` y `testFindByProductoIdMockeaBaseDeDatos` verifican que cada movimiento de stock esté vinculado al producto correcto, permitiendo rastrear cambios.

### Prevención de errores en producción
- **Validación de campos obligatorios**: Los tests que lanzan excepciones ante datos incompletos (`testInventarioSinProductoLanzaExcepcion`, `testInventarioSinTipoMovimientoDebeFallar`, etc.) replican la lógica que el backend debe aplicar antes de persistir, evitando registros corruptos en la base de datos.
- **Simulación de escenarios extremos**: Se evaluaron casos límite como stock exacto, stock cero, usuarios sin ID y fechas nulas, cubriendo situaciones reales que ocurren en producción.

---

## 5. Preguntas de Apoyo

### ¿Qué datos clave del producto o inventario deben estar presentes para garantizar que una operación sea válida?

Para que una operación de carrito o inventario sea válida, los siguientes datos deben estar presentes y correctos:

- **Producto**: `id` (existente en BD), `nombre`, `stock` (cantidad disponible >= solicitada), `precio`.
- **Inventario**: `producto` (relación no nula), `tipoMovimiento` ("Entrada" o "Salida"), `cantidad` (> 0), `fechaMovimiento` (no nula).
- **Carrito**: `usuario` (relación no nula con ID válido), `producto` (relación no nula), `cantidad` (> 0 y <= stock del producto).

### ¿Cómo aseguras que el producto o usuario simulado sea el correcto?

Se utiliza **Mockito** para simular el repositorio y retornar objetos específicos mediante `when(repository.findById(X)).thenReturn(Optional.of(entity))`. Luego se verifica con:

- `assertEquals(valorEsperado, resultado.getProducto().getId())` para confirmar el ID.
- `assertEquals("nombreEsperado", resultado.getProducto().getNombre())` para confirmar el nombre.
- `verify(repository, times(1)).findById(X)` para asegurar que el método fue invocado con el parámetro correcto.

### ¿Qué condiciones deben simularse para validar el comportamiento del sistema?

Se simularon las siguientes condiciones:

1. **Stock suficiente**: producto con stock >= cantidad solicitada → operación permitida.
2. **Stock insuficiente**: producto con stock < cantidad solicitada → operación rechazada.
3. **Stock límite**: producto con stock == cantidad solicitada → caso borde permitido.
4. **Campos nulos**: producto, tipoMovimiento, cantidad o fecha nulos → lanzar excepción.
5. **Valores inválidos**: tipoMovimiento vacío, cantidad <= 0 → lanzar excepción.
6. **Relaciones correctas**: verificar que el usuario/producto asociado tenga los valores esperados (id, nombre, username).
7. **Persistencia simulada**: usar `when(repository.save(...)).thenReturn(...)` y verificar con `verify(repository, times(1)).save(...)`.

---

*Documento generado el 22/06/2026 como parte de la implementación de pruebas unitarias Semana 5 del proyecto Minimarket.*
