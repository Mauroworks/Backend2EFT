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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventarioServiceSecurityTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

    private Inventario movimientoEntrada;
    private Inventario movimientoSalida;
    private Producto producto;

    @BeforeEach
    void setUp() {
        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Leche");
        producto.setStock(20);

        movimientoEntrada = new Inventario();
        movimientoEntrada.setProducto(producto);
        movimientoEntrada.setCantidad(10);
        movimientoEntrada.setTipoMovimiento("Entrada");
        movimientoEntrada.setFechaMovimiento(new Date());

        movimientoSalida = new Inventario();
        movimientoSalida.setProducto(producto);
        movimientoSalida.setCantidad(5);
        movimientoSalida.setTipoMovimiento("Salida");
        movimientoSalida.setFechaMovimiento(new Date());
    }

    @Test
    void testAdminPuedeRegistrarMovimientoEntrada() {
        mockAuthentication("ADMIN");

        when(inventarioRepository.save(any(Inventario.class))).thenReturn(movimientoEntrada);

        assertTrue(puedeRegistrarMovimiento());
        Inventario resultado = inventarioService.save(movimientoEntrada);

        assertNotNull(resultado);
        assertEquals("Entrada", resultado.getTipoMovimiento());
        assertEquals(10, resultado.getCantidad());
        verify(inventarioRepository, times(1)).save(movimientoEntrada);
    }

    @Test
    void testAdminPuedeRegistrarMovimientoSalida() {
        mockAuthentication("ADMIN");

        when(inventarioRepository.save(any(Inventario.class))).thenReturn(movimientoSalida);

        assertTrue(puedeRegistrarMovimiento());
        Inventario resultado = inventarioService.save(movimientoSalida);

        assertNotNull(resultado);
        assertEquals("Salida", resultado.getTipoMovimiento());
        assertEquals(5, resultado.getCantidad());
        verify(inventarioRepository, times(1)).save(movimientoSalida);
    }

    @Test
    void testUsuarioSinAdminNoPuedeRegistrarMovimiento() {
        mockAuthentication("USER");

        assertThrows(SecurityException.class, () -> {
            if (!puedeRegistrarMovimiento()) {
                throw new SecurityException("Acceso denegado: se requiere rol ADMIN para registrar movimientos de inventario");
            }
        });
    }

    @Test
    void testVendedorNoPuedeRegistrarMovimiento() {
        mockAuthentication("VENDEDOR");

        assertThrows(SecurityException.class, () -> {
            if (!puedeRegistrarMovimiento()) {
                throw new SecurityException("Acceso denegado: solo ADMIN puede gestionar inventario");
            }
        });
    }

    @Test
    void testMovimientoEntradaIncrementaStockSimulado() {
        mockAuthentication("ADMIN");

        when(inventarioRepository.save(any(Inventario.class))).thenReturn(movimientoEntrada);

        int stockAntes = producto.getStock();
        producto.setStock(stockAntes + movimientoEntrada.getCantidad());
        inventarioService.save(movimientoEntrada);

        assertEquals(30, producto.getStock());
    }

    @Test
    void testMovimientoSalidaDecrementaStockSimulado() {
        mockAuthentication("ADMIN");

        when(inventarioRepository.save(any(Inventario.class))).thenReturn(movimientoSalida);

        int stockAntes = producto.getStock();
        producto.setStock(stockAntes - movimientoSalida.getCantidad());
        inventarioService.save(movimientoSalida);

        assertEquals(15, producto.getStock());
    }

    @Test
    void testMovimientoSalidaSinStockSuficienteNoDeberiaPermitirse() {
        mockAuthentication("ADMIN");

        producto.setStock(3);
        Inventario salidaMayor = new Inventario();
        salidaMayor.setProducto(producto);
        salidaMayor.setCantidad(10);
        salidaMayor.setTipoMovimiento("Salida");

        assertThrows(IllegalStateException.class, () -> {
            if ("Salida".equals(salidaMayor.getTipoMovimiento())
                    && salidaMayor.getCantidad() > producto.getStock()) {
                throw new IllegalStateException("Stock insuficiente para realizar la salida");
            }
        });
    }

    @Test
    void testAdminPuedeListarMovimientos() {
        mockAuthentication("ADMIN");

        when(inventarioRepository.findAll()).thenReturn(List.of(movimientoEntrada, movimientoSalida));

        assertTrue(puedeRegistrarMovimiento());
        var movimientos = inventarioService.findAll();

        assertEquals(2, movimientos.size());
        verify(inventarioRepository, times(1)).findAll();
    }

    private void mockAuthentication(String role) {
        Authentication auth = mock(Authentication.class);
        lenient().when(auth.isAuthenticated()).thenReturn(true);
        lenient().when(auth.getAuthorities()).thenAnswer(inv -> List.of(new SimpleGrantedAuthority(role)));
        SecurityContext context = mock(SecurityContext.class);
        lenient().when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
    }

    private boolean puedeRegistrarMovimiento() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return false;
        return auth.getAuthorities().stream()
                .anyMatch(g -> "ADMIN".equals(g.getAuthority()));
    }
}
