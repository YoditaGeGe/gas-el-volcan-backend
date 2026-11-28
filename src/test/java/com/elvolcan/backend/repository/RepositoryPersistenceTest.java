package com.elvolcan.backend.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import com.elvolcan.backend.entity.Cliente;
import com.elvolcan.backend.entity.EstadoPedido;
import com.elvolcan.backend.entity.Pedido;
import com.elvolcan.backend.entity.Producto;
import com.elvolcan.backend.entity.TokenRenovacion;

@DataJpaTest
@ActiveProfiles("test")
class RepositoryPersistenceTest {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private TokenRenovacionRepository tokenRenovacionRepository;

    @Test
    void persisteYConsultaProductosClientesPedidosYTokens() {
        Cliente cliente = new Cliente();
        cliente.setNombre("Cliente de repositorio");
        cliente.setDireccion("Av. Prueba 123");
        cliente.setTelefono("912345678");
        cliente.setEmail("repositorio@example.com");
        cliente = clienteRepository.saveAndFlush(cliente);

        Producto producto = new Producto();
        producto.setNombre("Cilindro de repositorio");
        producto.setTipoKg(11);
        producto.setPrecio(new BigDecimal("14990.00"));
        producto.setStock(3);
        producto = productoRepository.saveAndFlush(producto);

        assertTrue(productoRepository.findById(producto.getId()).isPresent());
        assertEquals(1, productoRepository.findAll().size());

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setProducto(producto);
        pedido.setFechaPedido(LocalDateTime.now());
        pedido.setEstado(EstadoPedido.PENDIENTE);
        pedido.setTotal(producto.getPrecio());
        pedido.setMetodoPago("EFECTIVO");
        pedido = pedidoRepository.saveAndFlush(pedido);

        assertEquals(1, pedidoRepository.findByEstado(EstadoPedido.PENDIENTE).size());
        assertTrue(pedidoRepository.existsByCliente_Id(cliente.getId()));
        assertTrue(pedidoRepository.existsByProducto_Id(producto.getId()));
        assertTrue(clienteRepository.findByEmail("repositorio@example.com").isPresent());

        TokenRenovacion token = new TokenRenovacion();
        token.setUsuario("repositorio@example.com");
        token.setRol("CLIENTE");
        token.setTokenHash("a".repeat(64));
        token.setExpira(LocalDateTime.now().plusDays(1));
        token = tokenRenovacionRepository.saveAndFlush(token);
        assertTrue(tokenRenovacionRepository.findById(token.getId()).isPresent());

        pedidoRepository.deleteById(pedido.getId());
        productoRepository.deleteById(producto.getId());
        tokenRenovacionRepository.deleteById(token.getId());
        clienteRepository.deleteById(cliente.getId());
        assertTrue(pedidoRepository.findById(pedido.getId()).isEmpty());
        assertTrue(productoRepository.findById(producto.getId()).isEmpty());
        assertTrue(clienteRepository.findById(cliente.getId()).isEmpty());
    }
}
