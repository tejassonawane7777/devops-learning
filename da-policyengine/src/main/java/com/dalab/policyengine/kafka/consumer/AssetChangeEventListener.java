package com.dalab.policyengine.kafka.consumer;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import com.dalab.policyengine.event.AssetChangeEvent;
import com.dalab.policyengine.service.IPolicyEvaluationService;

@Component
public class AssetChangeEventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(AssetChangeEventListener.class);

    private final IPolicyEvaluationService policyEvaluationService;

    public AssetChangeEventListener(IPolicyEvaluationService policyEvaluationService) {
        this.policyEvaluationService = policyEvaluationService;
    }

    @KafkaListener(
            topics = "#{'${app.kafka.topic.asset-change-event}'}",
            groupId = "#{'${spring.kafka.consumer.group-id}'}"
            // containerFactory = "assetChangeKafkaListenerContainerFactory" // If using custom factory
    )
    public void handleAssetChangeEvent(
            @Payload AssetChangeEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        LOGGER.info(
                "Received AssetChangeEvent on topic: {}, partition: {}, offset: {}: Asset ID: {}, ChangeType: {}",
                topic, partition, offset, event.getAssetId().getValue(), event.getChangeType()
        );

        try {
            // Trigger policy evaluation based on the asset change
            UUID initiatorUuid = null;
            if (event.getUserId() != null && !event.getUserId().isEmpty()) {
                try {
                    initiatorUuid = UUID.fromString(event.getUserId());
                } catch (IllegalArgumentException e) {
                    LOGGER.warn("Could not parse userId '{}' from AssetChangeEvent to UUID. Proceeding with null initiator.", event.getUserId(), e);
                }
            }
            policyEvaluationService.evaluatePolicyForAssetInternal(event, initiatorUuid);
            LOGGER.debug("Successfully processed AssetChangeEvent for assetId: {}", event.getAssetId().getValue());
        } catch (Exception e) {
            // TODO: Implement proper error handling and dead-letter queue (DLQ) strategy
            LOGGER.error("Error processing AssetChangeEvent for assetId: {}. Error: {}", event.getAssetId().getValue(), e.getMessage(), e);
            // Depending on the error, you might rethrow to trigger Kafka's error handlers, or send to DLQ
        }
    }
} 