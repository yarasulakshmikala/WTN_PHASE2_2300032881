import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import ErrorMessage from '../components/ErrorMessage.jsx'
import Loading from '../components/Loading.jsx'
import StudentDetailsView from '../components/StudentDetails.jsx'
import StudentForm from '../components/StudentForm.jsx'
import { students as sampleStudents } from '../data/students.js'
import { studentApi } from '../services/studentApi.js'

function StudentDetailsPage() {
  const { id } = useParams()
  const navigate = useNavigate()
  const [student, setStudent] = useState(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notFound, setNotFound] = useState(false)
  const [isSample, setIsSample] = useState(false)
  const [editing, setEditing] = useState(false)
  const [notice, setNotice] = useState('')
  const [retryCount, setRetryCount] = useState(0)

  useEffect(() => {
    let active = true
    setLoading(true)
    setError('')
    setNotFound(false)
    setIsSample(false)
    setStudent(null)

    if (id.startsWith('S-')) {
      const sampleStudent = sampleStudents.find((record) => record.id === id)
      setStudent(sampleStudent || null)
      setNotFound(!sampleStudent)
      setIsSample(Boolean(sampleStudent))
      setLoading(false)
      return () => {
        active = false
      }
    }

    studentApi.getById(id)
      .then((record) => {
        if (active) setStudent(record)
      })
      .catch((loadError) => {
        if (active) {
          setError(loadError.message)
          setNotFound(loadError.status === 404)
        }
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [id, retryCount])

  async function handleUpdate(updatedStudent) {
    const result = await studentApi.update(id, updatedStudent)
    setStudent(result)
    setEditing(false)
    setNotice('Student details updated successfully.')
  }

  return (
    <section className="page-section">
      <div className="page-heading">
        <div>
          <p className="eyebrow">DYNAMIC ROUTE · /students/:id</p>
          <h1>Student details</h1>
          <p className="page-copy">Student ID from the URL: <strong>{id}</strong></p>
        </div>
        <div className="button-row page-actions">
          <button className="button button-outline" type="button" onClick={() => navigate(-1)}>Back</button>
          <Link className="button button-outline" to="/dashboard">Dashboard</Link>
          <Link className="button button-outline" to="/students">Students</Link>
        </div>
      </div>

      {notice && <p className="success-message" role="status">{notice}</p>}
      {loading && <Loading message="Loading student details..." />}
      {!loading && notFound && (
        <div className="not-found-inline">
          <strong>Student Not Found</strong>
          <p>No student record exists for ID {id}.</p>
          <Link className="button button-outline" to="/students">Back to students</Link>
        </div>
      )}
      {!loading && error && !notFound && (
        <ErrorMessage message={error} onRetry={() => setRetryCount((count) => count + 1)} />
      )}
      {!loading && student && (
        <section className="detail-panel">
          {editing ? (
            <>
              <div className="panel-heading">
                <div>
                  <p className="eyebrow">UPDATE RECORD</p>
                  <h2>Edit student information</h2>
                </div>
              </div>
              <StudentForm
                key={`${student.id}-edit`}
                initialStudent={student}
                onSubmit={handleUpdate}
                onCancel={() => setEditing(false)}
                submitLabel="Save changes"
              />
            </>
          ) : (
            <>
              <div className="panel-heading">
                <div>
                  <p className="eyebrow">STUDENT PROFILE</p>
                  <h2>{student.name}</h2>
                </div>
                {!isSample && (
                  <button className="button button-primary" type="button" onClick={() => setEditing(true)}>
                    Edit student
                  </button>
                )}
              </div>
              <StudentDetailsView student={student} />
            </>
          )}
        </section>
      )}
    </section>
  )
}

export default StudentDetailsPage
