package com.rumocerto.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rumocerto.model.Vaga;

public interface VagaRepository
        extends JpaRepository<Vaga, Long> {

}