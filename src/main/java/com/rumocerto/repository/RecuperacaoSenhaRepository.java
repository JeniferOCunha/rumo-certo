package com.rumocerto.repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import com.rumocerto.model.RecuperacaoSenha;

public interface RecuperacaoSenhaRepository
        extends JpaRepository<RecuperacaoSenha, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RecuperacaoSenha> findByTokenHash(String tokenHash);
}