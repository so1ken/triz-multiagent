package org.example.validation;

import org.example.domain.SolutionProposal;
import org.example.domain.SolutionSet;

import java.util.ArrayList;
import java.util.List;

public final class SolutionSetValidator {

    public List<String> validate(SolutionSet solutionSet) {
        if (solutionSet == null) {
            return List.of("Агент генерации не вернул набор решений.");
        }

        List<String> errors = new ArrayList<>();
        require(solutionSet.summary(), "Не приведено обобщение вариантов.", errors);

        if (solutionSet.proposals().size() < 2) {
            errors.add("Должно быть сформировано не менее двух вариантов решения.");
        }

        for (int i = 0; i < solutionSet.proposals().size(); i++) {
            SolutionProposal proposal = solutionSet.proposals().get(i);
            String prefix = "Вариант " + (i + 1) + ": ";
            require(proposal.title(), prefix + "не указано название.", errors);
            require(proposal.concept(), prefix + "не описана техническая идея.", errors);
            require(proposal.operatingPrinciple(), prefix + "не указан принцип работы.", errors);
            require(proposal.contradictionResolution(), prefix + "не объяснена связь с противоречием.", errors);
            if (proposal.risks().isEmpty()) {
                errors.add(prefix + "не перечислены риски и ограничения.");
            }
            if (proposal.implementationQuestions().isEmpty()) {
                errors.add(prefix + "не указаны вопросы для инженерной проверки.");
            }
        }

        return List.copyOf(errors);
    }

    private static void require(String value, String message, List<String> errors) {
        if (value == null || value.isBlank()) errors.add(message);
    }
}
