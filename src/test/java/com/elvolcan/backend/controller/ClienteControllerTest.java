package com.elvolcan.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.elvolcan.backend.entity.Cliente;
import com.elvolcan.backend.security.JwtService;
import com.elvolcan.backend.service.ClienteService;

@WebMvcTest(ClienteController.class)
@AutoConfigureMockMvc(addFilters = false)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClienteService clienteService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void postClienteRespondeCreated() throws Exception {
        when(clienteService.guardar(any(Cliente.class))).thenAnswer(invocation -> {
            Cliente cliente = invocation.getArgument(0);
            cliente.setId(5L);
            return cliente;
        });

        mockMvc.perform(post("/api/v1/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Cliente QA",
                                  "direccion": "Av. Prueba 123",
                                  "telefono": "912345678",
                                  "email": "qa@example.com",
                                  "clave": "clave-segura"
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void getPorIdYDeleteDistinguenRegistroInexistente() throws Exception {
        when(clienteService.buscarPorId(5L)).thenReturn(Optional.of(cliente(5L)));
        when(clienteService.buscarPorId(99L)).thenReturn(Optional.empty());
        when(clienteService.eliminarPorId(5L)).thenReturn(true);
        when(clienteService.eliminarPorId(99L)).thenReturn(false);

        mockMvc.perform(get("/api/v1/clientes/5"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/clientes/99"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/v1/clientes/5"))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/v1/clientes/99"))
                .andExpect(status().isNotFound());
    }

    private Cliente cliente(Long id) {
        Cliente cliente = new Cliente();
        cliente.setId(id);
        cliente.setNombre("Cliente QA");
        cliente.setDireccion("Av. Prueba 123");
        cliente.setTelefono("912345678");
        cliente.setEmail("qa@example.com");
        return cliente;
    }
}
