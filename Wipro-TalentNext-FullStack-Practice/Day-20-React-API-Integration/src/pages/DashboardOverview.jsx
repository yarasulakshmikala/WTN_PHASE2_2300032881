import { Link } from 'react-router-dom'
import { students } from '../data/students.js'

function DashboardOverview() {
  return (
    <div className="overview-panel">
      <div>
        <p className="eyebrow">OVERVIEW</p>
        <h2>Welcome to your learning dashboard</h2>
        <p className="page-copy">
          This nested route is the default dashboard view. Its child pages share
          the dashboard navigation and layout.
        </p>
      </div>
      <div className="overview-bottom">
        <span>{students.length} local sample student profiles available</span>
        <Link className="text-link" to={`/students/${students[0].id}`}>Open a sample student detail</Link>
      </div>
    </div>
  )
}

export default DashboardOverview
