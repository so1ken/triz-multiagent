package org.example.config;

import java.util.Map;

/** Runtime configuration for the single, LLM-backed execution mode. */
public final class AppConfig {

    private static final String DEFAULT_BASE_URL = "http://localhost:8000/v1";

    private final String baseUrl;
    private final String apiKey;
    private final String modelName;
    private final int timeoutSeconds;
    private final int maxRetries;
    private final int maxRevisionAttempts;

    private AppConfig(
            String baseUrl,
            String apiKey,
            String modelName,
            int timeoutSeconds,
            int maxRetries,
            int maxRevisionAttempts
    ) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.modelName = modelName;
        this.timeoutSeconds = timeoutSeconds;
        this.maxRetries = maxRetries;
        this.maxRevisionAttempts = maxRevisionAttempts;
    }

    public static AppConfig fromEnvironment(Map<String, String> environment) {
        String baseUrl = valueOrDefault(
                environment.get("TRIZ_LLM_BASE_URL"),
                DEFAULT_BASE_URL
        );
        String apiKey = required(environment, "TRIZ_LLM_API_KEY");
        String modelName = required(environment, "TRIZ_LLM_MODEL");

        int timeoutSeconds = integerValue(
                environment,
                "TRIZ_LLM_TIMEOUT_SECONDS",
                120,
                1,
                600
        );
        int maxRetries = integerValue(
                environment,
                "TRIZ_LLM_MAX_RETRIES",
                1,
                0,
                5
        );
        int maxRevisionAttempts = integerValue(
                environment,
                "TRIZ_MAX_REVISION_ATTEMPTS",
                1,
                0,
                3
        );

        return new AppConfig(
                baseUrl.trim(),
                apiKey.trim(),
                modelName.trim(),
                timeoutSeconds,
                maxRetries,
                maxRevisionAttempts
        );
    }

    private static String required(Map<String, String> environment, String name) {
        String value = environment.get(name);
        if (value == null || value.isBlank() || value.startsWith("YOUR_")) {
            throw new ConfigurationException(
                    "Не задана переменная окружения " + name + ". "
                            + "Укажите её в Run Configuration IntelliJ IDEA."
            );
        }
        return value;
    }

    private static String valueOrDefault(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }

    private static int integerValue(
            Map<String, String> environment,
            String name,
            int defaultValue,
            int minimum,
            int maximum
    ) {
        String rawValue = environment.get(name);
        if (rawValue == null || rawValue.isBlank()) {
            return defaultValue;
        }

        final int value;
        try {
            value = Integer.parseInt(rawValue.trim());
        } catch (NumberFormatException exception) {
            throw new ConfigurationException(
                    "Переменная " + name + " должна содержать целое число."
            );
        }

        if (value < minimum || value > maximum) {
            throw new ConfigurationException(
                    "Значение " + name + " должно находиться в диапазоне "
                            + minimum + ".." + maximum + "."
            );
        }
        return value;
    }

    public String baseUrl() {
        return baseUrl;
    }

    public String apiKey() {
        return apiKey;
    }

    public String modelName() {
        return modelName;
    }

    public int timeoutSeconds() {
        return timeoutSeconds;
    }

    public int maxRetries() {
        return maxRetries;
    }

    public int maxRevisionAttempts() {
        return maxRevisionAttempts;
    }
}
