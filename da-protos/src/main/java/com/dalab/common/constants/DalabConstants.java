package com.dalab.common.constants;

/**
 * Common constants used across all DALab microservices.
 * 
 * Contains string literals, error codes, configuration keys, and other constant values
 * that are shared between multiple services to ensure consistency.
 * 
 * @author DALab Team
 * @version 1.0
 * @since 1.0
 */
public final class DalabConstants {

    // Prevent instantiation
    private DalabConstants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    // ========== Asset Status Constants ==========
    public static final class AssetStatus {
        public static final String ACTIVE = "ACTIVE";
        public static final String ARCHIVED = "ARCHIVED";
        public static final String PENDING_DELETION = "PENDING_DELETION";
        public static final String DELETED = "DELETED";
        
        private AssetStatus() {}
    }

    // ========== Cloud Provider Constants ==========
    public static final class CloudProvider {
        public static final String AWS = "AWS";
        public static final String GCP = "GCP";
        public static final String AZURE = "AZURE";
        public static final String OCI = "OCI";
        
        private CloudProvider() {}
    }

    // ========== Service Type Constants ==========
    public static final class ServiceType {
        // AWS Services
        public static final String S3_BUCKET = "S3_BUCKET";
        public static final String RDS_INSTANCE = "RDS_INSTANCE";
        public static final String REDSHIFT_CLUSTER = "REDSHIFT_CLUSTER";
        public static final String DYNAMODB_TABLE = "DYNAMODB_TABLE";
        
        // GCP Services
        public static final String GCS_BUCKET = "GCS_BUCKET";
        public static final String BIGQUERY_DATASET = "BIGQUERY_DATASET";
        public static final String BIGQUERY_TABLE = "BIGQUERY_TABLE";
        public static final String CLOUD_SQL_INSTANCE = "CLOUD_SQL_INSTANCE";
        
        // Azure Services
        public static final String BLOB_STORAGE = "BLOB_STORAGE";
        public static final String SQL_DATABASE = "SQL_DATABASE";
        public static final String COSMOS_DB = "COSMOS_DB";
        public static final String DATA_LAKE = "DATA_LAKE";
        
        private ServiceType() {}
    }

    // ========== Label Category Constants ==========
    public static final class LabelCategory {
        public static final String SENSITIVITY = "Sensitivity";
        public static final String COMPLIANCE = "Compliance";
        public static final String DATA_TYPE = "Data Type";
        public static final String BUSINESS_DOMAIN = "Business Domain";
        public static final String GOVERNANCE = "Governance";
        public static final String CLASSIFICATION = "Classification";
        
        private LabelCategory() {}
    }

    // ========== Assignment Source Constants ==========
    public static final class AssignmentSource {
        public static final String USER = "USER";
        public static final String SYSTEM = "SYSTEM";
        public static final String SMART_LABEL_ML = "SMART_LABEL_ML";
        public static final String SMART_LABEL_RULE = "SMART_LABEL_RULE";
        public static final String POLICY_ENGINE = "POLICY_ENGINE";
        
        private AssignmentSource() {}
    }

    // ========== User Role Constants ==========
    public static final class UserRole {
        public static final String ADMIN = "ADMIN";
        public static final String DATA_ENGINEER = "DATA_ENGINEER";
        public static final String DATA_ANALYST = "DATA_ANALYST";
        public static final String POLICY_MANAGER = "POLICY_MANAGER";
        public static final String AUDITOR = "AUDITOR";
        public static final String CDO = "CDO";
        public static final String VP = "VP";
        public static final String VIEWER = "VIEWER";
        
        private UserRole() {}
    }

    // ========== Schema Names ==========
    public static final class Schema {
        public static final String COMMON = "dalab_common";
        public static final String CATALOG = "dalab_catalog";
        public static final String DISCOVERY = "dalab_discovery";
        public static final String POLICY_ENGINE = "dalab_policyengine";
        public static final String REPORTING = "dalab_reporting";
        public static final String AUTOLABEL = "dalab_autolabel";
        public static final String AUTOARCHIVAL = "dalab_autoarchival";
        public static final String AUTODELETE = "dalab_autodelete";
        public static final String AUTOCOMPLIANCE = "dalab_autocompliance";
        public static final String ADMIN = "dalab_admin";
        
        private Schema() {}
    }

