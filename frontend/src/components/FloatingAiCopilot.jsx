import React, { useEffect, useState } from 'react';

const STORAGE_KEY = 'nexgile_wealth_ai_chat';

const INITIAL_MSG = {
  sender: 'Wealth AI',
  text: 'Hello! I am Wealth AI. I remember our conversation and can answer questions about your net worth, tax savings, 401(k) plans, or update your records anytime.',
  mutated: false
};

const DEFAULT_SUGGESTIONS = [
  'Summarize my net worth',
  'Review my tax savings',
  'Check my 401(k) plan',
  'Show my goals'
];

export default function FloatingAiCopilot({ roleView, onDatabaseMutated }) {
  const [open, setOpen] = useState(false);
  const [input, setInput] = useState('');
  const [busy, setBusy] = useState(false);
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

  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(messages.slice(-30)));
    } catch {
      // ignore storage errors
    }
  }, [messages]);

  const computeFollowUpSuggestions = (promptText) => {
    const q = promptText.toLowerCase();
    if (q.includes('tax')) {
      return ['Approve TAX-01', 'Show my accounts', 'Summarize my net worth'];
    }
    if (q.includes('401') || q.includes('plan')) {
      return ['Check participant readiness', 'Show audit trail', 'Summarize my net worth'];
    }
    if (q.includes('net worth') || q.includes('account')) {
      return ['Show my holdings', 'Review my tax savings', 'Show my goals'];
    }
    return DEFAULT_SUGGESTIONS;
  };

  const sendCommand = async (promptText) => {
    const clean = (promptText || input).trim();
    if (!clean || busy) return;

    const historyText = messages
      .slice(-6)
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
          agent: 'Wealth AI',
          roleView
        })
      });
      if (!res.ok) throw new Error('Service unavailable');
      const data = await res.json();
      setMessages((prev) => [
        ...prev,
        {
          sender: 'Wealth AI',
          text: data.reply,
          mutated: data.databaseMutated
        }
      ]);
      setSuggestions(computeFollowUpSuggestions(clean));
      if (data.databaseMutated || data.updatedAgents) {
        onDatabaseMutated();
      }
    } catch {
      setMessages((prev) => [
        ...prev,
        { sender: 'Wealth AI', text: 'I am having trouble connecting right now. Please try again in a moment.', mutated: false }
      ]);
    } finally {
      setBusy(false);
    }
  };

  const resetChat = () => {
    setMessages([INITIAL_MSG]);
    setSuggestions(DEFAULT_SUGGESTIONS);
    localStorage.removeItem(STORAGE_KEY);
  };

  return (
    <div className="floating-ai-root">
      {open && (
        <div className="floating-ai-drawer">
          <div className="floating-ai-header">
            <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
              <div className="ai-spark-badge">✦</div>
              <div>
                <div className="floating-ai-title">Wealth AI</div>
                <div className="floating-ai-sub">● Online • Remembers Chat</div>
              </div>
            </div>
            <div style={{ display: 'flex', gap: '6px' }}>
              <button className="icon-btn" title="New Conversation" onClick={resetChat}>+</button>
              <button className="icon-btn" title="Close" onClick={() => setOpen(false)}>×</button>
            </div>
          </div>

          <div className="floating-ai-messages">
            {messages.map((msg, idx) => (
              <div key={idx} className={`ai-bubble ${msg.sender === 'You' ? 'user' : 'bot'}`}>
                {msg.mutated && (
                  <div style={{ marginBottom: '4px' }}>
                    <span className="badge badge-success">Updated</span>
                  </div>
                )}
                <div className="ai-bubble-text">{msg.text}</div>
              </div>
            ))}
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
              placeholder="Ask Wealth AI anything..."
            />
            <button type="submit" className="ai-send-btn" disabled={busy}>
              {busy ? '…' : '➤'}
            </button>
          </form>
          <div className="ai-footer-note">Suggested next questions appear above. AI responses are advisory.</div>
        </div>
      )}

      <button className="floating-ai-circle-fab" onClick={() => setOpen(!open)} title="Wealth AI">
        ✦
      </button>
    </div>
  );
}
