package org.example;

import org.example.config.AppConfig;
import org.example.config.ConfigurationException;
import org.example.domain.ContradictionAnalysis;
import org.example.domain.CritiqueResult;
import org.example.domain.ProblemAnalysis;
import org.example.domain.SolutionProposal;
import org.example.domain.TrizRecommendation;
import org.example.domain.WorkflowResult;
import org.example.factory.AgentFactory;
import org.example.factory.AgentSet;
import org.example.workflow.TrizWorkflow;
import org.example.workflow.WorkflowException;

import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        final AppConfig config;
        try {
            config = AppConfig.fromEnvironment(System.getenv());
        } catch (ConfigurationException exception) {
            System.err.println("Не удалось запустить систему: " + exception.getMessage());
            System.err.println("Укажите необходимые переменные окружения в Run Configuration IntelliJ IDEA.");
            return;
        }

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            System.out.println("=== TRIZ Multi-Agent System ===");
            System.out.println("Подключение к LLM настроено. Введите описание инженерной проблемы:");
            if (!scanner.hasNextLine()) {
                System.err.println("Ввод не получен.");
                return;
            }

            String description = scanner.nextLine().trim();
            if (description.isEmpty()) {
                System.err.println("Описание инженерной проблемы не может быть пустым.");
                return;
            }

            AgentSet agents = AgentFactory.create(config);
            TrizWorkflow workflow = new TrizWorkflow(agents, config.maxRevisionAttempts());
            System.out.println("\nЗапуск последовательности LLM-агентов...\n");

            try {
                WorkflowResult result = workflow.run(description);
                printResult(result);
            } catch (WorkflowException exception) {
                System.err.println("Проверка результата одного из этапов не пройдена:");
                System.err.println(exception.getMessage());
            } catch (RuntimeException exception) {
                String details = exception.getMessage();
                if (details != null && details.contains(config.apiKey())) {
                    details = details.replace(config.apiKey(), "[СКРЫТО]");
                }
                System.err.println("Ошибка при обращении к LLM или выполнении сценария.");
                System.err.println("Тип: " + exception.getClass().getSimpleName());
                if (details != null && !details.isBlank()) {
                    System.err.println("Подробности: " + details);
                }
                System.err.println("Проверьте URL API, модель, ключ и доступность сервера.");
            }
        }
    }

    private static void printResult(WorkflowResult result) {
        System.out.println("=== Итог работы системы ===");
        System.out.println("Статус: " + result.status());
        System.out.println(result.message());
        System.out.println("Число доработок: " + result.revisionAttempts());

        printProblemAnalysis(result.problemAnalysis());
        printContradiction(result.contradictionAnalysis());
        printRecommendation(result.trizRecommendation());
        printSolutions(result.solutionSet());
        printCritique(result.critiqueResult());
    }

    private static void printProblemAnalysis(ProblemAnalysis analysis) {
        if (analysis == null) return;
        System.out.println("\n--- 1. Предварительный анализ ---");
        System.out.println("Статус: " + analysis.status());
        printValue("Техническая система", analysis.technicalSystem());
        printValue("Назначение", analysis.purpose());
        printValue("Основная функция", analysis.mainFunction());
        printValue("Желаемое изменение", analysis.desiredChange());
        printValue("Нежелательное последствие", analysis.undesiredConsequence());
        printList("Компоненты", analysis.components());
        printList("Параметры", analysis.parameters());
        printList("Ограничения", analysis.constraints());
        printList("Предположения", analysis.assumptions());
        printList("Недостающая информация", analysis.missingInformation());
    }

    private static void printContradiction(ContradictionAnalysis analysis) {
        if (analysis == null) return;
        System.out.println("\n--- 2. Анализ противоречия ---");
        System.out.println("Статус: " + analysis.status());
        System.out.println("Тип: " + analysis.type());
        printValue("Формулировка", analysis.formulation());
        printValue("Улучшаемый параметр", analysis.improvingParameter());
        printValue("Ухудшаемый параметр", analysis.worseningParameter());
        printValue("Физическое противоречие", analysis.physicalContradiction());
        printList("Вопросы для уточнения", analysis.clarificationQuestions());
    }

    private static void printRecommendation(TrizRecommendation recommendation) {
        if (recommendation == null) return;
        System.out.println("\n--- 3. Рекомендации ТРИЗ ---");
        System.out.println("Обоснование: " + recommendation.rationale());
        printList("Инструменты", recommendation.recommendedTools());
        printList("Изобретательские приёмы-кандидаты", recommendation.inventivePrinciples());
        printList("Принципы разделения", recommendation.separationPrinciples());
        printList("Ресурсы", recommendation.resourcesToUse());
        printList("Следующие шаги", recommendation.analysisSteps());
        printList("Оговорки", recommendation.caveats());
    }

    private static void printSolutions(org.example.domain.SolutionSet solutions) {
        if (solutions == null) return;
        System.out.println("\n--- 4. Варианты решений ---");
        System.out.println("Обобщение: " + solutions.summary());
        for (int i = 0; i < solutions.proposals().size(); i++) {
            SolutionProposal proposal = solutions.proposals().get(i);
            System.out.println("\nВариант " + (i + 1) + ": " + proposal.title());
            printValue("Идея", proposal.concept());
            printValue("Принцип работы", proposal.operatingPrinciple());
            printValue("Связь с противоречием", proposal.contradictionResolution());
            printList("Преимущества", proposal.benefits());
            printList("Риски", proposal.risks());
            printList("Что проверить инженеру", proposal.implementationQuestions());
        }
        printList("Общие предположения", solutions.assumptions());
        printList("Открытые вопросы", solutions.openQuestions());
    }

    private static void printCritique(CritiqueResult critique) {
        if (critique == null) return;
        System.out.println("\n--- 5. Критическая проверка ---");
        System.out.println("Статус: " + critique.status());
        System.out.println("Заключение: " + critique.summary());
        printList("Замечания", critique.issues());
        printList("Указания для доработки", critique.revisionInstructions());
    }

    private static void printValue(String title, String value) {
        if (value != null && !value.isBlank()) {
            System.out.println(title + ": " + value);
        }
    }

    private static void printList(String title, java.util.List<?> values) {
        if (values == null || values.isEmpty()) return;
        System.out.println(title + ":");
        values.forEach(value -> System.out.println("  - " + value));
    }
}
