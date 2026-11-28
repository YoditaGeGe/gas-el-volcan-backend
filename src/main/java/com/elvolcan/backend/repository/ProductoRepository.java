package com.elvolcan.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.elvolcan.backend.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}