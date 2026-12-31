import { Link } from 'react-router-dom'
import { useStudents } from '../hooks/useStudents.js'

function Home() {
  const { studentCount } = useStudents()

  return (
    <section className="hero-panel">
      <div className="hero-content">
        <p className="eyebrow">STUDENT MANAGEMENT SYSTEM</p>
        <h1>Learning paths start with a connected campus.</h1>
        <p className="hero-copy">
          Explore student and course information, then sign in to open the
          protected student dashboard. This frontend demonstrates shared React
          context and client-side routes.
        </p>
        <div className="button-row">
          <Link className="button button-primary" to="/students">Explore students</Link>
          <Link className="button button-outline" to="/courses">Browse courses</Link>
        </div>
      </div>
      <div className="hero-metric">
        <span className="metric-icon" aria-hidden="true">S</span>
        <strong>{studentCount}</strong>
        <span>sample students shared through StudentContext</span>
      </div>
    </section>
  )
}

export default Home
