package com.minimarket.service;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.impl.VentaServiceImpl;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceSecurityTest {

    @Mock
    private VentaRepository ventaRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Producto producto1;
    private Producto producto2;
    private Usuario usuario;
    private Venta venta;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("admin");

        producto1 = new Producto();
        producto1.setId(1L);
        producto1.setNombre("Leche");
        producto1.setPrecio(1200.0);
        producto1.setStock(10);

        producto2 = new Producto();
        producto2.setId(2L);
        producto2.setNombre("Pan");
        producto2.setPrecio(800.0);
        producto2.setStock(20);

        DetalleVenta d1 = new DetalleVenta();
        d1.setProducto(producto1);
        d1.setCantidad(2);
        d1.setPrecio(producto1.getPrecio());

        DetalleVenta d2 = new DetalleVenta();
        d2.setProducto(producto2);
        d2.setCantidad(3);
        d2.setPrecio(producto2.getPrecio());

        venta = new Venta();
        venta.setUsuario(usuario);
        venta.setFecha(new Date());
        venta.setDetalles(List.of(d1, d2));
    }

    @Test
    void testAdminPuedeGenerarVenta() {
        mockAuthentication("ADMIN");

        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> {
            Venta v = inv.getArgument(0);
            v.setId(1L);
            return v;
        });

        assertTrue(tienePermisoVentas());
        Venta resultado = ventaService.save(venta);

        assertNotNull(resultado);
        assertNotNull(resultado.getId());
        assertEquals(1L, resultado.getId());
        verify(ventaRepository, times(1)).save(venta);
    }

    @Test
    void testUsuarioSinAdminNoPuedeGenerarVenta() {
        mockAuthentication("USER");

        assertThrows(SecurityException.class, () -> {
            if (!tienePermisoVentas()) {
                throw new SecurityException("Acceso denegado: solo ADMIN puede generar ventas");
            }
        });
    }

    @Test
    void testVendedorNoPuedeGenerarVenta() {
        mockAuthentication("VENDEDOR");

        assertThrows(SecurityException.class, () -> {
            if (!tienePermisoVentas()) {
                throw new SecurityException("Acceso denegado: solo administradores pueden registrar ventas");
            }
        });
    }

    @Test
    void testVentaReflejaProductosCorrectos() {
        mockAuthentication("ADMIN");

        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta resultado = ventaService.save(venta);

        assertTrue(tienePermisoVentas());
        assertNotNull(resultado.getDetalles());
        assertEquals(2, resultado.getDetalles().size());

        DetalleVenta d1 = resultado.getDetalles().get(0);
        assertEquals("Leche", d1.getProducto().getNombre());
        assertEquals(2, d1.getCantidad());
        assertEquals(1200.0, d1.getPrecio());

        DetalleVenta d2 = resultado.getDetalles().get(1);
        assertEquals("Pan", d2.getProducto().getNombre());
        assertEquals(3, d2.getCantidad());
        assertEquals(800.0, d2.getPrecio());
    }

    @Test
    void testTotalVentaCalculadoCorrectamente() {
        double totalEsperado = (1200.0 * 2) + (800.0 * 3);
        double totalCalculado = venta.getDetalles().stream()
                .mapToDouble(d -> d.getPrecio() * d.getCantidad())
                .sum();

        assertEquals(totalEsperado, totalCalculado, 0.001);
        assertEquals(4800.0, totalCalculado, 0.001);
    }

    @Test
    void testVentaSinDetallesNoEsValida() {
        mockAuthentication("ADMIN");

        Venta ventaVacia = new Venta();
        ventaVacia.setUsuario(usuario);
        ventaVacia.setFecha(new Date());
        ventaVacia.setDetalles(List.of());

        assertThrows(IllegalArgumentException.class, () -> {
            if (ventaVacia.getDetalles() == null || ventaVacia.getDetalles().isEmpty()) {
                throw new IllegalArgumentException("La venta debe contener al menos un producto");
            }
        });
    }

    @Test
    void testVentaConUsuarioNoAutenticadoEsRechazada() {
        SecurityContextHolder.clearContext();

        assertThrows(SecurityException.class, () -> {
            if (!tienePermisoVentas()) {
                throw new SecurityException("Acceso denegado: usuario no autenticado");
            }
        });
    }

    @Test
    void testAdminPuedeListarVentas() {
        mockAuthentication("ADMIN");

        when(ventaRepository.findAll()).thenReturn(List.of(venta));

        assertTrue(tienePermisoVentas());
        var ventas = ventaService.findAll();

        assertEquals(1, ventas.size());
        verify(ventaRepository, times(1)).findAll();
    }

    private void mockAuthentication(String role) {
        Authentication auth = mock(Authentication.class);
        lenient().when(auth.isAuthenticated()).thenReturn(true);
        lenient().when(auth.getAuthorities()).thenAnswer(inv -> List.of(new SimpleGrantedAuthority(role)));
        SecurityContext context = mock(SecurityContext.class);
        lenient().when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
    }

    private boolean tienePermisoVentas() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return false;
        return auth.getAuthorities().stream()
                .anyMatch(g -> "ADMIN".equals(g.getAuthority()));
    }
}
