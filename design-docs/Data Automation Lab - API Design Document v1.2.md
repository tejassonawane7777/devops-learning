# **Data Automation Lab (DALab) \- API Design Document**

Version: 1.3

Date: May 26, 2025

Status: Draft

## **1. Introduction**

This document specifies the RESTful API contracts for the Data Automation Lab (DALab) microservices. These APIs will facilitate communication between the frontend UI and the backend services, as well as synchronous inter-service communication where necessary. The design prioritizes a resource-oriented approach, clarity, consistency, and security.

All APIs operate under the base path /dalab/api/v1, utilize JSON for request/response payloads, and are secured using Keycloak (JWTs) with Role-Based Access Control (RBAC). Standard HTTP methods and response codes are employed.

## **2. General Conventions**

* **Authentication:** All endpoints require a valid JWT in the Authorization: Bearer <token> header.  
* **Authorization:** RBAC is enforced on all endpoints. Specific role requirements will be noted where applicable.  
* **Pagination:** List endpoints (GET returning multiple items) will use query parameters:  
  * limit (integer, default: 20, max: 100): Number of items per page.  
  * offset (integer, default: 0): Starting index for items.  
  * Responses for paginated lists will include: data (array of items), totalCount, limit, offset.  
* **Filtering & Sorting:** List endpoints will support relevant query parameters for filtering (e.g., status=ACTIVE, type=LABELING) and sorting (e.g., sortBy=createdAt, sortOrder=desc).  
* **Error Responses:** Standard HTTP error codes will be used. Error response bodies will follow the format:

{

  "error_code": "UNIQUE_ERROR_CODE_STRING",

  "message": "User-friendly error message.",

  "details": "Optional technical details or validation errors.",

  "correlation_id": "uuid-for-tracking"

}

* 

## **3. API Endpoints by Microservice**

### **3.1. UI (Gateway) Service**

*This service primarily serves the frontend SPA and acts as a Backend-For-Frontend (BFF). Its "APIs" are mostly routes serving the SPA and handling authentication flows with Keycloak, potentially proxying/aggregating calls to other backend services.*

* GET /  
  * Description: Serves the main Single Page Application (SPA).  
* GET /health  
  * Description: Health check endpoint for the UI Gateway.  
* **Authentication Endpoints (Interaction with Keycloak):**  
  * POST /auth/login  
  * GET /auth/sso/google  
  * GET /auth/sso/facebook  
  * GET /auth/callback  
  * POST /auth/token  
  * POST /auth/logout  
  * GET /auth/userinfo

### **3.2. Central Catalog Service**

* **Assets:**  
  * GET /assets  
  * POST /assets (Admin/System \- primarily for SmartDiscovery)  
  * GET /assets/{assetId}  
  * PUT /assets/{assetId}/metadata/business (Authorized Roles)  
  * GET /assets/{assetId}/lineage  
* **Labels on Assets:**  
  * GET /assets/{assetId}/labels  
  * POST /assets/{assetId}/labels (Authorized Roles)  
  * DELETE /assets/{assetId}/labels/{labelName} (Authorized Roles)  
* **Label Taxonomy (System-wide labels):**  
  * GET /taxonomy/labels  
  * POST /taxonomy/labels (Admin/PolicyManager Role)  
  * GET /taxonomy/labels/{labelIdOrName}  
  * PUT /taxonomy/labels/{labelIdOrName} (Admin/PolicyManager Role)  
  * DELETE /taxonomy/labels/{labelIdOrName} (Admin/PolicyManager Role)

*(Payloads and detailed query parameters as defined in API Design Document v1.2)*

### **3.3. Policy Enforcement Engine Service**

* **Policies (All Types):**  
  * GET /policies  
  * POST /policies (Authorized Roles: CDO/VP, Admin)  
  * GET /policies/{policyId}  
  * PUT /policies/{policyId} (Authorized Roles)  
  * DELETE /policies/{policyId} (Authorized Roles)  
  * POST /policies/{policyId}/activate (Authorized Roles)  
  * POST /policies/{policyId}/deactivate (Authorized Roles)  
  * GET /policies/{policyId}/impact-preview (Authorized Roles)  
* **Policy Evaluation (Admin/Testing):**  
  * POST /policies/{policyId}/evaluate-now  
  * GET /policy-evaluations/{evaluationJobId}

*(Payloads and detailed query parameters as defined in API Design Document v1.2)*

### **3.4. Reporting & Notification Service (including Event Center backend)**

* **Reports:**  
  * GET /reports/cost-savings  
  * GET /reports/compliance-posture  
  * GET /reports/governance-effectiveness  
  * GET /reports/system-operations (Admin Role)  
* **Event Center APIs:**  
  * GET /events  
  * GET /events/{eventId}  
  * POST /event-subscriptions (Authorized Roles)  
  * GET /event-subscriptions  
  * PUT /event-subscriptions/{subscriptionId} (Authorized Roles)  
  * DELETE /event-subscriptions/{subscriptionId} (Authorized Roles)  
  * GET /event-center/audit-log  
