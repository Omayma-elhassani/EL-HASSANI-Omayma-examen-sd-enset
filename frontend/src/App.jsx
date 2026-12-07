import { NavLink, Route, Routes, Navigate } from 'react-router-dom'
import Beneficiaires from './pages/Beneficiaires.jsx'
import Virements from './pages/Virements.jsx'
import Chat from './pages/Chat.jsx'

export default function App() {
  const link = ({ isActive }) => 'nav-link' + (isActive ? ' active fw-semibold' : '')
  return (
    <>
      <nav className="navbar navbar-expand navbar-dark bg-primary mb-4">
        <div className="container">
          <span className="navbar-brand"><i className="bi bi-bank2 me-2"></i>ENSET-Bank</span>
          <ul className="navbar-nav">
            <li className="nav-item"><NavLink to="/beneficiaires" className={link}><i className="bi bi-people me-1"></i>Bénéficiaires</NavLink></li>
            <li className="nav-item"><NavLink to="/virements" className={link}><i className="bi bi-arrow-left-right me-1"></i>Virements</NavLink></li>
            <li className="nav-item"><NavLink to="/assistant" className={link}><i className="bi bi-robot me-1"></i>Assistant</NavLink></li>
          </ul>
        </div>
      </nav>
      <main className="container pb-5">
        <Routes>
          <Route path="/" element={<Navigate to="/beneficiaires" />} />
          <Route path="/beneficiaires" element={<Beneficiaires />} />
          <Route path="/virements" element={<Virements />} />
          <Route path="/assistant" element={<Chat />} />
        </Routes>
      </main>
    </>
  )
}
