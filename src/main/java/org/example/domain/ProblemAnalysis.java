
package org.example.domain;

import dev.langchain4j.model.output.structured.Description;

import java.util.List;

@Description("Структурированный результат предварительного анализа инженерной проблемы")
public record ProblemAnalysis(

        @Description("""
                Статус анализа:
                READY_FOR_CONTRADICTION_ANALYSIS,
                NEEDS_CLARIFICATION или OUT_OF_SCOPE.
                """)
        AnalysisStatus status,

        @Description("Обоснование выбранного статуса")
        String statusReason,

        @Description("Название или описание рассматриваемой технической системы")
        String technicalSystem,

        @Description("Назначение технической системы")
        String purpose,

        @Description("Основная функция технической системы")
        String mainFunction,

        @Description("Желаемое улучшение или изменение системы")
        String desiredChange,

        @Description("Нежелательное последствие или ухудшение другого параметра")
        String undesiredConsequence,

        @Description("Основные компоненты технической системы")
        List<String> components,

        @Description("Параметры, имеющие отношение к проблеме")
        List<String> parameters,

        @Description("Ограничения, явно указанные пользователем")
        List<String> constraints,

        @Description("Факты, непосредственно содержащиеся в описании пользователя")
        List<String> explicitFacts,

        @Description("Предположения агента, которые ещё требуют подтверждения")
        List<String> assumptions,

        @Description("Сведения, которых не хватает для дальнейшего анализа")
        List<String> missingInformation

) {

    public ProblemAnalysis {
        statusReason = normalize(statusReason);
        technicalSystem = normalize(technicalSystem);
        purpose = normalize(purpose);
        mainFunction = normalize(mainFunction);
        desiredChange = normalize(desiredChange);
        undesiredConsequence = normalize(undesiredConsequence);

        components = normalizeList(components);
        parameters = normalizeList(parameters);
        constraints = normalizeList(constraints);
        explicitFacts = normalizeList(explicitFacts);
        assumptions = normalizeList(assumptions);
        missingInformation = normalizeList(missingInformation);
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private static List<String> normalizeList(List<String> values) {
        if (values == null) {
            return List.of();
        }

        return values.stream()
                .filter(value -> value != null && !value.isBlank())
                .map(String::trim)
                .distinct()
                .toList();
    }
}
