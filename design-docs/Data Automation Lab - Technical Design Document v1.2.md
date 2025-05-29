# **Data Automation Lab (DALab) - Technical Design Document**

Version: 1.2  
Date: May 26, 2025  
Status: Draft  
Authors: DALab Co-Founders (via AI Collaboration)

## **1. Introduction**

This Technical Design Document (TDD) outlines the technical architecture and implementation plan for the Data Automation Lab (DALab) platform. It serves as a blueprint for developers, translating the product requirements defined in the "DALab PRD v2.1 (Strategic & Finalized)" into a concrete technical design. The goal is to build a scalable, reliable, secure, and AI-first platform for autonomous data lifecycle management.

This document leverages insights from the PRD, the "DALab (Data Automation Lab) _ Architecture Plan.docx," the "Policy Enforcement Engine.docx," and other supporting materials.

## **2. Goals of this Design**

This technical design aims to achieve the following, in line with the PRD:

1. Define a robust microservices architecture capable of supporting all specified Smart Agent functionalities and core platform services.  
2. Detail the technology stack, data models, API contracts, and inter-service communication mechanisms, including a comprehensive event-driven framework.  
3. Ensure the design meets the non-functional requirements for scalability, performance, reliability, security, and observability.  
4. Provide a clear technical foundation for multi-cloud support (GCP, AWS, Azure, OCI).  
5. Lay the groundwork for future platform extensibility and the incorporation of advanced AI capabilities.

## **3. Proposed Architecture**

As outlined in the PRD and Architecture Plan, DALab will employ a microservices-based architecture, deployed on Google Kubernetes Engine (GKE). Services will communicate primarily asynchronously via Apache Kafka, with RESTful APIs for synchronous interactions where appropriate. A central, extended Unity Catalog fork, backed by PostgreSQL, will serve as the primary metadata store.

### **3.1. High-Level Architectural Diagram**

*(Placeholder: A visual diagram here would depict the microservices, Kafka, PostgreSQL Catalog Store, GKE, Cloud Provider interfaces, UI Gateway, CLI, external authentication providers, and the flow of events to the Event Center. This diagram should reflect the flow described in "DALab (Data Automation Lab) _ Architecture Plan.docx" where SmartDiscovery feeds metadata to Unity Catalog, which is then used by SmartLabel, SmartArchival, SmartDeletion, and SmartCompliance, all driven by Policies and generating events.)*

### **3.2. Core Components & Technology Choices**

1. **Programming Languages:**  
   * **Backend Microservices:** Java (Leveraging its mature ecosystem, performance, and suitability for enterprise applications).  
   * **Frontend UI:** React with TypeScript (For a modern, responsive, and maintainable single-page application).  
2. **Containerization & Orchestration:**  
   * **Docker:** All microservices will be containerized.  
   * **Google Kubernetes Engine (GKE):** For deployment, scaling, and management of containerized applications. Helm charts will be used for deployment configuration.  
3. **Communication Bus (Asynchronous):**  
   * **Apache Kafka:** For event-driven communication between microservices. This supports decoupling, resilience, and scalability. Topics will be clearly named (e.g., dalab.discovery.asset.event, dalab.labeling.request, dalab.lifecycle.action.audit, dalab.compliance.alert).  
4. **Metadata Store:**  
   * **PostgreSQL (Cloud SQL preferred):** To back a forked and extended version of an open-source Unity Catalog. This provides a robust, relational store for rich metadata.  
5. **API Gateway (Internal/UI):**  
   * An API Gateway (e.g., Spring Cloud Gateway or a dedicated gateway solution) will manage and secure external access to backend APIs, particularly for the UI Gateway Service and CLI.  
6. **Configuration Management:**  
   * Spring Cloud Config server or HashiCorp Consul/Vault for managing externalized configurations and secrets. GCP Secret Manager for sensitive credentials.  
7. **Observability Stack:**  
   * **Logging:** Structured JSON logging.  
   * **Metrics:** Prometheus format, collected by a Prometheus server.  
   * **Tracing:** OpenTelemetry for distributed tracing across microservices.  
   * **Visualization:** Grafana for dashboards.

