package com.rumocerto.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.rumocerto.model.Vaga;
import com.rumocerto.repository.VagaRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/vagas")
public class VagaController {

    private final VagaRepository repository;

    public VagaController(VagaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Vaga> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Vaga> buscar(@PathVariable("id") Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Vaga> cadastrar(@Valid @RequestBody Vaga vaga) {
        vaga.setId(null);
        Vaga salva = repository.save(vaga);
        return ResponseEntity.status(HttpStatus.CREATED).body(salva);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Vaga> atualizar(
            @PathVariable("id") Long id,
            @Valid @RequestBody Vaga dados) {
        return repository.findById(id)
                .map(vaga -> {
                    vaga.setTitulo(dados.getTitulo());
                    vaga.setEmpresa(dados.getEmpresa());
                    vaga.setArea(dados.getArea());
                    vaga.setLocalidade(dados.getLocalidade());
                    vaga.setModalidade(dados.getModalidade());
                    vaga.setRequisitos(dados.getRequisitos());
                    vaga.setLink(dados.getLink());

                    return ResponseEntity.ok(repository.save(vaga));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable("id") Long id) {
        return repository.findById(id)
                .map(vaga -> {
                    repository.delete(vaga);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}