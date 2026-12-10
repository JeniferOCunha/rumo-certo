package com.rumocerto.dto;

import java.math.BigDecimal;

import com.rumocerto.model.PerfilProfissional.NivelSoftSkill;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PerfilProfissionalForm {

    @NotBlank(message = "Informe seu nome.")
    @Size(max = 80, message = "Use até 80 caracteres.")
    private String nome;

    @NotBlank(message = "Informe sua profissão atual.")
    @Size(max = 100, message = "Use até 100 caracteres.")
    private String profissaoAtual;

    @NotBlank(message = "Informe a carreira desejada.")
    @Size(max = 100, message = "Use até 100 caracteres.")
    private String carreiraDesejada;

    @Size(max = 1500, message = "Use até 1500 caracteres.")
    private String habilidades;

    @Size(max = 2000, message = "Use até 2000 caracteres.")
    private String cursosConcluidos;

    @NotNull(message = "Informe as horas de estudo.")
    @Min(value = 1, message = "Informe pelo menos 1 hora.")
    @Max(value = 168, message = "Informe até 168 horas.")
    private Integer horasSemanais;

    @NotNull(message = "Informe o orçamento mensal.")
    @DecimalMin(value = "0.00", message = "O orçamento não pode ser negativo.")
    @Digits(
        integer = 8,
        fraction = 2,
        message = "Informe um valor com até duas casas decimais."
    )
    private BigDecimal orcamento;

    @DecimalMin(value = "0.00", message = "O salário não pode ser negativo.")
    @Digits(
        integer = 8,
        fraction = 2,
        message = "Informe até 8 dígitos antes da vírgula e até 2 depois."
    )
    private BigDecimal salarioAtual;

    private NivelSoftSkill comunicacao;
    private NivelSoftSkill organizacao;
    private NivelSoftSkill trabalhoEmEquipe;
    private NivelSoftSkill resolucaoDeProblemas;
    private NivelSoftSkill adaptacao;

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getProfissaoAtual() {
        return profissaoAtual;
    }

    public void setProfissaoAtual(String profissaoAtual) {
        this.profissaoAtual = profissaoAtual;
    }

    public String getCarreiraDesejada() {
        return carreiraDesejada;
    }

    public void setCarreiraDesejada(String carreiraDesejada) {
        this.carreiraDesejada = carreiraDesejada;
    }

    public String getCursosConcluidos() {
        return cursosConcluidos;
    }

    public void setCursosConcluidos(String cursosConcluidos) {
        this.cursosConcluidos = cursosConcluidos;
    }

    public String getHabilidades() {
        return habilidades;
    }

    public void setHabilidades(String habilidades) {
        this.habilidades = habilidades;
    }

    public Integer getHorasSemanais() {
        return horasSemanais;
    }

    public void setHorasSemanais(Integer horasSemanais) {
        this.horasSemanais = horasSemanais;
    }

    public BigDecimal getOrcamento() {
        return orcamento;
    }

    public void setOrcamento(BigDecimal orcamento) {
        this.orcamento = orcamento;
    }

    public BigDecimal getSalarioAtual() {
        return salarioAtual;
    }

    public void setSalarioAtual(BigDecimal salarioAtual) {
        this.salarioAtual = salarioAtual;
    }

    public NivelSoftSkill getComunicacao() {
        return comunicacao;
    }

    public void setComunicacao(NivelSoftSkill comunicacao) {
        this.comunicacao = comunicacao;
    }

    public NivelSoftSkill getOrganizacao() {
        return organizacao;
    }

    public void setOrganizacao(NivelSoftSkill organizacao) {
        this.organizacao = organizacao;
    }

    public NivelSoftSkill getTrabalhoEmEquipe() {
        return trabalhoEmEquipe;
    }

    public void setTrabalhoEmEquipe(NivelSoftSkill trabalhoEmEquipe) {
        this.trabalhoEmEquipe = trabalhoEmEquipe;
    }

    public NivelSoftSkill getResolucaoDeProblemas() {
        return resolucaoDeProblemas;
    }

    public void setResolucaoDeProblemas(NivelSoftSkill resolucaoDeProblemas) {
        this.resolucaoDeProblemas = resolucaoDeProblemas;
    }

    public NivelSoftSkill getAdaptacao() {
        return adaptacao;
    }

    public void setAdaptacao(NivelSoftSkill adaptacao) {
        this.adaptacao = adaptacao;
    }
}