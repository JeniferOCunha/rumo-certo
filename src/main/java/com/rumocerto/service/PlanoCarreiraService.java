package com.rumocerto.service;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.rumocerto.dto.EtapaTrilha;
import com.rumocerto.model.PerfilProfissional;

@Service
public class PlanoCarreiraService {

    public Map<String, Object> gerar(PerfilProfissional perfil) {
        String carreira = normalizar(perfil.getCarreiraDesejada());
        List<String> habilidadesEsperadas;
        String atividade;
        String area;
        NovasCarreiras.Trilha novaTrilha = NovasCarreiras.buscar(carreira);

        switch (carreira) {
            case "backend":
            case "back end":
            case "backen":
            case "back en":
            case "desenvolvimento backend":
            case "desenvolvimento back end":
            case "desenvolvimento backen":
            case "desenvolvimento back en":
            case "desenvolvedor backend":
            case "desenvolvedor back end":
            case "programador backend":
            case "programador back end":
                area = "Desenvolvimento backend";
                habilidadesEsperadas = List.of(
                    "Lógica de programação", "Java", "SQL", "Git", "APIs", "Testes"
                );
                atividade = "Crie um pequeno cadastro com consulta, inclusão e validação de dados.";
                break;

            case "dados":
            case "analise de dados":
            case "analista de dados":
                area = "Análise de dados";
                habilidadesEsperadas = List.of(
                    "Excel", "SQL", "Estatística básica", "Power BI", "Comunicação"
                );
                atividade = "Organize uma planilha e apresente três conclusões sobre os dados.";
                break;

            case "administrativo":
            case "area administrativa":
            case "auxiliar administrativo":
            case "assistente administrativo":
                area = "Área administrativa";
                habilidadesEsperadas = List.of(
                    "Excel", "Organização", "Comunicação", "Rotinas administrativas"
                );
                atividade = "Monte uma planilha de controle com prazos, responsáveis e situação.";
                break;

            default:
                if (novaTrilha == null) {
                    return Map.of(
                        "disponivel", false,
                        "trilha", List.of(),
                        "mensagem", "Ainda não temos uma trilha para essa carreira. Seu perfil continua salvo."
                    );
                }

                area = novaTrilha.area();
                atividade = novaTrilha.atividade();
                habilidadesEsperadas = novaTrilha.etapas().stream()
                    .map(EtapaTrilha::getHabilidade)
                    .toList();
        }

        Set<String> informadas = separarHabilidades(perfil.getHabilidades());
        List<String> cursosConcluidos = perfil.getCursosConcluidos() == null
            ? List.of()
            : Arrays.stream(perfil.getCursosConcluidos().split("[;\\r\\n]+"))
                .map(String::strip)
                .filter(titulo -> !titulo.isBlank())
                .distinct()
                .toList();

        Set<String> titulosConcluidos = cursosConcluidos.stream()
            .map(this::chaveCurso)
            .collect(Collectors.toSet());

        List<String> identificadas = new ArrayList<>();
        List<String> aDesenvolver = new ArrayList<>();

        for (String habilidade : habilidadesEsperadas) {
            if (informadas.contains(normalizar(habilidade))) {
                identificadas.add(habilidade);
            } else {
                aDesenvolver.add(habilidade);
            }
        }

        String foco = aDesenvolver.isEmpty()
            ? "Revisar os conhecimentos e praticar"
            : aDesenvolver.get(0);

        Integer horas = perfil.getHorasDisponiveisPorSemana();
        int minutosTotais = horas == null ? 0 : horas * 60;
        int minutosEstudo = minutosTotais / 2;

        Map<String, Object> plano = new LinkedHashMap<>();
        plano.put("disponivel", true);
        plano.put("area", area);
        plano.put("identificadas", identificadas);
        plano.put("aDesenvolver", aDesenvolver);
        plano.put("foco", foco);
        plano.put("atividade", atividade);
        plano.put("minutosEstudo", minutosEstudo);
        plano.put("minutosPratica", minutosTotais - minutosEstudo);

        List<EtapaTrilha> etapas = novaTrilha != null
            ? novaTrilha.etapas()
            : area.equals("Desenvolvimento backend")
                ? criarTrilhaBackend()
                : TrilhasComplementares.gerar(area);

        List<EtapaTrilha> etapasComMaterialConcluido = etapas.stream()
            .filter(etapa ->
                (!etapa.getMaterial().isBlank()
                    && titulosConcluidos.contains(chaveCurso(etapa.getMaterial())))
                || (etapa.getHabilidade().equals("Excel")
                    && titulosConcluidos.contains("excel basico"))
                || (etapa.getHabilidade().equals("Power BI")
                    && titulosConcluidos.contains("introducao a analise de dados com microsoft power bi"))
            )
            .toList();

        plano.put("trilha", etapas);
        plano.put("titulosConcluidos", titulosConcluidos);
        plano.put("etapasComMaterialConcluido", etapasComMaterialConcluido);
        plano.put("formacoesBackend", Map.of(
            "Lógica de programação", "curso de algoritmo",
            "Java", "java basico",
            "Git", "git e github",
            "SQL", "mysql",
            "APIs", "videoaula de spring boot",
            "Testes", "minicurso de junit 5"
        ));

        ReferenciaSalarial referencia = buscarReferenciaSalarial(carreira, area);

        if (referencia != null) {
            plano.put("salario", referencia);
            BigDecimal salarioAtual = perfil.getSalarioAtual();

            if (salarioAtual != null) {
                plano.put(
                    "diferencaInferior",
                    referencia.valorInferior().subtract(salarioAtual)
                );

                if (referencia.valorSuperior() != null) {
                    plano.put(
                        "diferencaSuperior",
                        referencia.valorSuperior().subtract(salarioAtual)
                    );
                }
            }
        }

        List<FormacoesCarreira.Formacao> formacoes = new ArrayList<>(
            novaTrilha == null ? FormacoesCarreira.paraArea(area) : novaTrilha.formacoes()
        );

        if (habilidadesEsperadas.contains("Excel") && titulosConcluidos.contains("excel basico")) {
            formacoes.add(new FormacoesCarreira.Formacao(
                "Curso livre gratuito",
                "Microsoft Excel 2016 - Intermediário",
                "Fundação Bradesco · Escola Virtual",
                "Online",
                "Confira a carga horária",
                "Gratuito.",
                "https://www.ev.org.br/cursos/microsoft-excel-2016-intermediario"
            ));
        }

        List<FormacoesCarreira.Formacao> recomendadas = formacoes.stream()
            .filter(formacao -> !titulosConcluidos.contains(chaveCurso(formacao.nome())))
            .filter(formacao -> !formacao.nome().contains("Power BI")
                || !identificadas.contains("Power BI"))
            .filter(formacao -> !formacao.tipo().contains("Pago")
                || (perfil.getOrcamentoDisponivel() != null
                    && perfil.getOrcamentoDisponivel().signum() > 0))
            .toList();

        plano.put("graduacoes", recomendadas.stream()
            .filter(formacao -> formacao.tipo().startsWith("Graduação"))
            .toList());

        plano.put("cursosLivres", recomendadas.stream()
            .filter(formacao -> !formacao.tipo().startsWith("Graduação"))
            .toList());

        return plano;
    }

