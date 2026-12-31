import './App.css'
import CourseList from './components/CourseList.jsx'
import Footer from './components/Footer.jsx'
import Header from './components/Header.jsx'
import RenderPropsExample from './components/RenderPropsExample.jsx'
import StudentDetails from './components/StudentDetails.jsx'
import StudentList from './components/StudentList.jsx'
import { courses } from './data/courses.js'
import { students } from './data/students.js'

function App() {
  const featuredStudent = students[0]

  return (
    <div className="app-shell">
      <Header />
      <main className="main-content">
        <section className="intro-banner">
          <div>
            <p className="eyebrow">LEARNING DASHBOARD</p>
            <h1>Student Management</h1>
            <p className="intro-copy">
              A component-based view of student records, courses, and reusable
              React patterns.
            </p>
          </div>
          <div className="student-count" aria-label={`${students.length} students`}>
            <strong>{students.length}</strong>
            <span>sample students</span>
          </div>
        </section>

        <div className="dashboard-layout">
          <StudentList students={students} />
          <aside className="sidebar" aria-label="Student and course examples">
            <StudentDetails student={featuredStudent} />
            <CourseList courses={courses} />
            <RenderPropsExample
              student={featuredStudent}
              render={(student) => (
                <div className="render-output">
                  <span className="render-tag">Parent-defined output</span>
                  <p>
                    {student.name} earned {student.marks} marks in the sample
                    assessment.
                  </p>
                </div>
              )}
            />
          </aside>
        </div>
      </main>
      <Footer />
    </div>
  )
}

export default App
