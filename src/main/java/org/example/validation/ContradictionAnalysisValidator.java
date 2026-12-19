package org.example.validation;

import org.example.domain.ContradictionAnalysis;
import org.example.domain.ContradictionStatus;
import org.example.domain.ContradictionType;

import java.util.ArrayList;
import java.util.List;

public final class ContradictionAnalysisValidator {

    public List<String> validate(ContradictionAnalysis analysis) {
        if (analysis == null) {
            return List.of("Агент противоречий не вернул результат.");
        }

        List<String> errors = new ArrayList<>();
        require(analysis.status() != null, "Не указан статус противоречия.", errors);
        require(analysis.rationale(), "Не приведено обоснование анализа.", errors);

        if (analysis.status() == null) {
            return List.copyOf(errors);
        }

        if (analysis.status() == ContradictionStatus.IDENTIFIED) {
            require(analysis.type() != null && analysis.type() != ContradictionType.NONE,
                    "Для выявленного противоречия не указан корректный тип.", errors);
            require(analysis.formulation(), "Не сформулировано противоречие.", errors);

            if (analysis.type() == ContradictionType.TECHNICAL
                    || analysis.type() == ContradictionType.BOTH) {
                require(analysis.improvingParameter(), "Не указан улучшаемый параметр.", errors);
                require(analysis.worseningParameter(), "Не указан ухудшаемый параметр.", errors);
            }
            if (analysis.type() == ContradictionType.PHYSICAL
                    || analysis.type() == ContradictionType.BOTH) {
                require(analysis.physicalContradiction(), "Не сформулировано физическое противоречие.", errors);
            }
        }

        if ((analysis.status() == ContradictionStatus.NEEDS_CLARIFICATION
                || analysis.status() == ContradictionStatus.NOT_IDENTIFIED)
                && analysis.clarificationQuestions().isEmpty()) {
            errors.add("Не указаны вопросы для уточнения противоречия.");
        }

        return List.copyOf(errors);
    }

    private static void require(String value, String message, List<String> errors) {
        if (value == null || value.isBlank()) errors.add(message);
    }

    private static void require(boolean condition, String message, List<String> errors) {
        if (!condition) errors.add(message);
    }
}
