package org.example.validation;

import org.example.domain.InventivePrinciple;
import org.example.domain.TrizRecommendation;

import java.util.ArrayList;
import java.util.List;

public final class TrizRecommendationValidator {

    public List<String> validate(TrizRecommendation recommendation) {
        if (recommendation == null) {
            return List.of("Агент рекомендаций ТРИЗ не вернул результат.");
        }

        List<String> errors = new ArrayList<>();
        require(recommendation.rationale(), "Не указано обоснование рекомендаций.", errors);
        if (recommendation.recommendedTools().isEmpty()) {
            errors.add("Не выбран ни один инструмент ТРИЗ.");
        }
        if (recommendation.analysisSteps().isEmpty()) {
            errors.add("Не указаны следующие шаги анализа.");
        }

        for (InventivePrinciple principle : recommendation.inventivePrinciples()) {
            if (principle.number() < 1 || principle.number() > 40) {
                errors.add("Номер изобретательского приёма должен быть от 1 до 40.");
            }
            require(principle.name(), "У кандидата на изобретательский приём отсутствует название.", errors);
            require(principle.rationale(), "У кандидата на изобретательский приём отсутствует обоснование.", errors);
        }

        return List.copyOf(errors);
    }

    private static void require(String value, String message, List<String> errors) {
        if (value == null || value.isBlank()) errors.add(message);
    }
}
