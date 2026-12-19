package org.example.workflow;

import org.example.domain.ContradictionAnalysis;
import org.example.domain.ProblemAnalysis;
import org.example.domain.SolutionSet;
import org.example.domain.TrizRecommendation;

public final class AgentContextFormatter {

    private AgentContextFormatter() {
    }

    public static String contradictionContext(String userDescription, ProblemAnalysis analysis) {
        return """
                ИСХОДНОЕ ОПИСАНИЕ ИНЖЕНЕРНОЙ ПРОБЛЕМЫ:
                %s

                СТРУКТУРИРОВАННЫЙ АНАЛИЗ ТЕХНИЧЕСКОЙ СИСТЕМЫ:
                %s
                """.formatted(userDescription, analysis);
    }

    public static String recommendationContext(
            String userDescription,
            ProblemAnalysis problemAnalysis,
            ContradictionAnalysis contradictionAnalysis
    ) {
        return """
                ИСХОДНАЯ ПРОБЛЕМА:
                %s

                АНАЛИЗ ТЕХНИЧЕСКОЙ СИСТЕМЫ:
                %s

                АНАЛИЗ ПРОТИВОРЕЧИЯ:
                %s
                """.formatted(userDescription, problemAnalysis, contradictionAnalysis);
    }

    public static String solutionContext(
            String userDescription,
            ProblemAnalysis problemAnalysis,
            ContradictionAnalysis contradictionAnalysis,
            TrizRecommendation recommendation
    ) {
        return """
                ИСХОДНАЯ ПРОБЛЕМА:
                %s

                МОДЕЛЬ ТЕХНИЧЕСКОЙ СИСТЕМЫ:
                %s

                ВЫЯВЛЕННОЕ ПРОТИВОРЕЧИЕ:
                %s

                РЕКОМЕНДАЦИИ ПО ИНСТРУМЕНТАМ ТРИЗ:
                %s
                """.formatted(
                userDescription,
                problemAnalysis,
                contradictionAnalysis,
                recommendation
        );
    }

    public static String critiqueContext(
            String originalContext,
            SolutionSet solutionSet
    ) {
        return """
                КОНТЕКСТ ЗАДАЧИ И РЕЗУЛЬТАТЫ ПРЕДЫДУЩИХ ЭТАПОВ:
                %s

                ВАРИАНТЫ РЕШЕНИЙ ДЛЯ КРИТИЧЕСКОЙ ПРОВЕРКИ:
                %s
                """.formatted(originalContext, solutionSet);
    }

    public static String revisionContext(
            String originalContext,
            SolutionSet currentSolutions,
            String critique
    ) {
        return """
                КОНТЕКСТ ЗАДАЧИ:
                %s

                ТЕКУЩИЕ ВАРИАНТЫ РЕШЕНИЙ:
                %s

                ЗАМЕЧАНИЯ КРИТИЧЕСКОГО АГЕНТА:
                %s
                """.formatted(originalContext, currentSolutions, critique);
    }
}
