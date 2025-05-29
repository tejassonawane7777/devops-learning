# **Data Automation Lab UI - End-to-End Implementation Roadmap**

**Objective:** End-to-end UI for the Data Automation Lab (DALab) platform. This involves building out missing pages/components, wiring up existing placeholder interactions, implementing full functionality for all user flows, and ensuring adherence to the established UI/UX design principles (elegant, rich, modern, role-aware).

**Core Reference Documents for the Agent:**

1. DALab PRD v2.1 (Strategic & Finalized): For overall product functionality, API interaction expectations, RBAC rules, and business logic.  
2. DALab_Page_By_Page_UI_Prompts_v1 (Role-Specific Update): Contains detailed prompts for each page, including embedded wireframe information, role-specific dashboard requirements, and detailed KPI/component specifications.  
3. Data Automation Lab - Technical Design Document v1.2 (Refined Event Format) (ID: DALab_Technical_Design_Doc_v1): For architectural details, event definitions, and Event Center concepts.  
4. Existing App.tsx and UI Page PDFs: As a baseline of current components that may be reused or refactored.

**Guiding Principles for Implementation:**

1. [x] **Reusability:** Identify and create common composite components.  
2. [x] **Interactivity:** Ensure all buttons, links, etc., are fully functional.  
3. [x] **Data Flow:** Implement connections to backend APIs.  
4. [ ] **State Management:** Utilize Redux Toolkit/Zustand effectively.  
5. [x] **User Feedback:** Implement loading indicators, success/error messages.  
6. [x] **Empty States:** Design and implement clear empty states.  
7. [x] **Consistency:** Maintain visual and interactive consistency.

## **Implementation Steps:**

### **Phase 0: Foundation & Global Enhancements**

*(Leverage Prompt 1 in DALab_Page_By_Page_UI_Prompts_v1 (Role-Specific Update))*

1. **[x] Review & Refine Main Application Shell:**  
   1. [x] Ensure the Persistent Left Navigation Bar is fully implemented, collapsible, highlights the active section, and its links are **dynamically rendered and controlled by Role-Based Access Control (RBAC)**.  
   2. [x] Verify the Top Header Bar (Logo, User Info, Logout) is functional and correctly displays user information.  
   3. [x] **Upgrade/Confirm Routing:** Implement robust client-side routing (e.g., react-router-dom v6+) for all routes, role-based protection, and navigation state management.  
   4. [x] Establish global styling (MUI/Ant Design) for the "elegant, rich, modern" aesthetic.  
2. **[x] Implement User Profile Section (New Page/Component):**  
   1. [x] Create "My Profile" page accessible from Top Header Bar.  
   2. [x] Allow users to view their details (name, email, role - read-only).  
   3. [x] Implement functionality for users to upload/change/remove a profile photo.  
   4. [x] Allow users to edit optional details (Job Title, Department, Phone Number).  
   5. [x] Implement "Save Changes" functionality with API calls.  
   6. [x] Implement "Change Password" functionality (Keycloak integration).  
   7. [x] Implement user-specific notification preferences section (UI only for now).

### **Phase 1: Authentication Flow Completion (with Keycloak Integration)**

*(Leverage Prompt 2 in DALab_Page_By_Page_UI_Prompts_v1 (Role-Specific Update), using Login.pdf and Signup page.pdf as visual guides)*

1. **[x] Enhance Login Page (AuthEntryPoint.tsx based on Login.pdf):**  
   1. [x] Wire up Email/Password login fields to initiate OAuth2 flow with Keycloak.  
   2. [x] Wire up "Login with Google" and "Login with Facebook" buttons to initiate OAuth 2.0 client-side flow, redirecting to Keycloak for federation.  
   3. [x] Implement "Forgot Password?" link to redirect to Keycloak's password reset flow.  
   4. [x] Ensure "Sign Up" link navigates to SignUp.tsx.  
2. **[x] Enhance Signup Page (SignUp.tsx based on Signup page.pdf):**  
   1. [x] Ensure all fields are present and validated.  
   2. [x] Implement "Create Account" button to call backend API for Keycloak registration.  
   3. [x] Ensure "Sign up with Google" and "Sign up with Facebook" buttons route through Keycloak federation for new user registration.  
   4. [x] Ensure "Already have an account? Log in" link navigates back to Login Page.  
