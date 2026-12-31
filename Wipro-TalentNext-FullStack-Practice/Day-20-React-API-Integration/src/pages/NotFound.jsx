import { Link } from 'react-router-dom'

function NotFound() {
  return (
    <section className="not-found">
      <span className="not-found-code">404</span>
      <h1>This route is not in the map.</h1>
      <p>Check the address or return to the student management home page.</p>
      <Link className="button button-primary" to="/">Return home</Link>
    </section>
  )
}

export default NotFound
