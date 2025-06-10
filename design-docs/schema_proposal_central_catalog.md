# DALab Central Catalog Service - Detailed Schema Proposal

This document outlines the proposed detailed database schema for the Central Catalog service, primarily managed by the `da-catalog` microservice. It is based on the Data Automation Lab Technical Design Document, UI Plan, and API Design Document.

## General Conventions:
- All primary keys are `NOT NULL`.
- Timestamps (`*_ts`) are `TIMESTAMP WITH TIME ZONE`. `created_ts` and `last_modified_ts` often default to `CURRENT_TIMESTAMP`.
- `user_id` fields refer to `dalab_users.user_id`.
- PostgreSQL syntax and data types are assumed.

---

## 1. `dalab_users` Table
Stores information about DALab users. User authentication and primary user attributes are managed by Keycloak. This table stores DALab-specific attributes and a link to the Keycloak user.

| Column Name           | Data Type                     | Constraints                                          | Description                                                                 |
|-----------------------|-------------------------------|------------------------------------------------------|-----------------------------------------------------------------------------|
| `user_id`             | UUID                          | PK, NOT NULL                                         | Internal DALab unique identifier for the user.                            |
| `keycloak_subject_id` | VARCHAR(255)                  | UNIQUE, NULLABLE                                     | Unique subject identifier from Keycloak. Essential for linking.             |
| `email`               | VARCHAR(255)                  | UNIQUE, NOT NULL                                     | User's email address.                                                       |
| `full_name`           | VARCHAR(255)                  |                                                      | User's full name.                                                           |
| `roles`               | TEXT[]                        |                                                      | Array of DALab role names associated with the user (e.g., `{"ADMIN", "DATA_ENGINEER"}`). |
| `profile_photo_url`   | VARCHAR(2048)                 |                                                      | URL to the user's profile photo.                                            |
| `job_title`           | VARCHAR(255)                  |                                                      | User's job title.                                                           |
| `department`          | VARCHAR(255)                  |                                                      | User's department.                                                          |
| `phone_number`        | VARCHAR(50)                   |                                                      | User's phone number.                                                        |
| `created_ts`          | TIMESTAMP WITH TIME ZONE      | NOT NULL, DEFAULT CURRENT_TIMESTAMP                  | Timestamp of user record creation.                                          |
| `last_modified_ts`    | TIMESTAMP WITH TIME ZONE      | NOT NULL, DEFAULT CURRENT_TIMESTAMP                  | Timestamp of last modification to user record.                              |

**Indexes:**
- PK on `user_id`.
- UNIQUE index on `keycloak_subject_id`.
- UNIQUE index on `email`.
- GIN index on `roles` (for searching within the array).

---

## 2. `dalab_labels` Table
Defines the taxonomy of labels that can be applied to assets.

| Column Name        | Data Type                | Constraints                               | Description                                                                 |
|--------------------|--------------------------|-------------------------------------------|-----------------------------------------------------------------------------|
| `label_id`         | UUID                     | PK, NOT NULL                              | Unique identifier for the label definition.                                 |
| `label_name`       | VARCHAR(255)             | UNIQUE, NOT NULL                          | The actual name of the label (e.g., "PII", "Confidential-Internal").       |
| `label_category`   | VARCHAR(100)             |                                           | Category of the label (e.g., "Sensitivity", "Data Type", "Business Domain"). |
| `description`      | TEXT                     |                                           | Detailed description of what the label represents.                          |
| `created_by_user_id` | UUID                   | FK to `dalab_users.user_id`, NULLABLE     | User who defined this label. Nullable if system-defined.                 |
| `created_ts`       | TIMESTAMP WITH TIME ZONE   | NOT NULL, DEFAULT CURRENT_TIMESTAMP       | Timestamp of label definition creation.                                     |
| `last_modified_ts` | TIMESTAMP WITH TIME ZONE   | NOT NULL, DEFAULT CURRENT_TIMESTAMP       | Timestamp of last modification to label definition.                         |

**Indexes:**
- PK on `label_id`.
- UNIQUE index on `label_name`.
- Index on `label_category`.
- Index on `created_by_user_id`.

---

## 3. `dalab_asset_label_assignments` Table
Join table for the many-to-many relationship between assets and labels. Records which labels are applied to which assets.

| Column Name           | Data Type                | Constraints                               | Description                                                              |
|-----------------------|--------------------------|-------------------------------------------|--------------------------------------------------------------------------|
| `asset_id`            | UUID                     | PK, FK to `dalab_assets.asset_id`, NOT NULL | Identifier of the asset being labeled.                                   |
| `label_id`            | UUID                     | PK, FK to `dalab_labels.label_id`, NOT NULL | Identifier of the label being applied.                                   |
| `assigned_by_user_id` | UUID                   | FK to `dalab_users.user_id`, NULLABLE     | User who assigned this label. Nullable if assigned by system/automation. |
| `assigned_ts`         | TIMESTAMP WITH TIME ZONE   | NOT NULL, DEFAULT CURRENT_TIMESTAMP       | Timestamp when the label was assigned.                                   |
| `confidence_score`    | DOUBLE PRECISION         |                                           | Confidence score if the label was suggested by an ML model (0.0 to 1.0). |
| `source`              | VARCHAR(50)              |                                           | Source of the assignment (e.g., 'USER', 'SMART_LABEL_RULE', 'SMART_LABEL_ML'). |

