package com.elvolcan.backend.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.elvolcan.backend.entity.Cliente;
import com.elvolcan.backend.entity.EstadoPedido;
import com.elvolcan.backend.entity.Pedido;
import com.elvolcan.backend.entity.Producto;
import com.elvolcan.backend.security.JwtService;
import com.elvolcan.backend.service.PedidoService;

@WebMvcTest(PedidoController.class)
@AutoConfigureMockMvc(addFilters = false)
class PedidoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PedidoService pedidoService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void postPedidoRespondeCreatedYErroresDeValidacion() throws Exception {
        when(pedidoService.guardar(org.mockito.ArgumentMatchers.any(Pedido.class)))
                .thenReturn(Optional.of(pedido()));

        mockMvc.perform(post("/api/v1/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "cliente": {"id": 1},
                                  "producto": {"id": 2},
                                  "metodoPago": "EFECTIVO"
                                }
                                """))
                .andExpect(status().isCreated());

        when(pedidoService.guardar(org.mockito.ArgumentMatchers.any(Pedido.class)))
                .thenReturn(Optional.empty());
        mockMvc.perform(post("/api/v1/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"metodoPago":"EFECTIVO"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getPedidoInexistenteRespondeNotFound() throws Exception {
        when(pedidoService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/pedidos/99"))
                .andExpect(status().isNotFound());
    }

    private Pedido pedido() {
        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombre("Cliente QA");
        cliente.setDireccion("Av. Prueba 123");
        cliente.setTelefono("912345678");
        cliente.setEmail("qa@example.com");

        Producto producto = new Producto();
        producto.setId(2L);
        producto.setNombre("Cilindro 11 kg");
        producto.setTipoKg(11);
        producto.setPrecio(new BigDecimal("14990.00"));
        producto.setStock(5);

        Pedido pedido = new Pedido();
        pedido.setId(3L);
        pedido.setCliente(cliente);
        pedido.setProducto(producto);
        pedido.setEstado(EstadoPedido.PENDIENTE);
        pedido.setTotal(new BigDecimal("14990.00"));
        pedido.setMetodoPago("EFECTIVO");
        return pedido;
    }
}
