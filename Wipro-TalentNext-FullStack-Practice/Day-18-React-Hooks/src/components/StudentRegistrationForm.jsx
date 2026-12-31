import { useState } from 'react'
import FormValidation from './FormValidation.jsx'
import { validateRegistration } from './registrationValidation.js'

const initialValues = {
  name: '',
  rollNumber: '',
  email: '',
  department: '',
  gender: '',
}

function StudentRegistrationForm() {
  const [values, setValues] = useState(initialValues)
  const [errors, setErrors] = useState({})
  const [submittedStudent, setSubmittedStudent] = useState(null)

  function handleChange(event) {
    const { name, value } = event.target
    setValues((currentValues) => ({ ...currentValues, [name]: value }))
    setErrors((currentErrors) => ({ ...currentErrors, [name]: '' }))
    setSubmittedStudent(null)
  }

  function handleSubmit(event) {
    event.preventDefault()
    const validationErrors = validateRegistration(values)
    setErrors(validationErrors)

    if (Object.keys(validationErrors).length > 0) {
      setSubmittedStudent(null)
      return
    }

    setSubmittedStudent({ ...values })
    setValues(initialValues)
  }

  return (
    <section className="demo-card" aria-labelledby="registration-heading">
      <div className="card-title-row">
        <span className="step-badge">06</span>
        <div>
          <p className="eyebrow">CONTROLLED FORM</p>
          <h2 id="registration-heading">Student registration</h2>
        </div>
      </div>
      <p className="card-copy">
        Each field value is stored in React state. Correct the required fields
        and submit to see the registered sample details.
      </p>
      <form className="form-grid" onSubmit={handleSubmit} noValidate>
        <label className="field">
          <span>Student name</span>
          <input
            className="text-input"
            name="name"
            value={values.name}
            onChange={handleChange}
            aria-invalid={Boolean(errors.name)}
            aria-describedby={errors.name ? 'controlled-name-error' : undefined}
          />
          {errors.name && <span className="field-error" id="controlled-name-error">{errors.name}</span>}
        </label>
        <label className="field">
          <span>Roll number</span>
          <input
            className="text-input"
            name="rollNumber"
            value={values.rollNumber}
            onChange={handleChange}
            placeholder="e.g. WTN-1801"
            aria-invalid={Boolean(errors.rollNumber)}
            aria-describedby={errors.rollNumber ? 'controlled-roll-error' : undefined}
          />
          {errors.rollNumber && <span className="field-error" id="controlled-roll-error">{errors.rollNumber}</span>}
        </label>
        <label className="field field-wide">
          <span>Email</span>
          <input
            className="text-input"
            type="email"
            name="email"
            value={values.email}
            onChange={handleChange}
            placeholder="student@example.com"
            aria-invalid={Boolean(errors.email)}
            aria-describedby={errors.email ? 'controlled-email-error' : undefined}
          />
          {errors.email && <span className="field-error" id="controlled-email-error">{errors.email}</span>}
        </label>
        <label className="field">
          <span>Department</span>
          <select
            className="text-input"
            name="department"
            value={values.department}
            onChange={handleChange}
            aria-invalid={Boolean(errors.department)}
            aria-describedby={errors.department ? 'controlled-department-error' : undefined}
          >
            <option value="">Select department</option>
            <option value="Computer Science">Computer Science</option>
            <option value="Information Technology">Information Technology</option>
            <option value="Electronics">Electronics</option>
            <option value="Mechanical Engineering">Mechanical Engineering</option>
          </select>
          {errors.department && <span className="field-error" id="controlled-department-error">{errors.department}</span>}
        </label>
        <label className="field">
          <span>Gender</span>
          <select
            className="text-input"
            name="gender"
            value={values.gender}
            onChange={handleChange}
            aria-invalid={Boolean(errors.gender)}
            aria-describedby={errors.gender ? 'controlled-gender-error' : undefined}
          >
            <option value="">Select option</option>
            <option value="Female">Female</option>
            <option value="Male">Male</option>
            <option value="Non-binary">Non-binary</option>
            <option value="Prefer not to say">Prefer not to say</option>
          </select>
          {errors.gender && <span className="field-error" id="controlled-gender-error">{errors.gender}</span>}
        </label>
        <button className="button button-primary field-wide" type="submit">
          Register student
        </button>
      </form>
      <FormValidation />
      {submittedStudent && (
        <div className="submitted-box" role="status">
          <p className="eyebrow">REGISTRATION COMPLETE</p>
          <strong>{submittedStudent.name}</strong>
          <span>{submittedStudent.rollNumber} · {submittedStudent.department} · {submittedStudent.gender}</span>
          <span>{submittedStudent.email}</span>
        </div>
      )}
    </section>
  )
}

export default StudentRegistrationForm
