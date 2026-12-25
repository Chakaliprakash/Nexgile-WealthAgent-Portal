import React, { useState } from 'react';

const ROLES = [
  'Individual Client / Household Owner',
  'Family Member',
  'Beneficiary (Restricted)',
  'Financial / Senior Advisor',
  'Retirement Plan Sponsor / Trustee',
  'Retirement Participant',
  'Compliance / Operations Admin'
];

const SHOWCASE_CARDS = [
  {
    tag: 'PRIVATE WEALTH',
    title: 'All accounts. One clear view.',
    desc: 'Taxable, trust, retirement, and banking balances unified in real time.',
    img: 'https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?auto=format&fit=crop&w=900&q=80'
  },
  {
    tag: 'TAX ALPHA',
    title: 'Automated tax-loss harvesting.',
    desc: 'Daily wash-sale monitoring and replacement security suggestions.',
    img: 'https://images.unsplash.com/photo-1554224155-6726b3ff858f?auto=format&fit=crop&w=900&q=80'
  },
  {
    tag: 'INSTITUTIONAL 401(K)',
    title: 'ERISA 3(38) & Form 5500.',
    desc: 'Plan health, IPS compliance, and participant readiness in one place.',
    img: 'https://images.unsplash.com/photo-1460925895917-afdab827c52f?auto=format&fit=crop&w=900&q=80'
  },
  {
    tag: 'ADVISORY & ANALYTICS',
    title: 'Monte Carlo & stress testing.',
    desc: 'Probabilistic forecasting, rebalancing previews, and client-360 workflows.',
    img: 'https://images.unsplash.com/photo-1551288049-bebda4e38f71?auto=format&fit=crop&w=900&q=80'
  }
];

