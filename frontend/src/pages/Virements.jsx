import { useEffect, useMemo, useState } from 'react'
import { api } from '../api.js'
import Alerte from '../components/Alerte.jsx'
import StatutBadge from '../components/StatutBadge.jsx'

const VIDE = { beneficiaireId: '', ribSource: '', montant: '', description: '', type: 'NORMAL' }
const fmt = (n) => Number(n).toLocaleString('fr-FR', { minimumFractionDigits: 2 }) + ' DH'

export default function Virements() {
  const [virements, setVirements] = useState([])
  const [beneficiaires, setBeneficiaires] = useState([])
  const [statut, setStatut] = useState('')
  const [form, setForm] = useState(VIDE)
  const [alerte, setAlerte] = useState(null)
  const [historique, setHistorique] = useState(null)
  const [chargement, setChargement] = useState(false)

  const charger = async (s = statut) => {
    try { setVirements(await api.virements(s) || []) }
    catch (e) { setAlerte({ type: 'danger', message: e.message }) }
  }
  useEffect(() => {
    charger('')
    api.beneficiaires('').then(l => setBeneficiaires(l || [])).catch(() => {})
  }, [])
  const rechargerApres = () => setTimeout(() => charger(), 600)

  const nomBenef = useMemo(() => Object.fromEntries(
    beneficiaires.map(b => [b.id, `${b.nom}${b.prenom ? ' ' + b.prenom : ''}`])), [beneficiaires])

  const stats = useMemo(() => ({
    total: virements.reduce((s, v) => s + v.montant, 0),
    pending: virements.filter(v => v.statut === 'PENDING').length,
    executed: virements.filter(v => v.statut === 'EXECUTED').length
  }), [virements])

  const creer = async (e) => {
    e.preventDefault()
    setChargement(true)
    try {
      const id = await api.creerVirement({ ...form, montant: Number(form.montant) })
      setAlerte({ type: 'success', message: `Virement créé (id : ${id}).` })
      setForm({ ...VIDE, ribSource: form.ribSource }); rechargerApres()
    } catch (err) {
      setAlerte({ type: 'danger', message: err.message })
    } finally { setChargement(false) }
  }

  const action = async (fn, libelle) => {
    try { await fn(); setAlerte({ type: 'success', message: libelle }); rechargerApres() }
    catch (err) { setAlerte({ type: 'danger', message: err.message }) }
  }
  const rejeter = (v) => {
    const motif = window.prompt('Motif du rejet :')
    if (motif !== null) action(() => api.rejeter(v.id, motif), 'Virement rejeté.')
  }
  const voirHistorique = async (v) => {
    try { setHistorique({ virement: v, operations: await api.historique(v.id) }) }
    catch (err) { setAlerte({ type: 'danger', message: err.message }) }
  }

  return (
    <div className="row g-4">
      <div className="col-lg-4">
        <div className="card">
          <div className="card-body">
            <h5 className="card-title mb-3"><i className="bi bi-send me-2"></i>Nouveau virement</h5>
            <form onSubmit={creer}>
              <div className="mb-2">
                <label className="form-label">Bénéficiaire</label>
                <select className="form-select" required value={form.beneficiaireId}
                        onChange={e => setForm({ ...form, beneficiaireId: e.target.value })}>
                  <option value="">— Choisir —</option>
                  {beneficiaires.map(b => <option key={b.id} value={b.id}>{nomBenef[b.id]} ({b.rib.slice(-6)})</option>)}
                </select>
              </div>
              <div className="mb-2">
                <label className="form-label">RIB du compte débité</label>
                <input className="form-control rib" required maxLength={24} value={form.ribSource}
                       placeholder="230780000098765432109852"
                       onChange={e => setForm({ ...form, ribSource: e.target.value.replace(/\D/g, '') })} />
              </div>
              <div className="mb-2">
                <label className="form-label">Montant (DH)</label>
                <input type="number" step="0.01" className="form-control" required value={form.montant}
                       onChange={e => setForm({ ...form, montant: e.target.value })} />
                <div className="form-text">Strictement supérieur à 100 DH.</div>
              </div>
              <div className="mb-2">
                <label className="form-label">Description</label>
                <input className="form-control" value={form.description}
                       onChange={e => setForm({ ...form, description: e.target.value })} />
              </div>
              <div className="mb-3">
                <label className="form-label d-block">Type</label>
                {['NORMAL', 'INSTANTANE'].map(t => (
                  <div className="form-check form-check-inline" key={t}>
                    <input className="form-check-input" type="radio" id={t} checked={form.type === t}
                           onChange={() => setForm({ ...form, type: t })} />
                    <label className="form-check-label" htmlFor={t}>{t === 'NORMAL' ? 'Normal' : 'Instantané'}</label>
                  </div>
                ))}
              </div>
              <button className="btn btn-primary w-100" disabled={chargement}>
                {chargement ? 'Envoi…' : 'Effectuer le virement'}</button>
            </form>
          </div>
        </div>
      </div>

      <div className="col-lg-8">
        <Alerte alerte={alerte} onClose={() => setAlerte(null)} />
        <div className="row g-3 mb-3">
          <div className="col"><div className="card"><div className="card-body">
            <div className="text-muted small">Montant total</div><div className="stat">{fmt(stats.total)}</div></div></div></div>
          <div className="col"><div className="card"><div className="card-body">
            <div className="text-muted small">En attente</div><div className="stat text-warning">{stats.pending}</div></div></div></div>
          <div className="col"><div className="card"><div className="card-body">
            <div className="text-muted small">Exécutés</div><div className="stat text-success">{stats.executed}</div></div></div></div>
        </div>
        <div className="card">
          <div className="card-body">
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h5 className="card-title mb-0"><i className="bi bi-list-ul me-2"></i>Mes virements</h5>
              <select className="form-select form-select-sm w-auto" value={statut}
                      onChange={e => { setStatut(e.target.value); charger(e.target.value) }}>
                <option value="">Tous les statuts</option>
                <option value="PENDING">En attente</option>
                <option value="EXECUTED">Exécutés</option>
                <option value="REJECTED">Rejetés</option>
                <option value="CANCELED">Annulés</option>
              </select>
            </div>
            <div className="table-responsive">
              <table className="table table-hover align-middle mb-0">
                <thead><tr><th>Date</th><th>Bénéficiaire</th><th>Description</th><th className="text-end">Montant</th><th>Type</th><th>Statut</th><th></th></tr></thead>
                <tbody>
                  {virements.length === 0 && <tr><td colSpan="7" className="text-center text-muted py-4">Aucun virement</td></tr>}
                  {virements.map(v => (
                    <tr key={v.id}>
                      <td className="small">{v.date ? new Date(v.date).toLocaleString('fr-FR') : ''}</td>
                      <td>{nomBenef[v.beneficiaireId] || <span className="text-muted small">{v.beneficiaireId.slice(0, 8)}…</span>}</td>
                      <td>{v.description}</td>
                      <td className="text-end fw-semibold">{fmt(v.montant)}</td>
                      <td>{v.type === 'INSTANTANE' ? <i className="bi bi-lightning-charge-fill text-warning" title="Instantané"></i> : <i className="bi bi-clock" title="Normal"></i>}</td>
                      <td><StatutBadge statut={v.statut} /></td>
                      <td className="text-end text-nowrap">
                        {v.statut === 'PENDING' && <>
                          <button className="btn btn-sm btn-success me-1" title="Exécuter"
                                  onClick={() => action(() => api.executer(v.id), 'Virement exécuté.')}><i className="bi bi-check-lg"></i></button>
                          <button className="btn btn-sm btn-danger me-1" title="Rejeter" onClick={() => rejeter(v)}><i className="bi bi-x-lg"></i></button>
                          <button className="btn btn-sm btn-outline-secondary me-1" title="Annuler"
                                  onClick={() => action(() => api.annuler(v.id), 'Virement annulé.')}><i className="bi bi-slash-circle"></i></button>
                        </>}
                        <button className="btn btn-sm btn-outline-primary" title="Historique" onClick={() => voirHistorique(v)}>
                          <i className="bi bi-clock-history"></i></button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>

      {historique && (
        <div className="modal d-block" style={{ background: 'rgba(0,0,0,.4)' }} onClick={() => setHistorique(null)}>
          <div className="modal-dialog modal-lg" onClick={e => e.stopPropagation()}>
            <div className="modal-content">
              <div className="modal-header">
                <h5 className="modal-title"><i className="bi bi-clock-history me-2"></i>Historique du virement — {fmt(historique.virement.montant)}</h5>
                <button className="btn-close" onClick={() => setHistorique(null)}></button>
              </div>
              <div className="modal-body">
                <table className="table">
                  <thead><tr><th>Date</th><th>Ancien statut</th><th></th><th>Nouveau statut</th><th>Motif</th></tr></thead>
                  <tbody>
                    {historique.operations.map(o => (
                      <tr key={o.id}>
                        <td className="small">{new Date(o.date).toLocaleString('fr-FR')}</td>
                        <td><StatutBadge statut={o.ancienStatut} /></td>
                        <td><i className="bi bi-arrow-right"></i></td>
                        <td><StatutBadge statut={o.nouveauStatut} /></td>
                        <td>{o.motif}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}
