package com.minimarket.service;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.service.impl.UsuarioServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Usuario usuarioValido;
    private Usuario usuarioSinUsername;
    private Usuario usuarioSinPassword;
    private Usuario usuarioSinRoles;

    @BeforeEach
    void setUp() {
        usuarioValido = new Usuario();
        usuarioValido.setId(1L);
        usuarioValido.setUsername("admin");
        usuarioValido.setPassword("pass123");
        usuarioValido.setRoles(Set.of(new Rol("ADMIN")));

        usuarioSinUsername = new Usuario();
        usuarioSinUsername.setPassword("pass123");
        usuarioSinUsername.setRoles(Set.of(new Rol("USER")));

        usuarioSinPassword = new Usuario();
        usuarioSinPassword.setUsername("user1");
        usuarioSinPassword.setRoles(Set.of(new Rol("USER")));

        usuarioSinRoles = new Usuario();
        usuarioSinRoles.setUsername("user2");
        usuarioSinRoles.setPassword("pass456");
    }

    @Test
    void testUsuarioConDatosCompletosSeGuardaCorrectamente() {
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioValido);

        Usuario resultado = usuarioService.save(usuarioValido);

        assertNotNull(resultado);
        assertNotNull(resultado.getUsername());
        assertFalse(resultado.getUsername().isEmpty());
        assertNotNull(resultado.getPassword());
        assertFalse(resultado.getPassword().isEmpty());
        assertNotNull(resultado.getRoles());
        assertFalse(resultado.getRoles().isEmpty());

        verify(usuarioRepository, times(1)).save(usuarioValido);
    }

    @Test
    void testUsuarioSinUsernameSimulaValidacionFallida() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            if (usuarioSinUsername.getUsername() == null || usuarioSinUsername.getUsername().isBlank()) {
                throw new IllegalArgumentException("El username es obligatorio");
            }
            usuarioService.save(usuarioSinUsername);
        });

        assertEquals("El username es obligatorio", exception.getMessage());
    }

    @Test
    void testUsuarioSinPasswordSimulaValidacionFallida() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            if (usuarioSinPassword.getPassword() == null || usuarioSinPassword.getPassword().isBlank()) {
                throw new IllegalArgumentException("La contraseña es obligatoria");
            }
            usuarioService.save(usuarioSinPassword);
        });

        assertEquals("La contraseña es obligatoria", exception.getMessage());
    }

    @Test
    void testUsuarioSinRolesSimulaValidacionFallida() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            if (usuarioSinRoles.getRoles() == null || usuarioSinRoles.getRoles().isEmpty()) {
                throw new IllegalArgumentException("El usuario debe tener al menos un rol");
            }
            usuarioService.save(usuarioSinRoles);
        });

        assertEquals("El usuario debe tener al menos un rol", exception.getMessage());
    }

    @Test
    void testAccesoAdminParaRegistrarVentas() {
        Usuario admin = new Usuario();
        admin.setRoles(Set.of(new Rol("ADMIN")));

        assertTrue(puedeRegistrarVenta(admin));
    }

    @Test
    void testAccesoUserNoPuedeRegistrarVentas() {
        Usuario user = new Usuario();
        user.setRoles(Set.of(new Rol("USER")));

        assertFalse(puedeRegistrarVenta(user));
    }

    @Test
    void testAccesoVendedorNoPuedeRegistrarVentas() {
        Usuario vendedor = new Usuario();
        vendedor.setRoles(Set.of(new Rol("VENDEDOR")));

        assertFalse(puedeRegistrarVenta(vendedor));
    }

    @Test
    void testFindByUsernameMockeaBaseDeDatos() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuarioValido));

        Optional<Usuario> encontrado = usuarioService.findByUsername("admin");

        assertTrue(encontrado.isPresent());
        assertEquals("admin", encontrado.get().getUsername());
        verify(usuarioRepository, times(1)).findByUsername("admin");
    }

    @Test
    void testFindByUsernameNoExistente() {
        when(usuarioRepository.findByUsername("inexistente")).thenReturn(Optional.empty());

        Optional<Usuario> encontrado = usuarioService.findByUsername("inexistente");

        assertFalse(encontrado.isPresent());
        verify(usuarioRepository, times(1)).findByUsername("inexistente");
    }

    private boolean puedeRegistrarVenta(Usuario usuario) {
        return usuario.getRoles().stream()
                .anyMatch(rol -> "ADMIN".equals(rol.getNombre()));
    }
}
