package com.rumocerto.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.rumocerto.service.RecuperacaoSenhaService;

@Controller
public class RecuperacaoSenhaController {

    private static final Logger logger =
        LoggerFactory.getLogger(RecuperacaoSenhaController.class);

    private final RecuperacaoSenhaService recuperacaoService;

    public RecuperacaoSenhaController(
            RecuperacaoSenhaService recuperacaoService) {

        this.recuperacaoService = recuperacaoService;
    }

    @PostMapping("/esqueci-senha")
    public String solicitarRecuperacao(
            @RequestParam(name = "email", defaultValue = "") String email) {

        if (!email.isBlank() && email.length() <= 254) {
            try {
                recuperacaoService.solicitarRecuperacao(email);
            } catch (MailException erro) {
                logger.error(
                    "Falha no envio do e-mail de recuperação. "
                    + "Verifique a configuração de envio."
                );
            }
        }

        return "redirect:/esqueci-senha?enviado";
    }

    @GetMapping("/redefinir-senha")
    public String abrirRedefinicao(
            @RequestParam(name = "token", defaultValue = "") String token,
            Model model) {

        model.addAttribute("token", token);
        return "redefinir-senha";
    }

    @PostMapping("/redefinir-senha")
    public String redefinirSenha(
            @RequestParam(name = "token", defaultValue = "") String token,
            @RequestParam(name = "senha", defaultValue = "") String senha,
            @RequestParam(
                name = "confirmarSenha",
                defaultValue = ""
            ) String confirmarSenha,
            Model model) {

        try {
            recuperacaoService.redefinirSenha(
                token,
                senha,
                confirmarSenha
            );

            return "redirect:/login?senhaAlterada";

        } catch (IllegalArgumentException erro) {
            model.addAttribute("token", token);
            model.addAttribute("erro", erro.getMessage());

            return "redefinir-senha";
        }
    }
}