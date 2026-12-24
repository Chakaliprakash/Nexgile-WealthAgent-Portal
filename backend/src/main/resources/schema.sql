DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS feature_flags;
DROP TABLE IF EXISTS integrations;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS advisor_tasks;
DROP TABLE IF EXISTS philanthropy_dafs;
DROP TABLE IF EXISTS estates_trusts;
DROP TABLE IF EXISTS audit_events;
DROP TABLE IF EXISTS approval_workflows;
DROP TABLE IF EXISTS tax_opportunities;
DROP TABLE IF EXISTS goals;
DROP TABLE IF EXISTS holdings;
DROP TABLE IF EXISTS accounts;
DROP TABLE IF EXISTS vault_documents;
DROP TABLE IF EXISTS participant_accounts;
DROP TABLE IF EXISTS retirement_plans;
DROP TABLE IF EXISTS households;

CREATE TABLE households (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    primary_client VARCHAR(120) NOT NULL,
    advisor_team VARCHAR(120) NOT NULL,
    risk_profile VARCHAR(50) NOT NULL,
    net_worth DECIMAL(18, 2) NOT NULL,
    ytd_return_pct DECIMAL(6, 2) NOT NULL,
    benchmark_return_pct DECIMAL(6, 2) NOT NULL,
    as_of_date DATE NOT NULL
);

CREATE TABLE accounts (
    id VARCHAR(36) PRIMARY KEY,
    household_id VARCHAR(36) NOT NULL,
    account_name VARCHAR(150) NOT NULL,
    account_type VARCHAR(50) NOT NULL,
    custodian VARCHAR(100) NOT NULL,
    balance DECIMAL(18, 2) NOT NULL,
    cost_basis DECIMAL(18, 2) NOT NULL,
    unrealized_gain DECIMAL(18, 2) NOT NULL,
    freshness_status VARCHAR(30) NOT NULL,
    last_synced_at VARCHAR(40) NOT NULL,
    FOREIGN KEY (household_id) REFERENCES households(id)
);

CREATE TABLE holdings (
    id VARCHAR(36) PRIMARY KEY,
    account_id VARCHAR(36) NOT NULL,
    ticker VARCHAR(20) NOT NULL,
    security_name VARCHAR(150) NOT NULL,
    asset_class VARCHAR(60) NOT NULL,
    sector VARCHAR(60) NOT NULL,
    shares DECIMAL(14, 4) NOT NULL,
    market_value DECIMAL(18, 2) NOT NULL,
    cost_basis DECIMAL(18, 2) NOT NULL,
    esg_score INT NOT NULL,
    FOREIGN KEY (account_id) REFERENCES accounts(id)
);

CREATE TABLE goals (
    id VARCHAR(36) PRIMARY KEY,
    household_id VARCHAR(36) NOT NULL,
    title VARCHAR(150) NOT NULL,
    category VARCHAR(50) NOT NULL,
    target_amount DECIMAL(18, 2) NOT NULL,
    current_amount DECIMAL(18, 2) NOT NULL,
    target_year INT NOT NULL,
    priority VARCHAR(30) NOT NULL,
    funding_status VARCHAR(30) NOT NULL,
    FOREIGN KEY (household_id) REFERENCES households(id)
);

CREATE TABLE tax_opportunities (
    id VARCHAR(36) PRIMARY KEY,
    household_id VARCHAR(36) NOT NULL,
    account_name VARCHAR(150) NOT NULL,
    ticker VARCHAR(20) NOT NULL,
    replacement_ticker VARCHAR(20) NOT NULL,
    harvest_loss DECIMAL(18, 2) NOT NULL,
    estimated_tax_savings DECIMAL(18, 2) NOT NULL,
    wash_sale_clear_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    FOREIGN KEY (household_id) REFERENCES households(id)
);

CREATE TABLE retirement_plans (
    id VARCHAR(36) PRIMARY KEY,
    plan_name VARCHAR(180) NOT NULL,
    sponsor_name VARCHAR(150) NOT NULL,
    fiduciary_type VARCHAR(40) NOT NULL,
    total_assets DECIMAL(18, 2) NOT NULL,
    participants_count INT NOT NULL,
    participation_rate_pct DECIMAL(5, 2) NOT NULL,
    avg_deferral_pct DECIMAL(5, 2) NOT NULL,
    ips_status VARCHAR(40) NOT NULL,
    form_5500_status VARCHAR(40) NOT NULL,
    per_participant_fee DECIMAL(10, 2) NOT NULL,
    benchmark_fee DECIMAL(10, 2) NOT NULL
);

