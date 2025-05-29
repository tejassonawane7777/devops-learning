package com.dalab.catalog.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.dalab.catalog.common.Reso.AssetLabelAssignment;
import com.dalab.common.protos.UUIDValue;
import com.dalab.events.protos.AssetChangeEvent;
import com.dalab.events.protos.ChangeType;

import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

@Service
@Transactional
public class AssetService implements IAssetService {
    private static final Logger log = LoggerFactory.getLogger(AssetService.class);

    private final AssetRepository assetRepository;
    private final AssetMapper assetMapper;
    private final LabelRepository labelRepository;
    private final AssetLabelAssignmentRepository assetLabelAssignmentRepository;
    private final AssetLineageRepository assetLineageRepository;
    private final KafkaTemplate<String, AssetChangeEvent> kafkaTemplate;

    @Value("${dalab.kafka.topics.asset-change-events:asset-change-events}")
    private String assetChangeTopic;

    @Autowired
    public AssetService(AssetRepository assetRepository, AssetMapper assetMapper, LabelRepository labelRepository,
                        AssetLabelAssignmentRepository assetLabelAssignmentRepository,
                        AssetLineageRepository assetLineageRepository,
                        KafkaTemplate<String, AssetChangeEvent> kafkaTemplate) {
        this.assetRepository = assetRepository;
        this.assetMapper = assetMapper;
        this.labelRepository = labelRepository;
        this.assetLabelAssignmentRepository = assetLabelAssignmentRepository;
        this.assetLineageRepository = assetLineageRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    private void sendAssetChangeEvent(Asset asset, ChangeType changeType, String userId, Map<String, String> additionalDetails) {
        try {
            Instant now = Instant.now();
            Timestamp eventTimestamp = Timestamp.newBuilder()
                    .setSeconds(now.getEpochSecond())
                    .setNanos(now.getNano())
                    .build();

            UUIDValue assetProtoId = UUIDValue.newBuilder().setValue(asset.getAssetId().toString()).build();
            
            AssetChangeEvent.Builder eventBuilder = AssetChangeEvent.newBuilder()
                    .setAssetId(assetProtoId)
                    .setChangeType(changeType)
                    .setEventTimestamp(eventTimestamp)
                    .setSourceService("da-catalog");

            if (userId != null) {
                eventBuilder.setUserId(userId);
            }

            if (additionalDetails != null) {
                eventBuilder.putAllAdditionalDetails(additionalDetails);
            }
            // Consider adding a traceId if available from request headers or context
            // eventBuilder.setTraceId(MDC.get("traceId"));


            AssetChangeEvent event = eventBuilder.build();
            log.info("Sending AssetChangeEvent to topic {}: {}", assetChangeTopic, event);
            kafkaTemplate.send(assetChangeTopic, asset.getAssetId().toString(), event);
        } catch (Exception e) {
            log.error("Error sending AssetChangeEvent for assetId {}: {}", asset.getAssetId(), e.getMessage(), e);
            // Depending on requirements, might re-throw or handle (e.g., dead-letter queue)
        }
    }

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
            List<com.dalab.catalog.model.Label> labels = labelRepository.findByLabelNameIn(labelNamesToApply);
            if (labels.size() != labelNamesToApply.size()) {
                List<String> foundLabelNames = labels.stream().map(com.dalab.catalog.model.Label::getLabelName).collect(Collectors.toList());
                List<String> missingLabelNames = labelNamesToApply.stream()
                                                                .filter(name -> !foundLabelNames.contains(name))
                                                                .collect(Collectors.toList());
                if (!missingLabelNames.isEmpty()) {
                     log.warn("The following labels were not found and will not be applied: {}", missingLabelNames);
                }
            }
            for (com.dalab.catalog.model.Label label : labels) {
                AssetLabelAssignment assignment = new AssetLabelAssignment();
                assignment.setAsset(savedAsset);
                assignment.setLabel(label);
                assignment.setAssignedByUserId(creatorUserId); 
                assignment.setSource("INITIAL_IMPORT"); 
                assetLabelAssignmentRepository.save(assignment);
            }
        }
        
        sendAssetChangeEvent(savedAsset, ChangeType.ASSET_CREATED, creatorUserId != null ? creatorUserId.toString() : null, null);
        
        return assetMapper.toAssetOutputDTO(savedAsset);
    }

    @Override
    public AssetOutputDTO updateBusinessMetadata(UUID assetId, Map<String, Object> businessMetadata, UUID updaterUserId) {
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId.toString()));

        asset.setBusinessMetadataJson(businessMetadata);
        Asset updatedAsset = assetRepository.save(asset);

        Map<String, String> details = Map.of("updated_section", "businessMetadata");
        sendAssetChangeEvent(updatedAsset, ChangeType.ASSET_UPDATED, updaterUserId != null ? updaterUserId.toString() : null, details);

        return assetMapper.toAssetOutputDTO(updatedAsset);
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
            com.dalab.catalog.model.Label label = assignment.getLabel(); // Get the Label entity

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
            com.dalab.catalog.model.Label label = labelRepository.findByLabelName(labelInput.getLabelName())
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
            sendAssetChangeEvent(asset, ChangeType.ASSET_UPDATED, assignerUserId != null ? assignerUserId.toString() : null, details);
        }

        // Return the current state of labels for the asset
        return getAssetLabels(assetId);
    }

    @Override
    public void removeLabelFromAsset(UUID assetId, String labelName, UUID removerUserId) {
        Asset asset = assetRepository.findById(assetId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset", "id", assetId.toString()));

        com.dalab.catalog.model.Label label = labelRepository.findByLabelName(labelName)
                .orElseThrow(() -> new ResourceNotFoundException("Label", "name", labelName));

        AssetLabelAssignment assignment = assetLabelAssignmentRepository.findByAssetAndLabel(asset, label)
                .orElseThrow(() -> new ResourceNotFoundException("AssetLabelAssignment", "assetId=" + assetId + ",labelName=" + labelName, ""));
        
        assetLabelAssignmentRepository.delete(assignment);
        log.info("Label '{}' removed from asset '{}' by user '{}'", labelName, assetId, removerUserId);

        Map<String, String> details = Map.of(
            "label_removed", labelName,
            "updated_section", "labels"
        );
        sendAssetChangeEvent(asset, ChangeType.ASSET_UPDATED, removerUserId != null ? removerUserId.toString() : null, details);
    }
    
    // TODO: Implement createLineageRelationship if this service owns lineage creation
} 