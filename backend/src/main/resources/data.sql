INSERT INTO households (id, name, primary_client, advisor_team, risk_profile, net_worth, ytd_return_pct, benchmark_return_pct, as_of_date)
VALUES
('HH-1001', 'Vance Family Household', 'Elena Vance', 'Apex Private Wealth Team', 'Growth with Tax Alpha', 14850000.00, 11.42, 9.85, '2026-12-23');

INSERT INTO accounts (id, household_id, account_name, account_type, custodian, balance, cost_basis, unrealized_gain, freshness_status, last_synced_at)
VALUES
('ACC-01', 'HH-1001', 'Vance Joint Taxable Brokerage', 'Taxable', 'Fidelity Institutional', 6420000.00, 4890000.00, 1530000.00, 'LIVE', '2026-12-23 14:25 IST'),
('ACC-02', 'HH-1001', 'Elena Vance Revocable Living Trust', 'Trust', 'Schwab Advisor Services', 4150000.00, 3210000.00, 940000.00, 'LIVE', '2026-12-23 14:25 IST'),
('ACC-03', 'HH-1001', 'Executive 401(k) & Roth IRA', 'Retirement', 'Vanguard Institutional', 2840000.00, 1980000.00, 860000.00, 'LIVE', '2026-12-23 14:20 IST'),
('ACC-04', 'HH-1001', 'Vance Family DAF (Philanthropy)', 'DAF', 'National Philanthropic Trust', 920000.00, 610000.00, 310000.00, 'SYNCED', '2026-12-23 13:50 IST'),
('ACC-05', 'HH-1001', '529 Education & Treasury Cash', 'Education & Banking', 'J.P. Morgan Private Bank', 520000.00, 505000.00, 15000.00, 'LIVE', '2026-12-23 14:26 IST');

INSERT INTO holdings (id, account_id, ticker, security_name, asset_class, sector, shares, market_value, cost_basis, esg_score)
VALUES
('HLD-01', 'ACC-01', 'VTI', 'Vanguard Total Stock Market ETF', 'US Equity', 'Broad Market', 11200.0000, 3192000.00, 2340000.00, 82),
('HLD-02', 'ACC-01', 'MUB', 'iShares National Muni Bond ETF', 'Fixed Income', 'Municipal Bonds', 18500.0000, 1979500.00, 2015000.00, 88),
('HLD-03', 'ACC-01', 'VXUS', 'Vanguard Total International ETF', 'Intl Equity', 'Global Ex-US', 19800.0000, 1248500.00, 1310000.00, 85),
('HLD-04', 'ACC-02', 'QUAL', 'iShares MSCI USA Quality Factor ETF', 'US Equity', 'Quality Growth', 14200.0000, 2485000.00, 1850000.00, 86),
('HLD-05', 'ACC-02', 'BX', 'Blackstone Private Real Estate Trust', 'Alternatives', 'Private Real Estate', 11100.0000, 1665000.00, 1360000.00, 74),
('HLD-06', 'ACC-03', 'VINIX', 'Vanguard Institutional Index Fund', 'US Equity', 'Large Cap Blend', 6200.0000, 2840000.00, 1980000.00, 81);

INSERT INTO goals (id, household_id, title, category, target_amount, current_amount, target_year, priority, funding_status)
VALUES
('GOL-01', 'HH-1001', 'Financial Independence & Retirement', 'Retirement', 8500000.00, 6950000.00, 2034, 'CRITICAL', 'ON_TRACK'),
('GOL-02', 'HH-1001', 'Grandchildren Ivy League 529 Endowment', 'Education', 750000.00, 520000.00, 2032, 'HIGH', 'ON_TRACK'),
('GOL-03', 'HH-1001', 'Clean Energy Philanthropic Grant Fund', 'Legacy', 1200000.00, 920000.00, 2029, 'MEDIUM', 'NEEDS_REVIEW');

INSERT INTO tax_opportunities (id, household_id, account_name, ticker, replacement_ticker, harvest_loss, estimated_tax_savings, wash_sale_clear_date, status)
VALUES
('TAX-01', 'HH-1001', 'Vance Joint Taxable Brokerage', 'VXUS', 'IXUS', 61500.00, 22755.00, '2027-01-23', 'PENDING_APPROVAL'),
('TAX-02', 'HH-1001', 'Vance Joint Taxable Brokerage', 'MUB', 'VTEB', 35500.00, 13135.00, '2027-01-23', 'PENDING_APPROVAL'),
('TAX-03', 'HH-1001', 'Elena Vance Revocable Living Trust', 'EFA', 'VEA', 18400.00, 6808.00, '2027-01-19', 'APPROVED');

