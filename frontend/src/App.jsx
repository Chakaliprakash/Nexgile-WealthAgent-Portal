import React, { useEffect, useState } from 'react';
import FloatingAiCopilot from './components/FloatingAiCopilot.jsx';
import LoginOverviewPage from './components/LoginOverviewPage.jsx';

const MODULES = [
  { id: 'overview', label: 'Overview' },
  { id: 'wealth', label: 'Wealth' },
  { id: 'statistics', label: 'Statistics' },
  { id: 'tax', label: 'Tax & Estate' },
  { id: 'institutional', label: 'Company Plans' },
  { id: 'participant', label: 'My Pension' },
  { id: 'advisor', label: 'Advisory' },
  { id: 'integrations', label: 'Connections' },
  { id: 'admin', label: 'Governance' }
];

const ROLES = [
  'Individual Client / Household Owner',
  'Family Member',
  'Beneficiary (Restricted)',
  'Financial / Senior Advisor',
  'Retirement Plan Sponsor / Trustee',
  'Retirement Participant',
  'Compliance / Operations Admin'
];

const ROLE_MODULES = {
  'Individual Client / Household Owner': ['overview', 'wealth', 'statistics', 'tax'],
  'Family Member': ['overview', 'wealth', 'statistics', 'tax'],
  'Beneficiary (Restricted)': ['overview', 'wealth', 'statistics', 'tax'],
  'Financial / Senior Advisor': ['overview', 'wealth', 'statistics', 'tax', 'institutional', 'advisor', 'admin'],
  'Retirement Plan Sponsor / Trustee': ['overview', 'statistics', 'institutional', 'admin'],
  'Retirement Participant': ['overview', 'statistics', 'participant'],
  'Compliance / Operations Admin': ['overview', 'wealth', 'statistics', 'tax', 'institutional', 'participant', 'advisor', 'integrations', 'admin']
};

const LANDING_CARDS = [
  {
    tag: 'PRIVATE WEALTH',
    title: 'All accounts. One clear view.',
    desc: 'Taxable, trust, retirement, and banking balances unified in real time.',
    img: 'https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?auto=format&fit=crop&w=900&q=80',
    target: 'wealth'
  },
  {
    tag: 'TAX ALPHA',
    title: 'Automated tax-loss harvesting.',
    desc: 'Daily wash-sale monitoring and replacement security suggestions.',
    img: 'https://images.unsplash.com/photo-1554224155-6726b3ff858f?auto=format&fit=crop&w=900&q=80',
    target: 'tax'
  },
  {
    tag: 'COMPANY PLANS',
    title: 'Employer pension & compliance.',
    desc: 'Track plan health, annual filings, and employee readiness.',
    img: 'https://images.unsplash.com/photo-1460925895917-afdab827c52f?auto=format&fit=crop&w=900&q=80',
    target: 'institutional'
  },
  {
    tag: 'ADVISORY & ANALYTICS',
    title: 'Monte Carlo & stress testing.',
    desc: 'Probabilistic forecasting, rebalancing previews, and client-360 workflows.',
    img: 'https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=900&q=80',
    target: 'advisor'
  }
];

const ROLE_DESCRIPTIONS = {
  'Individual Client / Household Owner': 'Full view of your household net worth, aggregated accounts, goals, tax-loss harvesting, estate trusts, and advisor messages.',
  'Family Member': 'Shared household view with family financial goals, shared document vault, estate overview, and advisor communication.',
  'Beneficiary (Restricted)': 'Restricted beneficiary view showing trust summaries, shared family documents, and distribution status (read-only).',
  'Financial / Senior Advisor': 'Full advisor workstation with Client-360 tasks, Monte Carlo analytics, tax harvesting approvals, and institutional 401(k) oversight.',
  'Retirement Plan Sponsor / Trustee': 'Institutional plan sponsor view with ERISA 3(38) fiduciary oversight, Form 5500 compliance, and plan fee benchmarking.',
  'Retirement Participant': 'Personal 401(k) portal with contribution split, employer match, vesting, retirement readiness simulator, and learning guides.',
  'Compliance / Operations Admin': 'Enterprise governance, approval workflows, integration adapters, CSV data imports, feature flags, and immutable audit trail.'
};

const fmtCurrency = (val) =>
  new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 0
  }).format(Number(val || 0));

