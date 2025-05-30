package com.dalab.autoarchival.kafka.consumer;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import com.dalab.autoarchival.service.IArchivalTaskService;

@Component
public class PolicyActionEventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(PolicyActionEventListener.class);

    private final IArchivalTaskService archivalTaskService;

    public PolicyActionEventListener(IArchivalTaskService archivalTaskService) {
        this.archivalTaskService = archivalTaskService;
    }

    @KafkaListener(
            topics = "${dalab.kafka.topics.policy-actions}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void handlePolicyActionEvent(
            @Payload Map<String, Object> event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        String eventId = (String) event.get("eventId");
        String policyId = (String) event.get("policyId");
        String actionType = (String) event.get("actionType");
        
        LOGGER.info(
                "Received PolicyActionEvent on topic: {}, partition: {}, offset: {}. Event ID: {}, Policy ID: {}, Action: {}",
                topic, partition, offset, eventId, policyId, actionType
        );

        // Filter for archival-related actions
        if ("ARCHIVE".equals(actionType) || "AUTO_ARCHIVE".equals(actionType)) {
            try {
                archivalTaskService.processArchivalAction(event);
                LOGGER.debug("Successfully triggered archival processing for eventId: {}", eventId);
            } catch (Exception e) {
                LOGGER.error("Error processing PolicyActionEvent for archival (eventId: {}): {}", eventId, e.getMessage(), e);
                // TODO: Implement proper error handling and dead-letter queue (DLQ) strategy
            }
        } else {
            LOGGER.debug("Skipping PolicyActionEvent with action type: {} for eventId: {}", actionType, eventId);
        }
    }
} 