import streamlit as st
import requests
import json
import time
from datetime import datetime
import pandas as pd
import plotly.express as px
import plotly.graph_objects as go

# Page configuration
st.set_page_config(
    page_title="DALab Build Pipeline",
    page_icon="🏗️",
    layout="wide",
    initial_sidebar_state="expanded"
)

# Custom CSS for better styling
st.markdown("""
<style>
    .main-header {
        font-size: 2.5rem;
        color: #1f77b4;
        text-align: center;
        margin-bottom: 2rem;
    }
    .status-success {
        color: #28a745;
        font-weight: bold;
    }
    .status-failure {
        color: #dc3545;
        font-weight: bold;
    }
    .status-pending {
        color: #ffc107;
        font-weight: bold;
    }
    .metric-card {
        background-color: #f8f9fa;
        padding: 1rem;
        border-radius: 0.5rem;
        border-left: 4px solid #1f77b4;
    }
</style>
""", unsafe_allow_html=True)

# Initialize session state
if 'build_history' not in st.session_state:
    st.session_state.build_history = []
if 'current_builds' not in st.session_state:
    st.session_state.current_builds = {}

# Header
st.markdown('<h1 class="main-header">🏗️ DALab Build Pipeline</h1>', unsafe_allow_html=True)

# Sidebar for controls
with st.sidebar:
    st.header("🚀 Build Controls")
    
    # Manual build trigger
    st.subheader("Manual Build")
    selected_service = st.selectbox(
        "Select Service",
        ["All Services", "da-discovery", "da-catalog", "da-policyengine", "da-reporting", 
         "da-autolabel", "da-autoarchival", "da-autodelete", "da-autocompliance", "da-admin-service"]
    )
    
    if st.button("🚀 Trigger Build", type="primary"):
        # Simulate build trigger
        build_id = f"build_{int(time.time())}"
        st.session_state.current_builds[build_id] = {
            "service": selected_service,
            "status": "running",
            "start_time": datetime.now(),
            "progress": 0
        }
        st.success(f"Build triggered for {selected_service}")
    
    st.divider()
    
    # Build settings
    st.subheader("⚙️ Build Settings")
    parallel_builds = st.slider("Max Parallel Builds", 1, 9, 3)
    cache_enabled = st.checkbox("Enable Build Cache", value=True)
    test_coverage = st.checkbox("Generate Test Coverage", value=True)
    
    st.divider()
    
    # GitHub integration
    st.subheader("🔗 GitHub Integration")
    github_repo = st.text_input("GitHub Repository", value="your-org/microservices-dalab")
    github_branch = st.selectbox("Branch", ["main", "develop", "feature/*"])
    
    if st.button("🔄 Sync with GitHub"):
        st.info("Syncing with GitHub...")

# Main content area
col1, col2, col3, col4 = st.columns(4)

# Build metrics
with col1:
    st.markdown('<div class="metric-card">', unsafe_allow_html=True)
    st.metric("Total Builds", len(st.session_state.build_history))
    st.markdown('</div>', unsafe_allow_html=True)

with col2:
    st.markdown('<div class="metric-card">', unsafe_allow_html=True)
    success_rate = 85 if st.session_state.build_history else 0
    st.metric("Success Rate", f"{success_rate}%")
    st.markdown('</div>', unsafe_allow_html=True)

with col3:
    st.markdown('<div class="metric-card">', unsafe_allow_html=True)
    avg_build_time = "2.5 min" if st.session_state.build_history else "0 min"
    st.metric("Avg Build Time", avg_build_time)
    st.markdown('</div>', unsafe_allow_html=True)

with col4:
    st.markdown('<div class="metric-card">', unsafe_allow_html=True)
    active_builds = len([b for b in st.session_state.current_builds.values() if b["status"] == "running"])
    st.metric("Active Builds", active_builds)
    st.markdown('</div>', unsafe_allow_html=True)

