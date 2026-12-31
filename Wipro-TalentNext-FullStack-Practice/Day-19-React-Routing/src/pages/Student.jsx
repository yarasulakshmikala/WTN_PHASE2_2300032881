import { useStudents } from '../hooks/useStudents.js'

function Student() {
  const { students, studentCount } = useStudents()

  return (
    <section className="page-section">
      <div className="page-heading">
        <div>
          <p className="eyebrow">STUDENT DIRECTORY</p>
          <h1>Students</h1>
          <p className="page-copy">
            This page reads shared student records from StudentContext.
          </p>
        </div>
        <span className="count-chip">{studentCount} sample records</span>
      </div>
      <div className="student-grid">
        {students.map((student) => (
          <article className="student-card" key={student.id}>
            <div className="card-topline">
              <span className="student-avatar" aria-hidden="true">
                {student.name.split(' ').map((part) => part[0]).join('')}
              </span>
              <span className="year-chip">{student.year}</span>
            </div>
            <h2>{student.name}</h2>
            <p className="student-department">{student.department}</p>
            <div className="student-meta">
              <span>Student ID</span><strong>{student.id}</strong>
            </div>
            <div className="student-meta">
              <span>Email</span><strong>{student.email}</strong>
            </div>
          </article>
        ))}
      </div>
    </section>
  )
}

export default Student
