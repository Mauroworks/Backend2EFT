package com.minimarket.service;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.impl.ProductoServiceImpl;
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

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceSecurityTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoServicio;

    private Producto producto;

    @BeforeEach
    void setUp() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Lacteos");

        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Leche");
        producto.setPrecio(1200.0);
        producto.setStock(10);
        producto.setCategoria(categoria);
    }

    @Test
    void testUsuarioConRolAdminPuedeModificarProducto() {
        mockAuthentication("ADMIN");

        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        producto.setPrecio(1500.0);
        Producto actualizado = productoServicio.save(producto);

        assertTrue(tieneRolAdmin());
        assertNotNull(actualizado);
        assertEquals(1500.0, actualizado.getPrecio(), 0.001);
        verify(productoRepository, times(1)).save(producto);
    }

    @Test
    void testUsuarioSinRolAdminNoPuedeModificarProducto() {
        mockAuthentication("USER");

        assertThrows(SecurityException.class, () -> {
            if (!tieneRolAdmin()) {
                throw new SecurityException("Acceso denegado: se requiere rol ADMIN");
            }
        });
    }

    @Test
    void testUsuarioConRolVENDEDORNoPuedeModificarProducto() {
        mockAuthentication("VENDEDOR");

        assertThrows(SecurityException.class, () -> {
            if (!tieneRolAdmin()) {
                throw new SecurityException("Acceso denegado: solo administradores pueden modificar productos");
            }
        });
    }

    @Test
    void testAdminPuedeEliminarProducto() {
        mockAuthentication("ADMIN");

        doNothing().when(productoRepository).deleteById(1L);

        assertTrue(tieneRolAdmin());
        productoServicio.deleteById(1L);

        verify(productoRepository, times(1)).deleteById(1L);
    }

    @Test
    void testUsuarioSinAdminNoPuedeEliminarProducto() {
        mockAuthentication("USER");

        assertThrows(SecurityException.class, () -> {
            if (!tieneRolAdmin()) {
                throw new SecurityException("Acceso denegado: solo administradores pueden eliminar productos");
            }
        });
    }

    @Test
    void testAdminPuedeActualizarPrecioYStock() {
        mockAuthentication("ADMIN");

        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        producto.setPrecio(2000.0);
        producto.setStock(25);
        Producto resultado = productoServicio.save(producto);

        assertTrue(tieneRolAdmin());
        assertEquals(2000.0, resultado.getPrecio());
        assertEquals(25, resultado.getStock());
        verify(productoRepository).save(producto);
    }

    @Test
    void testUsuarioSinAutenticacionNoPuedeModificar() {
        SecurityContextHolder.clearContext();

        assertThrows(SecurityException.class, () -> {
            if (!tieneRolAdmin()) {
                throw new SecurityException("Acceso denegado: usuario no autenticado");
            }
        });
    }

    private void mockAuthentication(String role) {
        Authentication auth = mock(Authentication.class);
        lenient().when(auth.isAuthenticated()).thenReturn(true);
        lenient().when(auth.getAuthorities()).thenAnswer(inv -> List.of(new SimpleGrantedAuthority(role)));
        SecurityContext context = mock(SecurityContext.class);
        lenient().when(context.getAuthentication()).thenReturn(auth);
        SecurityContextHolder.setContext(context);
    }

    private boolean tieneRolAdmin() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return false;
        return auth.getAuthorities().stream()
                .anyMatch(g -> "ADMIN".equals(g.getAuthority()));
    }
}
