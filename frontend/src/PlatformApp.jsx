import { useEffect, useState } from 'react'
import { trainingCourses } from './courses'
import { OpportunityExplorer, GuidanceAssistant, RouteCard } from './OpportunityViews'
import { StudentDocuments } from './StudentDocuments'
import './PlatformApp.css'

const BASE = import.meta.env.VITE_API_URL || (import.meta.env.PROD ? '/api' : 'http://localhost:8080/api')
async function api(path, options = {}) {
  const token = sessionStorage.getItem('skillbridge-token')
  const response = await fetch(BASE + path, {
    ...options,
    headers: { ...(options.body instanceof FormData ? {} : { 'Content-Type': 'application/json' }), ...(token ? { Authorization: 'Bearer ' + token } : {}), ...options.headers },
  })
  const body = await response.text()
  let data
  try { data = body ? JSON.parse(body) : null } catch { data = null }
  if (!response.ok) {
    if (response.status === 401 && !path.startsWith('/auth/login')) window.dispatchEvent(new Event('session-expired'))
    throw new Error(data?.detail || data?.message || (response.status === 403 ? 'Access denied.' : 'Request failed. Check the server and your entries.'))
  }
  return data
}
async function documentImage(id) {
  const token = sessionStorage.getItem('skillbridge-token')
  const response = await fetch(BASE + '/platform/documents/' + id + '/image', {
    headers: { Authorization: 'Bearer ' + token }, cache: 'no-store',
  })
  if (response.status === 401) window.dispatchEvent(new Event('session-expired'))
  if (!response.ok) throw new Error('Unable to load the document image.')
  return response.blob()
}

