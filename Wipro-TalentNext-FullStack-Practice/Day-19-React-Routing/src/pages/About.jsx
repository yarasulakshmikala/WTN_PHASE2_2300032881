function About() {
  return (
    <section className="page-section about-page">
      <p className="eyebrow">ABOUT THIS PRACTICE</p>
      <h1>Routes and shared state, made visible.</h1>
      <p className="page-copy">
        This learning project demonstrates separate pages with React Router,
        shared sample student data with Context API, and a simple in-memory
        authentication context for a protected dashboard.
      </p>
      <div className="about-grid">
        <article className="info-card">
          <span className="info-number">01</span>
          <h2>Navigate</h2>
          <p>Use the header links to move between Home, Students, Courses, and About without a full page reload.</p>
        </article>
        <article className="info-card">
          <span className="info-number">02</span>
          <h2>Share</h2>
          <p>StudentProvider makes the same sample records available to different pages through context.</p>
        </article>
        <article className="info-card">
          <span className="info-number">03</span>
          <h2>Protect</h2>
          <p>A demo login allows access to the student dashboard. It is not production authentication.</p>
        </article>
      </div>
    </section>
  )
}

export default About
