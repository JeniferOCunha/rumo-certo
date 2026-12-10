package com.rumocerto.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.rumocerto.model.PerfilProfissional;
import com.rumocerto.repository.PerfilProfissionalRepository;

@RestController
@RequestMapping("/perfis")
public class PerfilProfissionalController {

    private final PerfilProfissionalRepository repository;

    public PerfilProfissionalController(
            PerfilProfissionalRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<PerfilProfissional> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PerfilProfissional> buscar(
            @PathVariable("id") Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<PerfilProfissional> cadastrar(
            @RequestBody PerfilProfissional perfil) {

        perfil.setId(null);
        PerfilProfissional salvo = repository.save(perfil);

        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PerfilProfissional> atualizar(
            @PathVariable("id") Long id,
            @RequestBody PerfilProfissional dados) {

        return repository.findById(id)
                .map(perfil -> {
                    perfil.setNome(dados.getNome());
                    perfil.setEmail(dados.getEmail());
                    perfil.setIdade(dados.getIdade());
                    perfil.setProfissaoAtual(dados.getProfissaoAtual());
                    perfil.setCarreiraDesejada(dados.getCarreiraDesejada());
                    perfil.setHabilidades(dados.getHabilidades());
                    perfil.setHorasDisponiveisPorSemana(
                            dados.getHorasDisponiveisPorSemana());
                    perfil.setOrcamentoDisponivel(
                            dados.getOrcamentoDisponivel());

                    return ResponseEntity.ok(repository.save(perfil));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable("id") Long id) {

        return repository.findById(id)
                .map(perfil -> {
                    repository.delete(perfil);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}