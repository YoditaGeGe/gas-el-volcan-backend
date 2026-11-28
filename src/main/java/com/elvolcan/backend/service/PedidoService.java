package com.elvolcan.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.elvolcan.backend.entity.EstadoPedido;
import com.elvolcan.backend.entity.Pedido;
import com.elvolcan.backend.entity.Producto;
import com.elvolcan.backend.repository.ClienteRepository;
import com.elvolcan.backend.repository.PedidoRepository;
import com.elvolcan.backend.repository.ProductoRepository;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ProductoRepository productoRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ClienteRepository clienteRepository,
            ProductoRepository productoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.productoRepository = productoRepository;
    }

    public List<Pedido> obtenerTodos() {
        return pedidoRepository.findAll();
    }

    public Optional<Pedido> buscarPorId(Long id) {
        return pedidoRepository.findById(id);
    }

    public List<Pedido> obtenerPorEstado(EstadoPedido estado) {
        return pedidoRepository.findByEstado(estado);
    }

    @Transactional
    public Optional<Pedido> guardar(Pedido pedido) {
        if (pedido.getCliente() == null || pedido.getCliente().getId() == null
                || pedido.getProducto() == null || pedido.getProducto().getId() == null) {
            return Optional.empty();
        }

        return clienteRepository.findById(pedido.getCliente().getId()).flatMap(cliente ->
                productoRepository.findById(pedido.getProducto().getId()).map(producto -> {
                    if (producto.getStock() == null || producto.getStock() <= 0) {
                        throw new IllegalStateException("Sin stock disponible para el cilindro solicitado");
                    }

                    pedido.setCliente(cliente);
                    pedido.setProducto(producto);
                    if (pedido.getFechaPedido() == null) {
                        pedido.setFechaPedido(LocalDateTime.now());
                    }
                    if (pedido.getEstado() == null) {
                        pedido.setEstado(EstadoPedido.PENDIENTE);
                    }
                    if (pedido.getTotal() == null) {
                        pedido.setTotal(producto.getPrecio());
                    }
                    if (pedido.getMetodoPago() == null || pedido.getMetodoPago().isBlank()) {
                        pedido.setMetodoPago("EFECTIVO");
                    }

                    descontarStock(producto);
                    return pedidoRepository.save(pedido);
                }));
    }

    @Transactional
    public Optional<Pedido> actualizar(Long id, Pedido pedidoActualizado) {
        return pedidoRepository.findById(id).map(pedido -> {
            EstadoPedido estadoAnterior = pedido.getEstado();

            if (pedidoActualizado.getEstado() != null) {
                pedido.setEstado(pedidoActualizado.getEstado());
            }
            if (pedidoActualizado.getMetodoPago() != null) {
                pedido.setMetodoPago(pedidoActualizado.getMetodoPago());
            }
            if (pedidoActualizado.getRepartidor() != null) {
                pedido.setRepartidor(pedidoActualizado.getRepartidor());
            }
            if (pedidoActualizado.getTotal() != null) {
                pedido.setTotal(pedidoActualizado.getTotal());
            }

            if (pedido.getEstado() == EstadoPedido.ENTREGADO) {
                pedido.setPagoRegistrado(true);
            } else if (pedidoActualizado.isPagoRegistrado()) {
                pedido.setPagoRegistrado(true);
            }

            if (estadoAnterior != EstadoPedido.CANCELADO
                    && pedido.getEstado() == EstadoPedido.CANCELADO) {
                devolverStock(pedido.getProducto());
            }

            return pedidoRepository.save(pedido);
        });
    }

    @Transactional
    public boolean eliminarPorId(Long id) {
        return pedidoRepository.findById(id).map(pedido -> {
            if (pedido.getEstado() != EstadoPedido.CANCELADO) {
                devolverStock(pedido.getProducto());
            }
            pedidoRepository.delete(pedido);
            return true;
        }).orElse(false);
    }

    private void descontarStock(Producto producto) {
        producto.setStock(producto.getStock() - 1);
        productoRepository.save(producto);
    }

    private void devolverStock(Producto producto) {
        producto.setStock(producto.getStock() + 1);
        productoRepository.save(producto);
    }
}
