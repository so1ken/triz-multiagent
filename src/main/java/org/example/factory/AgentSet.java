package org.example.factory;

import org.example.agent.ContradictionAnalysisAgent;
import org.example.agent.CriticAgent;
import org.example.agent.ProblemAnalysisAgent;
import org.example.agent.SolutionGenerationAgent;
import org.example.agent.TrizRecommendationAgent;

public record AgentSet(
        ProblemAnalysisAgent problemAnalysisAgent,
        ContradictionAnalysisAgent contradictionAnalysisAgent,
        TrizRecommendationAgent trizRecommendationAgent,
        SolutionGenerationAgent solutionGenerationAgent,
        CriticAgent criticAgent
) {
}
