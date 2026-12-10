package com.rumocerto.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rumocerto.model.Curso;

public interface CursoRepository
        extends JpaRepository<Curso, Long> {

}