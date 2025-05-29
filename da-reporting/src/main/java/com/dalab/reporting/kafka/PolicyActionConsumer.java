package com.dalab.reporting.kafka;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

// Protobuf imports
import com.dalab.events.protos.PolicyActionEvent;
import com.google.protobuf.Value;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PolicyActionConsumer {

    private final INotificationService notificationService;

    // Assuming da-policyengine produces to a topic named "policy-action-events"
    private static final String POLICY_ACTION_TOPIC = "policy-action-events"; 

    @KafkaListener(topics = POLICY_ACTION_TOPIC, 
                   groupId = "reporting-policy-action-consumer", // Specific group id for this consumer
                   containerFactory = "kafkaListenerContainerFactory") // Ensure you have a KafkaListenerContainerFactory bean
    public void handlePolicyActionEvent(@Payload PolicyActionEvent event) {
        log.info("Received PolicyActionEvent: AssetId={}, ActionType={}", event.getAssetId().getValue(), event.getActionType());

        String actionType = event.getActionType();
        String policyId = event.getPolicyId().getValue(); 
        String assetId = event.getAssetId().getValue();

        if (actionType != null && actionType.toUpperCase().startsWith("NOTIFY")) {
            String subject = String.format("Policy Alert on Asset %s (Policy: %s)", assetId, policyId);
            
            StringBuilder body = new StringBuilder();
            body.append(String.format("Policy ID '%s' triggered action: %s\n", policyId, actionType));
            body.append(String.format("Target Asset ID: %s\n", assetId));
            if (event.hasEvaluationId()) {
                body.append(String.format("Evaluation ID: %s\n", event.getEvaluationId().getValue()));
            }
            
            Map<String, Value> params = event.getActionParametersMap();
            if (params != null && !params.isEmpty()) {
                body.append("Action Parameters:\n");
                params.forEach((k, v) -> {
                    body.append(String.format("  %s: %s\n", k, valueToString(v)));
                });
            }
            if (event.hasEventTimestamp()) {
                 Timestamp ts = event.getEventTimestamp();
                 body.append(String.format("Event Timestamp: %s\n", java.time.Instant.ofEpochSecond(ts.getSeconds(), ts.getNanos()).toString()));
            }

            NotificationRequestDTO.NotificationRequestDTOBuilder requestBuilder = NotificationRequestDTO.builder()
                    .subject(subject)
                    .body(body.toString());

            Map<String, Object> contentModelForTemplate = new HashMap<>();
            contentModelForTemplate.put("policyId", policyId);
            contentModelForTemplate.put("assetId", assetId);
            contentModelForTemplate.put("actionType", actionType);
            if (event.hasEvaluationId()) contentModelForTemplate.put("evaluationId", event.getEvaluationId().getValue());
            
            Map<String, String> simpleParams = new HashMap<>();
            params.forEach((k,v) -> simpleParams.put(k, valueToString(v)));
            contentModelForTemplate.put("actionParameters", simpleParams);
            if (event.hasEventTimestamp()) {
                 Timestamp ts = event.getEventTimestamp();
                 contentModelForTemplate.put("eventTimestamp", java.time.Instant.ofEpochSecond(ts.getSeconds(), ts.getNanos()).toString());
            }
            requestBuilder.contentModel(contentModelForTemplate);

            String notificationKeyForPolicyAlerts = "POLICY_ALERT"; 
            Value notificationKeyValue = params.get("notificationTypeKey");
            if (notificationKeyValue != null && notificationKeyValue.getKindCase() == Value.KindCase.STRING_VALUE) {
                 notificationKeyForPolicyAlerts = notificationKeyValue.getStringValue();
            } else {
                 log.warn("No specific notificationTypeKey in actionParameters for policy alert, using default key: {}", notificationKeyForPolicyAlerts);
            }
            requestBuilder.notificationTypeKey(notificationKeyForPolicyAlerts);
            
            Value channelsValue = params.get("channels");
            if (channelsValue != null && channelsValue.getKindCase() == Value.KindCase.LIST_VALUE) {
                try {
                    List<String> channelNames = channelsValue.getListValue().getValuesList().stream()
                                                    .filter(v -> v.getKindCase() == Value.KindCase.STRING_VALUE)
                                                    .map(Value::getStringValue)
                                                    .collect(Collectors.toList());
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
    private String valueToString(Value protoValue) {
        if (protoValue == null) return "null";
        switch (protoValue.getKindCase()) {
            case NUMBER_VALUE: return String.valueOf(protoValue.getNumberValue());
            case STRING_VALUE: return protoValue.getStringValue();
            case BOOL_VALUE: return String.valueOf(protoValue.getBoolValue());
            case NULL_VALUE: return "null";
            case LIST_VALUE: return protoValue.getListValue().getValuesList().stream().map(this::valueToString).collect(Collectors.joining(", ", "[", "]"));
            case STRUCT_VALUE: 
                return protoValue.getStructValue().getFieldsMap().entrySet().stream()
                    .map(entry -> "\"" + entry.getKey() + "\": " + valueToString(entry.getValue()))
                    .collect(Collectors.joining(", ", "{", "}"));
            case KIND_NOT_SET:
            default: return "<unknown_value_type>";
        }
    }
} 