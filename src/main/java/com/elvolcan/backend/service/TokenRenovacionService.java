package com.elvolcan.backend.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.elvolcan.backend.config.SecurityProperties;
import com.elvolcan.backend.entity.TokenRenovacion;
import com.elvolcan.backend.repository.TokenRenovacionRepository;

@Service
public class TokenRenovacionService {

    private final TokenRenovacionRepository tokenRenovacionRepository;
    private final long vigenciaMs;
    private final SecureRandom random = new SecureRandom();

    public TokenRenovacionService(
            TokenRenovacionRepository tokenRenovacionRepository,
            SecurityProperties securityProperties) {
        this.tokenRenovacionRepository = tokenRenovacionRepository;
        this.vigenciaMs = securityProperties.getJwt().getRefreshExpirationMs();
    }

    public String emitir(String usuario, String rol) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        TokenRenovacion guardado = new TokenRenovacion();
        guardado.setUsuario(usuario);
        guardado.setRol(rol);
        guardado.setTokenHash(hash(token));
        guardado.setExpira(LocalDateTime.now().plusSeconds(Math.max(vigenciaMs, 1000L) / 1000L));
        tokenRenovacionRepository.save(guardado);
        return token;
    }

    @Transactional
    public Optional<TokenRenovacion> consumir(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        TokenRenovacion guardado = tokenRenovacionRepository.findByTokenHash(hash(token)).orElse(null);
        if (guardado == null) {
            return Optional.empty();
        }
        tokenRenovacionRepository.delete(guardado);
        if (guardado.getExpira().isBefore(LocalDateTime.now())) {
            return Optional.empty();
        }
        return Optional.of(guardado);
    }

    @Transactional
    public void revocar(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        tokenRenovacionRepository.findByTokenHash(hash(token)).ifPresent(tokenRenovacionRepository::delete);
    }

    private String hash(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte valor : digest) {
                hex.append(String.format("%02x", valor));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible", ex);
        }
    }
}
