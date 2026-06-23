# Informe de Implementación - Pruebas Unitarias Minimarket

## 1. Resumen Técnico del Avance

Se implementaron pruebas unitarias para las entidades principales del sistema Minimarket: **Usuario** y **Venta**, utilizando JUnit 5 como framework de pruebas y Mockito para simular la capa de persistencia (repositorios JPA). Se integró JaCoCo para medir la cobertura de código.

### Funcionalidades evaluadas

- **Usuario**: validación de datos obligatorios (username, password, roles) y control de acceso basado en roles para operaciones críticas (registro de ventas).
- **Venta**: validación de stock suficiente de productos antes de registrar una venta y cálculo correcto del total sumando precio × cantidad de cada detalle.

### Criterios de selección

Se priorizaron estas entidades por ser el núcleo del negocio: la integridad de los datos de usuario y el control de stock/calculo de totales son puntos críticos donde un fallo impacta directamente en la operación del minimarket.

---

## 2. Guía de Configuración

### Dependencias agregadas al `pom.xml`

| Herramienta | Dependencia | Propósito |
|---|---|---|
| JUnit 5 | `junit-jupiter` (scope: test) | Framework de pruebas unitarias con anotaciones `@Test`, `assertThrows`, etc. |
| Mockito | `mockito-core` + `mockito-junit-jupiter` (scope: test) | Simulación de repositorios JPA para aislar la lógica de negocio de la base de datos. |
| JaCoCo | `jacoco-maven-plugin` (0.8.12) | Generación de reportes de cobertura de código en la fase `test`. |

### Plugins configurados

Se añadió el plugin de JaCoCo en la sección `<build><plugins>` con dos ejecuciones:
- **prepare-agent**: instrumenta las clases para el análisis de cobertura.
- **report**: genera el reporte HTML/XML en `target/site/jacoco/` después de ejecutar los tests.

### Justificación técnica

- Se optó por **Mockito** en lugar de una base de datos en memoria para las pruebas de unidad porque permite aislar la capa de servicio de la infraestructura, haciendo los tests más rápidos, deterministas y fáciles de mantener.
- No se especificaron versiones de JUnit/Mockito porque Spring Boot Parent (v3.4.1) ya las gestiona mediante su BOM, evitando conflictos de dependencias.
- JaCoCo 0.8.12 es compatible con Java 17 y se integra de forma transparente con el ciclo de vida de Maven.

---

## 3. Reflexión Técnica

### Cómo las pruebas unitarias mejoran la calidad del sistema

1. **Detección temprana de errores**: Las pruebas unitarias validan cada componente de forma aislada, permitiendo identificar fallos en la lógica de negocio (como validaciones de stock o cálculo de totales) antes de que el código llegue a producción.

2. **Protección contra regresiones**: Al ejecutarse automáticamente en cada build, garantizan que cambios futuros no rompan funcionalidades existentes. Por ejemplo, si alguien modifica la lógica de roles, la prueba `testAccesoUserNoPuedeRegistrarVentas` fallará inmediatamente.

3. **Documentación viva del comportamiento esperado**: Las pruebas describen explícitamente cómo debe comportarse el sistema ante cada escenario (usuario sin username, stock insuficiente, total correcto, etc.), sirviendo como especificación técnica del negocio.

4. **Aislamiento de responsabilidades**: Mockito fuerza a diseñar un código débilmente acoplado, donde los servicios dependen de interfaces (repositorios) y no de implementaciones concretas, facilitando el mantenimiento y la evolución del sistema.

5. **Cobertura de casos borde**: Las pruebas contemplan escenarios extremos como ventas sin detalles (total = 0), stock límite exacto (cantidad = stock disponible) y usuarios sin roles asignados, situaciones que suelen pasarse por alto en el desarrollo sin TDD/unit testing.

### Prevención de errores en producción

- **Validación de stock**: Evita que se registren ventas de productos sin inventario, previniendo inconsistencias contables y malas experiencias de cliente.
- **Control de acceso por rol**: Impide que usuarios no autorizados (VENDEDOR, USER) ejecuten operaciones críticas como registrar ventas, protegiendo la integridad de los datos financieros.
- **Cálculo de totales**: Asegura que el monto final de cada venta sea correcto, eliminando errores de redondeo o sumas incorrectas que afectarían los reportes de caja.

---

*Documento generado el 17/06/2026 como parte de la implementación de pruebas unitarias del proyecto Minimarket.*
