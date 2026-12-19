package org.example.factory;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.example.agent.ContradictionAnalysisAgent;
import org.example.agent.CriticAgent;
import org.example.agent.ProblemAnalysisAgent;
import org.example.agent.SolutionGenerationAgent;
import org.example.agent.TrizRecommendationAgent;
import org.example.config.AppConfig;

import java.time.Duration;

public final class AgentFactory {

    private AgentFactory() {
    }

    public static AgentSet create(AppConfig config) {
        OpenAiChatModel chatModel = OpenAiChatModel.builder()
                .baseUrl(config.baseUrl())
                .apiKey(config.apiKey())
                .modelName(config.modelName())
                .temperature(0.1)
                .responseFormat("json_object")
                .timeout(Duration.ofSeconds(config.timeoutSeconds()))
                .maxRetries(config.maxRetries())
                .build();

        return new AgentSet(
                AiServices.create(ProblemAnalysisAgent.class, chatModel),
                AiServices.create(ContradictionAnalysisAgent.class, chatModel),
                AiServices.create(TrizRecommendationAgent.class, chatModel),
                AiServices.create(SolutionGenerationAgent.class, chatModel),
                AiServices.create(CriticAgent.class, chatModel)
        );
    }
}
