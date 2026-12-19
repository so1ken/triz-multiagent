package org.example.workflow;

import org.example.agent.ContradictionAnalysisAgent;
import org.example.agent.CriticAgent;
import org.example.agent.ProblemAnalysisAgent;
import org.example.agent.SolutionGenerationAgent;
import org.example.agent.TrizRecommendationAgent;
import org.example.domain.AnalysisStatus;
import org.example.domain.ContradictionAnalysis;
import org.example.domain.ContradictionStatus;
import org.example.domain.ContradictionType;
import org.example.domain.CritiqueResult;
import org.example.domain.CritiqueStatus;
import org.example.domain.InventivePrinciple;
import org.example.domain.ProblemAnalysis;
import org.example.domain.SolutionProposal;
import org.example.domain.SolutionSet;
import org.example.domain.TrizRecommendation;
import org.example.domain.TrizTool;
import org.example.domain.WorkflowStatus;
import org.example.factory.AgentSet;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrizWorkflowTest {

    @Test
    void shouldRunAllAgentsAndReturnCompletedResult() {
        AtomicInteger reviewCalls = new AtomicInteger();
        AgentSet agents = agents(
                context -> new CritiqueResult(
                        CritiqueStatus.ACCEPTED,
                        "Варианты логичны и содержат ограничения.",
                        List.of(),
                        List.of()
                ),
                new AtomicInteger()
        );

        var result = new TrizWorkflow(agents, 1).run("Нужно повысить прочность без роста массы.");

        assertEquals(WorkflowStatus.COMPLETED, result.status());
        assertEquals(0, result.revisionAttempts());
    }

    @Test
    void shouldReviseWhenCriticRequestsChanges() {
        AtomicInteger reviewCalls = new AtomicInteger();
        AtomicInteger revisionCalls = new AtomicInteger();
        CriticAgent critic = context -> {
            if (reviewCalls.getAndIncrement() == 0) {
                return new CritiqueResult(
                        CritiqueStatus.REVISION_REQUIRED,
                        "Нужно точнее описать риски.",
                        List.of("Недостаточно раскрыты риски."),
                        List.of("Добавить проверяемые риски и вопросы для инженера.")
                );
            }
            return new CritiqueResult(
                    CritiqueStatus.ACCEPTED,
                    "Замечания устранены.",
                    List.of(),
                    List.of()
            );
        };

        AgentSet agents = agents(critic, revisionCalls);
        var result = new TrizWorkflow(agents, 1).run("Нужно повысить прочность без роста массы.");

        assertEquals(WorkflowStatus.COMPLETED, result.status());
        assertEquals(1, result.revisionAttempts());
        assertEquals(1, revisionCalls.get());
        assertEquals(2, reviewCalls.get());
    }

    @Test
    void shouldRequireExpertReviewWhenRevisionLimitIsReached() {
        CriticAgent critic = context -> new CritiqueResult(
                CritiqueStatus.REVISION_REQUIRED,
                "Остались замечания.",
                List.of("Риски требуют уточнения."),
                List.of("Уточнить ограничения и риски.")
        );
        AgentSet agents = agents(critic, new AtomicInteger());

        var result = new TrizWorkflow(agents, 0).run("Нужно повысить прочность без роста массы.");

        assertEquals(WorkflowStatus.REQUIRES_EXPERT_REVIEW, result.status());
        assertEquals(0, result.revisionAttempts());
    }

    private static AgentSet agents(CriticAgent critic, AtomicInteger revisionCalls) {
        ProblemAnalysis problem = new ProblemAnalysis(
                AnalysisStatus.READY_FOR_CONTRADICTION_ANALYSIS,
                "Исходных данных достаточно.",
                "Опорная конструкция",
                "Удержание нагрузки",
                "Обеспечение прочности",
                "Повысить прочность",
                "Не допустить роста массы",
                List.of("Основание", "Несущая часть"),
                List.of("Прочность", "Масса"),
                List.of(), List.of("Требуется повысить прочность"), List.of(), List.of()
        );
        ContradictionAnalysis contradiction = new ContradictionAnalysis(
                ContradictionStatus.IDENTIFIED,
                ContradictionType.TECHNICAL,
                "Повышение прочности приводит к росту массы.",
                "Прочность", "Масса", null,
                "Это следствие указано в описании.", List.of(), List.of()
        );
        TrizRecommendation recommendation = new TrizRecommendation(
                "Рекомендуется начать с анализа ресурсов.",
                List.of(TrizTool.RESOURCE_ANALYSIS, TrizTool.INVENTIVE_PRINCIPLES),
                List.of(new InventivePrinciple(1, "Дробление", "Проверить возможность распределения конструкции на элементы.")),
                List.of(), List.of("Свободный объём конструкции"),
                List.of("Проверить ресурсы", "Сравнить несколько принципов"), List.of()
        );

        ProblemAnalysisAgent problemAgent = description -> problem;
        ContradictionAnalysisAgent contradictionAgent = context -> contradiction;
        TrizRecommendationAgent recommendationAgent = context -> recommendation;
        SolutionGenerationAgent solutionAgent = new SolutionGenerationAgent() {
            @Override
            public SolutionSet generate(String context) {
                return sampleSolutions();
            }

            @Override
            public SolutionSet revise(String context) {
                revisionCalls.incrementAndGet();
                return sampleSolutions();
            }
        };

        return new AgentSet(
                problemAgent,
                contradictionAgent,
                recommendationAgent,
                solutionAgent,
                critic
        );
    }

    private static SolutionSet sampleSolutions() {
        SolutionProposal first = new SolutionProposal(
                "Распределённая несущая структура",
                "Изменить распределение материала по конструкции.",
                "Нагрузку воспринимают пространственно разнесённые элементы.",
                "Прочность повышается за счёт изменения геометрии, а не простого увеличения толщины.",
                List.of("Потенциальное снижение массы"),
                List.of("Требуется расчёт напряжений и устойчивости"),
                List.of("Проверить нагрузочные режимы"),
                List.of(TrizTool.RESOURCE_ANALYSIS)
        );
        SolutionProposal second = new SolutionProposal(
                "Локальное усиление",
                "Усилить только зоны концентрации нагрузки.",
                "Материал размещается в областях, где он даёт наибольший эффект.",
                "Рост прочности достигается локально без равномерного увеличения массы.",
                List.of("Возможность экономии материала"),
                List.of("Нужно определить зоны концентрации напряжений"),
                List.of("Провести расчёт и испытания"),
                List.of(TrizTool.FUNCTIONAL_ANALYSIS)
        );
        return new SolutionSet(
                "Два направления требуют расчётной проверки.",
                List.of(first, second),
                List.of("Геометрия пока не задана"),
                List.of("Нужны нагрузочные режимы и материал")
        );
    }
}
