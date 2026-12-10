package com.rumocerto.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/",
                    "/login",
                    "/cadastro",
                    "/esqueci-senha",
                    "/redefinir-senha",
                    "/error",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/favicon.ico"
                ).permitAll()

                .requestMatchers("/perfis", "/perfis/**").denyAll()

                .requestMatchers(HttpMethod.POST,
                    "/cursos", "/cursos/**", "/vagas", "/vagas/**"
                ).hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,
                    "/cursos", "/cursos/**", "/vagas", "/vagas/**"
                ).hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE,
                    "/cursos", "/cursos/**", "/vagas", "/vagas/**"
                ).hasRole("ADMIN")
                .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .successHandler((request, response, authentication) -> {
                    boolean administrador = authentication.getAuthorities().stream()
                            .anyMatch(permissao -> "ROLE_ADMIN".equals(permissao.getAuthority()));

                    String destino = administrador ? "/admin" : "/jornada";
                    response.sendRedirect(request.getContextPath() + destino);
                })
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}