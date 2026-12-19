package org.example.validation;

import org.example.domain.AnalysisStatus;
import org.example.domain.ProblemAnalysis;

import java.util.ArrayList;
import java.util.List;

public final class ProblemAnalysisValidator {

    public List<String> validate(ProblemAnalysis analysis) {
        if (analysis == null) {
            return List.of("Агент анализа не вернул результат.");
        }

        List<String> errors = new ArrayList<>();
        if (analysis.status() == null) {
            errors.add("Не указан статус анализа.");
        }
        require(analysis.statusReason(), "Не указано обоснование статуса.", errors);

        if (analysis.status() == null) {
            return List.copyOf(errors);
        }

        if (analysis.status() == AnalysisStatus.READY_FOR_CONTRADICTION_ANALYSIS) {
            require(analysis.technicalSystem(), "Не определена техническая система.", errors);
            require(analysis.mainFunction(), "Не определена основная функция системы.", errors);
            require(analysis.desiredChange(), "Не определено желаемое изменение.", errors);
            require(analysis.undesiredConsequence(), "Не определено нежелательное последствие.", errors);
        }

        if (analysis.status() == AnalysisStatus.NEEDS_CLARIFICATION
                && analysis.missingInformation().isEmpty()) {
            errors.add("Для уточнения не перечислена недостающая информация.");
        }

        return List.copyOf(errors);
    }

    private static void require(String value, String message, List<String> errors) {
        if (value == null || value.isBlank()) {
            errors.add(message);
        }
    }
}
