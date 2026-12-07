export default function Alerte({ alerte, onClose }) {
  if (!alerte) return null
  return (
    <div className={`alert alert-${alerte.type} alert-dismissible`} role="alert">
      <i className={`bi ${alerte.type === 'success' ? 'bi-check-circle' : 'bi-exclamation-triangle'} me-2`}></i>
      {alerte.message}
      <button type="button" className="btn-close" onClick={onClose}></button>
    </div>
  )
}
