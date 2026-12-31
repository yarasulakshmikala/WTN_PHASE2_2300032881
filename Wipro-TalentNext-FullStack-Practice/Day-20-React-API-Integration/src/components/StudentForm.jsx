import { useState } from 'react'

const emptyStudent = {
  name: '',
  email: '',
  department: '',
  phone: '',
  dateOfBirth: '',
}

function StudentForm({ initialStudent, onSubmit, onCancel, submitLabel = 'Register student' }) {
  const [values, setValues] = useState(() => ({
    ...emptyStudent,
    ...initialStudent,
    dateOfBirth: initialStudent?.dateOfBirth || '',
  }))
  const [error, setError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  function handleChange(event) {
    const { name, value } = event.target
    setValues((currentValues) => ({ ...currentValues, [name]: value }))
    setError('')
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setIsSubmitting(true)
    setError('')

    try {
      await onSubmit({
        name: values.name.trim(),
        email: values.email.trim(),
        department: values.department.trim(),
        phone: values.phone.trim(),
        dateOfBirth: values.dateOfBirth || null,
      })
    } catch (submitError) {
      setError(submitError.message)
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <form className="student-form" onSubmit={handleSubmit}>
      <div className="form-grid">
        <label className="field">
          <span>Student name *</span>
          <input name="name" value={values.name} onChange={handleChange} required maxLength="120" />
        </label>
        <label className="field">
          <span>Email *</span>
          <input name="email" type="email" value={values.email} onChange={handleChange} required maxLength="180" />
        </label>
        <label className="field">
          <span>Department *</span>
          <input name="department" value={values.department} onChange={handleChange} required maxLength="100" />
        </label>
        <label className="field">
          <span>Phone</span>
          <input name="phone" type="tel" value={values.phone} onChange={handleChange} maxLength="30" />
        </label>
        <label className="field">
          <span>Date of birth</span>
          <input
            name="dateOfBirth"
            type="date"
            max={new Date().toISOString().slice(0, 10)}
            value={values.dateOfBirth}
            onChange={handleChange}
          />
        </label>
      </div>
      {error && <p className="form-error" role="alert">{error}</p>}
      <div className="button-row">
        <button className="button button-primary" type="submit" disabled={isSubmitting}>
          {isSubmitting ? 'Saving...' : submitLabel}
        </button>
        {onCancel && (
          <button className="button button-outline" type="button" onClick={onCancel} disabled={isSubmitting}>
            Cancel
          </button>
        )}
      </div>
    </form>
  )
}

export default StudentForm
