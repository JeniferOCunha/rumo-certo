package com.rumocerto.model;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "perfis_profissionais")
public class PerfilProfissional {

    public enum NivelSoftSkill {
        PRECISO_DESENVOLVER,
        ESTOU_PRATICANDO,
        TENHO_FACILIDADE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", unique = true)
    private Usuario usuario;

    private String nome;
    private String email;
    private Integer idade;
    private String profissaoAtual;
    private String carreiraDesejada;

    @Column(length = 1500)
    private String habilidades;

    @Column(name = "cursos_concluidos", length = 2000)
    private String cursosConcluidos;

    private Integer horasDisponiveisPorSemana;
    private BigDecimal orcamentoDisponivel;

    @Column(name = "salario_atual", precision = 10, scale = 2)
    private BigDecimal salarioAtual;

    @Enumerated(EnumType.STRING)
    private NivelSoftSkill comunicacao;

    @Enumerated(EnumType.STRING)
    private NivelSoftSkill organizacao;

    @Enumerated(EnumType.STRING)
    private NivelSoftSkill trabalhoEmEquipe;

    @Enumerated(EnumType.STRING)
    private NivelSoftSkill resolucaoDeProblemas;

    @Enumerated(EnumType.STRING)
    private NivelSoftSkill adaptacao;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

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

    public Integer getIdade() {
        return idade;
    }

    public void setIdade(Integer idade) {
        this.idade = idade;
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

    public Integer getHorasDisponiveisPorSemana() {
        return horasDisponiveisPorSemana;
    }

    public void setHorasDisponiveisPorSemana(Integer horasDisponiveisPorSemana) {
        this.horasDisponiveisPorSemana = horasDisponiveisPorSemana;
    }

    public BigDecimal getOrcamentoDisponivel() {
        return orcamentoDisponivel;
    }

    public void setOrcamentoDisponivel(BigDecimal orcamentoDisponivel) {
        this.orcamentoDisponivel = orcamentoDisponivel;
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