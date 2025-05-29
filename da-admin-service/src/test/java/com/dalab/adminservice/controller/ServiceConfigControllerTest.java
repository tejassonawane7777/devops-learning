package com.dalab.adminservice.controller;

import com.dalab.adminservice.dto.ServiceConfigDTO;
import com.dalab.adminservice.service.IServiceConfigService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.doNothing;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ServiceConfigController.class)
class ServiceConfigControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IServiceConfigService serviceConfigService;

    @Autowired
    private ObjectMapper objectMapper;

    private ServiceConfigDTO serviceConfigDTO;

    @BeforeEach
    void setUp() {
        serviceConfigDTO = ServiceConfigDTO.builder()
                .serviceId("test-service")
                .displayName("Test Service")
                .baseUrl("http://localhost:1234")
                .properties(Map.of("key1", "value1"))
                .enabled(true)
                .build();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllServiceConfigs_shouldReturnListOfConfigs() throws Exception {
        given(serviceConfigService.getAllServiceConfigs()).willReturn(Collections.singletonList(serviceConfigDTO));

        mockMvc.perform(get("/api/v1/admin/config/services"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].serviceId").value("test-service"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getServiceConfigById_whenExists_shouldReturnConfig() throws Exception {
        given(serviceConfigService.getServiceConfigById("test-service")).willReturn(Optional.of(serviceConfigDTO));

        mockMvc.perform(get("/api/v1/admin/config/services/test-service"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Test Service"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void getServiceConfigById_whenNotExists_shouldReturnNotFound() throws Exception {
        given(serviceConfigService.getServiceConfigById("unknown-service")).willReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/admin/config/services/unknown-service"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createServiceConfig_shouldReturnCreatedConfig() throws Exception {
        given(serviceConfigService.createServiceConfig(any(ServiceConfigDTO.class))).willReturn(serviceConfigDTO);

        mockMvc.perform(post("/api/v1/admin/config/services").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(serviceConfigDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.serviceId").value("test-service"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void updateServiceConfig_shouldReturnUpdatedConfig() throws Exception {
        ServiceConfigDTO updatedDTO = ServiceConfigDTO.builder().serviceId("test-service").displayName("Updated Name").build();
        given(serviceConfigService.updateServiceConfig(eq("test-service"), any(ServiceConfigDTO.class))).willReturn(updatedDTO);

        mockMvc.perform(put("/api/v1/admin/config/services/test-service").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updatedDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.displayName").value("Updated Name"));
    }
    
    @Test
    @WithMockUser(roles = "USER") // Non-admin user
    void createServiceConfig_whenUnauthorized_shouldReturnForbidden() throws Exception {
         mockMvc.perform(post("/api/v1/admin/config/services").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(serviceConfigDTO)))
                .andExpect(status().isForbidden());
    }
} 