const COULEURS = { PENDING: 'warning', EXECUTED: 'success', REJECTED: 'danger', CANCELED: 'secondary' }
const LIBELLES = { PENDING: 'En attente', EXECUTED: 'Exécuté', REJECTED: 'Rejeté', CANCELED: 'Annulé' }

export default function StatutBadge({ statut }) {
  if (!statut) return <span className="text-muted">—</span>
  return <span className={`badge text-bg-${COULEURS[statut] || 'light'}`}>{LIBELLES[statut] || statut}</span>
}
