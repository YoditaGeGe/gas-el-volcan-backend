package com.elvolcan.backend.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.elvolcan.backend.service.ClienteService;

@Component
public class CifradorClaveInicial implements ApplicationRunner {

    private final ClienteService clienteService;

    public CifradorClaveInicial(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @Override
    public void run(ApplicationArguments args) {
        clienteService.cifrarClavesEnTexto();
    }
}
