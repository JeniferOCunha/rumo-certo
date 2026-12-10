package com.rumocerto.controller;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import jakarta.validation.Valid;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.rumocerto.dto.CadastroUsuarioForm;
import com.rumocerto.model.Usuario;
import com.rumocerto.repository.UsuarioRepository;

@Controller
public class AutenticacaoController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AutenticacaoController(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/cadastro")
    public String cadastro(Model model) {
        model.addAttribute("cadastro", new CadastroUsuarioForm());
        return "cadastro";
    }

    @PostMapping("/cadastro")
    public String cadastrar(
            @Valid @ModelAttribute("cadastro") CadastroUsuarioForm form,
            BindingResult resultado) {

        if (form.getSenha() != null
                && form.getSenha().getBytes(StandardCharsets.UTF_8).length > 72) {

            resultado.rejectValue(
                "senha",
                "senha.limite",
                "A senha excede o limite. Use menos caracteres especiais."
            );
        }
        if (form.getSenha() != null
                && !form.getSenha().equals(form.getConfirmarSenha())) {

            resultado.rejectValue(
                "confirmarSenha",
                "senha.diferente",
                "As senhas não coincidem."
            );
        }

        // Limpa a confirmação antes de devolver o formulário.
        form.setConfirmarSenha(null);
        if (resultado.hasErrors()) {
            form.setSenha(null);
            return "cadastro";
        }

        String email = form.getEmail()
            .trim()
            .toLowerCase(Locale.ROOT);

        if (usuarioRepository.existsByEmail(email)) {
            resultado.rejectValue(
                "email",
                "email.indisponivel",
                "Não foi possível usar este e-mail. Tente entrar na sua conta."
            );

            form.setSenha(null);
            return "cadastro";
        }

        Usuario usuario = new Usuario();
        usuario.setNome(form.getNome().trim());
        usuario.setEmail(email);
        usuario.setSenha(passwordEncoder.encode(form.getSenha()));

        try {
            usuarioRepository.saveAndFlush(usuario);
        } catch (DataIntegrityViolationException erro) {
            resultado.reject(
                "cadastro.erro",
                "Não foi possível concluir o cadastro. Confira os dados."
            );

            form.setSenha(null);
            return "cadastro";
        }

        return "redirect:/login?cadastrado";
    }
}