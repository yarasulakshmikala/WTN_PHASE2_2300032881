import withLogger from './withLogger.jsx'

function CourseList({ courses }) {
  return (
    <section className="panel course-panel" aria-labelledby="course-heading">
      <div className="panel-heading">
        <div>
          <p className="eyebrow">CURRENT CATALOG</p>
          <h2 id="course-heading">Courses</h2>
        </div>
        <span className="record-count">{courses.length} courses</span>
      </div>
      <ul className="course-list">
        {courses.map((course) => (
          <li key={course.code}>
            <span className="course-code">{course.code}</span>
            <span>{course.name}</span>
          </li>
        ))}
      </ul>
    </section>
  )
}

const LoggedCourseList = withLogger(CourseList, 'CourseList')

export default LoggedCourseList
