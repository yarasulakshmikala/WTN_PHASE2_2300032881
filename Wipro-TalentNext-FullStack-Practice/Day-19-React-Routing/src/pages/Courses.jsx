import { courses } from '../data/courses.js'

function Courses() {
  return (
    <section className="page-section">
      <div className="page-heading">
        <div>
          <p className="eyebrow">COURSE CATALOG</p>
          <h1>Courses</h1>
          <p className="page-copy">A few sample courses from the learning catalog.</p>
        </div>
        <span className="count-chip">{courses.length} courses</span>
      </div>
      <div className="course-grid">
        {courses.map((course) => (
          <article className="course-card" key={course.code}>
            <div className="course-card-top">
              <span className="course-code">{course.code}</span>
              <span className="credits-chip">{course.credits} credits</span>
            </div>
            <h2>{course.name}</h2>
            <p>{course.description}</p>
            <span className="course-department">{course.department}</span>
          </article>
        ))}
      </div>
    </section>
  )
}

export default Courses
