import { NavLink, Outlet } from 'react-router-dom'

function Dashboard() {
  return (
    <section className="page-section">
      <div className="page-heading">
        <div>
          <p className="eyebrow">NESTED ROUTING EXERCISE</p>
          <h1>Student dashboard</h1>
          <p className="page-copy">Dashboard sections render inside this shared layout using an Outlet.</p>
        </div>
      </div>
      <nav className="sub-nav" aria-label="Dashboard sections">
        <NavLink to="/dashboard" end>Overview</NavLink>
        <NavLink to="/dashboard/profile">Student profile</NavLink>
        <NavLink to="/dashboard/courses">Student courses</NavLink>
      </nav>
      <div className="nested-content">
        <Outlet />
      </div>
    </section>
  )
}

export default Dashboard
