import './App.css'
import Counter from './components/Counter.jsx'
import MarksCalculator from './components/MarksCalculator.jsx'
import StudentRegistration from './components/StudentRegistration.jsx'
import StudentSearch from './components/StudentSearch.jsx'

function App() {
  return (
    <div className="app-shell">
      <header className="site-header">
        <a className="brand" href="/" aria-label="TalentNext home">
          <span className="brand-mark" aria-hidden="true">TN</span>
          <span>TalentNext</span>
        </a>
        <span className="header-label">React State &amp; Events Lab</span>
      </header>

      <main className="main-content">
        <section className="intro-banner">
          <div>
            <p className="eyebrow">DAY 17 - HANDS-ON PRACTICE</p>
            <h1>Student Management</h1>
            <p className="intro-copy">
              Explore React props, state, and event handling through small
              interactive exercises. All records are sample data stored in the
              project.
            </p>
          </div>
          <div className="intro-mark" aria-hidden="true">useState</div>
        </section>

        <div className="exercise-layout">
          <div className="primary-column">
            <StudentSearch />
            <MarksCalculator />
          </div>
          <aside className="secondary-column" aria-label="State and form exercises">
            <Counter />
            <StudentRegistration />
            <section className="exercise-card concepts-card" aria-labelledby="concepts-heading">
              <div className="section-heading">
                <span className="exercise-number">05</span>
                <div>
                  <p className="eyebrow">KEY CONCEPTS</p>
                  <h2 id="concepts-heading">State &amp; events</h2>
                </div>
              </div>
              <dl className="concept-list">
                <div>
                  <dt>React state</dt>
                  <dd>Component-owned data that can change over time.</dd>
                </div>
                <div>
                  <dt>useState</dt>
                  <dd>Provides a state value and setter; calling the setter schedules a render.</dd>
                </div>
                <div>
                  <dt>Props vs state</dt>
                  <dd>Props come from a parent; state is managed by the component.</dd>
                </div>
                <div>
                  <dt>React events</dt>
                  <dd>Handlers such as onClick, onChange, and onSubmit respond to user actions.</dd>
                </div>
                <div>
                  <dt>Controlled input</dt>
                  <dd>Its value comes from state and onChange updates that state.</dd>
                </div>
              </dl>
            </section>
          </aside>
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
