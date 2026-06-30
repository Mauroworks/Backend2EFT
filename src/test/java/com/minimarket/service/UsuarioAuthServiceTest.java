package com.minimarket.service;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.security.model.CustomUserDetails;
import com.minimarket.security.service.CustomUserDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioAuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private CustomUserDetailsService authService;

    private PasswordEncoder passwordEncoder;
    private Usuario usuarioValido;
    private Usuario usuarioAdmin;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();

        usuarioValido = new Usuario();
        usuarioValido.setId(1L);
        usuarioValido.setUsername("juan");
        usuarioValido.setPassword(passwordEncoder.encode("pass123"));
        usuarioValido.setRoles(Set.of(new Rol("USER")));

        usuarioAdmin = new Usuario();
        usuarioAdmin.setId(2L);
        usuarioAdmin.setUsername("admin");
        usuarioAdmin.setPassword(passwordEncoder.encode("admin123"));
        usuarioAdmin.setRoles(Set.of(new Rol("ADMIN")));
    }

    @Test
    void testLoadUserByUsernameUsuarioValido() {
        when(usuarioRepository.findByUsername("juan")).thenReturn(Optional.of(usuarioValido));

        UserDetails userDetails = authService.loadUserByUsername("juan");

        assertNotNull(userDetails);
        assertEquals("juan", userDetails.getUsername());
        assertTrue(userDetails instanceof CustomUserDetails);

        verify(usuarioRepository, times(1)).findByUsername("juan");
    }

    @Test
    void testLoadUserByUsernameUsuarioAdmin() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuarioAdmin));

        UserDetails userDetails = authService.loadUserByUsername("admin");

        assertNotNull(userDetails);
        assertEquals("admin", userDetails.getUsername());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> "ADMIN".equals(a.getAuthority())));

        verify(usuarioRepository, times(1)).findByUsername("admin");
    }

    @Test
    void testLoadUserByUsernameUsuarioNoExistenteLanzaExcepcion() {
        when(usuarioRepository.findByUsername("inexistente")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> {
            authService.loadUserByUsername("inexistente");
        });

        verify(usuarioRepository, times(1)).findByUsername("inexistente");
    }

    @Test
    void testPasswordValidaCoincide() {
        String rawPassword = "pass123";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
    }

    @Test
    void testPasswordInvalidaNoCoincide() {
        String encodedPassword = passwordEncoder.encode("pass123");

        assertFalse(passwordEncoder.matches("wrongpass", encodedPassword));
    }

    @Test
    void testPasswordVaciaNoDebeCoincidir() {
        String encodedPassword = passwordEncoder.encode("pass123");

        assertFalse(passwordEncoder.matches("", encodedPassword));
    }

    @Test
    void testCustomUserDetailsDevuelveRolesComoAuthorities() {
        CustomUserDetails userDetails = new CustomUserDetails(usuarioAdmin);

        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> "ADMIN".equals(a.getAuthority())));
        assertEquals(1, userDetails.getAuthorities().size());
    }

    @Test
    void testCustomUserDetailsDevuelveUsuarioCorrecto() {
        CustomUserDetails userDetails = new CustomUserDetails(usuarioValido);

        assertEquals("juan", userDetails.getUsername());
        assertTrue(userDetails.getPassword().startsWith("$2a$"));
        assertTrue(userDetails.isAccountNonExpired());
        assertTrue(userDetails.isAccountNonLocked());
        assertTrue(userDetails.isCredentialsNonExpired());
        assertTrue(userDetails.isEnabled());
    }

    @Test
    void testLoadUserByUsernameUsernameNullLanzaExcepcion() {
        assertThrows(UsernameNotFoundException.class, () -> {
            authService.loadUserByUsername(null);
        });
    }

    @Test
    void testMultipleUsuariosPuedenAutenticarse() {
        when(usuarioRepository.findByUsername("juan")).thenReturn(Optional.of(usuarioValido));
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(usuarioAdmin));

        UserDetails user1 = authService.loadUserByUsername("juan");
        UserDetails user2 = authService.loadUserByUsername("admin");

        assertNotNull(user1);
        assertNotNull(user2);
        assertEquals("juan", user1.getUsername());
        assertEquals("admin", user2.getUsername());

        verify(usuarioRepository, times(1)).findByUsername("juan");
        verify(usuarioRepository, times(1)).findByUsername("admin");
    }
}