**Indexes:**
- Composite PK on (`asset_id`, `label_id`).
- Index on `assigned_by_user_id`.

---

## 4. `dalab_policies` Table
Stores definitions for various types of automation policies.

| Column Name                 | Data Type                | Constraints                               | Description                                                                   |
|-----------------------------|--------------------------|-------------------------------------------|-------------------------------------------------------------------------------|
| `policy_id`                 | UUID                     | PK, NOT NULL                              | Unique identifier for the policy.                                             |
| `policy_name`               | VARCHAR(255)             | NOT NULL                                  | User-friendly name for the policy.                                            |
| `description`               | TEXT                     |                                           | Detailed description of the policy's purpose and logic.                     |
| `policy_type`               | VARCHAR(50)              | NOT NULL                                  | Type of policy (e.g., 'LABELING', 'ARCHIVAL', 'DELETION', 'COMPLIANCE').    |
| `conditions`                | JSONB                    | NOT NULL                                  | Rules defining the scope and triggers for the policy (e.g., asset filters). |
| `actions`                   | JSONB                    | NOT NULL                                  | Actions to be taken when conditions are met (e.g., apply label, archive data).|
| `status`                    | VARCHAR(20)              | NOT NULL                                  | Current status of the policy (e.g., 'ACTIVE', 'INACTIVE', 'DRAFT').           |
| `version`                   | INTEGER                  | NOT NULL, DEFAULT 1                       | Version number of the policy, for tracking changes.                           |
| `created_by_user_id`        | UUID                   | FK to `dalab_users.user_id`, NULLABLE     | User who created this policy.                                                 |
| `created_ts`                | TIMESTAMP WITH TIME ZONE   | NOT NULL, DEFAULT CURRENT_TIMESTAMP       | Timestamp of policy creation.                                                 |
| `last_modified_ts`          | TIMESTAMP WITH TIME ZONE   | NOT NULL, DEFAULT CURRENT_TIMESTAMP       | Timestamp of last modification.                                               |
| `last_modified_by_user_id`  | UUID                   | FK to `dalab_users.user_id`, NULLABLE     | User who last modified this policy.                                           |

**Indexes:**
- PK on `policy_id`.
- Index on `policy_name`.
- Index on `policy_type`.
- Index on `status`.
- Index on `created_by_user_id`.
- Index on `last_modified_by_user_id`.
- GIN index on `conditions` and `actions` if specific paths are frequently queried.

---

## 5. `dalab_assets` Table
Central repository for metadata about discovered data assets.

| Column Name               | Data Type                | Constraints                               | Description                                                                   |
|---------------------------|--------------------------|-------------------------------------------|-------------------------------------------------------------------------------|
| `asset_id`                | UUID                     | PK, NOT NULL                              | Unique DALab identifier for the data asset.                                   |
| `asset_uri`               | VARCHAR(2048)            | UNIQUE, NOT NULL                          | Unique identifier of the asset in its source cloud system (e.g., S3 URI, BigQuery table ID). |
| `cloud_provider`          | VARCHAR(20)              | NOT NULL                                  | Cloud provider (e.g., 'GCP', 'AWS', 'AZURE', 'OCI').                          |
| `service_type`            | VARCHAR(50)              | NOT NULL                                  | Cloud service type (e.g., 'GCS_BUCKET', 'S3_BUCKET', 'BIGQUERY_TABLE').       |
| `asset_name`              | VARCHAR(255)             |                                           | Business name or user-defined alias for the asset.                            |
| `description`             | TEXT                     |                                           | Business description or context for the asset.                                |
| `technical_metadata`      | JSONB                    |                                           | Technical details (schema, size, creation date, last modified, region, etc.). |
| `dalab_discovered_ts`     | TIMESTAMP WITH TIME ZONE   |                                           | Timestamp when DALab first discovered this asset.                             |
| `dalab_last_scanned_ts`   | TIMESTAMP WITH TIME ZONE   |                                           | Timestamp when DALab last scanned/updated this asset's metadata.              |
| `dalab_usage_metrics`     | JSONB                    |                                           | Usage information (e.g., last access timestamp, access frequency).            |
| `dalab_policy_status`     | JSONB                    |                                           | Status related to applied policies (e.g., applied policy IDs, compliance status per regulation). Example: `{"applied_policy_ids": ["uuid1", "uuid2"], "compliance_HIPAA": "COMPLIANT"}` |
| `dalab_lineage_info`      | JSONB                    |                                           | Information about data lineage (e.g., upstream and downstream asset IDs). Example: `{"upstream_asset_ids": ["uuid_A"], "downstream_asset_ids": ["uuid_C"]}` |
| `owner_info`              | TEXT                     |                                           | Textual information about the asset's owner (e.g., email, team name).         |
| `status`                  | VARCHAR(20)              |                                           | Current lifecycle status of the asset (e.g., 'ACTIVE', 'ARCHIVED', 'PENDING_DELETION', 'DELETED'). |
| `created_ts`              | TIMESTAMP WITH TIME ZONE   | NOT NULL, DEFAULT CURRENT_TIMESTAMP       | Timestamp of asset record creation in DALab.                                  |
| `last_modified_ts`        | TIMESTAMP WITH TIME ZONE   | NOT NULL, DEFAULT CURRENT_TIMESTAMP       | Timestamp of last modification to asset record in DALab.                      |

