package org.example.validation;

import org.example.domain.SolutionProposal;
import org.example.domain.SolutionSet;
import org.example.domain.TrizTool;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SolutionSetValidatorTest {

    private final SolutionSetValidator validator = new SolutionSetValidator();

    @Test
    void shouldRequireAtLeastTwoSolutionVariants() {
        SolutionProposal proposal = new SolutionProposal(
                "Вариант", "Описание", "Принцип работы", "Связь с противоречием",
                List.of("Преимущество"), List.of("Риск"), List.of("Проверка"),
                List.of(TrizTool.RESOURCE_ANALYSIS)
        );
        SolutionSet set = new SolutionSet("Обобщение", List.of(proposal), List.of(), List.of());
        assertTrue(validator.validate(set)
                .contains("Должно быть сформировано не менее двух вариантов решения."));
    }
}
