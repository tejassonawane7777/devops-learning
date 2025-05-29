# DALab Project TODOs

---
*All previously listed TODO items (as of [Current Date/Session ID]) have been addressed through discussion. Decisions and refined plans have been logged in `docs/workinglog.md`.*

*This file can be used for new TODOs that arise during the implementation phase, or a dedicated project tracking tool can be used.*
---

## Central Catalog Service (`da-catalog`)
- TODO: Finalize the detailed database schema for all entities (Asset, Label, etc.) based on the TDD, including relationships, indexing, and any extensions to the Unity Catalog fork.
- ✅ COMPLETED: Implement security (RBAC) using `@PreAuthorize` and configure Keycloak integration.
- TODO: Generate OpenAPI documentation.
- TODO: Create Dockerfile for `da-catalog`.
- TODO: Write unit and integration tests.

## Policy Enforcement Engine Service (`da-policyengine`)
- TODO: Select and integrate a specific Rule Engine library (e.g., Drools, EasyRules) as mentioned in TDD. This is a prerequisite for implementing policy evaluation logic.

## Reporting & Notification Service (`da-reporting`)
- TODO: Specify the exact data sources and aggregation logic for each report (`cost-savings`, `compliance-posture`, `governance-effectiveness`, `system-operations`).
- TODO: Choose and integrate SDKs for Email/Slack/Teams notifications.

## SmartLabel (AutoLabel) Service (`da-autolabel`)
- ✅ COMPLETED: Set up access to and define integration patterns for the chosen LLM client libraries.
- ✅ COMPLETED: Implement comprehensive LLM integration with multiple providers (OpenAI, Ollama).
- ✅ COMPLETED: Create LLM client abstraction layer with advanced capabilities.
- ✅ COMPLETED: Implement intelligent prompt engineering and response parsing.
- ✅ COMPLETED: Add confidence-based filtering and batch processing support.
- ✅ COMPLETED: Create comprehensive REST API with full RBAC integration.
- TODO: Detail the "Feedback for Active Learning (Differentiated Approach)" mechanism and how `POST /labeling/feedback` will be processed.
- TODO: Implement database persistence for labeling jobs and feedback.
- TODO: Add Google Gemini/Vertex AI client implementation.
- TODO: Create comprehensive unit and integration tests.

## SmartArchive (AutoArchival) Service (`da-autoarchival`)
- ✅ COMPLETED: Decide on the specific cloud archival storage service (AWS S3 Glacier, Azure Blob Archive, GCP Cloud Storage).
- ✅ COMPLETED: Implement the interaction with the chosen archival storage, including:
    - ✅ Adding necessary SDK dependencies.
    - ✅ Configuring client beans and credentials securely.
    - ✅ Implementing archival (upload) and restoration logic in the service layer.

## SmartDelete (AutoDelete) Service (`da-autodelete`)
- ✅ COMPLETED: Identify specific data sources for deletion (databases, cloud storage services).
- ✅ COMPLETED: For each source, implement secure deletion logic, including:
    - ✅ Adding necessary SDKs/libraries.
    - ✅ Handling credentials and connections securely.
    - ✅ Implementing robust deletion operations (consider soft-delete, audit logging) in the service layer.

## Administration Service (`da-admin-service`)
- TODO: Define how system logs from various microservices will be aggregated or accessed by `GET /admin/system-logs` (e.g., central logging platform like ELK stack, or direct querying if logs are stored in a common way).
- TODO: Specify how `GET /admin/job-statuses` will collect and aggregate job statuses from potentially different job management systems in various microservices.

## General Project Setup / Cross-cutting Concerns
- ✅ COMPLETED: Refactor `getAuthenticatedUserId()` placeholder method in controllers to use Spring Security context for actual user ID retrieval.

## Next Priority Tasks
- ✅ COMPLETED: Complete Easy Rules integration for `da-policyengine` service
- ✅ COMPLETED: Implement LLM integration for `da-autolabel` service  
- TODO: Create shared protobuf schemas (`da-protos` project)
- TODO: Implement inter-service communication using OpenFeign
- TODO: Add comprehensive unit and integration tests
- TODO: Create Docker configurations for all services
- TODO: Set up centralized configuration management
- TODO: Implement database persistence layers for remaining services
- TODO: Add Google Gemini/Vertex AI support to auto-labeling service
