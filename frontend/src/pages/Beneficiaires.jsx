import { useEffect, useState } from 'react'
import { api } from '../api.js'
import Alerte from '../components/Alerte.jsx'

const VIDE = { nom: '', prenom: '', rib: '', typePersonne: 'PHYSIQUE' }

export default function Beneficiaires() {
  const [liste, setListe] = useState([])
  const [motCle, setMotCle] = useState('')
  const [form, setForm] = useState(VIDE)
  const [editionId, setEditionId] = useState(null)
  const [alerte, setAlerte] = useState(null)
  const [chargement, setChargement] = useState(false)

  const charger = async (mc = motCle) => {
    try { setListe(await api.beneficiaires(mc) || []) }
    catch (e) { setAlerte({ type: 'danger', message: e.message }) }
  }
  useEffect(() => { charger('') }, [])

  // Le modèle de lecture est mis à jour de façon asynchrone (projection) : on recharge après un court délai
  const rechargerApres = () => setTimeout(() => charger(), 600)

  const enregistrer = async (e) => {
    e.preventDefault()
    setChargement(true)
    try {
      if (editionId) {
        await api.modifierBeneficiaire(editionId, form)
        setAlerte({ type: 'success', message: 'Bénéficiaire modifié.' })
      } else {
        const id = await api.creerBeneficiaire(form)
        setAlerte({ type: 'success', message: `Bénéficiaire créé (id : ${id}).` })
      }
      setForm(VIDE); setEditionId(null); rechargerApres()
    } catch (err) {
      setAlerte({ type: 'danger', message: err.message })
    } finally { setChargement(false) }
  }

  const editer = (b) => {
    setEditionId(b.id)
    setForm({ nom: b.nom, prenom: b.prenom || '', rib: b.rib, typePersonne: b.typePersonne })
  }

  return (
    <div className="row g-4">
      <div className="col-lg-4">
        <div className="card">
          <div className="card-body">
            <h5 className="card-title mb-3">
              <i className={`bi ${editionId ? 'bi-pencil-square' : 'bi-person-plus'} me-2`}></i>
              {editionId ? 'Modifier le bénéficiaire' : 'Nouveau bénéficiaire'}
            </h5>
            <form onSubmit={enregistrer}>
              <div className="mb-2">
                <label className="form-label">Type de personne</label>
                <select className="form-select" value={form.typePersonne}
                        onChange={e => setForm({ ...form, typePersonne: e.target.value })}>
                  <option value="PHYSIQUE">Personne physique</option>
                  <option value="MORALE">Personne morale</option>
                </select>
              </div>
              <div className="mb-2">
                <label className="form-label">{form.typePersonne === 'MORALE' ? 'Raison sociale' : 'Nom'}</label>
                <input className="form-control" required value={form.nom}
                       onChange={e => setForm({ ...form, nom: e.target.value })} />
              </div>
              <div className="mb-2">
                <label className="form-label">Prénom {form.typePersonne === 'MORALE' && <small className="text-muted">(facultatif)</small>}</label>
                <input className="form-control" value={form.prenom}
                       onChange={e => setForm({ ...form, prenom: e.target.value })} />
              </div>
              <div className="mb-3">
                <label className="form-label">RIB (24 chiffres)</label>
                <input className="form-control rib" required maxLength={24} value={form.rib}
                       placeholder="011780000012345678901296"
                       onChange={e => setForm({ ...form, rib: e.target.value.replace(/\D/g, '') })} />
                <div className="form-text">{form.rib.length}/24 chiffres — la clé RIB est vérifiée par le service.</div>
              </div>
              <div className="d-flex gap-2">
                <button className="btn btn-primary flex-grow-1" disabled={chargement}>
                  {chargement ? 'Envoi…' : (editionId ? 'Enregistrer' : 'Créer')}
                </button>
                {editionId && <button type="button" className="btn btn-outline-secondary"
                                      onClick={() => { setEditionId(null); setForm(VIDE) }}>Annuler</button>}
              </div>
            </form>
          </div>
        </div>
      </div>

      <div className="col-lg-8">
        <Alerte alerte={alerte} onClose={() => setAlerte(null)} />
        <div className="card">
          <div className="card-body">
            <div className="d-flex justify-content-between align-items-center mb-3">
              <h5 className="card-title mb-0"><i className="bi bi-people me-2"></i>Mes bénéficiaires
                <span className="badge text-bg-primary ms-2">{liste.length}</span></h5>
              <form className="d-flex gap-2" onSubmit={e => { e.preventDefault(); charger() }}>
                <input className="form-control form-control-sm" placeholder="Rechercher…" value={motCle}
                       onChange={e => setMotCle(e.target.value)} />
                <button className="btn btn-sm btn-outline-primary"><i className="bi bi-search"></i></button>
              </form>
            </div>
            <div className="table-responsive">
              <table className="table table-hover align-middle mb-0">
                <thead><tr><th>Nom</th><th>Prénom</th><th>RIB</th><th>Type</th><th>Créé le</th><th></th></tr></thead>
                <tbody>
                  {liste.length === 0 && <tr><td colSpan="6" className="text-center text-muted py-4">Aucun bénéficiaire</td></tr>}
                  {liste.map(b => (
                    <tr key={b.id}>
                      <td className="fw-semibold">{b.nom}</td>
                      <td>{b.prenom || '—'}</td>
                      <td className="rib">{b.rib}</td>
                      <td><span className={`badge ${b.typePersonne === 'MORALE' ? 'text-bg-info' : 'text-bg-light'}`}>
                        {b.typePersonne === 'MORALE' ? 'Morale' : 'Physique'}</span></td>
                      <td className="small text-muted">{b.dateCreation ? new Date(b.dateCreation).toLocaleString('fr-FR') : ''}</td>
                      <td className="text-end">
                        <button className="btn btn-sm btn-outline-secondary" title="Modifier" onClick={() => editer(b)}>
                          <i className="bi bi-pencil"></i></button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
