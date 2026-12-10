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

import com.rumocerto.model.Curso;
import com.rumocerto.repository.CursoRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/cursos")
public class CursoController {

    private final CursoRepository repository;

    public CursoController(CursoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Curso> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Curso> buscar(@PathVariable("id") Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Curso> cadastrar(@Valid @RequestBody Curso curso) {
        curso.setId(null);
        Curso salvo = repository.save(curso);
        return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Curso> atualizar(
            @PathVariable("id") Long id,
            @Valid @RequestBody Curso dados) {
        return repository.findById(id)
                .map(curso -> {
                    curso.setTitulo(dados.getTitulo());
                    curso.setInstituicao(dados.getInstituicao());
                    curso.setArea(dados.getArea());
                    curso.setCargaHoraria(dados.getCargaHoraria());
                    curso.setValor(dados.getValor());
                    curso.setLink(dados.getLink());

                    return ResponseEntity.ok(repository.save(curso));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable("id") Long id) {
        return repository.findById(id)
                .map(curso -> {
                    repository.delete(curso);
                    return ResponseEntity.noContent().<Void>build();
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}