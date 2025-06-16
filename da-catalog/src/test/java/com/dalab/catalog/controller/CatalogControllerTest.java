package com.dalab.catalog.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.dalab.catalog.client.rest.dto.AssetCreateRequest;
import com.dalab.catalog.client.rest.dto.AssetDetail;
import com.dalab.catalog.client.rest.dto.AssetSearchRequest;
import com.dalab.catalog.client.rest.dto.AssetSummary;
import com.dalab.catalog.client.rest.dto.BusinessMetadataRequest;
import com.dalab.catalog.client.rest.dto.LabelAssignmentRequest;
import com.dalab.catalog.client.rest.dto.LineageDetail;
import com.dalab.catalog.client.rest.dto.UsageAnalytics;
import com.dalab.catalog.common.model.Asset;
import com.dalab.catalog.common.model.BusinessMetadata;
import com.dalab.catalog.common.model.Label;
import com.dalab.catalog.common.model.enums.CloudProvider;
import com.dalab.catalog.common.model.enums.ServiceType;
import com.dalab.catalog.service.ICatalogService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(CatalogController.class)
@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
class CatalogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ICatalogService catalogService;

    @Autowired
    private ObjectMapper objectMapper;

    private Asset testAsset;
    private AssetSummary testAssetSummary;
    private AssetDetail testAssetDetail;
    private Label testLabel;
    private BusinessMetadata testBusinessMetadata;

    @BeforeEach
    void setUp() {
        // Create test asset
        testAsset = new Asset();
        testAsset.setId(1L);
        testAsset.setAssetUri("gs://test-bucket/data.csv");
        testAsset.setAssetName("Test Asset");
        testAsset.setCloudProvider(CloudProvider.GCP);
        testAsset.setServiceType(ServiceType.STORAGE);
        testAsset.setStatus("ACTIVE");
        testAsset.setDalabDiscoveredTs(LocalDateTime.now());
        testAsset.setDalabLastScannedTs(LocalDateTime.now());

        // Create test asset summary
        testAssetSummary = AssetSummary.builder()
            .assetId(1L)
            .assetUri("gs://test-bucket/data.csv")
            .assetName("Test Asset")
            .cloudProvider("GCP")
            .serviceType("STORAGE")
            .status("ACTIVE")
            .build();

        // Create test asset detail
        testAssetDetail = AssetDetail.builder()
            .assetId(1L)
            .assetUri("gs://test-bucket/data.csv")
            .assetName("Test Asset")
            .cloudProvider("GCP")
            .serviceType("STORAGE")
            .status("ACTIVE")
            .discoveredTs(LocalDateTime.now())
            .lastScannedTs(LocalDateTime.now())
            .build();

        // Create test label
        testLabel = new Label();
        testLabel.setId(1L);
        testLabel.setLabelName("PII");
        testLabel.setLabelCategory("COMPLIANCE");
        testLabel.setDescription("Personally Identifiable Information");

        // Create test business metadata
        testBusinessMetadata = new BusinessMetadata();
        testBusinessMetadata.setId(1L);
        testBusinessMetadata.setAssetId(1L);
        testBusinessMetadata.setBusinessOwner("John Doe");
        testBusinessMetadata.setDataSteward("Jane Smith");
        testBusinessMetadata.setDepartment("Engineering");
        testBusinessMetadata.setBusinessCriticality("HIGH");
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void createAsset_AsDataEngineer_ShouldSucceed() throws Exception {
        // Given
        AssetCreateRequest request = new AssetCreateRequest();
        request.setAssetUri("gs://test-bucket/new-data.csv");
        request.setAssetName("New Test Asset");
        request.setCloudProvider("GCP");
        request.setServiceType("STORAGE");

        when(catalogService.createAsset(any(AssetCreateRequest.class))).thenReturn(testAssetDetail);

        // When & Then
        mockMvc.perform(post("/api/v1/catalog/assets")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.assetId").value(1))
            .andExpect(jsonPath("$.assetUri").value("gs://test-bucket/data.csv"))
            .andExpect(jsonPath("$.assetName").value("Test Asset"));
    }

    @Test
    @WithMockUser(authorities = "ROLE_USER")
    void createAsset_AsUser_ShouldBeForbidden() throws Exception {
        // Given
        AssetCreateRequest request = new AssetCreateRequest();
        request.setAssetUri("gs://test-bucket/new-data.csv");
        request.setAssetName("New Test Asset");

        // When & Then
        mockMvc.perform(post("/api/v1/catalog/assets")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void getAllAssets_AsDataEngineer_ShouldSucceed() throws Exception {
        // Given
        List<AssetSummary> assetList = Arrays.asList(testAssetSummary);
        Page<AssetSummary> assetPage = new PageImpl<>(assetList, PageRequest.of(0, 20), 1);

        when(catalogService.getAllAssets(any(Pageable.class))).thenReturn(assetPage);

        // When & Then
        mockMvc.perform(get("/api/v1/catalog/assets")
                .param("page", "0")
                .param("size", "20"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].assetId").value(1))
            .andExpect(jsonPath("$.content[0].assetUri").value("gs://test-bucket/data.csv"))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void getAssetById_AsDataEngineer_ShouldSucceed() throws Exception {
        // Given
        when(catalogService.getAssetById(1L)).thenReturn(Optional.of(testAssetDetail));

        // When & Then
        mockMvc.perform(get("/api/v1/catalog/assets/{assetId}", 1))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.assetId").value(1))
            .andExpect(jsonPath("$.assetUri").value("gs://test-bucket/data.csv"))
            .andExpect(jsonPath("$.assetName").value("Test Asset"));
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void getAssetById_AssetNotFound_ShouldReturnNotFound() throws Exception {
        // Given
        when(catalogService.getAssetById(999L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/v1/catalog/assets/{assetId}", 999))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void searchAssets_AsDataEngineer_ShouldSucceed() throws Exception {
        // Given
        AssetSearchRequest searchRequest = new AssetSearchRequest();
        searchRequest.setQuery("test");
        searchRequest.setCloudProvider("GCP");
        searchRequest.setServiceType("STORAGE");

        List<AssetSummary> searchResults = Arrays.asList(testAssetSummary);
        Page<AssetSummary> searchPage = new PageImpl<>(searchResults, PageRequest.of(0, 20), 1);

        when(catalogService.searchAssets(any(AssetSearchRequest.class), any(Pageable.class)))
            .thenReturn(searchPage);

        // When & Then
        mockMvc.perform(post("/api/v1/catalog/assets/search")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchRequest))
                .param("page", "0")
                .param("size", "20"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].assetId").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void assignLabelToAsset_AsDataEngineer_ShouldSucceed() throws Exception {
        // Given
        LabelAssignmentRequest request = new LabelAssignmentRequest();
        request.setLabelId(1L);
        request.setConfidenceScore(0.95);
        request.setSource("MANUAL");

        when(catalogService.assignLabelToAsset(eq(1L), any(LabelAssignmentRequest.class)))
            .thenReturn(testAssetDetail);

        // When & Then
        mockMvc.perform(post("/api/v1/catalog/assets/{assetId}/labels", 1)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.assetId").value(1));
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void getAssetLineage_AsDataEngineer_ShouldSucceed() throws Exception {
        // Given
        LineageDetail lineageDetail = LineageDetail.builder()
            .assetId(1L)
            .assetUri("gs://test-bucket/data.csv")
            .assetName("Test Asset")
            .upstreamAssets(Arrays.asList())
            .downstreamAssets(Arrays.asList())
            .build();

        when(catalogService.getAssetLineage(1L)).thenReturn(Optional.of(lineageDetail));

        // When & Then
        mockMvc.perform(get("/api/v1/catalog/lineage/{assetId}", 1))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.assetId").value(1))
            .andExpect(jsonPath("$.assetUri").value("gs://test-bucket/data.csv"));
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void getAssetLineage_AssetNotFound_ShouldReturnNotFound() throws Exception {
        // Given
        when(catalogService.getAssetLineage(999L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/v1/catalog/lineage/{assetId}", 999))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void updateBusinessMetadata_AsDataEngineer_ShouldSucceed() throws Exception {
        // Given
        BusinessMetadataRequest request = new BusinessMetadataRequest();
        request.setBusinessOwner("John Doe");
        request.setDataSteward("Jane Smith");
        request.setDepartment("Engineering");
        request.setBusinessCriticality("HIGH");

        when(catalogService.updateBusinessMetadata(eq(1L), any(BusinessMetadataRequest.class)))
            .thenReturn(testBusinessMetadata);

        // When & Then
        mockMvc.perform(put("/api/v1/catalog/assets/{assetId}/business-metadata", 1)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.assetId").value(1))
            .andExpect(jsonPath("$.businessOwner").value("John Doe"));
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void getUsageAnalytics_AsDataEngineer_ShouldSucceed() throws Exception {
        // Given
        UsageAnalytics analytics = UsageAnalytics.builder()
            .assetId(1L)
            .assetUri("gs://test-bucket/data.csv")
            .accessCount(150)
            .lastAccessed(LocalDateTime.now())
            .accessFrequency("HIGH")
            .build();

        when(catalogService.getUsageAnalytics(1L)).thenReturn(Optional.of(analytics));

        // When & Then
        mockMvc.perform(get("/api/v1/catalog/assets/{assetId}/usage-analytics", 1))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.assetId").value(1))
            .andExpect(jsonPath("$.accessCount").value(150))
            .andExpect(jsonPath("$.accessFrequency").value("HIGH"));
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void getUsageAnalytics_AssetNotFound_ShouldReturnNotFound() throws Exception {
        // Given
        when(catalogService.getUsageAnalytics(999L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/v1/catalog/assets/{assetId}/usage-analytics", 999))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void deleteAsset_AsDataEngineer_ShouldSucceed() throws Exception {
        // Given
        when(catalogService.deleteAsset(1L)).thenReturn(true);

        // When & Then
        mockMvc.perform(delete("/api/v1/catalog/assets/{assetId}", 1)
                .with(csrf()))
            .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void deleteAsset_AssetNotFound_ShouldReturnNotFound() throws Exception {
        // Given
        when(catalogService.deleteAsset(999L)).thenReturn(false);

        // When & Then
        mockMvc.perform(delete("/api/v1/catalog/assets/{assetId}", 999)
                .with(csrf()))
            .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(authorities = "ROLE_USER")
    void deleteAsset_AsUser_ShouldBeForbidden() throws Exception {
        // When & Then
        mockMvc.perform(delete("/api/v1/catalog/assets/{assetId}", 1)
                .with(csrf()))
            .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void createAsset_InvalidRequest_ShouldReturnBadRequest() throws Exception {
        // Given
        AssetCreateRequest request = new AssetCreateRequest();
        // Missing required fields

        // When & Then
        mockMvc.perform(post("/api/v1/catalog/assets")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void searchAssets_InvalidSearchRequest_ShouldReturnBadRequest() throws Exception {
        // Given
        AssetSearchRequest searchRequest = new AssetSearchRequest();
        searchRequest.setQuery(""); // Empty query

        // When & Then
        mockMvc.perform(post("/api/v1/catalog/assets/search")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchRequest)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void assignLabelToAsset_InvalidLabelRequest_ShouldReturnBadRequest() throws Exception {
        // Given
        LabelAssignmentRequest request = new LabelAssignmentRequest();
        // Missing required fields

        // When & Then
        mockMvc.perform(post("/api/v1/catalog/assets/{assetId}/labels", 1)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(authorities = "ROLE_DATA_ENGINEER")
    void updateBusinessMetadata_InvalidRequest_ShouldReturnBadRequest() throws Exception {
        // Given
        BusinessMetadataRequest request = new BusinessMetadataRequest();
        // Missing required fields

        // When & Then
        mockMvc.perform(put("/api/v1/catalog/assets/{assetId}/business-metadata", 1)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest());
    }
} 