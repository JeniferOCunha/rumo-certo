package com.rumocerto.controller;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SessaoController {

    @GetMapping("/api/sessao")
    public ResponseEntity<SessaoResponse> consultar(
            Authentication autenticacao, CsrfToken csrfToken) {

        boolean administrador = autenticacao.getAuthorities().stream()
                .anyMatch(autoridade -> "ROLE_ADMIN".equals(autoridade.getAuthority()));

        SessaoResponse sessao = new SessaoResponse(
                administrador,
                csrfToken.getHeaderName(),
                csrfToken.getToken()
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(sessao);
    }

    public record SessaoResponse(
            boolean administrador,
            String cabecalhoCsrf,
            String tokenCsrf
    ) {
    }
}