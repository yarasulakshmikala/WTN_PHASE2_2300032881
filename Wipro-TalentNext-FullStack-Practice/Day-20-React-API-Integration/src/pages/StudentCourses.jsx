import { courses } from '../data/courses.js'

function StudentCourses() {
  return (
    <div className="nested-courses">
      <div>
        <p className="eyebrow">SAMPLE ENROLLMENTS</p>
        <h2>Student courses</h2>
      </div>
      <ul>
        {courses.map((course) => (
          <li key={course.code}>
            <span className="course-code">{course.code}</span>
            <strong>{course.name}</strong>
            <span>{course.credits} credits</span>
          </li>
        ))}
      </ul>
    </div>
  )
}

export default StudentCourses
