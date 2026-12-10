package com.rumocerto.service;

import java.util.List;

public final class FormacoesCarreira {

    private FormacoesCarreira() {
    }

    public static List<Formacao> paraArea(String area) {
        return switch (area) {
            case "Desenvolvimento backend" -> List.of(
                new Formacao(
                    "Curso livre", "Java Básico", "Curso em Vídeo",
                    "Online", "40 horas", "Aulas gratuitas. Certificado pago.",
                    "https://www.cursoemvideo.com/curso/java-basico/"
                ),
                new Formacao(
                    "Graduação tecnológica", "Análise e Desenvolvimento de Sistemas",
                    "Fatec Presidente Prudente", "Presencial", "6 semestres",
                    "Sem mensalidade. Consulte as regras do vestibular.",
                    "https://fatecpp.cps.sp.gov.br/cursos-fatec/analise-e-desenvolvimento-de-sistemas/"
                )
            );

            case "Análise de dados" -> List.of(
                new Formacao(
                    "Curso livre", "Introdução à Análise de Dados com Microsoft Power BI",
                    "Fundação Bradesco · Escola Virtual", "Online", "5 horas",
                    "Gratuito.",
                    "https://www.ev.org.br/cursos/introducao-a-analise-de-dados-microsoft-power-bi"
                ),
                new Formacao(
                    "Graduação tecnológica", "Banco de Dados",
                    "Fatec · Centro Paula Souza", "Presencial", "6 semestres",
                    "Sem mensalidade. Consulte as unidades e o vestibular.",
                    "https://www.cps.sp.gov.br/cursos-fatec/banco-de-dados/"
                )
            );

            case "Área administrativa" -> List.of(
                new Formacao(
                    "Curso livre", "Introdução à Administração",
                    "Fundação Bradesco · Escola Virtual", "Online", "12 horas",
                    "Gratuito.",
                    "https://www.ev.org.br/cursos/introducao-a-administracao"
                ),
                new Formacao(
                    "Graduação tecnológica", "Gestão Empresarial",
                    "Fatec · Centro Paula Souza",
                    "Presencial ou a distância, conforme a oferta",
                    "6 semestres", "Sem mensalidade. Consulte as unidades e o vestibular.",
                    "https://www.cps.sp.gov.br/cursos-fatec/gestao-empresarial/"
                )
            );

            default -> List.of();
        };
    }

    public record Formacao(
        String tipo,
        String nome,
        String instituicao,
        String modalidade,
        String duracao,
        String custo,
        String link
    ) {
    }
}