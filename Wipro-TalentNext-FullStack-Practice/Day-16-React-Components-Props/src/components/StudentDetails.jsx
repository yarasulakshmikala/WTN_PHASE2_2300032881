function StudentDetails({ student }) {
  if (!student) {
    return (
      <section className="panel details-panel">
        <p>No student selected.</p>
      </section>
    )
  }

  return (
    <section className="panel details-panel" aria-labelledby="details-heading">
      <div className="panel-heading">
        <div>
          <p className="eyebrow">STUDENT PROFILE</p>
          <h2 id="details-heading">Featured learner</h2>
        </div>
        <span className="profile-dot" aria-hidden="true" />
      </div>
      <h3>{student.name}</h3>
      <dl className="details-list">
        <div>
          <dt>Student ID</dt>
          <dd>{student.id}</dd>
        </div>
        <div>
          <dt>Department</dt>
          <dd>{student.department}</dd>
        </div>
        <div>
          <dt>Marks</dt>
          <dd>{student.marks}</dd>
        </div>
      </dl>
    </section>
  )
}

export default StudentDetails
