
package org.example;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.example.agent.ProblemAnalysisAgent;
import org.example.domain.ProblemAnalysis;

import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        String baseUrl = getEnv(
                "TRIZ_LLM_BASE_URL",
                "http://localhost:8000/v1"
        );

        String apiKey = getEnv(
                "TRIZ_LLM_API_KEY",
                "EMPTY"
        );

        String modelName = System.getenv("TRIZ_LLM_MODEL");

        if (modelName == null || modelName.isBlank()) {
            throw new IllegalStateException(
                    "Не задана переменная TRIZ_LLM_MODEL"
            );
        }

        OpenAiChatModel model = OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .temperature(0.2)
                .build();

        ProblemAnalysisAgent agent =
                AiServices.create(ProblemAnalysisAgent.class, model);

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.println("=== TRIZ Multi-Agent System ===");
            System.out.println("Введите описание инженерной проблемы:");

            String description = scanner.nextLine().trim();

            if (description.isEmpty()) {
                System.out.println("Описание не может быть пустым.");
                return;
            }

            System.out.println("\nАнализ инженерной проблемы...\n");

            ProblemAnalysis analysis = agent.analyze(description);

            System.out.println("=== Результат анализа ===");

            System.out.println("Техническая система: "
                    + analysis.technicalSystem());

            System.out.println("Назначение: "
                    + analysis.purpose());

            System.out.println("Основная функция: "
                    + analysis.mainFunction());

            printList("Компоненты", analysis.components());
            printList("Параметры", analysis.parameters());
            printList("Ограничения", analysis.constraints());
            printList("Недостающая информация",
                    analysis.missingInformation());
        }
    }

    private static void printList(String title, List<String> items) {
        System.out.println("\n" + title + ":");

        if (items == null || items.isEmpty()) {
            System.out.println("  Нет данных");
            return;
        }

        for (String item : items) {
            System.out.println("  - " + item);
        }
    }

    private static String getEnv(String name, String defaultValue) {
        String value = System.getenv(name);

        return value == null || value.isBlank()
                ? defaultValue
                : value;
    }
}
