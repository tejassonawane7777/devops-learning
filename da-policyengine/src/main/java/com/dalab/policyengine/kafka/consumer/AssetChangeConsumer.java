package com.dalab.policyengine.kafka.consumer;

import java.util.UUID;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

// Import the Protobuf AssetChangeEvent
import com.dalab.events.protos.AssetChangeEvent;

@Component
public class AssetChangeConsumer {

    private static final Logger log = LoggerFactory.getLogger(AssetChangeConsumer.class);
    // System UUID for actions triggered by Kafka consumer events
    private static final UUID KAFKA_CONSUMER_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001"); 

    private final IPolicyEvaluationService policyEvaluationService;
    // private final PolicyRepository policyRepository; // No longer needed for fetching policies here
    // private final ObjectMapper objectMapper; // No longer needed for deserialization

    @Autowired
    public AssetChangeConsumer(IPolicyEvaluationService policyEvaluationService
                               // PolicyRepository policyRepository,
                               // ObjectMapper objectMapper
                               ) {
        this.policyEvaluationService = policyEvaluationService;
        // this.policyRepository = policyRepository;
        // this.objectMapper = objectMapper;
    }

    // Update KafkaListener to directly consume the Protobuf AssetChangeEvent
    @KafkaListener(topics = "${app.kafka.topic.asset-change-event:asset-change-events}", groupId = "${spring.kafka.consumer.group-id}")
    public void handleAssetChangeEvent(@Payload AssetChangeEvent event) {
        log.info("Received AssetChangeEvent: AssetId={}, EventType={}", event.getAssetId().getValue(), event.getChangeType());

        try {
            if (event == null || event.getAssetId() == null || !StringUtils.hasText(event.getAssetId().getValue())) {
                log.error("AssetChangeEvent is null or missing assetId. Skipping.");
                return;
            }
            // The PolicyEvaluationService will now fetch active policies and iterate.
            policyEvaluationService.evaluatePolicyForAssetInternal(event, KAFKA_CONSUMER_USER_ID);

        } catch (Exception e) {
            log.error("Failed to process AssetChangeEvent for assetId {}: {}. Error: {}", 
                (event != null && event.getAssetId() != null ? event.getAssetId().getValue() : "unknown"), 
                e.getMessage(), e);
            // Consider sending to a Dead Letter Topic (DLT)
        }
    }
} 