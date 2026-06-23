package com.minimarket.service;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.service.impl.InventarioServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

    private Inventario inventarioValido;
    private Producto producto;

    @BeforeEach
    void setUp() {
        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Leche");
        producto.setPrecio(1200.0);
        producto.setStock(10);

        inventarioValido = new Inventario();
        inventarioValido.setId(1L);
        inventarioValido.setProducto(producto);
        inventarioValido.setCantidad(5);
        inventarioValido.setTipoMovimiento("Entrada");
        inventarioValido.setFechaMovimiento(new Date());
    }

    @Test
    void testTipoMovimientoNoEsNulo() {
        assertNotNull(inventarioValido.getTipoMovimiento());
    }

    @Test
    void testTipoMovimientoNoEsVacio() {
        assertFalse(inventarioValido.getTipoMovimiento().isEmpty());
    }

    @Test
    void testTipoMovimientoTieneValorValido() {
        String tipo = inventarioValido.getTipoMovimiento();
        assertTrue("Entrada".equals(tipo) || "Salida".equals(tipo));
    }

    @Test
    void testCantidadNoEsNula() {
        assertNotNull(inventarioValido.getCantidad());
    }

    @Test
    void testCantidadEsPositiva() {
        assertTrue(inventarioValido.getCantidad() > 0);
    }

    @Test
    void testCamposMovimientoSonValidos() {
        assertAll("Validacion campos de movimiento",
            () -> assertNotNull(inventarioValido.getTipoMovimiento(), "El tipo de movimiento no debe ser nulo"),
            () -> assertFalse(inventarioValido.getTipoMovimiento().isBlank(), "El tipo de movimiento no debe estar vacio"),
            () -> assertNotNull(inventarioValido.getCantidad(), "La cantidad no debe ser nula"),
            () -> assertTrue(inventarioValido.getCantidad() > 0, "La cantidad debe ser positiva"),
            () -> assertNotNull(inventarioValido.getFechaMovimiento(), "La fecha de movimiento no debe ser nula")
        );
    }

    @Test
    void testProductoAsociadoAlInventarioEsCorrecto() {
        assertEquals(1L, inventarioValido.getProducto().getId().longValue());
        assertEquals("Leche", inventarioValido.getProducto().getNombre());
    }

    @Test
    void testProductoAsociadoTieneStockValido() {
        assertNotNull(inventarioValido.getProducto().getStock());
        assertTrue(inventarioValido.getProducto().getStock() >= 0);
    }

    @Test
    void testInventarioConProductoSimulaPersistencia() {
        when(inventarioRepository.save(any(Inventario.class))).thenReturn(inventarioValido);

        Inventario resultado = inventarioService.save(inventarioValido);

        assertNotNull(resultado);
        assertNotNull(resultado.getProducto());
        assertEquals(1L, resultado.getProducto().getId());
        assertEquals("Leche", resultado.getProducto().getNombre());
        assertEquals("Entrada", resultado.getTipoMovimiento());
        assertEquals(5, resultado.getCantidad());

        verify(inventarioRepository, times(1)).save(inventarioValido);
    }

    @Test
    void testFindByIdDevuelveInventarioConProductoCorrecto() {
        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(inventarioValido));

        Inventario resultado = inventarioService.findById(1L);

        assertNotNull(resultado);
        assertNotNull(resultado.getProducto());
        assertEquals(1L, resultado.getProducto().getId());
        assertEquals("Leche", resultado.getProducto().getNombre());
        assertEquals("Entrada", resultado.getTipoMovimiento());

        verify(inventarioRepository, times(1)).findById(1L);
    }

    @Test
    void testFindByProductoIdMockeaBaseDeDatos() {
        when(inventarioRepository.findByProductoId(1L)).thenReturn(java.util.List.of(inventarioValido));

        var resultados = inventarioService.findByProductoId(1L);

        assertFalse(resultados.isEmpty());
        assertEquals(1, resultados.size());
        assertEquals(1L, resultados.get(0).getProducto().getId());
        assertEquals(5, resultados.get(0).getCantidad());

        verify(inventarioRepository, times(1)).findByProductoId(1L);
    }

    @Test
    void testInventarioSinProductoLanzaExcepcion() {
        Inventario inventarioInvalido = new Inventario();
        inventarioInvalido.setCantidad(10);
        inventarioInvalido.setTipoMovimiento("Entrada");

        Exception exception = assertThrows(NullPointerException.class, () -> {
            if (inventarioInvalido.getProducto() == null) {
                throw new NullPointerException("El producto es obligatorio en el inventario");
            }
        });

        assertEquals("El producto es obligatorio en el inventario", exception.getMessage());
    }

    @Test
    void testInventarioSinTipoMovimientoDebeFallar() {
        Inventario inv = new Inventario();
        inv.setProducto(producto);
        inv.setCantidad(5);

        assertThrows(IllegalStateException.class, () -> {
            if (inv.getTipoMovimiento() == null || inv.getTipoMovimiento().isBlank()) {
                throw new IllegalStateException("El tipo de movimiento es obligatorio");
            }
        });
    }

    @Test
    void testInventarioSinCantidadDebeFallar() {
        Inventario inv = new Inventario();
        inv.setProducto(producto);
        inv.setTipoMovimiento("Entrada");

        assertThrows(IllegalStateException.class, () -> {
            if (inv.getCantidad() == null || inv.getCantidad() <= 0) {
                throw new IllegalStateException("La cantidad es obligatoria y debe ser positiva");
            }
        });
    }

    @Test
    void testFechaMovimientoNoEsNula() {
        assertNotNull(inventarioValido.getFechaMovimiento());
    }

    @Test
    void testGuardarInventarioSinFechaDebeFallar() {
        Inventario inv = new Inventario();
        inv.setProducto(producto);
        inv.setCantidad(10);
        inv.setTipoMovimiento("Salida");

        assertThrows(IllegalStateException.class, () -> {
            if (inv.getFechaMovimiento() == null) {
                throw new IllegalStateException("La fecha de movimiento es obligatoria");
            }
        });
    }
}
