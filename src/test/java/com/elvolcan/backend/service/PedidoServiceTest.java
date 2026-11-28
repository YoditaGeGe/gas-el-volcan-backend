package com.elvolcan.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.elvolcan.backend.entity.Cliente;
import com.elvolcan.backend.entity.EstadoPedido;
import com.elvolcan.backend.entity.Pedido;
import com.elvolcan.backend.entity.Producto;
import com.elvolcan.backend.repository.ClienteRepository;
import com.elvolcan.backend.repository.PedidoRepository;
import com.elvolcan.backend.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void delegaConsultasGeneralesYPorEstado() {
        Pedido pedido = pedido(1L, EstadoPedido.PENDIENTE, producto(4));
        when(pedidoRepository.findAll()).thenReturn(List.of(pedido));
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedido));
        when(pedidoRepository.findByEstado(EstadoPedido.PENDIENTE)).thenReturn(List.of(pedido));

        assertEquals(pedido, pedidoService.obtenerTodos().get(0));
        assertEquals(pedido, pedidoService.buscarPorId(1L).orElseThrow());
        assertEquals(pedido, pedidoService.obtenerPorEstado(EstadoPedido.PENDIENTE).get(0));
    }

    @Test
    void crearPedidoValidoAplicaValoresPorDefectoYDescuentaStock() {
        Cliente cliente = cliente(1L);
        Producto producto = producto(3);
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente(1L));
        pedido.setProducto(producto(2L));
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(producto)).thenReturn(producto);
        when(pedidoRepository.save(pedido)).thenReturn(pedido);
        LocalDateTime antes = LocalDateTime.now();

        Pedido creado = pedidoService.guardar(pedido).orElseThrow();

        assertEquals(cliente, creado.getCliente());
        assertEquals(producto, creado.getProducto());
        assertEquals(EstadoPedido.PENDIENTE, creado.getEstado());
        assertEquals(new BigDecimal("14990.00"), creado.getTotal());
        assertEquals("EFECTIVO", creado.getMetodoPago());
        assertTrue(!creado.getFechaPedido().isBefore(antes));
        assertEquals(2, producto.getStock());
        verify(productoRepository).save(producto);
        verify(pedidoRepository).save(pedido);
    }

    @Test
    void crearPedidoRechazaReferenciasAusentesYEntidadesInexistentes() {
        assertTrue(pedidoService.guardar(new Pedido()).isEmpty());

        Pedido conReferencias = new Pedido();
        conReferencias.setCliente(cliente(1L));
        conReferencias.setProducto(producto(2L));
        when(clienteRepository.findById(1L)).thenReturn(Optional.empty());
        assertTrue(pedidoService.guardar(conReferencias).isEmpty());

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente(1L)));
        when(productoRepository.findById(2L)).thenReturn(Optional.empty());
        assertTrue(pedidoService.guardar(conReferencias).isEmpty());
    }

    @Test
    void crearPedidoSinStockFallaSinGuardar() {
        Pedido pedido = new Pedido();
        pedido.setCliente(cliente(1L));
        pedido.setProducto(producto(2L));
        Producto agotado = producto(0);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente(1L)));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(agotado));

        assertThrows(IllegalStateException.class, () -> pedidoService.guardar(pedido));
        verify(pedidoRepository, never()).save(pedido);
    }

    @Test
    void cancelarPedidoDevuelveStockYMarcaPagoAlEntregar() {
        Producto productoCancelado = producto(2);
        Pedido pendiente = pedido(1L, EstadoPedido.PENDIENTE, productoCancelado);
        Pedido cancelar = new Pedido();
        cancelar.setEstado(EstadoPedido.CANCELADO);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pendiente));
        when(productoRepository.save(productoCancelado)).thenReturn(productoCancelado);
        when(pedidoRepository.save(pendiente)).thenReturn(pendiente);

        assertEquals(pendiente, pedidoService.actualizar(1L, cancelar).orElseThrow());
        assertEquals(3, productoCancelado.getStock());
        verify(productoRepository).save(productoCancelado);

        Producto productoEntregado = producto(1);
        Pedido enCamino = pedido(2L, EstadoPedido.EN_CAMINO, productoEntregado);
        Pedido entregar = new Pedido();
        entregar.setEstado(EstadoPedido.ENTREGADO);
        when(pedidoRepository.findById(2L)).thenReturn(Optional.of(enCamino));
        when(pedidoRepository.save(enCamino)).thenReturn(enCamino);

        pedidoService.actualizar(2L, entregar);

        assertTrue(enCamino.isPagoRegistrado());
        assertEquals(1, productoEntregado.getStock());
        verify(productoRepository, never()).save(productoEntregado);
    }

    @Test
    void eliminarPedidoDevuelveStockSoloSiNoEstabaCancelado() {
        Producto activo = producto(2);
        Pedido pedidoActivo = pedido(1L, EstadoPedido.PENDIENTE, activo);
        Producto cancelado = producto(4);
        Pedido pedidoCancelado = pedido(2L, EstadoPedido.CANCELADO, cancelado);
        when(pedidoRepository.findById(1L)).thenReturn(Optional.of(pedidoActivo));
        when(pedidoRepository.findById(2L)).thenReturn(Optional.of(pedidoCancelado));
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());
        when(productoRepository.save(activo)).thenReturn(activo);

        assertTrue(pedidoService.eliminarPorId(1L));
        assertEquals(3, activo.getStock());
        assertTrue(pedidoService.eliminarPorId(2L));
        assertEquals(4, cancelado.getStock());
        assertFalse(pedidoService.eliminarPorId(99L));
        verify(pedidoRepository).delete(pedidoActivo);
        verify(pedidoRepository).delete(pedidoCancelado);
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

    private Producto producto(int stock) {
        Producto producto = producto(2L);
        producto.setStock(stock);
        return producto;
    }

    private Producto producto(Long id) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre("Cilindro 11 kg");
        producto.setTipoKg(11);
        producto.setPrecio(new BigDecimal("14990.00"));
        producto.setStock(5);
        return producto;
    }

    private Pedido pedido(Long id, EstadoPedido estado, Producto producto) {
        Pedido pedido = new Pedido();
        pedido.setId(id);
        pedido.setCliente(cliente(1L));
        pedido.setProducto(producto);
        pedido.setFechaPedido(LocalDateTime.now());
        pedido.setEstado(estado);
        pedido.setTotal(new BigDecimal("14990.00"));
        pedido.setMetodoPago("EFECTIVO");
        return pedido;
    }
}
