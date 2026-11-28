package com.elvolcan.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.elvolcan.backend.entity.EstadoPedido;
import com.elvolcan.backend.entity.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByEstado(EstadoPedido estado);

    List<Pedido> findByRepartidor(String repartidor);

    boolean existsByCliente_Id(Long clienteId);

    boolean existsByProducto_Id(Long productoId);
}
