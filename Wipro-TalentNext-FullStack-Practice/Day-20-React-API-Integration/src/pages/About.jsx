function About() {
  return (
    <section className="page-section about-page">
      <p className="eyebrow">ABOUT THIS PRACTICE</p>
      <h1>Routes, Node.js, and REST API basics.</h1>
      <p className="page-copy">
        This project combines client-side routing exercises with small Node.js
        server examples and a configurable React client for the existing
        Spring Boot student service.
      </p>
      <div className="about-cards">
        <article className="info-card">
          <span className="info-number">01</span>
          <h2>Nested routes</h2>
          <p>Dashboard child pages render inside a shared layout with React Router Outlet.</p>
        </article>
        <article className="info-card">
          <span className="info-number">02</span>
          <h2>Node fundamentals</h2>
          <p>Run a built-in HTTP server and try custom modules, buffers, streams, and file operations.</p>
        </article>
        <article className="info-card">
          <span className="info-number">03</span>
          <h2>Spring Boot API</h2>
          <p>Use a configurable fetch service for student registration, listing, updates, and deletion.</p>
        </article>
      </div>
    </section>
  )
}

export default About