## **4. Data Model (High-Level)**

The Central Catalog (PostgreSQL) will house the core data entities. Key entities include:

1. **Asset:**  
   * asset_id (PK, UUID)  
   * asset_uri (Unique identifier in the source cloud)  
   * cloud_provider (GCP, AWS, Azure, OCI)  
   * service_type (e.g., GCS_BUCKET, S3_BUCKET, BIGQUERY_TABLE)  
   * name, description (business context)  
   * technical_metadata (JSONB: schema, size, creation_date, last_modified_date, region, etc.)  
   * dalab_discovered_ts, dalab_last_scanned_ts  
   * dalab_labels (ARRAY or link to a separate Labels table)  
   * dalab_usage_metrics (JSONB: last_access_ts, access_count)  
   * dalab_policy_status (JSONB: applied_policy_ids, compliance_status_per_regulation)  
   * dalab_lineage_info (JSONB: upstream_asset_ids, downstream_asset_ids)  
   * owner_id (FK to Users table or textual owner info)  
   * status (e.g., Active, Archived, Deleted_Pending, Deleted)  
2. **Policy:**  
   * policy_id (PK, UUID)  
   * policy_name, description  
   * policy_type (LABELING, ARCHIVAL, DELETION, COMPLIANCE)  
   * conditions (JSONB: rules defining scope and triggers)  
   * actions (JSONB: actions to take when conditions are met)  
   * status (Active, Inactive, Draft)  
   * created_by (FK to Users), created_ts, last_modified_ts  
   * version  
3. **Label:**  
   * label_id (PK, UUID)  
   * label_name (Unique)  
   * label_category (e.g., PII, Sensitivity, Business Domain)  
   * description  
4. **User:**  
   * user_id (PK, UUID)  
   * email (Unique)  
   * full_name  
   * hashed_password (if using local auth)  
   * oauth_provider_id  
   * roles (ARRAY referencing defined RBAC roles)  
5. **CloudConnection:**  
   * connection_id (PK, UUID)  
   * connection_name  
   * cloud_provider (GCP, AWS, Azure, OCI)  
   * credentials_ref (e.g., path in Secret Manager)  
   * status (Connected, Error)  
   * last_tested_ts  
6. **AuditLog:**  
   * log_id (PK, BIGSERIAL)  
   * timestamp  
   * user_id (FK, nullable for system actions)  
   * action_type (e.g., POLICY_CREATED, ASSET_LABELED, ASSET_ARCHIVED)  
   * target_entity_type, target_entity_id  
   * details (JSONB: relevant data about the action)

*(Further detailed schema design, including relationships and indexing strategies, will be part of specific microservice design phases.)*

## **5. Microservice Design Details**

Each microservice will be a Spring Boot (Java) application, containerized with Docker.

### **5.1. Discovery Service**

* **Purpose:** Discovers cloud resources, extracts metadata, and ingests behavioral insights.  
* **Key Technologies:** Java, Spring Boot, GCP/AWS/Azure/OCI SDKs, Kafka Producer.  
* **Interactions:** Reads cloud provider APIs (Asset Inventory, Logging); Publishes asset events to Kafka topic dalab.discovery.asset.event (or dalab.discovery.asset.created); May call Catalog Service API for initial checks or enrichment.  
* **Scalability & Reliability:** As detailed previously.

### **5.2. AutoLabel (SmartLabel) Service**

* **Purpose:** Applies labels to data assets based on rules and AI/ML models.  
* **Key Technologies:** Java, Spring Boot, Rule Engine library (e.g., Drools, EasyRules), LLM client libraries, Kafka Consumer/Producer.  
* **Interactions:** Consumes from dalab.discovery.asset.event or dalab.labeling.request Kafka topic; Calls Catalog Service API to fetch asset metadata and update labels; Calls external LLM APIs.  
* **Scalability & Reliability:** As detailed previously.

### **5.3. AutoArchival Service & 5.4. AutoDelete Service**

