package com.elvolcan.backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.elvolcan.backend.entity.Cliente;
import com.elvolcan.backend.repository.ClienteRepository;
import com.elvolcan.backend.repository.PedidoRepository;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    void delegaConsultasYGuardaClaveCifrada() {
        Cliente cliente = cliente(1L, "clave-plana");
        when(clienteRepository.findAll()).thenReturn(List.of(cliente));
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(clienteRepository.findByEmail("qa@example.com")).thenReturn(Optional.of(cliente));
        when(passwordEncoder.encode("clave-plana")).thenReturn("$2b$hash");
        when(clienteRepository.save(cliente)).thenReturn(cliente);

        assertSame(cliente, clienteService.obtenerTodos().get(0));
        assertSame(cliente, clienteService.buscarPorId(1L).orElseThrow());
        assertSame(cliente, clienteService.buscarPorEmail("qa@example.com").orElseThrow());
        assertSame(cliente, clienteService.guardar(cliente));
        assertEquals("$2b$hash", cliente.getClave());
    }

    @Test
    void actualizarConservaClaveSiNoSeProporcionaUnaNueva() {
        Cliente actual = cliente(1L, "$2b$existente");
        Cliente cambios = cliente(null, null);
        cambios.setNombre("Nombre modificado");
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(actual));
        when(clienteRepository.save(actual)).thenReturn(actual);

        Cliente resultado = clienteService.actualizar(1L, cambios).orElseThrow();

        assertSame(actual, resultado);
        assertEquals("Nombre modificado", actual.getNombre());
        assertEquals("$2b$existente", actual.getClave());
        verify(passwordEncoder, never()).encode(null);
    }

    @Test
    void actualizarCifraUnaClaveNueva() {
        Cliente actual = cliente(1L, "$2b$anterior");
        Cliente cambios = cliente(null, "nueva-clave");
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(actual));
        when(passwordEncoder.encode("nueva-clave")).thenReturn("$2b$nueva");
        when(clienteRepository.save(actual)).thenReturn(actual);

        clienteService.actualizar(1L, cambios);

        assertEquals("$2b$nueva", actual.getClave());
    }

    @Test
    void cifrarClavesEnTextoSoloCifraClavesSinCifrar() {
        Cliente texto = cliente(1L, "clave-plana");
        Cliente cifrada = cliente(2L, "$2b$ya-cifrada");
        Cliente vacia = cliente(3L, " ");
        Cliente sinClave = cliente(4L, null);
        when(clienteRepository.findAll()).thenReturn(List.of(texto, cifrada, vacia, sinClave));
        when(passwordEncoder.encode("clave-plana")).thenReturn("$2b$cifrada");
        when(clienteRepository.save(texto)).thenReturn(texto);

        clienteService.cifrarClavesEnTexto();

        assertEquals("$2b$cifrada", texto.getClave());
        verify(clienteRepository).save(texto);
        verify(clienteRepository, never()).save(cifrada);
        verify(clienteRepository, never()).save(vacia);
        verify(clienteRepository, never()).save(sinClave);
    }

    @Test
    void eliminaSoloClientesSinPedidos() {
        when(clienteRepository.existsById(1L)).thenReturn(true);
        when(pedidoRepository.existsByCliente_Id(1L)).thenReturn(false);
        when(clienteRepository.existsById(2L)).thenReturn(true);
        when(pedidoRepository.existsByCliente_Id(2L)).thenReturn(true);
        when(clienteRepository.existsById(99L)).thenReturn(false);

        assertTrue(clienteService.eliminarPorId(1L));
        assertThrows(IllegalStateException.class, () -> clienteService.eliminarPorId(2L));
        assertFalse(clienteService.eliminarPorId(99L));
        verify(clienteRepository).deleteById(1L);
        verify(clienteRepository, never()).deleteById(2L);
    }

    private Cliente cliente(Long id, String clave) {
        Cliente cliente = new Cliente();
        cliente.setId(id);
        cliente.setNombre("Cliente QA");
        cliente.setDireccion("Av. Prueba 123");
        cliente.setTelefono("912345678");
        cliente.setEmail("qa@example.com");
        cliente.setClave(clave);
        return cliente;
    }
}
