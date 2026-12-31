import Welcome from './components/Welcome.jsx'
import './App.css'

// Static sample data keeps this introduction exercise independent of a backend.
const student = {
  name: 'Sample Learner',
  id: 'WTN-DEMO-001',
  department: 'Computer Science',
  college: 'TalentNext Demo College',
}

function App() {
  return (
    <div className="page-shell">
      <header className="site-header">
        <a className="brand" href="/" aria-label="Day 15 React Basics home">
          <span className="brand-mark" aria-hidden="true">R</span>
          <span>React Basics</span>
        </a>
        <span className="day-label">Wipro TalentNext · Day 15</span>
      </header>

      <main>
        <section className="intro" aria-labelledby="page-title">
          <p className="eyebrow">Introduction to React</p>
          <h1 id="page-title">A first step into component-based UI.</h1>
          <p className="intro-copy">
            React lets us build interfaces from small, reusable components.
            This page renders a welcome card using a functional component and sample data.
          </p>
        </section>

        <Welcome student={student} />
      </main>

      <footer className="site-footer">
        <span>Built with React and Vite</span>
        <span>Introduction and project setup exercise</span>
      </footer>
    </div>
  )
}

export default App
