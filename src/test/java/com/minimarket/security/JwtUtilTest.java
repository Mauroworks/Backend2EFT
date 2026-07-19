package com.minimarket.security;

import com.minimarket.security.util.JwtUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class JwtUtilTest {

    @Autowired
    private JwtUtil jwtUtil;

    @Test
    public void testGeneracionYExtraccionDeToken() {
        String username = "admin";
        String roles = "ADMINISTRADOR";
        UserDetails userDetails = new User(username, "password", Collections.emptyList());
        String token = jwtUtil.generateTokenWithRoles(userDetails, roles);

        assertNotNull(token);
        assertFalse(token.isEmpty());

        String extractedUsername = jwtUtil.extractUsername(token);
        assertEquals(username, extractedUsername);
    }

    @Test
    public void testValidacionDeTokenConUsuarioCorrecto() {
        String username = "cajero1";
        UserDetails userDetails = new User(username, "password", Collections.emptyList());
        String token = jwtUtil.generateTokenWithRoles(userDetails, "CAJERO");

        assertTrue(jwtUtil.validateToken(token, userDetails));
    }

    @Test
    public void testRechazoDeTokenConUsuarioIncorrecto() {
        UserDetails adminUser = new User("admin", "password", Collections.emptyList());
        String token = jwtUtil.generateTokenWithRoles(adminUser, "ADMINISTRADOR");

        UserDetails otherUser = new User("cliente1", "password", Collections.emptyList());
        assertFalse(jwtUtil.validateToken(token, otherUser));
    }

    @Test
    public void testDeteccionDeTokenConFormatoInvalido() {
        String tokenInvalido = "token.invalido.falso";
        assertFalse(jwtUtil.isTokenValid(tokenInvalido));
    }

    @Test
    public void testExtraccionDeRolesDesdeToken() {
        String roles = "ADMINISTRADOR,CAJERO";
        UserDetails userDetails = new User("multirole", "password", Collections.emptyList());
        String token = jwtUtil.generateTokenWithRoles(userDetails, roles);

        String extractedRoles = jwtUtil.extractClaim(token, claims -> (String) claims.get("roles"));
        assertNotNull(extractedRoles);
        assertTrue(extractedRoles.contains("ADMINISTRADOR"));
        assertTrue(extractedRoles.contains("CAJERO"));
    }
}
