import { StudentContext } from './studentContextValue.js'
import { students } from '../data/students.js'

export function StudentProvider({ children }) {
  const value = { students, studentCount: students.length }

  return (
    <StudentContext.Provider value={value}>
      {children}
    </StudentContext.Provider>
  )
}

