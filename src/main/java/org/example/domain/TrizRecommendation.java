package org.example.domain;

import dev.langchain4j.model.output.structured.Description;

import java.util.List;

@Description("Рекомендации по выбору инструментов ТРИЗ для выявленного противоречия")
public record TrizRecommendation(
        @Description("Общее обоснование набора рекомендаций")
        String rationale,
        @Description("Рекомендуемые инструменты ТРИЗ")
        List<TrizTool> recommendedTools,
        @Description("Кандидаты среди 40 приёмов ТРИЗ; номер должен быть от 1 до 40")
        List<InventivePrinciple> inventivePrinciples,
        @Description("Подходящие принципы разделения для физического противоречия")
        List<String> separationPrinciples,
        @Description("Выявленные материальные, энергетические, пространственные и временные ресурсы")
        List<String> resourcesToUse,
        @Description("Предлагаемые шаги дальнейшего анализа")
        List<String> analysisSteps,
        @Description("Ограничения и оговорки к рекомендациям")
        List<String> caveats
) {
    public TrizRecommendation {
        rationale = normalize(rationale);
        recommendedTools = normalizeEnumList(recommendedTools);
        inventivePrinciples = inventivePrinciples == null ? List.of()
                : inventivePrinciples.stream().filter(v -> v != null).toList();
        separationPrinciples = normalizeList(separationPrinciples);
        resourcesToUse = normalizeList(resourcesToUse);
        analysisSteps = normalizeList(analysisSteps);
        caveats = normalizeList(caveats);
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private static List<String> normalizeList(List<String> values) {
        if (values == null) return List.of();
        return values.stream().filter(v -> v != null && !v.isBlank())
                .map(String::trim).distinct().toList();
    }

    private static List<TrizTool> normalizeEnumList(List<TrizTool> values) {
        if (values == null) return List.of();
        return values.stream().filter(v -> v != null).distinct().toList();
    }
}
