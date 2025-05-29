package com.dalab.autoarchival.kafka.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import com.dalab.autoarchival.service.IArchivalTaskService;
import com.dalab.event.proto.PolicyActionEvent;

@Component
public class PolicyActionEventListener {

    private static final Logger LOGGER = LoggerFactory.getLogger(PolicyActionEventListener.class);

    private final IArchivalTaskService archivalTaskService;

    public PolicyActionEventListener(IArchivalTaskService archivalTaskService) {
        this.archivalTaskService = archivalTaskService;
    }

    @KafkaListener(
            topics = "#{'${app.kafka.topic.policy-action-event}'}",
            groupId = "#{'${spring.kafka.consumer.group-id}'}"
            // containerFactory = "policyActionKafkaListenerContainerFactory" // If a custom factory is needed
    )
    public void handlePolicyActionEvent(
            @Payload PolicyActionEvent event,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ) {
        LOGGER.info(
                "Received PolicyActionEvent on topic: {}, partition: {}, offset: {}: {}. Policy ID: {}, Action: {}",
                topic, partition, offset, event.getEventId(), event.getPolicyId(), event.getPolicyActionType()
        );

        // Example: Filter for relevant actions, e.g., if action type is "ARCHIVE"
        // This depends on how PolicyActionEvent is structured and what action types are defined.
        // For now, we'll assume the service layer handles relevance.
        // if ("ARCHIVE".equals(event.getPolicyActionType().toString())) { // Example check
            try {
                archivalTaskService.processArchivalAction(event);
                LOGGER.debug("Successfully triggered archival processing for eventId: {}", event.getEventId());
            } catch (Exception e) {
                LOGGER.error("Error processing PolicyActionEvent for archival (eventId: {}): {}", event.getEventId(), e.getMessage(), e);
                // TODO: Implement proper error handling and dead-letter queue (DLQ) strategy
            }
        // } else {
        //     LOGGER.debug("Skipping PolicyActionEvent with action type: {} for eventId: {}", event.getPolicyActionType(), event.getEventId());
        // }
    }
} 