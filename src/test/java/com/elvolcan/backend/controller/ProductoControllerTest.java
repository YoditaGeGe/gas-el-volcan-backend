package com.elvolcan.backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

import com.elvolcan.backend.entity.Producto;
import com.elvolcan.backend.security.JwtService;
import com.elvolcan.backend.service.ProductoService;

@WebMvcTest(ProductoController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductoService productoService;

    @MockitoBean
    private JwtService jwtService;

    @Test
    void postProductoRespondeCreated() throws Exception {
        when(productoService.guardar(any(Producto.class))).thenAnswer(invocation -> {
            Producto producto = invocation.getArgument(0);
            producto.setId(7L);
            return producto;
        });

        mockMvc.perform(post("/api/v1/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Cilindro de prueba",
                                  "tipoKg": 11,
                                  "descripcion": "Prueba de controlador",
                                  "precio": 12000.00,
                                  "stock": 4
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void getPutYDeleteRespondenSegunLaExistenciaDelProducto() throws Exception {
        Producto producto = producto(7L);
        when(productoService.buscarPorId(7L)).thenReturn(Optional.of(producto));
        when(productoService.actualizar(eq(7L), any(Producto.class))).thenReturn(Optional.of(producto));
        when(productoService.buscarPorId(99L)).thenReturn(Optional.empty());
        when(productoService.actualizar(eq(99L), any(Producto.class))).thenReturn(Optional.empty());
        when(productoService.eliminarPorId(7L)).thenReturn(true);
        when(productoService.eliminarPorId(99L)).thenReturn(false);

        mockMvc.perform(get("/api/v1/productos/7"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/productos/99"))
                .andExpect(status().isNotFound());
        mockMvc.perform(put("/api/v1/productos/7")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Cilindro actualizado","tipoKg":11,"precio":13000,"stock":3}
                                """))
                .andExpect(status().isOk());
        mockMvc.perform(put("/api/v1/productos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"No existe","tipoKg":11,"precio":13000,"stock":3}
                                """))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/v1/productos/7"))
                .andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/v1/productos/99"))
                .andExpect(status().isNotFound());
    }

    private Producto producto(Long id) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre("Cilindro de prueba");
        producto.setTipoKg(11);
        producto.setPrecio(new BigDecimal("12000.00"));
        producto.setStock(4);
        return producto;
    }
}
