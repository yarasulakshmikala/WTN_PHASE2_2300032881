import { Link } from 'react-router-dom'

function NotFound() {
  return (
    <section className="not-found">
      <span className="not-found-code">404</span>
      <h1>This page is not in the directory.</h1>
      <p>The address may be incorrect, or the page may have moved.</p>
      <Link className="button button-primary" to="/">Return home</Link>
    </section>
  )
}

export default NotFound
