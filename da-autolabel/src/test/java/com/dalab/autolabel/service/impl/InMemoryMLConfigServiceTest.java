package com.dalab.autolabel.service.impl;

import com.dalab.autolabel.client.rest.dto.MLConfigRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryMLConfigServiceTest {

    private InMemoryMLConfigServiceImpl mlConfigService;

    @BeforeEach
    void setUp() {
        mlConfigService = new InMemoryMLConfigServiceImpl();
    }

    @Test
    void getMlConfig_Initial_ShouldBeNull() {
        assertNull(mlConfigService.getMlConfig(), "Initial config should be null");
    }

    @Test
    void updateMlConfig_AndGetMlConfig_ShouldReturnUpdatedConfig() {
        MLConfigRequest newConfig = MLConfigRequest.builder()
                .providerType("OPENAI")
                .modelName("gpt-4")
                .apiKey("sk-123")
                .build();

        mlConfigService.updateMlConfig(newConfig);
        MLConfigRequest fetchedConfig = mlConfigService.getMlConfig();

        assertNotNull(fetchedConfig, "Fetched config should not be null after update");
        assertEquals("OPENAI", fetchedConfig.getProviderType());
        assertEquals("gpt-4", fetchedConfig.getModelName());
        assertEquals("sk-123", fetchedConfig.getApiKey());
    }

    @Test
    void updateMlConfig_WithNull_ShouldThrowIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> {
            mlConfigService.updateMlConfig(null);
        }, "Updating with null config should throw IllegalArgumentException");
    }
    
    @Test
    void updateMlConfig_MultipleUpdates_ShouldReflectLatest() {
        MLConfigRequest config1 = MLConfigRequest.builder().modelName("model1").build();
        MLConfigRequest config2 = MLConfigRequest.builder().modelName("model2").build();

        mlConfigService.updateMlConfig(config1);
        assertEquals("model1", mlConfigService.getMlConfig().getModelName());

        mlConfigService.updateMlConfig(config2);
        assertEquals("model2", mlConfigService.getMlConfig().getModelName());
    }
} 