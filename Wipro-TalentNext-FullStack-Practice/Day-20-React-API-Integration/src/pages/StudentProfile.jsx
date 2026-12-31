import { students } from '../data/students.js'

function StudentProfile() {
  const student = students[0]

  return (
    <article className="nested-profile">
      <span className="student-avatar" aria-hidden="true">
        {student.name.split(' ').map((part) => part[0]).join('')}
      </span>
      <div>
        <p className="eyebrow">SAMPLE PROFILE</p>
        <h2>{student.name}</h2>
        <p>{student.id} | {student.department} | {student.email}</p>
      </div>
    </article>
  )
}

export default StudentProfile
