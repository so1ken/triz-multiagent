package org.example.validation;

import org.example.domain.CritiqueResult;
import org.example.domain.CritiqueStatus;

import java.util.ArrayList;
import java.util.List;

public final class CritiqueResultValidator {

    public List<String> validate(CritiqueResult critique) {
        if (critique == null) {
            return List.of("Критический агент не вернул результат проверки.");
        }

        List<String> errors = new ArrayList<>();
        if (critique.status() == null) {
            errors.add("Не указан статус критической проверки.");
        }
        if (critique.summary() == null || critique.summary().isBlank()) {
            errors.add("Не приведено заключение критического агента.");
        }
        if (critique.status() == CritiqueStatus.REVISION_REQUIRED
                && critique.revisionInstructions().isEmpty()) {
            errors.add("Для доработки не приведены конкретные указания.");
        }
        if (critique.status() == CritiqueStatus.REJECTED && critique.issues().isEmpty()) {
            errors.add("Для отклонённого результата не перечислены критические замечания.");
        }
        return List.copyOf(errors);
    }
}