# Current builds section
st.header("🔄 Current Builds")

if st.session_state.current_builds:
    for build_id, build_info in st.session_state.current_builds.items():
        with st.container():
            col1, col2, col3, col4 = st.columns([2, 1, 1, 1])
            
            with col1:
                st.write(f"**{build_info['service']}**")
                st.write(f"Build ID: {build_id}")
            
            with col2:
                if build_info['status'] == 'running':
                    st.markdown('<span class="status-pending">🔄 Running</span>', unsafe_allow_html=True)
                elif build_info['status'] == 'success':
                    st.markdown('<span class="status-success">✅ Success</span>', unsafe_allow_html=True)
                else:
                    st.markdown('<span class="status-failure">❌ Failed</span>', unsafe_allow_html=True)
            
            with col3:
                st.write(f"Progress: {build_info['progress']}%")
                st.progress(build_info['progress'] / 100)
            
            with col4:
                if st.button("View Logs", key=f"logs_{build_id}"):
                    st.text_area("Build Logs", value="[INFO] Building da-discovery...\n[INFO] Tests passed...\n[INFO] Build successful!", height=100)
else:
    st.info("No active builds")

# Build history
st.header("📊 Build History")

# Sample build history data
if not st.session_state.build_history:
    sample_data = [
        {"service": "da-discovery", "status": "success", "duration": "1.2m", "timestamp": "2025-01-27 10:30"},
        {"service": "da-catalog", "status": "success", "duration": "2.1m", "timestamp": "2025-01-27 10:25"},
        {"service": "da-policyengine", "status": "failed", "duration": "0.8m", "timestamp": "2025-01-27 10:20"},
        {"service": "da-reporting", "status": "success", "duration": "1.8m", "timestamp": "2025-01-27 10:15"},
        {"service": "da-autolabel", "status": "success", "duration": "2.3m", "timestamp": "2025-01-27 10:10"},
    ]
    st.session_state.build_history = sample_data

# Display build history as a table
df = pd.DataFrame(st.session_state.build_history)
if not df.empty:
    # Color code the status column
    def color_status(val):
        if val == 'success':
            return 'background-color: #d4edda'
        elif val == 'failed':
            return 'background-color: #f8d7da'
        else:
            return 'background-color: #fff3cd'
    
    styled_df = df.style.applymap(color_status, subset=['status'])
    st.dataframe(styled_df, use_container_width=True)

# Build analytics
st.header("📈 Build Analytics")

# Create sample analytics data
services = ["da-discovery", "da-catalog", "da-policyengine", "da-reporting", "da-autolabel"]
build_times = [1.2, 2.1, 1.8, 1.5, 2.3]
success_rates = [95, 88, 92, 85, 90]

# Build time chart
fig1 = px.bar(
    x=services, 
    y=build_times,
    title="Average Build Times by Service",
    labels={"x": "Service", "y": "Build Time (minutes)"},
    color=build_times,
    color_continuous_scale="viridis"
)
st.plotly_chart(fig1, use_container_width=True)

# Success rate chart
fig2 = px.pie(
    values=success_rates,
    names=services,
    title="Build Success Rates by Service"
)
st.plotly_chart(fig2, use_container_width=True)

# Recent activity timeline
st.header("🕒 Recent Activity")

# Sample timeline data
timeline_data = [
    {"time": "10:30", "event": "Build completed: da-discovery", "type": "success"},
    {"time": "10:25", "event": "Build started: da-catalog", "type": "info"},
    {"time": "10:20", "event": "Build failed: da-policyengine", "type": "error"},
    {"time": "10:15", "event": "Integration tests passed", "type": "success"},
    {"time": "10:10", "event": "Deployment to test environment", "type": "info"},
]

for item in timeline_data:
    if item["type"] == "success":
        st.success(f"**{item['time']}** - {item['event']}")
    elif item["type"] == "error":
        st.error(f"**{item['time']}** - {item['event']}")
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