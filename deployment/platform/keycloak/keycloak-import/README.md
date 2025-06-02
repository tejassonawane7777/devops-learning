# Keycloak Realm Configuration

This directory contains the realm configuration files for the Data Automation Lab Keycloak setup.

## Files

- `dalab-realm.json` - Main realm configuration with test users and roles

## 🔑 **Important: Two Different Login Systems**

### 1. Keycloak Admin Console (for managing Keycloak)
- **URL**: http://localhost:8080/admin
- **Username**: `admin`
- **Password**: `admin123`
- **Purpose**: To manage Keycloak configuration, realms, users, etc.

### 2. Application Login (for Data Automation Lab UI)
- **URL**: Through your frontend application or http://localhost:8080/realms/dalab/account
- **Test Users**: See table below (all have password `admin`)
- **Purpose**: To log into the Data Automation Lab application

## Realm: dalab

The Data Automation Lab realm is configured with the following:

### Roles

- `ROLE_ADMIN` - Administrator role with full system access
- `ROLE_CDO` - Chief Data Officer role
- `ROLE_DIRECTOR` - Director role (Engineering/Product)
- `ROLE_DATA_ENGINEER` - Data Engineer role
- `ROLE_DATA_SCIENTIST` - Data Scientist role

### Groups

- `Administrators` - Users with admin privileges
- `CDOs` - Chief Data Officers
- `Directors` - Directors (Engineering/Product)
- `DataEngineers` - Data Engineers
- `DataScientists` - Data Scientists

### Test Users (for Application Login)

**All test users have the password: `admin`**

| Username | Password | Email | Role | Group | Full Name |
|----------|----------|-------|------|-------|-----------|
| admin | `admin` | admin@dalab.com | ROLE_ADMIN | Administrators | Admin Administrator |
| cdo | `admin` | cdo@dalab.com | ROLE_CDO | CDOs | Sarah Johnson |
| director | `admin` | director@dalab.com | ROLE_DIRECTOR | Directors | Michael Chen |
| dataengineer | `admin` | dataengineer@dalab.com | ROLE_DATA_ENGINEER | DataEngineers | Emily Rodriguez |
| datascientist | `admin` | datascientist@dalab.com | ROLE_DATA_SCIENTIST | DataScientists | David Kumar |

### Client Configuration

- **Client ID**: `dalab-ui`
- **Client Type**: Public (for frontend applications)
- **Redirect URIs**: Configured for localhost development
- **Web Origins**: Wildcard for development

### Security Settings

- **Registration**: Enabled (users can self-register)
- **Email Verification**: Disabled (for development)
- **Password Reset**: Enabled
- **Remember Me**: Enabled
- **Brute Force Protection**: Enabled
- **Login with Email**: Enabled

## Usage

The realm configuration is automatically imported when Keycloak starts with the `--import-realm` flag. This happens in all environments (dev, test, prod) when using the provided Docker Compose files.

## Testing Login

### To test Keycloak Admin Console:
1. Go to http://localhost:8080/admin
2. Login with `admin` / `admin123`

### To test Application Login:
1. Start your frontend application
2. Navigate to the login page
3. Use any of the test users above with password `admin`
4. Example: `admin` / `admin` for administrator access

## Customization

To modify the realm configuration:

1. Start Keycloak
2. Access the admin console at `http://localhost:8080/admin`
3. Login with admin credentials (`admin` / `admin123`)
4. Make your changes in the UI
5. Export the realm configuration
6. Replace the `dalab-realm.json` file with the exported configuration

## Environment-Specific Notes

- **Development**: Uses file-based database, data is persistent in Docker volume
- **Test**: Uses file-based database, isolated test environment
- **Production**: Uses PostgreSQL database, requires proper SSL certificates and environment variables 