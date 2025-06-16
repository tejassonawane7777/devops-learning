import streamlit as st
import requests
import json
import time
from datetime import datetime
import pandas as pd
import plotly.express as px
import plotly.graph_objects as go
import subprocess
import os

# Page configuration
st.set_page_config(
    page_title="DALab Deployment Manager",
    page_icon="🚀",
    layout="wide",
    initial_sidebar_state="expanded"
)

# Custom CSS for better styling
st.markdown("""
<style>
    .main-header {
        font-size: 2.5rem;
        color: #007bff;
        text-align: center;
        margin-bottom: 2rem;
    }
    .deploy-success {
        color: #28a745;
        font-weight: bold;
    }
    .deploy-failure {
        color: #dc3545;
        font-weight: bold;
    }
    .deploy-pending {
        color: #ffc107;
        font-weight: bold;
    }
    .health-good {
        color: #28a745;
    }
    .health-warning {
        color: #ffc107;
    }
    .health-critical {
        color: #dc3545;
    }
    .metric-card {
        background-color: #f8f9fa;
        padding: 1rem;
        border-radius: 0.5rem;
        border-left: 4px solid #007bff;
    }
</style>
""", unsafe_allow_html=True)

# Initialize session state
if 'deployments' not in st.session_state:
    st.session_state.deployments = []
if 'current_deployments' not in st.session_state:
    st.session_state.current_deployments = {}
if 'environment_status' not in st.session_state:
    st.session_state.environment_status = {}

# Header
st.markdown('<h1 class="main-header">🚀 DALab Deployment Manager</h1>', unsafe_allow_html=True)

# Sidebar for deployment controls
with st.sidebar:
    st.header("🚀 Deployment Controls")
    
    # Environment selection
    st.subheader("Environment")
    environment = st.selectbox(
        "Select Environment",
        ["Development", "Test", "Staging"]
    )
    
    # Deployment type
    st.subheader("Deployment Type")
    deployment_type = st.selectbox(
        "Select Deployment Type",
        ["Full Deployment", "Service Update", "Rollback", "Health Check"]
    )
    
    # Service selection
    st.subheader("Service Selection")
    if deployment_type == "Service Update":
        selected_services = st.multiselect(
            "Select Services",
            ["da-discovery", "da-catalog", "da-policyengine", "da-reporting", 
             "da-autolabel", "da-autoarchival", "da-autodelete", "da-autocompliance", "da-admin-service"],
            default=["da-discovery"]
        )
    else:
        selected_services = ["All Services"]
    
    # Deployment configuration
    st.subheader("⚙️ Deployment Config")
    auto_rollback = st.checkbox("Auto Rollback on Failure", value=True)
    health_check_timeout = st.number_input("Health Check Timeout (s)", min_value=30, max_value=300, value=120)
    parallel_deployment = st.checkbox("Parallel Deployment", value=False)
    
    # Deploy button
    if st.button("🚀 Deploy", type="primary"):
        deployment_id = f"deploy_{int(time.time())}"
        st.session_state.current_deployments[deployment_id] = {
            "environment": environment,
            "type": deployment_type,
            "services": selected_services,
            "status": "running",
            "start_time": datetime.now(),
            "progress": 0,
            "logs": []
        }
        st.success(f"Deployment started for {environment}")
    
    st.divider()
    
    # Environment management
    st.subheader("🌍 Environment Management")
    if st.button("🔧 Setup Environment"):
        st.info(f"Setting up {environment} environment...")
    
    if st.button("🧹 Cleanup Environment"):
        st.info(f"Cleaning up {environment} environment...")
    
    if st.button("📊 Health Check"):
        st.info("Running health checks...")

# Main content area
col1, col2, col3, col4 = st.columns(4)

# Deployment metrics
with col1:
    st.markdown('<div class="metric-card">', unsafe_allow_html=True)
    total_deployments = len(st.session_state.deployments)
    st.metric("Total Deployments", total_deployments)
    st.markdown('</div>', unsafe_allow_html=True)

with col2:
    st.markdown('<div class="metric-card">', unsafe_allow_html=True)
    success_rate = 95 if st.session_state.deployments else 0
    st.metric("Success Rate", f"{success_rate}%")
    st.markdown('</div>', unsafe_allow_html=True)

