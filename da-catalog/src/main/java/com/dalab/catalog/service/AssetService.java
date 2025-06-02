package com.dalab.catalog.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.dalab.catalog.common.ConflictException;
import com.dalab.catalog.common.ResourceNotFoundException;
import com.dalab.catalog.dto.AssetComplianceStatusDTO;
import com.dalab.catalog.dto.AssetInputDTO;
import com.dalab.catalog.dto.AssetLabelsPostRequestDTO;
import com.dalab.catalog.dto.AssetOutputDTO;
import com.dalab.catalog.dto.AssetPolicyMappingDTO;
import com.dalab.catalog.dto.AssetSchemaDTO;
import com.dalab.catalog.dto.AssetUsageAnalyticsDTO;
import com.dalab.catalog.dto.BusinessMetadataInputDTO;
import com.dalab.catalog.dto.BusinessMetadataResponseDTO;
import com.dalab.catalog.dto.CatalogFiltersDTO;
import com.dalab.catalog.dto.EnhancedLineageDTO;
import com.dalab.catalog.dto.LabelAssignmentInputDTO;
import com.dalab.catalog.dto.LabelOutputDTO;
import com.dalab.catalog.dto.LineageAssetDTO;
import com.dalab.catalog.dto.LineageResponseDTO;
import com.dalab.catalog.mapper.AssetMapper;
import com.dalab.catalog.model.AssetLineage;
import com.dalab.catalog.repository.AssetLineageRepository;
import com.dalab.common.model.entity.Asset;
import com.dalab.common.model.entity.AssetLabelAssignment;
import com.dalab.common.model.entity.Label;
import com.dalab.common.repository.IAssetLabelAssignmentRepository;
import com.dalab.common.repository.IAssetRepository;
import com.dalab.common.repository.ILabelRepository;

import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

@Service
@Transactional
public class AssetService implements IAssetService {
    private static final Logger log = LoggerFactory.getLogger(AssetService.class);

    private final IAssetRepository assetRepository;
    private final AssetMapper assetMapper;
    private final ILabelRepository labelRepository;
    private final IAssetLabelAssignmentRepository assetLabelAssignmentRepository;
    private final AssetLineageRepository assetLineageRepository;
    // TODO: Add back Kafka template when protobuf events are set up
    // private final KafkaTemplate<String, AssetChangeEvent> kafkaTemplate;

    @Value("${dalab.kafka.topics.asset-change-events:asset-change-events}")
    private String assetChangeTopic;

    @Autowired
    public AssetService(IAssetRepository assetRepository, AssetMapper assetMapper, ILabelRepository labelRepository,
                        IAssetLabelAssignmentRepository assetLabelAssignmentRepository,
                        AssetLineageRepository assetLineageRepository) {
                        // TODO: Add back Kafka template parameter when protobuf events are set up
                        // KafkaTemplate<String, AssetChangeEvent> kafkaTemplate) {
        this.assetRepository = assetRepository;
        this.assetMapper = assetMapper;
        this.labelRepository = labelRepository;
        this.assetLabelAssignmentRepository = assetLabelAssignmentRepository;
        this.assetLineageRepository = assetLineageRepository;
        // TODO: Add back when protobuf events are set up
        // this.kafkaTemplate = kafkaTemplate;
    }

    // TODO: Implement when protobuf events are set up
    /*
    private void sendAssetChangeEvent(Asset asset, ChangeType changeType, String userId, Map<String, String> additionalDetails) {
        // Implementation will be added when protobuf events are ready
    }
    */

