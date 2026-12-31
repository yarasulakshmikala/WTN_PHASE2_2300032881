function StudentCard({ studentId, studentName, department, marks }) {
  return (
    <article className="student-card">
      <div className="student-card-top">
        <span className="student-avatar" aria-hidden="true">
          {studentName
            .split(' ')
            .map((part) => part[0])
            .join('')}
        </span>
        <span className="marks-pill">{marks} marks</span>
      </div>
      <h3>{studentName}</h3>
      <p className="student-department">{department}</p>
      <div className="student-card-meta">
        <span>Student ID</span>
        <span>{studentId}</span>
      </div>
    </article>
  )
}

export default StudentCard
