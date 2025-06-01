# Social Login Setup Guide for DALab

This guide provides step-by-step instructions for configuring Google and Facebook social login with Keycloak in the DALab application.

## Overview

The DALab application supports social authentication through:
- **Google OAuth2**: Users can sign in with their Google accounts
- **Facebook OAuth2**: Users can sign in with their Facebook accounts

Social login users are automatically mapped to appropriate roles based on their email domains and can access the application with the same permissions as local users.

## Prerequisites

1. Running DALab Keycloak instance (via Docker Compose)
2. Google Cloud Console account for Google OAuth2 setup
3. Facebook Developer account for Facebook OAuth2 setup
4. Admin access to configure identity providers in Keycloak

## Google OAuth2 Setup

### 1. Create Google OAuth2 Application

1. **Access Google Cloud Console**
   - Go to [Google Cloud Console](https://console.cloud.google.com/)
   - Sign in with your Google account

2. **Create or Select Project**
   - Create a new project or select an existing one
   - Note the project name for reference

3. **Enable Required APIs**
   - Navigate to "APIs & Services" > "Library"
   - Search for and enable "Google+ API" (or "People API")

4. **Create OAuth2 Credentials**
   - Go to "APIs & Services" > "Credentials"
   - Click "Create credentials" > "OAuth 2.0 Client IDs"
   - If prompted, configure the OAuth consent screen first

5. **Configure OAuth2 Client**
   - Application type: "Web application"
   - Name: "DALab Application"
   - Authorized redirect URIs:
     ```
     http://localhost:9080/realms/dalab/broker/google/endpoint
     https://localhost:9443/realms/dalab/broker/google/endpoint
     ```
   - For production, add your domain:
     ```
     https://yourdomain.com/realms/dalab/broker/google/endpoint
     ```

6. **Copy Credentials**
   - Copy the Client ID and Client Secret
   - Store securely for environment configuration

### 2. Configure OAuth Consent Screen

1. **Basic Information**
   - App name: "Data Automation Lab"
   - User support email: Your email
   - Developer contact information: Your email

2. **Scopes**
   - Add scopes: `openid`, `profile`, `email`

3. **Test Users** (for development)
   - Add test user email addresses
   - These users can access the app during development

## Facebook OAuth2 Setup

### 1. Create Facebook App

1. **Access Facebook Developers**
   - Go to [Facebook Developers](https://developers.facebook.com/)
   - Log in with your Facebook account

2. **Create New App**
   - Click "Create App"
   - Select "Consumer" or "Business" based on your use case
   - App name: "Data Automation Lab"
   - Contact email: Your email

3. **Add Facebook Login Product**
   - In the app dashboard, click "Add Product"
   - Find "Facebook Login" and click "Set Up"

4. **Configure Facebook Login**
   - Go to Facebook Login > Settings
   - Add Valid OAuth Redirect URIs:
     ```
     http://localhost:9080/realms/dalab/broker/facebook/endpoint
     https://localhost:9443/realms/dalab/broker/facebook/endpoint
     ```
   - For production, add your domain:
     ```
     https://yourdomain.com/realms/dalab/broker/facebook/endpoint
     ```

5. **Copy App Credentials**
   - Go to Settings > Basic
   - Copy App ID and App Secret
   - Store securely for environment configuration

### 2. App Review and Permissions

1. **Development Mode**
   - App starts in development mode
   - Only developers and test users can use Facebook Login

2. **Required Permissions**
   - Default permissions: `public_profile`, `email`
   - No additional permissions needed for basic login

3. **Go Live** (when ready for production)
   - Complete app review process
   - Submit for Facebook approval if needed

## Environment Configuration

### 1. Create Environment File

Copy the example file and configure credentials:

```bash
cp new-ui/src/main/docker/env.social-login.example .env
```

### 2. Configure Credentials

Edit `.env` file with your OAuth2 credentials:

```bash
# Google OAuth2 Configuration
GOOGLE_CLIENT_ID=123456789-abcdefgh.apps.googleusercontent.com
GOOGLE_CLIENT_SECRET=GOCSPX-your-google-client-secret

# Facebook OAuth2 Configuration
FACEBOOK_APP_ID=1234567890123456
FACEBOOK_APP_SECRET=your-facebook-app-secret

# Keycloak Configuration
KEYCLOAK_ADMIN=admin
KEYCLOAK_ADMIN_PASSWORD=admin123
KEYCLOAK_HOSTNAME=localhost
KEYCLOAK_HTTP_PORT=9080
KEYCLOAK_HTTPS_PORT=9443
```

### 3. Security Best Practices

- **Never commit credentials to version control**
- **Use different credentials for each environment**
- **Regularly rotate OAuth2 secrets**
- **Configure domain restrictions in OAuth2 apps**
- **Monitor OAuth2 app usage and logs**

## Keycloak Configuration

### 1. Identity Provider Configuration

The social login providers are pre-configured in the DALab realm:

**Google Provider:**
```json
{
  "alias": "google",
  "displayName": "Google",
  "providerId": "google",
  "enabled": true,
  "config": {
    "clientId": "${GOOGLE_CLIENT_ID}",
    "clientSecret": "${GOOGLE_CLIENT_SECRET}",
    "defaultScope": "openid profile email"
  }
}
```

**Facebook Provider:**
```json
{
  "alias": "facebook", 
  "displayName": "Facebook",
  "providerId": "facebook",
  "enabled": true,
  "config": {
    "clientId": "${FACEBOOK_APP_ID}",
    "clientSecret": "${FACEBOOK_APP_SECRET}",
    "defaultScope": "email"
  }
}
```

### 2. User Mapping Configuration

Social login users are mapped to DALab roles based on email domains:

- **@company.com**: `ROLE_DATA_ENGINEER` (default)
- **Custom mapping**: Can be configured in Keycloak admin console

### 3. First Broker Login Flow

- **Update Profile First Login**: Enabled
- **Trust Email**: Enabled for Google and Facebook
- **Account Linking**: Users can link social accounts to existing local accounts

## Deployment and Testing

### 1. Start Services

```bash
# Start with environment variables
docker-compose --env-file .env up -d keycloak

# Or start all services
docker-compose --env-file .env up -d
```

### 2. Verify Configuration

1. **Access Keycloak Admin Console**
   ```
   URL: http://localhost:9080/admin
   Username: admin
   Password: admin
   ```

2. **Check Identity Providers**
   - Navigate to "Identity Providers"
   - Verify Google and Facebook providers are enabled
   - Check configuration parameters

3. **Test Login Flow**
   ```
   URL: http://localhost:9080/realms/dalab/account
   ```
   - Click "Sign in with Google" or "Sign in with Facebook"
   - Complete OAuth2 flow
   - Verify user creation and role assignment

### 3. Frontend Integration

The frontend should include social login buttons:

```typescript
// Social login URLs
const googleLoginUrl = `${KEYCLOAK_URL}/realms/dalab/protocol/openid-connect/auth?client_id=dalab-ui&response_type=code&redirect_uri=${REDIRECT_URI}&scope=openid&kc_idp_hint=google`;

const facebookLoginUrl = `${KEYCLOAK_URL}/realms/dalab/protocol/openid-connect/auth?client_id=dalab-ui&response_type=code&redirect_uri=${REDIRECT_URI}&scope=openid&kc_idp_hint=facebook`;
```

## Troubleshooting

### Common Issues

1. **Invalid Redirect URI**
   - Verify redirect URIs match exactly in OAuth2 app and Keycloak
   - Check for trailing slashes and protocol mismatches

2. **Invalid Client Credentials**
   - Verify Client ID and Secret are correct
   - Check environment variable names and values

3. **Missing Email Permission**
   - Ensure email scope is requested
   - Verify OAuth2 app has email permission

4. **User Not Created**
   - Check user mapping configuration
   - Verify "Create User if Unique" is enabled

5. **Role Assignment Issues**
   - Check identity provider mappers
   - Verify role mapping rules

### Debug Steps

1. **Check Keycloak Logs**
   ```bash
   docker logs dalab-keycloak
   ```

2. **Verify Environment Variables**
   ```bash
   docker exec dalab-keycloak env | grep GOOGLE
   docker exec dalab-keycloak env | grep FACEBOOK
   ```

3. **Test OAuth2 Endpoints**
   ```bash
   # Test Google OAuth2
   curl "https://accounts.google.com/o/oauth2/v2/auth?client_id=${GOOGLE_CLIENT_ID}&response_type=code&scope=openid%20profile%20email&redirect_uri=http://localhost:9080/realms/dalab/broker/google/endpoint"
   ```

## Production Considerations

### 1. Security Configuration

- **Use HTTPS for all OAuth2 redirect URIs**
- **Configure domain restrictions in OAuth2 apps**
- **Enable rate limiting and monitoring**
- **Use secure credential storage (e.g., AWS Secrets Manager)**

### 2. High Availability

- **Multiple Keycloak instances**
- **Load balancer configuration**
- **Database clustering**
- **Cache replication**

### 3. Monitoring and Logging

- **OAuth2 login success/failure metrics**
- **User creation and role assignment logs**
- **Performance monitoring**
- **Security event logging**

## Support and Resources

### Documentation Links

- [Keycloak Identity Providers](https://www.keycloak.org/docs/latest/server_admin/#_identity_broker)
- [Google OAuth2 Documentation](https://developers.google.com/identity/protocols/oauth2)
- [Facebook Login Documentation](https://developers.facebook.com/docs/facebook-login/)

### Contact Information

For issues or questions regarding social login configuration:
- Technical Lead: [email]
- DevOps Team: [email]
- Documentation: This guide

---

**Last Updated**: 2025-01-02  
**Version**: 1.0  
**Author**: DALab Development Team 