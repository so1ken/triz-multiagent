
package org.example.validation;

import org.example.domain.AnalysisStatus;
import org.example.domain.ProblemAnalysis;

import java.util.ArrayList;
import java.util.List;

public class ProblemAnalysisValidator {

    public List<String> validate(ProblemAnalysis analysis) {

        if (analysis == null) {
            return List.of("Агент не вернул результат анализа.");
        }

        List<String> errors = new ArrayList<>();

        if (analysis.status() == null) {
            errors.add("Не указан статус анализа.");
        }

        if (isBlank(analysis.statusReason())) {
            errors.add("Не указано обоснование статуса.");
        }

        if (analysis.status() == null) {
            return List.copyOf(errors);
        }

        switch (analysis.status()) {

            case READY_FOR_CONTRADICTION_ANALYSIS -> {
                require(
                        analysis.technicalSystem(),
                        "Не определена техническая система.",
                        errors
                );

                require(
                        analysis.mainFunction(),
                        "Не определена основная функция.",
                        errors
                );

                require(
                        analysis.desiredChange(),
                        "Не определено желаемое изменение.",
                        errors
                );

                require(
                        analysis.undesiredConsequence(),
                        "Не определено нежелательное последствие.",
                        errors
                );
            }

            case NEEDS_CLARIFICATION -> {
                if (analysis.missingInformation().isEmpty()) {
                    errors.add(
                            "Не указаны сведения, требующие уточнения."
                    );
                }
            }

            case OUT_OF_SCOPE -> {
            }
        }

        return List.copyOf(errors);
    }

    private static void require(
            String value,
            String message,
            List<String> errors
    ) {
        if (isBlank(value)) {
            errors.add(message);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
