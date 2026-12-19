package org.example.config;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppConfigTest {

    @Test
    void shouldRequireApiKeyAndModelName() {
        ConfigurationException exception = assertThrows(
                ConfigurationException.class,
                () -> AppConfig.fromEnvironment(Map.of())
        );
        assertEquals(true, exception.getMessage().contains("TRIZ_LLM_API_KEY"));
    }

    @Test
    void shouldRejectExamplePlaceholderAsRealApiKey() {
        Map<String, String> environment = Map.of(
                "TRIZ_LLM_API_KEY", "YOUR_API_KEY",
                "TRIZ_LLM_MODEL", "qwen-model"
        );
        assertThrows(
                ConfigurationException.class,
                () -> AppConfig.fromEnvironment(environment)
        );
    }

    @Test
    void shouldReadConnectionSettingsWithoutChangingSecrets() {
        Map<String, String> environment = Map.of(
                "TRIZ_LLM_BASE_URL", "http://localhost:8000/v1",
                "TRIZ_LLM_API_KEY", "test-token",
                "TRIZ_LLM_MODEL", "test-model",
                "TRIZ_LLM_TIMEOUT_SECONDS", "90",
                "TRIZ_MAX_REVISION_ATTEMPTS", "2"
        );

        AppConfig config = AppConfig.fromEnvironment(environment);

        assertEquals("http://localhost:8000/v1", config.baseUrl());
        assertEquals("test-token", config.apiKey());
        assertEquals("test-model", config.modelName());
        assertEquals(90, config.timeoutSeconds());
        assertEquals(2, config.maxRevisionAttempts());
    }
}
