package org.example.domain;

import dev.langchain4j.model.output.structured.Description;

@Description("Кандидат на применение одного из 40 приёмов разрешения противоречий ТРИЗ")
public record InventivePrinciple(
        @Description("Номер приёма от 1 до 40")
        int number,
        @Description("Название приёма")
        String name,
        @Description("Почему приём может подойти к данной задаче")
        String rationale
) {
    public InventivePrinciple {
        name = normalize(name);
        rationale = normalize(rationale);
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
