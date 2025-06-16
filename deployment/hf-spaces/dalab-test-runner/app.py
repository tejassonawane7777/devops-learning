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
    page_title="DALab Test Runner",
    page_icon="🧪",
    layout="wide",
    initial_sidebar_state="expanded"
)

# Custom CSS for better styling
st.markdown("""
<style>
    .main-header {
        font-size: 2.5rem;
        color: #28a745;
        text-align: center;
        margin-bottom: 2rem;
    }
    .test-success {
        color: #28a745;
        font-weight: bold;
    }
    .test-failure {
        color: #dc3545;
        font-weight: bold;
    }
    .test-pending {
        color: #ffc107;
        font-weight: bold;
    }
    .metric-card {
        background-color: #f8f9fa;
        padding: 1rem;
        border-radius: 0.5rem;
        border-left: 4px solid #28a745;
    }
    .coverage-high {
        color: #28a745;
    }
    .coverage-medium {
        color: #ffc107;
    }
    .coverage-low {
        color: #dc3545;
    }
</style>
""", unsafe_allow_html=True)

# Initialize session state
if 'test_runs' not in st.session_state:
    st.session_state.test_runs = []
if 'current_tests' not in st.session_state:
    st.session_state.current_tests = {}

# Header
st.markdown('<h1 class="main-header">🧪 DALab Test Runner</h1>', unsafe_allow_html=True)

# Sidebar for test controls
with st.sidebar:
    st.header("🧪 Test Controls")
    
    # Test type selection
    st.subheader("Test Types")
    test_type = st.selectbox(
        "Select Test Type",
        ["Unit Tests", "Integration Tests", "Performance Tests", "End-to-End Tests", "All Tests"]
    )
    
    # Service selection
    st.subheader("Service Selection")
    selected_services = st.multiselect(
        "Select Services",
        ["da-discovery", "da-catalog", "da-policyengine", "da-reporting", 
         "da-autolabel", "da-autoarchival", "da-autodelete", "da-autocompliance", "da-admin-service"],
        default=["da-discovery", "da-catalog", "da-policyengine"]
    )
    
    # Test configuration
    st.subheader("⚙️ Test Configuration")
    parallel_tests = st.slider("Max Parallel Tests", 1, 9, 3)
    test_timeout = st.number_input("Test Timeout (minutes)", min_value=1, max_value=60, value=10)
    generate_coverage = st.checkbox("Generate Coverage Report", value=True)
    fail_fast = st.checkbox("Fail Fast", value=False)
    
    # Run tests button
    if st.button("🚀 Run Tests", type="primary"):
        test_run_id = f"test_{int(time.time())}"
        st.session_state.current_tests[test_run_id] = {
            "type": test_type,
            "services": selected_services,
            "status": "running",
            "start_time": datetime.now(),
            "progress": 0,
            "results": {}
        }
        st.success(f"Test run started for {test_type}")
    
    st.divider()
    
    # Test environment
    st.subheader("🌍 Test Environment")
    env_type = st.selectbox("Environment", ["Local", "Docker", "CI/CD"])
    database_type = st.selectbox("Database", ["PostgreSQL", "H2", "TestContainers"])
    
    if st.button("🔧 Setup Test Environment"):
        st.info("Setting up test environment...")

# Main content area
col1, col2, col3, col4 = st.columns(4)

# Test metrics
with col1:
    st.markdown('<div class="metric-card">', unsafe_allow_html=True)
    total_tests = len(st.session_state.test_runs) * 50  # Sample data
    st.metric("Total Tests", total_tests)
    st.markdown('</div>', unsafe_allow_html=True)

with col2:
    st.markdown('<div class="metric-card">', unsafe_allow_html=True)
    pass_rate = 92 if st.session_state.test_runs else 0
    st.metric("Pass Rate", f"{pass_rate}%")
    st.markdown('</div>', unsafe_allow_html=True)

with col3:
    st.markdown('<div class="metric-card">', unsafe_allow_html=True)
    avg_duration = "45s" if st.session_state.test_runs else "0s"
    st.metric("Avg Duration", avg_duration)
    st.markdown('</div>', unsafe_allow_html=True)

with col4:
    st.markdown('<div class="metric-card">', unsafe_allow_html=True)
    active_tests = len([t for t in st.session_state.current_tests.values() if t["status"] == "running"])
    st.metric("Active Tests", active_tests)
    st.markdown('</div>', unsafe_allow_html=True)

# Current test runs
st.header("🔄 Current Test Runs")

if st.session_state.current_tests:
    for test_id, test_info in st.session_state.current_tests.items():
        with st.container():
            col1, col2, col3, col4, col5 = st.columns([2, 1, 1, 1, 1])
            
            with col1:
                st.write(f"**{test_info['type']}**")
                st.write(f"Services: {', '.join(test_info['services'])}")
                st.write(f"Test ID: {test_id}")
            
            with col2:
                if test_info['status'] == 'running':
                    st.markdown('<span class="test-pending">🔄 Running</span>', unsafe_allow_html=True)
                elif test_info['status'] == 'success':
                    st.markdown('<span class="test-success">✅ Passed</span>', unsafe_allow_html=True)
                else:
                    st.markdown('<span class="test-failure">❌ Failed</span>', unsafe_allow_html=True)
            
            with col3:
                st.write(f"Progress: {test_info['progress']}%")
                st.progress(test_info['progress'] / 100)
            
            with col4:
                duration = datetime.now() - test_info['start_time']
                st.write(f"Duration: {duration.seconds}s")
            
            with col5:
                if st.button("View Results", key=f"results_{test_id}"):
                    st.json(test_info.get('results', {}))
