// Client HTTP : toutes les URL sont relatives (/api/...) et passent par la gateway (proxy Vite -> :8080)
async function request(method, url, body) {
  const res = await fetch(url, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : undefined,
    body: body ? JSON.stringify(body) : undefined
  })
  const text = await res.text()
  let data
  try { data = text ? JSON.parse(text) : null } catch { data = text }
  if (!res.ok) {
    const msg = (data && data.erreur) || (typeof data === 'string' && data) || `Erreur HTTP ${res.status}`
    throw new Error(msg)
  }
  return data
}

export const api = {
  // Bénéficiaires
  beneficiaires: (motCle = '') => request('GET', `/api/beneficiaires/queries?motCle=${encodeURIComponent(motCle)}`),
  creerBeneficiaire: (b) => request('POST', '/api/beneficiaires/commands', b),
  modifierBeneficiaire: (id, b) => request('PUT', `/api/beneficiaires/commands/${id}`, b),
  // Virements
  virements: (statut = '') => request('GET', `/api/virements/queries?statut=${statut}`),
  historique: (id) => request('GET', `/api/virements/queries/${id}/historique`),
  creerVirement: (v) => request('POST', '/api/virements/commands', v),
  executer: (id) => request('PUT', `/api/virements/commands/${id}/executer`),
  rejeter: (id, motif) => request('PUT', `/api/virements/commands/${id}/rejeter?motif=${encodeURIComponent(motif)}`),
  annuler: (id) => request('PUT', `/api/virements/commands/${id}/annuler`),
  // Chatbot
  chat: (message, conversationId) => request('POST', '/api/chat', { message, conversationId })
}
