import { useState } from 'react'
import { Navigate, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../hooks/useAuth.js'

function Login() {
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const { isAuthenticated, login } = useAuth()
  const location = useLocation()
  const navigate = useNavigate()

  if (isAuthenticated) {
    return <Navigate to="/dashboard" replace />
  }

  function handleSubmit(event) {
    event.preventDefault()

    if (login(username, password)) {
      const returnPath = location.state?.from?.pathname || '/dashboard'
      navigate(returnPath, { replace: true })
      return
    }

    setError('That demo username and password do not match. Please try again.')
  }

  return (
    <section className="login-layout">
      <div className="login-intro">
        <p className="eyebrow">DEMO AUTHENTICATION</p>
        <h1>Welcome back.</h1>
        <p>
          Sign in to view the protected student dashboard. This sample login
          only updates in-memory frontend state.
        </p>
        <div className="demo-credentials">
          <span>Demo username</span><strong>student</strong>
          <span>Demo password</span><strong>learn-react</strong>
        </div>
      </div>
      <form className="login-card" onSubmit={handleSubmit}>
        <h2>Sign in</h2>
        {location.state?.message && <p className="notice-message" role="status">{location.state.message}</p>}
        <label className="field">
          <span>Username</span>
          <input
            type="text"
            autoComplete="username"
            value={username}
            onChange={(event) => {
              setUsername(event.target.value)
              setError('')
            }}
            required
          />
        </label>
        <label className="field">
          <span>Password</span>
          <input
            type="password"
            autoComplete="current-password"
            value={password}
            onChange={(event) => {
              setPassword(event.target.value)
              setError('')
            }}
            required
          />
        </label>
        {error && <p className="form-error" role="alert">{error}</p>}
        <button className="button button-primary login-submit" type="submit">Continue to dashboard</button>
        <p className="security-note">Learning demo only - never use this pattern for real accounts.</p>
      </form>
    </section>
  )
}

export default Login