    private ReferenciaSalarial buscarReferenciaSalarial(String carreira, String area) {
        if (carreira.equals("assistente administrativo")) {
            return new ReferenciaSalarial(
                "Assistente Administrativo",
                "Estado de São Paulo",
                "Mediana salarial na admissão CLT",
                BigDecimal.valueOf(2354),
                null,
                "Benway com dados do Novo Caged · Outubro de 2025 a setembro de 2026",
                "https://benway.com.br/cargos-e-salarios/assistente-administrativo-sp"
            );
        }

        return switch (area) {
            case "Desenvolvimento backend" -> new ReferenciaSalarial(
                "Desenvolvedor Back-End Júnior",
                "São Paulo capital",
                "Faixa mensal de salário-base",
                BigDecimal.valueOf(6000),
                BigDecimal.valueOf(8650),
                "Robert Half · Guia Salarial 2027 · 25º a 75º percentil",
                "https://www.roberthalf.com/br/pt/vagas-detalhes/desenvolvedora-back-end-junior/sao-paulo"
            );

            case "Análise de dados" -> new ReferenciaSalarial(
                "Analista de Dados Júnior",
                "São Paulo capital",
                "Faixa mensal estimada de salário-base",
                BigDecimal.valueOf(4000),
                BigDecimal.valueOf(6000),
                "Glassdoor · Consulta em novembro de 2026 · Regime não informado",
                "https://www.glassdoor.com.br/Sal%C3%A1rios/s%C3%A3o-paulo-analista-de-dados-j%C3%BAnior-sal%C3%A1rio-SRCH_IL.0%2C12_IC2479061_KO13%2C37.htm"
            );

            default -> null;
        };
    }