3. **[x] Implement Forgot Password Flow (Leveraging Keycloak):**  
   1. [x] Create UI to input email for reset link, triggering Keycloak's flow via backend. (Achieved by redirecting to Keycloak's built-in password reset page which includes the email input UI)  
4. **[x] Error & Success Handling:** Implement comprehensive user feedback for all authentication actions.  
5. **[x] JWT Management & Redirection:**  
   1. [x] Securely store Keycloak JWT upon successful login/signup. (Handled by Keycloak JS adapter)  
   2. [x] Redirect user to appropriate role-based dashboard. (Basic implementation in App.tsx)  
   3. [x] Set up mechanisms to include JWT in Authorization header for API calls. (Axios interceptor in utils/api.ts)

### **Phase 2: Role-Based Dashboards - Full Implementation & Specific KPIs**

*(Leverage Prompts 3.1-3.4 in DALab_Page_By_Page_UI_Prompts_v1 (Role-Specific Update))*

1. **[x] For CDO/VP Dashboard (HomePageCdo.tsx based on CDO-Dashboard.pdf):**  
   1. [x] Implement/Verify KPI Card: "Overall Data Governance Score".  
   2. [x] Implement/Verify KPI Card: "Active Automated Policies".  
   3. [x] Implement/Verify KPI Card: "Estimated Monthly Cost Savings".  
   4. [x] Implement/Verify KPI Card: "Critical Compliance Alerts".  
   5. [x] Implement KPI Card: "Data Lineage Coverage".  
   6. [x] Implement/Verify "Action Items" widget.  
   7. [x] Implement/Verify "Recent Policy Activity" widget.  
   8. [x] Implement/Verify "Quick Access Links/Actions."  
   9. [x] Implement/Verify "Data Assets by Type" chart.  
2. **[x] For Director (Engg/Product) Dashboard (HomePageDir.tsx / HomePageExec.tsx):**  
   1. [x] Implement KPI Card: "Active Data Policies Impacting My Teams".  
   2. [x] Implement KPI Card: "Recently Discovered Datasets (Last 7 Days)".  
   3. [x] Implement KPI Card: "Assets with Missing Business Metadata".  
   4. [x] Implement KPI Card (Engg): "Status of Automated Policy Configurations".  
   5. [x] Implement KPI Card (Engg): "Data Source Connection Health".  
   6. [x] Implement relevant widgets: "Policy Overview," "Data Usability Insights (Product)," "Technical Configuration Status (Engg)."  
3. **[x] For Data Engineer/Scientist (DE/DS) Dashboard (DataEngineerDashboard.tsx):**  
   1. [x] Implement KPI Card: "New Datasets Discovered (Matching Interests/Projects)".  
   2. [x] Implement KPI Card: "Data Assets Recently Labeled/Governed".  
   3. [x] Implement KPI Card: "Data Flagged for Archival/Deletion Impacting Workflows".  
   4. [x] Implement widgets: "My Watched/Recently Used Datasets," "Data Discovery & Preparation," "Quick Search Catalog," "Policy Impact Notifications."  
4. **[x] For Admin Dashboard (New Component: AdminDashboard.tsx):**  
   1. [x] Implement KPI Card: "SmartDiscovery Job Status (Last Run)".  
   2. [x] Implement KPI Card: "AutoLabel Job Status (Last Run)".  
   3. [x] Implement KPI Card: "Policy Engine Status".  
   4. [x] Implement KPI Card: "Cloud Connection Status (GCP, AWS, etc.)".  
   5. [x] Implement KPI Card: "Metadata Capture Rate (Technical & Business)".  
   6. [x] Implement KPI Card: "Lineage Data Capture Status".  
   7. [x] Implement KPI Card: "Active Users".  
   8. [x] Implement KPI Card: "Recent Login Failures".  
   9. [x] Implement widgets: "Recent Activity Logs," "Policy & Configuration Management," "User Management Overview."  
