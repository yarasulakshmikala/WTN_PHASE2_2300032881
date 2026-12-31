import { Link } from 'react-router-dom'

function Home() {
  return (
    <section className="home-hero">
      <div>
        <p className="eyebrow">DAY 20 - ROUTING + NODE.JS + API</p>
        <h1>Student information, connected.</h1>
        <p className="hero-copy">
          Practice nested and dynamic routes, learn Node.js fundamentals, and
          explore a React client for the Day 14 Spring Boot Student API.
        </p>
        <div className="button-row">
          <Link className="button button-primary" to="/students">Open student directory</Link>
          <Link className="button button-outline" to="/dashboard">Explore dashboard</Link>
        </div>
      </div>
      <div className="hero-side-card">
        <span className="hero-icon" aria-hidden="true">API</span>
        <strong>One practice workspace</strong>
        <span>React Router · Node HTTP · Spring REST</span>
      </div>
    </section>
  )
}

export default Home
