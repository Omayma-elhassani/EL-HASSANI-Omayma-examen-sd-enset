import { useEffect, useRef, useState } from 'react'
import ReactMarkdown from 'react-markdown'
import remarkGfm from 'remark-gfm'
import { api } from '../api.js'

const SUGGESTIONS = [
  'Liste mes bénéficiaires',
  'Quels sont mes virements en attente ?',
  'Quel est le montant total de mes virements exécutés ?',
  "Donne l'historique de mon dernier virement"
]
const CONVERSATION_ID = 'web-' + Math.random().toString(36).slice(2, 8)

export default function Chat() {
  const [messages, setMessages] = useState([
    { role: 'bot', text: "Bonjour 👋 Je suis l'assistant ENSET-Bank. Je peux consulter vos **bénéficiaires** et vos **virements**. Que voulez-vous savoir ?" }
  ])
  const [question, setQuestion] = useState('')
  const [attente, setAttente] = useState(false)
  const fin = useRef(null)
  useEffect(() => { fin.current?.scrollIntoView({ behavior: 'smooth' }) }, [messages, attente])

  const envoyer = async (texte) => {
    const q = (texte ?? question).trim()
    if (!q || attente) return
    setMessages(m => [...m, { role: 'user', text: q }])
    setQuestion(''); setAttente(true)
    try {
      const r = await api.chat(q, CONVERSATION_ID)
      setMessages(m => [...m, { role: 'bot', text: r.reponse }])
    } catch (e) {
      setMessages(m => [...m, { role: 'bot', text: '⚠️ ' + e.message }])
    } finally { setAttente(false) }
  }

  return (
    <div className="row justify-content-center">
      <div className="col-lg-9">
        <div className="card">
          <div className="card-header bg-white d-flex align-items-center">
            <i className="bi bi-robot fs-4 text-primary me-2"></i>
            <div>
              <div className="fw-semibold">Assistant ENSET-Bank</div>
              <div className="small text-muted">Spring AI + MCP — lecture des bénéficiaires et virements</div>
            </div>
          </div>
          <div className="card-body chat-box">
            {messages.map((m, i) => (
              <div key={i} className={`msg ${m.role}`}>
                {m.role === 'bot' ? <ReactMarkdown remarkPlugins={[remarkGfm]}>{m.text}</ReactMarkdown> : m.text}
              </div>
            ))}
            {attente && <div className="msg bot"><span className="spinner-grow spinner-grow-sm me-2"></span>L'assistant consulte vos données…</div>}
            <div ref={fin}></div>
          </div>
          <div className="card-footer bg-white">
            <div className="mb-2 d-flex flex-wrap gap-2">
              {SUGGESTIONS.map(s => (
                <button key={s} className="btn btn-sm btn-outline-primary rounded-pill" onClick={() => envoyer(s)} disabled={attente}>{s}</button>
              ))}
            </div>
            <form className="d-flex gap-2" onSubmit={e => { e.preventDefault(); envoyer() }}>
              <input className="form-control" placeholder="Posez votre question…" value={question}
                     onChange={e => setQuestion(e.target.value)} disabled={attente} />
              <button className="btn btn-primary" disabled={attente}><i className="bi bi-send"></i></button>
            </form>
          </div>
        </div>
      </div>
    </div>
  )
}