5. **[x] For all dashboards:**  
   1. [x] Wire up all links and buttons to navigate or trigger actions.  
   2. [x] Implement API calls for all data.  
   3. [x] Implement specified mini-charts.  
   4. [x] Ensure correct dashboard loads by role.

### **Phase 3: Policy Management Center - End-to-End Functionality**

*(Leverage Prompts 4 & 5. Use/refactor PolicyManagementHub2.tsx (visuals in Data Policy Center.pdf) and PolicyWizardFlow.tsx. LabelCreateNewPolicyPopup.tsx might be integrated or become a template for quick actions.)*

1. **[x] Policy List Views (PolicyManagementHub2.tsx):**  
   1. [x] For each tab (Labeling, Archival, Deletion, Compliance Rules):  
      1. [x] Ensure "Create New \[Policy Type\] Policy" button (RBAC) launches PolicyWizardFlow.tsx.  
      2. [x] Implement functional filter/search.  
      3. [x] Wire up all table actions (Edit, Delete, Activate/Deactivate, View Details - RBAC) to launch PolicyWizardFlow.tsx (for Edit), confirmation modals, or a new Policy Detail View component.  
2. **[x] Policy Creation/Editing Wizard (PolicyWizardFlow.tsx - Requires significant implementation/enhancement):**  
   1. [x] Implement the full multi-step wizard (General Info, Scope & Conditions, Action, Review & Impact Preview, Activation).  
   2. [x] Build Visual Rule Builder (Step 2): NEW major component. UI for adding conditions, AND/OR logic.  
   3. [x] Build Advanced Mode (JSON/YAML) (Step 2): Toggle to a text area for direct input.  
   4. [x] Build Action Configuration UI (Step 3): Specific forms for each policy type's actions.  
   5. [x] Implement "Impact Preview" (Step 4\) with API call or placeholder.  
   6. [x] Wire "Save Draft" and "Activate Policy" to APIs.  
3. **[x] Policy Detail View (PolicyDetailView.tsx):**  
   1. [x] Create a read-only view for selected policy details, impact, and history.

### **Phase 4: Data Catalog - Full Interactivity & Detail**

*(Leverage Prompts 6 & 7. Use/refactor DataCatalog.tsx (visuals in Catalog.pdf))*

1. **[x] Data Catalog Main View (DataCatalog.tsx):**  
   1. [x] Implement **Faceted Filters Sidebar (New Component/Section)** with functional filters.  
   2. [x] Implement toggle for **List View / Card View**.  
   3. [x] Ensure search, sorting, and pagination are fully functional.  
2. **[x] Asset Detail View (New Component/Modal or significant enhancement):**  
   1. [x] Implement this view to open when an asset is selected.  
   2. [x] Build all specified tabs/sections (Overview, Business Context, Labels & Tags, Usage Metrics, Schema, Applied Policies, Lineage, Compliance).  
   3. [x] **Business Context:** Make fields editable (RBAC) and wire to backend API.  
   4. [x] **Labels & Tags:** Implement "Manage Labels" button to open a **New LabelManagerPopup.tsx component** for adding/removing labels (RBAC, API connected).  
   5. [x] **Usage Metrics:** Fetch and display metrics, including the small trend chart.  
   6. [x] Wire links from "Applied Policies" to the new Policy Detail View.

### **Phase 5: Smart Agent UIs - Complete Implementation for Each Agent**

*(Leverage Prompts 8.1-8.5. Use/refactor existing agent pages and create new components as needed. Visuals in Smart Discovery.pdf, Smart Label.pdf, Smart Archivel.pdf, Smart Deletion.pdf)*

1. **[x] SmartDiscovery Agent UI:**  
   1. [x] **Overview Tab (DiscoveryAgentOverview.tsx):** Implement/verify KPI cards, "Assets Discovered Over Time" chart, "Recent Discovery Activity" log.  
   2. [x] **Configuration Tab (DataDiscoveryAgentConfig.tsx):** Build comprehensive forms for "Connected Data Sources," "Crawl Scope & Schedule," "Audit Log Parser Configuration." Enforce RBAC. Wire to backend.  
   3. [x] **Discovered Assets Log Tab (DiscoveryAgentAssetLog.tsx):** Ensure filterable/sortable data table is functional.  
