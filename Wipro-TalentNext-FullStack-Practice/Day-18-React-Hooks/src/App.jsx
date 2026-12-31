import { useState } from 'react'
import './App.css'
import DOMAccessDemo from './components/DOMAccessDemo.jsx'
import InputFocusDemo from './components/InputFocusDemo.jsx'
import StudentLifecycleClass from './components/StudentLifecycleClass.jsx'
import StudentLifecycleHooks from './components/StudentLifecycleHooks.jsx'
import StudentRegistrationForm from './components/StudentRegistrationForm.jsx'
import UncontrolledStudentForm from './components/UncontrolledStudentForm.jsx'

const lifecycleStudents = [
  { name: 'Aarav Sharma', department: 'Computer Science' },
  { name: 'Diya Reddy', department: 'Information Technology' },
  { name: 'Kabir Nair', department: 'Electronics' },
]

function LifecycleDemo() {
  const [isMounted, setIsMounted] = useState(true)
  const [studentIndex, setStudentIndex] = useState(0)
  const student = lifecycleStudents[studentIndex]

  function showNextStudent() {
    setStudentIndex((currentIndex) => (currentIndex + 1) % lifecycleStudents.length)
  }

  return (
    <section className="demo-card lifecycle-card" aria-labelledby="lifecycle-heading">
      <div className="card-title-row">
        <span className="step-badge">04-05</span>
        <div>
          <p className="eyebrow">CLASS LIFECYCLE + useEffect</p>
          <h2 id="lifecycle-heading">Mount, update, and unmount</h2>
        </div>
      </div>
      <p className="card-copy">
        Use the controls to pass a new student prop and mount or unmount both
        examples. Open the browser console to see lifecycle messages.
      </p>
      <div className="button-row lifecycle-controls">
        <button className="button button-secondary" type="button" onClick={showNextStudent}>
          Show next student
        </button>
        <button className="button button-quiet" type="button" onClick={() => setIsMounted((mounted) => !mounted)}>
          {isMounted ? 'Unmount examples' : 'Mount examples'}
        </button>
      </div>
      <div className="lifecycle-grid">
        <div className="lifecycle-example">
          <div className="mini-label">CLASS COMPONENT</div>
          {isMounted ? <StudentLifecycleClass student={student} /> : <p className="unmounted-note">Class profile is unmounted.</p>}
        </div>
        <div className="lifecycle-example">
          <div className="mini-label">FUNCTION COMPONENT</div>
          {isMounted ? <StudentLifecycleHooks student={student} /> : <p className="unmounted-note">Hook profile is unmounted.</p>}
        </div>
      </div>
      <div className="lifecycle-key">
        <span><i className="key-dot key-mount" />Mount: componentDidMount / effect setup</span>
        <span><i className="key-dot key-update" />Update: componentDidUpdate / dependency effect</span>
        <span><i className="key-dot key-cleanup" />Unmount: componentWillUnmount / cleanup</span>
      </div>
    </section>
  )
}

function App() {
  return (
    <div className="app-shell">
      <header className="site-header">
        <a className="brand" href="/" aria-label="TalentNext home">
          <span className="brand-mark" aria-hidden="true">TN</span>
          <span>TalentNext</span>
        </a>
        <span className="header-label">React Hooks Lab</span>
      </header>

      <main className="main-content">
        <section className="intro-banner">
          <div>
            <p className="eyebrow">DAY 18 - HANDS-ON PRACTICE</p>
            <h1>Hooks, Refs &amp; Forms</h1>
            <p className="intro-copy">
              Explore DOM refs, component lifecycles, effects, and reusable
              student forms through interactive examples. Everything runs
              locally with sample data.
            </p>
          </div>
          <div className="intro-stats" aria-label="Six interactive exercises">
            <strong>06</strong>
            <span>learning demos</span>
          </div>
        </section>

        <div className="demo-grid">
          <InputFocusDemo />
          <DOMAccessDemo />
          <UncontrolledStudentForm />
          <StudentRegistrationForm />
          <LifecycleDemo />
        </div>
      </main>

      <footer className="site-footer">
        <span>Wipro TalentNext | React practice</span>
        <span>No backend connection | Sample data only</span>
      </footer>
    </div>
  )
}

export default App
