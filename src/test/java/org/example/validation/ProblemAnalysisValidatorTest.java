package org.example.validation;

import org.example.domain.AnalysisStatus;
import org.example.domain.ProblemAnalysis;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProblemAnalysisValidatorTest {

    private final ProblemAnalysisValidator validator = new ProblemAnalysisValidator();

    @Test
    void shouldAcceptValidAnalysis() {
        ProblemAnalysis analysis = new ProblemAnalysis(
                AnalysisStatus.READY_FOR_CONTRADICTION_ANALYSIS,
                "Данных достаточно.",
                "Опорная конструкция",
                "Удержание нагрузки",
                "Обеспечение необходимой прочности",
                "Увеличение прочности",
                "Увеличение массы",
                List.of("Основание", "Несущая часть"),
                List.of("Прочность", "Масса"),
                List.of("Масса ограничена"),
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
                "Данных достаточно.",
                null,
                "Удержание нагрузки",
                "Обеспечение прочности",
                "Повысить прочность",
                "Увеличить массу",
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of()
        );
        assertTrue(validator.validate(analysis).contains("Не определена техническая система."));
    }

    @Test
    void shouldRequireMissingInformationWhenClarificationNeeded() {
        ProblemAnalysis analysis = new ProblemAnalysis(
                AnalysisStatus.NEEDS_CLARIFICATION,
                "Недостаточно информации.",
                "Опорная конструкция",
                null, null, null, null,
                List.of(), List.of(), List.of(), List.of(), List.of(), List.of()
        );
        assertTrue(validator.validate(analysis)
                .contains("Для уточнения не перечислена недостающая информация."));
    }

    @Test
    void shouldRejectNullAnalysis() {
        assertFalse(validator.validate(null).isEmpty());
    }
}