2. **[x] AutoLabel Agent UI:**  
   1. [x] **Overview Tab (LabelAgentOverview.tsx):** Implement/verify KPI cards, "Top Applied Labels" pie chart, "Rule Activity/Hit Count" bar chart, "Recent Activity Log."  
   2. [x] **Rule Configuration Tab (LabelRuleConfig.tsx):** Button to "Manage Labeling Policies" (linking to Policy Center), display active policies. Enforce RBAC.  
   3. [x] **ML Configuration Tab (LabelMlConfig.tsx):** Build forms for "LLM Integration Settings" and "Sampling Configuration." Enable/disable ML labeling. Enforce RBAC. Wire to backend.  
   4. [x] **Labeling Activity Tab (New Component):** Implement filterable/sortable data table.  
3. **[x] AutoArchival Agent UI:**  
   1. [x] **Overview Tab (ArchivalAgentOverview.tsx):** Implement/verify KPI cards, "Potential Cost Savings" chart, "Data by Archival Status" donut chart, "Recent Activity Log."  
   2. [x] **Policy Configuration Tab (ArchivalAgentPolicyConfiguration.tsx):** Button to "Manage Archival Policies" (linking to Policy Center), display active policies. Enforce RBAC.  
   3. [x] **Archival Activity & Savings Tab (ArchivalAgentActivitySaving.tsx):** Ensure filterable/sortable data table is functional with savings summary.  
4. **[x] AutoDelete Agent UI:**  
   1. [x] **Overview Tab (DeleteAgentOverview.tsx):** Implement/verify KPI cards, "Potential Storage Reclaimed" chart, "Recent Activity Log."  
   2. [x] **Policy Configuration Tab (DeleteAgentConfig.tsx):** Button to "Manage Deletion Policies" (linking to Policy Center), display active policies. Enforce RBAC.  
   3. [x] **Deletion Activity & Savings Tab (New Component):** Implement filterable/sortable data table. Display summary.  
5. **[x] AutoCompliance Agent UI (ComplianceAgentView.tsx):**  
   1. [x] **Overview Tab:** Implement KPI cards, interactive **Compliance Heatmap (New complex component)**, "Recent Activity Log."  
   2. [x] **Configuration Tab (New Component/Section):** Build forms for "Monitored Regulations," button to "Manage Compliance Rules," agent settings. Enforce RBAC. Wire to backend.  
   3. [x] **Violations/Checks Tab (New Component):** Implement filterable/sortable data table.

### **Phase 6: Reporting Center - Key Reports Implementation**

*(Leverage Prompt 9. Use/refactor ReportingInsightsHub.tsx (visuals in Analytics.pdf))*

1. **[x] Reporting Center Hub (ReportingInsightsHub.tsx):**  
   1. [x] Implement main navigation (tabs/cards) to: "Cost Optimization," "Compliance Posture," "Data Governance," "Admin System Reports."  
2. **[x] Individual Report Views (New Components):**  
   1. [x] **Cost Optimization Report:** Enhance Analytics.pdf design with full interactivity.  
   2. [x] **Compliance Posture Report:** Build new report with heatmaps, trend charts.  
   3. [x] **Data Governance Report:** Build new report (metadata/label/policy coverage).  
   4. [x] **System Operations Report (Admin):** Build new report (job success/failure, processing times).  
   5. [x] Ensure all reports have functional filters, "Export Data" capabilities, and connect to backend Reports API.

### **Phase 7: Administration Section - Full Functionality**

*(Leverage Prompt 10. Use/refactor AdminControlHub.tsx, AdminCloudConnections.tsx (visuals in Cloud Connections.pdf), AdminCloudConnectionWizard1.tsx. DataSourceConfiguration.tsx for Platform Settings.)*

1. **[x] Cloud Connection Setup (AdminCloudConnections.tsx & AdminCloudConnectionWizard1.tsx):**  
   1. [x] Ensure "Add New Connection" button launches the full multi-step wizard.  
   2. [x] **Build out the Wizard (AdminCloudConnectionWizard1.tsx):** Dynamic forms for GCP, AWS, Azure, OCI auth details, "Test Connection" button, Save.  
   3. [x] Ensure connections list has functional Edit/Test/Delete actions.  
