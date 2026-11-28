package com.elvolcan.backend.service;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.elvolcan.backend.entity.Cliente;
import com.elvolcan.backend.repository.ClienteRepository;
import com.elvolcan.backend.repository.PedidoRepository;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;
    private final PasswordEncoder passwordEncoder;

    public ClienteService(
            ClienteRepository clienteRepository,
            PedidoRepository pedidoRepository,
            PasswordEncoder passwordEncoder) {
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Cliente> obtenerTodos() {
        return clienteRepository.findAll();
    }

    public Optional<Cliente> buscarPorId(Long id) {
        return clienteRepository.findById(id);
    }

    public Optional<Cliente> buscarPorEmail(String email) {
        return clienteRepository.findByEmail(email);
    }

    public Cliente guardar(Cliente cliente) {
        aplicarClave(cliente, cliente.getClave());
        return clienteRepository.save(cliente);
    }

    public Optional<Cliente> actualizar(Long id, Cliente clienteActualizado) {
        return clienteRepository.findById(id).map(cliente -> {
            cliente.setNombre(clienteActualizado.getNombre());
            cliente.setDireccion(clienteActualizado.getDireccion());
            cliente.setTelefono(clienteActualizado.getTelefono());
            cliente.setEmail(clienteActualizado.getEmail());
            if (clienteActualizado.getClave() != null && !clienteActualizado.getClave().isBlank()) {
                cliente.setClave(passwordEncoder.encode(clienteActualizado.getClave()));
            }
            return clienteRepository.save(cliente);
        });
    }

    public boolean eliminarPorId(Long id) {
        if (!clienteRepository.existsById(id)) {
            return false;
        }
        if (pedidoRepository.existsByCliente_Id(id)) {
            throw new IllegalStateException("El cliente tiene pedidos");
        }
        clienteRepository.deleteById(id);
        return true;
    }

    @Transactional
    public void cifrarClavesEnTexto() {
        for (Cliente cliente : clienteRepository.findAll()) {
            String clave = cliente.getClave();
            if (clave == null || clave.isBlank() || clave.startsWith("$2")) {
                continue;
            }
            cliente.setClave(passwordEncoder.encode(clave));
            clienteRepository.save(cliente);
        }
    }

    private void aplicarClave(Cliente cliente, String clave) {
        if (clave == null || clave.isBlank()) {
            cliente.setClave(null);
            return;
        }
        if (clave.startsWith("$2")) {
            cliente.setClave(clave);
            return;
        }
        cliente.setClave(passwordEncoder.encode(clave));
    }
}