export default function LoginOverviewPage({ onAuthenticated }) {
  const [mode, setMode] = useState('login');
  const [email, setEmail] = useState('prakash@nexgile.ai');
  const [password, setPassword] = useState('Prakash123.');
  const [fullName, setFullName] = useState('');
  const [roleName, setRoleName] = useState(ROLES[1]);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      const endpoint = mode === 'login' ? '/api/v1/auth/login' : '/api/v1/auth/register';
      const payload = mode === 'login' ? { email, password } : { email, fullName, password, roleName };
      const res = await fetch(endpoint, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      const rawText = await res.text();
      let data = {};
      try { data = rawText ? JSON.parse(rawText) : {}; } catch { data = { error: rawText }; }
      if (!res.ok) {
        setError(data.error || `Unable to sign in (HTTP ${res.status})`);
      } else {
        onAuthenticated(data);
      }
    } catch {
      setError('Unable to reach server. Please try again.');
    } finally {
      setBusy(false);
    }
  };

  const handleGoogleSignIn = async () => {
    setError('');
    setBusy(true);
    try {
      const res = await fetch('/api/v1/auth/google', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          idToken: 'demo-google-token',
          email: 'prakash.google@nexgile.ai',
          fullName: 'Prakash Chakali',
          roleName
        })
      });
      const rawText = await res.text();
      let data = {};
      try { data = rawText ? JSON.parse(rawText) : {}; } catch { data = { error: rawText }; }
      if (!res.ok) {
        setError(data.error || `Google Sign-In failed (HTTP ${res.status})`);
      } else {
        onAuthenticated(data);
      }
    } catch {
      setError('Unable to reach server. Please try again.');
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="landing-page">
      <header className="apple-navbar">
        <div className="apple-navbar-inner">
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            <img src="/logo.png" alt="Nexgile WealthAgent" className="brand-logo-img" />
            <span style={{ fontWeight: 600, fontSize: '0.94rem' }}>Nexgile WealthAgent</span>
          </div>
          <nav className="top-nav-links">
            <a className="top-nav-link active" href="#overview">Overview</a>
            <a className="top-nav-link" href="#solutions">Solutions</a>
            <a className="top-nav-link" href="#retirement">Retirement</a>
            <a
              className="top-nav-link"
              href="https://nexgile.com"
              target="_blank"
              rel="noopener noreferrer"
            >
              Nexgile.com ↗
            </a>
            <a className="btn btn-gold" style={{ padding: '5px 14px', fontSize: '0.76rem', textDecoration: 'none' }} href="#auth">
              Sign In
            </a>
          </nav>
        </div>
      </header>

      <div className="apple-promo-ribbon">
        Fiduciary wealth management, automated tax-loss harvesting, and institutional 401(k) oversight — unified in one private portal.
      </div>

      {/* Section 1: Full-Width Photo Hero */}
      <section id="overview" className="landing-hero-banner">
        <div className="landing-hero-content">
          <h1 className="landing-hero-headline">
            WealthAgent. <span>Clarity for every generation.</span>
          </h1>
          <p className="landing-hero-lead">
            A unified private wealth and institutional retirement platform built for families, financial advisors, and plan fiduciaries.
          </p>
          <div style={{ display: 'flex', gap: '12px', justifyContent: 'center', flexWrap: 'wrap' }}>
            <a href="#auth" className="btn btn-gold" style={{ padding: '11px 24px', fontSize: '0.9rem', textDecoration: 'none' }}>
              Sign In to Portal
            </a>
            <a href="#solutions" className="btn" style={{ padding: '11px 24px', fontSize: '0.9rem', textDecoration: 'none' }}>
              Explore Capabilities ↓
            </a>
          </div>
        </div>
      </section>

      {/* Section 2: Apple Store Horizontal Scrollable Shelf */}
      <section id="solutions" className="landing-section">
        <div className="landing-container">
          <h2 className="apple-section-title">
            The ecosystem. <span>Everything your wealth needs, connected.</span>
          </h2>
          <div className="horizontal-shelf">
            {SHOWCASE_CARDS.map((c) => (
              <div key={c.tag} className="shelf-card">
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

      {/* Section 3: Editorial Feature Band */}
      <section id="retirement" className="landing-feature-band">
        <div className="landing-container feature-split">
          <div>
            <div className="showcase-tag">FIDUCIARY &amp; ADVISORY</div>
            <h2 className="apple-section-title">
              Institutional precision. <span>Personal simplicity.</span>
            </h2>
            <p style={{ color: 'var(--text-secondary)', lineHeight: 1.65, fontSize: '0.98rem' }}>
              Monitor ERISA 3(38) investment lineups, Form 5500 filings, and participant retirement readiness alongside private household trusts, tax-loss harvesting, and Wealth AI guidance.
            </p>
          </div>
          <img
            src="https://images.unsplash.com/photo-1554224155-6726b3ff858f?auto=format&fit=crop&w=1200&q=80"
            alt="Financial Advisory Planning"
            className="feature-band-img"
          />
        </div>
      </section>

      {/* Section 4: Dedicated Sign In / Sign Up Section */}
      <section id="auth" className="landing-section">
        <div className="landing-container" style={{ maxWidth: '460px' }}>
          <div className="card auth-card">
            <div style={{ textAlign: 'center', marginBottom: '18px' }}>
              <img src="/logo.png" alt="Nexgile WealthAgent" className="brand-logo-img" style={{ width: '44px', height: '44px', marginBottom: '10px' }} />
              <h2 style={{ fontSize: '1.35rem', marginBottom: '4px' }}>
                {mode === 'login' ? 'Sign in to Nexgile WealthAgent' : 'Create your account'}
              </h2>
              <p style={{ fontSize: '0.82rem', color: 'var(--text-secondary)' }}>
                Access your personalized wealth and retirement workspace.
              </p>
            </div>

            <div style={{ display: 'flex', gap: '8px', marginBottom: '16px' }}>
              <button
                className={`btn ${mode === 'login' ? 'btn-gold' : ''}`}
                style={{ flex: 1 }}
                onClick={() => { setMode('login'); setError(''); }}
              >
                Sign In
              </button>
              <button
                className={`btn ${mode === 'register' ? 'btn-gold' : ''}`}
                style={{ flex: 1 }}
                onClick={() => { setMode('register'); setError(''); }}
              >
                Sign Up
              </button>
            </div>

            <button type="button" className="btn google-btn" onClick={handleGoogleSignIn} disabled={busy}>
              <span style={{ fontWeight: 700, color: '#4285F4' }}>G</span>
              <span>Continue with Google</span>
            </button>

            <div className="auth-divider"><span>or continue with email</span></div>

            <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              {mode === 'register' && (
                <>
                  <input
                    type="text"
                    className="search-input"
                    placeholder="Full Name"
                    value={fullName}
                    onChange={(e) => setFullName(e.target.value)}
                    required
                  />
                  <select className="search-input" value={roleName} onChange={(e) => setRoleName(e.target.value)}>
                    {ROLES.map((r) => <option key={r} value={r}>{r}</option>)}
                  </select>
                </>
              )}

              <input
                type="email"
                className="search-input"
                placeholder="Email Address"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
              <input
                type="password"
                className="search-input"
                placeholder="Password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />

              {error && (
                <div style={{ fontSize: '0.8rem', color: 'var(--status-danger)', fontWeight: 600 }}>
                  {error}
                </div>
              )}

              <button type="submit" className="btn btn-gold" style={{ padding: '11px' }} disabled={busy}>
                {busy ? 'Please wait...' : mode === 'login' ? 'Sign In' : 'Create Account'}
              </button>
            </form>
          </div>
        </div>
      </section>

      <footer className="landing-footer">
        Nexgile WealthAgent • Private Wealth &amp; Institutional Retirement Platform • <a href="https://nexgile.com" target="_blank" rel="noopener noreferrer">Nexgile.com ↗</a>
      </footer>
    </div>
  );
}
