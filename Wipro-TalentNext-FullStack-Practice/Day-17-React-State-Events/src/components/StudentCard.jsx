function StudentCard({ studentId, studentName, department, marks }) {
  return (
    <article className="student-card">
      <div className="student-card-heading">
        <span className="student-avatar" aria-hidden="true">
          {studentName
            .split(' ')
            .map((part) => part[0])
            .join('')}
        </span>
        <span className="marks-badge">{marks} marks</span>
      </div>
      <h3>{studentName}</h3>
      <p className="student-department">{department}</p>
      <p className="student-id">
        <span>Student ID</span>
        <strong>{studentId}</strong>
      </p>
    </article>
  )
}

export default StudentCard
