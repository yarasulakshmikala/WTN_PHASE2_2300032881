import { Link, NavLink, useNavigate } from 'react-router-dom'

function Header() {
  const navigate = useNavigate()

  return (
    <header className="site-header">
      <Link className="brand" to="/" aria-label="TalentNext home">
        <span className="brand-mark" aria-hidden="true">TN</span>
        <span>TalentNext</span>
      </Link>
      <nav className="main-nav" aria-label="Main navigation">
        <NavLink to="/" end>Home</NavLink>
        <NavLink to="/students">Students</NavLink>
        <NavLink to="/dashboard">Dashboard</NavLink>
      </nav>
      <button className="button button-outline" type="button" onClick={() => navigate(-1)}>
        Back
      </button>
    </header>
  )
}

export default Header
