import './Welcome.css'

function Welcome({ student }) {
  return (
    <section className="welcome-card" aria-labelledby="welcome-title">
      <div className="welcome-card-top">
        <div className="avatar" aria-hidden="true">
          {student.name.charAt(0)}
        </div>
        <span className="sample-badge">Sample profile</span>
      </div>

      <h2 id="welcome-title">Welcome, {student.name}!</h2>
      <p className="welcome-message">
        We are glad you are starting your React learning journey.
      </p>

      <dl className="student-details">
        <div className="detail-row">
          <dt>Student Name</dt>
          <dd>{student.name}</dd>
        </div>
        <div className="detail-row">
          <dt>Student ID</dt>
          <dd>{student.id}</dd>
        </div>
        <div className="detail-row">
          <dt>Department</dt>
          <dd>{student.department}</dd>
        </div>
        <div className="detail-row">
          <dt>College</dt>
          <dd>{student.college}</dd>
        </div>
      </dl>
    </section>
  )
}

export default Welcome