with col3:
    st.markdown('<div class="metric-card">', unsafe_allow_html=True)
    avg_deploy_time = "3.2 min" if st.session_state.deployments else "0 min"
    st.metric("Avg Deploy Time", avg_deploy_time)
    st.markdown('</div>', unsafe_allow_html=True)

with col4:
    st.markdown('<div class="metric-card">', unsafe_allow_html=True)
    active_deployments = len([d for d in st.session_state.current_deployments.values() if d["status"] == "running"])
    st.metric("Active Deployments", active_deployments)
    st.markdown('</div>', unsafe_allow_html=True)

# Current deployments
st.header("🔄 Current Deployments")

if st.session_state.current_deployments:
    for deploy_id, deploy_info in st.session_state.current_deployments.items():
        with st.container():
            col1, col2, col3, col4, col5 = st.columns([2, 1, 1, 1, 1])
            
            with col1:
                st.write(f"**{deploy_info['environment']} - {deploy_info['type']}**")
                st.write(f"Services: {', '.join(deploy_info['services'])}")
                st.write(f"Deploy ID: {deploy_id}")
            
            with col2:
                if deploy_info['status'] == 'running':
                    st.markdown('<span class="deploy-pending">🔄 Running</span>', unsafe_allow_html=True)
                elif deploy_info['status'] == 'success':
                    st.markdown('<span class="deploy-success">✅ Success</span>', unsafe_allow_html=True)
                else:
                    st.markdown('<span class="deploy-failure">❌ Failed</span>', unsafe_allow_html=True)
            
            with col3:
                st.write(f"Progress: {deploy_info['progress']}%")
                st.progress(deploy_info['progress'] / 100)
            
            with col4:
                duration = datetime.now() - deploy_info['start_time']
                st.write(f"Duration: {duration.seconds}s")
            
            with col5:
                if st.button("View Logs", key=f"logs_{deploy_id}"):
                    st.text_area("Deployment Logs", value="[INFO] Starting deployment...\n[INFO] Building services...\n[INFO] Deploying to environment...", height=100)
else:
    st.info("No active deployments")

# Environment health status
st.header("🏥 Environment Health Status")

# Sample environment status
if not st.session_state.environment_status:
    environments = ["Development", "Test", "Staging"]
    services = ["da-discovery", "da-catalog", "da-policyengine", "da-reporting", "da-autolabel"]
    
    for env in environments:
        st.session_state.environment_status[env] = {}
        for service in services:
            st.session_state.environment_status[env][service] = {
                "status": "healthy" if env != "Staging" else "warning",
                "response_time": 120 if env == "Development" else 85,
                "uptime": 99.9 if env != "Staging" else 95.2,
                "last_check": datetime.now().strftime("%H:%M:%S")
            }

# Display environment health
for env, services_status in st.session_state.environment_status.items():
    st.subheader(f"🌍 {env} Environment")
    
    # Create a DataFrame for the environment
    env_data = []
    for service, status in services_status.items():
        env_data.append({
            "Service": service,
            "Status": status["status"],
            "Response Time (ms)": status["response_time"],
            "Uptime (%)": status["uptime"],
            "Last Check": status["last_check"]
        })
    
    df = pd.DataFrame(env_data)
    
    # Color code the status
    def color_status(val):
        if val == 'healthy':
            return 'background-color: #d4edda'
        elif val == 'warning':
            return 'background-color: #fff3cd'
        else:
            return 'background-color: #f8d7da'
    
    styled_df = df.style.applymap(color_status, subset=['Status'])
    st.dataframe(styled_df, use_container_width=True)

# Deployment history
st.header("📊 Deployment History")

# Sample deployment history
if not st.session_state.deployments:
    sample_deployments = [
        {"environment": "Development", "type": "Full Deployment", "status": "success", "duration": "2.5m", "timestamp": "2025-01-27 10:30"},
        {"environment": "Test", "type": "Service Update", "status": "success", "duration": "1.8m", "timestamp": "2025-01-27 10:25"},
        {"environment": "Development", "type": "Rollback", "status": "success", "duration": "1.2m", "timestamp": "2025-01-27 10:20"},
        {"environment": "Test", "type": "Full Deployment", "status": "failed", "duration": "0.8m", "timestamp": "2025-01-27 10:15"},
        {"environment": "Development", "type": "Service Update", "status": "success", "duration": "1.5m", "timestamp": "2025-01-27 10:10"},
    ]
    st.session_state.deployments = sample_deployments