INSERT INTO retirement_plans (id, plan_name, sponsor_name, fiduciary_type, total_assets, participants_count, participation_rate_pct, avg_deferral_pct, ips_status, form_5500_status, per_participant_fee, benchmark_fee)
VALUES
('PLN-401K', 'Nexgile Tech Corp 401(k) Savings Plan', 'Nexgile Technologies Inc.', 'ERISA 3(38)', 184500000.00, 2480, 91.40, 8.60, 'COMPLIANT', 'FILED_ON_TIME', 38.00, 46.00),
('PLN-DB', 'Nexgile Executive Cash Balance Plan', 'Nexgile Technologies Inc.', 'ERISA 3(21)', 42800000.00, 145, 98.00, 12.40, 'WATCHLIST_1_FUND', 'IN_REVIEW', 112.00, 120.00);

INSERT INTO participant_accounts (id, plan_id, participant_name, balance, roth_pct, traditional_pct, deferral_pct, employer_match_pct, vested_pct, projected_monthly_income, readiness_score)
VALUES
('PRT-901', 'PLN-401K', 'Prakash Sharma', 412500.00, 35.00, 65.00, 10.00, 4.50, 100.00, 6840.00, 87);

INSERT INTO vault_documents (id, household_id, title, ai_category, doc_version, shared_with, signature_status, uploaded_at)
VALUES
('DOC-01', 'HH-1001', 'Vance Revocable Living Trust (2026 Amendment)', 'Estate & Trust', 'v3.2', 'Estate Attorney, Advisor', 'E_SIGNED', '2026-11-14'),
('DOC-02', 'HH-1001', '2025 Federal & State Form 1040 Package', 'Tax Return', 'v1.0', 'CPA, Tax Specialist', 'ARCHIVED', '2026-04-12'),
('DOC-03', 'HH-1001', 'Q4 Tax-Aware Rebalancing IPS Addendum', 'Advisory & IPS', 'v2.1', 'Elena Vance, Advisor', 'AWAITING_SIGN', '2026-12-20');

INSERT INTO approval_workflows (id, item_type, title, requested_by, impact_summary, status, created_at)
VALUES
('APR-101', 'TAX_HARVEST', 'Harvest $61,500 loss in VXUS -> IXUS', 'Tax Engine (Automated)', 'Saves ~$22,755 in short-term capital gains; wash-sale safe', 'PENDING', '2026-12-23 09:15 IST'),
('APR-102', 'REBALANCE', 'Trim US Equity (+2.4%) & Fund Municipal Ladder', 'Apex Wealth Advisor', 'Restores 60/30/10 target allocation within $15k gain budget', 'PENDING', '2026-12-23 10:40 IST'),
('APR-103', 'TRUST_DIST', 'Q4 Educational Distribution to Beneficiary Trust', 'Elena Vance (Client)', '$25,000 distribution from Vance Living Trust', 'APPROVED', '2026-12-22 16:05 IST');

INSERT INTO audit_events (id, actor, actor_role, action_type, entity_ref, details, event_time)
VALUES
('AUD-001', 'System Reconciliation', 'PLATFORM', 'DATA_SYNC', 'ACC-01..ACC-05', 'Custodian positions & tax lots reconciled; 0 breaks detected', '2026-12-23 14:25 IST'),
('AUD-002', 'Marcus Sterling, CFA', 'ADVISOR', 'CALC_REVIEW', 'GOL-01', 'Monte Carlo retirement projection reviewed (as-of 2026-12-23)', '2026-12-23 11:10 IST'),
('AUD-003', 'Sarah Jenkins, JD', 'TRUST_OFFICER', 'APPROVAL_GRANTED', 'APR-103', 'Approved $25,000 educational trust distribution per Trust Sec 4.2', '2026-12-22 16:30 IST');

