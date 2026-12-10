package com.rumocerto.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.rumocerto.dto.PerfilProfissionalForm;
import com.rumocerto.model.PerfilProfissional;
import com.rumocerto.model.Usuario;
import com.rumocerto.repository.PerfilProfissionalRepository;
import com.rumocerto.repository.UsuarioRepository;

@RestController
@RequestMapping("/api/rumo-react")
public class RumoReactController {
    private final UsuarioRepository usuarios;
    private final PerfilProfissionalRepository perfis;

    public RumoReactController(UsuarioRepository usuarios, PerfilProfissionalRepository perfis) {
        this.usuarios = usuarios;
        this.perfis = perfis;
    }

    @GetMapping("/sessao")
    public Map<String, Object> sessao(Principal principal, HttpServletRequest request) {
        Usuario usuario = usuario(principal);
        CsrfToken csrf = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        return Map.of("nome", usuario.getNome(), "administrador", request.isUserInRole("ADMIN"),
                "header", csrf.getHeaderName(), "token", csrf.getToken());
    }

    @GetMapping("/perfis")
    public List<PerfilProfissional> listar(Principal principal) {
        return perfis.findByUsuario_Id(usuario(principal).getId()).stream().toList();
    }

    @PostMapping("/perfis")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public PerfilProfissional criar(Principal principal, @Valid @RequestBody PerfilProfissionalForm dados) {
        Usuario usuario = usuario(principal);
        if (perfis.findByUsuario_Id(usuario.getId()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        PerfilProfissional perfil = new PerfilProfissional();
        perfil.setUsuario(usuario);
        perfil.setEmail(usuario.getEmail());
        return salvar(perfil, dados);
    }

    @PutMapping("/perfis/{id}")
    @Transactional
    public PerfilProfissional atualizar(Principal principal, @PathVariable Long id,
            @Valid @RequestBody PerfilProfissionalForm dados) {
        return salvar(perfilDaConta(principal, id), dados);
    }

    @DeleteMapping("/perfis/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void excluir(Principal principal, @PathVariable Long id) {
        perfis.delete(perfilDaConta(principal, id));
    }

    private Usuario usuario(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return usuarios.findByEmail(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private PerfilProfissional perfilDaConta(Principal principal, Long id) {
        return perfis.findByUsuario_Id(usuario(principal).getId())
                .filter(perfil -> id.equals(perfil.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private PerfilProfissional salvar(PerfilProfissional perfil, PerfilProfissionalForm dados) {
        perfil.setNome(dados.getNome().trim());
        perfil.setProfissaoAtual(dados.getProfissaoAtual().trim());
        perfil.setCarreiraDesejada(dados.getCarreiraDesejada().trim());
        perfil.setHabilidades(dados.getHabilidades());
        perfil.setCursosConcluidos(dados.getCursosConcluidos());
        perfil.setHorasDisponiveisPorSemana(dados.getHorasSemanais());
        perfil.setOrcamentoDisponivel(dados.getOrcamento());
        perfil.setSalarioAtual(dados.getSalarioAtual());
        perfil.setComunicacao(dados.getComunicacao());
        perfil.setOrganizacao(dados.getOrganizacao());
        perfil.setTrabalhoEmEquipe(dados.getTrabalhoEmEquipe());
        perfil.setResolucaoDeProblemas(dados.getResolucaoDeProblemas());
        perfil.setAdaptacao(dados.getAdaptacao());
        return perfis.saveAndFlush(perfil);
    }
}