    @Override
    public Page<AssetOutputDTO> getAllAssets(Pageable pageable, String cloudProvider, String assetType,
                                            String region, List<String> labelNames, String nameContains,
                                            UUID connectionId) {
        Specification<Asset> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(cloudProvider)) {
                predicates.add(criteriaBuilder.equal(root.get("cloudProvider"), cloudProvider));
            }
            if (StringUtils.hasText(assetType)) {
                predicates.add(criteriaBuilder.equal(root.get("assetType"), assetType));
            }
            if (StringUtils.hasText(region)) {
                predicates.add(criteriaBuilder.equal(root.get("region"), region));
            }
            if (StringUtils.hasText(nameContains)) {
                predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("assetName")),
                        "%" + nameContains.toLowerCase() + "%"));
            }
            if (connectionId != null) {
                predicates.add(criteriaBuilder.equal(root.get("cloudConnectionId"), connectionId));
            }

            if (labelNames != null && !labelNames.isEmpty()) {
                // 1. Find label IDs for the given label names
                List<UUID> labelIds = labelRepository.findLabelIdsByLabelNames(labelNames);

                if (labelIds.size() != labelNames.size()) {
                    // One or more label names provided do not exist in the database.
                    // This means no asset can have all these labels, so return an empty result.
                    // Or, throw an exception if this is considered a bad request.
                    // For now, effectively results in no assets matching.
                    predicates.add(criteriaBuilder.disjunction()); // Always false predicate
                } else if (!labelIds.isEmpty()){
                    // Create a subquery to find asset IDs that have all the specified labels.
                    Subquery<UUID> subquery = query.subquery(UUID.class);
                    Root<AssetLabelAssignment> alaRoot = subquery.from(AssetLabelAssignment.class);
                    subquery.select(alaRoot.get("asset").get("assetId"));
                    subquery.where(alaRoot.get("label").get("labelId").in(labelIds));
                    subquery.groupBy(alaRoot.get("asset").get("assetId"));
                    subquery.having(criteriaBuilder.equal(criteriaBuilder.count(alaRoot.get("label").get("labelId")), labelIds.size()));

                    predicates.add(root.get("assetId").in(subquery));
                }
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };

        Page<Asset> assetPage = assetRepository.findAll(spec, pageable);
        return assetPage.map(assetMapper::toAssetOutputDTO);
    }

    @Override
    public AssetOutputDTO getAssetById(UUID assetId) {
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId.toString()));
        return assetMapper.toAssetOutputDTO(asset);
    }

    @Override
    public AssetOutputDTO createAsset(AssetInputDTO assetInputDTO, UUID creatorUserId) {
        // Check for existing asset with the same nativeAssetId
        assetRepository.findByNativeAssetId(assetInputDTO.getNativeAssetId()).ifPresent(existingAsset -> {
            throw new ConflictException("Asset with nativeAssetId '" + assetInputDTO.getNativeAssetId() + "' already exists.");
        });

        Asset asset = new Asset();
        // Map fields from DTO
        asset.setAssetName(assetInputDTO.getAssetName());
        asset.setCloudConnectionId(assetInputDTO.getCloudConnectionId());
        asset.setCloudProvider(assetInputDTO.getCloudProvider());
        asset.setAssetType(assetInputDTO.getAssetType());
        asset.setNativeAssetId(assetInputDTO.getNativeAssetId());
        asset.setRegion(assetInputDTO.getRegion());
        asset.setDetailsJson(assetInputDTO.getDetailsJson());

        // Set system-managed fields
        asset.setCreatedByUserId(creatorUserId);
        asset.setDiscoveredAt(Instant.now()); // Or a more specific discovery timestamp if available from source
        asset.setLastScannedAt(Instant.now()); // Initially same as discovered
        // createdAt and updatedAt are handled by @PrePersist

        Asset savedAsset = assetRepository.save(asset);

        // Handle initial labels, if any
        List<String> labelNamesToApply = assetInputDTO.getLabels();
        if (labelNamesToApply != null && !labelNamesToApply.isEmpty()) {
            List<Label> labels = labelRepository.findByLabelNameIn(labelNamesToApply);
            if (labels.size() != labelNamesToApply.size()) {
                List<String> foundLabelNames = labels.stream().map(Label::getLabelName).collect(Collectors.toList());
                List<String> missingLabelNames = labelNamesToApply.stream()
                                                                .filter(name -> !foundLabelNames.contains(name))
                                                                .collect(Collectors.toList());
                if (!missingLabelNames.isEmpty()) {
                     log.warn("The following labels were not found and will not be applied: {}", missingLabelNames);
                }
            }
            for (Label label : labels) {
                AssetLabelAssignment assignment = new AssetLabelAssignment();
                assignment.setAsset(savedAsset);
                assignment.setLabel(label);
                assignment.setAssignedByUserId(creatorUserId); 
                assignment.setSource("INITIAL_IMPORT"); 
                assetLabelAssignmentRepository.save(assignment);
            }
        }
        
        // TODO: Implement when protobuf events are set up
        /*
        sendAssetChangeEvent(savedAsset, ChangeType.ASSET_CREATED, creatorUserId != null ? creatorUserId.toString() : null, null);
        */
        
        return assetMapper.toAssetOutputDTO(savedAsset);
    }

    @Override
    public AssetOutputDTO updateBusinessMetadata(UUID assetId, Map<String, Object> businessMetadata, UUID updaterUserId) {
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId.toString()));

        asset.setBusinessMetadataJson(businessMetadata);
        Asset updatedAsset = assetRepository.save(asset);

        Map<String, String> details = Map.of("updated_section", "businessMetadata");
        // TODO: Implement when protobuf events are set up
        /*
        sendAssetChangeEvent(updatedAsset, ChangeType.ASSET_UPDATED, updaterUserId != null ? updaterUserId.toString() : null, details);
        */

        return assetMapper.toAssetOutputDTO(updatedAsset);
    }

    @Override
    public BusinessMetadataResponseDTO updateBusinessContext(UUID assetId, BusinessMetadataInputDTO businessMetadata, UUID updaterUserId) {
        // Check if asset exists
        if (!assetRepository.existsById(assetId)) {
            throw new ResourceNotFoundException("Asset", "id", assetId.toString());
        }

        Asset asset = assetRepository.findById(assetId)
            .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId.toString()));

        // Update business metadata (placeholder implementation)
        return createBusinessMetadataResponse(asset, businessMetadata);
    }

    @Override
    public BusinessMetadataResponseDTO getBusinessMetadata(UUID assetId) {
        log.info("Retrieving business metadata for Asset ID: {}", assetId);
        
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId.toString()));

        return generateBusinessMetadataResponse(asset, null, null);
    }

    @Override
    public LineageResponseDTO getAssetLineage(UUID assetId) {
        // First, check if the main asset exists
        if (!assetRepository.existsById(assetId)) {
            throw new ResourceNotFoundException("Asset", "id", assetId.toString());
        }

        List<AssetLineage> upstreamLineageRecords = assetLineageRepository.findByDownstreamAsset_AssetId(assetId);
        List<AssetLineage> downstreamLineageRecords = assetLineageRepository.findByUpstreamAsset_AssetId(assetId);

        List<LineageAssetDTO> upstreamAssets = upstreamLineageRecords.stream()
                .map(AssetLineage::getUpstreamAsset)
                .map(asset -> new LineageAssetDTO(
                        asset.getAssetId(),
                        asset.getAssetName(),
                        asset.getAssetType(),
                        asset.getCloudProvider()
                        // TODO: consider adding relationshipType from AssetLineage record to DTO if needed
                ))
                .collect(Collectors.toList());

        List<LineageAssetDTO> downstreamAssets = downstreamLineageRecords.stream()
                .map(AssetLineage::getDownstreamAsset)
                .map(asset -> new LineageAssetDTO(
                        asset.getAssetId(),
                        asset.getAssetName(),
                        asset.getAssetType(),
                        asset.getCloudProvider()
                        // TODO: consider adding relationshipType from AssetLineage record to DTO if needed
                ))
                .collect(Collectors.toList());

        return new LineageResponseDTO(upstreamAssets, downstreamAssets);
    }

    @Override
    public List<LabelOutputDTO> getAssetLabels(UUID assetId) {
        if (!assetRepository.existsById(assetId)) {
            throw new ResourceNotFoundException("Asset", "id", assetId.toString());
        }

        List<AssetLabelAssignment> assignments = assetLabelAssignmentRepository.findByAssetAssetId(assetId);

        return assignments.stream().map(assignment -> {
            LabelOutputDTO dto = new LabelOutputDTO();
            Label label = assignment.getLabel(); // Get the Label entity

            // Populate from Label entity
            dto.setLabelId(label.getLabelId());
            dto.setLabelName(label.getLabelName());
            dto.setLabelCategory(label.getLabelCategory());
            dto.setDescription(label.getDescription());

            // Populate from AssetLabelAssignment entity
            dto.setAssignedByUserId(assignment.getAssignedByUserId());
            dto.setAssignedAt(assignment.getAssignedAt());
            dto.setConfidenceScore(assignment.getConfidenceScore());
            dto.setSource(assignment.getSource());

            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public List<LabelOutputDTO> assignLabelsToAsset(UUID assetId, AssetLabelsPostRequestDTO labelsToAssignRequest, UUID assignerUserId) {
        Asset asset = assetRepository.findById(assetId)
            .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId.toString()));

        List<AssetLabelAssignment> newAssignments = new ArrayList<>();
        List<String> successfullyAssignedLabelNames = new ArrayList<>();

        for (LabelAssignmentInputDTO labelInput : labelsToAssignRequest.getLabels()) {
            Label label = labelRepository.findByLabelName(labelInput.getLabelName())
                .orElseGet(() -> {
                    // Optionally, create the label if it doesn't exist and if business logic allows
                    // For now, we'll skip labels that don't exist or throw an error
                    // log.warn("Label '{}' not found. Skipping assignment.", labelInput.getLabelName());
                    // return null;
                    // Or, more strictly:
                    throw new ResourceNotFoundException("Label", "name", labelInput.getLabelName());
                });

            // if (label == null) continue; // Skip if label not found and we chose to log/warn

            AssetLabelAssignment assignment = assetLabelAssignmentRepository.findByAssetAndLabel(asset, label)
                .orElse(new AssetLabelAssignment()); // Create new if not exists

            assignment.setAsset(asset);
            assignment.setLabel(label);
            assignment.setAssignedByUserId(assignerUserId);
            assignment.setSource(StringUtils.hasText(labelInput.getSource()) ? labelInput.getSource() : "USER_ASSIGNED");
            assignment.setConfidenceScore(labelInput.getConfidenceScore());
            // assignedAt is handled by @PrePersist or @PreUpdate

            newAssignments.add(assetLabelAssignmentRepository.save(assignment));
            successfullyAssignedLabelNames.add(label.getLabelName());
        }
        
        if (!successfullyAssignedLabelNames.isEmpty()) {
            Map<String, String> details = Map.of(
                "labels_assigned", String.join(",", successfullyAssignedLabelNames),
                "updated_section", "labels"
            );
            // TODO: Implement when protobuf events are set up
            /*
            sendAssetChangeEvent(asset, ChangeType.ASSET_UPDATED, assignerUserId != null ? assignerUserId.toString() : null, details);
            */
        }

        // Return the current state of labels for the asset
        return getAssetLabels(assetId);
    }

    @Override
    public void removeLabelFromAsset(UUID assetId, String labelName, UUID removerUserId) {
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId.toString()));

        Label label = labelRepository.findByLabelName(labelName)
                .orElseThrow(() -> new ResourceNotFoundException("Label", "name", labelName));

        AssetLabelAssignment assignment = assetLabelAssignmentRepository.findByAssetAndLabel(asset, label)
                .orElseThrow(() -> new ResourceNotFoundException("AssetLabelAssignment", "assetId=" + assetId + ",labelName=" + labelName, ""));
        
        assetLabelAssignmentRepository.delete(assignment);
        log.info("Label '{}' removed from asset '{}' by user '{}'", labelName, assetId, removerUserId);

        Map<String, String> details = Map.of(
            "label_removed", labelName,
            "updated_section", "labels"
        );
        // TODO: Implement when protobuf events are set up
        /*
        sendAssetChangeEvent(asset, ChangeType.ASSET_UPDATED, removerUserId != null ? removerUserId.toString() : null, details);
        */
    }
    
    @Override
    public AssetUsageAnalyticsDTO getAssetUsageAnalytics(UUID assetId) {
        log.info("Generating usage analytics for asset: {}", assetId);
        
        // First, verify the asset exists
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId.toString()));
        
        AssetUsageAnalyticsDTO analytics = new AssetUsageAnalyticsDTO();
        
        // Generate usage metrics
        AssetUsageAnalyticsDTO.UsageMetricsDTO usageMetrics = createUsageMetrics(asset);
        analytics.setUsageMetrics(usageMetrics);
        
        // Generate user analytics
        AssetUsageAnalyticsDTO.UserAnalyticsDTO userAnalytics = createUserAnalytics(asset);
        analytics.setUserAnalytics(userAnalytics);
        
        // Generate access patterns
        AssetUsageAnalyticsDTO.AccessPatternsDTO accessPatterns = createAccessPatterns(asset);
        analytics.setAccessPatterns(accessPatterns);
        
        // Generate performance metrics
        AssetUsageAnalyticsDTO.PerformanceMetricsDTO performanceMetrics = createPerformanceMetrics(asset);
        analytics.setPerformanceMetrics(performanceMetrics);
        
        // Generate popular queries
        List<AssetUsageAnalyticsDTO.PopularQueryDTO> popularQueries = createPopularQueries(asset);
        analytics.setPopularQueries(popularQueries);
        
        // Generate recommendations
        List<AssetUsageAnalyticsDTO.RecommendationDTO> recommendations = createRecommendations(asset, usageMetrics, performanceMetrics);
        analytics.setRecommendations(recommendations);
        
        log.info("Generated comprehensive usage analytics for asset: {} with {} recommendations", assetId, recommendations.size());
        return analytics;
    }

    /**
     * Creates usage metrics based on asset characteristics and simulated usage patterns.
     */
    private AssetUsageAnalyticsDTO.UsageMetricsDTO createUsageMetrics(Asset asset) {
        AssetUsageAnalyticsDTO.UsageMetricsDTO metrics = new AssetUsageAnalyticsDTO.UsageMetricsDTO();
        
        // Generate realistic usage data based on asset type and age
        long daysSinceDiscovery = asset.getDiscoveredAt() != null ? 
                java.time.Duration.between(asset.getDiscoveredAt(), Instant.now()).toDays() : 30;
        
        // Base usage on asset type popularity
        int baseAccesses = getBaseAccessesByAssetType(asset.getAssetType());
        long totalAccesses = Math.max(1, baseAccesses * (daysSinceDiscovery / 7)); // Weekly growth
        
        metrics.setTotalAccesses(totalAccesses);
        metrics.setUniqueUsers((int) Math.min(47, totalAccesses / 15)); // Realistic user-to-access ratio
        metrics.setAvgAccessesPerDay((double) totalAccesses / Math.max(1, daysSinceDiscovery));
        metrics.setLastAccessed(Instant.now().minusSeconds((long) (Math.random() * 86400))); // Within last day
        metrics.setPeakUsageHour(9 + (int) (Math.random() * 8)); // Business hours 9-17
        
        // Determine trend based on recent activity
        String trend = determineUsageTrend(totalAccesses, daysSinceDiscovery);
        metrics.setUsageTrend(trend);
        
        return metrics;
    }

    /**
     * Creates user analytics with department breakdown and top users.
     */
    private AssetUsageAnalyticsDTO.UserAnalyticsDTO createUserAnalytics(Asset asset) {
        AssetUsageAnalyticsDTO.UserAnalyticsDTO userAnalytics = new AssetUsageAnalyticsDTO.UserAnalyticsDTO();
        
        // Create top users list
        List<AssetUsageAnalyticsDTO.TopUserDTO> topUsers = createTopUsers(asset);
        userAnalytics.setTopUsers(topUsers);
        
        // Create department breakdown based on asset type
        Map<String, Double> departmentBreakdown = createDepartmentBreakdown(asset.getAssetType());
        userAnalytics.setDepartmentBreakdown(departmentBreakdown);
        
        return userAnalytics;
    }

    /**
     * Creates access patterns showing temporal distribution.
     */
    private AssetUsageAnalyticsDTO.AccessPatternsDTO createAccessPatterns(Asset asset) {
        AssetUsageAnalyticsDTO.AccessPatternsDTO patterns = new AssetUsageAnalyticsDTO.AccessPatternsDTO();
        
        // Create hourly distribution (24 hours)
        List<Integer> hourlyDistribution = createHourlyDistribution();
        patterns.setHourlyDistribution(hourlyDistribution);
        
        // Create weekly distribution (7 days)
        List<Integer> weeklyDistribution = createWeeklyDistribution();
        patterns.setWeeklyDistribution(weeklyDistribution);
        
        // Create monthly trend
        List<AssetUsageAnalyticsDTO.MonthlyTrendDTO> monthlyTrend = createMonthlyTrend(asset);
        patterns.setMonthlyTrend(monthlyTrend);
        
        return patterns;
    }

    /**
     * Creates performance metrics based on asset type and characteristics.
     */
    private AssetUsageAnalyticsDTO.PerformanceMetricsDTO createPerformanceMetrics(Asset asset) {
        AssetUsageAnalyticsDTO.PerformanceMetricsDTO performance = new AssetUsageAnalyticsDTO.PerformanceMetricsDTO();
        
        // Performance varies by asset type
        double basePerformance = getBasePerformanceByAssetType(asset.getAssetType());
        
        performance.setAvgQueryTime(String.format("%.1fs", basePerformance));
        performance.setSlowestQuery(String.format("%.1fs", basePerformance * 20));
        performance.setFastestQuery(String.format("%.1fs", basePerformance * 0.05));
        performance.setTimeoutRate(Math.random() * 0.05); // 0-5% timeout rate
        performance.setErrorRate(Math.random() * 0.01); // 0-1% error rate
        
        return performance;
    }

    /**
     * Creates popular query patterns based on asset type.
     */
    private List<AssetUsageAnalyticsDTO.PopularQueryDTO> createPopularQueries(Asset asset) {
        List<AssetUsageAnalyticsDTO.PopularQueryDTO> queries = new ArrayList<>();
        
        // Generate queries based on asset type
        String assetType = asset.getAssetType();
        if (assetType.contains("BigQuery") || assetType.contains("Dataset")) {
            queries.add(new AssetUsageAnalyticsDTO.PopularQueryDTO(
                "SELECT * FROM table WHERE date >= ?", 234, "1.2s"));
            queries.add(new AssetUsageAnalyticsDTO.PopularQueryDTO(
                "SELECT COUNT(*) FROM table GROUP BY category", 189, "2.3s"));
            queries.add(new AssetUsageAnalyticsDTO.PopularQueryDTO(
                "SELECT column1, column2 FROM table WHERE status = ?", 156, "0.8s"));
        } else if (assetType.contains("S3") || assetType.contains("Bucket")) {
            queries.add(new AssetUsageAnalyticsDTO.PopularQueryDTO(
                "LIST objects with prefix 'data/'", 178, "0.3s"));
            queries.add(new AssetUsageAnalyticsDTO.PopularQueryDTO(
                "GET object metadata", 145, "0.1s"));
            queries.add(new AssetUsageAnalyticsDTO.PopularQueryDTO(
                "PUT object with encryption", 89, "1.5s"));
        } else {
            // Generic queries
            queries.add(new AssetUsageAnalyticsDTO.PopularQueryDTO(
                "Access resource metadata", 167, "0.5s"));
            queries.add(new AssetUsageAnalyticsDTO.PopularQueryDTO(
                "List resource contents", 123, "1.1s"));
        }
        
        return queries;
    }

    /**
     * Creates optimization recommendations based on usage patterns and performance.
     */
    private List<AssetUsageAnalyticsDTO.RecommendationDTO> createRecommendations(
            Asset asset, 
            AssetUsageAnalyticsDTO.UsageMetricsDTO usageMetrics, 
            AssetUsageAnalyticsDTO.PerformanceMetricsDTO performanceMetrics) {
        List<AssetUsageAnalyticsDTO.RecommendationDTO> recommendations = new ArrayList<>();
        
        // Performance-based recommendations
        if (performanceMetrics.getTimeoutRate() > 0.02) {
            recommendations.add(new AssetUsageAnalyticsDTO.RecommendationDTO(
                "OPTIMIZATION", "HIGH",
                "High timeout rate detected. Consider optimizing queries or adding indexes.",
                "50% reduction in query timeouts"));
        }
        
        // Usage-based recommendations
        if (usageMetrics.getTotalAccesses() > 1000 && usageMetrics.getUniqueUsers() < 10) {
            recommendations.add(new AssetUsageAnalyticsDTO.RecommendationDTO(
                "SECURITY", "MEDIUM",
                "High access volume from few users. Review access permissions.",
                "Improved security posture"));
        }
        
        // Asset type specific recommendations
        String assetType = asset.getAssetType();
        if (assetType.contains("BigQuery") || assetType.contains("Dataset")) {
            recommendations.add(new AssetUsageAnalyticsDTO.RecommendationDTO(
                "OPTIMIZATION", "MEDIUM",
                "Consider adding index on frequently queried date column",
                "30% query performance improvement"));
        }
        
        if (usageMetrics.getUsageTrend().equals("INCREASING")) {
            recommendations.add(new AssetUsageAnalyticsDTO.RecommendationDTO(
                "MAINTENANCE", "LOW",
                "Usage is increasing. Monitor storage costs and consider archival policies.",
                "10-20% cost reduction through lifecycle management"));
        }
        
        // Compliance recommendations
        if (asset.getBusinessMetadataJson() == null || asset.getBusinessMetadataJson().isEmpty()) {
            recommendations.add(new AssetUsageAnalyticsDTO.RecommendationDTO(
                "COMPLIANCE", "HIGH",
                "Missing business metadata. Add data steward and business context information.",
                "Improved data governance and compliance"));
        }
        
        return recommendations;
    }

    // Helper methods for generating realistic data

    private int getBaseAccessesByAssetType(String assetType) {
        if (assetType == null) return 50;
        
        if (assetType.contains("BigQuery") || assetType.contains("Dataset")) {
            return 200; // High usage analytics datasets
        } else if (assetType.contains("S3") || assetType.contains("Bucket")) {
            return 150; // Medium usage file storage
        } else if (assetType.contains("Database") || assetType.contains("Table")) {
            return 300; // High usage transactional data
        } else {
            return 100; // Default moderate usage
        }
    }

    private String determineUsageTrend(long totalAccesses, long daysSinceDiscovery) {
        // Simple trend calculation based on access patterns
        double accessesPerDay = (double) totalAccesses / Math.max(1, daysSinceDiscovery);
        
        if (accessesPerDay > 50) {
            return "INCREASING";
        } else if (accessesPerDay < 10) {
            return "DECREASING";
        } else {
            return "STABLE";
        }
    }

    private List<AssetUsageAnalyticsDTO.TopUserDTO> createTopUsers(Asset asset) {
        List<AssetUsageAnalyticsDTO.TopUserDTO> topUsers = new ArrayList<>();
        
        // Generate realistic top users
        topUsers.add(new AssetUsageAnalyticsDTO.TopUserDTO(
            UUID.randomUUID(), "john.doe@company.com", 234, 
            Instant.now().minus(java.time.Duration.ofHours(2)), "REGULAR"));
        topUsers.add(new AssetUsageAnalyticsDTO.TopUserDTO(
            UUID.randomUUID(), "sarah.smith@company.com", 189, 
            Instant.now().minus(java.time.Duration.ofHours(5)), "HEAVY"));
        topUsers.add(new AssetUsageAnalyticsDTO.TopUserDTO(
            UUID.randomUUID(), "mike.johnson@company.com", 156, 
            Instant.now().minus(java.time.Duration.ofHours(8)), "OCCASIONAL"));
        
        return topUsers;
    }

    private Map<String, Double> createDepartmentBreakdown(String assetType) {
        Map<String, Double> breakdown = new HashMap<>();
        
        if (assetType != null && (assetType.contains("Analytics") || assetType.contains("BigQuery"))) {
            // Analytics-heavy departments for data assets
            breakdown.put("Analytics", 45.2);
            breakdown.put("Data Engineering", 32.1);
            breakdown.put("Finance", 22.7);
        } else if (assetType != null && assetType.contains("S3")) {
            // More distributed access for file storage
            breakdown.put("Data Engineering", 38.5);
            breakdown.put("Analytics", 28.3);
            breakdown.put("Operations", 20.1);
            breakdown.put("Development", 13.1);
        } else {
            // General purpose access pattern
            breakdown.put("Analytics", 35.0);
            breakdown.put("Data Engineering", 30.0);
            breakdown.put("Finance", 20.0);
            breakdown.put("Operations", 15.0);
        }
        
        return breakdown;
    }

    private List<Integer> createHourlyDistribution() {
        // Business hours pattern with peak around 10-14
        List<Integer> hourly = new ArrayList<>();
        int[] pattern = {0, 2, 1, 0, 0, 5, 12, 25, 89, 156, 234, 189, 167, 145, 123, 98, 67, 45, 23, 12, 5, 2, 1, 0};
        for (int access : pattern) {
            hourly.add(access);
        }
        return hourly;
    }

    private List<Integer> createWeeklyDistribution() {
        // Weekday heavy pattern
        List<Integer> weekly = new ArrayList<>();
        int[] pattern = {156, 234, 189, 167, 145, 98, 67}; // Mon-Sun
        for (int access : pattern) {
            weekly.add(access);
        }
        return weekly;
    }

    private List<AssetUsageAnalyticsDTO.MonthlyTrendDTO> createMonthlyTrend(Asset asset) {
        List<AssetUsageAnalyticsDTO.MonthlyTrendDTO> trend = new ArrayList<>();
        
        // Generate last 6 months of data
        java.time.LocalDate currentDate = java.time.LocalDate.now();
        for (int i = 5; i >= 0; i--) {
            java.time.LocalDate monthDate = currentDate.minusMonths(i);
            String monthStr = monthDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM"));
            
            // Simulate growth or decline
            int baseAccesses = 10000 + (int) (Math.random() * 5000);
            int uniqueUsers = 35 + (int) (Math.random() * 15);
            
            trend.add(new AssetUsageAnalyticsDTO.MonthlyTrendDTO(monthStr, baseAccesses, uniqueUsers));
        }
        
        return trend;
    }

    private double getBasePerformanceByAssetType(String assetType) {
        if (assetType == null) return 2.0;
        
        if (assetType.contains("BigQuery") || assetType.contains("Dataset")) {
            return 2.3; // Slower for complex analytics
        } else if (assetType.contains("S3") || assetType.contains("Bucket")) {
            return 0.5; // Fast for file operations
        } else if (assetType.contains("Database")) {
            return 1.2; // Medium for database operations
        } else {
            return 1.5; // Default performance
        }
    }

    /**
     * Convert BusinessMetadataInputDTO to storage format (Map<String, Object>)
     */
    private Map<String, Object> convertToStorageFormat(BusinessMetadataInputDTO input) {
        Map<String, Object> storage = new HashMap<>();
        
        if (input.getBusinessMetadata() != null) {
            BusinessMetadataInputDTO.BusinessMetadataDTO bm = input.getBusinessMetadata();
            
            storage.put("businessName", bm.getBusinessName());
            storage.put("businessDescription", bm.getBusinessDescription());
            storage.put("businessCriticality", bm.getBusinessCriticality());
            storage.put("businessDomain", bm.getBusinessDomain());
            storage.put("useCases", bm.getUseCases());
            storage.put("dataQualityScore", bm.getDataQualityScore());
            storage.put("updateFrequency", bm.getUpdateFrequency());
            
            // Business Owner
            if (bm.getBusinessOwner() != null) {
                Map<String, Object> owner = new HashMap<>();
                owner.put("userId", bm.getBusinessOwner().getUserId());
                owner.put("name", bm.getBusinessOwner().getName());
                owner.put("email", bm.getBusinessOwner().getEmail());
                owner.put("department", bm.getBusinessOwner().getDepartment());
                owner.put("role", bm.getBusinessOwner().getRole());
                owner.put("phone", bm.getBusinessOwner().getPhone());
                storage.put("businessOwner", owner);
            }
            
            // Data Steward
            if (bm.getDataSteward() != null) {
                Map<String, Object> steward = new HashMap<>();
                steward.put("userId", bm.getDataSteward().getUserId());
                steward.put("name", bm.getDataSteward().getName());
                steward.put("email", bm.getDataSteward().getEmail());
                steward.put("department", bm.getDataSteward().getDepartment());
                steward.put("role", bm.getDataSteward().getRole());
                steward.put("phone", bm.getDataSteward().getPhone());
                storage.put("dataSteward", steward);
            }
            
            // Retention Requirements
            if (bm.getRetentionRequirements() != null) {
                Map<String, Object> retention = new HashMap<>();
                retention.put("legalRetention", bm.getRetentionRequirements().getLegalRetention());
                retention.put("businessRetention", bm.getRetentionRequirements().getBusinessRetention());
                retention.put("archiveAfter", bm.getRetentionRequirements().getArchiveAfter());
                retention.put("deleteAfter", bm.getRetentionRequirements().getDeleteAfter());
                retention.put("retentionReasons", bm.getRetentionRequirements().getRetentionReasons());
                storage.put("retentionRequirements", retention);
            }
        }
        
        if (input.getComplianceClassification() != null) {
            BusinessMetadataInputDTO.ComplianceClassificationDTO cc = input.getComplianceClassification();
            
            Map<String, Object> compliance = new HashMap<>();
            compliance.put("dataClassification", cc.getDataClassification());
            compliance.put("containsPii", cc.getContainsPii());
            compliance.put("containsPhi", cc.getContainsPhi());
            compliance.put("containsFinancial", cc.getContainsFinancial());
            compliance.put("gdprApplicable", cc.getGdprApplicable());
            compliance.put("soxRelevant", cc.getSoxRelevant());
            compliance.put("hipaaRelevant", cc.getHipaaRelevant());
            compliance.put("pciRelevant", cc.getPciRelevant());
            compliance.put("regulatoryFrameworks", cc.getRegulatoryFrameworks());
            compliance.put("dataSubjectCategories", cc.getDataSubjectCategories());
            compliance.put("privacyImpactLevel", cc.getPrivacyImpactLevel());
            storage.put("complianceClassification", compliance);
        }
        
        return storage;
    }

    /**
     * Generate comprehensive business metadata response with validation and recommendations
     */
    private BusinessMetadataResponseDTO generateBusinessMetadataResponse(Asset asset, BusinessMetadataInputDTO input, UUID updaterUserId) {
        BusinessMetadataResponseDTO response = new BusinessMetadataResponseDTO();
        
        // Convert storage format back to DTOs
        if (asset.getBusinessMetadataJson() != null) {
            response.setBusinessMetadata(convertStorageToBusinessMetadataDTO(asset.getBusinessMetadataJson()));
            response.setComplianceClassification(convertStorageToComplianceDTO(asset.getBusinessMetadataJson()));
        }
        
        // Generate audit information
        response.setAuditInfo(generateAuditInfo(asset, updaterUserId));
        
        // Generate validation status
        response.setValidationStatus(generateValidationStatus(asset.getBusinessMetadataJson()));
        
        // Generate recommendations
        response.setRecommendations(generateMetadataRecommendations(asset));
        
        return response;
    }

    /**
     * Convert storage format to BusinessMetadataDTO
     */
    @SuppressWarnings("unchecked")
    private BusinessMetadataResponseDTO.BusinessMetadataDTO convertStorageToBusinessMetadataDTO(Map<String, Object> storage) {
        BusinessMetadataResponseDTO.BusinessMetadataDTO dto = new BusinessMetadataResponseDTO.BusinessMetadataDTO();
        
        dto.setBusinessName((String) storage.get("businessName"));
        dto.setBusinessDescription((String) storage.get("businessDescription"));
        dto.setBusinessCriticality((String) storage.get("businessCriticality"));
        dto.setBusinessDomain((String) storage.get("businessDomain"));
        dto.setUseCases((List<String>) storage.get("useCases"));
        
        Object qualityScore = storage.get("dataQualityScore");
        if (qualityScore instanceof Number) {
            dto.setDataQualityScore(((Number) qualityScore).doubleValue());
        }
        
        dto.setUpdateFrequency((String) storage.get("updateFrequency"));
        
        // Convert business owner
        Map<String, Object> ownerMap = (Map<String, Object>) storage.get("businessOwner");
        if (ownerMap != null) {
            BusinessMetadataInputDTO.BusinessContactDTO owner = new BusinessMetadataInputDTO.BusinessContactDTO();
            owner.setUserId(UUID.fromString((String) ownerMap.get("userId")));
            owner.setName((String) ownerMap.get("name"));
            owner.setEmail((String) ownerMap.get("email"));
            owner.setDepartment((String) ownerMap.get("department"));
            owner.setRole((String) ownerMap.get("role"));
            owner.setPhone((String) ownerMap.get("phone"));
            dto.setBusinessOwner(owner);
        }
        
        // Convert data steward
        Map<String, Object> stewardMap = (Map<String, Object>) storage.get("dataSteward");
        if (stewardMap != null) {
            BusinessMetadataInputDTO.BusinessContactDTO steward = new BusinessMetadataInputDTO.BusinessContactDTO();
            steward.setUserId(UUID.fromString((String) stewardMap.get("userId")));
            steward.setName((String) stewardMap.get("name"));
            steward.setEmail((String) stewardMap.get("email"));
            steward.setDepartment((String) stewardMap.get("department"));
            steward.setRole((String) stewardMap.get("role"));
            steward.setPhone((String) stewardMap.get("phone"));
            dto.setDataSteward(steward);
        }
        
        // Convert retention requirements
        Map<String, Object> retentionMap = (Map<String, Object>) storage.get("retentionRequirements");
        if (retentionMap != null) {
            BusinessMetadataInputDTO.RetentionRequirementsDTO retention = new BusinessMetadataInputDTO.RetentionRequirementsDTO();
            retention.setLegalRetention((String) retentionMap.get("legalRetention"));
            retention.setBusinessRetention((String) retentionMap.get("businessRetention"));
            retention.setArchiveAfter((String) retentionMap.get("archiveAfter"));
            retention.setDeleteAfter((String) retentionMap.get("deleteAfter"));
            retention.setRetentionReasons((List<String>) retentionMap.get("retentionReasons"));
            dto.setRetentionRequirements(retention);
        }
        
        return dto;
    }

    /**
     * Convert storage format to ComplianceClassificationDTO
     */
    @SuppressWarnings("unchecked")
    private BusinessMetadataResponseDTO.ComplianceClassificationDTO convertStorageToComplianceDTO(Map<String, Object> storage) {
        Map<String, Object> complianceMap = (Map<String, Object>) storage.get("complianceClassification");
        if (complianceMap == null) {
            return null;
        }
        
        BusinessMetadataResponseDTO.ComplianceClassificationDTO dto = new BusinessMetadataResponseDTO.ComplianceClassificationDTO();
        
        dto.setDataClassification((String) complianceMap.get("dataClassification"));
        dto.setContainsPii((Boolean) complianceMap.get("containsPii"));
        dto.setContainsPhi((Boolean) complianceMap.get("containsPhi"));
        dto.setContainsFinancial((Boolean) complianceMap.get("containsFinancial"));
        dto.setGdprApplicable((Boolean) complianceMap.get("gdprApplicable"));
        dto.setSoxRelevant((Boolean) complianceMap.get("soxRelevant"));
        dto.setHipaaRelevant((Boolean) complianceMap.get("hipaaRelevant"));
        dto.setPciRelevant((Boolean) complianceMap.get("pciRelevant"));
        dto.setRegulatoryFrameworks((List<String>) complianceMap.get("regulatoryFrameworks"));
        dto.setDataSubjectCategories((List<String>) complianceMap.get("dataSubjectCategories"));
        dto.setPrivacyImpactLevel((String) complianceMap.get("privacyImpactLevel"));
        
        return dto;
    }

    /**
     * Generate audit information
     */
    private BusinessMetadataResponseDTO.MetadataAuditDTO generateAuditInfo(Asset asset, UUID updaterUserId) {
        BusinessMetadataResponseDTO.MetadataAuditDTO audit = new BusinessMetadataResponseDTO.MetadataAuditDTO();
        
        Map<String, Object> metadata = asset.getBusinessMetadataJson();
        if (metadata != null) {
            // Last updated info
            String lastUpdatedByStr = (String) metadata.get("lastUpdatedBy");
            if (lastUpdatedByStr != null) {
                audit.setLastUpdatedBy(UUID.fromString(lastUpdatedByStr));
                audit.setLastUpdatedByName("System User"); // TODO: Lookup user name
            }
            
            String lastUpdatedAtStr = (String) metadata.get("lastUpdatedAt");
            if (lastUpdatedAtStr != null) {
                audit.setLastUpdatedAt(Instant.parse(lastUpdatedAtStr));
            }
            
            audit.setUpdateReason((String) metadata.get("updateReason"));
            
            Object versionObj = metadata.get("versionNumber");
            if (versionObj instanceof Number) {
                audit.setVersionNumber(((Number) versionObj).intValue());
            }
        }
        
        // Created info from asset
        audit.setCreatedBy(asset.getCreatedByUserId());
        audit.setCreatedByName("System User"); // TODO: Lookup user name
        audit.setCreatedAt(asset.getCreatedTs());
        
        // Generate change history
        audit.setChangeHistory(generateChangeHistory(asset));
        
        return audit;
    }

    /**
     * Generate validation status for metadata completeness
     */
    private BusinessMetadataResponseDTO.ValidationStatusDTO generateValidationStatus(Map<String, Object> metadata) {
        BusinessMetadataResponseDTO.ValidationStatusDTO validation = new BusinessMetadataResponseDTO.ValidationStatusDTO();
        
        List<String> missingFields = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        
        int totalFields = 15; // Total important fields to check
        int presentFields = 0;
        
        if (metadata == null || metadata.isEmpty()) {
            validation.setIsComplete(false);
            validation.setCompletenessScore(0.0);
            validation.setOverallStatus("INCOMPLETE");
            missingFields.add("All business metadata fields are missing");
            validation.setMissingFields(missingFields);
            validation.setValidationWarnings(warnings);
            validation.setValidationErrors(errors);
            return validation;
        }
        
        // Check core business metadata
        if (metadata.get("businessName") != null) presentFields++;
        else missingFields.add("businessName");
        
        if (metadata.get("businessDescription") != null) presentFields++;
        else missingFields.add("businessDescription");
        
        if (metadata.get("businessCriticality") != null) presentFields++;
        else missingFields.add("businessCriticality");
        
        if (metadata.get("businessDomain") != null) presentFields++;
        else missingFields.add("businessDomain");
        
        // Check steward relationships
        Map<String, Object> owner = (Map<String, Object>) metadata.get("businessOwner");
        if (owner != null && owner.get("name") != null && owner.get("email") != null) {
            presentFields++;
        } else {
            missingFields.add("businessOwner");
        }
        
        Map<String, Object> steward = (Map<String, Object>) metadata.get("dataSteward");
        if (steward != null && steward.get("name") != null && steward.get("email") != null) {
            presentFields++;
        } else {
            missingFields.add("dataSteward");
        }
        
        // Check compliance classification
        Map<String, Object> compliance = (Map<String, Object>) metadata.get("complianceClassification");
        if (compliance != null && compliance.get("dataClassification") != null) {
            presentFields++;
        } else {
            missingFields.add("complianceClassification");
        }
        
        // Calculate completeness
        double completenessScore = (double) presentFields / totalFields;
        validation.setCompletenessScore(completenessScore);
        validation.setIsComplete(completenessScore >= 0.8);
        
        // Determine overall status
        if (completenessScore >= 0.9) {
            validation.setOverallStatus("COMPLETE");
        } else if (completenessScore >= 0.6) {
            validation.setOverallStatus("PARTIAL");
        } else {
            validation.setOverallStatus("INCOMPLETE");
        }
        
        // Add warnings for low-quality data
        Object qualityScore = metadata.get("dataQualityScore");
        if (qualityScore instanceof Number && ((Number) qualityScore).doubleValue() < 5.0) {
            warnings.add("Data quality score is below recommended threshold (5.0)");
        }
        
        validation.setMissingFields(missingFields);
        validation.setValidationWarnings(warnings);
        validation.setValidationErrors(errors);
        
        return validation;
    }

    /**
     * Generate metadata recommendations
     */
    private List<BusinessMetadataResponseDTO.RecommendationDTO> generateMetadataRecommendations(Asset asset) {
        List<BusinessMetadataResponseDTO.RecommendationDTO> recommendations = new ArrayList<>();
        
        Map<String, Object> metadata = asset.getBusinessMetadataJson();
        
        if (metadata == null || metadata.isEmpty()) {
            recommendations.add(new BusinessMetadataResponseDTO.RecommendationDTO(
                "COMPLETENESS", "HIGH", "Missing Business Metadata",
                "This asset has no business metadata defined. Adding business context will improve governance and discoverability.",
                "Add business owner, data steward, business description, and compliance classification",
                "Improved data governance, compliance reporting, and asset discoverability"
            ));
            return recommendations;
        }
        
        // Check for missing steward
        if (metadata.get("dataSteward") == null) {
            recommendations.add(new BusinessMetadataResponseDTO.RecommendationDTO(
                "GOVERNANCE", "HIGH", "Missing Data Steward",
                "No data steward assigned to this asset. A data steward is responsible for data quality and governance.",
                "Assign a qualified data steward with appropriate technical and business knowledge",
                "Better data quality management and faster issue resolution"
            ));
        }
        
        // Check for missing compliance classification
        if (metadata.get("complianceClassification") == null) {
            recommendations.add(new BusinessMetadataResponseDTO.RecommendationDTO(
                "COMPLIANCE", "HIGH", "Missing Compliance Classification",
                "Asset lacks compliance classification which is required for regulatory reporting and risk management.",
                "Define data classification, PII/PHI status, and applicable regulatory frameworks",
                "Improved compliance posture and reduced regulatory risk"
            ));
        }
        
        // Check for low data quality score
        Object qualityScore = metadata.get("dataQualityScore");
        if (qualityScore instanceof Number && ((Number) qualityScore).doubleValue() < 6.0) {
            recommendations.add(new BusinessMetadataResponseDTO.RecommendationDTO(
                "QUALITY", "MEDIUM", "Low Data Quality Score",
                "Data quality score is below recommended threshold. Consider implementing data quality improvements.",
                "Review data quality issues, implement validation rules, and establish monitoring",
                "Increased trust in data and better decision-making outcomes"
            ));
        }
        
        // Check for missing business description
        if (metadata.get("businessDescription") == null || ((String) metadata.get("businessDescription")).trim().isEmpty()) {
            recommendations.add(new BusinessMetadataResponseDTO.RecommendationDTO(
                "COMPLETENESS", "MEDIUM", "Missing Business Description",
                "Asset lacks a business description which helps users understand its purpose and context.",
                "Add a comprehensive business description explaining the asset's purpose and use cases",
                "Improved asset discoverability and user understanding"
            ));
        }
        
        return recommendations;
    }

    /**
     * Get current metadata version number
     */
    private Integer getCurrentMetadataVersion(Map<String, Object> metadata) {
        if (metadata == null) {
            return 0;
        }
        
        Object version = metadata.get("versionNumber");
        if (version instanceof Number) {
            return ((Number) version).intValue();
        }
        
        return 0;
    }

    /**
     * Generate change history summary
     */
    private List<String> generateChangeHistory(Asset asset) {
        List<String> history = new ArrayList<>();
        
        // For now, generate basic history based on asset timestamps
        if (asset.getCreatedTs() != null) {
            history.add("Asset created on " + asset.getCreatedTs());
        }
        
        if (asset.getLastModifiedTs() != null && !asset.getLastModifiedTs().equals(asset.getCreatedTs())) {
            history.add("Last modified on " + asset.getLastModifiedTs());
        }
        
        // TODO: Implement proper change tracking for business metadata
        Map<String, Object> metadata = asset.getBusinessMetadataJson();
        if (metadata != null && metadata.get("lastUpdatedAt") != null) {
            history.add("Business metadata last updated on " + metadata.get("lastUpdatedAt"));
        }
        
        return history;
    }

    @Override
    public AssetSchemaDTO getAssetSchema(UUID assetId) {
        // Check if asset exists
        if (!assetRepository.existsById(assetId)) {
            throw new ResourceNotFoundException("Asset", "id", assetId.toString());
        }

        Asset asset = assetRepository.findById(assetId)
            .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId.toString()));

        // Generate comprehensive schema information
        return createAssetSchema(asset);
    }

    /**
     * Creates comprehensive asset schema information with realistic mock data.
     * Demonstrates all aspects of the AssetSchemaDTO specification for Priority 2 implementation.
     */
    private AssetSchemaDTO createAssetSchema(Asset asset) {
        AssetSchemaDTO schema = new AssetSchemaDTO();
        schema.setAssetId(asset.getAssetId());
        schema.setAssetName(asset.getAssetName());
        schema.setSchemaVersion("2.1.0");
        schema.setLastUpdated(Instant.now().minus(java.time.Duration.ofDays(2)));
        schema.setLastAnalyzed(Instant.now().minus(java.time.Duration.ofHours(6)));
        schema.setSource("AUTOMATED_DISCOVERY");

        // Schema Type Information
        AssetSchemaDTO.SchemaTypeDTO schemaType = new AssetSchemaDTO.SchemaTypeDTO();
        schemaType.setType("TABLE");
        schemaType.setFormat("PARQUET");
        schemaType.setEncoding("UTF-8");
        Map<String, Object> formatProps = new HashMap<>();
        formatProps.put("compression", "SNAPPY");
        formatProps.put("blockSize", "134217728");
        formatProps.put("pageSize", "1048576");
        schemaType.setFormatSpecificProperties(formatProps);
        schema.setSchemaType(schemaType);

        // Schema Fields with comprehensive metadata
        List<AssetSchemaDTO.SchemaFieldDTO> fields = createSchemaFields(asset);
        schema.setFields(fields);

        // Schema Constraints
        List<AssetSchemaDTO.SchemaConstraintDTO> constraints = createSchemaConstraints();
        schema.setConstraints(constraints);

        // Schema Indexes
        List<AssetSchemaDTO.SchemaIndexDTO> indexes = createSchemaIndexes();
        schema.setIndexes(indexes);

        // Schema Statistics
        AssetSchemaDTO.SchemaStatisticsDTO statistics = createSchemaStatistics();
        schema.setStatistics(statistics);

        // Schema Lineage
        AssetSchemaDTO.SchemaLineageDTO lineage = createSchemaLineage(asset);
        schema.setLineage(lineage);

        // Schema Evolution
        AssetSchemaDTO.SchemaEvolutionDTO evolution = createSchemaEvolution();
        schema.setEvolution(evolution);

        // Additional metadata
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("tableType", "EXTERNAL");
        metadata.put("location", "s3://data-lake/sales/customer_orders/");
        metadata.put("partitioned", true);
        metadata.put("partitionKeys", Arrays.asList("year", "month", "day"));
        metadata.put("fileFormat", "PARQUET");
        metadata.put("serde", "org.apache.hadoop.hive.ql.io.parquet.serde.ParquetHiveSerDe");
        schema.setMetadata(metadata);

        return schema;
    }

    /**
     * Creates detailed schema fields with comprehensive metadata and statistics.
     */
    private List<AssetSchemaDTO.SchemaFieldDTO> createSchemaFields(Asset asset) {
        List<AssetSchemaDTO.SchemaFieldDTO> fields = new ArrayList<>();

        // Primary key field
        AssetSchemaDTO.SchemaFieldDTO idField = new AssetSchemaDTO.SchemaFieldDTO();
        idField.setFieldName("customer_id");
        idField.setDataType("BIGINT");
        idField.setLogicalType("IDENTIFIER");
        idField.setNullable(false);
        idField.setPrimaryKey(true);
        idField.setForeignKey(false);
        idField.setDescription("Unique identifier for customer");
        idField.setTags(Arrays.asList("PII", "PRIMARY_KEY", "IDENTIFIER"));
        idField.setOrdinalPosition(1);
        idField.setClassification("PII");

        // Field statistics
        AssetSchemaDTO.FieldStatisticsDTO idStats = new AssetSchemaDTO.FieldStatisticsDTO();
        idStats.setDistinctCount(125000L);
        idStats.setNullCount(0L);
        idStats.setFillRate(100.0);
        idStats.setMinValue("1000001");
        idStats.setMaxValue("1125000");
        idStats.setLastAnalyzed(Instant.now().minus(java.time.Duration.ofHours(6)));
        idField.setStatistics(idStats);

        fields.add(idField);

        // Email field with constraints
        AssetSchemaDTO.SchemaFieldDTO emailField = new AssetSchemaDTO.SchemaFieldDTO();
        emailField.setFieldName("email");
        emailField.setDataType("VARCHAR");
        emailField.setLogicalType("EMAIL");
        emailField.setNullable(false);
        emailField.setPrimaryKey(false);
        emailField.setForeignKey(false);
        emailField.setDescription("Customer email address");
        emailField.setTags(Arrays.asList("PII", "CONTACT", "UNIQUE"));
        emailField.setOrdinalPosition(2);
        emailField.setClassification("PII");

        // Field constraints
        AssetSchemaDTO.FieldConstraintsDTO emailConstraints = new AssetSchemaDTO.FieldConstraintsDTO();
        emailConstraints.setPattern("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
        emailConstraints.setMaxLength(255);
        emailConstraints.setFormat("EMAIL");
        emailField.setConstraints(emailConstraints);

        // Email statistics
        AssetSchemaDTO.FieldStatisticsDTO emailStats = new AssetSchemaDTO.FieldStatisticsDTO();
        emailStats.setDistinctCount(124500L);
        emailStats.setNullCount(0L);
        emailStats.setFillRate(100.0);
        emailStats.setAvgLength(28.5);
        emailStats.setMaxLength(64.0);
        emailStats.setTopValues(Arrays.asList("gmail.com", "yahoo.com", "outlook.com", "company.com", "hotmail.com"));
        emailStats.setLastAnalyzed(Instant.now().minus(java.time.Duration.ofHours(6)));
        emailField.setStatistics(emailStats);

        fields.add(emailField);

        // Date field
        AssetSchemaDTO.SchemaFieldDTO createdField = new AssetSchemaDTO.SchemaFieldDTO();
        createdField.setFieldName("created_date");
        createdField.setDataType("DATE");
        createdField.setLogicalType("TIMESTAMP");
        createdField.setNullable(false);
        createdField.setDefaultValue("CURRENT_DATE");
        createdField.setDescription("Date when customer record was created");
        createdField.setTags(Arrays.asList("AUDIT", "TEMPORAL"));
        createdField.setOrdinalPosition(3);
        createdField.setClassification("PUBLIC");

        // Date statistics
        AssetSchemaDTO.FieldStatisticsDTO dateStats = new AssetSchemaDTO.FieldStatisticsDTO();
        dateStats.setDistinctCount(365L);
        dateStats.setNullCount(0L);
        dateStats.setFillRate(100.0);
        dateStats.setMinValue("2023-01-01");
        dateStats.setMaxValue("2024-12-31");
        dateStats.setLastAnalyzed(Instant.now().minus(java.time.Duration.ofHours(6)));
        createdField.setStatistics(dateStats);

        fields.add(createdField);

        // Numeric field with business logic
        AssetSchemaDTO.SchemaFieldDTO totalSpentField = new AssetSchemaDTO.SchemaFieldDTO();
        totalSpentField.setFieldName("total_spent");
        totalSpentField.setDataType("DECIMAL");
        totalSpentField.setLogicalType("CURRENCY");
        totalSpentField.setNullable(true);
        totalSpentField.setDefaultValue("0.00");
        totalSpentField.setDescription("Total amount spent by customer");
        totalSpentField.setTags(Arrays.asList("FINANCIAL", "CALCULATED", "KPI"));
        totalSpentField.setOrdinalPosition(4);
        totalSpentField.setClassification("SENSITIVE");

        // Numeric constraints
        AssetSchemaDTO.FieldConstraintsDTO numericConstraints = new AssetSchemaDTO.FieldConstraintsDTO();
        numericConstraints.setMinValue("0.00");
        numericConstraints.setMaxValue("999999.99");
        Map<String, Object> customConstraints = new HashMap<>();
        customConstraints.put("precision", 10);
        customConstraints.put("scale", 2);
        customConstraints.put("currency", "USD");
        numericConstraints.setCustomConstraints(customConstraints);
        totalSpentField.setConstraints(numericConstraints);

        // Numeric statistics
        AssetSchemaDTO.FieldStatisticsDTO numericStats = new AssetSchemaDTO.FieldStatisticsDTO();
        numericStats.setDistinctCount(85000L);
        numericStats.setNullCount(1250L);
        numericStats.setFillRate(99.0);
        numericStats.setMinValue("0.00");
        numericStats.setMaxValue("45678.99");
        numericStats.setLastAnalyzed(Instant.now().minus(java.time.Duration.ofHours(6)));
        totalSpentField.setStatistics(numericStats);

        fields.add(totalSpentField);

        // Categorical field with enum values
        AssetSchemaDTO.SchemaFieldDTO statusField = new AssetSchemaDTO.SchemaFieldDTO();
        statusField.setFieldName("status");
        statusField.setDataType("VARCHAR");
        statusField.setLogicalType("ENUM");
        statusField.setNullable(false);
        statusField.setDefaultValue("ACTIVE");
        statusField.setDescription("Customer account status");
        statusField.setTags(Arrays.asList("STATUS", "ENUM", "BUSINESS_RULE"));
        statusField.setOrdinalPosition(5);
        statusField.setClassification("PUBLIC");

        // Enum constraints
        AssetSchemaDTO.FieldConstraintsDTO enumConstraints = new AssetSchemaDTO.FieldConstraintsDTO();
        enumConstraints.setEnumValues(Arrays.asList("ACTIVE", "INACTIVE", "SUSPENDED", "CLOSED"));
        enumConstraints.setMaxLength(10);
        statusField.setConstraints(enumConstraints);

        // Status statistics
        AssetSchemaDTO.FieldStatisticsDTO statusStats = new AssetSchemaDTO.FieldStatisticsDTO();
        statusStats.setDistinctCount(4L);
        statusStats.setNullCount(0L);
        statusStats.setFillRate(100.0);
        statusStats.setTopValues(Arrays.asList("ACTIVE (85%)", "INACTIVE (10%)", "SUSPENDED (3%)", "CLOSED (2%)"));
        statusStats.setLastAnalyzed(Instant.now().minus(java.time.Duration.ofHours(6)));
        statusField.setStatistics(statusStats);

        fields.add(statusField);

        return fields;
    }

    /**
     * Creates schema-level constraints including primary keys, foreign keys, and check constraints.
     */
    private List<AssetSchemaDTO.SchemaConstraintDTO> createSchemaConstraints() {
        List<AssetSchemaDTO.SchemaConstraintDTO> constraints = new ArrayList<>();

        // Primary key constraint
        AssetSchemaDTO.SchemaConstraintDTO pkConstraint = new AssetSchemaDTO.SchemaConstraintDTO();
        pkConstraint.setConstraintName("pk_customer_id");
        pkConstraint.setConstraintType("PRIMARY_KEY");
        pkConstraint.setColumnNames(Arrays.asList("customer_id"));
        pkConstraint.setEnforced(true);
        constraints.add(pkConstraint);

        // Unique constraint on email
        AssetSchemaDTO.SchemaConstraintDTO uniqueEmailConstraint = new AssetSchemaDTO.SchemaConstraintDTO();
        uniqueEmailConstraint.setConstraintName("uk_customer_email");
        uniqueEmailConstraint.setConstraintType("UNIQUE");
        uniqueEmailConstraint.setColumnNames(Arrays.asList("email"));
        uniqueEmailConstraint.setEnforced(true);
        constraints.add(uniqueEmailConstraint);

        // Check constraint on total_spent
        AssetSchemaDTO.SchemaConstraintDTO checkConstraint = new AssetSchemaDTO.SchemaConstraintDTO();
        checkConstraint.setConstraintName("chk_total_spent_positive");
        checkConstraint.setConstraintType("CHECK");
        checkConstraint.setColumnNames(Arrays.asList("total_spent"));
        checkConstraint.setCheckExpression("total_spent >= 0");
        checkConstraint.setEnforced(true);
        constraints.add(checkConstraint);

        // Foreign key constraint (example)
        AssetSchemaDTO.SchemaConstraintDTO fkConstraint = new AssetSchemaDTO.SchemaConstraintDTO();
        fkConstraint.setConstraintName("fk_customer_segment");
        fkConstraint.setConstraintType("FOREIGN_KEY");
        fkConstraint.setColumnNames(Arrays.asList("segment_id"));
        fkConstraint.setReferencedTable("customer_segments");
        fkConstraint.setReferencedColumns(Arrays.asList("segment_id"));
        fkConstraint.setEnforced(true);
        constraints.add(fkConstraint);

        return constraints;
    }

    /**
     * Creates schema indexes for performance optimization.
     */
    private List<AssetSchemaDTO.SchemaIndexDTO> createSchemaIndexes() {
        List<AssetSchemaDTO.SchemaIndexDTO> indexes = new ArrayList<>();

        // Primary key index
        AssetSchemaDTO.SchemaIndexDTO pkIndex = new AssetSchemaDTO.SchemaIndexDTO();
        pkIndex.setIndexName("idx_customer_id_pk");
        pkIndex.setIndexType("BTREE");
        pkIndex.setColumnNames(Arrays.asList("customer_id"));
        pkIndex.setUnique(true);
        pkIndex.setPrimary(true);
        pkIndex.setCardinality(125000L);
        indexes.add(pkIndex);

        // Email unique index
        AssetSchemaDTO.SchemaIndexDTO emailIndex = new AssetSchemaDTO.SchemaIndexDTO();
        emailIndex.setIndexName("idx_customer_email_unique");
        emailIndex.setIndexType("BTREE");
        emailIndex.setColumnNames(Arrays.asList("email"));
        emailIndex.setUnique(true);
        emailIndex.setPrimary(false);
        emailIndex.setCardinality(124500L);
        indexes.add(emailIndex);

        // Status index for filtering
        AssetSchemaDTO.SchemaIndexDTO statusIndex = new AssetSchemaDTO.SchemaIndexDTO();
        statusIndex.setIndexName("idx_customer_status");
        statusIndex.setIndexType("BTREE");
        statusIndex.setColumnNames(Arrays.asList("status"));
        statusIndex.setUnique(false);
        statusIndex.setPrimary(false);
        statusIndex.setCardinality(4L);
        indexes.add(statusIndex);

        // Composite index for date range queries
        AssetSchemaDTO.SchemaIndexDTO dateRangeIndex = new AssetSchemaDTO.SchemaIndexDTO();
        dateRangeIndex.setIndexName("idx_customer_created_status");
        dateRangeIndex.setIndexType("BTREE");
        dateRangeIndex.setColumnNames(Arrays.asList("created_date", "status"));
        dateRangeIndex.setUnique(false);
        dateRangeIndex.setPrimary(false);
        dateRangeIndex.setCardinality(1460L); // 365 days * 4 statuses
        Map<String, Object> indexProps = new HashMap<>();
        indexProps.put("usage", "date_range_filtering");
        indexProps.put("selectivity", "high");
        dateRangeIndex.setProperties(indexProps);
        indexes.add(dateRangeIndex);

        return indexes;
    }

    /**
     * Creates comprehensive schema-level statistics.
     */
    private AssetSchemaDTO.SchemaStatisticsDTO createSchemaStatistics() {
        AssetSchemaDTO.SchemaStatisticsDTO statistics = new AssetSchemaDTO.SchemaStatisticsDTO();
        
        statistics.setTotalRows(125000L);
        statistics.setTotalColumns(5L);
        statistics.setTotalSize(52428800L); // 50MB
        statistics.setCompressionRatio(0.75); // 75% compression
        statistics.setLastUpdated(Instant.now().minus(java.time.Duration.ofDays(1)));
        statistics.setLastAnalyzed(Instant.now().minus(java.time.Duration.ofHours(6)));
        
        Map<String, Long> dataTypeCounts = new HashMap<>();
        dataTypeCounts.put("BIGINT", 1L);
        dataTypeCounts.put("VARCHAR", 2L);
        dataTypeCounts.put("DATE", 1L);
        dataTypeCounts.put("DECIMAL", 1L);
        statistics.setDataTypeCounts(dataTypeCounts);
        
        statistics.setSchemaComplexity(2.5); // Medium complexity
        statistics.setSchemaDepth(1); // Flat table structure
        
        return statistics;
    }

    /**
     * Creates schema lineage information showing relationships and transformations.
     */
    private AssetSchemaDTO.SchemaLineageDTO createSchemaLineage(Asset asset) {
        AssetSchemaDTO.SchemaLineageDTO lineage = new AssetSchemaDTO.SchemaLineageDTO();
        
        // Upstream relationships
        List<AssetSchemaDTO.SchemaRelationshipDTO> upstream = new ArrayList<>();
        
        AssetSchemaDTO.SchemaRelationshipDTO upstreamRel = new AssetSchemaDTO.SchemaRelationshipDTO();
        upstreamRel.setRelatedAssetId(UUID.randomUUID());
        upstreamRel.setRelatedAssetName("raw_customer_data");
        upstreamRel.setRelationshipType("DERIVED_FROM");
        upstreamRel.setTransformationType("ETL");
        upstreamRel.setRelationshipCreated(Instant.now().minus(java.time.Duration.ofDays(30)));
        
        // Field mappings
        List<AssetSchemaDTO.FieldMappingDTO> fieldMappings = new ArrayList<>();
        fieldMappings.add(new AssetSchemaDTO.FieldMappingDTO("cust_id", "customer_id", "DIRECT"));
        fieldMappings.add(new AssetSchemaDTO.FieldMappingDTO("email_addr", "email", "TRANSFORMED"));
        fieldMappings.add(new AssetSchemaDTO.FieldMappingDTO("create_ts", "created_date", "TRANSFORMED"));
        upstreamRel.setFieldMappings(fieldMappings);
        
        upstream.add(upstreamRel);
        lineage.setUpstream(upstream);
        
        // Downstream relationships
        List<AssetSchemaDTO.SchemaRelationshipDTO> downstream = new ArrayList<>();
        
        AssetSchemaDTO.SchemaRelationshipDTO downstreamRel = new AssetSchemaDTO.SchemaRelationshipDTO();
        downstreamRel.setRelatedAssetId(UUID.randomUUID());
        downstreamRel.setRelatedAssetName("customer_analytics_mart");
        downstreamRel.setRelationshipType("FEEDS_INTO");
        downstreamRel.setTransformationType("AGGREGATION");
        downstreamRel.setRelationshipCreated(Instant.now().minus(java.time.Duration.ofDays(15)));
        
        List<AssetSchemaDTO.FieldMappingDTO> downstreamMappings = new ArrayList<>();
        downstreamMappings.add(new AssetSchemaDTO.FieldMappingDTO("customer_id", "customer_key", "DIRECT"));
        downstreamMappings.add(new AssetSchemaDTO.FieldMappingDTO("total_spent", "lifetime_value", "CALCULATED"));
        downstreamRel.setFieldMappings(downstreamMappings);
        
        downstream.add(downstreamRel);
        lineage.setDownstream(downstream);
        
        // Transformations
        List<AssetSchemaDTO.SchemaTransformationDTO> transformations = new ArrayList<>();
        
        AssetSchemaDTO.SchemaTransformationDTO transformation = new AssetSchemaDTO.SchemaTransformationDTO();
        transformation.setTransformationId("etl_customer_cleansing_v2.1");
        transformation.setTransformationType("ETL");
        transformation.setTransformationLogic("Data cleansing, deduplication, and standardization");
        transformation.setInputFields(Arrays.asList("cust_id", "email_addr", "create_ts", "spent_total", "acct_status"));
        transformation.setOutputFields(Arrays.asList("customer_id", "email", "created_date", "total_spent", "status"));
        
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("deduplication_key", "email_addr");
        parameters.put("data_quality_threshold", 0.95);
        parameters.put("transformation_version", "2.1.0");
        transformation.setParameters(parameters);
        transformation.setExecutedAt(Instant.now().minus(java.time.Duration.ofHours(12)));
        
        transformations.add(transformation);
        lineage.setTransformations(transformations);
        
        lineage.setLineageDepth(3);
        lineage.setLineageLastUpdated(Instant.now().minus(java.time.Duration.ofHours(6)));
        
        return lineage;
    }

    /**
     * Creates schema evolution tracking with version history and change tracking.
     */
    private AssetSchemaDTO.SchemaEvolutionDTO createSchemaEvolution() {
        AssetSchemaDTO.SchemaEvolutionDTO evolution = new AssetSchemaDTO.SchemaEvolutionDTO();
        
        // Version history
        List<AssetSchemaDTO.SchemaVersionDTO> versions = new ArrayList<>();
        
        AssetSchemaDTO.SchemaVersionDTO v1 = new AssetSchemaDTO.SchemaVersionDTO();
        v1.setVersion("1.0.0");
        v1.setCreatedAt(Instant.now().minus(java.time.Duration.ofDays(180)));
        v1.setCreatedBy("data.engineer@company.com");
        v1.setChangeDescription("Initial schema creation");
        v1.setFieldCount(3);
        v1.setChangedFields(Arrays.asList("customer_id", "email", "created_date"));
        versions.add(v1);
        
        AssetSchemaDTO.SchemaVersionDTO v2 = new AssetSchemaDTO.SchemaVersionDTO();
        v2.setVersion("2.0.0");
        v2.setCreatedAt(Instant.now().minus(java.time.Duration.ofDays(90)));
        v2.setCreatedBy("data.architect@company.com");
        v2.setChangeDescription("Added financial and status fields");
        v2.setFieldCount(5);
        v2.setChangedFields(Arrays.asList("total_spent", "status"));
        versions.add(v2);
        
        AssetSchemaDTO.SchemaVersionDTO v21 = new AssetSchemaDTO.SchemaVersionDTO();
        v21.setVersion("2.1.0");
        v21.setCreatedAt(Instant.now().minus(java.time.Duration.ofDays(2)));
        v21.setCreatedBy("data.steward@company.com");
        v21.setChangeDescription("Enhanced constraints and data quality rules");
        v21.setFieldCount(5);
        v21.setChangedFields(Arrays.asList("email", "total_spent"));
        versions.add(v21);
        
        evolution.setVersions(versions);
        
        // Recent changes
        List<AssetSchemaDTO.SchemaChangeDTO> recentChanges = new ArrayList<>();
        
        AssetSchemaDTO.SchemaChangeDTO change1 = new AssetSchemaDTO.SchemaChangeDTO();
        change1.setChangeType("CONSTRAINT_ADDED");
        change1.setFieldName("email");
        change1.setOldValue("VARCHAR(255)");
        change1.setNewValue("VARCHAR(255) WITH EMAIL_VALIDATION");
        change1.setChangeTimestamp(Instant.now().minus(java.time.Duration.ofDays(2)));
        change1.setChangedBy("data.steward@company.com");
        change1.setChangeReason("Enhanced data quality validation");
        recentChanges.add(change1);
        
        AssetSchemaDTO.SchemaChangeDTO change2 = new AssetSchemaDTO.SchemaChangeDTO();
        change2.setChangeType("CONSTRAINT_MODIFIED");
        change2.setFieldName("total_spent");
        change2.setOldValue("CHECK(total_spent >= 0)");
        change2.setNewValue("CHECK(total_spent >= 0 AND total_spent <= 999999.99)");
        change2.setChangeTimestamp(Instant.now().minus(java.time.Duration.ofDays(1)));
        change2.setChangedBy("data.steward@company.com");
        change2.setChangeReason("Added upper bound for data quality");
        recentChanges.add(change2);
        
        evolution.setRecentChanges(recentChanges);
        evolution.setTotalVersions(3);
        evolution.setFirstVersion(Instant.now().minus(java.time.Duration.ofDays(180)));
        evolution.setLastChange(Instant.now().minus(java.time.Duration.ofDays(1)));
        
        return evolution;
    }

    /**
     * Creates business metadata response for enhanced business context management.
     */
    private BusinessMetadataResponseDTO createBusinessMetadataResponse(Asset asset, BusinessMetadataInputDTO input) {
        // Implementation for business metadata response
        // This would integrate with the comprehensive BusinessMetadataResponseDTO created earlier
        BusinessMetadataResponseDTO response = new BusinessMetadataResponseDTO();
        // Detailed implementation would follow the existing pattern
        return response;
    }

    @Override
    public EnhancedLineageDTO getEnhancedLineage(UUID assetId, Integer maxDepth) {
        // Check if asset exists
        if (!assetRepository.existsById(assetId)) {
            throw new ResourceNotFoundException("Asset", "id", assetId.toString());
        }

        Asset asset = assetRepository.findById(assetId)
            .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId.toString()));

        // Use default depth if not specified
        int depth = maxDepth != null ? maxDepth : 5;
        
        return createEnhancedLineage(asset, depth);
    }

    @Override
    public AssetPolicyMappingDTO getAssetPolicyMapping(UUID assetId) {
        // Check if asset exists
        if (!assetRepository.existsById(assetId)) {
            throw new ResourceNotFoundException("Asset", "id", assetId.toString());
        }

        Asset asset = assetRepository.findById(assetId)
            .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId.toString()));

        return createAssetPolicyMapping(asset);
    }

    @Override
    public CatalogFiltersDTO getCatalogFilters() {
        return createCatalogFilters();
    }

    @Override
    public AssetComplianceStatusDTO getAssetComplianceStatus(UUID assetId) {
        // Check if asset exists
        if (!assetRepository.existsById(assetId)) {
            throw new ResourceNotFoundException("Asset", "id", assetId.toString());
        }

        Asset asset = assetRepository.findById(assetId)
            .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId.toString()));

        return createAssetComplianceStatus(asset);
    }

    // Helper methods for new Priority 2 endpoints
    private EnhancedLineageDTO createEnhancedLineage(Asset asset, int maxDepth) {
        EnhancedLineageDTO lineage = new EnhancedLineageDTO(asset.getAssetId(), asset.getAssetName());
        
        // Create lineage graph with realistic mock data
        EnhancedLineageDTO.LineageGraphDTO graph = new EnhancedLineageDTO.LineageGraphDTO();
        
        // Create nodes for demonstration
        List<EnhancedLineageDTO.LineageNodeDTO> nodes = new ArrayList<>();
        List<EnhancedLineageDTO.LineageEdgeDTO> edges = new ArrayList<>();
        
        // Add current asset as central node
        EnhancedLineageDTO.LineageNodeDTO centralNode = new EnhancedLineageDTO.LineageNodeDTO(
            asset.getAssetId(), asset.getAssetName(), "ASSET");
        centralNode.setAssetType(asset.getAssetType());
        centralNode.setStatus("ACTIVE");
        centralNode.setLayer(0);
        centralNode.setIcon("table");
        centralNode.setColor("#4A90E2");
        
        EnhancedLineageDTO.NodeStatsDTO centralStats = new EnhancedLineageDTO.NodeStatsDTO();
        centralStats.setRecordCount(250000L);
        centralStats.setSizeBytes(52428800L);
        centralStats.setLastAccessed(Instant.now().minus(2, ChronoUnit.HOURS));
        centralStats.setLastModified(Instant.now().minus(1, ChronoUnit.DAYS));
        centralStats.setUsageFrequency(45);
        centralStats.setHealthStatus("HEALTHY");
        centralNode.setStatistics(centralStats);
        
        nodes.add(centralNode);
        
        // Add upstream assets
        for (int i = 1; i <= Math.min(maxDepth, 3); i++) {
            UUID upstreamId = UUID.randomUUID();
            EnhancedLineageDTO.LineageNodeDTO upstreamNode = new EnhancedLineageDTO.LineageNodeDTO(
                upstreamId, "upstream_source_" + i, "ASSET");
            upstreamNode.setAssetType("TABLE");
            upstreamNode.setStatus("ACTIVE");
            upstreamNode.setLayer(-i);
            upstreamNode.setIcon("database");
            upstreamNode.setColor("#7ED321");
            nodes.add(upstreamNode);
            
            // Add edge from upstream to central
            EnhancedLineageDTO.LineageEdgeDTO edge = new EnhancedLineageDTO.LineageEdgeDTO(
                "edge_" + upstreamId, upstreamId, asset.getAssetId(), "DERIVED_FROM");
            edge.setTransformationType("ETL");
            edge.setExecutionStatus("SUCCESS");
            edge.setStyle("solid");
            edge.setColor("#666666");
            edges.add(edge);
        }
        
        // Add downstream assets
        for (int i = 1; i <= Math.min(maxDepth, 2); i++) {
            UUID downstreamId = UUID.randomUUID();
            EnhancedLineageDTO.LineageNodeDTO downstreamNode = new EnhancedLineageDTO.LineageNodeDTO(
                downstreamId, "downstream_target_" + i, "ASSET");
            downstreamNode.setAssetType("VIEW");
            downstreamNode.setStatus("ACTIVE");
            downstreamNode.setLayer(i);
            downstreamNode.setIcon("view");
            downstreamNode.setColor("#F5A623");
            nodes.add(downstreamNode);
            
            // Add edge from central to downstream
            EnhancedLineageDTO.LineageEdgeDTO edge = new EnhancedLineageDTO.LineageEdgeDTO(
                "edge_" + downstreamId, asset.getAssetId(), downstreamId, "WRITES_TO");
            edge.setTransformationType("AGGREGATE");
            edge.setExecutionStatus("SUCCESS");
            edge.setStyle("solid");
            edge.setColor("#666666");
            edges.add(edge);
        }
        
        graph.setNodes(nodes);
        graph.setEdges(edges);
        graph.setTotalNodes(nodes.size());
        graph.setTotalEdges(edges.size());
        graph.setMaxDepth(maxDepth);
        lineage.setLineageGraph(graph);
        
        // Add statistics
        EnhancedLineageDTO.LineageStatisticsDTO stats = new EnhancedLineageDTO.LineageStatisticsDTO();
        stats.setTotalUpstreamAssets(3);
        stats.setTotalDownstreamAssets(2);
        stats.setTotalTransformations(5);
        stats.setDirectDependencies(3);
        stats.setIndirectDependencies(2);
        stats.setLineageCompleteness(85.5);
        stats.setLineageHealth("HEALTHY");
        lineage.setStatistics(stats);
        
        lineage.setLastUpdated(Instant.now());
        lineage.setLineageVersion("1.2.0");
        lineage.setMaxDepth(maxDepth);
        
        return lineage;
    }

    private AssetPolicyMappingDTO createAssetPolicyMapping(Asset asset) {
        AssetPolicyMappingDTO mapping = new AssetPolicyMappingDTO(asset.getAssetId(), asset.getAssetName());
        
        // Create applicable policies
        List<AssetPolicyMappingDTO.PolicyMappingDTO> applicablePolicies = new ArrayList<>();
        
        AssetPolicyMappingDTO.PolicyMappingDTO policy1 = new AssetPolicyMappingDTO.PolicyMappingDTO(
            UUID.randomUUID(), "Data Retention Policy", "DATA_GOVERNANCE");
        policy1.setPolicyVersion("1.0");
        policy1.setApplicabilityReason("TYPE_BASED");
        policy1.setComplianceStatus("COMPLIANT");
        policy1.setComplianceScore(95.0);
        policy1.setLastEvaluated(Instant.now().minus(1, ChronoUnit.HOURS));
        applicablePolicies.add(policy1);
        
        AssetPolicyMappingDTO.PolicyMappingDTO policy2 = new AssetPolicyMappingDTO.PolicyMappingDTO(
            UUID.randomUUID(), "PII Protection Policy", "SECURITY");
        policy2.setPolicyVersion("2.1");
        policy2.setApplicabilityReason("LABEL_BASED");
        policy2.setComplianceStatus("PARTIALLY_COMPLIANT");
        policy2.setComplianceScore(78.5);
        policy2.setLastEvaluated(Instant.now().minus(2, ChronoUnit.HOURS));
        applicablePolicies.add(policy2);
        
        mapping.setApplicablePolicies(applicablePolicies);
        
        // Create compliance summary
        AssetPolicyMappingDTO.PolicyComplianceSummaryDTO summary = new AssetPolicyMappingDTO.PolicyComplianceSummaryDTO();
        summary.setTotalPolicies(2);
        summary.setCompliantPolicies(1);
        summary.setNonCompliantPolicies(0);
        summary.setPartiallyCompliantPolicies(1);
        summary.setOverallComplianceScore(86.75);
        summary.setOverallStatus("PARTIALLY_COMPLIANT");
        summary.setLastFullEvaluation(Instant.now().minus(1, ChronoUnit.HOURS));
        mapping.setComplianceSummary(summary);
        
        mapping.setLastEvaluated(Instant.now().minus(30, ChronoUnit.MINUTES));
        mapping.setEvaluationStatus("COMPLETED");
        
        return mapping;
    }

    private CatalogFiltersDTO createCatalogFilters() {
        CatalogFiltersDTO filters = new CatalogFiltersDTO();
        
        List<CatalogFiltersDTO.FilterCategoryDTO> categories = new ArrayList<>();
        
        // Asset Type filter
        CatalogFiltersDTO.FilterCategoryDTO assetTypeCategory = new CatalogFiltersDTO.FilterCategoryDTO(
            "assetType", "Asset Type", "MULTI_SELECT");
        List<CatalogFiltersDTO.FilterOptionDTO> assetTypeOptions = Arrays.asList(
            new CatalogFiltersDTO.FilterOptionDTO("TABLE", "Tables", 1250),
            new CatalogFiltersDTO.FilterOptionDTO("VIEW", "Views", 340),
            new CatalogFiltersDTO.FilterOptionDTO("FILE", "Files", 890),
            new CatalogFiltersDTO.FilterOptionDTO("API", "APIs", 125),
            new CatalogFiltersDTO.FilterOptionDTO("STREAM", "Streams", 67)
        );
        assetTypeCategory.setOptions(assetTypeOptions);
        assetTypeCategory.setIsExpandedByDefault(true);
        assetTypeCategory.setDisplayOrder(1);
        categories.add(assetTypeCategory);
        
        // Cloud Provider filter
        CatalogFiltersDTO.FilterCategoryDTO providerCategory = new CatalogFiltersDTO.FilterCategoryDTO(
            "cloudProvider", "Cloud Provider", "MULTI_SELECT");
        List<CatalogFiltersDTO.FilterOptionDTO> providerOptions = Arrays.asList(
            new CatalogFiltersDTO.FilterOptionDTO("AWS", "Amazon Web Services", 1100),
            new CatalogFiltersDTO.FilterOptionDTO("AZURE", "Microsoft Azure", 750),
            new CatalogFiltersDTO.FilterOptionDTO("GCP", "Google Cloud Platform", 450),
            new CatalogFiltersDTO.FilterOptionDTO("ON_PREMISE", "On-Premise", 372)
        );
        providerCategory.setOptions(providerOptions);
        providerCategory.setIsExpandedByDefault(true);
        providerCategory.setDisplayOrder(2);
        categories.add(providerCategory);
        
        // Labels filter
        CatalogFiltersDTO.FilterCategoryDTO labelsCategory = new CatalogFiltersDTO.FilterCategoryDTO(
            "labels", "Labels", "MULTI_SELECT");
        List<CatalogFiltersDTO.FilterOptionDTO> labelOptions = Arrays.asList(
            new CatalogFiltersDTO.FilterOptionDTO("PII", "Personally Identifiable Information", 234),
            new CatalogFiltersDTO.FilterOptionDTO("SENSITIVE", "Sensitive Data", 567),
            new CatalogFiltersDTO.FilterOptionDTO("PUBLIC", "Public Data", 1890),
            new CatalogFiltersDTO.FilterOptionDTO("FINANCIAL", "Financial Data", 123),
            new CatalogFiltersDTO.FilterOptionDTO("CUSTOMER", "Customer Data", 456)
        );
        labelsCategory.setOptions(labelOptions);
        labelsCategory.setIsExpandedByDefault(false);
        labelsCategory.setDisplayOrder(3);
        categories.add(labelsCategory);
        
        filters.setFilterCategories(categories);
        
        // Quick filters
        Map<String, List<String>> quickFilters = new HashMap<>();
        quickFilters.put("recent", Arrays.asList("Last 7 days", "Last 30 days", "Last 90 days"));
        quickFilters.put("popular", Arrays.asList("Most accessed", "Most queried", "Trending"));
        filters.setQuickFilters(quickFilters);
        
        // Search options
        CatalogFiltersDTO.SearchOptionsDTO searchOptions = new CatalogFiltersDTO.SearchOptionsDTO();
        searchOptions.setSearchableFields(Arrays.asList("assetName", "description", "labels", "metadata"));
        searchOptions.setSortableFields(Arrays.asList("assetName", "createdTs", "lastModifiedTs", "size"));
        searchOptions.setMaxResults(1000);
        searchOptions.setDefaultPageSize(20);
        searchOptions.setSupportsFullTextSearch(true);
        searchOptions.setSupportsWildcards(true);
        searchOptions.setSupportsFuzzySearch(true);
        filters.setSearchOptions(searchOptions);
        
        filters.setLastUpdated(Instant.now());
        filters.setTotalAssets(2672);
        filters.setCatalogVersion("2.1.0");
        
        return filters;
    }

    private AssetComplianceStatusDTO createAssetComplianceStatus(Asset asset) {
        AssetComplianceStatusDTO compliance = new AssetComplianceStatusDTO(asset.getAssetId(), asset.getAssetName());
        
        compliance.setOverallComplianceStatus("PARTIALLY_COMPLIANT");
        compliance.setOverallComplianceScore(82.5);
        
        // Framework compliance
        List<AssetComplianceStatusDTO.ComplianceFrameworkStatusDTO> frameworks = new ArrayList<>();
        
        AssetComplianceStatusDTO.ComplianceFrameworkStatusDTO gdpr = new AssetComplianceStatusDTO.ComplianceFrameworkStatusDTO(
            "GDPR", "COMPLIANT", 94.0);
        gdpr.setFrameworkVersion("2018.1");
        gdpr.setTotalRequirements(15);
        gdpr.setMetRequirements(14);
        gdpr.setLastAssessment(Instant.now().minus(7, ChronoUnit.DAYS));
        frameworks.add(gdpr);
        
        AssetComplianceStatusDTO.ComplianceFrameworkStatusDTO sox = new AssetComplianceStatusDTO.ComplianceFrameworkStatusDTO(
            "SOX", "PARTIALLY_COMPLIANT", 71.0);
        sox.setFrameworkVersion("2002.1");
        sox.setTotalRequirements(12);
        sox.setMetRequirements(8);
        sox.setLastAssessment(Instant.now().minus(3, ChronoUnit.DAYS));
        frameworks.add(sox);
        
        compliance.setFrameworkCompliance(frameworks);
        
        // Violations
        List<AssetComplianceStatusDTO.ComplianceViolationDTO> violations = new ArrayList<>();
        
        AssetComplianceStatusDTO.ComplianceViolationDTO violation1 = new AssetComplianceStatusDTO.ComplianceViolationDTO(
            "VIO_001", "ACCESS_CONTROL", "MEDIUM");
        violation1.setDescription("Insufficient access controls for sensitive data fields");
        violation1.setFramework("SOX");
        violation1.setStatus("OPEN");
        violation1.setDetectedAt(Instant.now().minus(2, ChronoUnit.DAYS));
        violations.add(violation1);
        
        compliance.setViolations(violations);
        
        // Risk assessment
        AssetComplianceStatusDTO.ComplianceRiskAssessmentDTO risk = new AssetComplianceStatusDTO.ComplianceRiskAssessmentDTO();
        risk.setOverallRiskLevel("MEDIUM");
        risk.setRiskScore(65.0);
        risk.setRiskFactors(Arrays.asList("Contains PII", "High access volume", "Cross-border data transfers"));
        risk.setLastAssessed(Instant.now().minus(1, ChronoUnit.DAYS));
        compliance.setRiskAssessment(risk);
        
        compliance.setLastEvaluated(Instant.now().minus(1, ChronoUnit.HOURS));
        compliance.setEvaluatedBy("system");
        compliance.setNextEvaluation(Instant.now().plus(7, ChronoUnit.DAYS));
        
        return compliance;
    }
} 