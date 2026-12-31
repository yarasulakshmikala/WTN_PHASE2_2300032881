import { Link, NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth.js'

function Header() {
  const { isAuthenticated, user, logout } = useAuth()
  const navigate = useNavigate()

  function handleLogout() {
    logout()
    navigate('/login', { replace: true, state: { message: 'You have been logged out.' } })
  }

  return (
    <header className="site-header">
      <Link className="brand" to="/" aria-label="TalentNext home">
        <span className="brand-mark" aria-hidden="true">TN</span>
        <span>TalentNext</span>
      </Link>
      <nav className="main-nav" aria-label="Main navigation">
        <NavLink to="/" end>Home</NavLink>
        <NavLink to="/students">Students</NavLink>
        <NavLink to="/courses">Courses</NavLink>
        <NavLink to="/about">About</NavLink>
        {isAuthenticated && <NavLink to="/dashboard">Dashboard</NavLink>}
      </nav>
      <div className="header-account">
        {isAuthenticated ? (
          <>
            <span className="signed-in">Signed in as <strong>{user.username}</strong></span>
            <button className="button button-outline" type="button" onClick={handleLogout}>Log out</button>
          </>
        ) : (
          <NavLink className="button button-primary header-login" to="/login">Log in</NavLink>
        )}
      </div>
    </header>
  )
}

export default Header