* **Purpose:** Enforce archival and deletion policies.  
* **Key Technologies:** Java, Spring Boot, Cloud Storage SDKs (GCP, AWS, etc.), Kafka Consumer/Producer.  
* **Interactions:** Consumes policy updates; Periodically queries Catalog Service API for assets matching active policies; Calls Cloud Storage APIs to move/delete data; Calls Catalog Service API to update asset status; Publishes audit events to dalab.lifecycle.action.audit Kafka topic.  
* **Scalability & Reliability:** As detailed previously.

### **5.5. SmartCompliance Service**

* **Purpose:** Monitors data assets against compliance regulations.  
* **Key Technologies:** Java, Spring Boot, Kafka Consumer/Producer.  
* **Interactions:** Consumes policy updates; Periodically queries Catalog Service API; Evaluates against compliance rules; Publishes alert events to dalab.compliance.alert Kafka topic; May call Reporting Service API.  
* **Scalability & Reliability:** As detailed previously.

### **5.6. Central Catalog Service**

* **Purpose:** The authoritative source for all data asset metadata.  
* **Key APIs (RESTful, OpenAPI documented):** As detailed in PRD, including asset CRUD, metadata updates, and search.  
* **Key Technologies:** Java, Spring Boot, Spring Data JPA/Hibernate, PostgreSQL driver.  
* **Scalability & Reliability:** As detailed previously.

### **5.7. Reporting & Notification Service**

* **Purpose:** Aggregates data for reports and manages notifications.  
* **Key APIs (RESTful, OpenAPI documented):** For cost savings, compliance summaries, governance effectiveness.  
* **Key Technologies:** Java, Spring Boot, Kafka Consumer, SQL for aggregation, Email/Slack/Teams SDKs.  
* **Scalability & Reliability:** As detailed previously.

### **5.8. Policy Enforcement Engine Service**

* **Purpose:** Core engine for parsing, interpreting, and triggering actions based on all defined policies.  
* **Key APIs (RESTful, OpenAPI documented):** Policy CRUD and evaluation triggers.  
* **Key Technologies:** Java, Spring Boot, Rule Engine library, Kafka Producer.  
* **Scalability & Reliability:** As detailed previously.

### **5.9. UI (Gateway) Service**

* **Purpose:** Provides the frontend interface and acts as a gateway to backend services for the UI.  
* **Key Technologies:** Node.js/Express.js (if BFF) or simple static file server for React build.  
* **Scalability & Reliability:** As detailed previously.

## **6. Event-Driven Architecture & Event Center**

To enable a highly responsive, extensible, and customizable platform, DALab will feature an Event Center. This center will consume, display, and allow users to act upon events generated by the various Smart Agents and platform components.

### **6.1. Event Handling Mechanism**

* **Kafka as the Backbone:** All significant events generated by DALab microservices will be published to designated Apache Kafka topics. This ensures reliable, asynchronous event distribution.  
* **Event Center Consumers:** The Event Center backend (potentially part of the Reporting & Notification Service or a dedicated service) will consume these events for display and for triggering user-defined actions/notifications.

### **6.2. Event Format Strategy**

* **Primary Format for Internal Kafka Messages: Protobuf (Protocol Buffers)**  
  * **Justification:** For internal, high-throughput event streams between microservices, Protobuf is the recommended primary format. It offers superior performance due to:  
    * **Compact Binary Representation:** Significantly smaller message sizes compared to JSON, reducing network bandwidth and Kafka storage requirements.  
    * **Fast Serialization/Deserialization:** Efficient binary processing leads to lower CPU usage and faster message handling.  
    * **Strong Schema Enforcement & Evolution:** Schemas defined in .proto files ensure data integrity and provide robust mechanisms for backward and forward compatibility as event structures evolve. This is crucial for a microservices architecture.  
  * Requires .proto definitions and generated code for serialization/deserialization.  
* **Schema Definition & Versioning (for Protobuf):**  
  * Clear schemas for each event type will be defined and maintained using .proto definitions.  
  * Event schemas will be versioned (e.g., using package names or options within .proto files, and reflected in a schemaVersion field in the event wrapper) to allow for evolution without breaking existing consumers. A schema registry (like Confluent Schema Registry, which supports Protobuf) is highly recommended for managing and enforcing these schemas in a Kafka environment.  
