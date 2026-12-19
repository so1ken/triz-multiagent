package org.example.domain;

import dev.langchain4j.model.output.structured.Description;

import java.util.List;

@Description("Результат критической проверки предварительных вариантов решения")
public record CritiqueResult(
        @Description("Статус: ACCEPTED, REVISION_REQUIRED или REJECTED")
        CritiqueStatus status,
        @Description("Общее заключение по набору решений")
        String summary,
        @Description("Замечания к логике, полноте или реализуемости вариантов")
        List<String> issues,
        @Description("Конкретные указания для доработки; пустой список при ACCEPTED")
        List<String> revisionInstructions
) {
    public CritiqueResult {
        summary = summary == null || summary.isBlank() ? null : summary.trim();
        issues = normalizeList(issues);
        revisionInstructions = normalizeList(revisionInstructions);
    }

    private static List<String> normalizeList(List<String> values) {
        if (values == null) return List.of();
        return values.stream().filter(v -> v != null && !v.isBlank())
                .map(String::trim).distinct().toList();
    }
}