CREATE TABLE participant_accounts (
    id VARCHAR(36) PRIMARY KEY,
    plan_id VARCHAR(36) NOT NULL,
    participant_name VARCHAR(120) NOT NULL,
    balance DECIMAL(18, 2) NOT NULL,
    roth_pct DECIMAL(5, 2) NOT NULL,
    traditional_pct DECIMAL(5, 2) NOT NULL,
    deferral_pct DECIMAL(5, 2) NOT NULL,
    employer_match_pct DECIMAL(5, 2) NOT NULL,
    vested_pct DECIMAL(5, 2) NOT NULL,
    projected_monthly_income DECIMAL(12, 2) NOT NULL,
    readiness_score INT NOT NULL,
    FOREIGN KEY (plan_id) REFERENCES retirement_plans(id)
);

CREATE TABLE vault_documents (
    id VARCHAR(36) PRIMARY KEY,
    household_id VARCHAR(36) NOT NULL,
    title VARCHAR(180) NOT NULL,
    ai_category VARCHAR(60) NOT NULL,
    doc_version VARCHAR(20) NOT NULL,
    shared_with VARCHAR(120) NOT NULL,
    signature_status VARCHAR(40) NOT NULL,
    uploaded_at DATE NOT NULL,
    FOREIGN KEY (household_id) REFERENCES households(id)
);

CREATE TABLE approval_workflows (
    id VARCHAR(36) PRIMARY KEY,
    item_type VARCHAR(60) NOT NULL,
    title VARCHAR(180) NOT NULL,
    requested_by VARCHAR(100) NOT NULL,
    impact_summary VARCHAR(220) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_at VARCHAR(40) NOT NULL
);

CREATE TABLE audit_events (
    id VARCHAR(36) PRIMARY KEY,
    actor VARCHAR(100) NOT NULL,
    actor_role VARCHAR(60) NOT NULL,
    action_type VARCHAR(60) NOT NULL,
    entity_ref VARCHAR(120) NOT NULL,
    details VARCHAR(300) NOT NULL,
    event_time VARCHAR(40) NOT NULL
);

CREATE TABLE estates_trusts (
    id VARCHAR(36) PRIMARY KEY,
    household_id VARCHAR(36) NOT NULL,
    entity_name VARCHAR(160) NOT NULL,
    entity_type VARCHAR(60) NOT NULL,
    primary_beneficiary VARCHAR(120) NOT NULL,
    trustee_name VARCHAR(120) NOT NULL,
    estimated_value DECIMAL(18, 2) NOT NULL,
    next_review_date VARCHAR(30) NOT NULL,
    distribution_status VARCHAR(40) NOT NULL
);

CREATE TABLE philanthropy_dafs (
    id VARCHAR(36) PRIMARY KEY,
    household_id VARCHAR(36) NOT NULL,
    vehicle_name VARCHAR(160) NOT NULL,
    vehicle_type VARCHAR(60) NOT NULL,
    balance DECIMAL(18, 2) NOT NULL,
    ytd_grants DECIMAL(18, 2) NOT NULL,
    tax_deduction_est DECIMAL(18, 2) NOT NULL,
    mission_focus VARCHAR(140) NOT NULL
);

CREATE TABLE advisor_tasks (
    id VARCHAR(36) PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    client_name VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    due_date VARCHAR(30) NOT NULL,
    priority VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL
);

CREATE TABLE notifications (
    id VARCHAR(36) PRIMARY KEY,
    category VARCHAR(50) NOT NULL,
    title VARCHAR(180) NOT NULL,
    message VARCHAR(280) NOT NULL,
    severity VARCHAR(30) NOT NULL,
    is_read BOOLEAN NOT NULL,
    created_at VARCHAR(40) NOT NULL
);

CREATE TABLE integrations (
    id VARCHAR(36) PRIMARY KEY,
    provider_name VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    adapter_mode VARCHAR(40) NOT NULL,
    status VARCHAR(30) NOT NULL,
    last_sync VARCHAR(40) NOT NULL
);

CREATE TABLE feature_flags (
    flag_key VARCHAR(80) PRIMARY KEY,
    description VARCHAR(200) NOT NULL,
    enabled BOOLEAN NOT NULL
);

CREATE TABLE transactions (
    id VARCHAR(36) PRIMARY KEY,
    account_id VARCHAR(36) NOT NULL,
    tx_date VARCHAR(30) NOT NULL,
    ticker VARCHAR(20) NOT NULL,
    tx_type VARCHAR(30) NOT NULL,
    amount DECIMAL(18, 2) NOT NULL,
    source_batch VARCHAR(60) NOT NULL
);

CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY,
    email VARCHAR(160) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    password_hash VARCHAR(256) NOT NULL,
    auth_provider VARCHAR(30) NOT NULL,
    role_name VARCHAR(80) NOT NULL,
    avatar_url VARCHAR(300),
    created_at VARCHAR(40) NOT NULL
);
