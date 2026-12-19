package org.example.validation;

import org.example.domain.ContradictionAnalysis;
import org.example.domain.ContradictionStatus;
import org.example.domain.ContradictionType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ContradictionAnalysisValidatorTest {

    private final ContradictionAnalysisValidator validator = new ContradictionAnalysisValidator();

    @Test
    void shouldAcceptTechnicalContradiction() {
        ContradictionAnalysis analysis = new ContradictionAnalysis(
                ContradictionStatus.IDENTIFIED,
                ContradictionType.TECHNICAL,
                "Увеличение прочности конструкции приводит к росту массы.",
                "Прочность", "Масса", null,
                "Связь прямо указана в описании задачи.",
                List.of(), List.of()
        );
        assertTrue(validator.validate(analysis).isEmpty());
    }

    @Test
    void shouldRejectIdentifiedContradictionWithoutFormulation() {
        ContradictionAnalysis analysis = new ContradictionAnalysis(
                ContradictionStatus.IDENTIFIED,
                ContradictionType.TECHNICAL,
                null, "Прочность", "Масса", null,
                "Обоснование", List.of(), List.of()
        );
        assertTrue(validator.validate(analysis).contains("Не сформулировано противоречие."));
    }
}
