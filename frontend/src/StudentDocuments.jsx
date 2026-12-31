import { useEffect, useState } from 'react'

const empty = { type: 'CERTIFICATION', title: '', issuer: '', year: '', notes: '' }

function DocumentImage({ id, getImage }) {
  const [url, setUrl] = useState('')
  const [error, setError] = useState('')
  useEffect(() => {
    let active = true
    let objectUrl
    getImage(id).then(blob => {
      if (active) { objectUrl = URL.createObjectURL(blob); setUrl(objectUrl) }
    }).catch(err => { if (active) setError(err.message) })
    return () => { active = false; if (objectUrl) URL.revokeObjectURL(objectUrl) }
  }, [id, getImage])
  if (error) return <p className="sb-error" role="alert">{error}</p>
  return url ? <img className="document-image" src={url} alt="Uploaded student document" /> : <p className="muted">Loading image…</p>
}

export function StudentDocuments({ api, getImage }) {
  const [documents, setDocuments] = useState(null)
  const [version, setVersion] = useState(0)
  const [form, setForm] = useState(null)
  const [file, setFile] = useState(null)
  const [viewId, setViewId] = useState(null)
  const [deleteId, setDeleteId] = useState(null)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  useEffect(() => {
    let active = true
    api('/platform/documents').then(data => { if (active) setDocuments(data) })
      .catch(err => { if (active) setError(err.message) })
    return () => { active = false }
  }, [api, version])
  function start(doc = null) {
    setForm(doc ? { ...doc, year: doc.year || '' } : { ...empty })
    setFile(null); setError(''); setMessage(''); setDeleteId(null)
  }
  async function save(e) {
    e.preventDefault(); setError(''); setMessage('')
    if (file && (!['image/png','image/jpeg'].includes(file.type) || file.size > 3*1024*1024)) {
      setError('Choose a PNG or JPEG image up to 3 MB.'); return
    }
    const body = new FormData()
    for (const key of ['type','title','issuer','year','notes']) if (form[key] !== '') body.append(key, form[key])
    if (file) body.append('image', file)
    setBusy(true)
    try {
      await api('/platform/documents' + (form.id ? '/' + form.id : ''), { method: form.id ? 'PUT' : 'POST', body })
      setForm(null); setFile(null); setViewId(null); setMessage('Document saved.'); setVersion(v => v+1)
    } catch (err) { setError(err.message) } finally { setBusy(false) }
  }
  async function remove(id) {
    setBusy(true); setError('')
    try {
      await api('/platform/documents/' + id, { method: 'DELETE' })
      setDeleteId(null); setViewId(null); setMessage('Document deleted.'); setVersion(v => v+1)
    } catch (err) { setError(err.message) } finally { setBusy(false) }
  }
  return <section className="inset sb-form student-documents">
    <div className="profile-toolbar"><div><h2>Certifications & academic memos</h2>
      <p className="muted">Private documents visible only to you. Upload PNG or JPEG images up to 3 MB.</p></div>
      {!form && <button onClick={() => start()}>Add document</button>}
    </div>
    {error && <p className="sb-error" role="alert">{error}</p>}
    {message && <p className="sb-success" role="status">{message}</p>}
    {error && documents === null && <button className="outline" onClick={() => { setError(''); setVersion(v => v+1) }}>Retry</button>}
    {form && <form className="sb-form" onSubmit={save}>
      <h3>{form.id ? 'Edit document' : 'Add document'}</h3>
      <div className="form-grid">
        <label>Document type<select value={form.type} onChange={e => setForm({ ...form, type: e.target.value })}>
          <option value="CERTIFICATION">Certification</option><option value="MEMO">Academic memo / marksheet</option>
        </select></label>
        <label>Title<input required maxLength={160} value={form.title} onChange={e => setForm({ ...form, title: e.target.value })} /></label>
        <label>Issuing institution<input maxLength={160} value={form.issuer} onChange={e => setForm({ ...form, issuer: e.target.value })} /></label>
        <label>Year<input type="number" min="1900" max="2100" value={form.year} onChange={e => setForm({ ...form, year: e.target.value })} /></label>
      </div>
      <label>Notes<textarea maxLength={1000} value={form.notes} onChange={e => setForm({ ...form, notes: e.target.value })} /></label>
      <label>{form.id ? 'Replace image (optional)' : 'Document image'}<input type="file" accept="image/png,image/jpeg" required={!form.id}
        onChange={e => setFile(e.target.files?.[0] || null)} /></label>
      <div className="filters"><button disabled={busy}>{busy ? 'Saving…' : 'Save document'}</button>
        <button type="button" className="outline" disabled={busy} onClick={() => { setForm(null); setFile(null); setError('') }}>Cancel</button></div>
    </form>}
    {documents === null && !error && <p className="muted">Loading documents…</p>}
    {documents?.length === 0 && !form && <p className="muted">No certificates or memos added yet.</p>}
    <div className="card-grid">{documents?.map(doc => <article className="sb-card opportunity-card" key={doc.id}>
      <span className="tag">{doc.type === 'CERTIFICATION' ? 'Certification' : 'Academic memo'}</span>
      <h3>{doc.title}</h3><p className="muted">{[doc.issuer,doc.year].filter(Boolean).join(' · ')}</p>
      {doc.notes && <p>{doc.notes}</p>}
      <div className="filters"><button className="outline" onClick={() => setViewId(viewId === doc.id ? null : doc.id)}>{viewId === doc.id ? 'Hide image' : 'View image'}</button>
        <button className="outline" disabled={busy} onClick={() => start(doc)}>Edit</button>
        <button className="outline" disabled={busy} onClick={() => { setDeleteId(doc.id); setError(''); setMessage('') }}>Delete</button></div>
      {viewId === doc.id && <DocumentImage id={doc.id} getImage={getImage} />}
      {deleteId === doc.id && <div className="delete-confirm"><p>Permanently delete this document?</p>
        <div className="filters"><button className="danger" disabled={busy} onClick={() => remove(doc.id)}>Confirm delete</button>
          <button className="outline" onClick={() => setDeleteId(null)}>Cancel</button></div></div>}
    </article>)}</div>
  </section>
}
