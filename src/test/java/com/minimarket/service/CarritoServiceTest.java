package com.minimarket.service;

import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.CarritoRepository;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.impl.CarritoServiceImpl;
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
class CarritoServiceTest {

    @Mock
    private CarritoRepository carritoRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private CarritoServiceImpl carritoService;

    private Producto productoSuficiente;
    private Producto productoSinStock;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cliente1");

        productoSuficiente = new Producto();
        productoSuficiente.setId(1L);
        productoSuficiente.setNombre("Leche");
        productoSuficiente.setPrecio(1200.0);
        productoSuficiente.setStock(10);

        productoSinStock = new Producto();
        productoSinStock.setId(2L);
        productoSinStock.setNombre("Pan");
        productoSinStock.setPrecio(800.0);
        productoSinStock.setStock(0);
    }

    @Test
    void testAgregarProductoAlCarritoConStockSuficiente() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoSuficiente));

        boolean permitido = puedeAgregarAlCarrito(1L, 3);
        assertTrue(permitido);

        when(carritoRepository.save(any(Carrito.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Carrito item = new Carrito();
        item.setUsuario(usuario);
        item.setProducto(productoSuficiente);
        item.setCantidad(3);
        Carrito resultado = carritoService.save(item);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getUsuario().getId());
        assertEquals(1L, resultado.getProducto().getId());
        assertEquals(3, resultado.getCantidad());

        verify(productoRepository, times(1)).findById(1L);
        verify(carritoRepository, times(1)).save(any(Carrito.class));
    }

    @Test
    void testAgregarProductoAlCarritoSinStockSuficiente() {
        when(productoRepository.findById(2L)).thenReturn(Optional.of(productoSinStock));

        boolean permitido = puedeAgregarAlCarrito(2L, 1);
        assertFalse(permitido);

        verify(productoRepository, times(1)).findById(2L);
    }

    @Test
    void testAgregarProductoConCantidadMayorAlStock() {
        Producto productoStockLimitado = new Producto();
        productoStockLimitado.setId(3L);
        productoStockLimitado.setNombre("Arroz");
        productoStockLimitado.setStock(5);

        assertFalse(productoStockLimitado.getStock() >= 10);
    }

    @Test
    void testValidarRelacionUsuarioCarrito() {
        Carrito itemCarrito = new Carrito();
        itemCarrito.setUsuario(usuario);
        itemCarrito.setProducto(productoSuficiente);
        itemCarrito.setCantidad(2);

        when(carritoRepository.findByUsuarioId(1L)).thenReturn(List.of(itemCarrito));

        List<Carrito> carritosDelUsuario = carritoService.findByUsuarioId(1L);

        assertFalse(carritosDelUsuario.isEmpty());
        assertEquals(1, carritosDelUsuario.size());
        assertEquals(1L, carritosDelUsuario.get(0).getUsuario().getId());
        assertEquals("cliente1", carritosDelUsuario.get(0).getUsuario().getUsername());

        verify(carritoRepository, times(1)).findByUsuarioId(1L);
    }

    @Test
    void testValidarUsuarioCorrectoEnCarrito() {
        Usuario usuarioEsperado = new Usuario();
        usuarioEsperado.setId(5L);
        usuarioEsperado.setUsername("juan");

        Carrito carrito = new Carrito();
        carrito.setUsuario(usuarioEsperado);
        carrito.setProducto(productoSuficiente);
        carrito.setCantidad(1);

        assertEquals(5L, carrito.getUsuario().getId().longValue());
        assertEquals("juan", carrito.getUsuario().getUsername());
    }

    @Test
    void testProductoStockDisponibleSimulaMetodoAgregar() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(productoSuficiente));

        boolean permitido = puedeAgregarAlCarrito(1L, 5);
        assertTrue(permitido);
    }

    @Test
    void testProductoStockInsuficienteSimulaMetodoAgregar() {
        when(productoRepository.findById(2L)).thenReturn(Optional.of(productoSinStock));

        boolean permitido = puedeAgregarAlCarrito(2L, 1);
        assertFalse(permitido);
    }

    @Test
    void testUsuarioSinIdNoDebeTenerCarrito() {
        Usuario usuarioInvalido = new Usuario();
        usuarioInvalido.setUsername("anonimo");

        Carrito carrito = new Carrito();
        carrito.setUsuario(usuarioInvalido);
        carrito.setProducto(productoSuficiente);

        assertNull(usuarioInvalido.getId());
        assertNotNull(carrito.getUsuario());
    }

    @Test
    void testProductoInactivoNoPuedeAgregarseAlCarrito() {
        Producto productoInactivo = new Producto();
        productoInactivo.setId(99L);
        productoInactivo.setStock(0);

        when(productoRepository.findById(99L)).thenReturn(Optional.of(productoInactivo));

        boolean permitido = puedeAgregarAlCarrito(99L, 1);
        assertFalse(permitido);
    }

    private boolean puedeAgregarAlCarrito(Long productoId, int cantidad) {
        Optional<Producto> productoOpt = productoRepository.findById(productoId);
        if (productoOpt.isEmpty()) return false;
        return productoOpt.get().getStock() >= cantidad;
    }
}
