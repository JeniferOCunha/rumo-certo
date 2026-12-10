package com.rumocerto.service;

import java.util.List;

import com.rumocerto.dto.EtapaTrilha;
import com.rumocerto.service.FormacoesCarreira.Formacao;

final class NovasCarreiras {

    private NovasCarreiras() {
    }

    static Trilha buscar(String carreira) {
        return switch (carreira) {
            case "engenharia de producao", "engenheiro de producao",
                 "engenheira de producao", "engenharia" -> new Trilha(
                "Engenharia de Produção",
                "Monte um mapa de processo com tempo de fila, retrabalho e uma proposta de melhoria.",
                List.of(
                    new EtapaTrilha(1, "Mapeamento de processos",
                        "Fluxo, gargalos e indicadores",
                        "Desenhe o fluxo de um pedido fictício.",
                        "",
                        ""),
                    new EtapaTrilha(2, "Qualidade",
                        "Causas de falhas e priorização",
                        "Monte um Pareto com ocorrências fictícias.",
                        "",
                        ""),
                    new EtapaTrilha(3, "Planejamento da produção",
                        "Capacidade, estoques e programação",
                        "Compare a demanda e a capacidade de uma operação simulada.",
                        "",
                        "")
                ),
                List.of(
                    new Formacao("Graduação · Bacharelado",
                        "Engenharia de Produção",
                        "EESC/USP · São Carlos",
                        "Presencial",
                        "10 semestres",
                        "Sem mensalidade. Consulte o ingresso.",
                        "https://eesc.usp.br/graduacao/curso.php?id=18083"),
                    new Formacao("Curso livre gratuito",
                        "Introdução à Gestão de Projetos",
                        "Fundação Bradesco · Escola Virtual",
                        "Online",
                        "Consulte a carga horária",
                        "Gratuito.",
                        "https://www.ev.org.br/cursos/introducao-a-gestao-de-projetos")
                )
            );

            case "enfermagem", "enfermeiro", "enfermeira" -> new Trilha(
                "Enfermagem",
                "Compare a matriz curricular e organize um plano de estudos teóricos com estágios previstos pela graduação.",
                List.of(
                    new EtapaTrilha(1, "Fundamentos de saúde",
                        "Anatomia e saúde coletiva na grade",
                        "Compare a sequência das disciplinas introdutórias.",
                        "",
                        ""),
                    new EtapaTrilha(2, "Ética e segurança do paciente",
                        "Comunicação, cultura de segurança e trabalho em equipe",
                        "Resuma as responsabilidades de cada integrante de uma equipe fictícia.",
                        "Campus Virtual Fiocruz · segurança do paciente",
                        "https://cursosqualificacao.campusvirtual.fiocruz.br/hotsite/cvf-node-30225-submission-353"),
                    new EtapaTrilha(3, "Formação supervisionada",
                        "Estágio curricular e áreas de atuação",
                        "Localize as áreas e cargas de estágio na grade oficial.",
                        "",
                        "")
                ),
                List.of(
                    new Formacao("Graduação · Bacharelado",
                        "Enfermagem",
                        "Escola de Enfermagem da USP · São Paulo",
                        "Presencial integral",
                        "Consulte a matriz curricular",
                        "Sem mensalidade. Consulte o ingresso.",
                        "https://www.ee.usp.br/graduacao/")
                )
            );

            case "vendas", "vendedor", "vendedora",
                 "consultor de vendas", "consultora de vendas" -> new Trilha(
                "Vendas",
                "Monte um roteiro de atendimento e acompanhe o funil de um negócio fictício.",
                List.of(
                    new EtapaTrilha(1, "Atendimento",
                        "Escuta e identificação da necessidade",
                        "Escreva três perguntas para entender a necessidade do cliente.",
                        "Qualidade no atendimento ao cliente · Sebrae",
                        "https://loja.sebrae.com.br/qualidade-no-atendimento-ao-cliente-1-372000027109"),
                    new EtapaTrilha(2, "Técnicas de vendas",
                        "Proposta de valor, objeções e fechamento",
                        "Simule uma apresentação de dois minutos.",
                        "Como vender mais e melhor · Sebrae",
                        "https://loja.sebrae.com.br/como-vender-mais-e-melhor-1-372000017878"),
                    new EtapaTrilha(3, "Gestão comercial",
                        "Funil, conversão e relacionamento",
                        "Calcule conversão com dados fictícios.",
                        "",
                        "")
                ),
                List.of(
                    new Formacao("Graduação tecnológica",
                        "Gestão Comercial",
                        "Fatec · Centro Paula Souza",
                        "Presencial",
                        "Consulte a unidade",
                        "Sem mensalidade. Consulte o vestibular.",
                        "https://www.cps.sp.gov.br/cursos-fatec/gestao-comercial/"),
                    new Formacao("Curso livre gratuito",
                        "Como vender mais e melhor",
                        "Sebrae",
                        "Online",
                        "Consulte a carga horária",
                        "Gratuito conforme a oferta.",
                        "https://loja.sebrae.com.br/como-vender-mais-e-melhor-1-372000017878")
                )
            );

            case "cabeleireiro", "cabeleireira", "cabelereiro",
                 "cabelereira", "colorista" -> new Trilha(
                "Cabeleireiro",
                "Monte uma ficha de atendimento, um menu de serviços e uma planilha de custos para um salão fictício.",
                List.of(
                    new EtapaTrilha(1, "Atendimento e higiene",
                        "Consulta inicial, organização e higiene profissional",
                        "Monte uma ficha de atendimento com autorização para registros.",
                        "",
                        ""),
                    new EtapaTrilha(2, "Corte e finalização",
                        "Fundamentos de corte, escova e acabamento em prática supervisionada",
                        "Planeje uma sequência de exercícios em manequim.",
                        "",
                        ""),
                    new EtapaTrilha(3, "Precificação",
                        "Materiais, tempo, custos fixos e margem",
                        "Calcule o custo de três serviços fictícios.",
                        "Preço de vendas para beleza · Sebrae",
                        "https://loja.sebrae.com.br/preco-de-vendas-para-beleza-1-372000069337")
                ),
                List.of(
                    new Formacao("Curso profissionalizante · Pago",
                        "Cabeleireiro",
                        "Senac São Paulo",
                        "Consulte a unidade",
                        "Consulte a turma",
                        "Consultar valor e bolsas.",
                        "https://www.sp.senac.br/cursos-livres/curso-de-cabeleireiro"),
                    new Formacao("Curso livre gratuito",
                        "Preço de vendas para beleza",
                        "Sebrae",
                        "Online",
                        "Consulte a carga horária",
                        "Gratuito conforme a oferta.",
                        "https://loja.sebrae.com.br/preco-de-vendas-para-beleza-1-372000069337")
                )
            );

            case "compras", "especialista em compras", "especialista de compras",
                 "comprador", "compradora", "analista de compras", "procurement",
                 "sourcing", "inteligencia de compras" -> new Trilha(
                "Compras",
                "Compare três propostas fictícias considerando custo total, prazo e risco do fornecedor.",
                List.of(
                    new EtapaTrilha(1, "Gestão de fornecedores",
                        "Critérios, qualificação e indicadores",
                        "Monte uma matriz de avaliação com critérios e pesos.",
                        "",
                        ""),
                    new EtapaTrilha(2, "Negociação",
                        "Preparação, alternativas e concessões",
                        "Simule uma negociação com limites e contrapartidas.",
                        "Negociação · Sebrae",
                        "https://sp.loja.sebrae.com.br/negociac-o-1-372000027025"),
                    new EtapaTrilha(3, "Custo total e análise de gastos",
                        "Custo total, prazo, qualidade e risco",
                        "Calcule o custo total de três cenários simulados.",
                        "",
                        "")
                ),
                List.of(
                    new Formacao("Graduação tecnológica",
                        "Gestão de Logística Integrada",
                        "Fatec · Centro Paula Souza",
                        "Presencial",
                        "Consulte a unidade",
                        "Sem mensalidade. Consulte o vestibular.",
                        "https://www.cps.sp.gov.br/cursos-fatec/gestao-de-logistica-integrada/"),
                    new Formacao("Curso livre · Pago",
                        "Compras e Administração de Materiais",
                        "Senac São Paulo",
                        "Consulte a turma",
                        "Consulte a turma",
                        "Consultar valor e bolsas.",
                        "https://www.sp.senac.br/cursos-livres/curso-de-compras-e-administracao-de-materiais")
                )
            );

            case "biomedicina", "biomedico", "biomedica", "ciencias biomedicas" -> new Trilha(
                "Biomedicina",
                "Compare as disciplinas e possibilidades de estágio dos cursos usando as informações da instituição.",
                List.of(
                    new EtapaTrilha(1, "Fundamentos biomédicos",
                        "Biologia celular e fundamentos de saúde",
                        "Organize um mapa conceitual com os temas da grade.",
                        "",
                        ""),
                    new EtapaTrilha(2, "Ética e qualidade",
                        "Documentação, responsabilidade profissional e qualidade",
                        "Compare conceitos de rastreabilidade em um processo fictício.",
                        "",
                        ""),
                    new EtapaTrilha(3, "Comunicação científica",
                        "Leitura crítica e interpretação de gráficos",
                        "Resuma um artigo público com objetivo, resultado e limitações.",
                        "Metodologia da pesquisa científica · Fiocruz",
                        "https://cursosqualificacao.campusvirtual.fiocruz.br/hotsite/metodologia/2326")
                ),
                List.of(
                    new Formacao("Graduação · Bacharelado",
                        "Biomedicina",
                        "Unifesp · São Paulo",
                        "Presencial integral",
                        "8 semestres",
                        "Sem mensalidade. Consulte o ingresso.",
                        "https://cursos.siiu.unifesp.br/graduacao/curso/2207/detalhes"),
                    new Formacao("Graduação · Bacharelado",
                        "Ciências Biomédicas",
                        "ICB/USP · São Paulo",
                        "Presencial integral",
                        "8 semestres",
                        "Sem mensalidade. Confira o perfil do curso.",
                        "https://ww3.icb.usp.br/gra/ciencias-biomedicas/")
                )
            );

            default -> null;
        };
    }

    record Trilha(
        String area,
        String atividade,
        List<EtapaTrilha> etapas,
        List<Formacao> formacoes
    ) {
    }
}