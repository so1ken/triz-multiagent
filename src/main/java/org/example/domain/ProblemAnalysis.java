package org.example.domain;

import java.util.List;

public record ProblemAnalysis(
        String technicalSystem,
        String purpose,
        String mainFunction,
        List<String> components,
        List<String> parameters,
        List<String> constraints,
        List<String> missingInformation
) {}
