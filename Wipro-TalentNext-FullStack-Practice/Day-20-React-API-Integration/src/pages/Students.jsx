import { useCallback, useEffect, useState } from 'react'
import ErrorMessage from '../components/ErrorMessage.jsx'
import Loading from '../components/Loading.jsx'
import StudentForm from '../components/StudentForm.jsx'
import StudentList from '../components/StudentList.jsx'
import { studentApi } from '../services/studentApi.js'

function Students() {
  const [students, setStudents] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [searchTerm, setSearchTerm] = useState('')
  const [showForm, setShowForm] = useState(false)
  const [notice, setNotice] = useState('')

  const loadStudents = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const records = await studentApi.getAll()
      if (!Array.isArray(records)) {
        throw new Error('The Student API returned an unexpected response. Expected a list of students.')
      }
      setStudents(records)
    } catch (loadError) {
      setError(loadError.message)
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadStudents()
  }, [loadStudents])

  async function handleCreate(student) {
    await studentApi.create(student)
    setNotice('Student registered successfully.')
    setShowForm(false)
    await loadStudents()
  }

  async function handleDelete(student) {
    const confirmed = window.confirm(`Delete ${student.name} (ID ${student.id})?`)
    if (!confirmed) return

    try {
      await studentApi.remove(student.id)
      setNotice(`${student.name} was deleted.`)
      await loadStudents()
    } catch (deleteError) {
      setError(deleteError.message)
    }
  }

  return (
    <section className="page-section">
      <div className="page-heading">
        <div>
          <p className="eyebrow">SPRING BOOT STUDENT API</p>
          <h1>Students</h1>
          <p className="page-copy">
            Register and manage records from the existing Day 14 backend.
            Search is filtered client-side to include name, ID, and department.
          </p>
        </div>
        <button className="button button-primary" type="button" onClick={() => setShowForm((visible) => !visible)}>
          {showForm ? 'Close form' : 'Add student'}
        </button>
      </div>

      {notice && <p className="success-message" role="status">{notice}</p>}

      {showForm && (
        <section className="form-panel" aria-labelledby="registration-form-heading">
          <div className="panel-heading">
            <div>
              <p className="eyebrow">CREATE RECORD</p>
              <h2 id="registration-form-heading">Register a student</h2>
            </div>
          </div>
          <StudentForm onSubmit={handleCreate} onCancel={() => setShowForm(false)} />
        </section>
      )}

      {error && <ErrorMessage message={error} onRetry={loadStudents} />}
      {loading ? (
        <Loading message="Loading students from the Spring Boot API..." />
      ) : !error ? (
        <StudentList
          students={students}
          searchTerm={searchTerm}
          onSearch={setSearchTerm}
          onDelete={handleDelete}
        />
      ) : null}
    </section>
  )
}

export default Students