# Display deployment history
df = pd.DataFrame(st.session_state.deployments)
if not df.empty:
    # Color code the status
    def color_deploy_status(val):
        if val == 'success':
            return 'background-color: #d4edda'
        elif val == 'failed':
            return 'background-color: #f8d7da'
        else:
            return 'background-color: #fff3cd'
    
    styled_df = df.style.applymap(color_deploy_status, subset=['status'])
    st.dataframe(styled_df, use_container_width=True)

# Deployment analytics
st.header("📈 Deployment Analytics")

# Deployment success rate by environment
env_success_data = {
    "Environment": ["Development", "Test", "Staging"],
    "Success Rate (%)": [98, 92, 85],
    "Avg Deploy Time (min)": [2.1, 3.5, 4.2],
    "Total Deployments": [45, 32, 18]
}

env_df = pd.DataFrame(env_success_data)

# Success rate chart
fig1 = px.bar(
    env_df,
    x="Environment",
    y="Success Rate (%)",
    title="Deployment Success Rate by Environment",
    color="Success Rate (%)",
    color_continuous_scale="RdYlGn"
)
st.plotly_chart(fig1, use_container_width=True)

# Deployment time chart
fig2 = px.line(
    env_df,
    x="Environment",
    y="Avg Deploy Time (min)",
    title="Average Deployment Time by Environment",
    markers=True
)
st.plotly_chart(fig2, use_container_width=True)

# Service deployment frequency
st.header("🔄 Service Deployment Frequency")

# Sample service deployment data
service_deploy_data = {
    "Service": ["da-discovery", "da-catalog", "da-policyengine", "da-reporting", "da-autolabel"],
    "Deployments (24h)": [8, 6, 12, 4, 7],
    "Avg Deploy Time (min)": [1.8, 2.2, 1.5, 2.8, 2.0],
    "Success Rate (%)": [96, 94, 98, 92, 95]
}

service_df = pd.DataFrame(service_deploy_data)

# Service deployment frequency chart
fig3 = px.bar(
    service_df,
    x="Service",
    y="Deployments (24h)",
    title="Service Deployment Frequency (Last 24h)",
    color="Success Rate (%)",
    color_continuous_scale="RdYlGn"
)
st.plotly_chart(fig3, use_container_width=True)

# Infrastructure monitoring
st.header("🖥️ Infrastructure Monitoring")

# Sample infrastructure metrics
infra_data = {
    "Metric": ["CPU Usage", "Memory Usage", "Disk Usage", "Network I/O", "Database Connections"],
    "Development": [45, 62, 38, 120, 25],
    "Test": [52, 68, 42, 150, 32],
    "Staging": [38, 55, 35, 95, 18]
}

infra_df = pd.DataFrame(infra_data)
st.dataframe(infra_df, use_container_width=True)

# Infrastructure chart
fig4 = px.bar(
    infra_df,
    x="Metric",
    y=["Development", "Test", "Staging"],
    title="Infrastructure Metrics by Environment",
    barmode="group"
)
st.plotly_chart(fig4, use_container_width=True)

# Recent activity timeline
st.header("🕒 Recent Activity")

# Sample activity data
activity_data = [
    {"time": "10:30", "event": "Deployment completed: Development", "type": "success"},
    {"time": "10:25", "event": "Health check passed: Test", "type": "success"},
    {"time": "10:20", "event": "Rollback initiated: Staging", "type": "warning"},
    {"time": "10:15", "event": "Service update failed: Test", "type": "error"},
    {"time": "10:10", "event": "Environment cleanup: Development", "type": "info"},
]

for item in activity_data:
    if item["type"] == "success":
        st.success(f"**{item['time']}** - {item['event']}")
    elif item["type"] == "error":
        st.error(f"**{item['time']}** - {item['event']}")
    elif item["type"] == "warning":
        st.warning(f"**{item['time']}** - {item['event']}")
    else:
        st.info(f"**{item['time']}** - {item['event']}")

# Auto-refresh
if st.button("🔄 Refresh"):
    st.rerun()

# Auto-refresh every 30 seconds
st.markdown("""
<script>
    setTimeout(function(){
        window.location.reload();
    }, 30000);
</script>
""", unsafe_allow_html=True) 