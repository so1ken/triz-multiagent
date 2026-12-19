package org.example.workflow;

import org.example.domain.AnalysisStatus;
import org.example.domain.ContradictionAnalysis;
import org.example.domain.ContradictionStatus;
import org.example.domain.CritiqueResult;
import org.example.domain.CritiqueStatus;
import org.example.domain.ProblemAnalysis;
import org.example.domain.SolutionSet;
import org.example.domain.TrizRecommendation;
import org.example.domain.WorkflowResult;
import org.example.domain.WorkflowStatus;
import org.example.factory.AgentSet;
import org.example.validation.ContradictionAnalysisValidator;
import org.example.validation.CritiqueResultValidator;
import org.example.validation.ProblemAnalysisValidator;
import org.example.validation.SolutionSetValidator;
import org.example.validation.TrizRecommendationValidator;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/** Coordinates the five LLM agents and validates each intermediate result. */
public final class TrizWorkflow {

    private final AgentSet agents;
    private final int maxRevisionAttempts;
    private final ProblemAnalysisValidator problemValidator = new ProblemAnalysisValidator();
    private final ContradictionAnalysisValidator contradictionValidator = new ContradictionAnalysisValidator();
    private final TrizRecommendationValidator recommendationValidator = new TrizRecommendationValidator();
    private final SolutionSetValidator solutionValidator = new SolutionSetValidator();
    private final CritiqueResultValidator critiqueValidator = new CritiqueResultValidator();

    public TrizWorkflow(AgentSet agents, int maxRevisionAttempts) {
        this.agents = Objects.requireNonNull(agents, "agents");
        if (maxRevisionAttempts < 0 || maxRevisionAttempts > 3) {
            throw new IllegalArgumentException("Число повторных доработок должно быть в диапазоне 0..3.");
        }
        this.maxRevisionAttempts = maxRevisionAttempts;
    }

    public WorkflowResult run(String userDescription) {
        if (userDescription == null || userDescription.isBlank()) {
            throw new IllegalArgumentException("Описание инженерной проблемы не может быть пустым.");
        }
        String description = userDescription.trim();

        ProblemAnalysis problemAnalysis = agents.problemAnalysisAgent().analyze(description);
        validate("предварительный анализ", problemValidator.validate(problemAnalysis));

        if (problemAnalysis.status() == AnalysisStatus.OUT_OF_SCOPE) {
            return result(
                    WorkflowStatus.OUT_OF_SCOPE,
                    "Запрос не относится к области применения системы: анализ инженерных технических систем.",
                    problemAnalysis, null, null, null, null, 0
            );
        }

        if (problemAnalysis.status() == AnalysisStatus.NEEDS_CLARIFICATION) {
            return result(
                    WorkflowStatus.NEEDS_CLARIFICATION,
                    "Для дальнейшего анализа необходимо уточнить исходные данные.",
                    problemAnalysis, null, null, null, null, 0
            );
        }

        String contradictionContext = AgentContextFormatter.contradictionContext(
                description,
                problemAnalysis
        );
        ContradictionAnalysis contradictionAnalysis =
                agents.contradictionAnalysisAgent().analyze(contradictionContext);
        validate("анализ противоречия", contradictionValidator.validate(contradictionAnalysis));

        if (contradictionAnalysis.status() != ContradictionStatus.IDENTIFIED) {
            return result(
                    WorkflowStatus.NEEDS_CLARIFICATION,
                    "На текущих данных противоречие нельзя надёжно формализовать. Требуется уточнение.",
                    problemAnalysis, contradictionAnalysis, null, null, null, 0
            );
        }

        String recommendationContext = AgentContextFormatter.recommendationContext(
                description,
                problemAnalysis,
                contradictionAnalysis
        );
        TrizRecommendation recommendation = agents.trizRecommendationAgent()
                .recommend(recommendationContext);
        validate("подбор инструментов ТРИЗ", recommendationValidator.validate(recommendation));

        String solutionContext = AgentContextFormatter.solutionContext(
                description,
                problemAnalysis,
                contradictionAnalysis,
                recommendation
        );
        SolutionSet solutions = agents.solutionGenerationAgent().generate(solutionContext);
        validate("генерация вариантов", solutionValidator.validate(solutions));

        CritiqueResult critique = review(solutionContext, solutions);
        int revisionAttempts = 0;

        while (critique.status() == CritiqueStatus.REVISION_REQUIRED
                && revisionAttempts < maxRevisionAttempts) {
            revisionAttempts++;
            String revisionContext = AgentContextFormatter.revisionContext(
                    solutionContext,
                    solutions,
                    critique.toString()
            );
            solutions = agents.solutionGenerationAgent().revise(revisionContext);
            validate("доработка вариантов", solutionValidator.validate(solutions));
            critique = review(solutionContext, solutions);
        }

        if (critique.status() == CritiqueStatus.ACCEPTED) {
            return result(
                    WorkflowStatus.COMPLETED,
                    "Подготовлены предварительные варианты. Перед инженерной реализацией необходима экспертная проверка.",
                    problemAnalysis, contradictionAnalysis, recommendation, solutions,
                    critique, revisionAttempts
            );
        }

        if (critique.status() == CritiqueStatus.REJECTED) {
            return result(
                    WorkflowStatus.REJECTED,
                    "Критический агент отклонил предложенные варианты. Требуется пересмотр постановки или результатов.",
                    problemAnalysis, contradictionAnalysis, recommendation, solutions,
                    critique, revisionAttempts
            );
        }

        return result(
                WorkflowStatus.REQUIRES_EXPERT_REVIEW,
                "После установленного числа доработок остаются замечания. Результат передан на экспертную проверку.",
                problemAnalysis, contradictionAnalysis, recommendation, solutions,
                critique, revisionAttempts
        );
    }

    private CritiqueResult review(String solutionContext, SolutionSet solutions) {
        CritiqueResult critique = agents.criticAgent().review(
                AgentContextFormatter.critiqueContext(solutionContext, solutions)
        );
        validate("критическая проверка", critiqueValidator.validate(critique));
        return critique;
    }

    private static void validate(String stage, List<String> errors) {
        if (!errors.isEmpty()) {
            String details = errors.stream()
                    .map(error -> "- " + error)
                    .collect(Collectors.joining(System.lineSeparator()));
            throw new WorkflowException(
                    "Результат этапа «" + stage + "» не прошёл проверку:" 
                            + System.lineSeparator() + details
            );
        }
    }

    private static WorkflowResult result(
            WorkflowStatus status,
            String message,
            ProblemAnalysis problemAnalysis,
            ContradictionAnalysis contradictionAnalysis,
            TrizRecommendation recommendation,
            SolutionSet solutions,
            CritiqueResult critique,
            int revisionAttempts
    ) {
        return new WorkflowResult(
                status,
                message,
                problemAnalysis,
                contradictionAnalysis,
                recommendation,
                solutions,
                critique,
                revisionAttempts
        );
    }
}
