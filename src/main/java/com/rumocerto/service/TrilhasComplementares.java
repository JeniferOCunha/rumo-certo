package com.rumocerto.service;

import java.util.List;

import com.rumocerto.dto.EtapaTrilha;

public class TrilhasComplementares {

    public static List<EtapaTrilha> gerar(String area) {

        return switch (area) {
            case "Análise de dados" -> dados();
            case "Área administrativa" -> administrativo();
            default -> List.of();
        };
    }

    private static List<EtapaTrilha> dados() {

        return List.of(
            new EtapaTrilha(
                1,
                "Excel",
                "Tabelas, fórmulas, filtros e gráficos.",
                "Organize uma planilha de vendas e calcule "
                    + "o total vendido por produto.",
                "Curso Excel na Prática — Fundação Bradesco",
                "https://www.ev.org.br/cursos/excel-na-pratica"
            ),
            new EtapaTrilha(
                2,
                "Estatística básica",
                "Média, mediana e interpretação de resultados.",
                "Calcule a média e a mediana de dez valores. "
                    + "Explique a diferença entre os resultados.",
                "Curso de Estatística — Escola Virtual de Governo",
                "https://www.escolavirtual.gov.br/curso/96"
            ),
            new EtapaTrilha(
                3,
                "SQL",
                "Consultas, filtros, agrupamentos e somas.",
                "Crie uma tabela de vendas e consulte "
                    + "o total vendido por produto.",
                "Tutorial MySQL — em inglês",
                "https://dev.mysql.com/doc/refman/8.0/en/tutorial.html"
            ),
            new EtapaTrilha(
                4,
                "Power BI",
                "Importação de dados e criação de relatórios.",
                "Use sua planilha para montar um painel "
                    + "com total de vendas e produtos mais vendidos.",
                "Treinamento Power BI — Microsoft Learn",
                "https://learn.microsoft.com/pt-br/training/powerplatform/power-bi"
            ),
            new EtapaTrilha(
                5,
                "Comunicação",
                "Apresentação clara de resultados.",
                "Escreva três conclusões do painel "
                    + "e uma sugestão de ação para cada uma.",
                "Relatórios eficazes — Microsoft Learn",
                "https://learn.microsoft.com/pt-br/training/paths/power-bi-effective/"
            )
        );
    }

    private static List<EtapaTrilha> administrativo() {

        return List.of(
            new EtapaTrilha(
                1,
                "Organização",
                "Prioridades, prazos e planejamento.",
                "Organize cinco tarefas com prazo, "
                    + "prioridade e responsável.",
                "Gestão do Tempo e Produtividade — EV.G",
                "https://www.escolavirtual.gov.br/curso/468"
            ),
            new EtapaTrilha(
                2,
                "Excel",
                "Planilhas, filtros e fórmulas básicas.",
                "Crie um controle de despesas "
                    + "com categoria, valor e total mensal.",
                "Curso Excel na Prática — Fundação Bradesco",
                "https://www.ev.org.br/cursos/excel-na-pratica"
            ),
            new EtapaTrilha(
                3,
                "Comunicação",
                "Mensagens claras e informações completas.",
                "Escreva um e-mail solicitando um documento, "
                    + "com motivo, prazo e orientação de envio.",
                "Buscar cursos de comunicação — EV.G",
                "https://www.escolavirtual.gov.br/catalogo?query=comunicacao"
            ),
            new EtapaTrilha(
                4,
                "Rotinas administrativas",
                "Controle de solicitações e documentos.",
                "Monte um controle com número da solicitação, "
                    + "responsável, prazo e situação.",
                "Buscar cursos de gestão documental — EV.G",
                "https://www.escolavirtual.gov.br/catalogo?query=gestao%20documental"
            )
        );
    }
}