* **Parquet:**  
  * **Not suitable for individual Kafka event messages.** Parquet is a columnar *storage* format optimized for batch analytical queries.

### **6.3. General Event Structure (Conceptual Wrapper)**

Each event published to Kafka will conceptually adhere to a common wrapper structure providing metadata about the event itself. The payload will be Protobuf serialized bytes.

// Conceptual Wrapper - actual on-wire payload is Protobuf  
{  
  "eventId": "uuid",  
  "eventTimestamp": "ISO8601_timestamp",  
  "eventType": "ServiceName.Entity.Action", // e.g., Asset.Discovered  
  "eventSource": "service_name", // e.g., SmartDiscovery  
  "schemaVersion": "1.0", // Version of the event payload schema  
  "correlationId": "uuid", // (Optional)  
  "tenantId": "uuid", // (If multi-tenant)  
  "userId": "uuid", // (Optional)  
  "payload": { /\* Protobuf serialized bytes for the specific event type \*/ }  
}

### **6.4. Detailed Event Definitions**

*(This section details relevant events for each Smart Agent and platform-wide occurrences using the naming convention and payload details as previously defined. The specific on-wire format of the "payload" part will be Protobuf for all internal events.)*

#### **6.4.1. SmartDiscovery Agent Events**

* **Asset Lifecycle & Metadata Events:** Asset.Discovered, Asset.TechnicalMetadata.Updated, Asset.BusinessMetadata.Suggested, Asset.BusinessMetadata.Updated, Asset.Deleted.FromSource  
* **Access & Usage Pattern Events:** Asset.Accessed, Asset.AccessPattern.AnomalyDetected, Asset.BecameDormant  
* **Discovery Process Events:** Discovery.Scan.Started, Discovery.Scan.Completed, Discovery.Scan.Failed, Discovery.SourceConnection.StatusChanged

#### **6.4.2. SmartLabel (AutoLabel) Agent Events**

* **Asset Labeling Events:** Asset.Label.Applied, Asset.Label.Updated, Asset.Label.Removed, Asset.Label.Suggestion.PendingReview, Asset.Label.Suggestion.Accepted, Asset.Label.Suggestion.Rejected  
* **Labeling Process Events:** Labeling.Job.Started, Labeling.Job.Completed, Labeling.Job.Failed  
* **Label Taxonomy Events:** Taxonomy.LabelDefinition.Created, Taxonomy.LabelDefinition.Updated, Taxonomy.LabelDefinition.Deleted

#### **6.4.3. SmartArchival (AutoArchival) Agent Events**

* **Asset Archival Lifecycle Events:** Asset.Archival.Candidate.Identified, Asset.Archival.Process.Initiated, Asset.Archival.Process.Completed  
* **(If Retrieval is a feature):** Asset.Retrieval.Request.Received, Asset.Retrieval.Process.Initiated, Asset.Retrieval.Process.Completed  
* **Archival Policy & Process Events:** Archival.PolicyEvaluation.Cycle.Started, Archival.PolicyEvaluation.Cycle.Completed

#### **6.4.4. SmartDeletion (AutoDelete) Agent Events**

* **Asset Deletion Lifecycle Events:** Asset.Deletion.Candidate.Identified, Asset.Deletion.Quarantine.Initiated, Asset.Deletion.Quarantine.Expired, Asset.Deletion.Process.Initiated, Asset.Deletion.Process.Completed  
* **Deletion Policy & Process Events:** Deletion.PolicyEvaluation.Cycle.Started, Deletion.PolicyEvaluation.Cycle.Completed

#### **6.4.5. SmartCompliance Agent Events**

* **Compliance Status & Violation Events:** Compliance.Violation.Detected, Compliance.Violation.Status.Updated, Compliance.Risk.Identified, Compliance.Control.Effectiveness.Changed  
* **Compliance Process Events:** Compliance.Scan.Scheduled, Compliance.Scan.Started, Compliance.Scan.Completed, Compliance.Scan.Failed, Compliance.Report.Generated

#### **6.4.6. Platform-Wide & Policy Engine Events**

