package org.example.validation;

import org.example.domain.AnalysisStatus;
import org.example.domain.ProblemAnalysis;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProblemAnalysisValidatorTest {

    private final ProblemAnalysisValidator validator =
            new ProblemAnalysisValidator();

    @Test
    void shouldAcceptValidAnalysis() {

        ProblemAnalysis analysis = new ProblemAnalysis(
                AnalysisStatus.READY_FOR_CONTRADICTION_ANALYSIS,
                "Все необходимые данные представлены.",
                "Опорная конструкция",
                "Удержание нагрузки",
                "Обеспечение необходимой прочности",
                "Увеличение прочности",
                "Увеличение массы",
                List.of("Основание", "Несущая часть"),
                List.of("Прочность", "Масса"),
                List.of("Масса не должна увеличиваться"),
                List.of("Требуется повысить прочность"),
                List.of(),
                List.of()
        );

        assertTrue(validator.validate(analysis).isEmpty());
    }

    @Test
    void shouldRejectReadyAnalysisWithoutTechnicalSystem() {

        ProblemAnalysis analysis = new ProblemAnalysis(
                AnalysisStatus.READY_FOR_CONTRADICTION_ANALYSIS,
                "Недостаточно обоснованный статус.",
                null,
                "Удержание нагрузки",
                "Обеспечение прочности",
                "Повысить прочность",
                "Увеличить массу",
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );

        List<String> errors = validator.validate(analysis);

        assertFalse(errors.isEmpty());
        assertTrue(errors.contains(
                "Не определена техническая система."
        ));
    }

    @Test
    void shouldRequireMissingInformationWhenClarificationNeeded() {

        ProblemAnalysis analysis = new ProblemAnalysis(
                AnalysisStatus.NEEDS_CLARIFICATION,
                "Недостаточно информации.",
                "Опорная конструкция",
                null,
                null,
                null,
                null,
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );

        List<String> errors = validator.validate(analysis);

        assertTrue(errors.contains(
                "Не указаны сведения, требующие уточнения."
        ));
    }

    @Test
    void shouldRejectNullAnalysis() {
        assertFalse(validator.validate(null).isEmpty());
    }
}
