package com.dalab.reporting.kafka;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import com.dalab.reporting.dto.NotificationRequestDTO;
import com.dalab.reporting.model.NotificationChannel;
import com.dalab.reporting.service.INotificationService;

@Service
public class PolicyActionConsumer {

    private static final Logger log = LoggerFactory.getLogger(PolicyActionConsumer.class);
    
    private final INotificationService notificationService;

    @Autowired
    public PolicyActionConsumer(INotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Updated to consume Map-based events instead of protobuf
    @KafkaListener(topics = "${app.kafka.topic.policy-action-event:dalab.policies.actions}", 
                   groupId = "${spring.kafka.consumer.group-id}")
    public void handlePolicyActionEvent(@Payload Map<String, Object> event) {
        log.info("Received PolicyActionEvent: AssetId={}, ActionType={}", 
                 event.get("assetId"), event.get("actionType"));

        String actionType = (String) event.get("actionType");
        String policyId = (String) event.get("policyId"); 
        String assetId = (String) event.get("assetId");

        if (actionType != null && actionType.toUpperCase().startsWith("NOTIFY")) {
            String subject = String.format("Policy Alert on Asset %s (Policy: %s)", assetId, policyId);
            
            StringBuilder body = new StringBuilder();
            body.append(String.format("Policy ID '%s' triggered action: %s\n", policyId, actionType));
            body.append(String.format("Target Asset ID: %s\n", assetId));
            if (event.containsKey("evaluationId")) {
                body.append(String.format("Evaluation ID: %s\n", event.get("evaluationId")));
            }
            
            Map<String, Object> params = event;
            if (params != null && !params.isEmpty()) {
                body.append("Action Parameters:\n");
                params.forEach((k, v) -> {
                    body.append(String.format("  %s: %s\n", k, valueToString(v)));
                });
            }
            if (event.containsKey("eventTimestamp")) {
                 String eventTimestamp = (String) event.get("eventTimestamp");
                 body.append(String.format("Event Timestamp: %s\n", eventTimestamp));
            }

            NotificationRequestDTO.NotificationRequestDTOBuilder requestBuilder = NotificationRequestDTO.builder()
                    .subject(subject)
                    .body(body.toString());

            Map<String, Object> contentModelForTemplate = new HashMap<>();
            contentModelForTemplate.put("policyId", policyId);
            contentModelForTemplate.put("assetId", assetId);
            contentModelForTemplate.put("actionType", actionType);
            if (event.containsKey("evaluationId")) contentModelForTemplate.put("evaluationId", event.get("evaluationId"));
            
            Map<String, String> simpleParams = new HashMap<>();
            params.forEach((k,v) -> simpleParams.put(k, valueToString(v)));
            contentModelForTemplate.put("actionParameters", simpleParams);
            if (event.containsKey("eventTimestamp")) {
                 String eventTimestamp = (String) event.get("eventTimestamp");
                 contentModelForTemplate.put("eventTimestamp", eventTimestamp);
            }
            requestBuilder.contentModel(contentModelForTemplate);

            String notificationKeyForPolicyAlerts = "POLICY_ALERT"; 
            Object notificationKeyValue = params.get("notificationTypeKey");
            if (notificationKeyValue instanceof String) {
                 notificationKeyForPolicyAlerts = (String) notificationKeyValue;
            } else {
                 log.warn("No specific notificationTypeKey in actionParameters for policy alert, using default key: {}", notificationKeyForPolicyAlerts);
            }
            requestBuilder.notificationTypeKey(notificationKeyForPolicyAlerts);
            
            Object channelsValue = params.get("channels");
            if (channelsValue instanceof List) {
                try {
                    List<String> channelNames = (List<String>) channelsValue;
                    requestBuilder.channels(channelNames.stream().map(s -> NotificationChannel.valueOf(s.toUpperCase())).toList());
                } catch (Exception e) {
                    log.warn("Could not parse 'channels' from actionParameters, defaulting to EMAIL and SLACK. Error: {}", e.getMessage());
                    requestBuilder.channels(List.of(NotificationChannel.EMAIL, NotificationChannel.SLACK));
                }
            } else {
                 requestBuilder.channels(List.of(NotificationChannel.EMAIL, NotificationChannel.SLACK));
            }

            try {
                notificationService.sendNotification(requestBuilder.build());
                log.info("Notification sent for PolicyActionEvent on assetId: {}", assetId);
            } catch (Exception e) {
                log.error("Failed to send notification for PolicyActionEvent on assetId {}: {}", assetId, e.getMessage(), e);
            }
        }

        // TODO: Add logic here to feed data into internal reporting tables based on the event.
        // e.g., increment compliance failure counts, log governance actions, etc.
        // This would involve new JPA entities/repositories for aggregated report data.
        log.info("Further processing for PolicyActionEvent on assetId {} (e.g. report data aggregation) can be added here.", assetId);
    }

    // Helper method to convert protobuf Value to String for logging/display
    private String valueToString(Object value) {
        if (value == null) return "null";
        if (value instanceof String) return (String) value;
        if (value instanceof Number) return value.toString();
        if (value instanceof Boolean) return Boolean.toString((Boolean) value);
        if (value instanceof Map) {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            ((Map<?, ?>) value).forEach((k, v) -> {
                sb.append("\"").append(k).append("\": ").append(valueToString(v)).append(", ");
            });
            sb.append("}");
            return sb.toString();
        }
        if (value instanceof List) {
            StringBuilder sb = new StringBuilder();
            sb.append("[");
            for (Object item : (List<?>) value) {
                sb.append(valueToString(item)).append(", ");
            }
            sb.append("]");
            return sb.toString();
        }
        return "<unknown_value_type>";
    }
} 