    // ========== Kafka Topic Constants ==========
    public static final class KafkaTopic {
        public static final String ASSET_CHANGE_EVENT = "dalab.asset.change.event";
        public static final String POLICY_ACTION_EVENT = "dalab.policy.action.event";
        public static final String DISCOVERY_COMPLETION_EVENT = "dalab.discovery.completion.event";
        public static final String LABELING_REQUEST_EVENT = "dalab.labeling.request.event";
        public static final String ARCHIVAL_REQUEST_EVENT = "dalab.archival.request.event";
        public static final String DELETION_REQUEST_EVENT = "dalab.deletion.request.event";
        public static final String COMPLIANCE_VIOLATION_EVENT = "dalab.compliance.violation.event";
        
        private KafkaTopic() {}
    }

    // ========== API Version Constants ==========
    public static final class ApiVersion {
        public static final String V1 = "v1";
        public static final String BASE_PATH = "/api/" + V1;
        
        private ApiVersion() {}
    }

    // ========== Configuration Keys ==========
    public static final class ConfigKey {
        public static final String GLOBAL_CONFIG_ID = "GLOBAL";
        public static final String DEFAULT_PAGE_SIZE = "20";
        public static final String MAX_PAGE_SIZE = "100";
        
        private ConfigKey() {}
    }

    // ========== Database Constants ==========
    public static final class Database {
        public static final String POSTGRES_DRIVER = "org.postgresql.Driver";
        public static final String HIBERNATE_DIALECT = "org.hibernate.dialect.PostgreSQLDialect";
        public static final String UUID_COLUMN_DEFINITION = "UUID";
        public static final String JSONB_COLUMN_DEFINITION = "jsonb";
        public static final String TEXT_ARRAY_COLUMN_DEFINITION = "text[]";
        
        private Database() {}
    }

    // ========== Security Constants ==========
    public static final class Security {
        public static final String JWT_CLAIM_SUB = "sub";
        public static final String JWT_CLAIM_PREFERRED_USERNAME = "preferred_username";
        public static final String JWT_CLAIM_EMAIL = "email";
        public static final String SYSTEM_USER_ID = "system";
        public static final String ANONYMOUS_USER_ID = "anonymous";
        
        private Security() {}
    }

    // ========== Common Error Messages ==========
    public static final class ErrorMessage {
        public static final String ENTITY_NOT_FOUND = "Entity not found";
        public static final String INVALID_INPUT = "Invalid input provided";
        public static final String UNAUTHORIZED_ACCESS = "Unauthorized access";
        public static final String FORBIDDEN_OPERATION = "Forbidden operation";
        public static final String DUPLICATE_ENTRY = "Duplicate entry detected";
        public static final String VALIDATION_FAILED = "Validation failed";
        public static final String INTERNAL_SERVER_ERROR = "Internal server error";
        
        private ErrorMessage() {}
    }

    // ========== HTTP Status Messages ==========
    public static final class HttpStatusMessage {
        public static final String SUCCESS = "Operation completed successfully";
        public static final String CREATED = "Resource created successfully";
        public static final String ACCEPTED = "Request accepted for processing";
        public static final String NO_CONTENT = "Operation completed, no content to return";
        public static final String BAD_REQUEST = "Bad request";
        public static final String UNAUTHORIZED = "Unauthorized";
        public static final String FORBIDDEN = "Forbidden";
        public static final String NOT_FOUND = "Resource not found";
        public static final String CONFLICT = "Resource conflict";
        public static final String INTERNAL_ERROR = "Internal server error";
        
        private HttpStatusMessage() {}
    }

    // ========== Pagination Constants ==========
    public static final class Pagination {
        public static final int DEFAULT_PAGE = 0;
        public static final int DEFAULT_SIZE = 20;
        public static final int MAX_SIZE = 100;
        public static final String DEFAULT_SORT_DIRECTION = "ASC";
        
        private Pagination() {}
    }

    // ========== Confidence Thresholds ==========
    public static final class ConfidenceThreshold {
        public static final double HIGH = 0.8;
        public static final double MEDIUM = 0.5;
        public static final double LOW = 0.3;
        public static final double MINIMUM = 0.1;
        
        private ConfidenceThreshold() {}
    }

    // ========== Date/Time Patterns ==========
    public static final class DateTimePattern {
        public static final String ISO_INSTANT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
        public static final String ISO_DATE = "yyyy-MM-dd";
        public static final String ISO_TIME = "HH:mm:ss";
        
        private DateTimePattern() {}
    }
} 