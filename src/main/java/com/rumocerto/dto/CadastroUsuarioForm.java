package com.rumocerto.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CadastroUsuarioForm {

    @NotBlank(message = "Informe seu nome.")
    @Size(max = 80, message = "Use até 80 caracteres.")
    private String nome;

    @NotBlank(message = "Informe seu e-mail.")
    @Email(message = "Informe um e-mail válido.")
    @Size(max = 254, message = "E-mail muito longo.")
    private String email;

    @NotBlank(message = "Informe uma senha.")
    @Size(
        min = 12,
        max = 64,
        message = "Use uma senha de 12 a 64 caracteres."
    )
    private String senha;

    @NotBlank(message = "Confirme sua senha.")
    @Size(max = 64, message = "Use até 64 caracteres.")
    private String confirmarSenha;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getConfirmarSenha() {
        return confirmarSenha;
    }

    public void setConfirmarSenha(String confirmarSenha) {
        this.confirmarSenha = confirmarSenha;
    }
}