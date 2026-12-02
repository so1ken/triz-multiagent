
package org.example;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.example.agent.ProblemAnalysisAgent;
import org.example.domain.AnalysisStatus;
import org.example.domain.ProblemAnalysis;
import org.example.validation.ProblemAnalysisValidator;

import java.time.Duration;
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

        String modelName = getEnv(
                "TRIZ_LLM_MODEL",
                null
        );

        if (modelName == null || modelName.isBlank()) {
            System.err.println(
                    "Не задана переменная TRIZ_LLM_MODEL."
            );
            return;
        }

        OpenAiChatModel model = OpenAiChatModel.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .modelName(modelName)
                .temperature(0.1)
                .responseFormat("json_object")
                .timeout(Duration.ofSeconds(120))
                .maxRetries(1)
                .build();

        ProblemAnalysisAgent agent =
                AiServices.create(ProblemAnalysisAgent.class, model);

        ProblemAnalysisValidator validator =
                new ProblemAnalysisValidator();

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.println("=== TRIZ Multi-Agent System ===");
            System.out.println("Введите описание инженерной проблемы:");

            String description = scanner.nextLine().trim();

            if (description.isEmpty()) {
                System.out.println(
                        "Описание проблемы не может быть пустым."
                );
                return;
            }

            System.out.println("\nВыполняется анализ проблемы...\n");

            ProblemAnalysis analysis;

            try {
                analysis = agent.analyze(description);
            } catch (RuntimeException exception) {
                System.err.println("Не удалось выполнить анализ.");
                System.err.println(
                        "Тип ошибки: " + exception.getClass().getSimpleName()
                );
                System.err.println(
                        "Подробности: " + exception.getMessage()
                );
                System.err.println(
                        "Проверьте доступность API, модель и настройки подключения."
                );
                return;
            }

            List<String> errors = validator.validate(analysis);

            if (!errors.isEmpty()) {
                System.err.println(
                        "Результат анализа не прошёл проверку:"
                );

                errors.forEach(error ->
                        System.err.println("- " + error)
                );

                return;
            }

            printAnalysis(analysis);
        }
    }

    private static void printAnalysis(ProblemAnalysis analysis) {

        System.out.println("=== Результат анализа ===");

        String statusText = switch (analysis.status()) {
            case READY_FOR_CONTRADICTION_ANALYSIS ->
                    "Готов к анализу противоречия";

            case NEEDS_CLARIFICATION ->
                    "Требуется уточнение";

            case OUT_OF_SCOPE ->
                    "Задача вне области применения";
        };

        System.out.println("Статус: " + statusText);
        System.out.println("Обоснование: " + analysis.statusReason());

        if (analysis.status() == AnalysisStatus.OUT_OF_SCOPE) {
            return;
        }

        System.out.println("\nТехническая система: "
                + analysis.technicalSystem());

        printValue("Назначение", analysis.purpose());
        printValue("Основная функция", analysis.mainFunction());
        printValue("Желаемое изменение", analysis.desiredChange());

        printValue(
                "Нежелательное последствие",
                analysis.undesiredConsequence()
        );

        printList("Компоненты", analysis.components());
        printList("Параметры", analysis.parameters());
        printList("Ограничения", analysis.constraints());
        printList("Установленные факты", analysis.explicitFacts());
        printList("Предположения", analysis.assumptions());
        printList(
                "Недостающая информация",
                analysis.missingInformation()
        );
    }

    private static void printValue(String title, String value) {
        if (value != null && !value.isBlank()) {
            System.out.println(title + ": " + value);
        }
    }

    private static void printList(String title, List<String> items) {

        System.out.println("\n" + title + ":");

        if (items.isEmpty()) {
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
