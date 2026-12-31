import { useState } from 'react'

const initialForm = {
  studentId: '',
  name: '',
  department: '',
}

function StudentRegistration() {
  const [form, setForm] = useState(initialForm)
  const [errors, setErrors] = useState({})
  const [submittedStudent, setSubmittedStudent] = useState(null)

  function handleChange(event) {
    const { name, value } = event.target
    setForm((currentForm) => ({ ...currentForm, [name]: value }))
    setErrors((currentErrors) => {
      const nextErrors = { ...currentErrors }
      delete nextErrors[name]
      return nextErrors
    })
    setSubmittedStudent(null)
  }

  function handleSubmit(event) {
    event.preventDefault()
    const nextErrors = {}

    if (!form.studentId.trim()) nextErrors.studentId = 'Student ID is required.'
    if (!form.name.trim()) nextErrors.name = 'Student name is required.'
    if (!form.department.trim()) nextErrors.department = 'Department is required.'

    setErrors(nextErrors)
    if (Object.keys(nextErrors).length > 0) {
      setSubmittedStudent(null)
      return
    }

    setSubmittedStudent({
      studentId: form.studentId.trim(),
      name: form.name.trim(),
      department: form.department.trim(),
    })
  }

  function handleClear() {
    setForm(initialForm)
    setErrors({})
    setSubmittedStudent(null)
  }

  return (
    <section className="exercise-card" aria-labelledby="registration-heading">
      <div className="section-heading">
        <span className="exercise-number">04</span>
        <div>
          <p className="eyebrow">REACT EVENTS</p>
          <h2 id="registration-heading">Student registration demo</h2>
        </div>
      </div>
      <p className="section-description">
        A controlled form using <code>onChange</code>, <code>onSubmit</code>, and
        an <code>onClick</code> clear action.
      </p>
      <form className="registration-form" onSubmit={handleSubmit} noValidate>
        <label className="field">
          <span>Student ID</span>
          <input
            name="studentId"
            value={form.studentId}
            onChange={handleChange}
            placeholder="e.g. WTN-2026-101"
            aria-invalid={Boolean(errors.studentId)}
            aria-describedby={errors.studentId ? 'student-id-error' : undefined}
          />
          {errors.studentId && <span className="field-error" id="student-id-error">{errors.studentId}</span>}
        </label>
        <label className="field">
          <span>Student name</span>
          <input
            name="name"
            value={form.name}
            onChange={handleChange}
            placeholder="Enter full name"
            aria-invalid={Boolean(errors.name)}
            aria-describedby={errors.name ? 'student-name-error' : undefined}
          />
          {errors.name && <span className="field-error" id="student-name-error">{errors.name}</span>}
        </label>
        <label className="field">
          <span>Department</span>
          <input
            name="department"
            value={form.department}
            onChange={handleChange}
            placeholder="Enter department"
            aria-invalid={Boolean(errors.department)}
            aria-describedby={errors.department ? 'department-error' : undefined}
          />
          {errors.department && <span className="field-error" id="department-error">{errors.department}</span>}
        </label>
        <div className="button-row">
          <button className="button button-primary" type="submit">Register student</button>
          <button className="button button-quiet" type="button" onClick={handleClear}>Clear form</button>
        </div>
      </form>
      {submittedStudent && (
        <div className="submitted-panel" role="status">
          <p className="eyebrow">SUBMISSION COMPLETE</p>
          <h3>{submittedStudent.name}</h3>
          <p>{submittedStudent.studentId} <span aria-hidden="true">|</span> {submittedStudent.department}</p>
        </div>
      )}
    </section>
  )
}

export default StudentRegistration
