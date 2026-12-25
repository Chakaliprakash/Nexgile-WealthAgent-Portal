import React, { useEffect, useState } from 'react';

const STORAGE_KEY = 'nexgile_asia_ai_chat';
const AI_THEMES = ['#1A73E8', '#1E8E3E', '#D93025', '#7C3AED', '#0F766E', '#E37400'];

const INITIAL_MSG = {
  sender: 'Asia',
  text: "Hello, I'm Asia! Ask me anything about your portfolio, tax savings, or ask for a pie chart.",
  mutated: false,
  chartData: null
};

const DEFAULT_SUGGESTIONS = [
  'Show pie chart',
  'Summarize my net worth',
  'Review my tax savings',
  'Check my 401(k) plan'
];

function renderFormattedText(text) {
  if (!text) return null;
  const lines = text.split('\n').filter((l) => l.trim() !== '---' && l.trim() !== '***');
  return lines.map((line, i) => {
    const trimmed = line.trim();
    if (!trimmed) return <div key={i} style={{ height: '4px' }} />;

    const isHeading = trimmed.startsWith('###') || trimmed.startsWith('##');
    const isBullet = trimmed.startsWith('* ') || trimmed.startsWith('- ') || trimmed.startsWith('• ');
    const clean = trimmed.replace(/^#{1,4}\s*/, '').replace(/^[\*\-•]\s+/, '');

    const parts = clean.split(/(\*\*[^*]+\*\*)/g).map((part, idx) => {
      if (part.startsWith('**') && part.endsWith('**')) {
        return <strong key={idx}>{part.slice(2, -2)}</strong>;
      }
      return part;
    });

    if (isHeading) {
      return <div key={i} style={{ fontWeight: 700, fontSize: '0.84rem', marginTop: '4px' }}>{parts}</div>;
    }
    if (isBullet) {
      return (
        <div key={i} style={{ display: 'flex', gap: '6px', paddingLeft: '2px', marginTop: '2px' }}>
          <span>•</span>
          <span>{parts}</span>
        </div>
      );
    }
    return <div key={i} style={{ marginTop: '2px' }}>{parts}</div>;
  });
}

function InlinePieChart({ data }) {
  if (!Array.isArray(data) || data.length === 0) return null;
  const total = data.reduce((sum, item) => sum + Number(item.value || 0), 0) || 1;
  const r = 38;
  const circ = 2 * Math.PI * r;
  let offset = 0;

  return (
    <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginTop: '8px', flexWrap: 'wrap' }}>
      <svg width="96" height="96" viewBox="0 0 96 96" style={{ flexShrink: 0 }}>
        <circle cx="48" cy="48" r={r} fill="none" stroke="var(--bg-muted)" strokeWidth="14" />
        {data.map((item, idx) => {
          const frac = Number(item.value || 0) / total;
          const dash = frac * circ;
          const node = (
            <circle
              key={idx}
              cx="48"
              cy="48"
              r={r}
              fill="none"
              stroke={item.color || AI_THEMES[idx % AI_THEMES.length]}
              strokeWidth="14"
              strokeDasharray={`${dash} ${circ - dash}`}
              strokeDashoffset={-offset}
              transform="rotate(-90 48 48)"
            />
          );
          offset += dash;
          return node;
        })}
      </svg>
      <div style={{ display: 'flex', flexDirection: 'column', gap: '4px', fontSize: '0.73rem' }}>
        {data.map((item, idx) => {
          const pct = Math.round((Number(item.value || 0) / total) * 100);
          return (
            <div key={idx} style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
              <span style={{ width: '8px', height: '8px', borderRadius: '50%', background: item.color || AI_THEMES[idx % AI_THEMES.length] }} />
              <span><strong>{item.label}</strong> {pct}%</span>
            </div>
          );
        })}
      </div>
    </div>
  );
}

