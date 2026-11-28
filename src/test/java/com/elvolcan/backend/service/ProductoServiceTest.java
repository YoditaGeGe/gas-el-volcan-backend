package com.elvolcan.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.elvolcan.backend.entity.Producto;
import com.elvolcan.backend.repository.PedidoRepository;
import com.elvolcan.backend.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void delegaLasConsultasYElGuardado() {
        Producto producto = producto(1L);
        when(productoRepository.findAll()).thenReturn(List.of(producto));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        when(productoRepository.save(producto)).thenReturn(producto);

        assertSame(producto, productoService.obtenerTodos().get(0));
        assertSame(producto, productoService.buscarPorId(1L).orElseThrow());
        assertSame(producto, productoService.guardar(producto));
    }

    @Test
    void actualizaLosCamposYConservaImagenYTipoOpcionales() {
        Producto actual = producto(1L);
        actual.setImagen("/img/actual.png");
        actual.setTipoUso("Casa");
        Producto cambios = producto(null);
        cambios.setNombre("Cilindro actualizado");
        cambios.setImagen(null);
        cambios.setTipoUso(null);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(actual));
        when(productoRepository.save(actual)).thenReturn(actual);

        Producto resultado = productoService.actualizar(1L, cambios).orElseThrow();

        assertSame(actual, resultado);
        assertEquals("Cilindro actualizado", actual.getNombre());
        assertEquals("/img/actual.png", actual.getImagen());
        assertEquals("Casa", actual.getTipoUso());
        verify(productoRepository).save(actual);
    }

    @Test
    void actualizarProductoInexistenteDevuelveVacio() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertTrue(productoService.actualizar(99L, producto(null)).isEmpty());
    }

    @Test
    void eliminarProductoSinPedidosLoElimina() {
        when(productoRepository.existsById(1L)).thenReturn(true);
        when(pedidoRepository.existsByProducto_Id(1L)).thenReturn(false);

        assertTrue(productoService.eliminarPorId(1L));
        verify(productoRepository).deleteById(1L);
    }

    @Test
    void noEliminaProductoConPedidosNiProductoInexistente() {
        when(productoRepository.existsById(1L)).thenReturn(true);
        when(pedidoRepository.existsByProducto_Id(1L)).thenReturn(true);
        when(productoRepository.existsById(99L)).thenReturn(false);

        assertThrows(IllegalStateException.class, () -> productoService.eliminarPorId(1L));
        assertFalse(productoService.eliminarPorId(99L));
    }

    private Producto producto(Long id) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre("Cilindro 11 kg");
        producto.setTipoKg(11);
        producto.setDescripcion("Cilindro de prueba");
        producto.setPrecio(new BigDecimal("12000.00"));
        producto.setStock(5);
        producto.setImagen("/img/gas11kg.png");
        producto.setTipoUso("Casa");
        return producto;
    }
}
