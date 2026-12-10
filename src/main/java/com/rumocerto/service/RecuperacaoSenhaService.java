package com.rumocerto.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rumocerto.model.RecuperacaoSenha;
import com.rumocerto.model.Usuario;
import com.rumocerto.repository.RecuperacaoSenhaRepository;
import com.rumocerto.repository.UsuarioRepository;

@Service
public class RecuperacaoSenhaService {

    private final UsuarioRepository usuarioRepository;
    private final RecuperacaoSenhaRepository recuperacaoRepository;
    private final JavaMailSender mailSender;
    private final PasswordEncoder passwordEncoder;

    private final SecureRandom gerador = new SecureRandom();

    @Value("${spring.mail.username}")
    private String emailRemetente;

    @Value("${app.base-url}")
    private String enderecoSite;

    public RecuperacaoSenhaService(
            UsuarioRepository usuarioRepository,
            RecuperacaoSenhaRepository recuperacaoRepository,
            JavaMailSender mailSender,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.recuperacaoRepository = recuperacaoRepository;
        this.mailSender = mailSender;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void solicitarRecuperacao(String email) {

        if (email == null || email.isBlank()) {
            return;
        }

        String emailNormalizado =
            email.trim().toLowerCase(Locale.ROOT);

        usuarioRepository.findByEmail(emailNormalizado)
            .ifPresent(this::criarEEnviarLink);
    }

    private void criarEEnviarLink(Usuario usuario) {

        byte[] bytes = new byte[32];
        gerador.nextBytes(bytes);

        String token = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);

        RecuperacaoSenha recuperacao = new RecuperacaoSenha();

        recuperacao.setUsuario(usuario);
        recuperacao.setTokenHash(calcularHash(token));
        recuperacao.setExpiraEm(
            Instant.now().plus(15, ChronoUnit.MINUTES)
        );
        recuperacao.setUtilizado(false);

        recuperacaoRepository.saveAndFlush(recuperacao);

        String base = enderecoSite.replaceAll("/+$", "");
        String link = base + "/redefinir-senha?token=" + token;

        SimpleMailMessage mensagem = new SimpleMailMessage();

        mensagem.setFrom(emailRemetente);
        mensagem.setTo(usuario.getEmail());
        mensagem.setSubject("Redefinir sua senha | Rumo Certo");

        mensagem.setText(
            "Olá!\n\n"
            + "Recebemos uma solicitação para redefinir sua senha.\n\n"
            + "Abra este link para criar uma nova senha:\n"
            + link
            + "\n\nO link expira em 15 minutos e só pode ser usado uma vez."
            + "\n\nSe você não solicitou a alteração, ignore este e-mail."
            + "\nSua senha continuará a mesma."
            + "\n\nEquipe Rumo Certo"
        );

        mailSender.send(mensagem);
    }

    @Transactional
    public void redefinirSenha(
            String token,
            String senha,
            String confirmarSenha) {

        validarSenha(senha, confirmarSenha);

        if (token == null || !token.matches("[A-Za-z0-9_-]{43}")) {
            throw new IllegalArgumentException(
                "Link inválido ou expirado. Solicite outro."
            );
        }

        RecuperacaoSenha recuperacao =
            recuperacaoRepository.findByTokenHash(calcularHash(token))
                .orElseThrow(() -> new IllegalArgumentException(
                    "Link inválido ou expirado. Solicite outro."
                ));

        if (recuperacao.isUtilizado()
                || !recuperacao.getExpiraEm().isAfter(Instant.now())) {

            throw new IllegalArgumentException(
                "Link inválido ou expirado. Solicite outro."
            );
        }

        Usuario usuario = recuperacao.getUsuario();

        usuario.setSenha(passwordEncoder.encode(senha));
        recuperacao.setUtilizado(true);

        usuarioRepository.save(usuario);
        recuperacaoRepository.save(recuperacao);
    }

    private void validarSenha(
            String senha,
            String confirmarSenha) {

        if (senha == null || senha.isBlank()
                || senha.length() < 12
                || senha.length() > 64) {

            throw new IllegalArgumentException(
                "Use uma senha de 12 a 64 caracteres."
            );
        }

        if (senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(
                "A senha excede o limite. Use menos caracteres especiais."
            );
        }

        if (!senha.equals(confirmarSenha)) {
            throw new IllegalArgumentException(
                "As senhas não coincidem."
            );
        }
    }

    private String calcularHash(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException erro) {
            throw new IllegalStateException(
                "Não foi possível preparar a recuperação.",
                erro
            );
        }
    }
}