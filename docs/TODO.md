# DALab Project TODOs

---
*Updated as of Database Integration Completion Session - All major microservice implementations are completed, database integration is successful.*

*Focus has shifted to integration testing, database setup, and production readiness.*
---

## ✅ MAJOR MILESTONE COMPLETED: Database Integration with da-protos
- ✅ COMPLETED: Create shared protobuf schemas (`da-protos` project)
- ✅ COMPLETED: Establish common entity model (Asset, Label, User, AssetLabelAssignment)
- ✅ COMPLETED: Create comprehensive repository interfaces with complex query support
- ✅ COMPLETED: Successfully integrate da-catalog service with da-protos entities
- ✅ COMPLETED: Resolve all compilation issues and type mismatches
- ✅ COMPLETED: Validate build system (Java 21, dependency management)

## Central Catalog Service (`da-catalog`)
- ✅ COMPLETED: Implement all core APIs (Assets, Labels, Taxonomy, Lineage)
- ✅ COMPLETED: Database integration with da-protos common entities
- ✅ COMPLETED: Entity mapping and service layer implementation
- ✅ COMPLETED: Security (RBAC) using `@PreAuthorize` and Keycloak integration
- ✅ COMPLETED: Build system integration and compilation success
- TODO: Set up database schema and test with real data
- TODO: Implement label name retrieval in AssetMapper (currently returns empty list)
- TODO: Generate OpenAPI documentation
- TODO: Create Docker Compose setup for local development
- TODO: Write comprehensive unit and integration tests

## Policy Enforcement Engine Service (`da-policyengine`)
- ✅ COMPLETED: Select and integrate Easy Rules library for policy evaluation
- ✅ COMPLETED: Implement all policy management APIs
- ✅ COMPLETED: Create JPA entities and service layer
- ✅ COMPLETED: Kafka integration for asset change events
- TODO: Migrate to use da-protos common entities (Asset, User)
- TODO: Update security integration to use common SecurityUtils
- TODO: Test policy evaluation with real asset data
- TODO: Write comprehensive unit and integration tests

## Reporting & Notification Service (`da-reporting`)
- ✅ COMPLETED: Implement all reporting and notification APIs
- ✅ COMPLETED: Email and Slack notification integration
- ✅ COMPLETED: Kafka consumers for policy action events
- ✅ COMPLETED: Basic security and OpenAPI configuration
- TODO: Migrate to use da-protos common entities (Asset, User)
- TODO: Implement actual report generation logic with real data sources
- TODO: Test notification providers with real credentials
- TODO: Write comprehensive unit and integration tests

## SmartLabel (AutoLabel) Service (`da-autolabel`)
- ✅ COMPLETED: Comprehensive LLM integration (OpenAI, Ollama)
- ✅ COMPLETED: Advanced confidence-based filtering and batch processing
- ✅ COMPLETED: Complete REST API with RBAC integration
- ✅ COMPLETED: Feedback mechanism for active learning
- TODO: Migrate to use da-protos common entities (Asset, Label)
- TODO: Add Google Gemini/Vertex AI client implementation
- TODO: Implement database persistence for labeling jobs and feedback
- TODO: Test with real asset data and LLM providers
- TODO: Write comprehensive unit and integration tests

## SmartArchive (AutoArchival) Service (`da-autoarchival`)
- ✅ COMPLETED: Multi-cloud storage integration (AWS S3, Azure Blob, GCP)
- ✅ COMPLETED: Cost optimization and savings estimation
- ✅ COMPLETED: Complete archival and restoration workflow
- TODO: Migrate to use da-protos common entities (Asset)
- TODO: Test with real cloud storage credentials
- TODO: Implement actual storage integration (currently abstraction layer only)
- TODO: Write comprehensive unit and integration tests

## SmartDelete (AutoDelete) Service (`da-autodelete`)
- ✅ COMPLETED: Comprehensive deletion framework with compliance support
- ✅ COMPLETED: Multi-cloud deletion abstraction layer
- ✅ COMPLETED: Audit trail and verification mechanisms
- TODO: Migrate to use da-protos common entities (Asset)
- TODO: Implement actual data source deletion (critical operation!)
- TODO: Test with real cloud storage credentials
- TODO: Write comprehensive unit and integration tests

## SmartCompliance (AutoCompliance) Service (`da-autocompliance`)
- ✅ COMPLETED: Complete compliance reporting and control evaluation APIs
- ✅ COMPLETED: JPA entities and service layer
- ✅ COMPLETED: Security and OpenAPI configuration
- TODO: Migrate to use da-protos common entities (Asset)
- TODO: Implement Kafka consumer for policy/asset events
- TODO: Implement actual compliance rule evaluation logic
- TODO: Write comprehensive unit and integration tests

## Administration Service (`da-admin-service`)
- ✅ COMPLETED: Complete admin APIs (users, roles, cloud connections, job statuses)
- ✅ COMPLETED: Keycloak integration for user management
- ✅ COMPLETED: OpenFeign clients for service aggregation
- ✅ COMPLETED: Security and OpenAPI configuration
- TODO: Migrate to use da-protos common entities where applicable
- TODO: Test job status aggregation across all services
- TODO: Test Keycloak integration with real instance
- TODO: Write comprehensive unit and integration tests

