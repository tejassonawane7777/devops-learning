package com.dalab.policyengine.kafka.producer;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

// Import Protobuf PolicyActionEvent
import com.dalab.events.protos.PolicyActionEvent;

@Service
public class PolicyActionProducer {

    private static final Logger log = LoggerFactory.getLogger(PolicyActionProducer.class);

    @Value("${app.kafka.topic.policy-action-event:policy-action-events}")
    private String policyActionEventTopic;

    // Update KafkaTemplate to use Protobuf PolicyActionEvent type
    private final KafkaTemplate<String, PolicyActionEvent> kafkaTemplate;
    // ObjectMapper no longer needed for sending this event
    // private final ObjectMapper objectMapper;

    @Autowired
    public PolicyActionProducer(KafkaTemplate<String, PolicyActionEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
        // this.objectMapper = objectMapper;
    }

    // Update method to accept Protobuf PolicyActionEvent
    public void sendPolicyActionEvent(PolicyActionEvent event) {
        try {
            log.info("Sending PolicyActionEvent to topic '{}': AssetId={}, ActionType={}", 
                     policyActionEventTopic, event.getAssetId().getValue(), event.getActionType());
            // Use assetId as key for partitioning
            kafkaTemplate.send(policyActionEventTopic, event.getAssetId().getValue(), event);
        } catch (Exception e) {
            log.error("Error sending PolicyActionEvent to Kafka for assetId {}: {}", event.getAssetId().getValue(), e.getMessage(), e);
        }
    }
} 