else:
    st.info("No active test runs")

# Test results dashboard
st.header("📊 Test Results Dashboard")

# Sample test results data
if not st.session_state.test_runs:
    sample_results = [
        {"service": "da-discovery", "unit_tests": 45, "integration_tests": 12, "pass_rate": 96, "coverage": 88},
        {"service": "da-catalog", "unit_tests": 52, "integration_tests": 15, "pass_rate": 94, "coverage": 92},
        {"service": "da-policyengine", "unit_tests": 38, "integration_tests": 18, "pass_rate": 89, "coverage": 85},
        {"service": "da-reporting", "unit_tests": 41, "integration_tests": 14, "pass_rate": 91, "coverage": 87},
        {"service": "da-autolabel", "unit_tests": 35, "integration_tests": 16, "pass_rate": 93, "coverage": 90},
    ]
    st.session_state.test_runs = sample_results

# Display test results
df = pd.DataFrame(st.session_state.test_runs)
if not df.empty:
    st.dataframe(df, use_container_width=True)

# Test coverage visualization
st.header("📈 Test Coverage Analysis")

# Coverage chart
services = df['service'].tolist() if not df.empty else ["da-discovery", "da-catalog", "da-policyengine"]
coverage_values = df['coverage'].tolist() if not df.empty else [88, 92, 85, 87, 90]

fig1 = px.bar(
    x=services,
    y=coverage_values,
    title="Test Coverage by Service",
    labels={"x": "Service", "y": "Coverage %"},
    color=coverage_values,
    color_continuous_scale="RdYlGn"
)
fig1.add_hline(y=80, line_dash="dash", line_color="red", annotation_text="Minimum Coverage (80%)")
st.plotly_chart(fig1, use_container_width=True)

# Test execution time chart
execution_times = [45, 52, 38, 41, 35]  # Sample data
fig2 = px.line(
    x=services,
    y=execution_times,
    title="Test Execution Time by Service",
    labels={"x": "Service", "y": "Execution Time (seconds)"},
    markers=True
)
st.plotly_chart(fig2, use_container_width=True)

# Performance test results
st.header("⚡ Performance Test Results")

# Sample performance data
performance_data = {
    "Endpoint": ["/api/v1/discovery/assets", "/api/v1/catalog/search", "/api/v1/policyengine/evaluate"],
    "Response Time (ms)": [120, 85, 200],
    "Throughput (req/s)": [150, 200, 80],
    "Error Rate (%)": [0.1, 0.05, 0.2]
}

perf_df = pd.DataFrame(performance_data)
st.dataframe(perf_df, use_container_width=True)

# Performance chart
fig3 = px.scatter(
    perf_df,
    x="Response Time (ms)",
    y="Throughput (req/s)",
    size="Error Rate (%)",
    color="Endpoint",
    title="Performance Metrics",
    hover_data=["Error Rate (%)"]
)
st.plotly_chart(fig3, use_container_width=True)

# Test failure analysis
st.header("🔍 Test Failure Analysis")

# Sample failure data
failure_data = [
    {"service": "da-policyengine", "test": "PolicyEvaluationTest", "failure": "Timeout", "count": 3},
    {"service": "da-catalog", "test": "AssetSearchTest", "failure": "Database Connection", "count": 1},
    {"service": "da-discovery", "test": "CloudScanTest", "failure": "API Rate Limit", "count": 2},
]

failure_df = pd.DataFrame(failure_data)
if not failure_df.empty:
    st.dataframe(failure_df, use_container_width=True)
    
    # Failure trend chart
    fig4 = px.bar(
        failure_df,
        x="service",
        y="count",
        color="failure",
        title="Test Failures by Service and Type"
    )
    st.plotly_chart(fig4, use_container_width=True)

# Test automation status
st.header("🤖 Test Automation Status")

# Sample automation data
automation_status = {
    "Unit Tests": {"status": "✅ Automated", "last_run": "2 minutes ago", "next_run": "5 minutes"},
    "Integration Tests": {"status": "✅ Automated", "last_run": "10 minutes ago", "next_run": "15 minutes"},
    "Performance Tests": {"status": "🔄 Scheduled", "last_run": "1 hour ago", "next_run": "2 hours"},
    "End-to-End Tests": {"status": "⚠️ Manual", "last_run": "6 hours ago", "next_run": "Manual"},
}

for test_type, info in automation_status.items():
    col1, col2, col3 = st.columns([1, 1, 1])
    with col1:
        st.write(f"**{test_type}**")
    with col2:
        st.write(info["status"])
    with col3:
        st.write(f"Next: {info['next_run']}")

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