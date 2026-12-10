package com.rumocerto.service;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.rumocerto.model.Usuario;
import com.rumocerto.repository.UsuarioRepository;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final String emailAdministrador;

    public UsuarioDetailsService(
            UsuarioRepository usuarioRepository,
            @Value("${rumocerto.admin.email:}") String emailAdministrador) {

        this.usuarioRepository = usuarioRepository;
        this.emailAdministrador = emailAdministrador.trim();
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        String emailNormalizado = email == null
                ? ""
                : email.trim().toLowerCase(Locale.ROOT);

        Usuario usuario = usuarioRepository.findByEmail(emailNormalizado)
                .orElseThrow(() ->
                    new UsernameNotFoundException("E-mail ou senha inválidos.")
                );

        boolean administrador = !emailAdministrador.isEmpty()
                && emailAdministrador.equalsIgnoreCase(usuario.getEmail());

        return User.builder()
                .username(usuario.getEmail())
                .password(usuario.getSenha())
                .roles(administrador ? "ADMIN" : "USER")
                .build();
    }
}