2. **[x] User Management (New Component/Page, linked from AdminControlHub.tsx):**  
   1. [x] Build UI to list users (search/filter).  
   2. [x] Build UI to create new users (integrating with Keycloak).  
   3. [x] Build UI to edit user details and assign/change roles (updating Keycloak).  
   4. [x] Build UI to manage user status (in Keycloak).  
3. **[x] System Logs & Monitoring (New Component/Page, linked from AdminControlHub.tsx):**  
   1. [x] Build UI to view platform operational logs.  
   2. [x] Build UI to display aggregated job statuses.  
   3. [x] Build UI to display basic system performance metrics.  
4. **[x] Platform Settings (Potentially extending DataSourceConfiguration.tsx or New Page):**  
   1. [x] Build UI for global configurations (e.g., notification preferences, global API keys).

### **Phase 8: Event Center UI Implementation (New Phase)**

*(Leverage TDD v1.2 Section 6.5: Event Center UI Conceptual details and Section 6.4 for event types)*

1. **[ ] Design & Implement Event Center Main Page (New Component/Page):**  
   1. [ ] UI for Event Stream Viewing: Display a real-time or near real-time feed of platform events (from Kafka via backend).  
   2. [ ] Implement Robust Filtering & Searching: Allow users to filter events by eventType, eventSource, severity, timestamp range, assetId, userId, etc.  
   3. [ ] Implement Event Details View: On clicking an event, show a modal or drill-down view with the full event payload (backend will convert Protobuf to JSON for UI display if needed, or UI handles Protobuf if feasible).  
2. **[ ] Implement Event Subscription & Notification Rules UI (New Component/Section):**  
   1. [ ] Allow authorized users (e.g., Admin, CDO/VP) to create rules to subscribe to specific event types or patterns.  
   2. [ ] UI to define notification actions for these rules (e.g., send email, trigger in-app notification). This will likely involve a **New Rule Builder Component** tailored for event conditions and notification actions.  
   3. [ ] Interface to manage (view, edit, delete, activate/deactivate) existing subscription rules.  
3. **[ ] Implement Action Trigger Configuration UI (New Component/Section - Advanced/Post-MVP consideration for some actions):**  
   1. [ ] UI for users to define automated actions based on event patterns (e.g., "IF Compliance.Violation.Detected AND Severity is CRITICAL THEN Trigger_Webhook_X").  
   2. [ ] Start with simple actions like triggering DALab in-app notifications or applying a specific DALab label based on an event.  
   3. [ ] Design a rule builder interface (potentially extending the one from step 2.2) for constructing these event-action rules.  
4. **[ ] Implement Audit Log for Event Center Actions (New Component/View):**  
   1. [ ] Display a log of actions taken by the Event Center based on user-defined rules and their outcomes.  
5. **[ ] Backend API Integration:** Connect all Event Center functionalities to backend APIs that:  
   1. [ ] Provide a stream or queryable history of platform events.  
   2. [ ] Manage user-defined event subscription rules and notification configurations.  
   3. [ ] Manage user-defined event-action trigger rules.

### **Phase 9: Cross-Cutting Concerns & Polish (Previously Phase 8\)**

1. [x] **Comprehensive Error Handling & User Feedback:** Systematically implement user-friendly error messages, loading indicators, and success toasts/notifications.  
2. [x] **Empty States:** Design and implement informative empty states for all lists, tables, dashboards, report areas.  
3. [x] **Tooltips & Help Text:** Add tooltips to icons, buttons, and complex form fields.  
4. [ ] **Responsiveness & Accessibility:** Thoroughly test and refine for responsiveness and accessibility.  
5. [x] **Performance Optimization:** Review and optimize component rendering, API calls, and state management.  
6. [ ] **Final UX Review:** Conduct full UX review against design plans and PRD.

This roadmap provides a structured approach to completing the DALab UI. The "vibe coding agent" should tackle these phases sequentially, focusing on creating reusable components and ensuring each feature is fully interactive and connected.