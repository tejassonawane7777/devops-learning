# DALab Port Configuration Consolidation Plan

**Created:** January 2, 2025  
**Status:** READY FOR IMPLEMENTATION  
**Priority:** HIGH - Critical for deployment consistency

## 📋 **Table of Contents**

1. [🎯 Overview](#-overview)
2. [🔍 Critical Issues Identified](#-critical-issues-identified)
3. [📊 Current Port Configuration Matrix](#-current-port-configuration-matrix)
4. [✅ Standardized Port Allocation](#-standardized-port-allocation)
5. [🔧 Implementation Steps](#-implementation-steps)
6. [📁 Files to Update](#-files-to-update)
7. [🧪 Validation Plan](#-validation-plan)
8. [📈 Benefits of Consolidation](#-benefits-of-consolidation)

---

## 🎯 **Overview**

During comprehensive analysis of the DALab deployment module, multiple **critical port configuration mismatches** were identified across development and production environments. This document provides a systematic consolidation plan to standardize port allocations and ensure consistent deployment behavior.

### **Key Problems Solved**
- ❌ **Keycloak Port Conflicts**: Mixed 8080/8180 configurations
- ❌ **Microservice Port Inconsistencies**: Different internal/external mappings
- ❌ **Template Misconfigurations**: Wrong default ports and realms
- ❌ **Environment Variations**: Dev/Prod port allocation differences
- ❌ **Nginx Upstream Conflicts**: Incorrect container port assumptions

---

## 🔍 **Critical Issues Identified**

### **Issue 1: Keycloak Port Conflicts**

**Problem**: Multiple Keycloak configurations with conflicting ports:

| Configuration File | External Port | Internal Port | Status |
|-------------------|---------------|---------------|--------|
| `deployment/platform/keycloak/docker-compose.dev.yml` | `8080:8080` | 8080 | ❌ **CONFLICTS** |
| `deployment/environments/dev/docker-compose.yml` | `8180:8080` | 8080 | ✅ **CORRECT** |
| `deployment/environments/prod/docker-compose.yml` | `8180:8080` | 8080 | ✅ **CORRECT** |

**Impact**: Port 8080 conflicts with microservices causing deployment failures.

### **Issue 2: Microservice Port Inconsistencies**

**Problem**: Mixed internal/external port configurations:

| Service | Current Dev Config | Current Prod Config | Expected Standard |
|---------|-------------------|-------------------|------------------|
| da-discovery | `8080:8080` | `8081:8080` | `8081:8080` |
| da-catalog | `8081:8081` | `8082:8080` | `8082:8080` |
| da-reporting | `8084:8084` | `8084:8080` | `8084:8080` |

**Impact**: Nginx routing failures and service discovery issues.

### **Issue 3: Template Configuration Errors**

**File**: `deployment/platform/microservice-config-template.yml`

**Problems**:
```yaml
# ❌ WRONG - Points to wrong Keycloak port and realm
spring.security.oauth2.resourceserver.jwt.issuer-uri: http://localhost:9080/realms/jhipster

# ✅ CORRECT - Should be:
spring.security.oauth2.resourceserver.jwt.issuer-uri: http://localhost:8180/realms/dalab
```

### **Issue 4: Service Configuration Mismatches**

**Problem**: Individual service configs have hardcoded wrong ports:

| Service | Config File | Current Port | Should Be |
|---------|------------|--------------|-----------|
| da-admin-service | `application.properties` | `server.port=8081` | `server.port=8080` |
| da-reporting | `application.properties` | `server.port=8084` | `server.port=8080` |

---

## 📊 **Current Port Configuration Matrix**

### **Infrastructure Services**
| Service | Container | Current Dev | Current Prod | Issues |
|---------|-----------|-------------|--------------|--------|
| PostgreSQL | dalab-postgresql | 5432:5432 | 5432:5432 | ✅ **Consistent** |
| Redis | dalab-redis | 6379:6379 | 6379:6379 | ✅ **Consistent** |
| Kafka | dalab-kafka | 9092:9092 | 9092:9092 | ✅ **Consistent** |
| Keycloak | dalab-keycloak | 8180:8080 | 8180:8080 | ⚠️ **Platform conflicts** |
| Prometheus | dalab-prometheus | 9090:9090 | 9090:9090 | ✅ **Consistent** |
| Grafana | dalab-grafana | 3001:3000 | 3001:3000 | ✅ **Consistent** |
| Kafka UI | dalab-kafka-ui | 8090:8080 | N/A | ⚠️ **Dev only** |

### **Microservices**
| Service | Container | Current Dev | Current Prod | Internal Port | Issues |
|---------|-----------|-------------|--------------|---------------|--------|
| da-discovery | dalab-da-discovery | 8080:8080 | 8081:8080 | Varies | ❌ **Inconsistent** |
| da-catalog | dalab-da-catalog | 8081:8081 | 8082:8080 | Varies | ❌ **Inconsistent** |
| da-policyengine | dalab-da-policyengine | 8082:8082 | 8083:8080 | Varies | ❌ **Inconsistent** |
| da-reporting | dalab-da-reporting | 8083:8083 | 8084:8080 | 8084 | ❌ **Inconsistent** |
| da-autolabel | dalab-da-autolabel | 8084:8084 | 8085:8080 | Varies | ❌ **Inconsistent** |
| da-autoarchival | dalab-da-autoarchival | 8085:8085 | 8086:8080 | Varies | ❌ **Inconsistent** |
| da-autodelete | dalab-da-autodelete | 8086:8086 | 8087:8080 | Varies | ❌ **Inconsistent** |
| da-autocompliance | dalab-da-autocompliance | 8087:8087 | 8088:8080 | Varies | ❌ **Inconsistent** |
| da-admin-service | dalab-da-admin-service | 8088:8088 | 8089:8080 | 8081 | ❌ **Inconsistent** |

---

## ✅ **Standardized Port Allocation**

### **FINAL STANDARD - All Environments**

#### **Infrastructure Services**
| Service | Container Name | Internal Port | External Port | Access URL |
|---------|---------------|---------------|---------------|------------|
| PostgreSQL | dalab-postgresql | 5432 | 5432 | `localhost:5432` |
| Redis | dalab-redis | 6379 | 6379 | `localhost:6379` |
| Kafka | dalab-kafka | 9092 | 9092 | `localhost:9092` |
| **Keycloak** | dalab-keycloak | **8080** | **8180** | `localhost:8180` |
| Prometheus | dalab-prometheus | 9090 | 9090 | `localhost:9090` |
| Grafana | dalab-grafana | 3000 | 3001 | `localhost:3001` |
| **Kafka UI** | dalab-kafka-ui | **8080** | **8090** | `localhost:8090` |

#### **Microservices - STANDARD INTERNAL PORT 8080**
| Service | Container Name | Internal Port | Dev External | Prod External |
|---------|---------------|---------------|--------------|---------------|
| da-discovery | dalab-da-discovery | **8080** | **8081** | **8081** |
| da-catalog | dalab-da-catalog | **8080** | **8082** | **8082** |
| da-policyengine | dalab-da-policyengine | **8080** | **8083** | **8083** |
| da-reporting | dalab-da-reporting | **8080** | **8084** | **8084** |
| da-autolabel | dalab-da-autolabel | **8080** | **8085** | **8085** |
| da-autoarchival | dalab-da-autoarchival | **8080** | **8086** | **8086** |
| da-autodelete | dalab-da-autodelete | **8080** | **8087** | **8087** |
| da-autocompliance | dalab-da-autocompliance | **8080** | **8088** | **8088** |
| da-admin-service | dalab-da-admin-service | **8080** | **8089** | **8089** |

#### **Frontend**
| Service | Container Name | Internal Port | External Port | Access URL |
|---------|---------------|---------------|---------------|------------|
| new-ui | dalab-new-ui | 3000 | 3000 | `localhost:3000` |

### **Production Nginx Routes**
| Service | External Port | Nginx Route | Upstream Target |
|---------|---------------|-------------|-----------------|
| Frontend | 80/443 | `/` | `new-ui:3000` |
| Keycloak | 80/443 | `/auth/` | `keycloak:8080` |
| da-discovery | 80/443 | `/api/v1/discovery/` | `da-discovery:8080` |
| da-catalog | 80/443 | `/api/v1/catalog/` | `da-catalog:8080` |
| da-policyengine | 80/443 | `/api/v1/policyengine/` | `da-policyengine:8080` |
| da-reporting | 80/443 | `/api/v1/reporting/` | `da-reporting:8080` |
| da-autolabel | 80/443 | `/api/v1/labeling/` | `da-autolabel:8080` |
| da-autoarchival | 80/443 | `/api/v1/archival/` | `da-autoarchival:8080` |
| da-autodelete | 80/443 | `/api/v1/deletion/` | `da-autodelete:8080` |
| da-autocompliance | 80/443 | `/api/v1/compliance/` | `da-autocompliance:8080` |
| da-admin-service | 80/443 | `/api/v1/admin/` | `da-admin-service:8080` |

---

## 🔧 **Implementation Steps**

### **Phase 1: Platform Configuration Cleanup (High Priority)**

#### **Step 1.1: Fix Keycloak Platform Conflicts**
- [ ] Update `deployment/platform/keycloak/docker-compose.dev.yml`
- [ ] Remove conflicting port 8080 mapping
- [ ] Standardize to port 8180 external mapping

#### **Step 1.2: Update Microservice Template**
- [ ] Fix `deployment/platform/microservice-config-template.yml`
- [ ] Correct Keycloak issuer URI to port 8180
- [ ] Update realm from 'jhipster' to 'dalab'
- [ ] Standardize server port to 8080

#### **Step 1.3: Standardize Dev Environment**
- [ ] Update `deployment/environments/dev/docker-compose.microservices.yml`
- [ ] Ensure all microservices use internal port 8080
- [ ] Maintain external port sequence 8081-8089

### **Phase 2: Individual Service Configuration Updates**

#### **Step 2.1: Update Service Application Properties**
- [ ] da-admin-service: Change `server.port=8081` to `server.port=8080`
- [ ] da-reporting: Change `server.port=8084` to `server.port=8080`
- [ ] da-discovery: Update Keycloak port from 8180 to 8180 (already correct)

#### **Step 2.2: Update JHipster Configurations**
- [ ] da-discovery `.yo-rc.json`: Change `serverPort` from 8081 to 8080
- [ ] Regenerate any JHipster configs if needed

### **Phase 3: Validation and Testing**

#### **Step 3.1: Environment Testing**
- [ ] Test dev environment startup
- [ ] Validate all services accessible on correct ports
- [ ] Test Keycloak authentication on port 8180

#### **Step 3.2: Integration Testing**
- [ ] Test service-to-service communication
- [ ] Validate Nginx routing in production
- [ ] Test frontend API calls

---

## 📁 **Files to Update**

### **High Priority - Platform Files**
1. `deployment/platform/keycloak/docker-compose.dev.yml`
2. `deployment/platform/microservice-config-template.yml`
3. `deployment/environments/dev/docker-compose.microservices.yml`

### **Medium Priority - Service Configurations**
4. `da-admin-service/src/main/resources/application.properties`
5. `da-reporting/src/main/resources/application.properties`
6. `da-discovery/.yo-rc.json`
7. `da-discovery/src/main/resources/application.properties`

### **Documentation Updates**
8. `deployment/docs/port-configuration.md`
9. `deployment/README.md`
10. Update this document → `docs/port-consolidation-plan.md`

---

## 🧪 **Validation Plan**

### **Pre-Implementation Validation**
```bash
# 1. Check current port conflicts
netstat -tulpn | grep :8080
netstat -tulpn | grep :8180

# 2. Validate Docker Compose syntax
docker-compose -f deployment/environments/dev/docker-compose.yml config
docker-compose -f deployment/environments/prod/docker-compose.yml config
```

### **Post-Implementation Validation**
```bash
# 1. Start development environment
./deployment/scripts/dalab-master.sh dev start

# 2. Validate all services are accessible
curl -f http://localhost:8180/auth/realms/dalab  # Keycloak
curl -f http://localhost:8081/actuator/health    # da-discovery
curl -f http://localhost:8082/actuator/health    # da-catalog
curl -f http://localhost:8084/actuator/health    # da-reporting
curl -f http://localhost:8089/actuator/health    # da-admin-service

# 3. Test frontend connectivity
curl -f http://localhost:3000

# 4. Validate no port conflicts
docker ps --format "table {{.Names}}\t{{.Ports}}"
```

### **Production Environment Validation**
```bash
# 1. Test Nginx routing
curl -f https://localhost/api/v1/discovery/actuator/health
curl -f https://localhost/auth/realms/dalab

# 2. Validate SSL/TLS
openssl s_client -connect localhost:443 -servername localhost

# 3. Test all microservice routes through Nginx
for service in discovery catalog policyengine reporting labeling archival deletion compliance admin; do
  echo "Testing $service..."
  curl -f https://localhost/api/v1/$service/actuator/health
done
```

---

## 📈 **Benefits of Consolidation**

### **Operational Benefits**
✅ **Consistent Port Allocation**: All environments use same port scheme  
✅ **Simplified Debugging**: Predictable port assignments  
✅ **Docker Networking**: Proper container-to-container communication  
✅ **Nginx Integration**: Correct upstream configurations  

### **Development Benefits**
✅ **Developer Experience**: Clear, documented port assignments  
✅ **Environment Parity**: Dev matches production configuration  
✅ **Deployment Reliability**: Eliminates port conflict errors  
✅ **Service Discovery**: Consistent service addressing  

### **Production Benefits**
✅ **Load Balancing**: Proper Nginx upstream routing  
✅ **Monitoring**: Correct Prometheus target configurations  
✅ **Security**: Consistent authentication endpoints  
✅ **Scalability**: Standard container port allocation  

---

## 🚀 **Next Steps**

1. **Review and Approve**: Validate this consolidation plan
2. **Implement Phase 1**: Fix critical platform configuration conflicts
3. **Test Development**: Validate dev environment works correctly
4. **Implement Phase 2**: Update individual service configurations
5. **Production Testing**: Validate production environment
6. **Documentation**: Update all deployment documentation

---

**Last Updated:** January 2, 2025  
**Next Review:** After Phase 1 implementation 