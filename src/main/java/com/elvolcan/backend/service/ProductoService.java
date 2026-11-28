package com.elvolcan.backend.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.elvolcan.backend.entity.Producto;
import com.elvolcan.backend.repository.PedidoRepository;
import com.elvolcan.backend.repository.ProductoRepository;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final PedidoRepository pedidoRepository;

    public ProductoService(ProductoRepository productoRepository, PedidoRepository pedidoRepository) {
        this.productoRepository = productoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    public List<Producto> obtenerTodos() {
        return productoRepository.findAll();
    }

    public Optional<Producto> buscarPorId(Long id) {
        return productoRepository.findById(id);
    }

    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    public Optional<Producto> actualizar(Long id, Producto productoActualizado) {
        return productoRepository.findById(id).map(producto -> {
            producto.setNombre(productoActualizado.getNombre());
            producto.setTipoKg(productoActualizado.getTipoKg());
            producto.setDescripcion(productoActualizado.getDescripcion());
            producto.setPrecio(productoActualizado.getPrecio());
            producto.setStock(productoActualizado.getStock());
            if (productoActualizado.getImagen() != null) {
                producto.setImagen(productoActualizado.getImagen());
            }
            if (productoActualizado.getTipoUso() != null) {
                producto.setTipoUso(productoActualizado.getTipoUso());
            }
            return productoRepository.save(producto);
        });
    }

    public boolean eliminarPorId(Long id) {
        if (!productoRepository.existsById(id)) {
            return false;
        }
        if (pedidoRepository.existsByProducto_Id(id)) {
            throw new IllegalStateException("El producto tiene pedidos");
        }
        productoRepository.deleteById(id);
        return true;
    }
}
