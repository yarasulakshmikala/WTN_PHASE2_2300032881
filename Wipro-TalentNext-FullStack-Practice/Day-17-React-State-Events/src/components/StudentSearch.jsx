import { useState } from 'react'
import StudentCard from './StudentCard.jsx'
import { students } from '../data/students.js'

function StudentSearch() {
  const [searchTerm, setSearchTerm] = useState('')
  const normalizedSearch = searchTerm.trim().toLowerCase()
  const filteredStudents = students.filter((student) =>
    [student.name, student.id, student.department].some((value) =>
      value.toLowerCase().includes(normalizedSearch),
    ),
  )

  return (
    <section className="exercise-card" aria-labelledby="search-heading">
      <div className="section-heading">
        <span className="exercise-number">03</span>
        <div>
          <p className="eyebrow">CONTROLLED INPUT</p>
          <h2 id="search-heading">Find a student</h2>
        </div>
      </div>
      <p className="section-description">
        Search by student name, ID, or department. Results update as you type.
      </p>
      <label className="field search-field">
        <span>Search students</span>
        <input
          type="search"
          value={searchTerm}
          onChange={(event) => setSearchTerm(event.target.value)}
          placeholder="e.g. Computer Science"
        />
      </label>
      <p className="result-count" aria-live="polite">
        {filteredStudents.length} {filteredStudents.length === 1 ? 'student' : 'students'} found
      </p>
      {filteredStudents.length > 0 ? (
        <div className="student-results">
          {filteredStudents.map((student) => (
            <StudentCard
              key={student.id}
              studentId={student.id}
              studentName={student.name}
              department={student.department}
              marks={student.marks}
            />
          ))}
        </div>
      ) : (
        <p className="empty-state">No students match "{searchTerm}". Try a different name, ID, or department.</p>
      )}
    </section>
  )
}

export default StudentSearch
