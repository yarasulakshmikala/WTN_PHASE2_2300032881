import { useState } from 'react'
import { AuthContext } from './authContextValue.js'

const demoAccount = {
  username: 'student',
  password: 'learn-react',
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)

  function login(username, password) {
    if (username.trim() !== demoAccount.username || password !== demoAccount.password) {
      return false
    }

    setUser({ username: demoAccount.username })
    return true
  }

  function logout() {
    setUser(null)
  }

  const value = { user, isAuthenticated: Boolean(user), login, logout }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

