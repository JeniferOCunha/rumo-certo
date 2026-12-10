package com.rumocerto.controller;

import java.security.Principal;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import com.rumocerto.dto.PerfilProfissionalForm;
import com.rumocerto.model.PerfilProfissional;
import com.rumocerto.model.Usuario;
import com.rumocerto.repository.PerfilProfissionalRepository;
import com.rumocerto.repository.UsuarioRepository;
import com.rumocerto.service.PlanoCarreiraService;

@Controller
public class HomeController {

    private final UsuarioRepository usuarioRepository;
    private final PerfilProfissionalRepository perfilRepository;
    private final PlanoCarreiraService planoCarreiraService;

    public HomeController(
            UsuarioRepository usuarioRepository,
            PerfilProfissionalRepository perfilRepository,
            PlanoCarreiraService planoCarreiraService) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.planoCarreiraService = planoCarreiraService;
    }

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @GetMapping("/esqueci-senha")
    public String esqueciSenha() {
        return "esqueci-senha";
    }

    @GetMapping("/jornada")
    public String jornada(Principal principal, Model model) {
        Usuario usuario = buscarUsuario(principal);
        PerfilProfissionalForm formulario = new PerfilProfissionalForm();
        formulario.setNome(usuario.getNome());

        perfilRepository.findByUsuario_Id(usuario.getId())
            .ifPresent(perfil -> {
                formulario.setNome(perfil.getNome());
                formulario.setProfissaoAtual(perfil.getProfissaoAtual());
                formulario.setCarreiraDesejada(perfil.getCarreiraDesejada());
                formulario.setHabilidades(perfil.getHabilidades());
                formulario.setCursosConcluidos(perfil.getCursosConcluidos());
                formulario.setHorasSemanais(perfil.getHorasDisponiveisPorSemana());
                formulario.setOrcamento(perfil.getOrcamentoDisponivel());
                formulario.setSalarioAtual(perfil.getSalarioAtual());
                formulario.setComunicacao(perfil.getComunicacao());
                formulario.setOrganizacao(perfil.getOrganizacao());
                formulario.setTrabalhoEmEquipe(perfil.getTrabalhoEmEquipe());
                formulario.setResolucaoDeProblemas(perfil.getResolucaoDeProblemas());
                formulario.setAdaptacao(perfil.getAdaptacao());
            });

        model.addAttribute("perfilForm", formulario);
        return "jornada";
    }

    @PostMapping("/jornada")
    public String salvarJornada(
            @Valid @ModelAttribute("perfilForm") PerfilProfissionalForm formulario,
            BindingResult resultado,
            Principal principal) {
        Usuario usuario = buscarUsuario(principal);

        if (resultado.hasErrors()) {
            return "jornada";
        }

        PerfilProfissional perfil = perfilRepository.findByUsuario_Id(usuario.getId())
            .orElseGet(PerfilProfissional::new);

        perfil.setUsuario(usuario);
        perfil.setEmail(usuario.getEmail());
        perfil.setNome(formulario.getNome().trim());
        perfil.setProfissaoAtual(formulario.getProfissaoAtual().trim());
        perfil.setCarreiraDesejada(formulario.getCarreiraDesejada().trim());
        perfil.setHabilidades(
            formulario.getHabilidades() == null
                ? ""
                : formulario.getHabilidades().trim()
        );

        String cursosConcluidos = formulario.getCursosConcluidos();
        perfil.setCursosConcluidos(cursosConcluidos == null ? "" : cursosConcluidos.strip());

        perfil.setHorasDisponiveisPorSemana(formulario.getHorasSemanais());
        perfil.setOrcamentoDisponivel(formulario.getOrcamento());
        perfil.setSalarioAtual(formulario.getSalarioAtual());
        perfil.setComunicacao(formulario.getComunicacao());
        perfil.setOrganizacao(formulario.getOrganizacao());
        perfil.setTrabalhoEmEquipe(formulario.getTrabalhoEmEquipe());
        perfil.setResolucaoDeProblemas(formulario.getResolucaoDeProblemas());
        perfil.setAdaptacao(formulario.getAdaptacao());

        perfilRepository.saveAndFlush(perfil);
        return "redirect:/meu-plano";
    }

    @GetMapping("/meu-plano")
    public String meuPlano(Principal principal, Model model) {
        Usuario usuario = buscarUsuario(principal);
        var perfil = perfilRepository.findByUsuario_Id(usuario.getId());

        if (perfil.isEmpty()) {
            return "redirect:/jornada";
        }

        PerfilProfissional perfilSalvo = perfil.get();
        model.addAttribute("perfil", perfilSalvo);
        model.addAttribute("plano", planoCarreiraService.gerar(perfilSalvo));
        return "meu-plano";
    }

    private Usuario buscarUsuario(Principal principal) {
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        return usuarioRepository.findByEmail(principal.getName())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Entre novamente na sua conta."
            ));
    }
}