export default function FloatingAiCopilot({ roleView, onDatabaseMutated }) {
  const [open, setOpen] = useState(false);
  const [input, setInput] = useState('');
  const [busy, setBusy] = useState(false);
  const [themeIdx, setThemeIdx] = useState(0);
  const [suggestions, setSuggestions] = useState(DEFAULT_SUGGESTIONS);
  const [messages, setMessages] = useState(() => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) {
        const parsed = JSON.parse(saved);
        if (Array.isArray(parsed) && parsed.length > 0) return parsed;
      }
    } catch {
      // ignore storage errors
    }
    return [INITIAL_MSG];
  });

  const accentColor = AI_THEMES[themeIdx % AI_THEMES.length];

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(messages.slice(-30)));
    } catch {
      // ignore storage errors
    }
  }, [messages]);

  const computeFollowUpSuggestions = (promptText) => {
    const q = promptText.toLowerCase();
    if (q.includes('pie') || q.includes('chart')) {
      return ['Summarize my net worth', 'Review my tax savings', 'Show my holdings'];
    }
    if (q.includes('tax')) {
      return ['Approve TAX-01', 'Show pie chart', 'Summarize my net worth'];
    }
    return DEFAULT_SUGGESTIONS;
  };

  const sendCommand = async (promptText) => {
    const clean = (promptText || input).trim();
    if (!clean || busy) return;

    const historyText = messages
      .slice(-8)
      .map((m) => `${m.sender}: ${m.text}`)
      .join('\n');

    setMessages((prev) => [...prev, { sender: 'You', text: clean }]);
    if (!promptText) setInput('');
    setBusy(true);

    try {
      const res = await fetch('/api/v1/ai/command', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          prompt: clean,
          history: historyText,
          agent: 'Asia',
          roleView
        })
      });
      if (!res.ok) throw new Error('Service unavailable');
      const data = await res.json();
      setMessages((prev) => [
        ...prev,
        {
          sender: 'Asia',
          text: data.reply,
          mutated: data.databaseMutated,
          chartData: data.chartData || null
        }
      ]);
      setSuggestions(computeFollowUpSuggestions(clean));
      if (data.databaseMutated || data.updatedAgents) {
        onDatabaseMutated();
      }
    } catch {
      setMessages((prev) => [
        ...prev,
        { sender: 'Asia', text: 'I could not connect right now. Please try again.', mutated: false, chartData: null }
      ]);
    } finally {
      setBusy(false);
    }
  };

  const resetChat = () => {
    setThemeIdx((prev) => (prev + 1) % AI_THEMES.length);
    setMessages([INITIAL_MSG]);
    setSuggestions(DEFAULT_SUGGESTIONS);
    localStorage.removeItem(STORAGE_KEY);
  };

  return (
    <div className="floating-ai-root">
      {open && (
        <div className="floating-ai-drawer">
          <div className="floating-ai-header">
            <div style={{ display: 'flex', alignItems: 'center', gap: '9px' }}>
              <div className="ai-spark-badge" style={{ background: accentColor }}>✦</div>
              <div>
                <div className="floating-ai-title">Asia</div>
                <div className="floating-ai-sub">● Online</div>
              </div>
            </div>
            <div style={{ display: 'flex', gap: '6px' }}>
              <button className="icon-btn" title="New Chat (Changes Color)" onClick={resetChat}>+</button>
              <button className="icon-btn" title="Close" onClick={() => setOpen(false)}>×</button>
            </div>
          </div>

          <div className="floating-ai-messages">
            {messages.map((msg, idx) => (
              <div
                key={idx}
                className={`ai-bubble ${msg.sender === 'You' ? 'user' : 'bot'}`}
                style={msg.sender === 'You' ? { background: accentColor, color: '#FFFFFF' } : undefined}
              >
                {msg.mutated && (
                  <div style={{ marginBottom: '4px' }}>
                    <span className="badge badge-success">Updated</span>
                  </div>
                )}
                <div className="ai-bubble-text">
                  {msg.sender === 'You' ? msg.text : renderFormattedText(msg.text)}
                </div>
                {msg.chartData && <InlinePieChart data={msg.chartData} />}
              </div>
            ))}
            {busy && (
              <div className="ai-bubble bot" style={{ color: 'var(--text-secondary)', fontStyle: 'italic' }}>
                Asia is thinking...
              </div>
            )}
          </div>

          <div className="quick-chip-row">
            {suggestions.map((qa) => (
              <button key={qa} className="quick-chip" onClick={() => sendCommand(qa)}>
                {qa}
              </button>
            ))}
          </div>

          <form
            className="floating-ai-form"
            onSubmit={(e) => {
              e.preventDefault();
              sendCommand();
            }}
          >
            <input
              type="text"
              className="search-input"
              value={input}
              onChange={(e) => setInput(e.target.value)}
              placeholder="Ask Asia anything..."
            />
            <button type="submit" className="ai-send-btn" style={{ background: accentColor }} disabled={busy}>
              {busy ? '…' : '➤'}
            </button>
          </form>
          <div className="ai-footer-note">Asia • Click + for a new chat &amp; color theme</div>
        </div>
      )}

      <button
        className="floating-ai-circle-fab"
        style={{ background: accentColor }}
        onClick={() => setOpen(!open)}
        title="Ask Asia"
      >
        ✦
      </button>
    </div>
  );
}
