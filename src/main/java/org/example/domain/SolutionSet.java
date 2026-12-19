package org.example.domain;

import dev.langchain4j.model.output.structured.Description;

import java.util.List;

@Description("Набор предварительных вариантов решения инженерной задачи")
public record SolutionSet(
        @Description("Краткое обобщение предложенных вариантов")
        String summary,
        @Description("Не менее двух принципиально различающихся предварительных вариантов")
        List<SolutionProposal> proposals,
        @Description("Предположения, на которых основаны предложения")
        List<String> assumptions,
        @Description("Необходимые проверки и вопросы, оставшиеся открытыми")
        List<String> openQuestions
) {
    public SolutionSet {
        summary = summary == null || summary.isBlank() ? null : summary.trim();
        proposals = proposals == null ? List.of()
                : proposals.stream().filter(v -> v != null).toList();
        assumptions = normalizeList(assumptions);
        openQuestions = normalizeList(openQuestions);
    }

    private static List<String> normalizeList(List<String> values) {
        if (values == null) return List.of();
        return values.stream().filter(v -> v != null && !v.isBlank())
                .map(String::trim).distinct().toList();
    }
}