INSERT INTO estates_trusts (id, household_id, entity_name, entity_type, primary_beneficiary, trustee_name, estimated_value, next_review_date, distribution_status)
VALUES
('EST-01', 'HH-1001', 'Elena Vance Revocable Living Trust', 'Revocable Trust', 'Maya Vance & Leo Vance', 'Sarah Jenkins, JD', 4150000.00, '2027-03-15', 'ACTIVE'),
('EST-02', 'HH-1001', 'Vance Family Dynasty Irrevocable Trust', 'Irrevocable Trust', 'Vance Grandchildren', 'Northern Trust Fiduciary', 2400000.00, '2027-06-01', 'PENDING_DIST_REVIEW');

INSERT INTO philanthropy_dafs (id, household_id, vehicle_name, vehicle_type, balance, ytd_grants, tax_deduction_est, mission_focus)
VALUES
('DAF-01', 'HH-1001', 'Vance Family Clean Energy DAF', 'Donor-Advised Fund', 920000.00, 145000.00, 53650.00, 'Clean Energy & STEM Scholarships'),
('DAF-02', 'HH-1001', 'Vance Community Arts Endowment', 'Charitable Remainder Trust', 380000.00, 28000.00, 10360.00, 'Local Arts & Youth Education');

INSERT INTO advisor_tasks (id, title, client_name, category, due_date, priority, status)
VALUES
('TSK-01', 'Q4 Tax-Loss Harvest & Wash-Sale Sign-off', 'Elena Vance', 'Tax Alpha', '2026-12-28', 'HIGH', 'OPEN'),
('TSK-02', 'Prepare 3(38) Investment Committee Agenda', 'Nexgile Tech Corp', 'Institutional', '2026-12-30', 'HIGH', 'OPEN'),
('TSK-03', 'Annual Estate & Beneficiary Review Call', 'Vance Household', 'Estate', '2027-01-12', 'MEDIUM', 'COMPLETED');

INSERT INTO notifications (id, category, title, message, severity, is_read, created_at)
VALUES
('NTF-01', 'TAX_ACTION', 'Tax-Loss Harvest Threshold Triggered', 'VXUS unrealized loss exceeded $50k threshold ($61,500 available).', 'HIGH', false, '2026-12-23 09:15 IST'),
('NTF-02', 'COMPLIANCE', 'Form 5500 & IPS Watchlist Reminder', 'Cash Balance Plan (PLN-DB) has 1 fund on IPS Watchlist.', 'MEDIUM', false, '2026-12-23 10:00 IST'),
('NTF-03', 'TRUST_DIST', 'Trust Distribution Approved', '$25,000 educational distribution approved for Vance Living Trust.', 'LOW', true, '2026-12-22 16:30 IST');

INSERT INTO integrations (id, provider_name, category, adapter_mode, status, last_sync)
VALUES
('INT-01', 'Fidelity Institutional', 'Custodian', 'SANDBOX_ADAPTER', 'CONNECTED', '2026-12-23 14:25 IST'),
('INT-02', 'Schwab Advisor Services', 'Custodian', 'SANDBOX_ADAPTER', 'CONNECTED', '2026-12-23 14:25 IST'),
('INT-03', 'Morningstar Fund Data', 'Market & Fund Data', 'SANDBOX_ADAPTER', 'CONNECTED', '2026-12-23 14:00 IST'),
('INT-04', 'DocuSign eSignature', 'Document Workflow', 'SANDBOX_ADAPTER', 'CONNECTED', '2026-12-23 13:40 IST'),
('INT-05', 'DOL EFAST2 Form 5500', 'Regulatory Filing', 'SANDBOX_ADAPTER', 'CONNECTED', '2026-12-23 12:15 IST');

INSERT INTO feature_flags (flag_key, description, enabled)
VALUES
('ai_db_copilot', 'Enable Floating WealthAgent AI Direct DB Studio', true),
('daily_tax_harvest', 'Enable Automated Daily Tax-Loss Harvesting Scanner', true),
('monte_carlo_engine', 'Enable Interactive Monte Carlo & Stress Testing', true),
('sandbox_outage_sim', 'Simulate Custodian Outage / Stale Data Banner', false);

INSERT INTO transactions (id, account_id, tx_date, ticker, tx_type, amount, source_batch)
VALUES
('TXN-01', 'ACC-01', '2026-12-20', 'VTI', 'BUY', 125000.00, 'SEED_DEMO'),
('TXN-02', 'ACC-01', '2026-12-21', 'MUB', 'DIVIDEND', 8420.50, 'SEED_DEMO');