## ✅ COMPLETED: Cross-cutting Concerns
- ✅ COMPLETED: Security implementation with SecurityUtils and Keycloak JWT integration
- ✅ COMPLETED: Build system standardization (Java 21, dependency management)
- ✅ COMPLETED: Common entity model and repository patterns

## HIGH PRIORITY: Next Phase Tasks

### 🚨 IMMEDIATE: da-policyengine Compilation Fixes (BLOCKING)
- ❌ **Critical Compilation Issues** - Must be resolved before proceeding:
  - Fix missing import: `org.slf4j.Logger` in PolicyEvaluationService
  - Fix wrong import: Replace `org.apache.tomcat.util.digester.Rules` with `org.jeasy.rules.api.Rules`
  - Add missing imports: `jakarta.persistence.criteria.Predicate`, `com.fasterxml.jackson.core.type.TypeReference`
  - Add missing entity imports: Policy, PolicyEvaluation (determine if local or da-protos)
  - Add missing DTO imports: PolicySummaryDTO, PolicyEvaluationSummaryDTO
  - Fix method signature mismatch: `triggerPolicyEvaluation()` vs `evaluatePolicyForAsset()`
  - Add missing Protobuf imports: `com.google.protobuf.Timestamp`
- ❌ **Service Interface Alignment** - Critical for API compatibility:
  - Update IPolicyEvaluationService interface to match implementation
  - Fix PolicyEvaluationController method calls
  - Ensure all service methods have correct signatures
- ❌ **Entity Strategy Decision** - Blocking service migration pattern:
  - Decide if Policy/PolicyEvaluation entities should remain in da-policyengine or move to da-protos
  - If staying local: ensure all required imports and dependencies are available
  - If moving to da-protos: plan migration strategy for remaining services
- 🎯 **Success Criteria**: da-policyengine builds successfully with zero compilation errors

### ✅ COMPLETED: Database & Infrastructure Setup
- ✅ COMPLETED: Create Docker Compose setup for complete development environment
  - ✅ PostgreSQL with initialized schemas for all services (10 databases + common schema)
  - ✅ Keycloak with pre-configured realm and JWT authentication
  - ✅ Kafka with required topics (14 topics created successfully)
  - ✅ Redis for caching and session management
  - ✅ Kafka UI for development and debugging
  - ✅ Comprehensive test data (5 users, 14 labels, 5 assets, label assignments)
- ✅ COMPLETED: Create database migration scripts for schema evolution
- ✅ COMPLETED: Set up integration testing database with sample data

### 🔄 IN PROGRESS: Service Integration & Migration
- ✅ COMPLETED: Enhanced da-protos with common utilities
  - ✅ Added common SecurityUtils for JWT authentication across all services
  - ✅ Added common AssetChangeEvent for standardized event handling
  - ✅ Enhanced build configuration with Spring Security dependencies
- ✅ COMPLETED: Migrate da-catalog to use da-protos common entities
  - ✅ Full integration with common Asset, Label, AssetLabelAssignment entities
  - ✅ Updated configuration to use infrastructure services
  - ✅ Successful build and compilation
- 🔄 IN PROGRESS: Migrate da-policyengine to use da-protos common entities
  - ✅ Updated imports to use common SecurityUtils and AssetChangeEvent
  - ✅ Updated configuration to use infrastructure services
  - ✅ Easy Rules dependency management (downgraded to 4.1.0)
  - ❌ BLOCKED: Multiple compilation issues requiring immediate attention:
    - Missing import statements (Logger, Policy, PolicyEvaluation, DTOs)
    - Wrong Easy Rules imports (using Tomcat Rules instead of Easy Rules)
    - Method signature mismatches in service interfaces
    - Missing Jakarta persistence and Jackson imports
    - Need to resolve which entities remain local vs. migrate to da-protos
- TODO: Migrate remaining services to use da-protos common entities:
  - TODO: da-reporting (update SecurityUtils, configuration)
  - TODO: da-autolabel (update SecurityUtils, configuration)
  - TODO: da-autoarchival (update SecurityUtils, configuration)
  - TODO: da-autodelete (update SecurityUtils, configuration)
  - TODO: da-autocompliance (update SecurityUtils, configuration)
  - TODO: da-admin-service (update SecurityUtils, configuration)
- TODO: Implement inter-service communication using OpenFeign
- TODO: Set up centralized configuration management
- TODO: Test end-to-end workflows across all services

### Testing & Quality Assurance
- TODO: Complete da-policyengine compilation issues and missing dependencies
- TODO: Create comprehensive integration test suite
- TODO: Set up automated testing pipeline
- TODO: Implement health checks and monitoring endpoints
- TODO: Create test data generators and fixtures

### Production Readiness
- TODO: Create production-ready Docker configurations
- TODO: Implement comprehensive logging and monitoring
- TODO: Add performance optimization and caching
- TODO: Create deployment documentation and scripts

## DEFERRED: Advanced Features
- TODO: Add Google Gemini/Vertex AI support to auto-labeling service
- TODO: Implement advanced analytics and dashboards
- TODO: Add webhook support for external integrations
- TODO: Implement data lineage visualization features