* **User Notifications Preferences:**  
  * GET /users/me/notification-preferences  
  * PUT /users/me/notification-preferences

*(Payloads and detailed query parameters as defined in API Design Document v1.2)*

### **3.5. SmartDiscovery Service APIs**

* **Discovery Scans (Admin Role):**  
  * POST /discovery/scans  
    * Description: Trigger a new discovery scan.  
    * Request Body: (Includes granular scope with specific services per cloud provider)

{

  "cloudConnectionId": "uuid-of-cloud-connection",

  "scanType": "FULL | INCREMENTAL",

  "scope": { // Granular scope definition

    "gcp": {

      "projectIds": ["project-a"],

      "includeServices": ["BIGQUERY", "GCS"], // Specific services

      // Service-specific refinements...

    },

    "aws": {

      "accountIds": ["123..."],

      "regions": ["us-east-1"],

      "includeServices": ["S3", "EMR", "REDSHIFT"], // Specific services

      // Service-specific refinements...

    }

    // ... Azure, OCI

  }

  // ... optional scanSchedule override

}

*   
  * Response: 202 Accepted with scan job ID.  
  * GET /discovery/scans  
  * GET /discovery/scans/{scanId}  
* **Configuration (Admin Role):**  
  * GET /discovery/config/global  
  * PUT /discovery/config/global  
  * GET /discovery/connections/{connectionId}/config (Response includes granular scope)  
  * PUT /discovery/connections/{connectionId}/config (Request includes granular scope)  
* **Statistics (for Dashboards):**  
  * GET /discovery/stats

*(Other payloads and detailed query parameters as defined in API Design Document v1.2)*

### **3.6. SmartLabel (AutoLabel) Service APIs**

* **Labeling Jobs (Admin/Authorized Roles):**  
  * POST /labeling/jobs  
    * Description: Trigger a labeling job. This job can be based on specific assets, filter criteria, a specific labeling policy, or all active labeling policies.  
    * Request Body:

{

  "jobType": "ASSET_LIST | FILTER_CRITERIA | POLICY_ID | ALL_ACTIVE_POLICIES",

  "assetIds": ["uuid-asset-1", "uuid-asset-2"], // Required if jobType is ASSET_LIST

  "filterCriteria": { // Required if jobType is FILTER_CRITERIA

    "cloudProvider": "GCP",

    "labelNotExists": "PII"

    // ... other criteria supported by Catalog search

  },

  "policyId": "uuid-of-labeling-policy", // Required if jobType is POLICY_ID

  // If jobType is ALL_ACTIVE_POLICIES, no specific policyId is needed.

  "scopeForPolicyRun": "ALL_ASSETS_MATCHING_POLICY_SCOPE | NEWLY_DISCOVERED_OR_UPDATED_ASSETS | ALL_CATALOG_ASSETS" // Optional, defaults to policy's defined scope or all applicable assets.

}

*   
  * Response: 202 Accepted with job ID.  
  * GET /labeling/jobs  
    * Description: List recent/ongoing labeling jobs.  
    * Query Params: status, policyId, jobType, limit, offset.  
    * Response: 200 OK.  
  * GET /labeling/jobs/{jobId}  
    * Description: Get status of a labeling job.  
    * Response: 200 OK.  
* **ML Configuration (Admin Role):**  
  * GET /labeling/config/ml  
  * PUT /labeling/config/ml  
* **Rule Configuration (Links to Policy Center):**  
  * GET /labeling/config/rules/active  
* **Feedback for Active Learning (Differentiated Approach):**  
  * POST /labeling/feedback (Authorized Users)  
* **Statistics (for Dashboards):**  
  * GET /labeling/stats

*(Other payloads and detailed query parameters as defined in API Design Document v1.2)*

### **3.7. SmartArchival Service APIs**

* **Archival Jobs & Activity (Admin/Authorized Roles):**  
  * POST /archival/jobs  
    * Description: Trigger an archival evaluation and execution job based on one or all active archival policies.  
    * Request Body:

{

  "jobType": "POLICY_ID | ALL_ACTIVE_POLICIES",

  "policyId": "uuid-of-archival-policy", // Required if jobType is POLICY_ID

  "scope": "ALL_MATCHING_ASSETS | NEWLY_MATCHING_ASSETS_SINCE_LAST_RUN" // Optional refinement

}

*   
  * Response: 202 Accepted with job ID.  
  * GET /archival/jobs  
    * Description: List recent/ongoing archival jobs.  
    * Query Params: status, policyId, jobType, limit, offset.  
    * Response: 200 OK.  
  * GET /archival/jobs/{jobId}  
    * Description: Get status of a specific job.  
    * Response: 200 OK.  
  * POST /archival/assets/{assetId}/archive-now (Admin Override)  
    * Description: Manually flag/initiate archival for a specific asset.  
    * Request Body: { "targetTier": "...", "reason": "Admin override" }.  
    * Response: 202 Accepted.  
  * GET /archival/flagged-assets  
    * Description: List assets currently flagged for archival.  
    * Query Params: policyId, status, limit, offset.  
    * Response: 200 OK.  
