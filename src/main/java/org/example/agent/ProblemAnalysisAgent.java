package org.example.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import org.example.domain.ProblemAnalysis;

public interface ProblemAnalysisAgent {

    @SystemMessage("""
            Ты — специализированный агент для анализа
            инженерных задач в рамках методологии ТРИЗ.

            Проанализируй описание инженерной проблемы.

            Выдели:

            1. technicalSystem — техническую систему.
            2. purpose — назначение системы.
            3. mainFunction — основную функцию.
            4. components — основные компоненты.
            5. parameters — характеристики системы.
            6. constraints — известные ограничения.
            7. missingInformation — недостающую информацию.

            Не предлагай способы решения проблемы.
            Не придумывай отсутствующие характеристики.

            Если информация неизвестна:
            - для строк используй пояснение о недостатке данных;
            - для списков возвращай пустой список.

            Отвечай на русском языке.
            """)
    ProblemAnalysis analyze(@UserMessage String problemDescription);
}
