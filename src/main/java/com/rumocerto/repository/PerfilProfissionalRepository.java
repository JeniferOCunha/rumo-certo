package com.rumocerto.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rumocerto.model.PerfilProfissional;

public interface PerfilProfissionalRepository
        extends JpaRepository<PerfilProfissional, Long> {

    Optional<PerfilProfissional> findByUsuario_Id(Long usuarioId);
}