* **Policy Configuration (Links to Policy Center):**  
  * GET /archival/config/policies/active  
* **Statistics (for Dashboards):**  
  * GET /archival/stats

*(Other payloads and detailed query parameters as defined in API Design Document v1.2)*

### **3.8. SmartDeletion Service APIs**

* **Deletion Jobs & Activity (Admin/Authorized Roles):**  
  * POST /deletion/jobs  
    * Description: Trigger a deletion evaluation and execution job based on one or all active deletion policies.  
    * Request Body:

{

  "jobType": "POLICY_ID | ALL_ACTIVE_POLICIES",

  "policyId": "uuid-of-deletion-policy", // Required if jobType is POLICY_ID

  "scope": "ALL_MATCHING_ASSETS | NEWLY_MATCHING_ASSETS_SINCE_LAST_RUN" // Optional refinement

}

*   
  * Response: 202 Accepted with job ID.  
  * GET /deletion/jobs  
    * Description: List recent/ongoing deletion jobs.  
    * Query Params: status, policyId, jobType, limit, offset.  
    * Response: 200 OK.  
  * GET /deletion/jobs/{jobId}  
    * Description: Get status of a specific job.  
    * Response: 200 OK.  
  * POST /deletion/assets/{assetId}/delete-now (Admin Override)  
    * Description: Manually flag/initiate deletion for a specific asset.  
    * Request Body: { "reason": "Admin override", "quarantineDays": 0 }.  
    * Response: 202 Accepted.  
  * GET /deletion/flagged-assets  
    * Description: List assets currently flagged for deletion.  
    * Query Params: policyId, status, limit, offset.  
    * Response: 200 OK.  
* **Policy Configuration (Links to Policy Center):**  
  * GET /deletion/config/policies/active  
* **Statistics (for Dashboards):**  
  * GET /deletion/stats

*(Other payloads and detailed query parameters as defined in API Design Document v1.2)*

### **3.9. SmartCompliance Service APIs**

* **Compliance Scans (Admin/Authorized Roles):**  
  * POST /compliance/scans  
    * Description: Trigger a new compliance scan. This can be for all active compliance rules, a specific rule, or a specific regulation.  
    * Request Body:

{

  "scanType": "ALL_ACTIVE_RULES | SPECIFIC_REGULATION | SPECIFIC_RULE",

  "regulationName": "HIPAA", // Required if scanType is SPECIFIC_REGULATION

  "ruleId": "uuid-of-compliance-rule", // Required if scanType is SPECIFIC_RULE

  "scope": "ALL_APPLICABLE_ASSETS | SPECIFIC_ASSET_FILTER" // Optional refinement

}

*   
  * Response: 202 Accepted with scan job ID.  
  * GET /compliance/scans  
  * GET /compliance/scans/{scanId}  
* **Violations Management:**  
  * GET /compliance/violations  
  * GET /compliance/violations/{violationId}  
  * PUT /compliance/violations/{violationId}/status (Authorized Roles)  
* **Configuration (Admin Role):**  
  * GET /compliance/config/regulations  
  * PUT /compliance/config/regulations/{regulationName}  
* **Statistics & Heatmap Data (for Dashboards):**  
  * GET /compliance/stats  
  * GET /compliance/heatmap-data

*(Other payloads and detailed query parameters as defined in API Design Document v1.2)*

### **3.10. Administration APIs (Aggregated by API Gateway for Admin UI)**

* **Cloud Connections (Admin Role):**  
  * GET /admin/connections  
  * POST /admin/connections  
  * GET /admin/connections/{connectionId}  
  * PUT /admin/connections/{connectionId}  
  * DELETE /admin/connections/{connectionId}  
  * POST /admin/connections/{connectionId}/test  
* **User Management (Admin Role \- Backend interacts with Keycloak):**  
  * GET /admin/users  
  * POST /admin/users  
  * GET /admin/users/{userId}  
  * PUT /admin/users/{userId}  
  * DELETE /admin/users/{userId}  
  * GET /admin/roles  
* **Platform Settings (Admin Role):**  
  * GET /admin/settings  
  * PUT /admin/settings  
* **System Logs & Monitoring (Admin Role):**  
  * GET /admin/system-logs  
  * GET /admin/job-statuses

*(Payloads and detailed query parameters as defined in API Design Document v1.2)*

This API Design Document provides a comprehensive set of endpoints. Each would be further detailed in an OpenAPI specification with exact request/response schemas, security definitions, and error codes during the development lifecycle. The key updates here refine the job initiation APIs for SmartLabel, SmartArchival, SmartDeletion, and SmartCompliance to explicitly support policy-driven execution.

