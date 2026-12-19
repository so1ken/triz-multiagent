package org.example.domain;

import dev.langchain4j.model.output.structured.Description;

import java.util.List;

@Description("Результат выявления и формализации технического или физического противоречия")
public record ContradictionAnalysis(
        @Description("Статус: IDENTIFIED, NEEDS_CLARIFICATION или NOT_IDENTIFIED")
        ContradictionStatus status,
        @Description("Тип: TECHNICAL, PHYSICAL, BOTH или NONE")
        ContradictionType type,
        @Description("Краткая формулировка противоречия")
        String formulation,
        @Description("Параметр или характеристика, которую требуется улучшить")
        String improvingParameter,
        @Description("Параметр или характеристика, которая ухудшается или ограничивает улучшение")
        String worseningParameter,
        @Description("Физическое противоречие для одного параметра, если оно выявлено")
        String physicalContradiction,
        @Description("Обоснование формулировки и выбранного типа")
        String rationale,
        @Description("Уточняющие вопросы, если данных недостаточно")
        List<String> clarificationQuestions,
        @Description("Предположения, не подтверждённые исходным описанием")
        List<String> assumptions
) {
    public ContradictionAnalysis {
        formulation = normalize(formulation);
        improvingParameter = normalize(improvingParameter);
        worseningParameter = normalize(worseningParameter);
        physicalContradiction = normalize(physicalContradiction);
        rationale = normalize(rationale);
        clarificationQuestions = normalizeList(clarificationQuestions);
        assumptions = normalizeList(assumptions);
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static List<String> normalizeList(List<String> values) {
        if (values == null) {
            return List.of();
        }
        return values.stream().filter(v -> v != null && !v.isBlank())
                .map(String::trim).distinct().toList();
    }
}
