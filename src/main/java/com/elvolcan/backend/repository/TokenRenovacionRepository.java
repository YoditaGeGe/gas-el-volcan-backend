package com.elvolcan.backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.elvolcan.backend.entity.TokenRenovacion;

public interface TokenRenovacionRepository extends JpaRepository<TokenRenovacion, Long> {

    Optional<TokenRenovacion> findByTokenHash(String tokenHash);
}
