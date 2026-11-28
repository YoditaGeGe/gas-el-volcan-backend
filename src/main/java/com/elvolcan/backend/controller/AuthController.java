package com.elvolcan.backend.controller;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.elvolcan.backend.config.SecurityProperties;
import com.elvolcan.backend.dto.LoginRequest;
import com.elvolcan.backend.dto.LoginResponse;
import com.elvolcan.backend.dto.RefreshRequest;
import com.elvolcan.backend.entity.Cliente;
import com.elvolcan.backend.entity.TokenRenovacion;
import com.elvolcan.backend.repository.ClienteRepository;
import com.elvolcan.backend.security.JwtService;
import com.elvolcan.backend.service.TokenRenovacionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Login. Este no pide token.")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final SecurityProperties securityProperties;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenRenovacionService tokenRenovacionService;

    public AuthController(
            AuthenticationManager authenticationManager,
            JwtService jwtService,
            SecurityProperties securityProperties,
            ClienteRepository clienteRepository,
            PasswordEncoder passwordEncoder,
            TokenRenovacionService tokenRenovacionService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.securityProperties = securityProperties;
        this.clienteRepository = clienteRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenRenovacionService = tokenRenovacionService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion", description = "Admin con usuario admin, o un cliente con su correo. Devuelve un JWT con rol.", security = {})
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        if (loginRequest.username() == null || loginRequest.password() == null) {
            return ResponseEntity.status(401).body("Credenciales invalidas");
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.username(), loginRequest.password()));
            return ResponseEntity.ok(tokenDe(authentication.getName(), "ADMIN"));
        } catch (BadCredentialsException ex) {
            return loginCliente(loginRequest);
        }
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renovar el token", description = "Recibe el refreshToken del login. Lo invalida y devuelve un JWT nuevo y otro refreshToken.", security = {})
    public ResponseEntity<?> refresh(@RequestBody RefreshRequest request) {
        if (request == null || request.refreshToken() == null) {
            return ResponseEntity.status(401).body("Token ausente");
        }
        Optional<TokenRenovacion> usado = tokenRenovacionService.consumir(request.refreshToken());
        if (usado.isEmpty()) {
            return ResponseEntity.status(401).body("Token invalido");
        }
        TokenRenovacion anterior = usado.get();
        return ResponseEntity.ok(tokenDe(anterior.getUsuario(), anterior.getRol()));
    }

    @PostMapping("/logout")
    @Operation(summary = "Cerrar sesion", description = "Invalida el refreshToken. El JWT de acceso deja de renovarse.", security = {})
    public ResponseEntity<Void> logout(@RequestBody RefreshRequest request) {
        if (request != null) {
            tokenRenovacionService.revocar(request.refreshToken());
        }
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<?> loginCliente(LoginRequest loginRequest) {
        Cliente cliente = clienteRepository.findByEmail(loginRequest.username()).orElse(null);
        if (cliente == null || cliente.getClave() == null
                || !passwordEncoder.matches(loginRequest.password(), cliente.getClave())) {
            return ResponseEntity.status(401).body("Credenciales invalidas");
        }
        return ResponseEntity.ok(tokenDe(cliente.getEmail(), "CLIENTE"));
    }

    private LoginResponse tokenDe(String usuario, String rol) {
        return new LoginResponse(
                jwtService.generateToken(usuario, rol),
                "Bearer",
                securityProperties.getJwt().getExpirationMs(),
                tokenRenovacionService.emitir(usuario, rol));
    }
}
