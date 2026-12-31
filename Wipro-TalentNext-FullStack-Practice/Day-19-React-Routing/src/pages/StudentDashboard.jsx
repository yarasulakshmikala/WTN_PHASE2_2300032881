import { Link } from 'react-router-dom'
import { useStudents } from '../hooks/useStudents.js'
import { useAuth } from '../hooks/useAuth.js'

function StudentDashboard() {
  const { students, studentCount } = useStudents()
  const { user } = useAuth()

  return (
    <section className="page-section">
      <div className="dashboard-welcome">
        <div>
          <p className="eyebrow">PROTECTED STUDENT DASHBOARD</p>
          <h1>Welcome, {user.username}.</h1>
          <p className="page-copy">You are signed in to the local demonstration dashboard.</p>
        </div>
        <span className="count-chip">{studentCount} students</span>
      </div>
      <div className="dashboard-summary">
        <div className="summary-card">
          <span>Student records</span><strong>{studentCount}</strong>
          <small>Shared by StudentContext</small>
        </div>
        <div className="summary-card">
          <span>Departments</span><strong>{new Set(students.map((student) => student.department)).size}</strong>
          <small>Represented in sample data</small>
        </div>
        <div className="summary-card">
          <span>Session</span><strong>Demo</strong>
          <small>Stored in memory only</small>
        </div>
      </div>
      <div className="dashboard-list">
        <div className="page-heading">
          <div>
            <p className="eyebrow">SHARED CONTEXT DATA</p>
            <h2>Student overview</h2>
          </div>
          <Link className="text-link" to="/students">Open directory</Link>
        </div>
        {students.map((student) => (
          <div className="dashboard-student-row" key={student.id}>
            <span className="student-avatar" aria-hidden="true">
              {student.name.split(' ').map((part) => part[0]).join('')}
            </span>
            <div><strong>{student.name}</strong><span>{student.department}</span></div>
            <span className="row-id">{student.id}</span>
          </div>
        ))}
      </div>
    </section>
  )
}

export default StudentDashboard
