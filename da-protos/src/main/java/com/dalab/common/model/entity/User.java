package com.dalab.common.model.entity;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DALab User Entity
 * 
 * Stores information about DALab users. User authentication and primary user attributes 
 * are managed by Keycloak. This table stores DALab-specific attributes and a link to the Keycloak user.
 * 
 * @author DALab Team
 * @version 1.0
 * @since 1.0
 */
@Entity
@Table(name = "dalab_users", schema = "dalab_common",
       indexes = {
           @Index(name = "idx_user_keycloak_subject_id", columnList = "keycloakSubjectId", unique = true),
           @Index(name = "idx_user_email", columnList = "email", unique = true),
           @Index(name = "idx_user_roles", columnList = "roles")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    /**
     * Internal DALab unique identifier for the user
     */
    @Id
    @Column(name = "user_id", columnDefinition = "UUID")
    private UUID userId;

    /**
     * Unique subject identifier from Keycloak. Essential for linking.
     */
    @Column(name = "keycloak_subject_id", length = 255, unique = true)
    private String keycloakSubjectId;

    /**
     * User's email address
     */
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    @Column(name = "email", length = 255, nullable = false, unique = true)
    private String email;

    /**
     * User's full name
     */
    @Size(max = 255, message = "Full name cannot exceed 255 characters")
    @Column(name = "full_name", length = 255)
    private String fullName;

    /**
     * Array of DALab role names associated with the user (e.g., {"ADMIN", "DATA_ENGINEER"})
     */
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "roles", columnDefinition = "text[]")
    private List<String> roles;

    /**
     * URL to the user's profile photo
     */
    @Size(max = 2048, message = "Profile photo URL cannot exceed 2048 characters")
    @Column(name = "profile_photo_url", length = 2048)
    private String profilePhotoUrl;

    /**
     * User's job title
     */
    @Size(max = 255, message = "Job title cannot exceed 255 characters")
    @Column(name = "job_title", length = 255)
    private String jobTitle;

    /**
     * User's department
     */
    @Size(max = 255, message = "Department cannot exceed 255 characters")
    @Column(name = "department", length = 255)
    private String department;

    /**
     * User's phone number
     */
    @Size(max = 50, message = "Phone number cannot exceed 50 characters")
    @Column(name = "phone_number", length = 50)
    private String phoneNumber;

    /**
     * Timestamp of user record creation
     */
    @Column(name = "created_ts", nullable = false, updatable = false)
    private Instant createdTs;

    /**
     * Timestamp of last modification to user record
     */
    @Column(name = "last_modified_ts", nullable = false)
    private Instant lastModifiedTs;

    /**
     * Default constructor that generates a new UUID for userId
     */
    public User(String email, String fullName) {
        this.userId = UUID.randomUUID();
        this.email = email;
        this.fullName = fullName;
    }

    /**
     * JPA lifecycle callback to set creation timestamp
     */
    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdTs = now;
        this.lastModifiedTs = now;
        if (this.userId == null) {
            this.userId = UUID.randomUUID();
        }
    }

    /**
     * JPA lifecycle callback to update modification timestamp
     */
    @PreUpdate
    protected void onUpdate() {
        this.lastModifiedTs = Instant.now();
    }

    /**
     * Check if user has a specific role
     * 
     * @param role the role to check
     * @return true if user has the role, false otherwise
     */
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }

    /**
     * Check if user is an admin
     * 
     * @return true if user has ADMIN role, false otherwise
     */
    public boolean isAdmin() {
        return hasRole("ADMIN");
    }

    /**
     * Check if user is a data engineer
     * 
     * @return true if user has DATA_ENGINEER role, false otherwise
     */
    public boolean isDataEngineer() {
        return hasRole("DATA_ENGINEER");
    }

    /**
     * Check if user is a CDO/VP
     * 
     * @return true if user has CDO or VP role, false otherwise
     */
    public boolean isCdoOrVp() {
        return hasRole("CDO") || hasRole("VP");
    }
} 