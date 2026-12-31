import StudentCard from './StudentCard.jsx'
import withLogger from './withLogger.jsx'

function StudentList({ students }) {
  return (
    <section className="panel student-list-panel" aria-labelledby="student-list-heading">
      <div className="panel-heading">
        <div>
          <p className="eyebrow">DIRECTORY</p>
          <h2 id="student-list-heading">Students</h2>
        </div>
        <span className="record-count">{students.length} records</span>
      </div>
      <div className="student-grid">
        {students.map((student) => (
          <StudentCard
            key={student.id}
            studentId={student.id}
            studentName={student.name}
            department={student.department}
            marks={student.marks}
          />
        ))}
      </div>
    </section>
  )
}

const LoggedStudentList = withLogger(StudentList, 'StudentList')

export default LoggedStudentList
