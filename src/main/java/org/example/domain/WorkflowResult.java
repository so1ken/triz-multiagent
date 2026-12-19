package org.example.domain;

public record WorkflowResult(
        WorkflowStatus status,
        String message,
        ProblemAnalysis problemAnalysis,
        ContradictionAnalysis contradictionAnalysis,
        TrizRecommendation trizRecommendation,
        SolutionSet solutionSet,
        CritiqueResult critiqueResult,
        int revisionAttempts
) {
}
