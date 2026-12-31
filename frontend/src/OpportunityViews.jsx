import { useEffect, useState } from 'react'

const normalize = value => value.toLowerCase().replace(/\brrb\b/g, 'railway')
  .replace(/\bgroup\s*(?:1|i)\b/g, 'group i').trim()

export function RouteCard({ route, match }) {
  return <article className="sb-card opportunity-card">
    <div className="tags"><span className="tag">{route.category}</span><span className="tag">{route.branch}</span></div>
    <h3>{route.title}</h3><p>{route.description}</p>
    <div className="tags">{route.skills.map(skill => <span className="tag" key={skill}>{skill}</span>)}</div>
    {match && <><p className="muted">{match.matchPercentage === null ? 'Create a profile for a skill match.' : `${match.matchPercentage}% skill match`}</p>
      {match.matchPercentage !== null && <details><summary>Skill gap breakdown</summary>
        <p>Matched: {match.matchedSkills.join(', ') || 'None yet'}</p>
        <p>To develop: {match.missingSkills.join(', ') || 'All listed skills matched'}</p>
      </details>}</>}
    <a className="portal-link" href={route.url} target="_blank" rel="noreferrer">Visit {route.source} ↗</a>
  </article>
}

export function OpportunityExplorer({ api }) {
  const [routes, setRoutes] = useState(null)
  const [error, setError] = useState('')
  const [category, setCategory] = useState('All')
  const [branch, setBranch] = useState('All')
  const [search, setSearch] = useState('')
  const [retry, setRetry] = useState(0)
  useEffect(() => {
    let active = true
    api('/platform/opportunities').then(data => { if (active) setRoutes(data) })
      .catch(err => { if (active) setError(err.message) })
    return () => { active = false }
  }, [api, retry])
  const branches = [...new Set((routes || []).filter(r => category === 'All' || r.category === category).map(r => r.branch))]
  const filtered = (routes || []).filter(r => (category === 'All' || r.category === category) &&
    (branch === 'All' || r.branch === branch) && normalize([r.title,r.branch,r.category,r.description,r.source,...r.skills].join(' ')).includes(normalize(search)))
  return <>
    <section className="inset sb-form">
      <h2>Engineering and government pathways</h2>
      <p className="muted">These are career and exam routes. Visit the linked portal to check current vacancies, dates and eligibility.</p>
      <div className="form-grid">
        <label>Category<select value={category} onChange={e => { setCategory(e.target.value); setBranch('All') }}>
          {['All','Core engineering','Government'].map(c => <option key={c}>{c}</option>)}
        </select></label>
        <label>Branch or area<select value={branch} onChange={e => setBranch(e.target.value)}>
          <option>All</option>{branches.map(b => <option key={b}>{b}</option>)}
        </select></label>
      </div>
      <label>Search pathways<input value={search} onChange={e => setSearch(e.target.value)} placeholder="e.g. ECE, RRB, Group I, PLC" /></label>
    </section>
    {error && <div className="inset"><p className="sb-error" role="alert">{error}</p><button onClick={() => { setError(''); setRetry(v => v+1) }}>Retry</button></div>}
    {!routes && !error && <p className="muted">Loading pathways…</p>}
    {routes && <><p className="muted" role="status">{filtered.length} pathways found</p>
      <div className="card-grid">{filtered.map(r => <RouteCard route={r} key={r.id} />)}</div></>}
  </>
}

export function GuidanceAssistant({ api }) {
  const [question, setQuestion] = useState('')
  const [messages, setMessages] = useState([])
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  async function ask(e) {
    e.preventDefault()
    const message = question.trim()
    if (!message || busy) return
    setBusy(true); setError('')
    try {
      const reply = await api('/platform/assistant', { method: 'POST', body: JSON.stringify({ message }) })
      setMessages(old => [...old, { message, reply }].slice(-20)); setQuestion('')
    } catch (err) { setError(err.message) } finally { setBusy(false) }
  }
  return <section className="inset sb-form assistant-panel">
    <h2>SkillBridge AI assistant</h2>
    <p className="muted">Local catalogue search uses your saved skills for relevant suggestions. It provides retrieval-based guidance and does not send your data to an external AI provider.</p>
    <div className="filters">{['Suggest ECE roles','Explain RRB options','Find Group I routes','How do I improve my resume?'].map(q =>
      <button className="outline" key={q} disabled={busy} onClick={() => setQuestion(q)}>{q}</button>)}</div>
    <div className="assistant-history" aria-live="polite">{messages.map(({ message, reply }, i) => <div className="assistant-turn" key={i}>
      <p><strong>You</strong> · {message}</p><p><strong>SkillBridge</strong> · {reply.answer}</p>
      {reply.suggestions.length > 0 && <div className="card-grid">{reply.suggestions.map(r => <RouteCard route={r} key={r.id} />)}</div>}
    </div>)}</div>
    <form className="sb-form" onSubmit={ask}>
      <label>Your question<textarea value={question} onChange={e => setQuestion(e.target.value)} maxLength={1000} required placeholder="Ask about a branch, exam or skill gap" /></label>
      {error && <p className="sb-error" role="alert">{error}</p>}
      <div className="filters"><button disabled={busy || !question.trim()}>{busy ? 'Searching…' : 'Ask assistant'}</button>
        {messages.length > 0 && <button type="button" className="outline" disabled={busy} onClick={() => setMessages([])}>Clear conversation</button>}</div>
    </form>
  </section>
}