**Indexes:**
- PK on `asset_id`.
- UNIQUE index on `asset_uri`.
- Index on `cloud_provider`.
- Index on `service_type`.
- Index on `status`.
- Index on `asset_name` (for searching).
- GIN indexes on JSONB fields (`technical_metadata`, `dalab_usage_metrics`, `dalab_policy_status`, `dalab_lineage_info`) if specific paths within them are frequently queried.

---

## 6. `dalab_cloud_connections` Table
Stores configuration for connecting to different cloud provider accounts/projects.

| Column Name                 | Data Type                | Constraints                               | Description                                                                   |
|-----------------------------|--------------------------|-------------------------------------------|-------------------------------------------------------------------------------|
| `connection_id`             | UUID                     | PK, NOT NULL                              | Unique identifier for the cloud connection setup.                             |
| `connection_name`           | VARCHAR(255)             | UNIQUE, NOT NULL                          | User-friendly name for this connection.                                       |
| `cloud_provider`            | VARCHAR(20)              | NOT NULL                                  | Cloud provider (e.g., 'GCP', 'AWS', 'AZURE', 'OCI').                          |
| `credentials_ref`           | VARCHAR(1024)            | NOT NULL                                  | Reference to the credentials (e.g., path in Secret Manager, encrypted blob).  |
| `status`                    | VARCHAR(20)              | NOT NULL                                  | Status of the connection (e.g., 'CONNECTED', 'ERROR', 'PENDING_TEST').        |
| `last_tested_ts`            | TIMESTAMP WITH TIME ZONE   |                                           | Timestamp when the connection was last successfully tested.                   |
| `created_by_user_id`        | UUID                   | FK to `dalab_users.user_id`, NULLABLE     | User who configured this connection.                                          |
| `created_ts`                | TIMESTAMP WITH TIME ZONE   | NOT NULL, DEFAULT CURRENT_TIMESTAMP       | Timestamp of connection setup.                                                |
| `last_modified_ts`          | TIMESTAMP WITH TIME ZONE   | NOT NULL, DEFAULT CURRENT_TIMESTAMP       | Timestamp of last modification.                                               |
| `last_modified_by_user_id`  | UUID                   | FK to `dalab_users.user_id`, NULLABLE     | User who last modified this connection setup.                                 |

**Indexes:**
- PK on `connection_id`.
- UNIQUE index on `connection_name`.
- Index on `cloud_provider`.
- Index on `status`.
- Index on `created_by_user_id`.
- Index on `last_modified_by_user_id`.

---

## 7. `dalab_audit_logs` Table
Records significant actions and events occurring within the DALab platform for auditing and tracking.

| Column Name           | Data Type                | Constraints                               | Description                                                                   |
|-----------------------|--------------------------|-------------------------------------------|-------------------------------------------------------------------------------|
| `log_id`              | BIGSERIAL                | PK, NOT NULL                              | Auto-incrementing unique identifier for the log entry.                        |
| `event_timestamp`     | TIMESTAMP WITH TIME ZONE   | NOT NULL, DEFAULT CURRENT_TIMESTAMP       | Timestamp when the event occurred.                                            |
| `user_id`             | UUID                     | FK to `dalab_users.user_id`, NULLABLE     | User who performed the action. Nullable for system-initiated events.        |
| `action_type`         | VARCHAR(100)             | NOT NULL                                  | Type of action performed (e.g., 'POLICY_CREATED', 'ASSET_LABELED', 'USER_LOGIN'). |
| `target_entity_type`  | VARCHAR(50)              |                                           | Type of entity affected by the action (e.g., 'Asset', 'Policy', 'User').      |
| `target_entity_id`    | VARCHAR(255)             |                                           | Identifier of the affected entity (can be UUID or other string ID).           |
| `details`             | JSONB                    |                                           | Additional relevant data about the event or action (e.g., changes made).    |
| `correlation_id`      | UUID                     |                                           | Optional ID to correlate related log entries or events.                       |
| `component_source`    | VARCHAR(50)              |                                           | DALab component that generated the log (e.g., 'SmartDiscovery', 'PolicyEngine'). |

**Indexes:**
- PK on `log_id`.
- Index on `event_timestamp`.
- Index on `user_id`.
- Index on `action_type`.
- Index on `target_entity_type`, `target_entity_id` (composite or individual).
- Index on `correlation_id`.
- Index on `component_source`.

---

This schema provides a foundation for the Central Catalog service. It will need to be translated into JPA entities within the `da-catalog` microservice. Further refinements may be needed as implementation progresses. 