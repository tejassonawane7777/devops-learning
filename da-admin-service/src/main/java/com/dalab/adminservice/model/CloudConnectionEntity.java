package com.dalab.adminservice.model;

import com.dalab.adminservice.model.enums.CloudProviderType;
import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@Entity
@Table(name = "dalab_cloud_connection")
public class CloudConnectionEntity extends AbstractAuditableEntity {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "VARCHAR(36)")
    private String id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider_type", nullable = false, length = 50)
    private CloudProviderType providerType;

    @Type(JsonType.class)
    @Column(name = "connection_parameters", columnDefinition = "jsonb")
    private Map<String, String> connectionParameters;

    @Lob // Or @Column(length = large_enough_value) depending on DB and encrypted size
    @Column(name = "encrypted_credentials", nullable = true) // Storing as byte[] might be better for encrypted data
    private String encryptedCredentials; // Placeholder: In a real app, this would be byte[] and encrypted

    @Column(name = "enabled", nullable = false)
    private boolean enabled = true;

    @Column(name = "last_connection_test_at")
    private LocalDateTime lastConnectionTestAt;

    @Column(name = "last_connection_test_status", length = 50)
    private String lastConnectionTestStatus; // e.g., SUCCESS, FAILED
} 