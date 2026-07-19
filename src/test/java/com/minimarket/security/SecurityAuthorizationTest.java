package com.minimarket.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityAuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "admin", authorities = {"ADMINISTRADOR"})
    public void testAdministradorAccedeATodosLosEndpoints() throws Exception {
        mockMvc.perform(get("/api/productos")).andExpect(status().isOk());
        mockMvc.perform(get("/api/ventas")).andExpect(status().isOk());
        mockMvc.perform(get("/api/inventario")).andExpect(status().isOk());
        mockMvc.perform(get("/api/usuarios")).andExpect(status().isOk());
        mockMvc.perform(get("/api/categorias")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "cajero1", authorities = {"CAJERO"})
    public void testCajeroAccedeAProductosVentasEInventario() throws Exception {
        mockMvc.perform(get("/api/productos")).andExpect(status().isOk());
        mockMvc.perform(get("/api/ventas")).andExpect(status().isOk());
        mockMvc.perform(get("/api/inventario")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "cajero1", authorities = {"CAJERO"})
    public void testCajeroNoAccedeAGestionDeUsuarios() throws Exception {
        mockMvc.perform(get("/api/usuarios")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "cliente1", authorities = {"CLIENTE"})
    public void testClienteSoloListaProductos() throws Exception {
        mockMvc.perform(get("/api/productos")).andExpect(status().isOk());
        mockMvc.perform(get("/api/categorias")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "cliente1", authorities = {"CLIENTE"})
    public void testClienteNoAccedeAVentasNiInventario() throws Exception {
        mockMvc.perform(get("/api/ventas")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/inventario")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/usuarios")).andExpect(status().isForbidden());
    }
}
