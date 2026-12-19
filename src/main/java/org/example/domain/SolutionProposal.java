package org.example.domain;

import dev.langchain4j.model.output.structured.Description;

import java.util.List;

@Description("Предварительный вариант инженерного решения, сформированный на основе рекомендаций ТРИЗ")
public record SolutionProposal(
        @Description("Краткое название варианта")
        String title,
        @Description("Описание технической идеи")
        String concept,
        @Description("Принцип работы предлагаемого решения")
        String operatingPrinciple,
        @Description("Объяснение того, как вариант ослабляет или разрешает выявленное противоречие")
        String contradictionResolution,
        @Description("Ожидаемые преимущества")
        List<String> benefits,
        @Description("Возможные недостатки, риски и побочные эффекты")
        List<String> risks,
        @Description("Вопросы, которые инженер должен проверить до реализации")
        List<String> implementationQuestions,
        @Description("Инструменты ТРИЗ, использованные как источник идеи")
        List<TrizTool> relatedTools
) {
    public SolutionProposal {
        title = normalize(title);
        concept = normalize(concept);
        operatingPrinciple = normalize(operatingPrinciple);
        contradictionResolution = normalize(contradictionResolution);
        benefits = normalizeList(benefits);
        risks = normalizeList(risks);
        implementationQuestions = normalizeList(implementationQuestions);
        relatedTools = relatedTools == null ? List.of()
                : relatedTools.stream().filter(v -> v != null).distinct().toList();
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static List<String> normalizeList(List<String> values) {
        if (values == null) return List.of();
        return values.stream().filter(v -> v != null && !v.isBlank())
                .map(String::trim).distinct().toList();
    }
}
