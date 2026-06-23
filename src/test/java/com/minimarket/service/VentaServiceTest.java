package com.minimarket.service;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.impl.VentaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Producto productoConStock;
    private Producto productoSinStock;
    private DetalleVenta detalleValido;
    private DetalleVenta detalleSinStock;
    private Venta venta;

    @BeforeEach
    void setUp() {
        productoConStock = new Producto();
        productoConStock.setId(1L);
        productoConStock.setNombre("Leche");
        productoConStock.setPrecio(1200.0);
        productoConStock.setStock(10);

        productoSinStock = new Producto();
        productoSinStock.setId(2L);
        productoSinStock.setNombre("Pan");
        productoSinStock.setPrecio(800.0);
        productoSinStock.setStock(2);
    }

    @Test
    void testValidarStockSuficiente() {
        DetalleVenta detalle = new DetalleVenta();
        detalle.setProducto(productoConStock);
        detalle.setCantidad(5);

        assertTrue(tieneStockSuficiente(detalle));
    }

    @Test
    void testValidarStockInsuficiente() {
        DetalleVenta detalle = new DetalleVenta();
        detalle.setProducto(productoSinStock);
        detalle.setCantidad(10);

        assertFalse(tieneStockSuficiente(detalle));
    }

    @Test
    void testValidarStockLimiteExacto() {
        DetalleVenta detalle = new DetalleVenta();
        detalle.setProducto(productoConStock);
        detalle.setCantidad(10);

        assertTrue(tieneStockSuficiente(detalle));
    }

    @Test
    void testValidarStockConMockProductoRepository() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoConStock));

        Optional<Producto> productoOpt = productoRepository.findById(1L);
        assertTrue(productoOpt.isPresent());

        Producto producto = productoOpt.get();
        DetalleVenta detalle = new DetalleVenta();
        detalle.setProducto(producto);
        detalle.setCantidad(3);

        assertTrue(producto.getStock() >= detalle.getCantidad());
        verify(productoRepository, times(1)).findById(1L);
    }

    @Test
    void testValidarStockInsuficienteConMockProductoRepository() {
        when(productoRepository.findById(2L)).thenReturn(Optional.of(productoSinStock));

        Optional<Producto> productoOpt = productoRepository.findById(2L);
        assertTrue(productoOpt.isPresent());

        Producto producto = productoOpt.get();
        DetalleVenta detalle = new DetalleVenta();
        detalle.setProducto(producto);
        detalle.setCantidad(5);

        assertFalse(producto.getStock() >= detalle.getCantidad());
        verify(productoRepository, times(1)).findById(2L);
    }

    @Test
    void testCalculoTotalVentaConVariosDetalles() {
        DetalleVenta d1 = new DetalleVenta();
        d1.setProducto(productoConStock);
        d1.setCantidad(2);
        d1.setPrecio(productoConStock.getPrecio());

        DetalleVenta d2 = new DetalleVenta();
        d2.setProducto(productoSinStock);
        d2.setCantidad(3);
        d2.setPrecio(productoSinStock.getPrecio());

        Venta venta = new Venta();
        venta.setDetalles(List.of(d1, d2));

        double totalEsperado = (1200.0 * 2) + (800.0 * 3);
        double totalCalculado = calcularTotal(venta);

        assertEquals(totalEsperado, totalCalculado, 0.001);
    }

    @Test
    void testCalculoTotalVentaConUnSoloDetalle() {
        DetalleVenta detalle = new DetalleVenta();
        detalle.setProducto(productoConStock);
        detalle.setCantidad(1);
        detalle.setPrecio(productoConStock.getPrecio());

        Venta venta = new Venta();
        venta.setDetalles(List.of(detalle));

        double totalCalculado = calcularTotal(venta);
        assertEquals(1200.0, totalCalculado, 0.001);
    }

    @Test
    void testCalculoTotalVentaSinDetalles() {
        Venta venta = new Venta();
        venta.setDetalles(List.of());

        double totalCalculado = calcularTotal(venta);
        assertEquals(0.0, totalCalculado, 0.001);
    }

    @Test
    void testGuardarVentaUsandoMockRepository() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);

        DetalleVenta detalle = new DetalleVenta();
        detalle.setProducto(productoConStock);
        detalle.setCantidad(2);
        detalle.setPrecio(productoConStock.getPrecio());

        Venta ventaAGuardar = new Venta();
        ventaAGuardar.setUsuario(usuario);
        ventaAGuardar.setDetalles(List.of(detalle));

        when(ventaRepository.save(any(Venta.class))).thenAnswer(invocation -> {
            Venta v = invocation.getArgument(0);
            v.setId(1L);
            return v;
        });

        Venta resultado = ventaService.save(ventaAGuardar);

        assertNotNull(resultado);
        assertNotNull(resultado.getId());
        assertEquals(1L, resultado.getId());
        verify(ventaRepository, times(1)).save(ventaAGuardar);
    }

    @Test
    void testFindByIdSimulaBaseDeDatos() {
        Venta ventaMock = new Venta();
        ventaMock.setId(1L);

        when(ventaRepository.findById(1L)).thenReturn(Optional.of(ventaMock));

        Venta resultado = ventaService.findById(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(ventaRepository, times(1)).findById(1L);
    }

    private boolean tieneStockSuficiente(DetalleVenta detalle) {
        return detalle.getProducto().getStock() >= detalle.getCantidad();
    }

    private double calcularTotal(Venta venta) {
        return venta.getDetalles().stream()
                .mapToDouble(d -> d.getPrecio() * d.getCantidad())
                .sum();
    }
}