    public record ReferenciaSalarial(
        String cargo,
        String regiao,
        String indicador,
        BigDecimal valorInferior,
        BigDecimal valorSuperior,
        String fonte,
        String link
    ) {
    }

    private Set<String> separarHabilidades(String texto) {
        if (texto == null || texto.isBlank()) {
            return Set.of();
        }

        return Arrays.stream(texto.split("[,;\\n]+"))
            .map(this::normalizar)
            .map(valor -> valor.replaceFirst("^tenho (conhecimento (de|em) )?", ""))
            .flatMap(valor -> Stream.concat(Stream.of(valor), Arrays.stream(valor.split(" e "))))
            .filter(valor -> !valor.isBlank())
            .collect(Collectors.toSet());
    }

    private String chaveCurso(String titulo) {
        String nome = titulo == null ? "" : titulo.split(" [·—] ", 2)[0];

        return normalizar(nome)
            .replaceFirst("^microsoft excel( 2016)? ", "excel ")
            .replaceFirst("\\s*\\[?\\d+\\s*(h|horas)\\]?$", "")
            .strip();
    }

    private String normalizar(String texto) {
        if (texto == null) {
            return "";
        }

        return Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replaceAll("\\p{M}+", "")
            .toLowerCase(Locale.ROOT)
            .replace('-', ' ')
            .trim()
            .replaceAll("\\s+", " ");
    }

    private List<EtapaTrilha> criarTrilhaBackend() {
        return List.of(
            new EtapaTrilha(
                1,
                "Lógica de programação",
                "Variáveis, condições e repetições.",
                "Calcule a média de três notas e informe se atingiu a média escolhida.",
                "Fundamentos de Java — em inglês",
                "https://dev.java/learn/language-basics/"
            ),
            new EtapaTrilha(
                2,
                "Java",
                "Classes, objetos, métodos e listas.",
                "Crie uma classe Produto e uma lista com três produtos.",
                "Aprenda Java — em inglês",
                "https://dev.java/learn/"
            ),
            new EtapaTrilha(
                3,
                "Git",
                "Repositório, alterações e commits.",
                "Crie um repositório local e registre duas versões do programa.",
                "Livro Pro Git — em português",
                "https://git-scm.com/book/pt-br"
            ),
            new EtapaTrilha(
                4,
                "SQL",
                "Tabelas, consultas, filtros e atualização.",
                "Crie uma tabela de produtos e consulte os registros por preço.",
                "Tutorial MySQL — em inglês",
                "https://dev.mysql.com/doc/refman/8.0/en/tutorial.html"
            ),
            new EtapaTrilha(
                5,
                "APIs",
                "Requisições HTTP, respostas e JSON.",
                "Siga o guia e crie um endereço que retorne uma mensagem em JSON.",
                "API REST com Spring — em inglês",
                "https://spring.io/guides/gs/rest-service/"
            ),
            new EtapaTrilha(
                6,
                "Testes",
                "Resultado esperado e casos de teste.",
                "Teste o cálculo da média com notas acima, abaixo e no limite de aprovação.",
                "Guia do JUnit — em inglês",
                "https://docs.junit.org/current/user-guide/"
            )
        );
    }
}