function Resume() {
  const r = useResource('/platform/resume')
  if (!r.data) return <ResourceState resource={r} />
  return <ResumeEditor initial={r.data} />
}
function ResumeEditor({ initial }) {
  const [form, setForm] = useState({ summary: initial.summary || '', experience: initial.experience || '', projects: initial.projects || '' })
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  async function save(e) {
    e.preventDefault()
    try { await send('/platform/resume', 'PUT', form); setMessage('Resume saved.'); setError('') }
    catch (err) { setError(err.message) }
  }
  const p = initial.profile
  return <div className="resume-print">
    <form className="sb-form resume-actions inset" onSubmit={save}>
      <p className="muted">Your resume includes your saved profile and these additional details.</p>
      {[['summary','Professional summary'],['experience','Work experience'],['projects','Projects']].map(([key,label]) =>
        <label key={key}>{label}<textarea maxLength={key === 'summary' ? 4000 : 8000} value={form[key]} onChange={e => setForm({ ...form, [key]: e.target.value })} /></label>)}
      <button>Save resume</button>{message && <p className="sb-success">{message}</p>}{error && <p className="sb-error">{error}</p>}
      <button type="button" onClick={() => window.print()}>Print / save as PDF</button>
    </form>
    <article className="resume-sheet">
      <h2>{p?.fullName || 'Complete your profile first'}</h2>
      {p && <p>{p.email} · {p.location}</p>}
      {[['Summary',form.summary],['Experience',form.experience],['Projects',form.projects],['Education',p?.education],['Skills',p?.skills?.join(' • ')]].map(([label,value]) =>
        value && <section key={label}><h3>{label}</h3><p>{value}</p></section>)}
    </article>
  </div>
}
function Training() {
  const r = useResource('/platform/recommendations')
  const [search, setSearch] = useState('')
  const [category, setCategory] = useState('All')
  const missing = new Set((r.data || []).slice(0, 3).flatMap(j => j.missingSkills).map(s => s.toLowerCase()))
  const categories = ['All', ...new Set(trainingCourses.map(c => c.category))]
  const courses = trainingCourses.filter(c => (category === 'All' || c.category === category) &&
    [c.title,c.provider,...c.skills].join(' ').toLowerCase().includes(search.toLowerCase()))
    .map(c => ({ ...c, relevant: c.skills.filter(s => missing.has(s.toLowerCase())) }))
    .sort((a,b) => b.relevant.length - a.relevant.length)
  return <>
    <p className="muted">Courses are ranked using missing skills from your top job matches.</p>
    <label className="search-label">Search courses<input value={search} onChange={e => setSearch(e.target.value)} /></label>
    <div className="filters">{categories.map(c => <button className={category === c ? '' : 'outline'} key={c} onClick={() => setCategory(c)}>{c}</button>)}</div>
    <div className="card-grid">{courses.map(c => <article className="sb-card" key={c.id}>
      <div className="card-top"><span className="tag">{c.category}</span>{c.relevant.length > 0 && <span className="tag">Recommended</span>}</div>
      <h3>{c.title}</h3><p className="muted">{c.provider} · {c.duration} · {c.cost}</p><p>{c.description}</p>
      <div className="tags">{c.skills.map(s => <span className="tag" key={s}>{s}</span>)}</div>
      <a className="link-button" href={c.url} target="_blank" rel="noreferrer">Visit provider ↗</a>
    </article>)}</div>
    <p className="muted">Some links open a provider catalogue. Check availability and fees with the provider.</p>
  </>
}
function Assessments() {
  const r = useResource('/platform/assessments')
  const history = useResource('/platform/assessment-results')
  const [selected, setSelected] = useState('')
  const [answers, setAnswers] = useState({})
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const quiz = r.data?.find(q => q.skill === selected)
  async function submit(e) {
    e.preventDefault()
    try {
      const result = await send('/platform/assessments', 'POST', { skill: selected, answers: quiz.questions.map((_,i) => Number(answers[i])) })
      setMessage('Score: ' + result.score + ' / ' + result.total); setSelected(''); setAnswers({}); history.reload(); setError('')
    } catch (err) { setError(err.message) }
  }
  return <>
    {r.data === null ? <ResourceState resource={r} /> : <label className="search-label">Choose a skill
      <select value={selected} onChange={e => { setSelected(e.target.value); setAnswers({}); setMessage('') }}>
        <option value="">Select assessment</option>{r.data.map(q => <option key={q.skill}>{q.skill}</option>)}
      </select></label>}
    {quiz && <form className="sb-form inset" onSubmit={submit}>
      {quiz.questions.map((q,i) => <fieldset key={i}><legend>{i+1}. {q.text}</legend>
        {q.options.map((o,j) => <label className="radio-label" key={o}><input type="radio" name={'q'+i} required checked={answers[i] === j} onChange={() => setAnswers({ ...answers, [i]: j })} />{o}</label>)}
      </fieldset>)}<button>Submit assessment</button>
    </form>}
    {message && <p className="sb-success">{message}</p>}{error && <p className="sb-error">{error}</p>}
    <h3>Assessment history</h3>
    {history.data?.length ? history.data.map(x => <p key={x.id}>{x.skill} · {x.score}/{x.total} · {new Date(x.createdAt).toLocaleDateString()}</p>) : <p className="muted">No completed assessments yet.</p>}
  </>
}
function Notices() {
  const r = useResource('/platform/notices')
  const [error, setError] = useState('')
  async function read(id) {
    try { await send('/platform/notices/' + id, 'PUT'); r.reload() } catch (err) { setError(err.message) }
  }
  if (!r.data) return <ResourceState resource={r} />
  return <>{error && <p className="sb-error">{error}</p>}{!r.data.length && <p className="muted">You're all caught up.</p>}
    <div className="notice-list">{r.data.map(n => <article className="sb-card" key={n.id}>
      <p>{n.message}</p><small>{new Date(n.createdAt).toLocaleString()}</small>
      {!n.readFlag && <button className="outline" onClick={() => read(n.id)}>Mark as read</button>}
    </article>)}</div></>
}
function Dashboard({ account, navigate }) {
  const youth = account.role === 'YOUTH'
  const applications = useResource('/platform/applications')
  const jobs = useResource(youth ? '/platform/recommendations' : '/platform/my-jobs')
  const notices = useResource('/platform/notices')
  const stats = [
    [youth ? 'Career recommendations' : 'Posted jobs', jobs.data?.length],
    [youth ? 'Applications' : 'Applicants', applications.data?.length],
    ['Unread notices', notices.data?.filter(n => !n.readFlag).length],
  ]
  return <>
    <section className="hero-panel"><p className="kicker">YOUR WORKSPACE</p>
      <h2>{youth ? 'Turn skills into opportunities.' : 'Manage your hiring workspace.'}</h2>
      <p>{youth ? 'Complete your profile to discover jobs and personalized learning suggestions.' : 'Post opportunities and review applications for your own jobs.'}</p>
      <button onClick={() => navigate(youth ? 'My profile' : 'My jobs')}>{youth ? 'Edit my profile' : 'Manage jobs'}</button>
    </section>
    <div className="stat-grid">{stats.map(([label,value]) => <article className="sb-card" key={label}><span className="muted">{label}</span><strong>{value ?? '—'}</strong></article>)}</div>
    <section className="inset"><h3>Quick access</h3><div className="filters">
      {(youth ? ['Career recommendations','Skill gap analysis','Training','Assessments'] : ['My jobs','Applicants']).map(n => <button className="outline" key={n} onClick={() => navigate(n)}>{n}</button>)}
    </div></section>
  </>
}
const descriptions = {
  'Dashboard': 'Overview of your SkillBridge workspace.',
  'My profile': 'Your profile is private. Employers can view it when you apply to their jobs.',
  'Career recommendations': 'Content-based recommendations ranked by your skills and preferred role.',
  'Explore opportunities': 'Explore engineering career paths and government recruitment routes.',
  'AI assistant': 'Get private guidance from the local SkillBridge catalogue assistant.',
  'Skill gap analysis': 'Compare your saved skills with the requirements of a job.',
  'Applications': 'Track the status of your submitted applications.',
  'Resume builder': 'Create and export your resume from your profile.',
  'Training': 'Explore learning resources for your skill gaps.',
  'Assessments': 'Test your knowledge with short skill quizzes.',
  'Notifications': 'Updates on applications, matching jobs and learning.',
  'My jobs': 'Post and review your own job opportunities.',
  'Applicants': 'Review candidates who applied to your jobs.',
}
export default function PlatformApp() {
  const [account, setAccount] = useState(null)
  const [checking, setChecking] = useState(!!sessionStorage.getItem('skillbridge-token'))
  const [page, setPage] = useState('Dashboard')
  useEffect(() => {
    const expired = () => { sessionStorage.removeItem('skillbridge-token'); setAccount(null); setPage('Dashboard') }
    window.addEventListener('session-expired', expired)
    if (sessionStorage.getItem('skillbridge-token')) api('/auth/me').then(setAccount).catch(expired).finally(() => setChecking(false))
    return () => window.removeEventListener('session-expired', expired)
  }, [])
  async function logout() {
    try { await send('/auth/logout', 'POST') } catch { /* Clear local session even when offline. */ }
    sessionStorage.removeItem('skillbridge-token'); setAccount(null); setPage('Dashboard')
  }
  if (checking) return <p className="loading-screen">Loading SkillBridge…</p>
  if (!account) return <Auth onLogin={setAccount} />
  const youth = account.role === 'YOUTH'
  return <div className="sb-layout">
    <aside className="sb-sidebar"><div className="brand-line"><div className="sb-mark">S</div><div><b>SkillBridge</b><small>Employment & Skills</small></div></div>
      <nav>{(youth ? youthNav : employerNav).map((n,i) => <button key={n} className={page === n ? 'selected' : ''} onClick={() => setPage(n)}><span className="nav-number">{String(i+1).padStart(2,'0')}</span>{n}</button>)}</nav>
      <div className="account-box"><b>{account.name}</b><small>{youth ? 'Job seeker' : 'Employer'}</small><button className="outline" onClick={logout}>Sign out</button></div>
    </aside>
    <main className="sb-main"><header className="sb-header"><div><p className="kicker">SKILLBRIDGE WORKSPACE</p><h1>{page}</h1><p className="muted">{descriptions[page]}</p></div>
      <span className="tag">Private workspace</span></header>
      <div className="page-body">
        {page === 'Dashboard' && <Dashboard account={account} navigate={setPage} />}
        {page === 'My profile' && <Profile account={account} />}
        {page === 'Career recommendations' && <Jobs />}
        {page === 'Explore opportunities' && <OpportunityExplorer api={api} />}
        {page === 'AI assistant' && <GuidanceAssistant api={api} />}
        {page === 'Skill gap analysis' && <SkillGap navigate={setPage} />}
        {page === 'My jobs' && <Jobs employer />}
        {page === 'Applications' && <Applications />}
        {page === 'Applicants' && <Applications employer />}
        {page === 'Resume builder' && <Resume />}
        {page === 'Training' && <Training />}
        {page === 'Assessments' && <Assessments />}
        {page === 'Notifications' && <Notices />}
      </div>
    </main>
  </div>
}
const send = (path, method, data) => api(path, { method, ...(data === undefined ? {} : { body: JSON.stringify(data) }) })
const split = value => value.split(',').map(s => s.trim()).filter(Boolean)
const youthNav = ['Dashboard', 'My profile', 'Career recommendations', 'Explore opportunities', 'AI assistant', 'Skill gap analysis', 'Applications', 'Resume builder', 'Training', 'Assessments', 'Notifications']
const employerNav = ['Dashboard', 'My jobs', 'Applicants', 'Explore opportunities', 'AI assistant', 'Notifications']

function Auth({ onLogin }) {
  const [signup, setSignup] = useState(false)
  const [role, setRole] = useState('YOUTH')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  async function submit(e) {
    e.preventDefault()
    setError(''); setBusy(true)
    try {
      const fields = Object.fromEntries(new FormData(e.currentTarget))
      const result = await send('/auth/' + (signup ? 'signup' : 'login'), 'POST', { ...fields, role })
      sessionStorage.setItem('skillbridge-token', result.token)
      onLogin(result.account)
    } catch (err) { setError(err.message) } finally { setBusy(false) }
  }
  return <div className="auth-wrap">
    <section className="auth-intro">
      <div className="sb-mark">S</div><h1>SkillBridge</h1>
      <p className="auth-kicker">EMPLOYMENT & SKILLS</p>
      <h2>Build your path to work.</h2>
      <p>Discover opportunities, develop your skills and manage your applications in one private workspace.</p>
    </section>
    <section className="auth-box">
      <h2>{signup ? 'Create an account' : 'Welcome back'}</h2>
      <p className="muted">{signup ? 'Choose your account type to get started.' : 'Sign in with your email and password.'}</p>
      <form onSubmit={submit} className="sb-form">
        {signup && <><label>Full name<input name="name" required maxLength="120" autoComplete="name" /></label>
          <label>Account type<select value={role} onChange={e => setRole(e.target.value)}><option value="YOUTH">Youth / job seeker</option><option value="EMPLOYER">Employer</option></select></label></>}
        <label>Email address<input name="email" type="email" required autoComplete="email" /></label>
        <label>Password<input name="password" type="password" required minLength={signup ? 10 : undefined} maxLength="128" autoComplete={signup ? 'new-password' : 'current-password'} /></label>
        {signup && <small>Use at least 10 characters.</small>}
        {error && <p className="sb-error" role="alert">{error}</p>}
        <button disabled={busy}>{busy ? 'Please wait…' : signup ? 'Create account' : 'Sign in'}</button>
      </form>
      <p className="muted">{signup ? 'Already have an account?' : 'New to SkillBridge?'}{' '}
        <button className="text-button" onClick={() => { setSignup(!signup); setError('') }}>{signup ? 'Sign in' : 'Create account'}</button>
      </p>
    </section>
  </div>
}

function useResource(path) {
  const [result, setResult] = useState(null)
  const [version, setVersion] = useState(0)
  const key = path + ':' + version
  useEffect(() => {
    let live = true
    if (path) api(path).then(data => { if (live) setResult({ key, data }) })
      .catch(e => { if (live) setResult({ key, error: e.message }) })
    return () => { live = false }
  }, [path, key])
  return { data: result?.key === key ? result.data ?? null : null, error: result?.key === key ? result.error || '' : '', reload: () => setVersion(v => v + 1) }
}
function ResourceState({ resource }) {
  return resource.error ? <p className="sb-error" role="alert">{resource.error}</p> : <p className="muted">Loading…</p>
}
function Profile({ account }) {
  const resource = useResource('/platform/profile')
  if (resource.error || resource.data === null) return <ResourceState resource={resource} />
  return <><ProfileEditor initial={resource.data} account={account} />
    <StudentDocuments api={api} getImage={documentImage} />
  </>
}
function ProfileEditor({ initial, account }) {
  const toForm = p => ({
    fullName: p.fullName || account.name || '', age: p.age || '', education: p.education || '',
    location: p.location || '', fieldOfStudy: p.fieldOfStudy || '', institution: p.institution || '',
    graduationYear: p.graduationYear || '', experienceLevel: p.experienceLevel || 'Fresher',
    preferredJobRole: p.preferredJobRole || '', employmentStatus: p.employmentStatus || 'Seeking employment',
    skills: (p.skills || []).join(', '),
  })
  const [saved, setSaved] = useState(initial)
  const [form, setForm] = useState(() => toForm(initial))
  const [editing, setEditing] = useState(!initial.id)
  const [confirmDelete, setConfirmDelete] = useState(false)
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const fields = [
    ['fullName', 'Full name', 'text', true], ['age', 'Age', 'number', true], ['education', 'Education', 'text', true],
    ['location', 'Location', 'text', true], ['fieldOfStudy', 'Field of study'], ['institution', 'Institution'],
    ['graduationYear', 'Graduation year', 'number'], ['experienceLevel', 'Experience level'],
    ['preferredJobRole', 'Preferred job role'], ['employmentStatus', 'Employment status'], ['skills', 'Skills (comma separated)'],
  ]
  function edit() {
    setForm(toForm(saved)); setEditing(true); setConfirmDelete(false); setError(''); setMessage('')
  }
  async function save(e) {
    e.preventDefault(); setError(''); setMessage(''); setBusy(true)
    try {
      const result = await send('/platform/profile', 'PUT', { ...form, age: Number(form.age), graduationYear: form.graduationYear ? Number(form.graduationYear) : null, skills: split(form.skills) })
      setSaved(result); setForm(toForm(result)); setEditing(false); setMessage('Profile saved.')
    } catch (err) { setError(err.message) } finally { setBusy(false) }
  }
  async function remove() {
    setBusy(true); setError('')
    try {
      await send('/platform/profile', 'DELETE')
      setSaved({}); setForm(toForm({})); setEditing(true); setConfirmDelete(false)
      setMessage('Profile deleted. Your account remains active.')
    } catch (err) { setError(err.message) } finally { setBusy(false) }
  }
  return <section className="inset profile-editor">
    <div className="profile-toolbar"><div><h2>{editing ? (saved.id ? 'Edit profile' : 'Create profile') : 'My profile'}</h2>
      <p className="muted">Signed in as {account.email}</p></div>
      {!editing && <div className="filters"><button onClick={edit}>Edit profile</button>
        <button className="outline" onClick={() => { setConfirmDelete(true); setError(''); setMessage('') }}>Delete profile</button></div>}
    </div>
    {message && <p className="sb-success" role="status">{message}</p>}
    {error && <p className="sb-error" role="alert">{error}</p>}
    {confirmDelete && <div className="delete-confirm" role="alert">
      <p>Delete your profile? Your applications will be marked withdrawn and employers will lose access to your profile. Your account and resume draft will remain.</p>
      <div className="filters"><button className="danger" disabled={busy} onClick={remove}>Confirm delete</button>
        <button className="outline" onClick={() => setConfirmDelete(false)}>Cancel</button></div>
    </div>}
    {editing ? <form className="sb-form" onSubmit={save}>
      <div className="form-grid">{fields.map(([key, label, type, required]) => <label key={key}>{label}{required && ' *'}
        <input type={type || 'text'} required={!!required} min={key === 'age' ? 16 : undefined} max={key === 'age' ? 60 : undefined}
          value={form[key]} onChange={e => setForm({ ...form, [key]: e.target.value })} />
      </label>)}</div>
      <div className="filters"><button disabled={busy}>{busy ? 'Saving…' : 'Save profile'}</button>
        {saved.id && <button type="button" className="outline" onClick={() => { setEditing(false); setError('') }}>Cancel</button>}</div>
    </form> : <dl className="profile-details">{fields.map(([key,label]) => <div key={key}>
      <dt>{label.replace(' (comma separated)', '')}</dt><dd>{key === 'skills' ? saved.skills?.join(', ') || 'Not added' : saved[key] || 'Not added'}</dd>
    </div>)}</dl>}
  </section>
}

function SkillGap({ navigate }) {
  const jobs = useResource('/platform/jobs')
  const routes = useResource('/platform/opportunities')
  const profile = useResource('/platform/profile')
  const [jobId, setJobId] = useState('')
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  async function analyze(e) {
    e.preventDefault(); setBusy(true); setError(''); setResult(null)
    try {
      const path = jobId.startsWith('route:')
        ? '/platform/opportunities/' + encodeURIComponent(jobId.slice(6)) + '/skill-gap'
        : '/platform/skill-gap/' + jobId
      setResult(await api(path))
    }
    catch (err) { setError(err.message) } finally { setBusy(false) }
  }
  if (profile.data === null || profile.error) return <ResourceState resource={profile} />
  if (!profile.data.id) return <section className="inset sb-form">
    <h2>Create your profile first</h2><p className="muted">Add your skills to compare them with job requirements.</p>
    <button onClick={() => navigate('My profile')}>Go to my profile</button>
  </section>
  if (routes.error) return <ResourceState resource={routes} />
  if (jobs.error) return <ResourceState resource={jobs} />
  if (jobs.data === null || routes.data === null) return <p className="muted">Loading opportunities…</p>
  return <section className="inset sb-form">
    <h2>Analyze your skill gap</h2>
    {jobs.data.length + routes.data.length === 0 ? <p className="muted">No jobs are available yet.</p> : <form className="sb-form" onSubmit={analyze}>
      <label>Select a job<select required value={jobId} onChange={e => { setJobId(e.target.value); setResult(null); setError('') }}>
        <option value="">Choose a job or pathway</option>
        {jobs.data.length > 0 && <optgroup label="Posted jobs">{jobs.data.map(j => <option key={j.id} value={j.id}>{j.title} · {j.company}</option>)}</optgroup>}
        <optgroup label="Engineering and government pathways">{routes.data.map(r => <option key={r.id} value={'route:' + r.id}>{r.title} · {r.branch}</option>)}</optgroup>
      </select></label>
      <button disabled={!jobId || busy}>{busy ? 'Analyzing…' : 'Analyze skills'}</button>
    </form>}
    {error && <p className="sb-error" role="alert">{error}</p>}
    {result && <div className="gap-result" aria-live="polite">
      <h3>{result.jobTitle}</h3><p><strong>{result.matchPercentage}% skill match</strong></p>
      <progress value={result.matchPercentage} max="100" aria-label="Skill match" />
      <div className="form-grid">
        <div><h4>Matched skills ({result.matchedSkills.length})</h4><div className="tags">
          {result.matchedSkills.length ? result.matchedSkills.map(s => <span className="tag" key={s}>{s}</span>) : <p className="muted">No matched skills yet.</p>}
        </div></div>
        <div><h4>Skills to develop ({result.missingSkills.length})</h4><div className="tags">
          {result.missingSkills.length ? result.missingSkills.map(s => <span className="tag" key={s}>{s}</span>) : <p className="muted">All required skills matched.</p>}
        </div></div>
      </div>
      <button className="outline" onClick={() => navigate('Training')}>Explore training</button>
    </div>}
  </section>
}

function Jobs({ employer = false }) {
  const resource = useResource(employer ? '/platform/my-jobs' : '/platform/recommendations')
  const pathways = useResource(employer ? null : '/platform/opportunities/recommendations')
  const apps = useResource(employer ? null : '/platform/applications')
  const [search, setSearch] = useState('')
  const [message, setMessage] = useState('')
  const [error, setError] = useState('')
  const [posting, setPosting] = useState(false)
  async function post(e) {
    e.preventDefault(); setError('')
    const f = Object.fromEntries(new FormData(e.currentTarget))
    try {
      await send('/platform/jobs', 'POST', { ...f, skills: split(f.skills) })
      setPosting(false); setMessage('Job posted.'); resource.reload()
    } catch (err) { setError(err.message) }
  }
  async function apply(id) {
    setError('')
    try { await send('/platform/applications/' + id, 'POST'); setMessage('Application submitted.'); apps.reload() }
    catch (err) { setError(err.message) }
  }
  return <>
    {employer && <button onClick={() => setPosting(!posting)}>{posting ? 'Cancel' : 'Post a job'}</button>}
    {posting && <form className="sb-form inset" onSubmit={post}>
      <div className="form-grid">{[['title','Job title'],['company','Company'],['location','Location'],['skills','Required skills (comma separated)']].map(([key,label]) =>
        <label key={key}>{label}<input name={key} required /></label>)}</div>
      <label>Description<textarea name="description" maxLength="2000" /></label><button>Publish job</button>
    </form>}
    {error && <p className="sb-error">{error}</p>}{message && <p className="sb-success">{message}</p>}
    <label className="search-label">Search jobs and pathways<input value={search} onChange={e => setSearch(e.target.value)} placeholder="Title, branch or skill" /></label>
    {!employer && <section className="sb-form">
      <h2>Engineering and government pathways</h2>
      <p className="muted">Ranked by your saved skills. Check the linked portal for current vacancies and eligibility.</p>
      {pathways.data === null ? <ResourceState resource={pathways} /> : <div className="card-grid">
        {pathways.data.filter(m => [m.route.title,m.route.branch,m.route.category,...m.route.skills].join(' ').toLowerCase().includes(search.toLowerCase().trim()))
          .map(m => <RouteCard key={m.route.id} route={m.route} match={m} />)}
      </div>}
    </section>}
    {!employer && <h2>Employer-posted jobs</h2>}
    {resource.data === null ? <ResourceState resource={resource} /> :
      <div className="card-grid">{resource.data.filter(j => [j.title,j.company,j.location,...j.requiredSkills].join(' ').toLowerCase().includes(search.toLowerCase())).map(j =>
        <article className="sb-card" key={j.id}>
          <div className="card-top"><span className="tag">Job #{j.id}</span>{!employer && <span className="tag">{j.matchPercentage}% match</span>}</div>
          <h3>{j.title}</h3><p className="muted">{j.company} · {j.location}</p><p>{j.description}</p>
          <h4>Required skills</h4><div className="tags">{j.requiredSkills.map(s => <span className="tag" key={s}>{s}</span>)}</div>
          {!employer && <><p className="muted">Missing skills: {j.missingSkills.join(', ') || 'None'}</p>
            <details><summary>Skill gap breakdown</summary>
              <p>Matched: {j.matchedSkills.join(', ') || 'None yet'}</p>
              <p>To develop: {j.missingSkills.join(', ') || 'All required skills matched'}</p>
            </details>
            <button disabled={apps.data?.some(a => a.jobId === j.id && a.status !== 'WITHDRAWN')} onClick={() => apply(j.id)}>{apps.data?.some(a => a.jobId === j.id && a.status !== 'WITHDRAWN') ? 'Applied' : 'Apply for job'}</button></>}
        </article>)}</div>}
    {resource.data?.length === 0 && <p className="muted">{employer ? 'No jobs yet.' : 'No employer-posted jobs yet. Explore the pathways above.'}</p>}
  </>
}

function Applications({ employer }) {
  const resource = useResource('/platform/applications')
  const [error, setError] = useState('')
  async function update(id, status) {
    try { await send('/platform/applications/' + id, 'PUT', { status }); resource.reload(); setError('') }
    catch (err) { setError(err.message) }
  }
  if (resource.data === null) return <ResourceState resource={resource} />
  return <>{error && <p className="sb-error">{error}</p>}
    {resource.data.length === 0 && <p className="muted">No applications yet.</p>}
    <div className="card-grid">{resource.data.map(a => <article className="sb-card" key={a.id}>
      <span className="tag">{a.status}</span><h3>{a.jobTitle}</h3>
      {employer && a.candidate && <><h4>{a.candidate.fullName}</h4><p>{a.candidate.email} · {a.candidate.location}</p>
        <p>{a.candidate.education}</p><div className="tags">{a.candidate.skills.map(s => <span className="tag" key={s}>{s}</span>)}</div></>}
      <p className="muted">{new Date(a.createdAt).toLocaleDateString()}</p>
      {employer && <label>Application status<select disabled={a.status === 'WITHDRAWN'} value={a.status} onChange={e => update(a.id, e.target.value)}>
        <option value="SUBMITTED" disabled>Submitted</option><option value="WITHDRAWN" disabled>Withdrawn</option>{['REVIEWING','SHORTLISTED','ACCEPTED','REJECTED'].map(s => <option key={s}>{s}</option>)}
      </select></label>}
    </article>)}</div></>
}
