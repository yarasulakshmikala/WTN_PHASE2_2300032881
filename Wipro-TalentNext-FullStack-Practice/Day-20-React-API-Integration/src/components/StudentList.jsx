import { Link } from 'react-router-dom'

function StudentList({ students, searchTerm, onSearch, onDelete }) {
  const query = searchTerm.trim().toLowerCase()
  const filteredStudents = students.filter((student) =>
    [student.name, student.department, String(student.id)].some((value) =>
      value.toLowerCase().includes(query),
    ),
  )

  return (
    <section className="directory-panel" aria-labelledby="student-directory-heading">
      <div className="panel-heading">
        <div>
          <p className="eyebrow">BACKEND STUDENT RECORDS</p>
          <h2 id="student-directory-heading">Student directory</h2>
        </div>
        <span className="count-chip">{filteredStudents.length} records</span>
      </div>
      <label className="field search-field">
        <span>Search by name, ID, or department</span>
        <input
          type="search"
          value={searchTerm}
          onChange={(event) => onSearch(event.target.value)}
          placeholder="Search students..."
        />
      </label>
      {filteredStudents.length === 0 ? (
        <p className="empty-state">No student records match this search.</p>
      ) : (
        <div className="table-scroll">
          <table>
            <thead>
              <tr>
                <th scope="col">Student</th>
                <th scope="col">Department</th>
                <th scope="col">Email</th>
                <th scope="col">Actions</th>
              </tr>
            </thead>
            <tbody>
              {filteredStudents.map((student) => (
                <tr key={student.id}>
                  <td>
                    <Link className="student-name-link" to={`/students/${student.id}`}>
                      {student.name}
                    </Link>
                    <span className="table-id">ID {student.id}</span>
                  </td>
                  <td>{student.department}</td>
                  <td>{student.email}</td>
                  <td>
                    <div className="table-actions">
                      <Link className="text-link" to={`/students/${student.id}`}>Details / Edit</Link>
                      <button className="text-button text-danger" type="button" onClick={() => onDelete(student)}>
                        Delete
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}

export default StudentList