* **Policy Lifecycle Events:** Policy.Created, Policy.Updated, Policy.Deleted, Policy.Activated, Policy.Deactivated, Policy.Execution.Started, Policy.Execution.Completed  
* **User & Access Management Events:** User.Created, User.Login.Success, User.Login.Failed, User.Role.Assigned / User.Role.Changed, User.Role.Revoked  
* **System & Configuration Events:** System.Configuration.Parameter.Updated, System.Health.Status.Changed

### **6.5. Event Center UI (Conceptual)**

The UI for the Event Center itself should allow:

* **Event Stream Viewing & Filtering:** Real-time display, search by various event metadata fields.  
* **Event Details Drill-down.**  
* **Subscription & Notification Rules:** User-defined rules to act on events (e.g., send email, webhook).  
* **Action Trigger Configuration:** UI for defining automated actions based on event patterns.  
* **Audit Log of Event Center Actions.**

## **7. Cross-Cutting Concerns**

### **7.1. Authentication & Authorization**

* **Authentication:** OAuth 2.0 / OIDC with external providers (Google, Facebook, Auth0/Okta) managed via **Keycloak**. Email/Password auth flow also handled by Keycloak. JWTs issued by Keycloak upon successful authentication.  
* **Authorization (RBAC):** Keycloak JWTs contain user roles/permissions. An API Gateway and/or individual microservices will validate JWTs and enforce permissions.

### **7.2. Logging, Monitoring, Alerting**

* As detailed previously. Events from the Event Center itself (e.g., rule triggered, action failed) should also be logged.

### **7.3. Security**

* As detailed previously. Event payloads might contain sensitive identifiers, so Kafka topic security and consumer authorization are important.

### **7.4. Deployment**

* As detailed previously.

## **8. Technology Choices Justification**

* Protobuf for Kafka Events: Chosen as the primary format for all internal Kafka messages for its efficiency in size and processing speed, and robust schema evolution capabilities critical for a high-performance, scalable microservices architecture.  
  (Other technology choices justified as previously.)

## **9. Scalability & Performance Design**

* **Kafka for Events:** Inherently scalable for high-volume event ingestion and processing.  
* **Event Consumers:** Event Center consumers can be scaled independently.  
* Protobuf Payload Efficiency: Contributes to better network utilization, faster Kafka processing, and reduced storage footprint compared to text-based formats like JSON for high-volume event streams.  
  (Other scalability points as previously.)

## **10. Integration Points**

* Event Center Actions: The Event Center will become a key integration point itself, potentially triggering external systems via webhooks based on DALab events.  
  (Other integration points as previously.)

## **11. Risks and Mitigation**

1. **Event Storm/Overload:**  
   * **Risk:** Too many low-value events overwhelming Kafka or the Event Center UI.  
   * **Mitigation:** Careful selection of what constitutes an "event." Implement event sampling, aggregation, or summarization strategies for very high-frequency occurrences. Provide robust filtering in Event Center UI.  
2. **Complexity of Event Correlation & Action Rules:**  
   * **Risk:** Users defining overly complex or conflicting event-action rules.  
   * **Mitigation:** Intuitive rule builder UI with validation. Clear documentation. Start with a simpler set of supported actions.  
3. **Schema Management for Events (Protobuf):**  
   * **Risk:** Protobuf schema evolution, if not managed carefully, can break consumers.  
   * Mitigation: Implement strict schema versioning practices for .proto files. Strongly recommend using a Schema Registry (e.g., Confluent Schema Registry) for managing and enforcing Protobuf schemas in Kafka.  
     (Other risks as previously.)

## **12. Future Architectural Evolution**

1. **Advanced Event Processing Engine:** Integrate a complex event processing (CEP) engine (e.g., Apache Flink) for sophisticated pattern detection and real-time analytics on event streams.  
2. AI-Driven Event Triaging & Action Suggestion: ML models to prioritize events for users or suggest appropriate automated responses.  
   (Other future points as previously.)

This updated Technical Design Document now thoroughly integrates the Event-Driven Architecture and Event Center concepts, standardizing on Protobuf for internal Kafka communications to ensure performance and scalability.