export default function App() {
  const [theme, setTheme] = useState('light');
  const [authUser, setAuthUser] = useState(() => {
    try {
      const saved = localStorage.getItem('nexgile_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [activeModule, setActiveModule] = useState('overview');
  const [roleView, setRoleView] = useState(ROLES[2]);
  const [dashboard, setDashboard] = useState(null);
  const [taxOps, setTaxOps] = useState([]);
  const [taxExtended, setTaxExtended] = useState(null);
  const [retirement, setRetirement] = useState({ plans: [], participant: null });
  const [advisorData, setAdvisorData] = useState(null);
  const [integrations, setIntegrations] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [showNotifications, setShowNotifications] = useState(false);
  const [adminData, setAdminData] = useState(null);
  const [governance, setGovernance] = useState({ approvals: [], auditEvents: [] });
  const [agents, setAgents] = useState([]);
  const [searchQuery, setSearchQuery] = useState('');
  const [searchResults, setSearchResults] = useState([]);
  const [searchFocused, setSearchFocused] = useState(false);
  const SEARCH_SUGGESTIONS = ['Vance', 'Fidelity', 'Trust', 'Retirement', '401(k)'];
  const [extraDeferral, setExtraDeferral] = useState(2);
  const [newTaskTitle, setNewTaskTitle] = useState('');
  const [csvText, setCsvText] = useState('account_id,tx_date,ticker,tx_type,amount\nACC-01,2026-12-23,VTI,BUY,45000.00\nACC-02,2026-12-23,QUAL,BUY,32000.00');
  const [importResult, setImportResult] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const visibleModules = MODULES.filter((m) => (ROLE_MODULES[roleView] || ['wealth']).includes(m.id));

  useEffect(() => {
    const allowed = ROLE_MODULES[roleView] || ['wealth'];
    if (!allowed.includes(activeModule)) {
      setActiveModule(allowed[0]);
    }
  }, [roleView, activeModule]);

  const loadAllData = async () => {
    try {
      setLoading(true);
      const [dashRes, taxRes, taxExtRes, retRes, advRes, intRes, txRes, ntfRes, admRes, govRes, agtRes] =
        await Promise.all([
          fetch('/api/v1/dashboard'),
          fetch('/api/v1/tax-estate'),
          fetch('/api/v1/tax-estate/extended'),
          fetch('/api/v1/retirement'),
          fetch('/api/v1/advisor/analytics'),
          fetch('/api/v1/integrations'),
          fetch('/api/v1/imports/transactions'),
          fetch('/api/v1/notifications'),
          fetch('/api/v1/admin/overview'),
          fetch('/api/v1/governance'),
          fetch('/api/v1/agents/roster')
        ]);
      if (!dashRes.ok) throw new Error('Backend API unavailable');
      setDashboard(await dashRes.json());
      setTaxOps(await taxRes.json());
      setTaxExtended(await taxExtRes.json());
      setRetirement(await retRes.json());
      setAdvisorData(await advRes.json());
      setIntegrations(await intRes.json());
      setTransactions(await txRes.json());
      setNotifications(await ntfRes.json());
      setAdminData(await admRes.json());
      setGovernance(await govRes.json());
      setAgents(await agtRes.json());
      setError('');
    } catch {
      setError('Connect Spring Boot backend on port 8080 to load live database records.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAllData();
  }, []);

  useEffect(() => {
    if (!searchQuery.trim()) {
      setSearchResults([]);
      return;
    }
    const timer = setTimeout(async () => {
      try {
        const res = await fetch(`/api/v1/search?q=${encodeURIComponent(searchQuery)}`);
        if (res.ok) setSearchResults(await res.json());
      } catch {
        setSearchResults([]);
      }
    }, 200);
    return () => clearTimeout(timer);
  }, [searchQuery]);

  const unreadCount = notifications.filter((n) => !n.is_read && !n.IS_READ).length;

  const handleRunAllAgents = async () => {
    const res = await fetch('/api/v1/agents/run-all', { method: 'POST' });
    if (res.ok) {
      setAgents(await res.json());
      loadAllData();
    }
  };

  useEffect(() => {
    document.documentElement.setAttribute('data-theme', theme);
  }, [theme]);

  const handleTaxDecision = async (id, status) => {
    const res = await fetch(`/api/v1/tax-estate/${id}/decision`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'X-Role': roleView },
      body: JSON.stringify({ status, actor: authUser?.fullName || 'Marcus Sterling, CFA', role: roleView })
    });
    if (res.status === 403) { setError('Access Denied: Your role has read-only permissions.'); return; }
    if (res.ok) loadAllData();
  };

  const handleApprovalDecision = async (id, status) => {
    const res = await fetch(`/api/v1/governance/approvals/${id}/decision`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'X-Role': roleView },
      body: JSON.stringify({ status, actor: authUser?.fullName || 'Marcus Sterling, CFA', role: roleView })
    });
    if (res.status === 403) { setError('Access Denied: Your role cannot approve workflows.'); return; }
    if (res.ok) loadAllData();
  };

  const handleCreateTask = async (e) => {
    e.preventDefault();
    if (!newTaskTitle.trim()) return;
    await fetch('/api/v1/advisor/tasks', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ title: newTaskTitle, clientName: 'Elena Vance', category: 'Advisory', dueDate: '2026-12-30', priority: 'HIGH' })
    });
    setNewTaskTitle('');
    loadAllData();
  };

  const handleCompleteTask = async (id) => {
    await fetch(`/api/v1/advisor/tasks/${id}/complete`, { method: 'POST' });
    loadAllData();
  };

  const handleToggleIntegration = async (id) => {
    const res = await fetch(`/api/v1/integrations/${id}/toggle`, {
      method: 'POST',
      headers: { 'X-Role': roleView }
    });
    if (res.status === 403) { setError('Access Denied: Only Compliance / Operations Admin can toggle integrations.'); return; }
    loadAllData();
  };

  const handleImportCsv = async () => {
    const res = await fetch('/api/v1/imports/transactions', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ csv: csvText })
    });
    if (res.ok) {
      setImportResult(await res.json());
      loadAllData();
    }
  };

  const handleToggleFlag = async (key) => {
    const res = await fetch(`/api/v1/admin/flags/${key}/toggle`, {
      method: 'POST',
      headers: { 'X-Role': roleView }
    });
    if (res.status === 403) { setError('Access Denied: Only Compliance / Operations Admin can toggle feature flags.'); return; }
    loadAllData();
  };

  const handleMarkNotificationRead = async (id) => {
    await fetch(`/api/v1/notifications/${id}/read`, { method: 'POST' });
    loadAllData();
  };

  const currentModuleObj = MODULES.find((m) => m.id === activeModule);

  const handleAuthenticated = (authData) => {
    localStorage.setItem('nexgile_token', authData.token);
    localStorage.setItem('nexgile_user', JSON.stringify(authData.user));
    setAuthUser(authData.user);
    if (authData.user?.roleName) {
      setRoleView(authData.user.roleName);
    }
    loadAllData();
  };

  const handleLogout = () => {
    localStorage.removeItem('nexgile_token');
    localStorage.removeItem('nexgile_user');
    setAuthUser(null);
  };

  if (!authUser) {
    return (
      <>
        <LoginOverviewPage onAuthenticated={handleAuthenticated} />
        <FloatingAiCopilot roleView={roleView} onDatabaseMutated={loadAllData} />
      </>
    );
  }

  return (
    <div className="app-shell-topnav">
      <main className="main-area">
        <header className="apple-navbar">
          <div className="apple-navbar-inner">
            <div style={{ display: 'flex', alignItems: 'center', gap: '10px', minWidth: 0 }}>
              <div className="brand-inline" onClick={() => setActiveModule('overview')} title="Back to Overview">
                <img src="/logo.png" alt="NexWealth" className="brand-logo-img" />
                <span>NexWealth</span>
              </div>
              <nav className="top-nav-links">
                {visibleModules.map((m) => (
                  <button
                    key={m.id}
                    data-pill={m.id}
                    className={`top-nav-link ${activeModule === m.id ? 'active' : ''}`}
                    onClick={() => setActiveModule(m.id)}
                  >
                    {m.label}
                  </button>
                ))}
                <a
                  className="top-nav-link"
                  href="https://nexgile.com"
                  target="_blank"
                  rel="noopener noreferrer"
                >
                  Nexgile.com ↗
                </a>
              </nav>
            </div>

            <div className="topbar-actions" style={{ position: 'relative' }}>
              <div className="search-wrap" style={{ width: '115px' }}>
                <input
                  type="text"
                  className="search-input"
                  style={{ padding: '4px 9px', fontSize: '0.68rem', borderRadius: '999px' }}
                  placeholder="Search..."
                  value={searchQuery}
                  onFocus={() => setSearchFocused(true)}
                  onBlur={() => setTimeout(() => setSearchFocused(false), 180)}
                  onChange={(e) => setSearchQuery(e.target.value)}
                />
                {(searchFocused || searchResults.length > 0) && (
                  <div className="search-dropdown" style={{ width: '340px', right: 0, left: 'auto' }}>
                    {!searchQuery.trim() ? (
                      <div style={{ padding: '10px 14px' }}>
                        <div style={{ fontSize: '0.7rem', color: 'var(--text-secondary)', marginBottom: '8px', fontWeight: 600 }}>
                          SUGGESTED SEARCHES
                        </div>
                        <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px' }}>
                          {SEARCH_SUGGESTIONS.map((s) => (
                            <button
                              key={s}
                              type="button"
                              className="quick-chip"
                              onMouseDown={() => setSearchQuery(s)}
                            >
                              {s}
                            </button>
                          ))}
                        </div>
                      </div>
                    ) : searchResults.length > 0 ? (
                      searchResults.slice(0, 6).map((r) => (
                        <div key={`${r.category}-${r.id}`} className="search-row">
                          <div>
                            <strong>{r.title}</strong>
                            <div style={{ fontSize: '0.74rem', color: 'var(--text-secondary)' }}>{r.subtitle}</div>
                          </div>
                          <span className="badge">{r.category}</span>
                        </div>
                      ))
                    ) : (
                      <div style={{ padding: '12px 14px', fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
                        No matching records for "{searchQuery}"
                      </div>
                    )}
                  </div>
                )}
              </div>

              <select
                aria-label="Role View"
                className="btn"
                style={{ maxWidth: '108px', padding: '4px 6px', fontSize: '0.67rem' }}
                value={roleView}
                onChange={(e) => setRoleView(e.target.value)}
              >
                {ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
              </select>

              <button className="btn" style={{ padding: '5px 11px', fontSize: '0.75rem' }} onClick={() => setShowNotifications(!showNotifications)}>
                Alerts ({unreadCount})
              </button>
              <button className="btn" style={{ padding: '5px 11px', fontSize: '0.75rem' }} onClick={() => setTheme(theme === 'light' ? 'dark' : 'light')}>
                {theme === 'light' ? 'Dark' : 'Light'}
              </button>
              <button className="btn" style={{ padding: '5px 11px', fontSize: '0.75rem' }} onClick={handleLogout} title={authUser.email}>
                Sign Out
              </button>

              {showNotifications && (
                <div className="search-dropdown" style={{ width: '360px', right: 0, left: 'auto', top: '42px' }}>
                  <div style={{ padding: '10px 14px', fontWeight: 700, borderBottom: '1px solid var(--border-subtle)' }}>
                    Notifications Center
                  </div>
                  {notifications.map((n) => {
                    const isRead = n.is_read ?? n.IS_READ;
                    return (
                      <div key={n.id} className="search-row" style={{ opacity: isRead ? 0.6 : 1 }}>
                        <div>
                          <strong>{n.title}</strong>
                          <div style={{ fontSize: '0.74rem', color: 'var(--text-secondary)' }}>{n.message}</div>
                        </div>
                        {!isRead && (
                          <button className="btn btn-sm" onClick={() => handleMarkNotificationRead(n.id)}>
                            Read
                          </button>
                        )}
                      </div>
                    );
                  })}
                </div>
              )}
            </div>
          </div>
        </header>

        <div className="apple-promo-ribbon">
          Fiduciary wealth management &amp; automated tax optimization — all accounts synchronized in real time.
        </div>

        {activeModule === 'overview' ? (
          <div>
            <section className="landing-hero-banner" style={{ minHeight: '58vh' }}>
              <div className="landing-hero-content">
                <h1 className="landing-hero-headline">
                  NexWealth. <span>Clarity for every generation.</span>
                </h1>
                <p className="landing-hero-lead">
                  Welcome back, {authUser?.fullName}. You are viewing as <strong>{roleView}</strong> — select any module below or in the top bar.
                </p>
                <div style={{ display: 'flex', gap: '12px', justifyContent: 'center', flexWrap: 'wrap' }}>
                  <button
                    className="btn btn-gold"
                    style={{ padding: '11px 24px', fontSize: '0.9rem' }}
                    onClick={() => setActiveModule(visibleModules.find((m) => m.id !== 'overview')?.id || 'wealth')}
                  >
                    Open My Workspace →
                  </button>
                </div>
              </div>
            </section>

            <section className="landing-section">
              <div className="landing-container">
                <h2 className="apple-section-title">
                  The ecosystem. <span>Everything your wealth needs, connected.</span>
                </h2>
                <div className="horizontal-shelf">
                  {LANDING_CARDS.map((c) => (
                    <div
                      key={c.tag}
                      className="shelf-card"
                      style={{ cursor: 'pointer' }}
                      onClick={() => {
                        if ((ROLE_MODULES[roleView] || []).includes(c.target)) setActiveModule(c.target);
                      }}
                    >
                      <img src={c.img} alt={c.title} className="shelf-img" />
                      <div className="showcase-body">
                        <div className="showcase-tag">{c.tag}</div>
                        <div className="showcase-title">{c.title}</div>
                        <div className="showcase-desc">{c.desc}</div>
                      </div>
                    </div>
                  ))}
                </div>
              </div>
            </section>
          </div>
        ) : (
        <div className="content-body">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '8px' }}>
            <div>
              <h2 className="apple-section-title" style={{ marginBottom: '4px' }}>
                {currentModuleObj?.label}. <span>Designed for clarity.</span>
              </h2>
              <div style={{ fontSize: '0.84rem', color: 'var(--text-secondary)' }}>
                <strong>{roleView}:</strong> {ROLE_DESCRIPTIONS[roleView]}
              </div>
            </div>
            <span className="badge">{authUser?.fullName || roleView}</span>
          </div>

          {error && <div className="card" style={{ borderColor: 'var(--status-danger)' }}>{error}</div>}

          {loading || !dashboard ? (
            <div className="card">Loading enterprise modules from database...</div>
          ) : (
            <>
              {activeModule === 'statistics' && (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}>
                  <div className="kpi-grid">
                    <div className="card">
                      <div className="kpi-label">Household Net Worth</div>
                      <div className="kpi-value mono-num">{fmtCurrency(dashboard.household.netWorth)}</div>
                      <div className="kpi-sub">{dashboard.household.name}</div>
                    </div>
                    <div className="card">
                      <div className="kpi-label">Portfolio YTD vs Benchmark</div>
                      <div className="kpi-value mono-num" style={{ color: '#1E8E3E' }}>+{dashboard.household.ytdReturnPct}%</div>
                      <div style={{ fontSize: '0.78rem', color: 'var(--text-secondary)' }}>Benchmark: +{dashboard.household.benchmarkReturnPct}% (+1.57% Alpha)</div>
                    </div>
                    <div className="card">
                      <div className="kpi-label">Tax Alpha Identified</div>
                      <div className="kpi-value mono-num" style={{ color: '#1A73E8' }}>
                        {fmtCurrency(taxOps.reduce((sum, t) => sum + Number(t.estimatedTaxSavings || 0), 0))}
                      </div>
                      <div style={{ fontSize: '0.78rem', color: 'var(--text-secondary)' }}>Across {taxOps.length} harvesting lots</div>
                    </div>
                    <div className="card">
                      <div className="kpi-label">Avg ESG Score</div>
                      <div className="kpi-value mono-num">
                        {Math.round(dashboard.holdings.reduce((s, h) => s + h.esgScore, 0) / Math.max(1, dashboard.holdings.length))}/100
                      </div>
                      <div style={{ fontSize: '0.78rem', color: 'var(--text-secondary)' }}>Across {dashboard.holdings.length} core holdings</div>
                    </div>
                  </div>

                  <div className="two-col">
                    <div className="card">
                      <div className="section-header">
                        <h3>Asset Allocation</h3>
                        <span className="badge">Live Portfolio</span>
                      </div>
                      {(() => {
                        const entries = Object.entries(dashboard.allocationByAssetClass || {});
                        const total = entries.reduce((s, [, v]) => s + Number(v), 0) || 1;
                        const colors = ['#1A73E8', '#1E8E3E', '#F9AB00', '#D93025'];
                        const radius = 56;
                        const circ = 2 * Math.PI * radius;
                        let offset = 0;

                        return (
                          <div style={{ display: 'flex', alignItems: 'center', gap: '24px', flexWrap: 'wrap' }}>
                            <svg width="144" height="144" viewBox="0 0 144 144" style={{ flexShrink: 0 }}>
                              <circle cx="72" cy="72" r={radius} fill="none" stroke="var(--bg-muted)" strokeWidth="18" />
                              {entries.map(([cls, val], idx) => {
                                const frac = Number(val) / total;
                                const dash = frac * circ;
                                const el = (
                                  <circle
                                    key={cls}
                                    cx="72"
                                    cy="72"
                                    r={radius}
                                    fill="none"
                                    stroke={colors[idx % colors.length]}
                                    strokeWidth="18"
                                    strokeDasharray={`${dash} ${circ - dash}`}
                                    strokeDashoffset={-offset}
                                    transform="rotate(-90 72 72)"
                                  />
                                );
                                offset += dash;
                                return el;
                              })}
                              <text x="72" y="70" textAnchor="middle" fontSize="13" fontWeight="700" fill="var(--text-primary)">
                                {entries.length} Classes
                              </text>
                              <text x="72" y="86" textAnchor="middle" fontSize="10" fill="var(--text-secondary)">
                                100% Tracked
                              </text>
                            </svg>

                            <div style={{ flex: 1, minWidth: '180px', display: 'flex', flexDirection: 'column', gap: '10px' }}>
                              {entries.map(([cls, val], idx) => {
                                const pct = Math.round((Number(val) / total) * 100);
                                return (
                                  <div key={cls} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', fontSize: '0.84rem' }}>
                                    <span style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                                      <span style={{ width: '10px', height: '10px', borderRadius: '50%', background: colors[idx % colors.length] }} />
                                      <strong>{cls}</strong>
                                    </span>
                                    <span className="mono-num">{pct}% • {fmtCurrency(val)}</span>
                                  </div>
                                );
                              })}
                            </div>
                          </div>
                        );
                      })()}
                    </div>

                    {advisorData && (
                      <div className="card">
                        <div className="section-header">
                          <h3>10-Year Wealth Trajectory (Monte Carlo)</h3>
                          <span className="badge">P10 / P50 / P90</span>
                        </div>
                        <svg viewBox="0 0 420 160" style={{ width: '100%', height: '160px', overflow: 'visible' }}>
                          <defs>
                            <linearGradient id="p50Grad" x1="0" y1="0" x2="0" y2="1">
                              <stop offset="0%" stopColor="#1A73E8" stopOpacity="0.22" />
                              <stop offset="100%" stopColor="#1A73E8" stopOpacity="0.0" />
                            </linearGradient>
                          </defs>
                          {(() => {
                            const pts = advisorData.monteCarlo || [];
                            if (pts.length === 0) return null;
                            const maxV = Math.max(...pts.map((p) => Number(p.p90)));
                            const minV = Math.min(...pts.map((p) => Number(p.p10)));
                            const span = Math.max(1, maxV - minV);
                            const mapPts = (key) =>
                              pts.map((p, i) => ({
                                x: (i / Math.max(1, pts.length - 1)) * 400 + 10,
                                y: 140 - ((Number(p[key]) - minV) / span) * 120
                              }));
                            const p50 = mapPts('p50');
                            const p90 = mapPts('p90');
                            const p10 = mapPts('p10');
                            const toStr = (arr) => arr.map((pt) => `${pt.x},${pt.y}`).join(' ');
                            const areaStr = `${toStr(p50)} ${p50[p50.length - 1].x},140 ${p50[0].x},140`;
                            return (
                              <>
                                <polygon fill="url(#p50Grad)" points={areaStr} />
                                <polyline fill="none" stroke="#DADCE0" strokeWidth="1.5" strokeDasharray="4 4" points={toStr(p90)} />
                                <polyline fill="none" stroke="#1A73E8" strokeWidth="3" points={toStr(p50)} />
                                <polyline fill="none" stroke="#1E8E3E" strokeWidth="1.5" strokeDasharray="4 4" points={toStr(p10)} />
                                {p50.map((pt, idx) => idx % 2 === 0 && (
                                  <circle key={idx} cx={pt.x} cy={pt.y} r="3.5" fill="#1A73E8" />
                                ))}
                              </>
                            );
                          })()}
                        </svg>
                        <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.78rem', color: 'var(--text-secondary)', marginTop: '8px' }}>
                          <span>2026 Base: <strong className="mono-num">{fmtCurrency(advisorData.monteCarlo[0]?.p50)}</strong></span>
                          <span>2036 Median: <strong className="mono-num" style={{ color: '#1A73E8' }}>{fmtCurrency(advisorData.monteCarlo[advisorData.monteCarlo.length - 1]?.p50)}</strong></span>
                        </div>
                      </div>
                    )}
                  </div>
                </div>
              )}

              {activeModule === 'wealth' && (
                <>
                  <div className="kpi-grid">
                    <div className="card">
                      <div className="kpi-label">Total Net Worth</div>
                      <div className="kpi-value mono-num">{fmtCurrency(dashboard.household.netWorth)}</div>
                      <div className="kpi-sub">{dashboard.household.name}</div>
                    </div>
                    <div className="card">
                      <div className="kpi-label">YTD Return vs Benchmark</div>
                      <div className="kpi-value mono-num">+{dashboard.household.ytdReturnPct}%</div>
                      <div className="kpi-sub">Benchmark: +{dashboard.household.benchmarkReturnPct}%</div>
                    </div>
                    <div className="card">
                      <div className="kpi-label">Aggregated Accounts</div>
                      <div className="kpi-value mono-num">{dashboard.accounts.length}</div>
                      <div className="kpi-sub">Taxable, Trust, 401(k), DAF, 529</div>
                    </div>
                    <div className="card">
                      <div className="kpi-label">Advisory Team</div>
                      <div className="kpi-value" style={{ fontSize: '1.05rem' }}>{dashboard.household.advisorTeam}</div>
                      <div className="kpi-sub">{dashboard.household.riskProfile}</div>
                    </div>
                  </div>

                  <div className="two-col">
                    <div className="card">
                      <div className="section-header">
                        <h3>Key Accounts</h3>
                        <span className="badge">Top 3 of {dashboard.accounts.length}</span>
                      </div>
                      <div className="table-wrap">
                        <table>
                          <thead>
                            <tr><th>Account</th><th>Balance</th><th>Status</th></tr>
                          </thead>
                          <tbody>
                            {dashboard.accounts.slice(0, 3).map((acc) => (
                              <tr key={acc.id}>
                                <td><strong>{acc.accountName}</strong><br /><small>{acc.custodian}</small></td>
                                <td className="mono-num">{fmtCurrency(acc.balance)}</td>
                                <td><span className="badge badge-success">{acc.freshnessStatus}</span></td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    </div>

                    <div className="card">
                      <div className="section-header"><h3>Goal Progress</h3></div>
                      <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
                        {dashboard.goals.slice(0, 3).map((g) => {
                          const pct = Math.min(100, Math.round((g.currentAmount / g.targetAmount) * 100));
                          return (
                            <div key={g.id}>
                              <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.84rem' }}>
                                <strong>{g.title}</strong>
                                <span className="mono-num">{pct}% ({g.targetYear})</span>
                              </div>
                              <div style={{ fontSize: '0.75rem', color: 'var(--text-secondary)' }}>
                                {fmtCurrency(g.currentAmount)} / {fmtCurrency(g.targetAmount)}
                              </div>
                              <div className="progress-track"><div className="progress-fill" style={{ width: `${pct}%` }} /></div>
                            </div>
                          );
                        })}
                      </div>
                    </div>
                  </div>

                  <div className="two-col">
                    <div className="card">
                      <div className="section-header"><h3>Top Holdings</h3></div>
                      <div className="table-wrap">
                        <table>
                          <thead>
                            <tr><th>Ticker</th><th>Asset Class</th><th>Market Value</th></tr>
                          </thead>
                          <tbody>
                            {dashboard.holdings.slice(0, 3).map((h) => (
                              <tr key={h.id}>
                                <td className="mono-num"><strong>{h.ticker}</strong></td>
                                <td>{h.assetClass}</td>
                                <td className="mono-num">{fmtCurrency(h.marketValue)}</td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                    </div>

                    <div className="card">
                      <div className="section-header"><h3>Family Vault &amp; Advisor</h3></div>
                      <div className="table-wrap">
                        <table>
                          <thead><tr><th>Document</th><th>Status</th></tr></thead>
                          <tbody>
                            {dashboard.documents.slice(0, 2).map((d) => (
                              <tr key={d.id}>
                                <td><strong>{d.title}</strong><br /><small>{d.aiCategory}</small></td>
                                <td><span className="badge">{d.signatureStatus}</span></td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>
                      <div style={{ marginTop: '12px', fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
                        Next Advisor Meeting: <strong>Dec 29, 2026 • 10:00 AM</strong>
                      </div>
                    </div>
                  </div>

                  <div className="disclosure-banner">
                    <strong>Calculation Disclosure:</strong> As-of {dashboard.disclosure.asOfDate} • {dashboard.disclosure.method} • {dashboard.disclosure.assumptions} • {dashboard.disclosure.uncertaintyAndLimitations}
                  </div>
                </>
              )}

              {activeModule === 'tax' && (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '18px' }}>
                  <div className="card">
                    <div className="section-header">
                      <h3>Daily Tax-Loss Harvesting & Wash-Sale Monitor</h3>
                      <span className="badge badge-warning">30-Day Wash-Sale Protected</span>
                    </div>
                    <div className="table-wrap">
                      <table>
                        <thead>
                          <tr><th>Account</th><th>Sell → Replace</th><th>Harvest Loss</th><th>Est. Tax Savings</th><th>Wash Clear</th><th>Status</th><th>Action</th></tr>
                        </thead>
                        <tbody>
                          {taxOps.map((t) => (
                            <tr key={t.id}>
                              <td>{t.accountName}</td>
                              <td className="mono-num"><strong>{t.ticker}</strong> → {t.replacementTicker}</td>
                              <td className="mono-num">{fmtCurrency(t.harvestLoss)}</td>
                              <td className="mono-num" style={{ color: 'var(--status-success)' }}>{fmtCurrency(t.estimatedTaxSavings)}</td>
                              <td className="mono-num">{t.washSaleClearDate}</td>
                              <td><span className={`badge ${t.status === 'APPROVED' ? 'badge-success' : 'badge-warning'}`}>{t.status}</span></td>
                              <td>
                                {t.status === 'PENDING_APPROVAL' ? (
                                  <div style={{ display: 'flex', gap: '6px' }}>
                                    <button className="btn btn-gold btn-sm" onClick={() => handleTaxDecision(t.id, 'APPROVED')}>Approve</button>
                                    <button className="btn btn-sm" onClick={() => handleTaxDecision(t.id, 'REJECTED')}>Reject</button>
                                  </div>
                                ) : <span>Logged</span>}
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  </div>

                  {taxExtended && (
                    <div className="two-col">
                      <div className="card">
                        <div className="section-header"><h3>Estates, Trusts & Beneficiaries</h3></div>
                        <table>
                          <thead><tr><th>Entity</th><th>Beneficiaries</th><th>Est. Value</th><th>Status</th></tr></thead>
                          <tbody>
                            {taxExtended.estatesTrusts.map((e) => (
                              <tr key={e.id}>
                                <td><strong>{e.entity_name}</strong><br /><small>{e.entity_type} • Trustee: {e.trustee_name}</small></td>
                                <td>{e.primary_beneficiary}</td>
                                <td className="mono-num">{fmtCurrency(e.estimated_value)}</td>
                                <td><span className="badge">{e.distribution_status}</span></td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      </div>

                      <div className="card">
                        <div className="section-header"><h3>Philanthropy (DAFs) & RMD / Roth Projection</h3></div>
                        {taxExtended.philanthropy.map((p) => (
                          <div key={p.id} style={{ paddingBottom: '10px', marginBottom: '10px', borderBottom: '1px solid var(--border-subtle)' }}>
                            <strong>{p.vehicle_name}</strong> ({p.vehicle_type})
                            <div style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
                              Balance: {fmtCurrency(p.balance)} • YTD Grants: {fmtCurrency(p.ytd_grants)} • Mission: {p.mission_focus}
                            </div>
                          </div>
                        ))}
                        <div className="disclosure-banner">
                          <strong>RMD & Roth Bracket Projection (Age {taxExtended.rmdAndRoth.age}):</strong> Est. RMD {fmtCurrency(taxExtended.rmdAndRoth.requiredMinimumDistribution)} | Suggested Roth Conversion {fmtCurrency(taxExtended.rmdAndRoth.suggestedRothConversion)} (Est. Tax {fmtCurrency(taxExtended.rmdAndRoth.estimatedConversionTax24Pct)}).
                        </div>
                      </div>
                    </div>
                  )}
                </div>
              )}

              {activeModule === 'institutional' && (
                <div className="card">
                  <div className="section-header">
                    <h3>Company Pension Plans — Compliance &amp; Fee Summary</h3>
                  </div>
                  <div className="table-wrap">
                    <table>
                      <thead>
                        <tr><th>Plan Name</th><th>Type</th><th>Total Assets</th><th>Employees</th><th>Participation</th><th>Compliance</th><th>Annual Filing</th><th>Fee / Benchmark</th></tr>
                      </thead>
                      <tbody>
                        {retirement.plans.map((p) => (
                          <tr key={p.id}>
                            <td><strong>{p.planName.replace('401(k)', 'Pension')}</strong><br /><small>{p.sponsorName}</small></td>
                            <td><span className="badge">Managed Plan</span></td>
                            <td className="mono-num">{fmtCurrency(p.totalAssets)}</td>
                            <td className="mono-num">{p.participantsCount.toLocaleString('en-IN')}</td>
                            <td className="mono-num">{p.participationRatePct}%</td>
                            <td><span className={`badge ${p.ipsStatus === 'COMPLIANT' ? 'badge-success' : 'badge-warning'}`}>{p.ipsStatus === 'COMPLIANT' ? 'Compliant' : 'Needs Review'}</span></td>
                            <td>{p.form5500Status === 'FILED_ON_TIME' ? 'Filed' : 'In Review'}</td>
                            <td className="mono-num">₹{p.perParticipantFee} / ₹{p.benchmarkFee}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}

              {activeModule === 'participant' && retirement.participant && (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '18px' }}>
                  <div className="two-col">
                    <div className="card">
                      <div className="section-header">
                        <h3>Participant Account — {retirement.participant.participantName}</h3>
                        <span className="badge badge-success">Readiness: {retirement.participant.readinessScore}/100</span>
                      </div>
                      <div className="kpi-grid">
                        <div><div className="kpi-label">Pension Balance</div><div className="kpi-value mono-num">{fmtCurrency(retirement.participant.balance)}</div></div>
                        <div><div className="kpi-label">Tax-Free / Pre-Tax</div><div className="kpi-value mono-num">{retirement.participant.rothPct}% / {retirement.participant.traditionalPct}%</div></div>
                        <div><div className="kpi-label">Deferral + Match</div><div className="kpi-value mono-num">{retirement.participant.deferralPct}% + {retirement.participant.employerMatchPct}%</div></div>
                        <div><div className="kpi-label">Vested</div><div className="kpi-value mono-num">{retirement.participant.vestedPct}%</div></div>
                      </div>
                    </div>

                    <div className="card">
                      <div className="section-header"><h3>Retirement Readiness Scenario (Non-Binding)</h3></div>
                      <label htmlFor="deferral-slider" style={{ fontSize: '0.86rem', fontWeight: 600 }}>
                        Boost Contribution by +{extraDeferral}% (Total: {Number(retirement.participant.deferralPct) + extraDeferral}%)
                      </label>
                      <input
                        id="deferral-slider"
                        type="range"
                        min="0"
                        max="10"
                        value={extraDeferral}
                        onChange={(e) => setExtraDeferral(Number(e.target.value))}
                        style={{ width: '100%', margin: '14px 0' }}
                      />
                      <div className="kpi-value mono-num">
                        {fmtCurrency(Number(retirement.participant.projectedMonthlyIncome) + extraDeferral * 290)} / mo
                      </div>
                      <div className="disclosure-banner" style={{ marginTop: '12px' }}>
                        Scenarios never alter books of record; assumes 6.5% annualized return.
                      </div>
                    </div>
                  </div>

                  <div className="card">
                    <div className="section-header">
                      <h3>Personalized Financial Education &amp; Learning Paths</h3>
                      <span className="badge">2 of 3 Completed</span>
                    </div>
                    <div className="kpi-grid">
                      <div>
                        <div className="kpi-label">Path 1 • Completed</div>
                        <strong>Maximizing Your 4.5% Employer Match</strong>
                        <div style={{ fontSize: '0.76rem', color: 'var(--text-secondary)', marginTop: '4px' }}>5-min interactive guide • 100% complete</div>
                      </div>
                      <div>
                        <div className="kpi-label">Path 2 • Completed</div>
                        <strong>Roth vs. Traditional 401(k) Tax Split</strong>
                        <div style={{ fontSize: '0.76rem', color: 'var(--text-secondary)', marginTop: '4px' }}>Video &amp; assessment • 100% complete</div>
                      </div>
                      <div>
                        <div className="kpi-label">Path 3 • Recommended</div>
                        <strong>Catch-Up Contributions &amp; Social Security Timing</strong>
                        <div style={{ fontSize: '0.76rem', color: 'var(--text-secondary)', marginTop: '4px' }}>Webinar • Ready to start</div>
                      </div>
                    </div>
                  </div>
                </div>
              )}

              {activeModule === 'advisor' && advisorData && (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '18px' }}>
                  <div className="two-col">
                    <div className="card">
                      <div className="section-header">
                        <h3>Monte Carlo Simulation (10-Year P10 / P50 / P90)</h3>
                        <a className="btn btn-gold btn-sm" href="/api/v1/reports/export">Export CSV Report</a>
                      </div>
                      <table>
                        <thead><tr><th>Year</th><th>P10 Conservative</th><th>P50 Median</th><th>P90 Upside</th></tr></thead>
                        <tbody>
                          {advisorData.monteCarlo.filter((_, i) => i % 2 === 0).map((m) => (
                            <tr key={m.year}>
                              <td className="mono-num">{m.year}</td>
                              <td className="mono-num">{fmtCurrency(m.p10)}</td>
                              <td className="mono-num"><strong>{fmtCurrency(m.p50)}</strong></td>
                              <td className="mono-num">{fmtCurrency(m.p90)}</td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>

                    <div className="card">
                      <div className="section-header"><h3>Historical Stress Tests & Rebalance Preview</h3></div>
                      {advisorData.stressTests.map((s) => (
                        <div key={s.name} style={{ display: 'flex', justifyContent: 'space-between', padding: '8px 0', borderBottom: '1px solid var(--border-subtle)', fontSize: '0.84rem' }}>
                          <div><strong>{s.name}</strong><br /><small>{s.shockDesc}</small></div>
                          <div className="mono-num" style={{ textAlign: 'right' }}>
                            <span style={{ color: 'var(--status-danger)' }}>{s.impactPct}%</span><br />
                            <small>{fmtCurrency(s.projectedValue)}</small>
                          </div>
                        </div>
                      ))}
                      <div style={{ marginTop: '14px', fontWeight: 700, fontSize: '0.86rem' }}>Tax-Aware Rebalance Trade Preview</div>
                      {advisorData.rebalancePreview.map((r) => (
                        <div key={r.ticker} style={{ fontSize: '0.8rem', padding: '6px 0' }}>
                          <span className="badge">{r.action}</span> <strong>{r.ticker}</strong> {fmtCurrency(r.amount)} — {r.rationale}
                        </div>
                      ))}
                    </div>
                  </div>

                  <div className="card">
                    <div className="section-header"><h3>Advisor Client-360 Tasks</h3></div>
                    <form onSubmit={handleCreateTask} style={{ display: 'flex', gap: '10px', marginBottom: '14px' }}>
                      <input
                        type="text"
                        className="search-input"
                        placeholder="Add advisor task (e.g., Review Q4 Trust Distribution)..."
                        value={newTaskTitle}
                        onChange={(e) => setNewTaskTitle(e.target.value)}
                      />
                      <button type="submit" className="btn btn-gold">Add Task</button>
                    </form>
                    <table>
                      <thead><tr><th>Task</th><th>Client</th><th>Due</th><th>Status</th><th>Action</th></tr></thead>
                      <tbody>
                        {advisorData.tasks.map((t) => (
                          <tr key={t.id}>
                            <td><strong>{t.title}</strong></td>
                            <td>{t.client_name}</td>
                            <td className="mono-num">{t.due_date}</td>
                            <td><span className={`badge ${t.status === 'COMPLETED' ? 'badge-success' : 'badge-warning'}`}>{t.status}</span></td>
                            <td>
                              {t.status === 'OPEN' && (
                                <button className="btn btn-sm" onClick={() => handleCompleteTask(t.id)}>Complete</button>
                              )}
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}

              {activeModule === 'integrations' && (
                <div className="two-col">
                  <div className="card">
                    <div className="section-header">
                      <h3>Integration Adapters (Sandbox / Mock Providers)</h3>
                      <span className="badge">Exception-Safe</span>
                    </div>
                    <table>
                      <thead><tr><th>Provider</th><th>Category</th><th>Mode</th><th>Status</th><th>Simulate</th></tr></thead>
                      <tbody>
                        {integrations.map((i) => (
                          <tr key={i.id}>
                            <td><strong>{i.provider_name}</strong></td>
                            <td>{i.category}</td>
                            <td><span className="badge">{i.adapter_mode}</span></td>
                            <td><span className={`badge ${i.status === 'CONNECTED' ? 'badge-success' : 'badge-danger'}`}>{i.status}</span></td>
                            <td><button className="btn btn-sm" onClick={() => handleToggleIntegration(i.id)}>Toggle Outage</button></td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>

                  <div className="card">
                    <div className="section-header"><h3>CSV Transaction Import & Duplicate Guard</h3></div>
                    <textarea
                      rows={5}
                      className="search-input mono-num"
                      value={csvText}
                      onChange={(e) => setCsvText(e.target.value)}
                      style={{ fontSize: '0.78rem', marginBottom: '10px' }}
                    />
                    <button className="btn btn-gold" onClick={handleImportCsv}>Validate & Import CSV</button>
                    {importResult && (
                      <div className="disclosure-banner" style={{ marginTop: '12px' }}>
                        <strong>Batch {importResult.batchId}:</strong> Imported {importResult.importedCount} • Duplicates Skipped: {importResult.duplicateSkippedCount} • Errors: {importResult.errors.length}
                      </div>
                    )}
                    <div style={{ marginTop: '12px', fontSize: '0.8rem', fontWeight: 700 }}>Recent Imported Transactions ({transactions.length})</div>
                  </div>
                </div>
              )}

              {activeModule === 'admin' && (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '18px' }}>
                  <div className="two-col">
                    <div className="card">
                      <div className="section-header"><h3>Approval Workflows</h3></div>
                      <table>
                        <thead><tr><th>Item</th><th>Impact</th><th>Status</th><th>Action</th></tr></thead>
                        <tbody>
                          {governance.approvals.map((a) => (
                            <tr key={a.id}>
                              <td><strong>{a.title}</strong><br /><small>{a.requestedBy}</small></td>
                              <td>{a.impactSummary}</td>
                              <td><span className={`badge ${a.status === 'APPROVED' ? 'badge-success' : 'badge-warning'}`}>{a.status}</span></td>
                              <td>
                                {a.status === 'PENDING' && (
                                  <button className="btn btn-gold btn-sm" onClick={() => handleApprovalDecision(a.id, 'APPROVED')}>Approve</button>
                                )}
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>

                    {adminData && (
                      <div className="card">
                        <div className="section-header"><h3>Enterprise Admin & Feature Flags</h3></div>
                        {adminData.featureFlags.map((f) => (
                          <div key={f.flag_key} style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', padding: '8px 0', borderBottom: '1px solid var(--border-subtle)' }}>
                            <div>
                              <strong className="mono-num">{f.flag_key}</strong>
                              <div style={{ fontSize: '0.75rem', color: 'var(--text-secondary)' }}>{f.description}</div>
                            </div>
                            <button className={`btn btn-sm ${f.enabled ? 'btn-gold' : ''}`} onClick={() => handleToggleFlag(f.flag_key)}>
                              {f.enabled ? 'Enabled' : 'Disabled'}
                            </button>
                          </div>
                        ))}
                      </div>
                    )}
                  </div>

                  <div className="card">
                    <div className="section-header"><h3>Immutable Audit Trail</h3></div>
                    <table>
                      <thead><tr><th>Actor</th><th>Action</th><th>Details</th><th>Time</th></tr></thead>
                      <tbody>
                        {governance.auditEvents.map((ev) => (
                          <tr key={ev.id}>
                            <td><strong>{ev.actor}</strong><br /><small>{ev.actorRole}</small></td>
                            <td className="mono-num">{ev.actionType}</td>
                            <td>{ev.details}</td>
                            <td className="mono-num" style={{ fontSize: '0.76rem' }}>{ev.eventTime}</td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              )}
            </>
          )}
        </div>
        )}
      </main>

      <FloatingAiCopilot roleView={roleView} onDatabaseMutated={loadAllData} />
    </div>
  );
}
